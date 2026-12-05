package dev.honor.roller;

import android.content.Context;
import android.net.Uri;
import com.android.dx.command.dexer.Main;
import dalvik.system.DexClassLoader;
import java.io.*;
import java.security.MessageDigest;
import java.util.Enumeration;
import java.util.zip.*;

/** Converts the selected, hash-verified title locally; no original code is distributed. */
final class GameImporter {
    private static final String EXPECTED="d48d69fbcfcce27be07e67ff830e8d51fe56470d3054a4d832d6baf349d8a7be";
    private static final long MAX_BYTES=8*1024*1024;
    private final Context context;
    GameImporter(Context context){this.context=context;}
    private File source(){return new File(context.getFilesDir(),"original.jar");}
    private File compiled(){return new File(context.getCodeCacheDir(),"roller-game-v1.jar");}
    boolean hasGame(){return source().isFile();}
    void importFrom(Uri uri)throws Exception{
        File staging=new File(context.getFilesDir(),"incoming.jar");
        try{
            try(InputStream in=context.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(staging)){
                if(in==null)throw new IOException("无法读取所选文件");copy(in,out,MAX_BYTES);
            }
            verify(staging);
            File target=source();if(target.exists()&&!target.delete())throw new IOException("无法替换原包");if(!staging.renameTo(target))throw new IOException("无法保存原包");
            File compiled=compiled();if(compiled.exists()&&!compiled.delete())throw new IOException("无法清理旧转换结果");
        }finally{if(staging.exists())staging.delete();}
    }
    ClassLoader loader()throws Exception{
        verify(source());File output=compiled();
        // Always recreate the executable container, including after app upgrades.
        if(output.exists()&&!output.delete())throw new IOException("无法更新转换结果");
        File dex=new File(context.getCacheDir(),"roller-classes.dex");if(dex.exists()&&!dex.delete())throw new IOException("无法清理临时转换文件");
        try{
            Main.Arguments args=new Main.Arguments();args.fileNames=new String[]{source().getAbsolutePath()};args.outName=dex.getAbsolutePath();args.minSdkVersion=26;args.numThreads=1;args.optimize=true;args.makeOptionsObjects();
            int result=Main.run(args);if(result!=0||!dex.isFile())throw new IOException("原包转换失败，错误码 "+result);
            try(FileOutputStream raw=new FileOutputStream(output)){
                // Android 14+ requires this before writing dynamically loaded code.
                if(!output.setReadOnly())throw new IOException("无法设置转换结果为只读");
                try(ZipOutputStream out=new ZipOutputStream(raw);ZipFile jar=new ZipFile(source())){
                    out.putNextEntry(new ZipEntry("classes.dex"));try(InputStream in=new FileInputStream(dex)){copy(in,out,MAX_BYTES);}out.closeEntry();
                    Enumeration<? extends ZipEntry> entries=jar.entries();
                    while(entries.hasMoreElements()){
                        ZipEntry entry=entries.nextElement();String name=entry.getName();
                        if(entry.isDirectory()||name.endsWith(".class")||name.equals("classes.dex"))continue;
                        if(name.startsWith("/")||name.contains(".."))throw new IOException("无效资源路径");
                        out.putNextEntry(new ZipEntry(name));try(InputStream in=jar.getInputStream(entry)){copy(in,out,MAX_BYTES);}out.closeEntry();
                    }
                }
            }
            return new DexClassLoader(output.getAbsolutePath(),context.getCodeCacheDir().getAbsolutePath(),null,context.getClassLoader());
        }catch(Exception error){if(output.exists())output.delete();throw error;}
        finally{if(dex.exists())dex.delete();Main.clearInternTables();}
    }
    private static void verify(File file)throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(file)){byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)digest.update(buffer,0,n);}
        StringBuilder hex=new StringBuilder();for(byte value:digest.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",value&255));
        if(!EXPECTED.contentEquals(hex))throw new IOException("请选择本项目对应的 S60v5 版 1.1.17 原包。所选文件版本或内容不同。");
    }
    private static void copy(InputStream in,OutputStream out,long maximum)throws IOException{
        byte[] buffer=new byte[8192];long total=0;int n;while((n=in.read(buffer))!=-1){total+=n;if(total>maximum)throw new IOException("文件超过允许大小");out.write(buffer,0,n);}
    }
}
