package javax.microedition.lcdui;

import dev.honor.roller.bridge.Painter;
import dev.honor.roller.bridge.PixelImage;
import dev.honor.roller.bridge.Transforms;

public final class Graphics {
    public static final int HCENTER=1, VCENTER=2, LEFT=4, RIGHT=8, TOP=16, BOTTOM=32, BASELINE=64;
    public static final int SOLID=0, DOTTED=1;
    private final Painter painter;
    private int tx,ty,cx,cy,cw,ch,color;
    private Font font;
    public Graphics(PixelImage target){painter=target.painter();cw=target.width();ch=target.height();font=Font.getDefaultFont();painter.clip(0,0,cw,ch);painter.color(0);}
    public void setColor(int rgb){color=rgb&0xffffff;painter.color(color);}
    public void setColor(int r,int g,int b){setColor((r<<16)|(g<<8)|b);}
    public int getColor(){return color;}
    public void setFont(Font f){font=f==null?Font.getDefaultFont():f;}
    public Font getFont(){return font;}
    public void setStrokeStyle(int style){painter.stroke(style==DOTTED);}
    public void translate(int x,int y){tx+=x;ty+=y;}
    public int getTranslateX(){return tx;}
    public int getTranslateY(){return ty;}
    public void setClip(int x,int y,int width,int height){cx=x+tx;cy=y+ty;cw=Math.max(0,width);ch=Math.max(0,height);painter.clip(cx,cy,cw,ch);}
    public void clipRect(int x,int y,int width,int height){int nx=Math.max(cx,x+tx),ny=Math.max(cy,y+ty);int ex=Math.min(cx+cw,x+tx+Math.max(0,width)),ey=Math.min(cy+ch,y+ty+Math.max(0,height));cx=nx;cy=ny;cw=Math.max(0,ex-nx);ch=Math.max(0,ey-ny);painter.clip(cx,cy,cw,ch);}
    public int getClipX(){return cx-tx;}public int getClipY(){return cy-ty;}public int getClipWidth(){return cw;}public int getClipHeight(){return ch;}
    public void fillRect(int x,int y,int width,int height){if(width>0&&height>0)painter.rect(x+tx,y+ty,width,height,true);}
    public void drawRect(int x,int y,int width,int height){if(width>=0&&height>=0)painter.rect(x+tx,y+ty,width,height,false);}
    public void drawLine(int x1,int y1,int x2,int y2){painter.line(x1+tx,y1+ty,x2+tx,y2+ty);}
    public void fillArc(int x,int y,int w,int h,int start,int sweep){if(w>0&&h>0)painter.arc(x+tx,y+ty,w,h,start,sweep);}
    private static int anchorX(int x,int width,int anchor){if((anchor&RIGHT)!=0)return x-width;if((anchor&HCENTER)!=0)return x-width/2;return x;}
    private static int anchorY(int y,int height,int anchor){if((anchor&BOTTOM)!=0)return y-height;if((anchor&VCENTER)!=0)return y-height/2;return y;}
    public void drawString(String text,int x,int y,int anchor){int baseline=(anchor&BASELINE)!=0?y:anchorY(y,font.getHeight(),anchor)+font.getBaselinePosition();painter.text(text,anchorX(x,font.stringWidth(text),anchor)+tx,baseline+ty,font.face);}
    public void drawChar(char ch,int x,int y,int anchor){drawString(String.valueOf(ch),x,y,anchor);}
    public void drawImage(Image image,int x,int y,int anchor){drawRegion(image,0,0,image.getWidth(),image.getHeight(),0,x,y,anchor);}
    public void drawRegion(Image image,int sx,int sy,int width,int height,int transform,int x,int y,int anchor){
        if(width<=0||height<=0)return;
        if(sx<0||sy<0||sx+width>image.getWidth()||sy+height>image.getHeight())throw new IllegalArgumentException("image region");
        int dw=Transforms.swapsAxes(transform)?height:width,dh=Transforms.swapsAxes(transform)?width:height;
        painter.image(image.pixels,sx,sy,width,height,transform,anchorX(x,dw,anchor)+tx,anchorY(y,dh,anchor)+ty);
    }
    public void drawRGB(int[] pixels,int offset,int stride,int x,int y,int width,int height,boolean alpha){if(width>0&&height>0)painter.rgb(pixels,offset,stride,x+tx,y+ty,width,height,alpha);}
}
