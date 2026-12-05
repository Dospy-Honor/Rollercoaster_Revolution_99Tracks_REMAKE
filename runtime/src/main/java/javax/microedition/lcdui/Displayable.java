package javax.microedition.lcdui;
import dev.honor.roller.bridge.MidpRuntime;
public abstract class Displayable {
    public int getWidth(){return MidpRuntime.WIDTH;}
    public int getHeight(){return MidpRuntime.HEIGHT;}
}
