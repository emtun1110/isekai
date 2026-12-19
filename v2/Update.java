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
  apply(root,server,archive,expected,p->{} );
 }
 static void apply(Path root,boolean server,Path archive,String expected,java.util.function.Consumer<Path> beforeInstall)throws Exception{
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
   require(version(stage,server)!=null,"Goi khong dung ISEKAI");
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
     beforeInstall.accept(dest);swap(stage.resolve(n),dest);installed.add(n);
    }
    System.out.println("Da dong bo mods. Ban cu: "+backup);
   }catch(Exception failure){
    Collections.reverse(installed);Collections.reverse(saved);
    System.err.println("Dang khoi phuc tu "+backup);
    for(String n:installed)try{swap(root.resolve(n),stage.resolve(n));}catch(IOException err){failure.addSuppressed(err);}
    for(String n:saved)try{if(!Files.exists(root.resolve(n)))swap(backup.resolve(n),root.resolve(n));}catch(IOException err){failure.addSuppressed(err);}
    throw failure;
   }
  }finally{clean(stage);}
 }
 static String version(Path root,boolean server)throws IOException{
  Path game=server?root.resolve("Server"):root, mods=game.resolve("mods");
  if(!Files.isDirectory(mods)||!mods.toRealPath().equals(mods)
    ||server!=Files.isRegularFile(root.resolve("CHAY-SERVER.bat"))
    ||(!server&&(Files.exists(game.resolve("server.properties"))||Files.exists(game.resolve("Server/mods"))
      ||Files.exists(root.resolveSibling("CHAY-SERVER.bat")))))return null;
  try(var files=Files.list(mods)){
   var jars=files.filter(p->p.getFileName().toString().matches("(?i)isekai-.*[.]jar")).toList();
   if(jars.size()!=1||!Files.isRegularFile(jars.get(0),LinkOption.NOFOLLOW_LINKS))return null;
   try(var z=new ZipFile(jars.get(0).toFile())){
    var entry=z.getEntry("META-INF/mods.toml");
    if(entry==null)return null;
    try(var in=z.getInputStream(entry)){
     String meta=new String(in.readNBytes(65536),java.nio.charset.StandardCharsets.UTF_8);
     var m=Pattern.compile("(?m)^modId=\"isekai\"\\Rversion=\"([0-9]+[.][0-9]+[.][0-9]+)\"").matcher(meta);
     return m.find()?m.group(1):null;
    }
   }
  }
 }
 static void inspect(Map<Path,String> found,Path dir,boolean server){
  try{
   if(!Files.isDirectory(dir.resolve(server?"Server/mods":"mods")))return;
   Path real=dir.toRealPath();
   for(Path p:real)if(p.toString().matches("(?i)(ISEKAI-backup-.*|[.]isekai-new-.*|backups?)"))return;
   if(!found.containsKey(real)){
    String v=version(real,server);
    if(v!=null)found.put(real,v);
   }
  }catch(IOException ignored){}
 }
 static void scan(Map<Path,String> found,Path start,boolean server,int depth,int limit){
  var queue=new ArrayDeque<Path>();
  queue.add(start);
  while(!queue.isEmpty()&&limit-->0){
   Path dir=queue.remove();
   inspect(found,dir,server);
   if(dir.getNameCount()-start.getNameCount()>=depth)continue;
   try(var children=Files.newDirectoryStream(dir)){
    for(Path child:children){
     if(queue.size()>=limit)break;
     String name=child.getFileName().toString().toLowerCase(Locale.ROOT);
     if(name.matches("windows|program files.*|programdata|system volume information|[$].*|appdata|libraries|assets|mods|saves|world.*|logs|backup.*|isekai-backup-.*|[.]isekai-new-.*|node_modules|[.]git"))continue;
     if(Files.isDirectory(child,LinkOption.NOFOLLOW_LINKS)&&!Files.readAttributes(child,java.nio.file.attribute.BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS).isOther())queue.add(child);
    }
   }catch(IOException|DirectoryIteratorException ignored){}
  }
 }
 static Path choose(boolean server,Path memory,BufferedReader input)throws IOException{
  var found=new LinkedHashMap<Path,String>();
  if(Files.isRegularFile(memory))try{inspect(found,Path.of(Files.readString(memory).strip()),server);}catch(IOException|InvalidPathException ignored){}
  Path cwd=Path.of("").toRealPath(),home=Path.of(System.getProperty("user.home"));
  System.out.println("Dang tim ISEKAI "+(server?"Server":"Client")+" ...");
  scan(found,cwd,server,2,180);
  for(String baseDir:new String[]{System.getenv("APPDATA"),System.getenv("LOCALAPPDATA"),home.toString()}){
   if(baseDir==null)continue;
   for(String folder:List.of(".minecraft",".minecraft/versions","PrismLauncher/instances","ModrinthApp/profiles","com.modrinth.theseus/profiles",".tlauncher","Desktop","Downloads","Documents","Games","Minecraft","OneDrive/Desktop"))
    scan(found,Path.of(baseDir,folder),server,4,400);
  }
  if(File.separatorChar=='\\')for(File drive:File.listRoots()){
   if(!drive.canRead())continue;
   scan(found,drive.toPath(),server,3,650);
   for(String folder:List.of("Games","Minecraft","PrismLauncher/instances","ModrinthApp/profiles","ISEKAI","Server"))
    scan(found,drive.toPath().resolve(folder),server,5,500);
  }
  int i=0;
  for(var e:found.entrySet())System.out.println("["+(++i)+"] "+e.getKey()+" ("+e.getValue()+")");
  System.out.println("[0] Nhap duong dan khac | Enter de huy");
  if(!found.isEmpty()){
   String s=input.readLine();
   if(s==null||s.isBlank())return null;
   s=s.strip();
   if(!s.equals("0")){
    require(s.matches("[1-9][0-9]{0,4}")&&Integer.parseInt(s)<=i,"Lua chon khong hop le");
    return new ArrayList<>(found.keySet()).get(Integer.parseInt(s)-1);
   }
  }
  System.out.println("Dan duong dan thu muc "+(server?"chua CHAY-SERVER.bat":"chua mods")+" (Enter de huy):");
  String typed=input.readLine();
  if(typed==null||typed.isBlank())return null;
  Path manual=Path.of(typed.strip().replace("\"","")).toRealPath();
  found.clear();
  inspect(found,manual,server);
  if(server&&manual.getParent()!=null)inspect(found,manual.getParent(),true);
  if(!server)for(String sub:List.of(".minecraft","minecraft"))inspect(found,manual.resolve(sub),false);
  require(found.size()==1,"Khong xac dinh duoc mot ban ISEKAI hop le");
  return found.keySet().iterator().next();
 }
 static void idle()throws Exception{
  String pattern="net.minecraft.client.main.Main|forgeclient|forgeserver|win_args.txt|BootstrapLauncher|modlauncher.Launcher|KnotClient";
  if(File.separatorChar=='\\'){
   var check=new ProcessBuilder("powershell.exe","-NoProfile","-NonInteractive","-Command",
    "$ErrorActionPreference='Stop'; Get-CimInstance Win32_Process | Where-Object { $_.Name -in 'java.exe','javaw.exe' } | ForEach-Object { if(!$_.CommandLine -or $_.CommandLine -match '"+pattern+"'){exit 2} }").inheritIO().start();
   require(check.waitFor(20,java.util.concurrent.TimeUnit.SECONDS)&&check.exitValue()==0,"Hay dong Minecraft, dung server bang stop va kiem tra quyen doc tien trinh");
  }else try(var processes=ProcessHandle.allProcesses()){
   require(processes.noneMatch(p->p.info().command().orElse("").endsWith("/java")&&Pattern.compile(pattern).matcher(p.info().commandLine().orElse("")).find()),"Dong Minecraft va dung server bang stop");
  }
 }
 static String latestTag()throws Exception{
  var latest=http.send(request(base+"latest"),HttpResponse.BodyHandlers.discarding());
  String tag=latest.uri().getPath().replaceFirst("^/emtun1110/isekai/releases/tag/","");
  require(latest.statusCode()==200&&tag.matches("v[0-9]+[.][0-9]+[.][0-9]+"),"Khong tim thay ban chinh thuc");
  return tag;
 }
 static String manifest(String dir)throws Exception{
  var sums=http.send(request(dir+"SHA256.txt"),HttpResponse.BodyHandlers.ofString());
  require(sums.statusCode()==200,"Khong tai duoc SHA256.txt");
  return sums.body();
 }
 static String expectedBat(String sums,String name)throws IOException{
  var m=Pattern.compile("(?m)^([a-fA-F0-9]{64}) +"+Pattern.quote(name)+"$").matcher(sums);
  require(m.find(),"Thieu SHA-256 cua "+name);
  String digest=m.group(1);
  require(!m.find(),"Trung SHA-256 cua "+name);
  return digest;
 }
 static void fetchBat(String url,Path dest)throws Exception{
  var result=http.send(request(url),HttpResponse.BodyHandlers.ofFile(dest));
  require(result.statusCode()==200,"Khong tai duoc BAT");
 }
 static boolean replaceBat(Path self,Path next,String digest,String side)throws Exception{
  require(hash(next).equalsIgnoreCase(digest),"Sai SHA-256 cua BAT");
  require(Files.size(next)<4194304,"BAT qua lon");
  String marker="::ISEKAI "+side+" ";
  String header=Files.readAllLines(next,java.nio.charset.StandardCharsets.ISO_8859_1).stream()
      .filter(line->line.startsWith(marker)).findFirst().orElse("");
  require(header.matches(marker+"[0-9]+[.][0-9]+"),"Sai loai BAT");
  System.out.println("Smart Updater moi: "+header.substring(marker.length()));
  Path backup=Files.createTempFile(self.getParent(),self.getFileName()+"-", ".bak");
  Files.copy(self,backup,StandardCopyOption.REPLACE_EXISTING);
  require(hash(backup).equals(hash(self)),"Sao luu BAT that bai");
  System.out.println("Ban sao BAT: "+backup);
  Path ready=Path.of(System.getenv("UD"),"started");
  Files.move(next,self,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  try{
   var cmd=new ProcessBuilder("cmd.exe","/d","/v:off","/c","if","defined","SELF","\"%SELF%\"").inheritIO();
   cmd.environment().put("ISEKAI_RESTART",ready.toString());
   int result=cmd.start().waitFor();
   require(Files.deleteIfExists(ready),"BAT moi khong khoi dong duoc");
   if(result!=0)System.err.println("Updater moi da chay nhung cap nhat game chua hoan tat");
   return true;
  }catch(Exception failure){
   if(hash(self).equalsIgnoreCase(digest)){
    Files.move(backup,self,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
    System.err.println("Da khoi phuc BAT cu");
   }
   throw failure;
  }
 }
 static boolean updateSelf(String side,String dir,String sums)throws Exception{
  String name="CAP-NHAT-"+side.toUpperCase(Locale.ROOT)+".bat";
  String digest=expectedBat(sums,name);
  Path self=Path.of(System.getenv("SELF")).toRealPath();
  require(self.toString().toLowerCase(Locale.ROOT).endsWith(".bat"),"Can chay tu BAT");
  if(hash(self).equalsIgnoreCase(digest))return false;
  Path next=Files.createTempFile(self.getParent(),".isekai-",".tmp");
  try{
   System.out.println("Dang tai "+name);
   fetchBat(dir+name,next);
   if(hash(self).equalsIgnoreCase(digest))return false;
   return replaceBat(self,next,digest,side);
  }finally{Files.deleteIfExists(next);}
 }
 public static void main(String[] args)throws Exception{
  boolean server=args[0].equals("server");
  System.out.println("ISEKAI Smart Updater 3.0 - "+args[0]);
  String restart=System.getenv("ISEKAI_RESTART");
  if(restart!=null){
   Path ready=Path.of(restart);
   require(ready.getFileName().toString().equals("started")&&ready.getParent().getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}"),"Sai thu muc khoi dong");
   Files.createFile(ready);
  }
  String tag=latestTag(),dir=base+"download/"+tag+"/";
  String sums=manifest(dir);
  if(restart==null&&!tag.equals("v3.7.3")&&updateSelf(args[0],dir,sums))System.exit(42);
  Path memory=Path.of(System.getProperty("user.home"),".isekai",args[0]+".txt");
  var input=new BufferedReader(System.console()==null?new InputStreamReader(System.in):System.console().reader());
  Path root=choose(server,memory,input);
  if(root==null)return;
  String current=version(root,server);
  require(current!=null,"Khong dung ban ISEKAI");
  System.out.println("Da chon "+root+" ("+current+")");
  idle();
  Path lock=root.resolve(".isekai-update.lock");
  try(var channel=java.nio.channels.FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);var held=channel.tryLock()){
   require(held!=null,"Dang co mot ban cap nhat khac");
   System.out.println("Ban moi nhat: "+tag);
   boolean same=tag.equals("v"+current);
   if(!same)require(Runtime.Version.parse(tag.substring(1).replaceFirst("([.]0)+$","")).compareTo(Runtime.Version.parse(current.replaceFirst("([.]0)+$","")))>=0,"Tu choi ha phien ban");
   System.out.println(same?"Da la ban moi nhat. Go R de sua lai, Enter de bo qua":"Go Y de cap nhat "+root+" (mod rieng se chuyen vao sao luu), Enter de huy");
   if(!(same?"R":"Y").equalsIgnoreCase(input.readLine()))return;
   String suffix=server?"-Server[.]zip":"-Client[.]mrpack";
   var m=Pattern.compile("(?m)^([a-fA-F0-9]{64}) +([Ii][Ss][Ee][Kk][Aa][Ii]-[0-9A-Za-z.-]+"+suffix+")$").matcher(sums);
   require(m.find(),"Thieu ma kiem tra cua "+tag);
   System.out.println("Dang tai "+m.group(2)+" tu "+tag);
   Path archive=Files.createTempFile("isekai-",".zip");
   try{
    var future=http.sendAsync(request(dir+m.group(2)),HttpResponse.BodyHandlers.ofFile(archive));
    while(!future.isDone()){
     try{future.get(2,java.util.concurrent.TimeUnit.SECONDS);}
     catch(java.util.concurrent.TimeoutException waiting){System.out.println("Da tai "+Files.size(archive)/1048576+" MiB");}
    }
    var result=future.get();
    require(result.statusCode()==200,"Tai khong thanh cong");
    System.out.println("Da tai xong. Kiem tra SHA-256 va cai dat...");
    idle();
    require(current.equals(version(root,server)),"Thu muc da thay doi");
    apply(root,server,archive,m.group(1));
    try{Files.createDirectories(memory.getParent());Files.writeString(memory,root.toString());}
    catch(IOException e){System.out.println("Khong luu duoc duong dan");}
    System.out.println("Hoan tat "+tag);
   }finally{Files.deleteIfExists(archive);}
  }
 }
}
