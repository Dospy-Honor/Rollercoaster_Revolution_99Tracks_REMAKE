package javax.microedition.io;
import dev.honor.roller.bridge.MidpRuntime;
import dev.honor.roller.bridge.AccelerationConnection;
public final class Connector {
    private Connector(){}
    public static Connection open(String url){if(!"sensor:acceleration".equals(url))throw new IllegalArgumentException("Unsupported MIDP connection "+url);return new AccelerationConnection(MidpRuntime.platform().acceleration());}
}
