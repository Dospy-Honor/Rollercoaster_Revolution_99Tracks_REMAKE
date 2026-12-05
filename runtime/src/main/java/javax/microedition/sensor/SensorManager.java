package javax.microedition.sensor;
import dev.honor.roller.bridge.MidpRuntime;
public final class SensorManager {
    private SensorManager(){}
    public static SensorInfo[] findSensors(String quantity,String context){
        // This title detects availability using a null check rather than array length.
        if(!"acceleration".equals(quantity)||MidpRuntime.platform().acceleration()==null)return null;
        SensorInfo info=new SensorInfo(){
            public String getUrl(){return "sensor:acceleration";}
            public ChannelInfo[] getChannelInfos(){ChannelInfo channel=()->new MeasurementRange[]{new MeasurementRange(-1000,1000)};return new ChannelInfo[]{channel,channel,channel};}
        };
        return new SensorInfo[]{info};
    }
}
