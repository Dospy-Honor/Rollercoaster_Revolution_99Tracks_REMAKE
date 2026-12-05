package dev.honor.roller;

import android.graphics.Paint;
import android.graphics.Typeface;
import dev.honor.roller.bridge.TextFace;

final class AndroidFace implements TextFace {
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int height,baseline;
    AndroidFace(int face,int style,int size){
        int androidStyle=(style&1)!=0?((style&2)!=0?Typeface.BOLD_ITALIC:Typeface.BOLD):((style&2)!=0?Typeface.ITALIC:Typeface.NORMAL);
        paint.setTypeface(Typeface.create(face==32?Typeface.MONOSPACE:Typeface.DEFAULT,androidStyle));
        paint.setTextSize(size==8?12:size==16?20:16);
        paint.setUnderlineText((style&4)!=0);
        Paint.FontMetricsInt fm=paint.getFontMetricsInt();baseline=-fm.top;height=fm.bottom-fm.top;
    }
    public int width(String text){return Math.round(paint.measureText(text));}
    public int height(){return height;}
    public int baseline(){return baseline;}
}
