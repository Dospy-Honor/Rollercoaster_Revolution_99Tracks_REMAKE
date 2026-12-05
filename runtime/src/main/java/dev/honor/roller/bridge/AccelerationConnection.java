package dev.honor.roller.bridge;
import javax.microedition.sensor.*;
public final class AccelerationConnection implements SensorConnection {
    private final SensorFeed feed;
    public AccelerationConnection(SensorFeed feed){if(feed==null)throw new IllegalStateException("No accelerometer");this.feed=feed;}
    public void setDataListener(DataListener listener,int size){feed.start((x,y,z)->listener.dataReceived(this,new Data[]{()->new int[]{x},()->new int[]{y},()->new int[]{z}},false));}
    public void removeDataListener(){feed.stop();}
    public void close(){feed.stop();}
}
