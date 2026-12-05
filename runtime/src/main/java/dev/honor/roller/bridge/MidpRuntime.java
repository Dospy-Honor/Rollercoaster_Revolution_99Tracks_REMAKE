package dev.honor.roller.bridge;

import java.util.Locale;
import javax.microedition.midlet.MIDlet;

public final class MidpRuntime {
    public static final int WIDTH = 640;
    public static final int HEIGHT = 360;
    public static final int FRAME_MILLIS = 40;
    private static Platform platform;
    private static MIDlet midlet;
    private static ClassLoader gameLoader=MidpRuntime.class.getClassLoader();
    private MidpRuntime() {}
    public static void install(Platform target) {
        if (target == null) throw new NullPointerException("platform");
        platform = target;
        System.setProperty("microedition.locale", Locale.getDefault().toLanguageTag());
        System.setProperty("microedition.platform", "Roller Android bridge");
    }
    public static Platform platform() {
        if (platform == null) throw new IllegalStateException("Install platform before loading DCRoller");
        return platform;
    }
    public static MIDlet start() throws Exception {
        return start(gameLoader);
    }
    public static MIDlet start(ClassLoader loader) throws Exception {
        gameLoader=loader;
        midlet = (MIDlet) Class.forName("DCRoller",true,loader).getDeclaredConstructor().newInstance();
        midlet.bridgeStart();
        return midlet;
    }
    public static MIDlet midlet() { return midlet; }
    public static java.io.InputStream resource(String name){return gameLoader.getResourceAsStream(name.startsWith("/")?name.substring(1):name);}
}
