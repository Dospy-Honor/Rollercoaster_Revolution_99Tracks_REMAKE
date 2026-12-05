package dev.honor.roller;

import android.media.MediaPlayer;
import dev.honor.roller.bridge.Platform;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.media.Control;
import javax.microedition.media.Player;
import javax.microedition.media.PlayerListener;
import javax.microedition.media.control.VolumeControl;

final class AndroidPlayer implements Player,VolumeControl {
    private final MediaPlayer media=new MediaPlayer();
    private final File cache;
    private final Platform platform;
    private final List<PlayerListener> listeners=new ArrayList<>();
    private int state=UNREALIZED,loops=1,remaining=1;
    private boolean prepared;
    AndroidPlayer(InputStream input,File directory,Platform platform)throws IOException{
        this.platform=platform;cache=File.createTempFile("roller-audio-",".bin",directory);
        try(OutputStream output=new FileOutputStream(cache)){byte[] buffer=new byte[8192];int n;while((n=input.read(buffer))!=-1)output.write(buffer,0,n);}
        try(FileInputStream source=new FileInputStream(cache)){media.setDataSource(source.getFD());}
        catch(IOException|RuntimeException error){media.release();cache.delete();throw error;}
        media.setOnCompletionListener(player->platform.enqueue(()->{
            if(state==CLOSED)return;
            if(remaining>1){remaining--;media.seekTo(0);media.start();return;}
            state=PREFETCHED;event(PlayerListener.END_OF_MEDIA);
        },0));
        media.setOnErrorListener((player,what,extra)->{platform.enqueue(()->{if(state!=CLOSED){state=PREFETCHED;event(PlayerListener.ERROR);}},0);return true;});
    }
    public void realize(){if(state!=CLOSED)state=REALIZED;}
    public void prefetch(){if(state==CLOSED)return;if(!prepared){try{media.prepare();prepared=true;}catch(IOException error){throw new IllegalStateException("Cannot decode audio",error);}}state=PREFETCHED;}
    public void start(){if(state==CLOSED)return;if(!prepared)prefetch();remaining=loops;media.setLooping(loops==-1);media.start();state=STARTED;event(PlayerListener.STARTED);}
    public void stop(){if(state==CLOSED)return;if(prepared&&media.isPlaying())media.pause();state=prepared?PREFETCHED:REALIZED;event(PlayerListener.STOPPED);}
    public void close(){if(state==CLOSED)return;state=CLOSED;media.release();cache.delete();event(PlayerListener.CLOSED);}
    public int getState(){return state;}
    public long setMediaTime(long microseconds){if(prepared)media.seekTo((int)(microseconds/1000));return microseconds;}
    public void setLoopCount(int count){if(count==0)throw new IllegalArgumentException("loop count");loops=count;}
    public void addPlayerListener(PlayerListener listener){listeners.add(listener);}
    public Control getControl(String name){return name.endsWith("VolumeControl")?this:null;}
    public int setLevel(int level){int value=Math.max(0,Math.min(100,level));media.setVolume(value/100f,value/100f);return value;}
    private void event(String event){for(PlayerListener listener:new ArrayList<>(listeners))listener.playerUpdate(this,event,null);}
}
