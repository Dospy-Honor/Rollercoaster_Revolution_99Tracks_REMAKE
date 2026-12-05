package dev.honor.roller.bridge;

public interface Painter {
    void clip(int x, int y, int width, int height);
    void color(int rgb);
    void stroke(boolean dotted);
    void line(int x1, int y1, int x2, int y2);
    void rect(int x, int y, int width, int height, boolean fill);
    void arc(int x, int y, int width, int height, int start, int sweep);
    void text(String text, int x, int baseline, TextFace font);
    void image(PixelImage image, int sx, int sy, int width, int height, int transform, int x, int y);
    void rgb(int[] pixels, int offset, int stride, int x, int y, int width, int height, boolean alpha);
}
