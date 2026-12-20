import java.io.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardOpenOption.*;

public final class Pair {
 static final Path state=Update.state, pair=state.resolve("pair.properties"), done=state.resolve("pair.done");
 static FileChannel lock(String name)throws IOException{
  var ch=FileChannel.open(state.resolve(name+".lock"),CREATE,WRITE);
  if(ch.tryLock()==null){ch.close();throw new IOException("Updater dang chay: "+name);}
  return ch;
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
     roots[i]=Path.of(saved.getProperty("root"+i,"")).toRealPath();
     Update.require(Update.version(roots[i],i==1)!=null,"Sai thu muc");
    }
    return roots;
   }catch(IOException|InvalidPathException bad){System.out.println("Can chon lai thu muc");}
  }
  for(int i=0;i<2;i++){
   String side=i==0?"client":"server";
   System.out.println("=== "+side.toUpperCase(Locale.ROOT)+" ===");
   roots[i]=Update.choose(i==1,state.resolve(side+".txt"),in);
   if(roots[i]==null)return null;
  }
  System.out.println("Client: "+roots[0]+"\nServer: "+roots[1]);
  System.out.println("Go Y de nho va tu cap nhat ca hai. Mod rieng se chuyen vao sao luu.");
  if(!"Y".equalsIgnoreCase(in.readLine()))return null;
  return roots;
 }
 static void install(Path[] roots,String tag,String sums,Path tmp)throws Exception{
  String version=tag.substring(1);
  String[] files={"ISEKAI-"+version+"-Client.mrpack","Isekai-"+version+"-Server.zip"};
  Path index=Update.catalog(Update.base+"download/"+tag+"/",sums);
  boolean[] change=new boolean[2];
  String[] old=new String[2],digest=new String[2];
  Update.require(!roots[0].equals(roots[1])&&!roots[0].startsWith(roots[1].resolve("Server"))&&!roots[1].startsWith(roots[0].resolve("mods")),"Thu muc trung nhau");
  for(int i=0;i<2;i++){
   old[i]=Update.version(roots[i],i==1);
   Update.require(old[i]!=null&&(old[i].equals("can sua")||Update.number(old[i]).compareTo(Update.number(version))<=0),"Khong the ha phien ban");
   System.out.println((i==0?"Client ":"Server ")+old[i]+" "+roots[i]);
   digest[i]=Update.expectedBat(sums,files[i]);
   change[i]=!version.equals(old[i])||!Update.healthy(roots[i],i==1,index);
   if(change[i]){
    Update.idle(roots[i],i==1);
   }
  }
  Update.space(tmp,change[0]?roots[0]:null,change[1]?roots[1]:null);
  for(int i=0;i<2;i++)if(change[i]){
   String name=files[i];
   Path dst=tmp.resolve(name);
   if(!Files.exists(dst)) { Files.createFile(dst); Update.retry(()->{Update.download(Update.base+"download/"+tag+"/"+name,dst);return true;}); }
   Update.require(Update.hash(dst).equalsIgnoreCase(digest[i]),"Sai SHA-256 "+name);
  }
  try(var c=FileChannel.open(roots[0].resolve(".isekai-update.lock"),CREATE,WRITE);var cl=c.tryLock();
      var s=FileChannel.open(roots[1].resolve(".isekai-update.lock"),CREATE,WRITE);var sl=s.tryLock()){
   Update.require(cl!=null&&sl!=null,"Dang co cap nhat khac");
   for(int i=0;i<2;i++)if(change[i]){
    Update.idle(roots[i],i==1);
    Update.require(old[i].equals(Update.version(roots[i],i==1)),"Thu muc da thay doi");
    Update.apply(roots[i],i==1,tmp.resolve(files[i]),digest[i],p->{},true);
    Update.require(version.equals(Update.version(roots[i],i==1))&&Update.healthy(roots[i],i==1,index),"Sai ban cai");
   }
   Update.commitPair();
  }catch(Exception e){
   for(boolean side:new boolean[]{true,false})try{Update.recover(side);}catch(Exception failure){e.addSuppressed(failure);}
   throw e;
  }
  finish();
  Properties saved=new Properties();
  for(int i=0;i<2;i++)saved.setProperty("root"+i,roots[i].toString());
  Path next=Files.createTempFile(state,"pair-",".tmp");
  try(var out=Files.newOutputStream(next)){saved.store(out,null);}
  Files.move(next,pair,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
  System.out.println("OK - Client + Server "+tag);
 }
 public static void main(String[] args)throws Exception{
  System.out.println("ISEKAI Smart Updater 3.3 - both");
  Files.createDirectories(state);
  String restart=System.getenv("ISEKAI_RESTART");
  try(var single=restart==null?lock("both"):null){
   Update.checkRestart("both");
   String tag=Update.retry(Update::latestTag),dir=Update.base+"download/"+tag+"/";
   String sums=Update.retry(()->Update.manifest(dir));
   String version=tag.substring(1);
   Update.expectedBat(sums,"ISEKAI-"+version+"-Client.mrpack");
   Update.expectedBat(sums,"Isekai-"+version+"-Server.zip");
   if(restart!=null){
    Path ready=Path.of(restart);
    Update.require(ready.getFileName().toString().equals("started")&&ready.getParent().getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}")&&Update.hash(Path.of(System.getenv("SELF"))).equalsIgnoreCase(Update.expectedBat(sums,"CAP-NHAT-BOTH.bat")),"Khoi dong lai that bai");
    Files.createFile(ready);
   }else if(Update.number(version).compareTo(Update.number("3.8.2"))>=0&&Update.updateSelf("both",dir,sums))System.exit(42);
   try(var c=lock("client");var s=lock("server")){
    if(Files.exists(done))finish();
    Update.recover(false);Update.recover(true);
    var in=new BufferedReader(System.console()==null?new InputStreamReader(System.in):System.console().reader());
    int option=1;
    if(System.console()!=null&&File.separatorChar=='\\'){
     System.out.println("[1] Cap nhat   [2] Kiem tra va sua   [3] Khoi phuc   [4] Chon lai thu muc   [5] Nhat ky   [0] Thoat");
     option=new ProcessBuilder("choice.exe","/C","123450","/T","5","/D","1","/M","Tu dong sau 5 giay").inheritIO().start().waitFor();
     if(option<1||option>5)return;
     if(option==5){
      Path log=state.resolve("updater.log");
      if(Files.exists(log))new ProcessBuilder("notepad.exe",log.toString()).start();
      else System.out.println("Chua co loi");
      return;
     }
    }
    var roots=select(in,option==4||"1".equals(System.getenv("PAIR_RESET")));
    if(roots==null)return;
    if(option==3){
     System.out.println("1 Client / 2 Server / Enter huy");
     String pick=in.readLine();
     if(!"1".equals(pick)&&!"2".equals(pick))return;
     boolean server=pick.equals("2");
     Path root=roots[server?1:0];
     try(var entries=Files.list(root)){
      var list=entries.filter(p->p.getFileName().toString().matches("ISEKAI-backup-[0-9]+")&&Files.isDirectory(p.resolve(server?"Server/mods":"mods"),LinkOption.NOFOLLOW_LINKS)).toList();
      for(int i=0;i<list.size();i++)System.out.println((i+1)+" "+list.get(i)+" "+Files.getLastModifiedTime(list.get(i)));
      if(list.isEmpty()){System.out.println("Khong co ban sao");return;}
      System.out.println("Chon so, Enter huy");
      String sel=in.readLine();
      if(sel==null||!sel.matches("[1-9][0-9]{0,4}")||Integer.parseInt(sel)>list.size())return;
      Path b=list.get(Integer.parseInt(sel)-1);
      System.out.println("Go Y de khoi phuc "+b);
      if(!"Y".equalsIgnoreCase(in.readLine()))return;
      Update.idle(root,server);Update.record(b,server);Update.recover(server);return;
     }
    }
    Path tmp=Files.createTempDirectory("isekai-pair-");
    try{
     if(option==2)System.out.println("Kiem tra SHA-256 va sua mod thieu/hong");
     install(roots,tag,sums,tmp);
    }finally{Update.clean(tmp);}
   }
  }catch(Exception e){
   try(var log=new PrintWriter(Files.newBufferedWriter(state.resolve("updater.log"),CREATE,APPEND))){log.println(java.time.Instant.now());e.printStackTrace(log);}
   throw e;
  }
 }
}
