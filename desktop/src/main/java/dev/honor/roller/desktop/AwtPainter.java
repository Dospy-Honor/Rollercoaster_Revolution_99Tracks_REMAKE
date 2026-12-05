package dev.honor.roller.desktop;

import dev.honor.roller.bridge.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public final class AwtPainter implements Painter {
    private final Graphics2D g;
    public AwtPainter(Graphics2D g){this.g=g;g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);}
    public void clip(int x,int y,int w,int h){g.setClip(x,y,w,h);}
    public void color(int rgb){g.setColor(new Color(rgb));}
    public void stroke(boolean dotted){g.setStroke(dotted?new BasicStroke(1,0,0,10,new float[]{1,1},0):new BasicStroke(1));}
    public void line(int x1,int y1,int x2,int y2){g.drawLine(x1,y1,x2,y2);}
    public void rect(int x,int y,int w,int h,boolean fill){if(fill)g.fillRect(x,y,w,h);else g.drawRect(x,y,w,h);}
    public void arc(int x,int y,int w,int h,int start,int sweep){g.fillArc(x,y,w,h,start,sweep);}
    public void text(String text,int x,int baseline,TextFace font){g.setFont(((AwtFace)font).font);g.drawString(text,x,baseline);}
    public void image(PixelImage image,int sx,int sy,int w,int h,int transform,int x,int y){
        BufferedImage sub=((AwtImage)image).bitmap.getSubimage(sx,sy,w,h);
        double[] m=Transforms.matrix(transform,w,h);AffineTransform tx=new AffineTransform();tx.translate(x,y);tx.concatenate(new AffineTransform(m));g.drawImage(sub,tx,null);
    }
    public void rgb(int[] pixels,int offset,int stride,int x,int y,int w,int h,boolean alpha){
        BufferedImage bitmap=new BufferedImage(w,h,alpha?BufferedImage.TYPE_INT_ARGB:BufferedImage.TYPE_INT_RGB);bitmap.setRGB(0,0,w,h,pixels,offset,stride);g.drawImage(bitmap,x,y,null);
    }
}
