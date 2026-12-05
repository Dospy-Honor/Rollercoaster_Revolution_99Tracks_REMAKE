package javax.microedition.media;
import dev.honor.roller.bridge.MidpRuntime;
import java.io.IOException;
import java.io.InputStream;
public final class Manager {
    private Manager(){}
    public static Player createPlayer(InputStream input,String type) throws IOException{return MidpRuntime.platform().player(input,type);}
}
