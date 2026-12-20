package vn.isekai;

import java.nio.file.*;
import java.io.*;
import java.util.zip.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.nbt.CompoundTag;

/** Snapshot the shared progression ledger on the tick thread, compress away from it. */
final class PactSafe {
 static long next;
 static volatile boolean writing;
 static volatile String status="Chờ bản sao";
 static void check(ServerPlayer p){
  long t=System.currentTimeMillis();
  if(writing||t<next)return;
  next=t+900000L;
  Path root=p.m_20194_().m_129843_(LevelResource.f_78182_).toAbsolutePath().normalize();
  var data=Pact.world(p).m_6426_();
  writing=true;
  java.util.concurrent.CompletableFuture.runAsync(()->{
   try{save(root,data);status="Đã kiểm tra bản sao";}
   catch(Exception ex){status="Lỗi sao lưu • xem log";System.err.println("ISEKAI snapshot: "+ex);}
   finally{writing=false;}
  });
 }
 static void save(Path root,CompoundTag data)throws Exception{
  Path dir=root.resolve("isekai-history");
  Files.createDirectories(dir);
  if(!dir.toRealPath().equals(root.toRealPath().resolve("isekai-history")))throw new IOException("Linked history");
  Path tmp=Files.createTempFile(dir,"progress-",".tmp");
  try{
   try(var out=new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(tmp)))){
    net.minecraft.nbt.NbtIo.m_128941_(data,out);
   }
   try(var in=new DataInputStream(new GZIPInputStream(Files.newInputStream(tmp)))){
    if(!data.equals(net.minecraft.nbt.NbtIo.m_128928_(in))||in.read()!=-1)throw new IOException("Bad snapshot");
   }
   Path to=dir.resolve("progress-"+(System.currentTimeMillis()/900000L%4)+".dat");
   Files.move(tmp,to,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{Files.deleteIfExists(tmp);}
 }
}
