package dev.honor.roller.desktop;

import dev.honor.roller.bridge.Painter;
import dev.honor.roller.bridge.PixelImage;
import java.awt.image.BufferedImage;

public final class AwtImage implements PixelImage {
    public final BufferedImage bitmap;
    public AwtImage(BufferedImage bitmap){this.bitmap=bitmap;}
    public int width(){return bitmap.getWidth();}
    public int height(){return bitmap.getHeight();}
    public Painter painter(){return new AwtPainter(bitmap.createGraphics());}
    public void getRGB(int[] out,int offset,int stride,int x,int y,int w,int h){bitmap.getRGB(x,y,w,h,out,offset,stride);}
}
