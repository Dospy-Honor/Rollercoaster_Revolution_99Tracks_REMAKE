package dev.honor.roller;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import dev.honor.roller.bridge.MidpRuntime;
import javax.microedition.lcdui.Display;

final class RenderView extends View {
    private final AndroidPlatform platform;
    private final Paint bitmapPaint=new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint textPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private volatile String error;
    private float scale=1,left,top;
    private int activePointer=-1;
    RenderView(Context context,AndroidPlatform platform){super(context);this.platform=platform;setFocusable(true);setKeepScreenOn(true);textPaint.setColor(Color.WHITE);textPaint.setTextSize(18*getResources().getDisplayMetrics().scaledDensity);}
    void showError(Throwable failure){error=failure.getClass().getSimpleName()+": "+failure.getMessage();postInvalidate();}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){scale=Math.min(w/(float)MidpRuntime.WIDTH,h/(float)MidpRuntime.HEIGHT);left=(w-MidpRuntime.WIDTH*scale)/2;top=(h-MidpRuntime.HEIGHT*scale)/2;}
    @Override protected void onDraw(Canvas canvas){
        canvas.drawColor(Color.BLACK);
        if(platform.hasFrame){synchronized(platform.frameLock){canvas.drawBitmap(platform.front,null,new RectF(left,top,left+MidpRuntime.WIDTH*scale,top+MidpRuntime.HEIGHT*scale),bitmapPaint);}}
        else if(error==null)canvas.drawText("Starting…",32,64,textPaint);
        if(error!=null){canvas.drawColor(0xdd18202c);float y=48;for(String line:("Unable to start the game\n"+error).split("\n")){canvas.drawText(line,24,y,textPaint);y+=textPaint.getTextSize()*1.5f;}}
    }
    private void send(int kind,float x,float y){int lx=(int)((x-left)/scale),ly=(int)((y-top)/scale);platform.enqueue(()->{javax.microedition.lcdui.Displayable current=Display.getDisplay(MidpRuntime.midlet()).getCurrent();if(current instanceof javax.microedition.lcdui.Canvas)((javax.microedition.lcdui.Canvas)current).bridgePointer(kind,lx,ly);},0);}
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){float x=event.getX(),y=event.getY();if(x<left||y<top||x>=left+MidpRuntime.WIDTH*scale||y>=top+MidpRuntime.HEIGHT*scale)return false;activePointer=event.getPointerId(0);send(0,x,y);return true;}
        if(activePointer<0)return true;
        int index=event.findPointerIndex(activePointer);
        if(action==MotionEvent.ACTION_MOVE&&index>=0)send(2,event.getX(index),event.getY(index));
        else if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_UP||(action==MotionEvent.ACTION_POINTER_UP&&event.getPointerId(event.getActionIndex())==activePointer)){if(index>=0)send(1,event.getX(index),event.getY(index));activePointer=-1;performClick();}
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
