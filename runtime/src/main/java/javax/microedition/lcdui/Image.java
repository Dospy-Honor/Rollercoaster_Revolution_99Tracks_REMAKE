package javax.microedition.lcdui;

import dev.honor.roller.bridge.MidpRuntime;
import dev.honor.roller.bridge.PixelImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class Image {
    public final PixelImage pixels;
    private final boolean mutable;
    private Image(PixelImage pixels,boolean mutable) { this.pixels=pixels;this.mutable=mutable; }
    public static Image createImage(int width,int height) {
        if(width<=0 || height<=0)throw new IllegalArgumentException("image dimensions");
        Image image=new Image(MidpRuntime.platform().createImage(width,height),true);
        Graphics g=image.getGraphics();g.setColor(0xffffff);g.fillRect(0,0,width,height);
        return image;
    }
    public static Image createImage(String name) throws IOException {
        try(InputStream input=MidpRuntime.resource(name)) {
            if(input==null)throw new IOException("Missing resource "+name);
            return new Image(MidpRuntime.platform().decodeImage(input),false);
        }
    }
    public static Image createImage(byte[] data,int offset,int length) {
        try(InputStream input=new ByteArrayInputStream(data,offset,length)) {
            return new Image(MidpRuntime.platform().decodeImage(input),false);
        }catch(IOException error){throw new IllegalArgumentException("Invalid image",error);}
    }
    public int getWidth(){return pixels.width();}
    public int getHeight(){return pixels.height();}
    public boolean isMutable(){return mutable;}
    public Graphics getGraphics(){if(!mutable)throw new IllegalStateException("immutable image");return new Graphics(pixels);}
    public void getRGB(int[] target,int offset,int stride,int x,int y,int width,int height){pixels.getRGB(target,offset,stride,x,y,width,height);}
}
