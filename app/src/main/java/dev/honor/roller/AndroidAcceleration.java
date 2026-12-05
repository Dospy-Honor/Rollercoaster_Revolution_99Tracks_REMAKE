package dev.honor.roller;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Surface;
import dev.honor.roller.bridge.SensorFeed;

final class AndroidAcceleration implements SensorFeed,SensorEventListener {
    private final Activity activity;
    private final AndroidPlatform platform;
    private final SensorManager manager;
    private final Sensor sensor;
    private Sink sink;
    private boolean suspended;
    private float filteredX,filteredY,filteredZ;
    AndroidAcceleration(Activity activity,AndroidPlatform platform){this.activity=activity;this.platform=platform;manager=(SensorManager)activity.getSystemService(Activity.SENSOR_SERVICE);sensor=manager==null?null:manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);}
    boolean available(){return sensor!=null;}
    public void start(Sink sink){stop();this.sink=sink;filteredX=filteredY=filteredZ=0;if(!suspended)manager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_GAME,platform.handler);}
    public void stop(){manager.unregisterListener(this);sink=null;}
    void suspend(){suspended=true;manager.unregisterListener(this);}
    void resume(){suspended=false;if(sink!=null)manager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_GAME,platform.handler);}
    public void onAccuracyChanged(Sensor sensor,int accuracy){}
    public void onSensorChanged(SensorEvent event){
        if(sink==null)return;
        float x=event.values[0],y=event.values[1],z=event.values[2],screenX=x,screenY=y;
        switch(activity.getWindowManager().getDefaultDisplay().getRotation()){
            case Surface.ROTATION_90:screenX=-y;screenY=x;break;
            case Surface.ROTATION_180:screenX=-x;screenY=-y;break;
            case Surface.ROTATION_270:screenX=y;screenY=-x;break;
        }
        filteredX=0.75f*filteredX+0.25f*screenX;filteredY=0.75f*filteredY+0.25f*screenY;filteredZ=0.75f*filteredZ+0.25f*z;
        sink.sample(Math.round(filteredX*1000/SensorManager.GRAVITY_EARTH),Math.round(filteredY*1000/SensorManager.GRAVITY_EARTH),Math.round(filteredZ*1000/SensorManager.GRAVITY_EARTH));
    }
}
