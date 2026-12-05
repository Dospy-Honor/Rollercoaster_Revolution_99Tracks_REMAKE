package dev.honor.roller.bridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.microedition.media.Player;

/** Platform services used by the small MIDP compatibility layer. */
public interface Platform {
    PixelImage createImage(int width, int height);
    PixelImage decodeImage(InputStream input) throws IOException;
    TextFace font(int face, int style, int size);
    void enqueue(Runnable task, long delayMillis);
    void present(PixelImage frame);
    File storageDirectory();
    Player player(InputStream input, String type) throws IOException;
    boolean vibrate(int milliseconds);
    void openUrl(String url);
    void finish();
    default SensorFeed acceleration(){return null;}
}
