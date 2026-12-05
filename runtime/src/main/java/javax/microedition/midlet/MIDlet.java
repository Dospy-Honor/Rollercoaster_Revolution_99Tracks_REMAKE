package javax.microedition.midlet;

import dev.honor.roller.bridge.MidpRuntime;
import java.io.InputStream;
import java.util.jar.Manifest;
import java.util.Properties;

public abstract class MIDlet {
    protected abstract void startApp() throws MIDletStateChangeException;
    protected abstract void pauseApp();
    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;
    public final void bridgeStart() throws MIDletStateChangeException { startApp(); }
    public final void bridgePause() { pauseApp(); }
    public final void bridgeDestroy() throws MIDletStateChangeException { destroyApp(true); }
    public final String getAppProperty(String name) {
        try (InputStream input = getClass().getResourceAsStream("/roller-original.properties")) {
            if (input != null) { Properties properties=new Properties();properties.load(input);return properties.getProperty(name); }
        } catch (Exception error) { throw new IllegalStateException("Invalid original game properties",error); }
        try (InputStream input = getClass().getResourceAsStream("/META-INF/MANIFEST.MF")) {
            return input == null ? null : new Manifest(input).getMainAttributes().getValue(name);
        } catch (Exception error) { return null; }
    }
    public final void notifyDestroyed() { MidpRuntime.platform().finish(); }
    public final void notifyPaused() {}
    public final void resumeRequest() { MidpRuntime.platform().enqueue(() -> {
        try { startApp(); } catch (Exception error) { throw new RuntimeException(error); }
    }, 0); }
    public final boolean platformRequest(String url) { MidpRuntime.platform().openUrl(url); return false; }
}
