package dev.honor.roller;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import dev.honor.roller.bridge.MidpRuntime;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;

public final class MainActivity extends Activity {
    private AndroidPlatform platform;
    private GameImporter importer;
    private boolean starting;
    private static final int PICK_JAR=1;
    @Override public void onCreate(Bundle saved){super.onCreate(saved);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        importer=new GameImporter(this);
        if(android.os.Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,this::handleBack);
        if(importer.hasGame())startGame(null);else showImporter(null);
    }
    private void showImporter(String error){
        LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);layout.setGravity(Gravity.CENTER);layout.setPadding(32,24,32,24);layout.setBackgroundColor(Color.rgb(24,32,44));
        TextView title=new TextView(this);title.setText("Rollercoaster Revolution");title.setTextColor(Color.WHITE);title.setTextSize(24);title.setGravity(Gravity.CENTER);layout.addView(title);
        TextView body=new TextView(this);body.setText(error==null?"首次运行，请选择你自己的 S60v5 版 1.1.17 游戏 JAR。\n导入后可以离线游玩。":error);body.setTextColor(Color.LTGRAY);body.setTextSize(16);body.setGravity(Gravity.CENTER);body.setPadding(0,20,0,20);layout.addView(body);
        Button choose=new Button(this);choose.setText("选择原版 JAR");choose.setOnClickListener(v->{Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.setType("*/*");intent.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(intent,PICK_JAR);});layout.addView(choose);setContentView(layout);
    }
    private void startGame(Uri selected){
        if(starting)return;starting=true;platform=new AndroidPlatform(this);RenderView view=new RenderView(this,platform);platform.view=view;setContentView(view);
        platform.enqueue(()->{try{MidpRuntime.install(platform);if(selected!=null)importer.importFrom(selected);ClassLoader loader=importer.loader();MidpRuntime.start(loader);}catch(Throwable error){android.util.Log.e("RollerBridge","Game import/start failed",error);runOnUiThread(()->{starting=false;AndroidPlatform failed=platform;platform=null;failed.close();showImporter(error.getMessage()==null?error.getClass().getSimpleName():error.getMessage());});}},0);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==PICK_JAR&&result==RESULT_OK&&data!=null&&data.getData()!=null)startGame(data.getData());}
    @Override protected void onPause(){super.onPause();if(platform!=null)platform.enqueue(platform::pause,0);}
    @Override protected void onResume(){super.onResume();if(platform!=null)platform.enqueue(platform::resume,0);}
    @Override protected void onDestroy(){if(platform!=null)platform.close();super.onDestroy();}
    private void handleBack(){if(platform==null){finish();return;}gameKey(KeyEvent.KEYCODE_BACK,true);gameKey(KeyEvent.KEYCODE_BACK,false);}
    @Override public void onBackPressed(){handleBack();}
    private boolean gameKey(int key,boolean down){if(platform==null)return false;final int mapped;switch(key){case KeyEvent.KEYCODE_BACK:mapped=-7;break;case KeyEvent.KEYCODE_DPAD_UP:mapped=-1;break;case KeyEvent.KEYCODE_DPAD_DOWN:mapped=-2;break;case KeyEvent.KEYCODE_DPAD_LEFT:mapped=-3;break;case KeyEvent.KEYCODE_DPAD_RIGHT:mapped=-4;break;case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:mapped=-5;break;default:return false;}platform.enqueue(()->{Object current=Display.getDisplay(MidpRuntime.midlet()).getCurrent();if(current instanceof Canvas)((Canvas)current).bridgeKey(mapped,down);},0);return true;}
    @Override public boolean onKeyDown(int key,KeyEvent event){return gameKey(key,true)||super.onKeyDown(key,event);}
    @Override public boolean onKeyUp(int key,KeyEvent event){return gameKey(key,false)||super.onKeyUp(key,event);}
}
