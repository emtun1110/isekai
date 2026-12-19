import java.nio.file.*;
import java.net.*;
import java.net.http.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.time.Duration;
import java.security.MessageDigest;
import java.util.regex.*;

public final class Update {
 static final String base="https://github.com/emtun1110/isekai/releases/";
 static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(25)).followRedirects(HttpClient.Redirect.NORMAL).build();
 static HttpRequest request(String url){
  return HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(10)).header("User-Agent","Isekai-Updater/3.1").build();
 }
 static void require(boolean ok,String why)throws IOException{if(!ok)throw new IOException(why);}
 static String hash(Path p)throws Exception{
  var digest=MessageDigest.getInstance("SHA-256");
  try(var in=new java.security.DigestInputStream(Files.newInputStream(p),digest)){in.transferTo(OutputStream.nullOutputStream());}
  return HexFormat.of().formatHex(digest.digest());
 }
 static void clean(Path p)throws IOException{
  if(!Files.exists(p))return;
  try(var walk=Files.walk(p)){for(var f:walk.sorted(Comparator.reverseOrder()).toList())Files.delete(f);}
 }
 static void swap(Path a,Path b)throws IOException{
  Files.createDirectories(b.getParent());
  Files.move(a,b,StandardCopyOption.ATOMIC_MOVE);
 }
 static void apply(Path root,boolean server,Path archive,String expected)throws Exception{
  require(hash(archive).equalsIgnoreCase(expected),"Sai SHA-256. Khong thay doi ban dang dung.");
  Path stage=Files.createTempDirectory(root,".isekai-new-");
  String prefix=server?"Server/":"overrides/";
  String bat=server?"CAP-NHAT-SERVER.bat":"CAP-NHAT-CLIENT.bat";
  List<String> targets=new ArrayList<>();
  String mods=server?"Server/mods":"mods";
  targets.add(mods);
  try{
   try(var zip=new ZipFile(archive.toFile())){
    for(var e:Collections.list(zip.entries())){
     if(e.isDirectory())continue;
     String n=e.getName();
     if(!server){if(!n.startsWith(prefix))continue;n=n.substring(prefix.length());}
     boolean jar=n.startsWith(mods+"/");
     if(!jar&&!Set.of(bat,"CHAY-SERVER.bat","Server/SHA256.txt","Server/HUONG-DAN.txt","Server/backup/Backup.class","DANH-SACH-MOD.tsv","00-MRPACK.txt").contains(n))continue;
     require(!n.contains("..")&&!n.contains("\\")&&!n.contains(":")&&(!jar||n.substring(mods.length()+1).matches("[^/]+[.]jar")),"Duong dan khong hop le");
     Path out=stage.resolve(n);
     Files.createDirectories(out.getParent());
     try(var in=zip.getInputStream(e)){Files.copy(in,out);}
     if(!jar)targets.add(n);
    }
   }
   require(Files.isRegularFile(stage.resolve(bat))&&(!server||targets.contains("CHAY-SERVER.bat")&&targets.contains("Server/SHA256.txt")),"Goi khong dung loai");
   try(var jars=Files.list(stage.resolve(mods))){
    require(jars.filter(p->p.getFileName().toString().startsWith("Isekai-")).count()==1,"Thieu mod Isekai");
   }
   for(String t:targets){
    Path dest=root.resolve(t);
    require(!Files.isSymbolicLink(dest)&&dest.getParent().toRealPath().equals(dest.getParent()),"Khong ho tro thu muc lien ket: "+dest);
   }
   boolean same=true;
   for(String n:targets){
    Path before=root.resolve(n),after=stage.resolve(n);
    if(n.equals(mods)){
     try(var list=Files.list(before);var wanted=Files.list(after)){
      Set<String> old=new HashSet<>(),fresh=new HashSet<>();
      for(var file:list.toList())old.add(file.getFileName().toString());
      for(var file:wanted.toList())fresh.add(file.getFileName().toString());
      if(!fresh.equals(old)){same=false;break;}
      for(String name:fresh)if(!Files.isRegularFile(before.resolve(name),LinkOption.NOFOLLOW_LINKS)||Files.mismatch(before.resolve(name),after.resolve(name))!=-1){same=false;break;}
     }
    }else if(!Files.isRegularFile(before)||Files.mismatch(before,after)!=-1){same=false;break;}
   }
   if(same){System.out.println("Da khop ban phat hanh.");return;}
   Path backup=Files.createTempDirectory(root,"ISEKAI-backup-");
   List<String> installed=new ArrayList<>(),saved=new ArrayList<>();
   try{
    for(String n:targets){
     Path dest=root.resolve(n);
     if(Files.exists(dest)){swap(dest,backup.resolve(n));saved.add(n);}
     swap(stage.resolve(n),dest);installed.add(n);
    }
    System.out.println("Da dong bo mods. Ban cu: "+backup);
   }catch(Exception failure){
    Collections.reverse(installed);Collections.reverse(saved);
    for(String n:installed)swap(root.resolve(n),stage.resolve(n));
    for(String n:saved)swap(backup.resolve(n),root.resolve(n));
    throw failure;
   }
  }finally{clean(stage);}
 }
 public static void main(String[] args)throws Exception{
  boolean server=args[0].equals("server");
  Path root=Path.of("").toRealPath();
  require(server==Files.exists(root.resolve("CHAY-SERVER.bat"))&&Files.isDirectory(root.resolve(server?"Server/mods":"mods")),"Dat BAT canh CHAY-SERVER.bat hoac thu muc mods cua client");
  require(ProcessHandle.allProcesses().noneMatch(p->{
   String s=p.info().commandLine().orElse("");
   return s.contains("net.minecraft.client.main.Main")||s.contains("forgeclient")||s.contains("forgeserver")||s.contains("win_args.txt");
  }),"Hay dong Minecraft va dung server bang stop truoc khi cap nhat");
  Path lock=root.resolve(".isekai-update.lock");
  try(var channel=java.nio.channels.FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);var held=channel.tryLock()){
   require(held!=null,"Dang co mot ban cap nhat khac");
   var latest=http.send(request(base+"latest"),HttpResponse.BodyHandlers.discarding());
   String tag=latest.uri().getPath().replaceFirst("^/emtun1110/isekai/releases/tag/","");
   require(latest.statusCode()==200&&tag.matches("v[0-9]+[.][0-9]+[.][0-9]+(-[a-zA-Z0-9.]+)?"),"Khong tim thay ban chinh thuc");
   String dir=base+"download/"+tag+"/";
   var sums=http.send(request(dir+"SHA256.txt"),HttpResponse.BodyHandlers.ofString());
   String suffix=server?"-Server[.]zip":"-Client[.]mrpack";
   var m=Pattern.compile("(?m)^([a-fA-F0-9]{64}) +([Ii][Ss][Ee][Kk][Aa][Ii]-[0-9A-Za-z.-]+"+suffix+")$").matcher(sums.body());
   require(sums.statusCode()==200&&m.find(),"Thieu ma kiem tra cua "+tag);
   System.out.println("Dang tai "+m.group(2)+" tu "+tag);
   Path archive=Files.createTempFile("isekai-",".zip");
   try{
    var result=http.send(request(dir+m.group(2)),HttpResponse.BodyHandlers.ofFile(archive));
    require(result.statusCode()==200,"Tai khong thanh cong");
    apply(root,server,archive,m.group(1));
    System.out.println("Hoan tat "+tag);
   }finally{Files.deleteIfExists(archive);}
  }
 }
}
