package dev.honor.roller.desktop;

import dev.honor.roller.bridge.MidpRuntime;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.rms.RecordStore;

public final class BridgeChecks {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    private static int[] pixels(Image image){int[] out=new int[image.getWidth()*image.getHeight()];image.getRGB(out,0,image.getWidth(),0,0,image.getWidth(),image.getHeight());return out;}
    public static void main(String[] args)throws Exception{
        File save=Files.createTempDirectory("roller-rms-test-").toFile();
        try{
            MidpRuntime.install(new DesktopPlatform(save));
            Image blank=Image.createImage(3,3);for(int color:pixels(blank))check(color==0xffffffff,"MIDP mutable images start white");
            Image source=Image.createImage(2,3);source.getGraphics().drawRGB(new int[]{0xffff0000,0xff00ff00,0xff0000ff,0xffffff00,0xffff00ff,0xff00ffff},0,2,0,0,2,3,true);
            int[][] expected={{0,1,2,3,4,5},{4,5,2,3,0,1},{1,0,3,2,5,4},{5,4,3,2,1,0},{0,2,4,1,3,5},{4,2,0,5,3,1},{1,3,5,0,2,4},{5,3,1,4,2,0}};
            int[] sourcePixels=pixels(source);
            for(int transform=0;transform<8;transform++){
                int w=transform<4?2:3,h=transform<4?3:2;Image target=Image.createImage(w,h);target.getGraphics().drawRegion(source,0,0,2,3,transform,0,0,0);int[] actual=pixels(target);
                for(int i=0;i<actual.length;i++)check(actual[i]==sourcePixels[expected[transform][i]],"MIDP transform "+transform+" pixel "+i);
            }
            Image clip=Image.createImage(4,4);Graphics g=clip.getGraphics();g.translate(1,1);g.setClip(0,0,2,2);g.clipRect(1,0,2,2);g.setColor(0);g.fillRect(-9,-9,20,20);int[] cp=pixels(clip);
            for(int y=0;y<4;y++)for(int x=0;x<4;x++)check(cp[y*4+x]==(x==2&&(y==1||y==2)?0xff000000:0xffffffff),"Translated clip at "+x+","+y);
            check(g.getClipX()==1&&g.getClipY()==0&&g.getClipWidth()==1&&g.getClipHeight()==2,"Clip coordinates remain relative to translation");
            Image anchored=Image.createImage(5,5);anchored.getGraphics().drawImage(source,5,5,Graphics.RIGHT|Graphics.BOTTOM);check(pixels(anchored)[4*5+4]==sourcePixels[5],"Bottom-right image anchor");
            Image alpha=Image.createImage(1,1);alpha.getGraphics().drawRGB(new int[]{0x00ff0000},0,1,0,0,1,1,true);check(pixels(alpha)[0]==0xffffffff,"Transparent RGB leaves destination unchanged");alpha.getGraphics().drawRGB(new int[]{0x00ff0000},0,1,0,0,1,1,false);check(pixels(alpha)[0]==0xffff0000,"Opaque RGB ignores source alpha");
            RecordStore store=RecordStore.openRecordStore("../../original progress",true);check(store.addRecord(new byte[]{9,1,2,3,9},1,3)==1,"Record IDs start at one");store.addRecord(new byte[]{4,5},0,2);store.closeRecordStore();
            store=RecordStore.openRecordStore("../../original progress",false);check(Arrays.equals(store.getRecord(1),new byte[]{1,2,3}),"Progress survives reopen");check(Arrays.equals(store.getRecord(2),new byte[]{4,5}),"Multiple records survive reopen");byte[] copy=store.getRecord(1);copy[0]=99;check(store.getRecord(1)[0]==1,"Save reads return a defensive copy");store.closeRecordStore();
            File[] saves=save.listFiles();check(saves!=null&&saves.length==1&&saves[0].getParentFile().equals(save),"Record names cannot escape the private save directory");RecordStore.deleteRecordStore("../../original progress");check(save.list().length==0,"Progress reset deletes persisted data");
            System.out.println("PASS: "+checks+" bridge checks (8 transforms, alpha, anchors, translated clips, persistent RMS).");
        }finally{File[] files=save.listFiles();if(files!=null)for(File file:files)file.delete();save.delete();}
    }
}
