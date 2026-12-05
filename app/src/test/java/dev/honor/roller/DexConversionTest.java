package dev.honor.roller;

import com.android.dx.command.dexer.Main;
import java.nio.file.*;
import java.util.jar.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class DexConversionTest {
    @Test public void java8ClassCanBeConvertedForOnDeviceImport()throws Exception{
        Path directory=Files.createTempDirectory("roller-dx-test-");
        try{
            Path source=directory.resolve("Probe.java");Files.write(source,"public class Probe { public int sum(int a,int b){return a+b;} }".getBytes("UTF-8"));
            String javac=Paths.get(System.getProperty("java.home"),"bin","javac").toString();
            assertEquals(0,new ProcessBuilder(javac,"--release","8",source.toString()).inheritIO().start().waitFor());
            Path jar=directory.resolve("probe.jar");try(JarOutputStream out=new JarOutputStream(Files.newOutputStream(jar))){out.putNextEntry(new JarEntry("Probe.class"));Files.copy(directory.resolve("Probe.class"),out);out.closeEntry();}
            Path dex=directory.resolve("classes.dex");Main.Arguments arguments=new Main.Arguments();arguments.fileNames=new String[]{jar.toString()};arguments.outName=dex.toString();arguments.minSdkVersion=26;arguments.numThreads=1;arguments.makeOptionsObjects();
            assertEquals(0,Main.run(arguments));byte[] bytes=Files.readAllBytes(dex);assertTrue(bytes.length>112);assertEquals('d',bytes[0]);assertEquals('e',bytes[1]);assertEquals('x',bytes[2]);
        }finally{Main.clearInternTables();try(java.util.stream.Stream<Path> files=Files.walk(directory)){files.sorted(java.util.Comparator.reverseOrder()).forEach(path->{try{Files.delete(path);}catch(Exception ignored){}});}}
    }
}
