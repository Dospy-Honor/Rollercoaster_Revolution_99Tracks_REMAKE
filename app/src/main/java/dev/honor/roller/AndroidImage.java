package dev.honor.roller;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import dev.honor.roller.bridge.Painter;
import dev.honor.roller.bridge.PixelImage;

final class AndroidImage implements PixelImage {
    final Bitmap bitmap;
    AndroidImage(Bitmap bitmap){this.bitmap=bitmap;}
    public int width(){return bitmap.getWidth();}
    public int height(){return bitmap.getHeight();}
    public Painter painter(){return new AndroidPainter(new Canvas(bitmap));}
    public void getRGB(int[] out,int offset,int stride,int x,int y,int w,int h){bitmap.getPixels(out,offset,stride,x,y,w,h);}
}
