package javax.microedition.sensor;
import javax.microedition.io.Connection;
public interface SensorConnection extends Connection {
    void setDataListener(DataListener listener,int size);
    void removeDataListener();
}
