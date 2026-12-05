package dev.honor.roller.bridge;
public interface SensorFeed {
    interface Sink {void sample(int x,int y,int z);}
    void start(Sink sink);
    void stop();
}
