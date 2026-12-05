package dev.honor.roller.desktop;

import dev.honor.roller.bridge.*;
import java.io.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

public final class DesktopPlatform implements Platform {
    private static final class Pending implements Comparable<Pending>{
        final long due,order;final Runnable task;
        Pending(long due,long order,Runnable task){this.due=due;this.order=order;this.task=task;}
        public int compareTo(Pending other){int c=Long.compare(due,other.due);return c==0?Long.compare(order,other.order):c;}
    }
    private final PriorityQueue<Pending> pending=new PriorityQueue<>();
    private final File storage;
    private long sequence;
    private final Map<String,TextFace> fonts=new HashMap<>();
    public volatile AwtImage frame;
    public int frames;
    public boolean finished;
    public DesktopPlatform(File storage){this.storage=storage;}
    public PixelImage createImage(int w,int h){return new AwtImage(new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB));}
    public PixelImage decodeImage(InputStream input)throws IOException{BufferedImage image=ImageIO.read(input);if(image==null)throw new IOException("Unsupported PNG");return new AwtImage(image);}
    public TextFace font(int face,int style,int size){String key=face+":"+style+":"+size;TextFace result=fonts.get(key);if(result==null){result=new AwtFace(face,style,size);fonts.put(key,result);}return result;}
    public synchronized void enqueue(Runnable task,long delay){pending.add(new Pending(System.nanoTime()+delay*1000000L,sequence++,task));}
    public void present(PixelImage image){frame=(AwtImage)image;frames++;}
    public File storageDirectory(){return storage;}
    public Player player(InputStream input,String type)throws IOException{return new SilentPlayer(input);}
    public boolean vibrate(int ms){return false;}
    public void openUrl(String url){System.out.println("External URL requested: "+url);}
    public void finish(){finished=true;}
    public void pump(long milliseconds)throws InterruptedException{
        long until=System.nanoTime()+milliseconds*1000000L;
        while(!finished&&System.nanoTime()<until){Pending next;
            synchronized(this){next=pending.peek();if(next!=null&&next.due<=System.nanoTime())pending.poll();else next=null;}
            if(next!=null)next.task.run();else Thread.sleep(2);
        }
    }
    private final class SilentPlayer implements Player,VolumeControl{
        private int state=UNREALIZED,loops=1;private final List<PlayerListener> listeners=new ArrayList<>();private int generation;private long duration=1500;
        SilentPlayer(InputStream input)throws IOException{
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;while((n=input.read(buffer))!=-1)out.write(buffer,0,n);
            byte[] bytes=out.toByteArray();if(bytes.length>44&&bytes[0]=='R'&&bytes[1]=='I'){long rate=(bytes[28]&255L)|((bytes[29]&255L)<<8)|((bytes[30]&255L)<<16)|((bytes[31]&255L)<<24);if(rate>0)duration=Math.max(1,(bytes.length-44)*1000L/rate);}
        }
        public void realize(){state=REALIZED;}public void prefetch(){state=PREFETCHED;}
        public void start(){state=STARTED;int token=++generation;event(PlayerListener.STARTED);if(loops!=-1)enqueue(()->{if(token==generation&&state==STARTED){state=PREFETCHED;event(PlayerListener.END_OF_MEDIA);}},duration*Math.max(1,loops));}
        public void stop(){generation++;state=PREFETCHED;event(PlayerListener.STOPPED);}public void close(){generation++;state=CLOSED;}
        public int getState(){return state;}public long setMediaTime(long value){return value;}public void setLoopCount(int count){loops=count;}
        public void addPlayerListener(PlayerListener listener){listeners.add(listener);}public Control getControl(String name){return name.endsWith("VolumeControl")?this:null;}
        public int setLevel(int level){return Math.max(0,Math.min(100,level));}
        private void event(String event){for(PlayerListener listener:new ArrayList<>(listeners))listener.playerUpdate(this,event,null);}
    }
}
