package dev.honor.roller;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import dev.honor.roller.bridge.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.media.Player;

final class AndroidPlatform implements Platform {
    final HandlerThread thread=new HandlerThread("roller-game");
    final Handler handler;
    final Object frameLock=new Object();
    final Bitmap front=Bitmap.createBitmap(MidpRuntime.WIDTH,MidpRuntime.HEIGHT,Bitmap.Config.ARGB_8888);
    private final Canvas frontCanvas=new Canvas(front);
    private final Paint copyPaint=new Paint();
    private final Activity activity;
    private final List<AndroidPlayer> players=new ArrayList<>();
    private final java.util.Map<String,TextFace> fonts=new java.util.HashMap<>();
    private final AndroidAcceleration acceleration;
    RenderView view;
    volatile boolean hasFrame;
    AndroidPlatform(Activity activity){this.activity=activity;copyPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC));thread.start();handler=new Handler(thread.getLooper());acceleration=new AndroidAcceleration(activity,this);}
    public PixelImage createImage(int w,int h){return new AndroidImage(Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
    public PixelImage decodeImage(InputStream input)throws IOException{BitmapFactory.Options options=new BitmapFactory.Options();options.inScaled=false;options.inPreferredConfig=Bitmap.Config.ARGB_8888;Bitmap image=BitmapFactory.decodeStream(input,null,options);if(image==null)throw new IOException("Invalid PNG");return new AndroidImage(image);}
    public TextFace font(int face,int style,int size){String key=face+":"+style+":"+size;TextFace result=fonts.get(key);if(result==null){result=new AndroidFace(face,style,size);fonts.put(key,result);}return result;}
    public void enqueue(Runnable task,long delay){handler.postDelayed(()->{try{task.run();}catch(Throwable error){Log.e("RollerBridge","Game callback failed",error);if(view!=null)view.showError(error);}},delay);}
    public void present(PixelImage frame){synchronized(frameLock){frontCanvas.drawBitmap(((AndroidImage)frame).bitmap,0,0,copyPaint);hasFrame=true;}if(view!=null)view.postInvalidate();}
    public File storageDirectory(){return new File(activity.getFilesDir(),"rms");}
    public Player player(InputStream input,String type)throws IOException{AndroidPlayer player=new AndroidPlayer(input,activity.getCacheDir(),this);players.add(player);return player;}
    public boolean vibrate(int ms){Vibrator vibrator=(Vibrator)activity.getSystemService(Activity.VIBRATOR_SERVICE);if(vibrator==null||!vibrator.hasVibrator())return false;if(ms==0)vibrator.cancel();else vibrator.vibrate(VibrationEffect.createOneShot(Math.max(1,ms),VibrationEffect.DEFAULT_AMPLITUDE));return true;}
    public void openUrl(String url){Uri uri=Uri.parse(url);if(!"https".equalsIgnoreCase(uri.getScheme())&&!"http".equalsIgnoreCase(uri.getScheme()))return;activity.runOnUiThread(()->{try{activity.startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(RuntimeException error){Log.w("RollerBridge","No browser",error);}});}
    public void finish(){activity.runOnUiThread(activity::finish);}
    public SensorFeed acceleration(){return acceleration.available()?acceleration:null;}
    void pause(){if(MidpRuntime.midlet()!=null)MidpRuntime.midlet().bridgePause();acceleration.suspend();}
    void resume(){acceleration.resume();if(MidpRuntime.midlet()!=null)try{MidpRuntime.midlet().bridgeStart();}catch(Exception error){view.showError(error);}}
    void close(){handler.post(()->{try{if(MidpRuntime.midlet()!=null)MidpRuntime.midlet().bridgeDestroy();}catch(Exception error){Log.w("RollerBridge","Shutdown",error);}acceleration.stop();for(AndroidPlayer player:players)player.close();handler.removeCallbacksAndMessages(null);thread.quitSafely();});}
}
