package javax.microedition.rms;

import dev.honor.roller.bridge.MidpRuntime;
import java.io.*;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;

public final class RecordStore {
    private static final int MAGIC=0x524d5331;
    private final File file;
    private final ArrayList<byte[]> records=new ArrayList<>();
    private boolean closed;
    private static File path(String name)throws Exception{
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(name.getBytes("UTF-8"));StringBuilder hex=new StringBuilder();
        for(byte value:digest)hex.append(String.format(java.util.Locale.ROOT,"%02x",value&255));
        File dir=MidpRuntime.platform().storageDirectory();if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create save directory");
        return new File(dir,hex+".rms");
    }
    private RecordStore(File file)throws IOException{
        this.file=file;if(!file.exists())return;
        try(DataInputStream in=new DataInputStream(new FileInputStream(file))){
            if(in.readInt()!=MAGIC)throw new IOException("Invalid save header");int count=in.readInt();if(count<0||count>10000)throw new IOException("Invalid record count");
            for(int i=0;i<count;i++){int size=in.readInt();if(size<0||size>16*1024*1024)throw new IOException("Invalid record size");byte[] data=new byte[size];in.readFully(data);records.add(data);}
        }
    }
    public static synchronized RecordStore openRecordStore(String name,boolean create)throws RecordStoreException{
        try{File file=path(name);if(!file.exists()&&!create)throw new FileNotFoundException(name);return new RecordStore(file);}catch(Exception e){throw new RecordStoreException("Open save "+name,e);}
    }
    public static synchronized void deleteRecordStore(String name)throws RecordStoreException{
        try{File file=path(name);if(file.exists()&&!file.delete())throw new IOException("Cannot delete save");}catch(Exception e){throw new RecordStoreException("Delete save "+name,e);}
    }
    public synchronized int addRecord(byte[] data,int offset,int length)throws RecordStoreException{
        check();if(length<0||offset<0||(data==null?length!=0:offset>data.length-length))throw new IndexOutOfBoundsException();
        records.add(data==null?new byte[0]:Arrays.copyOfRange(data,offset,offset+length));persist();return records.size();
    }
    public synchronized byte[] getRecord(int id)throws RecordStoreException{check();if(id<1||id>records.size())throw new RecordStoreException("Unknown record "+id);return records.get(id-1).clone();}
    public synchronized void closeRecordStore()throws RecordStoreException{check();closed=true;}
    private void check()throws RecordStoreException{if(closed)throw new RecordStoreException("Save is closed");}
    private void persist()throws RecordStoreException{
        File temp=new File(file.getPath()+".tmp"),backup=new File(file.getPath()+".bak");
        try{
            try(DataOutputStream out=new DataOutputStream(new FileOutputStream(temp))){out.writeInt(MAGIC);out.writeInt(records.size());for(byte[] data:records){out.writeInt(data.length);out.write(data);}}
            if(backup.exists()&&!backup.delete())throw new IOException("Cannot clear save backup");
            if(file.exists()&&!file.renameTo(backup))throw new IOException("Cannot back up save");
            if(!temp.renameTo(file)){if(backup.exists())backup.renameTo(file);throw new IOException("Cannot install save");}
            if(backup.exists())backup.delete();
        }catch(IOException e){throw new RecordStoreException("Write save",e);}
    }
}
