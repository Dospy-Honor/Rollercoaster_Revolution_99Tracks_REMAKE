package dev.honor.roller;

import android.graphics.*;
import dev.honor.roller.bridge.*;

final class AndroidPainter implements Painter {
    private final Canvas canvas;
    private final Paint paint=new Paint();
    private final Paint bitmapPaint=new Paint();
    AndroidPainter(Canvas canvas){this.canvas=canvas;canvas.save();paint.setStrokeWidth(1);bitmapPaint.setFilterBitmap(false);}
    public void clip(int x,int y,int w,int h){canvas.restore();canvas.save();canvas.clipRect(x,y,x+w,y+h);}
    public void color(int rgb){paint.setColor(0xff000000|rgb);}
    public void stroke(boolean dotted){paint.setPathEffect(dotted?new DashPathEffect(new float[]{1,1},0):null);}
    public void line(int x1,int y1,int x2,int y2){paint.setStyle(Paint.Style.STROKE);canvas.drawLine(x1+0.5f,y1+0.5f,x2+0.5f,y2+0.5f,paint);}
    public void rect(int x,int y,int w,int h,boolean fill){paint.setStyle(fill?Paint.Style.FILL:Paint.Style.STROKE);float shift=fill?0:0.5f;canvas.drawRect(x+shift,y+shift,x+w+shift,y+h+shift,paint);}
    public void arc(int x,int y,int w,int h,int start,int sweep){paint.setStyle(Paint.Style.FILL);canvas.drawArc(new RectF(x,y,x+w,y+h),-start,-sweep,true,paint);}
    public void text(String text,int x,int baseline,TextFace font){Paint textPaint=((AndroidFace)font).paint;textPaint.setColor(paint.getColor());canvas.drawText(text,x,baseline,textPaint);}
    public void image(PixelImage source,int sx,int sy,int w,int h,int transform,int x,int y){
        Bitmap bitmap=((AndroidImage)source).bitmap;
        double[] a=Transforms.matrix(transform,w,h);
        Matrix matrix=new Matrix();matrix.setValues(new float[]{(float)a[0],(float)a[2],(float)(x+a[4]-a[0]*sx-a[2]*sy),(float)a[1],(float)a[3],(float)(y+a[5]-a[1]*sx-a[3]*sy),0,0,1});
        int dw=Transforms.swapsAxes(transform)?h:w,dh=Transforms.swapsAxes(transform)?w:h;
        canvas.save();canvas.clipRect(x,y,x+dw,y+dh);canvas.drawBitmap(bitmap,matrix,bitmapPaint);canvas.restore();
    }
    public void rgb(int[] pixels,int offset,int stride,int x,int y,int w,int h,boolean alpha){canvas.drawBitmap(pixels,offset,stride,x,y,w,h,alpha,bitmapPaint);}
}
