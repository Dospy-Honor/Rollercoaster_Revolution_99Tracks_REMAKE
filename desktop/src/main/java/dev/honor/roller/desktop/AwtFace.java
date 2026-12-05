package dev.honor.roller.desktop;

import dev.honor.roller.bridge.TextFace;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class AwtFace implements TextFace {
    public final Font font;
    private final FontMetrics metrics;
    public AwtFace(int face,int style,int size){
        font=new Font(face==32?Font.MONOSPACED:Font.DIALOG,style&3,size==8?12:size==16?20:16);
        Graphics2D g=new BufferedImage(1,1,BufferedImage.TYPE_INT_ARGB).createGraphics();metrics=g.getFontMetrics(font);g.dispose();
    }
    public int width(String text){return metrics.stringWidth(text);}
    public int height(){return metrics.getHeight();}
    public int baseline(){return metrics.getAscent();}
}
