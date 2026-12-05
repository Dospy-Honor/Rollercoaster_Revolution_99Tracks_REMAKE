package javax.microedition.lcdui;

import dev.honor.roller.bridge.MidpRuntime;

public abstract class Canvas extends Displayable {
    public static final int UP=1,LEFT=2,RIGHT=5,DOWN=6,FIRE=8;
    private Image backBuffer;
    private boolean dirty;
    protected abstract void paint(Graphics graphics);
    protected void keyPressed(int key){}protected void keyReleased(int key){}protected void keyRepeated(int key){}
    protected void pointerPressed(int x,int y){}protected void pointerReleased(int x,int y){}protected void pointerDragged(int x,int y){}
    protected void showNotify(){}protected void hideNotify(){}
    public final void setFullScreenMode(boolean fullscreen){}
    public final boolean hasPointerEvents(){return true;}
    public final boolean hasPointerMotionEvents(){return true;}
    public final int getGameAction(int key){switch(key){case -1:case '2':return UP;case -2:case '8':return DOWN;case -3:case '4':return LEFT;case -4:case '6':return RIGHT;case -5:case '5':return FIRE;default:return 0;}}
    public final void repaint(){dirty=true;}
    public final void serviceRepaints(){if(!dirty)return;dirty=false;if(backBuffer==null)backBuffer=Image.createImage(getWidth(),getHeight());paint(backBuffer.getGraphics());MidpRuntime.platform().present(backBuffer.pixels);}
    public final void bridgePointer(int kind,int x,int y){if(kind==0)pointerPressed(x,y);else if(kind==1)pointerReleased(x,y);else pointerDragged(x,y);}
    public final void bridgeKey(int key,boolean pressed){if(pressed)keyPressed(key);else keyReleased(key);}
}
