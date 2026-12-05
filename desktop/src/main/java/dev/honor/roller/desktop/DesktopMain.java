package dev.honor.roller.desktop;

import dev.honor.roller.bridge.MidpRuntime;
import java.io.File;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;

/** Runs the same original classes against Java2D; no Android SDK required. */
public final class DesktopMain {
    private static Canvas canvas(){return (Canvas)Display.getDisplay(MidpRuntime.midlet()).getCurrent();}
    public static void main(String[] args)throws Exception{
        boolean headless=args.length>0&&args[0].equals("--headless");
        File output=new File(args.length>1?args[1]:"build/desktop/boot.png");
        DesktopPlatform platform=new DesktopPlatform(new File("build/desktop/saves"));MidpRuntime.install(platform);
        if(headless){
            MidpRuntime.start();platform.pump(6500);
            for(int i=2;i<args.length;i++){
                String[] fields=args[i].split(":");
                if(fields[0].equals("tap")){canvas().bridgePointer(0,Integer.parseInt(fields[1]),Integer.parseInt(fields[2]));platform.pump(80);canvas().bridgePointer(1,Integer.parseInt(fields[1]),Integer.parseInt(fields[2]));platform.pump(800);}
                else if(fields[0].equals("key")){int key=Integer.parseInt(fields[1]);canvas().bridgeKey(key,true);platform.pump(80);canvas().bridgeKey(key,false);platform.pump(800);}
                else if(fields[0].equals("wait"))platform.pump(Long.parseLong(fields[1]));
                else if(fields[0].equals("hold")){int x=Integer.parseInt(fields[1]),y=Integer.parseInt(fields[2]);canvas().bridgePointer(0,x,y);platform.pump(Long.parseLong(fields[3]));canvas().bridgePointer(1,x,y);platform.pump(40);}
                else if(fields[0].equals("snap")){File snapshot=new File(output.getAbsoluteFile().getParentFile(),fields[1]+".png");if(platform.frame!=null)ImageIO.write(platform.frame.bitmap,"png",snapshot);}
            }
            if(platform.frame==null)throw new IllegalStateException("Game produced no frames");
            output.getAbsoluteFile().getParentFile().mkdirs();ImageIO.write(platform.frame.bitmap,"png",output);
            if(Boolean.getBoolean("roller.probe")){
                Object game=MidpRuntime.midlet();
                for(java.lang.reflect.Field field:game.getClass().getDeclaredFields()){field.setAccessible(true);Object value=field.get(game);System.out.println("GAME "+field.getName()+":"+field.getType().getName()+"="+value);if(value!=null&&field.getType().getName().equals("x")){for(java.lang.reflect.Field nested:field.getType().getDeclaredFields()){nested.setAccessible(true);if(nested.getType().isPrimitive())System.out.println("  STATE "+nested.getName()+":"+nested.getType().getName()+"="+nested.get(value));}}}
                for(java.util.Map.Entry<Thread,StackTraceElement[]> entry:Thread.getAllStackTraces().entrySet())if(!entry.getKey().isDaemon()&&entry.getKey()!=Thread.currentThread()){System.out.println("THREAD "+entry.getKey());for(StackTraceElement element:entry.getValue())System.out.println("  "+element);}
            }
            System.out.println("Rendered "+platform.frames+" original-game frames to "+output.getAbsolutePath());return;
        }
        ConcurrentLinkedQueue<Runnable> inputs=new ConcurrentLinkedQueue<>();
        JPanel panel=new JPanel(){protected void paintComponent(java.awt.Graphics g){super.paintComponent(g);AwtImage frame=platform.frame;if(frame!=null){double s=Math.min(getWidth()/(double)MidpRuntime.WIDTH,getHeight()/(double)MidpRuntime.HEIGHT);int w=(int)(MidpRuntime.WIDTH*s),h=(int)(MidpRuntime.HEIGHT*s);g.drawImage(frame.bitmap,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);}}};
        panel.setBackground(Color.BLACK);panel.setPreferredSize(new Dimension(960,540));panel.setFocusable(true);
        MouseAdapter mouse=new MouseAdapter(){
            void send(MouseEvent e,int kind){double s=Math.min(panel.getWidth()/(double)MidpRuntime.WIDTH,panel.getHeight()/(double)MidpRuntime.HEIGHT);int x=(int)((e.getX()-(panel.getWidth()-MidpRuntime.WIDTH*s)/2)/s),y=(int)((e.getY()-(panel.getHeight()-MidpRuntime.HEIGHT*s)/2)/s);inputs.add(()->{if(canvas()!=null)canvas().bridgePointer(kind,x,y);});}
            public void mousePressed(MouseEvent e){send(e,0);}public void mouseReleased(MouseEvent e){send(e,1);}public void mouseDragged(MouseEvent e){send(e,2);}
        };panel.addMouseListener(mouse);panel.addMouseMotionListener(mouse);
        panel.addKeyListener(new KeyAdapter(){int map(KeyEvent e){switch(e.getKeyCode()){case KeyEvent.VK_UP:return -1;case KeyEvent.VK_DOWN:return -2;case KeyEvent.VK_LEFT:return -3;case KeyEvent.VK_RIGHT:return -4;case KeyEvent.VK_ENTER:return -5;case KeyEvent.VK_ESCAPE:return -7;default:return e.getKeyChar();}}void send(KeyEvent e,boolean down){int key=map(e);inputs.add(()->{if(canvas()!=null)canvas().bridgeKey(key,down);});}public void keyPressed(KeyEvent e){send(e,true);}public void keyReleased(KeyEvent e){send(e,false);}});
        SwingUtilities.invokeAndWait(()->{JFrame window=new JFrame("Rollercoaster Revolution — desktop validation");window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);window.addWindowListener(new WindowAdapter(){public void windowClosed(WindowEvent e){platform.finished=true;}});window.setContentPane(panel);window.pack();window.setLocationRelativeTo(null);window.setVisible(true);panel.requestFocusInWindow();});
        MidpRuntime.start();while(!platform.finished){Runnable input;while((input=inputs.poll())!=null)input.run();platform.pump(10);panel.repaint();}
        MidpRuntime.midlet().bridgeDestroy();System.exit(0);
    }
}
