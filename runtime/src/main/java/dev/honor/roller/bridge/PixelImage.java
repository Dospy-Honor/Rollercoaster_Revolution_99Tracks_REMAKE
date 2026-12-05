package dev.honor.roller.bridge;

public interface PixelImage {
    int width();
    int height();
    Painter painter();
    void getRGB(int[] target, int offset, int stride, int x, int y, int width, int height);
}
