package javax.microedition.lcdui;
import dev.honor.roller.bridge.MidpRuntime;
import javax.microedition.midlet.MIDlet;
public final class Display {
    private static final Display INSTANCE=new Display();
    private Displayable current;
    private Display(){}
    public static Display getDisplay(MIDlet midlet){return INSTANCE;}
    public void setCurrent(Displayable next){if(current instanceof Canvas)((Canvas)current).hideNotify();current=next;if(next instanceof Canvas)((Canvas)next).showNotify();}
    public Displayable getCurrent(){return current;}
    public void callSerially(Runnable task){MidpRuntime.platform().enqueue(task,MidpRuntime.FRAME_MILLIS);}
    public boolean vibrate(int milliseconds){return MidpRuntime.platform().vibrate(milliseconds);}
}
