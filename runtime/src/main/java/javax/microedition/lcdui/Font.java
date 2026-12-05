package javax.microedition.lcdui;

import dev.honor.roller.bridge.MidpRuntime;
import dev.honor.roller.bridge.TextFace;

public final class Font {
    public static final int FACE_SYSTEM=0, FACE_MONOSPACE=32, FACE_PROPORTIONAL=64;
    public static final int STYLE_PLAIN=0, STYLE_BOLD=1, STYLE_ITALIC=2, STYLE_UNDERLINED=4;
    public static final int SIZE_SMALL=8, SIZE_MEDIUM=0, SIZE_LARGE=16;
    public final TextFace face;
    private Font(int face, int style, int size) { this.face=MidpRuntime.platform().font(face,style,size); }
    public static Font getFont(int face, int style, int size) { return new Font(face,style,size); }
    public static Font getDefaultFont() { return getFont(0,0,0); }
    public int getHeight() { return face.height(); }
    public int getBaselinePosition() { return face.baseline(); }
    public int charWidth(char ch) { return stringWidth(String.valueOf(ch)); }
    public int stringWidth(String text) { return face.width(text); }
    public int charsWidth(char[] text,int offset,int length) { return stringWidth(new String(text,offset,length)); }
    public int substringWidth(String text,int offset,int length) { return stringWidth(text.substring(offset,offset+length)); }
}
