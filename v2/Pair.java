import java.io.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardOpenOption.*;

public final class Pair {
 static final Path state=Update.state, pair=state.resolve("pair.properties"), done=state.resolve("pair.done");
 static FileChannel lock(String name)throws Exception{return lock(name,false);}
 static FileChannel lock(String name,boolean handoff)throws Exception{
  var ch=FileChannel.open(state.resolve(name+".lock"),CREATE,WRITE);
  try{Update.acquire(ch,handoff);return ch;}
  catch(Exception failure){ch.close();throw failure;}
 }
 static void finish()throws IOException{
  Update.completed(false);Update.completed(true);
  Files.delete(done);
 }
 static Path[] select(BufferedReader in,boolean reset)throws Exception{
  Path[] roots=new Path[2];
  if(!reset&&Files.isRegularFile(pair)){
   Properties saved=new Properties();
   try(var f=Files.newInputStream(pair)){saved.load(f);}
   try{
    for(int i=0;i<2;i++){
     roots[i]=Path.of(saved.getProperty("root"+i,""));
     Update.require(roots[i].isAbsolute(),"Sai duong dan");
     roots[i]=roots[i].toRealPath();
     Update.require(Update.version(roots[i],i==1)!=null,"Sai thu muc");
    }
    return roots;
   }catch(IOException|IllegalArgumentException bad){System.out.println("Can chon lai thu muc");}
  }
  for(int i=0;i<2;i++){
   String side=i==0?"client":"server";
   System.out.println("=== "+side.toUpperCase(Locale.ROOT)+" ===");
   roots[i]=Update.choose(i==1,in);
   if(roots[i]==null)return null;
  }
  System.out.println("Client: "+roots[0]+"\nServer: "+roots[1]);
  System.out.println("Go Y de nho va tu cap nhat ca hai. Mod rieng se chuyen vao sao luu.");
  if(Launcher.live!=null?!Launcher.live.confirm(roots[0]+"\n"+roots[1]):!"Y".equalsIgnoreCase(in.readLine()))return null;
  return roots;
 }
 // Even a healthy installation may write config, create a gift file or rotate backups.
 static void idleBoth(Path[] roots)throws Exception{
  Update.idle(roots[0],false);
  Update.idle(roots[1],true);
 }
 static void install(Path[] roots,String tag,String sums,Path tmp)throws Exception{
  String version=tag.substring(1);
  String[] files={"ISEKAI-"+version+"-Client.mrpack","Isekai-"+version+"-Server.zip"};
  if(Launcher.live!=null)Launcher.live.guard(roots,tag);
  idleBoth(roots);
  Path index=Update.catalog(Update.base+"download/"+tag+"/",sums);
  Path[] fresh=new Path[2],archives=new Path[2];
  boolean[] change=new boolean[2];
  String[] old=new String[2],digest=new String[2];
  Update.require(!roots[0].equals(roots[1])&&!roots[0].startsWith(roots[1].resolve("Server"))&&!roots[1].startsWith(roots[0].resolve("mods")),"Thu muc trung nhau");
  for(int i=0;i<2;i++){
   old[i]=Update.version(roots[i],i==1);
   Update.require(old[i]!=null&&(Update.rollback||old[i].equals("can sua")||Update.gameVersion(old[i]).compareTo(Update.gameVersion(version))<=0),"Khong the ha phien ban");
   System.out.println((i==0?"Client ":"Server ")+old[i]+" "+roots[i]);
   change[i]=!version.equals(old[i])||!Update.healthy(roots[i],i==1,index);
   if(change[i]){
    files[i]=Update.mini(roots[i],i==1,sums,index,files[i]);
    digest[i]=Update.expectedBat(sums,files[i]);
   }
  }
  if(Launcher.live!=null&&(change[0]||change[1])&&!Launcher.live.allow(old[0]+" / "+old[1],tag))return;
  Update.configDirectory(state);
  for(int i=0;i<2;i++)Care.protect(roots[i],i==1);
  Update.space(state,change[0]?roots[0]:null,change[1]?roots[1]:null);
  for(int i=0;i<2;i++)if(change[i]){
   String name=files[i];Update.uiDownload(name);
   Path dst=tmp.resolve(name);
   if(!Files.isRegularFile(dst,LinkOption.NOFOLLOW_LINKS)){dst=Update.cachedArchive(tag,i==1,name,digest[i]);Update.verified(Update.base+"download/"+tag+"/"+name,dst,digest[i]);}
   archives[i]=dst;
   Update.uiPhase(3,"XAC MINH SHA-256","Xác minh gói cập nhật",name);
   Update.require(Update.hash(dst).equalsIgnoreCase(digest[i]),"Sai SHA-256 "+name);
  }
  Update.uiPhase(4,"SAO LUU VA DONG BO","Sao lưu và đồng bộ","Giữ dữ liệu Client và Server");
  try(var c=FileChannel.open(roots[0].resolve(".isekai-update.lock"),CREATE,WRITE);var cl=c.tryLock();
      var s=FileChannel.open(roots[1].resolve(".isekai-update.lock"),CREATE,WRITE);var sl=s.tryLock()){
   Update.require(cl!=null&&sl!=null,"Dang co cap nhat khac");
   idleBoth(roots);
   if(Launcher.live!=null)Launcher.live.guard(roots,tag);
   for(int i=0;i<2;i++){
    if(!change[i]){
     Update.require(version.equals(Update.version(roots[i],i==1))&&Update.healthy(roots[i],i==1,index),"Thu muc da thay doi");
     continue;
    }
    Update.idle(roots[i],i==1);
    Update.require(old[i].equals(Update.version(roots[i],i==1)),"Thu muc da thay doi");
    fresh[i]=Update.apply(roots[i],i==1,archives[i],digest[i],p->{},true);
    Update.require(version.equals(Update.version(roots[i],i==1))&&Update.healthy(roots[i],i==1,index),"Sai ban cai");
   }
   idleBoth(roots);
   for(int i=0;i<2;i++)Care.protect(roots[i],i==1);
   Update.commitPair();
   finish();
   Update.giftFile(roots[1]);
   for(int i=0;i<2;i++)Update.tidy(roots[i],i==1,index,fresh[i]);
  }catch(Exception e){
   try{Update.recoverTogether();}catch(Exception failure){e.addSuppressed(failure);}
   throw e;
  }
  Properties saved=new Properties();
  for(int i=0;i<2;i++)saved.setProperty("root"+i,roots[i].toString());
  Path next=Files.createTempFile(state,"pair-",".tmp");
  try(var out=Files.newOutputStream(next)){saved.store(out,null);}
  Files.move(next,pair,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
  Update.uiPhase(5,"HOAN TAT","Client và Server đã đồng bộ",tag+" · đã xác minh mod");
  System.out.println("OK - Client + Server "+tag);
  for(Path archive:archives)if(archive!=null)try{Update.discardCached(archive);}catch(IOException e){System.err.println(e.getMessage());}
 }
 public static void main(String[] args)throws Exception{
  if("1".equals(System.getenv("ISEKAI_PREVIEW"))){Update.preview("both");return;}
  if("1".equals(System.getenv("ISEKAI_CHECK"))){Update.checkOnly("both");return;}
  Update.uiStart("both");Update.uiPhase(0,"KET NOI VA KIEM TRA","Kết nối bản phát hành","GitHub · Client + Server");
  Files.createDirectories(state);
  String inherited=Launcher.live==null?System.getenv("ISEKAI_RESTART"):Launcher.live.restart();
  try{
   String boot=Launcher.live==null?"both":Launcher.live.side;
   String restart=Update.prepareGuiRestart(boot,inherited);
   boolean handoff=inherited!=null&&restart==null;
   try(var single=restart==null?lock("both",handoff):null){
   try(var c=lock("client");var s=lock("server")){
    if(Files.exists(done))finish();
    Update.recoverTogether();
   }
   Update.checkRestart(boot);
   String tag=Update.retry(Update::latestTag),dir=Update.base+"download/"+tag+"/";
   String sums=Update.retry(()->Update.manifest(dir));Update.uiTag=tag;
   String version=tag.substring(1);
   Update.expectedBat(sums,"ISEKAI-"+version+"-Client.mrpack");
   Update.expectedBat(sums,"Isekai-"+version+"-Server.zip");
   if(restart!=null){
    Path ready=Path.of(restart);
    Update.require(ready.getFileName().toString().equals("started")&&ready.getParent().getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}")&&Update.hash(Path.of(System.getenv("SELF"))).equalsIgnoreCase(Update.expectedBat(sums,"CAP-NHAT-"+boot.toUpperCase(Locale.ROOT)+".bat")),"Khoi dong lai that bai");
    Files.createFile(ready);
   }else if(Update.gameVersion(version).compareTo(Update.gameVersion("0.1.12"))>0&&Update.updateSelf(boot,dir,sums))System.exit(42);
   try(var c=lock("client");var s=lock("server")){
    if(Files.exists(done))finish();
    Update.recoverTogether();
    var in=new BufferedReader(System.console()==null?new InputStreamReader(System.in):System.console().reader());
    Update.uiPhase(1,"CHON CLIENT VA SERVER","Chọn bản cài đặt","Hai thư mục riêng biệt");
    var roots=select(in,(Launcher.live==null?"1".equals(System.getenv("PAIR_RESET")):Launcher.live.resetPath));
    if(roots==null)return;
    if(Launcher.live!=null)Launcher.live.roots=roots;
    Path tmp=Files.createTempDirectory("isekai-pair-");
    try{
     String left=Update.version(roots[0],false),right=Update.version(roots[1],true);
     String target=Update.chooseBuild(tag,Objects.equals(left,right)?left:left+" / "+right);
     if(target!=null)install(roots,target,Update.rollback?Update.manifest(Update.base+"download/"+target+"/"):sums,tmp);
    }finally{Update.progress(-1,"");Update.clean(tmp);}
   }
   }
  }catch(Exception e){
   try(var log=new PrintWriter(Files.newBufferedWriter(state.resolve("updater.log"),CREATE,APPEND))){log.println(java.time.Instant.now());e.printStackTrace(log);}
   throw e;
  }
 }
}
