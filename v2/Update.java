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
  return HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(10)).header("User-Agent","Isekai-Launcher/1.0.2").build();
 }
 static void require(boolean ok,String why)throws IOException{if(!ok)throw new IOException(why);}
 static String hash(Path p)throws Exception{
  var digest=MessageDigest.getInstance("SHA-256");
  try(var in=new java.security.DigestInputStream(Files.newInputStream(p),digest)){in.transferTo(OutputStream.nullOutputStream());}
  return HexFormat.of().formatHex(digest.digest());
 }
 // Offline copy only. Never restore a live or newer world in updater recovery.
 static Path backupWorld(Path root)throws Exception{
  return copyWorld(root,Care.active(root),true);
 }
 static Path copyWorld(Path root,Path world,boolean server)throws Exception{
  Care.plain(root);
  require(world.getParent().equals(server?root.resolve("Server"):root.resolve("saves")),"Sai world");
  if(Files.notExists(world,LinkOption.NOFOLLOW_LINKS))return null;
  require(world.toRealPath().equals(world)&&Files.isDirectory(world,LinkOption.NOFOLLOW_LINKS),"Kiem tra world");
  Path session=world.resolve("session.lock");
  if(Files.notExists(session,LinkOption.NOFOLLOW_LINKS)){
   try(var ls=Files.list(world)){if(ls.findAny().isEmpty())return null;}
  }
  require(Files.notExists(session,LinkOption.NOFOLLOW_LINKS)||Files.isRegularFile(session,LinkOption.NOFOLLOW_LINKS),"Kiem tra session.lock");
  idle(root,server);
  try(var channel=Files.notExists(session,LinkOption.NOFOLLOW_LINKS)?null:
       java.nio.channels.FileChannel.open(session,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);
      var lock=channel==null?null:channel.tryLock()){
   require(channel==null||lock!=null,"World dang chay");
   Path base=root.resolve("ISEKAI-backups"),dir=base.resolve("worlds");
   configDirectory(base);configDirectory(dir);
   Path temp=Files.createTempFile(dir,"world-",".partial");
   try{
    var hashes=new LinkedHashMap<String,String>();
    try(var stream=Files.walk(world);var output=new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))){
     output.setLevel(1);
     var it=stream.iterator();
     while(it.hasNext()){
      Path f=it.next();
      if(f.equals(session))continue;
      require(!Files.isSymbolicLink(f)&&f.toRealPath().equals(f),"Lien ket trong world");
      if(Files.isDirectory(f,LinkOption.NOFOLLOW_LINKS))continue;
      require(Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS),"Kiem tra du lieu world");
      String n=world.relativize(f).toString().replace(File.separatorChar,'/');
      require(!n.contains("\\")&&!n.contains(":"),"Ten tep world khong an toan");
      var md=MessageDigest.getInstance("SHA-256");
      output.putNextEntry(new ZipEntry(n));
      try(var in=new java.security.DigestInputStream(Files.newInputStream(f,LinkOption.NOFOLLOW_LINKS),md)){
       in.transferTo(output);
      }
      output.closeEntry();hashes.put(n,HexFormat.of().formatHex(md.digest()));
     }
    }
    try(var z=new ZipFile(temp.toFile())){
     require(z.size()==hashes.size(),"Sai so luong tep world");
     for(var entry:hashes.entrySet()){
      var md=MessageDigest.getInstance("SHA-256");
      try(var in=new java.security.DigestInputStream(z.getInputStream(z.getEntry(entry.getKey())),md)){
       in.transferTo(OutputStream.nullOutputStream());
      }
      require(entry.getValue().equals(HexFormat.of().formatHex(md.digest())),"Sai SHA-256 ban sao world");
     }
    }
    if(channel==null){
     // An imported world may not have a session lock yet. Check the complete inventory again.
     int checked=0;
     try(var ls=Files.walk(world)){
      var it=ls.iterator();
      while(it.hasNext()){
       Path f=it.next();
       if(Files.isDirectory(f,LinkOption.NOFOLLOW_LINKS))continue;
       String n=world.relativize(f).toString().replace(File.separatorChar,'/');
       require(Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&f.toRealPath().equals(f)&&hash(f).equals(hashes.get(n)),"World vua thay doi");
       checked++;
      }
     }
     require(checked==hashes.size()&&Files.notExists(session,LinkOption.NOFOLLOW_LINKS),"Khoa world vua thay doi");
    }
    try(var out=java.nio.channels.FileChannel.open(temp,StandardOpenOption.WRITE)){out.force(true);}
    Path dest=Files.move(temp,dir.resolve("world-"+System.currentTimeMillis()+"-"+UUID.randomUUID()+".zip"),StandardCopyOption.ATOMIC_MOVE);
    Care.archiveMarker(dest,server,world.getFileName().toString());return dest;
   }finally{Files.deleteIfExists(temp);}
  }catch(java.nio.channels.OverlappingFileLockException busy){throw new IOException("World dang chay",busy);}
 }
 static void clean(Path p)throws IOException{
  if(!Files.exists(p))return;
  try(var walk=Files.walk(p)){for(var f:walk.sorted(Comparator.reverseOrder()).toList())Files.delete(f);}
 }
 static void swap(Path a,Path b)throws IOException{
  Files.createDirectories(b.getParent());
  Files.move(a,b,StandardCopyOption.ATOMIC_MOVE);
 }
 static final String RPG="Server/config/rpgleveling/player.toml";
 // Skip string contents and comments while retaining source offsets. Only
 // inspect assignments at a top-level TOML statement boundary.
 static String level500(String raw)throws IOException{
  boolean player=false,seen=false;
  int depth=0,a=-1,b=-1;
  Pattern header=Pattern.compile("\\[\\h*(?:player|\"player\"|'player')\\h*\\]\\h*(?:#.*)?");
  Pattern key=Pattern.compile("(?:maxLevel|\"maxLevel\"|'maxLevel')\\h*=\\h*(.*)");
  Pattern number=Pattern.compile("(?:[+]?0|[+]?[1-9](?:_?[0-9])*|0x[0-9A-Fa-f](?:_?[0-9A-Fa-f])*|0o[0-7](?:_?[0-7])*|0b[01](?:_?[01])*)\\h*(?:#.*)?");
  for(int i=0;i<raw.length();){
   char ch=raw.charAt(i);
   if(depth==0&&(i==0||raw.charAt(i-1)=='\n')){
    int end=raw.indexOf('\n',i);if(end<0)end=raw.length();
    int start=i;while(start<end&&" \t".indexOf(raw.charAt(start))>=0)start++;
    String line=raw.substring(start,end).stripTrailing();
    if(line.startsWith("[")){
     player=header.matcher(line).matches();
     if(player){require(!seen,"Trung [player] trong "+RPG);seen=true;}
    }else if(player){
     Matcher m=key.matcher(line);
     if(m.matches()){
      require(a<0,"Trung maxLevel trong "+RPG);
      String value=m.group(1);
      require(number.matcher(value).matches(),"Sai maxLevel trong "+RPG);
      a=start+m.start(1);b=a;
      while(b<end&&" \t#\r".indexOf(raw.charAt(b))<0)b++;
     }
    }
   }
   if(ch=='#'){int end=raw.indexOf('\n',i);i=end<0?raw.length():end;continue;}
   if(ch=='"'||ch==39){
    boolean multi=i+2<raw.length()&&raw.charAt(i+1)==ch&&raw.charAt(i+2)==ch;
    i+=multi?3:1;boolean closed=false;
    while(i<raw.length()){
     char c=raw.charAt(i++);
     if(c=='\\'&&ch=='"'){i++;continue;}
     require(multi||c!='\n',"Sai chuoi TOML");
     if(c!=ch)continue;
     if(!multi){closed=true;break;}
     int count=1;
     while(i<raw.length()&&raw.charAt(i)==ch){count++;i++;}
     require(count<=5,"Sai chuoi TOML");
     if(count>=3){closed=true;break;}
    }
    require(closed,"Thieu dau dong chuoi TOML");continue;
   }
   if(ch=='['||ch=='{')depth++;
   if(ch==']'||ch=='}')require(--depth>=0,"Sai TOML");
   i++;
  }
  require(depth==0&&seen&&a>=0,"Thieu [player] hoac maxLevel trong "+RPG);
  return raw.substring(0,a)+"500"+raw.substring(b);
 }
 static boolean levelOK(Path file)throws IOException{
  if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||!file.toRealPath().equals(file.toAbsolutePath().normalize()))return false;
  String raw=Files.readString(file);
  try{return raw.equals(level500(raw));}catch(IOException invalid){return false;}
 }
 static void prepareLevel(Path root,Path stage,List<String> targets)throws IOException{
  Path current=root.resolve(RPG),incoming=stage.resolve(RPG);
  require(levelOK(incoming),"Goi thieu cau hinh RPG cap 500");
  for(Path dir:List.of(current.getParent().getParent(),current.getParent())){
   if(Files.notExists(dir,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(dir);
   require(dir.toRealPath().equals(dir),"Thu muc lien ket: "+dir);
  }
  if(Files.notExists(current,LinkOption.NOFOLLOW_LINKS))return;
  require(Files.isRegularFile(current,LinkOption.NOFOLLOW_LINKS),"Can kiem tra "+current);
  String raw=Files.readString(current),fixed=level500(raw);
  if(raw.equals(fixed)){targets.remove(RPG);return;}
  System.out.println("Sua maxLevel ve 500. Giu ban cu trong backup.");
  Files.writeString(incoming,fixed);
 }
 static final Map<String,String> EXTERNAL_MODS=Map.of(
  "MutantMonsters-v8.0.8-1.20.1-Forge.jar","9a1835dd388a04c37acb1384e7c39650804103b3dd9d4b3910fd49022d18a4bf\thttps://cdn.modrinth.com/data/derP0ten/versions/CUgYzMnF/MutantMonsters-v8.0.8-1.20.1-Forge.jar",
  "PuzzlesLib-v8.1.36-1.20.1-Forge.jar","103f1d46c16023e346802a9b2024db885cf8dc3a43ee5106bcd5ed8165073efd\thttps://cdn.modrinth.com/data/QAGBst4M/versions/hOfDHA4g/PuzzlesLib-v8.1.36-1.20.1-Forge.jar",
  "ysm-2.6.5-forge+mc1.20.1-release.jar","25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f\thttps://cdn.modrinth.com/data/86xjpqqS/versions/Zqooxsd2/ysm-2.6.5-forge%2Bmc1.20.1-release.jar",
  "photon-forge-1.20.1-1.1.17.jar","3bd09a759744e9e3b3e7315eaafa9dcd27945ef13331148e8b8169950560e5fb\thttps://cdn.modrinth.com/data/gzevkJbM/versions/a7chTVuf/photon-forge-1.20.1-1.1.17.jar");
 static final String PHOTON_MOD="photon-forge-1.20.1-1.1.17.jar";
 static final String YSM_MOD="ysm-2.6.5-forge+mc1.20.1-release.jar";
 static boolean externalMod(String name,String digest){String pinned=EXTERNAL_MODS.get(name);return pinned!=null&&pinned.startsWith(digest+"\t");}
 static boolean approvedExternalSet(Set<String> seen,boolean photonRequired){
  if(seen.equals(EXTERNAL_MODS.keySet()))return true;
  if(photonRequired)return false;
  var legacy=new HashSet<>(EXTERNAL_MODS.keySet());legacy.remove(PHOTON_MOD);
  if(seen.equals(legacy))return true;
  legacy.remove(YSM_MOD);return seen.equals(legacy);
 }
 static boolean photonRequired(ZipFile zip){
  var pat=Pattern.compile("(?:^|/)mods/Isekai-(\\d+\\.\\d+\\.\\d+)[.]jar$");
  for(var e:Collections.list(zip.entries())){
   var m=pat.matcher(e.getName());if(m.find()&&gameVersion(m.group(1)).compareTo(gameVersion("0.3.48"))>=0)return true;
  }
  return false;
 }
 static void externalMods(ZipFile zip,Path mods,Path stage)throws Exception{
  boolean needsPhoton=photonRequired(zip);
  var entry=zip.getEntry("EXTERNAL-MODS.tsv");if(entry==null){require(!needsPhoton,"Thiếu danh sách Photon");return;}
  require(entry.getSize()>0&&entry.getSize()<=4096,"Danh sách mod ngoài không hợp lệ");
  Set<String> seen=new HashSet<>();
  try(var in=zip.getInputStream(entry);var r=new BufferedReader(new InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8))){
   for(String line:r.lines().toList()){
    String[] a=line.split("\\t",3);
    require(a.length==3&&EXTERNAL_MODS.getOrDefault(a[0],"").equals(a[1]+"\t"+a[2])&&seen.add(a[0]),"Mod ngoài không đúng bản đã xác minh");
    Path dest=stage.resolve(a[0]),current=mods.resolve(a[0]);require(!Files.exists(dest,LinkOption.NOFOLLOW_LINKS),"Mod ngoài trùng");
    if(Files.isRegularFile(current,LinkOption.NOFOLLOW_LINKS)&&hash(current).equalsIgnoreCase(a[1]))Files.copy(current,dest);
    else {Files.createFile(dest);verified(a[2],dest,a[1]);}
    require(hash(dest).equalsIgnoreCase(a[1]),"Sai SHA-256 mod ngoài "+a[0]);
   }
  }
  require(approvedExternalSet(seen,needsPhoton),"Thiếu mod phụ");
 }
 static void apply(Path root,boolean server,Path archive,String expected)throws Exception{
  apply(root,server,archive,expected,p->{} );
 }
 static void apply(Path root,boolean server,Path archive,String expected,java.util.function.Consumer<Path> beforeInstall)throws Exception{
  apply(root,server,archive,expected,beforeInstall,false);
 }
 static Path apply(Path root,boolean server,Path archive,String expected,java.util.function.Consumer<Path> beforeInstall,boolean defer)throws Exception{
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
     if(!jar&&!(server&&n.equals(RPG))&&!Set.of(bat,"CHAY-SERVER.bat","Server/SHA256.txt","Server/HUONG-DAN.txt","Server/backup/Backup.class","DANH-SACH-MOD.tsv","00-MRPACK.txt").contains(n))continue;
     require(!n.contains("..")&&!n.contains("\\")&&!n.contains(":")&&(!jar||n.substring(mods.length()+1).matches("[^/]+[.]jar")),"Duong dan khong hop le");
     Path out=stage.resolve(n);
     Files.createDirectories(out.getParent());
     try(var in=zip.getInputStream(e)){Files.copy(in,out);}
     if(!jar)targets.add(n);
    }
   externalMods(zip,root.resolve(mods),stage.resolve(mods));
   var delta=zip.getEntry("SMART.tsv");
   if(delta!=null){
    try(var reader=new BufferedReader(new InputStreamReader(zip.getInputStream(delta),java.nio.charset.StandardCharsets.UTF_8))){
     for(String line:reader.lines().toList()){
      String[] a=line.split("\t",2);
      require(a.length==2&&a[1].matches("[^/:\\\\]+[.]jar")&&!a[1].contains(".."),"Sai ten mod");
      Path from=root.resolve(mods).resolve(a[1]),to=stage.resolve(mods).resolve(a[1]);
      require(Files.isRegularFile(from,LinkOption.NOFOLLOW_LINKS),"Thieu mod");
      Files.copy(from,to);
      require(hash(to).equals(a[0]),"Mod da thay doi");
     }
    }
   }
   }
   require(Files.isRegularFile(stage.resolve(bat))&&(!server||targets.contains("CHAY-SERVER.bat")&&targets.contains("Server/SHA256.txt")),"Goi khong dung loai");
   // Avoid undoing a newer standalone launcher via Smart/full install.
   Path installedBat=root.resolve(bat);
   String kind=server?"server":"client";
   if(Files.isRegularFile(installedBat,LinkOption.NOFOLLOW_LINKS)&&Files.size(installedBat)<4194304){
    var local=launcherVersion(installedBat,kind);
    var bundled=launcherVersion(stage.resolve(bat),kind);
    if(local!=null&&bundled!=null&&local.compareTo(bundled)>0)targets.remove(bat);
   }
   try(var jars=Files.list(stage.resolve(mods))){
    require(jars.filter(p->p.getFileName().toString().startsWith("Isekai-")).count()==1,"Thieu mod Isekai");
   }
   String marker=server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt";
   Files.writeString(stage.resolve(marker),"ISEKAI "+(server?"server":"client"));
   targets.add(marker);
   if(server){
    require(root.resolve("Server").toRealPath().equals(root.resolve("Server")),"Sai Server");
    // Existing RPG settings are user-owned. Only SUA-RPG requests a cap migration.
    if(Files.exists(root.resolve(RPG),LinkOption.NOFOLLOW_LINKS)){
     require(validLevel(root.resolve(RPG)),"Kiem tra "+RPG);
     targets.remove(RPG);
    }else prepareLevel(root,stage,targets);
    Files.createDirectories(root.resolve("Server/backup"));
   }
   for(String t:targets){
    Path dest=root.resolve(t);
    require(!Files.isSymbolicLink(dest)&&dest.getParent().toRealPath().equals(dest.getParent()),"Khong ho tro thu muc lien ket: "+dest);
   }
   require(version(stage,server)!=null,"Goi khong dung ISEKAI");
   boolean same=true;
   for(String n:targets){
    Path before=root.resolve(n),after=stage.resolve(n);
    if(!Files.exists(before)){same=false;break;}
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
   if(same){System.out.println("Da khop ban phat hanh.");return null;}
   Care.protect(root,server);
   if(server)backupWorld(root);
   idle(root,server);
   var additions=stageDefaults(root,stage,server);
   targets.addAll(additions);
   Snapshot snapshot=new Snapshot(root,server,version(stage,server));
   Path backup=Files.createTempDirectory(root,"ISEKAI-backup-");
   require(!Files.exists(journal(server)),"Can khoi phuc truoc");
   var absent=new ArrayList<String>();
   for(String n:targets)if(Files.notExists(root.resolve(n),LinkOption.NOFOLLOW_LINKS))absent.add(n);
   Files.write(backup.resolve(".absent"),absent,StandardOpenOption.CREATE_NEW,StandardOpenOption.SYNC);
   if(defer)Files.createFile(backup.resolve(".paired"));
   idle(root,server);
   record(backup,server);
   List<String> installed=new ArrayList<>(),saved=new ArrayList<>();
   try{
    for(String n:targets){
     Path dest=root.resolve(n);
     if(additions.contains(n)){
      beforeInstall.accept(dest);
      require(dest.getParent().toRealPath().equals(dest.getParent()),"Kiem tra "+dest);
      Files.move(stage.resolve(n),dest);
      installed.add(n);
      continue;
     }
     if(Files.exists(dest)){swap(dest,backup.resolve(n));saved.add(n);}
     beforeInstall.accept(dest);swap(stage.resolve(n),dest);installed.add(n);
    }
    snapshot.verify();
    Care.protect(root,server);
    for(String n:additions)require(unchangedDefault(root.resolve(n),n,server),"Cau hinh vua thay doi");
    if(!defer)Files.delete(journal(server));
    System.out.println("Da dong bo mods. Ban cu: "+backup);return backup;
   }catch(Exception failure){
    Collections.reverse(installed);Collections.reverse(saved);
    System.err.println("Dang khoi phuc tu "+backup);
    for(String n:installed)try{if(!additions.contains(n)||unchangedDefault(root.resolve(n),n,server))swap(root.resolve(n),stage.resolve(n));}catch(IOException err){failure.addSuppressed(err);}
    for(String n:saved)try{if(!Files.exists(root.resolve(n)))swap(backup.resolve(n),root.resolve(n));}catch(IOException err){failure.addSuppressed(err);}
    try{snapshot.verify();}catch(Exception restore){failure.addSuppressed(restore);}
    if(failure.getSuppressed().length==0)Files.deleteIfExists(journal(server));
    throw failure;
   }
  }finally{clean(stage);}
 }
 static String version(Path root,boolean server)throws IOException{
  Path game=server?root.resolve("Server"):root, mods=game.resolve("mods");
  boolean launcher=Files.isRegularFile(root.resolve("CHAY-SERVER.bat"))||
    (server&&Files.isRegularFile(root.resolve("ISEKAI-SERVER.txt"))&&Files.isDirectory(game));
  if(!Files.exists(mods,LinkOption.NOFOLLOW_LINKS)&&Files.isRegularFile(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"))
    &&server==launcher&&game.toRealPath().equals(game))return "can sua";
  if(!Files.isDirectory(mods)||!mods.toRealPath().equals(mods)
    ||server!=launcher
    ||(!server&&(Files.exists(game.resolve("server.properties"))||Files.exists(game.resolve("Server/mods"))
      ||Files.exists(root.resolve("ISEKAI-SERVER.txt"))||Files.exists(root.resolve("libraries/net/minecraft/server")))))return null;
  try(var files=Files.list(mods)){
   var all=files.toList();
   boolean clientMod=all.stream().anyMatch(p->p.getFileName().toString().toLowerCase(Locale.ROOT).startsWith("embeddium-"));
   if(server&&Files.exists(root.resolve("ISEKAI-CLIENT.txt")))return null;
   if(!server&&!clientMod&&!Files.isRegularFile(root.resolve("DANH-SACH-MOD.tsv"))&&!Files.isRegularFile(root.resolve("ISEKAI-CLIENT.txt")))return null;
   var jars=all.stream().filter(p->p.getFileName().toString().matches("(?i)isekai-.*[.]jar")).toList();
   boolean known=Files.isRegularFile(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"));
   if(known&&jars.size()!=1)return "can sua";
   if(jars.size()!=1||!Files.isRegularFile(jars.get(0),LinkOption.NOFOLLOW_LINKS))return null;
   try(var z=new ZipFile(jars.get(0).toFile())){
    var entry=z.getEntry("META-INF/mods.toml");
    if(entry==null)return known?"can sua":null;
    try(var in=z.getInputStream(entry)){
     String meta=new String(in.readNBytes(65536),java.nio.charset.StandardCharsets.UTF_8);
     var m=Pattern.compile("(?m)^modId=\"isekai\"\\Rversion=\"([0-9]+[.][0-9]+[.][0-9]+)\"").matcher(meta);
     return m.find()?m.group(1):known?"can sua":null;
    }
   }catch(ZipException e){return known?"can sua":null;}
  }
 }
 static void inspect(Map<Path,String> found,Path dir,boolean server){
  try{
   if(!Files.isDirectory(dir.resolve(server?"Server/mods":"mods"))&&!Files.isRegularFile(dir.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt")))return;
   Path real=dir.toRealPath();
   for(Path p:real)if(p.toString().matches("(?i)(ISEKAI-backup-.*|[.]isekai-new-.*|ISEKAI-backups)"))return;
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
 static Path choose(boolean server,BufferedReader input)throws IOException{
  if(Launcher.live!=null){Path selected=Launcher.live.planRoot(server);if(selected!=null){require(version(selected,server)!=null,"Thu muc da thay doi");return selected;}}
  var found=new LinkedHashMap<Path,String>();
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
  if(Launcher.live!=null)return Launcher.live.pick(found,server);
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
  return manual(server,input);
 }
 static Path manual(boolean server,BufferedReader input)throws IOException{
  var found=new LinkedHashMap<Path,String>();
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
 static void idle(Path root,boolean server)throws Exception{
  String pattern=server?"forgeserver|win_args.txt|net.minecraft.server.Main":"net.minecraft.client.main.Main|forgeclient|KnotClient";
  String target=(server?root.resolve("Server"):root).toString();
  if(File.separatorChar=='\\'){
   var builder=new ProcessBuilder("powershell.exe","-NoProfile","-NonInteractive","-Command",
    "$ErrorActionPreference='Stop'; Get-CimInstance Win32_Process | Where-Object { $_.Name -in 'java.exe','javaw.exe' } | ForEach-Object { $c=$_.CommandLine; if($c -match '"+pattern+"'){ $c=$c.Replace('/','\\').Replace([string][char]34,''); if($c.IndexOf($env:ISEKAI_TARGET,[StringComparison]::OrdinalIgnoreCase) -ge 0 -or $c -notmatch '--gameDir[ =]+[a-zA-Z]:'){exit 2} } }");
   builder.environment().put("ISEKAI_TARGET",target);
   var check=builder.inheritIO().start();
   require(check.waitFor(20,java.util.concurrent.TimeUnit.SECONDS)&&check.exitValue()==0,"Hay dong Minecraft, dung server bang stop va kiem tra quyen doc tien trinh");
  }else try(var processes=ProcessHandle.allProcesses()){
   require(processes.noneMatch(p->p.info().command().orElse("").endsWith("/java")&&Pattern.compile(pattern).matcher(p.info().commandLine().orElse("")).find()),"Dong Minecraft va dung server bang stop");
  }
 }
 static final Path state=Path.of(System.getProperty("user.home"),".isekai");
 static final Path committed=state.resolve("pair.done");
 static void commitPair()throws IOException{
  var names=new ArrayList<String>();
  for(boolean side:new boolean[]{false,true})if(Files.exists(journal(side)))names.add(Files.readString(journal(side)));
  Path tmp=Files.createTempFile(state,"commit-",".tmp");
  Files.write(tmp,names,StandardOpenOption.WRITE,StandardOpenOption.SYNC);
  Files.move(tmp,committed,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
 }
 static boolean completed(boolean server)throws IOException{
  Path j=journal(server);
  if(!Files.isRegularFile(committed)||!Files.exists(j))return false;
  if(!Files.readAllLines(committed).contains(Files.readString(j)))return false;
  Files.delete(j);return true;
 }
 static Path catalog(String dir,String sums)throws Exception{
  String digest=expectedBat(sums,"MODS.txt");
  Path index=state.resolve("mods-"+digest+".txt");
  if(!Files.isRegularFile(index)||!hash(index).equalsIgnoreCase(digest)){
   Path tmp=Files.createTempFile(state,"check-",".tmp");
   try{
    retry(()->{fetchBat(dir+"MODS.txt",tmp);return true;});
    require(hash(tmp).equalsIgnoreCase(digest),"Sai SHA-256 MODS.txt");
    Files.move(tmp,index,StandardCopyOption.REPLACE_EXISTING);
   }finally{Files.deleteIfExists(tmp);}
  }
  return index;
 }
 // Read only Forge mod declarations, never dependency IDs.
 static Set<String> modIds(Path file)throws IOException{
  var ids=new HashSet<String>();
  try(var zip=new ZipFile(file.toFile())){
   var entry=zip.getEntry("META-INF/mods.toml");
   if(entry==null)return ids;
   try(var in=zip.getInputStream(entry)){
    boolean mod=false;
    var id=Pattern.compile("modId\\s*=\\s*[\"']([a-z][a-z0-9_]*)[\"']");
    for(String line:new String(in.readNBytes(131072),java.nio.charset.StandardCharsets.UTF_8).split("\\R")){
     line=line.strip();
     if(line.startsWith("["))mod=line.startsWith("[[mods]]");
     if(mod){
      var match=id.matcher(line);
      if(match.lookingAt())ids.add(match.group(1));
     }
    }
   }
  }catch(ZipException ignored){}
  return ids;
 }
 static boolean healthy(Path root,boolean server,Path index)throws Exception{
  if(server&&!validLevel(root.resolve(RPG))){
   System.out.println("Kiem tra "+RPG+"");return false;
  }
  return healthyMods(root,server,index);
 }
 static boolean healthyMods(Path root,boolean server,Path index)throws Exception{
  Path mods=root.resolve(server?"Server/mods":"mods");
  var names=new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
  var hashes=new HashSet<String>();
  boolean checkedLauncher=false;
  for(String line:Files.readAllLines(index)){
   String[] fields=line.split("\\t",3);
   if(server&&fields[0].equals("SUPPORT")){
    require(fields.length==3&&Set.of("Server/SHA256.txt","Server/backup/Backup.class").contains(fields[2]),"Sai MODS.txt");
    Path file=root.resolve(fields[2]);
    if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||!hash(file).equalsIgnoreCase(fields[1])){
     System.out.println("Thieu hoac hong: "+fields[2]);return false;
    }
   }
   if(server&&fields[0].equals("LAUNCHER")){
    require(!checkedLauncher&&fields.length==3&&fields[2].equals("CHAY-SERVER.bat"),"Sai MODS.txt");
    Path bat=root.resolve(fields[2]);
    if(!Files.isRegularFile(bat,LinkOption.NOFOLLOW_LINKS)||!hash(bat).equalsIgnoreCase(fields[1])){
     System.out.println("Thieu hoac hong: CHAY-SERVER.bat");return false;
    }
    checkedLauncher=true;
   }
   if(!fields[0].equals(server?"SERVER":"CLIENT"))continue;
   require(fields.length==3&&fields[2].endsWith(".jar")&&Path.of(fields[2]).getNameCount()==1&&!Path.of(fields[2]).isAbsolute(),"Sai MODS.txt");
   Path jar=mods.resolve(fields[2]);
   if(!Files.isRegularFile(jar,LinkOption.NOFOLLOW_LINKS)||!hash(jar).equalsIgnoreCase(fields[1])){
    System.out.println("Thieu hoac hong: "+jar.getFileName());return false;
   }
   names.add(fields[2]);hashes.add(fields[1].toLowerCase(Locale.ROOT));
  }
  require(!server||checkedLauncher,"Thieu SHA-256 CHAY-SERVER.bat");
  Set<String> official=null;
  require(!names.isEmpty(),"Thieu danh sach mod");
  try(var list=Files.list(mods)){
   for(Path extra:list.toList()){
    String name=extra.getFileName().toString();
    if(!names.contains(name)&&name.toLowerCase(Locale.ROOT).endsWith(".jar")&&Files.isRegularFile(extra,LinkOption.NOFOLLOW_LINKS)){
     if(official==null){
      official=new HashSet<>();
      for(String jar:names)official.addAll(modIds(mods.resolve(jar)));
     }
     if(server&&modIds(extra).contains("isekaicode")){System.out.println("Giftcode da tich hop: "+name);return false;}
     if(!hashes.contains(hash(extra))&&Collections.disjoint(official,modIds(extra)))continue;
     System.out.println("Trung mod: "+name);return false;
    }
   }
  }
  return true;
 }
 static void requireSpace(long usable,long required,String label)throws IOException{
  require(usable>=0&&required>=0&&usable>=required,"Thieu dung luong "+label+" (can "+required/1048576+" MiB)");
 }
 static void space(Path tmp,Path... roots)throws IOException{
  var bytes=new HashMap<FileStore,Long>();
  for(Path root:roots)if(root!=null){
   bytes.merge(Files.getFileStore(root),Care.reserve(root,Files.isDirectory(root.resolve("Server/mods"))),Math::addExact);
   bytes.merge(Files.getFileStore(tmp),536870912L,Long::sum);
  }
  for(var e:bytes.entrySet())requireSpace(e.getKey().getUsableSpace(),e.getValue(),e.getKey().toString());
 }
 static Path receipt(String side){return state.resolve(side+".restart");}
 static void checkRestart(String side)throws Exception{
  Path pending=receipt(side);
  if(!Files.exists(pending))return;
  var lines=Files.readAllLines(pending);
  Path self=Path.of(System.getenv("SELF")).toRealPath();
  if(lines.size()!=4||!lines.get(0).equals(self.toString())||!lines.get(2).matches("[a-fA-F0-9]{64}")||!lines.get(3).matches("[a-fA-F0-9]{64}")){
   Files.move(pending,state.resolve(side+"-"+UUID.randomUUID()+".restart.old"));
   System.out.println("Da tach nhat ky BAT cu, kiem tra lai tu GitHub");
   return;
  }
  Path backup=Path.of(lines.get(1));
  String current=hash(self);
  if(!current.equals(lines.get(2))&&!current.equals(lines.get(3))){
   require(backup.toRealPath().getParent().equals(state.resolve("backups").resolve(side))&&hash(backup).equals(lines.get(2)),"Kiem tra ban sao BAT");
   Path tmp=Files.createTempFile(self.getParent(),".recover-",".tmp");
   Files.copy(backup,tmp,StandardCopyOption.REPLACE_EXISTING);
   Files.move(tmp,self,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   Files.delete(pending);
   throw new IOException("Da phuc hoi BAT. Hay mo lai.");
  }
  Files.delete(pending);
  System.out.println("Da xac minh BAT sau gian doan");
 }
 static Path journal(boolean server){return state.resolve(server?"server.pending":"client.pending");}
 static void record(Path backup,boolean server)throws IOException{
  Files.createDirectories(state);
  Path temp=Files.createTempFile(state,"pending-",".tmp");
  Files.writeString(temp,backup.toString(),StandardOpenOption.WRITE,StandardOpenOption.SYNC);
  Files.move(temp,journal(server),StandardCopyOption.ATOMIC_MOVE);
 }
 static Path pendingBackup(boolean server)throws Exception{
  Path pending=journal(server);
  if(!Files.exists(pending)||completed(server))return null;
  Path backup=Path.of(Files.readString(pending));
  require(backup.getFileName().toString().matches("ISEKAI-backup-[0-9]+")&&backup.toRealPath().equals(backup),"Kiem tra "+pending);
  return backup;
 }
 static void recover(boolean server)throws Exception{recoverSides(server);}
 static void recoverTogether()throws Exception{recoverSides(false,true);}
 // Validate every pending root and hold every root lock before restoring either
 // side. A busy or locked peer must not turn an interrupted BOTH into a mixed pair.
 static void recoverSides(boolean... sides)throws Exception{
  Path[] backups=new Path[sides.length];
  var channels=new java.nio.channels.FileChannel[sides.length];
  var locks=new java.nio.channels.FileLock[sides.length];
  for(int i=0;i<sides.length;i++){
   backups[i]=pendingBackup(sides[i]);
   if(backups[i]!=null)idle(backups[i].getParent(),sides[i]);
  }
  try{
   for(int i=0;i<sides.length;i++)if(backups[i]!=null){
    channels[i]=java.nio.channels.FileChannel.open(backups[i].getParent().resolve(".isekai-update.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);
    try{locks[i]=channels[i].tryLock();}
    catch(java.nio.channels.OverlappingFileLockException busy){throw new IOException("Dang cap nhat",busy);}
    require(locks[i]!=null,"Dang cap nhat");
   }
   for(int i=0;i<sides.length;i++)if(backups[i]!=null)idle(backups[i].getParent(),sides[i]);
   for(int i=0;i<sides.length;i++)if(backups[i]!=null){
    idle(backups[i].getParent(),sides[i]);
    restorePending(backups[i],sides[i]);
   }
  }finally{
   for(int i=sides.length-1;i>=0;i--)try{
    if(locks[i]!=null)locks[i].close();
   }finally{if(channels[i]!=null)channels[i].close();}
  }
 }
 static void restorePending(Path backup,boolean server)throws Exception{
   Path root=backup.getParent(),pending=journal(server);
   var names=server?List.of(RPG,"Server/mods","CHAY-SERVER.bat","Server/backup/Backup.class","Server/SHA256.txt","Server/HUONG-DAN.txt","CAP-NHAT-SERVER.bat","ISEKAI-SERVER.txt"):
    List.of("mods","DANH-SACH-MOD.tsv","00-MRPACK.txt","CAP-NHAT-CLIENT.bat","ISEKAI-CLIENT.txt");
   Path manifest=backup.resolve(".absent");
   var absent=Files.exists(manifest)?Files.readAllLines(manifest):List.<String>of();
   for(String n:defaultPaths(server)){
    if(!absent.contains(n))continue;
    Path file=root.resolve(n);
    if(unchangedDefault(file,n,server))swap(file,Files.createTempDirectory(backup,"partial-").resolve(n));
   }
   for(String n:names){
    Path old=backup.resolve(n),dest=root.resolve(n);
    if(!Files.exists(old)){
     if(absent.contains(n)&&Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){
      require(dest.toRealPath().equals(dest),"Kiem tra "+dest);
      swap(dest,Files.createTempDirectory(backup,"partial-").resolve(n));
     }
     continue;
    }
    require(old.toRealPath().equals(old)&&dest.getParent().toRealPath().equals(dest.getParent()),"Kiem tra "+old);
    if(Files.exists(dest))swap(dest,Files.createTempDirectory(backup,"partial-").resolve(n));
    swap(old,dest);
   }
   Files.delete(pending);
   System.out.println("Da phuc hoi sau gian doan: "+root);
 }
 // Game releases restarted at 0.0.1 after 3.8.4. Launcher versions keep their own ordering.
 static Runtime.Version gameVersion(String v){
  if(!v.matches("[0-9]+[.][0-9]+[.][0-9]+")||v.equals("0.0.0"))throw new IllegalArgumentException(v);
  return number((v.startsWith("0.")?"2.":"1.")+v);
 }
 static Runtime.Version number(String v){return Runtime.Version.parse(v.replaceFirst("([.]0)+$",""));}
 // Only inspect the updater's own flat backup layout. Never follow links.
 static long backupSize(Path dir,boolean server)throws IOException{
  String mods=server?"Server/mods":"mods";
  var names=server?Set.of(RPG,"CHAY-SERVER.bat","Server/backup/Backup.class","Server/SHA256.txt","Server/HUONG-DAN.txt","CAP-NHAT-SERVER.bat","ISEKAI-SERVER.txt"):
   Set.of("DANH-SACH-MOD.tsv","00-MRPACK.txt","CAP-NHAT-CLIENT.bat","ISEKAI-CLIENT.txt");
  if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)||!dir.toRealPath().equals(dir))return -1;
  long bytes=0;
  boolean pack=false,manifest=false;
  var dirs=new ArrayDeque<Path>();dirs.add(dir);
  while(!dirs.isEmpty()){
   try(var children=Files.newDirectoryStream(dirs.remove())){
    for(Path f:children){
     if(Files.isSymbolicLink(f)||!f.toRealPath().equals(f))return -1;
     String n=dir.relativize(f).toString().replace(File.separatorChar,'/');
     if(Files.isDirectory(f,LinkOption.NOFOLLOW_LINKS)){
      if(!n.equals(mods)&&!(server&&(n.equals("Server")||n.equals("Server/backup")||n.equals("Server/config")||n.equals("Server/config/rpgleveling"))))return -1;
      dirs.add(f);
     }else if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS))return -1;
     else{
      if(n.equals(".absent")){
       if(Files.size(f)>2048)return -1;
       for(String s:Files.readAllLines(f))if(!names.contains(s)&&!s.equals(mods)&&!defaultPaths(server).contains(s))return -1;
       manifest=true;
      }else if(n.startsWith(mods+"/")&&n.endsWith(".jar")){
       if(f.getFileName().toString().matches("Isekai-[0-9]+[.][0-9]+[.][0-9]+[.]jar"))pack=true;
      }else if(!names.contains(n)&&!n.equals(".paired"))return -1;
      bytes+=Files.size(f);
     }
    }
   }
  }
  return manifest&&pack?bytes:-1;
 }
 static void giftFile(Path root){
  Path file=root.resolve("Server/giftcode.txt");
  try{
   if(!file.getParent().toRealPath().equals(file.getParent()))throw new IOException("Lien ket Server");
   try{Files.writeString(file,"# ISEKAI Giftcode 2.0 - UTF-8\n",StandardOpenOption.CREATE_NEW);}
   catch(FileAlreadyExistsException exists){
    if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))throw exists;
   }
   System.out.println("Giftcode: "+file.toAbsolutePath());
  }catch(IOException ex){System.err.println("Kiem tra quyen truy cap "+file+": "+ex);}
 }
 // A backup must match one complete release, never a union of different packs.
 static Map<String,String> entries(Path index,boolean server)throws IOException{
  var result=new HashMap<String,String>();
  for(String line:Files.readAllLines(index)){
   String[] f=line.split("\t",3);
   if(f.length==3&&f[0].equals(server?"SERVER":"CLIENT"))result.put(f[2],f[1]);
  }
  return result;
 }
 static Path backupIndex(Path dir,boolean server,Map<Path,Map<String,String>> catalogs)throws Exception{
  Path mods=dir.resolve(server?"Server/mods":"mods");
  for(var entry:catalogs.entrySet()){
   var jars=entry.getValue();
   if(jars.isEmpty()||jars.keySet().stream().noneMatch(n->n.startsWith("Isekai-")&&Files.isRegularFile(mods.resolve(n),LinkOption.NOFOLLOW_LINKS)))continue;
   if(healthyMods(dir,server,entry.getKey()))return entry.getKey();
  }
  return null;
 }
 static void configDirectory(Path path)throws IOException{
  if(Files.notExists(path,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(path);
  require(Files.isDirectory(path,LinkOption.NOFOLLOW_LINKS)&&path.toRealPath().equals(path),"Thu muc khong an toan: "+path);
 }
 static void configWrite(Path path,byte[] bytes,boolean replace)throws IOException{
  Path tmp=Files.createTempFile(path.getParent(),".isekai-",".tmp");
  try{
   Files.write(tmp,bytes);
   if(replace)Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   else Files.move(tmp,path);
  }finally{Files.deleteIfExists(tmp);}
 }
 static final String YSM_CONFIG="yes_steve_model-server.toml";
 static final String YSM_DEFAULT="DefaultModelId = \"default\"\nDefaultModelTexture = \"default\"\nCanSwitchModel = false\nClientNotDisplayModels = []\n";
 static String ysmFixed(String raw)throws IOException{
  require(raw.length()<=131072,"Cau hinh YSM qua lon");
  var assignments=Pattern.compile("(?m)^\\h*CanSwitchModel\\h*=").matcher(raw);
  require(assignments.find()&&!assignments.find(),"CanSwitchModel thieu hoac trung");
  var value=Pattern.compile("(?m)^(\\h*CanSwitchModel\\h*=\\h*)(true|false)(\\h*(?:#[^\\r\\n]*)?)(?=\\r?$)").matcher(raw);
  require(value.find(),"CanSwitchModel khong hop le");
  return raw.substring(0,value.start(2))+"false"+raw.substring(value.end(2));
 }
 static void safeConfigParents(Path base,Path target)throws IOException{
  require(target.normalize().startsWith(base)&&!target.equals(base),"Duong dan cau hinh khong an toan");
  Path current=base;
  for(Path component:base.relativize(target)) {current=current.resolve(component);configDirectory(current);}
 }
 static final String YSM_WHEEL="key_key.yes_steve_model.animation_roulette.desc:";
 static String ysmOptions(String raw)throws IOException{
  require(raw.length()<=4194304,"options.txt qua lon");
  String lineEnd=raw.contains("\r\n")?"\r\n":"\n";
  var matcher=Pattern.compile("(?m)^"+Pattern.quote(YSM_WHEEL)+"([^\r\n]*)").matcher(raw);
  int a=-1,b=-1;String old="";
  if(matcher.find()){a=matcher.start(1);b=matcher.end(1);old=matcher.group(1);require(!matcher.find(),"Trung phim YSM");}
  if(a>=0&&!old.equals("key.keyboard.z")&&!old.equals("key.keyboard.z:NONE")&&!old.equals("key.keyboard.z:none"))return raw;
  boolean used=raw.lines().anyMatch(line->line.startsWith("key_")&&!line.startsWith(YSM_WHEEL)&&(line.endsWith(":key.keyboard.f10")||line.endsWith(":key.keyboard.f10:NONE")||line.endsWith(":key.keyboard.f10:none")));
  String key=used?"key.keyboard.unknown":"key.keyboard.f10";
  return a>=0?raw.substring(0,a)+key+raw.substring(b):raw+(raw.isEmpty()||raw.endsWith("\n")?"":lineEnd)+YSM_WHEEL+key+lineEnd;
 }
 // Defaults are strictly additive. Never edit saves, options, or existing TOML files.
 // Only newly created defaults participate. Existing user settings are never replacements.
 static final List<String> PRESETS=List.of("celestial-fx","food","hud-studio","hud","hud65","quick13");
 static String defaultYsm(boolean server){return (server?"Server/":"")+"defaultconfigs/"+YSM_CONFIG;}
 static List<String> defaultPaths(boolean server){
  var paths=new ArrayList<String>();
  if(!server)for(String id:PRESETS)paths.add("config/isekai-"+id+".properties");
  paths.add(defaultYsm(server));
  return paths;
 }
 static byte[] defaultBytes(String n,boolean server)throws IOException{
  if(defaultYsm(server).equals(n))return YSM_DEFAULT.getBytes(java.nio.charset.StandardCharsets.UTF_8);
  require(defaultPaths(server).contains(n),"Sai tep mac dinh");
  try(var in=Update.class.getResourceAsStream("/"+Path.of(n).getFileName())){
   require(in!=null,"Thieu cau hinh: "+n);
   return in.readAllBytes();
  }
 }
 static List<String> stageDefaults(Path root,Path stage,boolean server)throws IOException{
  var result=new ArrayList<String>();
  for(String n:defaultPaths(server)){
   if(n.equals(defaultYsm(server))&&!Files.isRegularFile(stage.resolve(server?"Server/mods":"mods").resolve(YSM_MOD),LinkOption.NOFOLLOW_LINKS))continue;
   Path dest=root.resolve(n);
   configDirectory(dest.getParent());
   if(Files.notExists(dest,LinkOption.NOFOLLOW_LINKS)){
    Path out=stage.resolve(n);
    Files.createDirectories(out.getParent());
    Files.write(out,defaultBytes(n,server),StandardOpenOption.CREATE_NEW);
    result.add(n);
   }else require(Files.isRegularFile(dest,LinkOption.NOFOLLOW_LINKS)&&dest.toRealPath().equals(dest),"Kiem tra "+dest);
  }
  return result;
 }
 static boolean unchangedDefault(Path file,String n,boolean server)throws IOException{
  byte[] original=defaultBytes(n,server);
  return Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)&&file.toRealPath().equals(file)
   &&Files.size(file)==original.length&&Arrays.equals(original,Files.readAllBytes(file));
 }
 static void ysmDefaults(Path root,boolean server)throws IOException{
  Path game=server?root.resolve("Server"):root;
  if(!Files.isRegularFile(game.resolve("mods").resolve(YSM_MOD),LinkOption.NOFOLLOW_LINKS))return;
  require(game.toRealPath().equals(game),"Thu muc game khong an toan");
  Path defaults=game.resolve("defaultconfigs");configDirectory(defaults);
  Path cfg=defaults.resolve(YSM_CONFIG);
  if(Files.notExists(cfg,LinkOption.NOFOLLOW_LINKS))configWrite(cfg,YSM_DEFAULT.getBytes(java.nio.charset.StandardCharsets.UTF_8),false);
 }
 static void clientDefaults(Path real)throws IOException{
  Path config=real.resolve("config");configDirectory(config);
  for(String id:List.of("celestial-fx","food","hud-studio","hud","hud65","quick13")){
   String name="isekai-"+id+".properties";
   Path target=config.resolve(name);
   if(!Files.notExists(target,LinkOption.NOFOLLOW_LINKS))continue;
   try(var in=Update.class.getResourceAsStream("/"+name)){
    require(in!=null,"Thieu cau hinh: "+name);
    configWrite(target,in.readAllBytes(),false);
   }
  }
 }
 // Separate from disposable mod backups. Snapshot files are copies, never hard links.
 static final class Snapshot {
  final Path game,dir,objects,index;
  final Map<Path,String> files=new LinkedHashMap<>();
  Snapshot(Path root,boolean server,String target)throws Exception{
   game=server?root.resolve("Server"):root;
   dir=root.resolve("ISEKAI-backups");configDirectory(dir);
   objects=dir.resolve("objects");configDirectory(objects);
   for(String name:List.of("config","defaultconfigs","resourcepacks","options.txt","optionsof.txt","servers.dat","server.properties","user_jvm_args.txt","giftcode.txt","treasure.txt")){
    Path entry=game.resolve(name);
    if(Files.notExists(entry,LinkOption.NOFOLLOW_LINKS))continue;
    try(var walk=Files.walk(entry)){
     for(Path f:walk.toList()){
      require(!Files.isSymbolicLink(f)&&f.toRealPath().equals(f),"Kiem tra lien ket "+f);
      if(Files.isDirectory(f,LinkOption.NOFOLLOW_LINKS))continue;
      require(Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS),"Kiem tra du lieu "+f);
      String digest=hash(f);
      Path obj=objects.resolve(digest);
      if(Files.notExists(obj,LinkOption.NOFOLLOW_LINKS)){
       Path tmp=Files.createTempFile(objects,"copy-",".tmp");
       try{
        Files.copy(f,tmp,StandardCopyOption.REPLACE_EXISTING);
        require(hash(tmp).equals(digest),"Sao luu khong khop: "+f);
        Files.move(tmp,obj);
       }finally{Files.deleteIfExists(tmp);}
      }else require(Files.isRegularFile(obj,LinkOption.NOFOLLOW_LINKS)&&obj.toRealPath().equals(obj)&&hash(obj).equals(digest),"Kiem tra ban sao "+obj);
      files.put(f,digest);
     }
    }
   }
   var lines=new ArrayList<String>();
   files.forEach((f,h)->lines.add(h+"  "+game.relativize(f)));
   index=Files.createTempFile(dir,(server?"server-":"client-")+target.replaceAll("[^0-9.]","")+"-",".sha256");
   try{Files.write(index,lines,StandardOpenOption.WRITE,StandardOpenOption.SYNC);Care.sign(index);}
   catch(Exception e){Files.deleteIfExists(index);throw e;}
   System.out.println("Ban sao ca nhan: "+files.size()+" tep, "+index);
  }
  void verify()throws Exception{
   IOException mismatch=null;
   for(var e:files.entrySet()){
    Path dest=e.getKey();String h=e.getValue();
    if(Files.isRegularFile(dest,LinkOption.NOFOLLOW_LINKS)&&dest.toRealPath().equals(dest)&&hash(dest).equals(h))continue;
    if(mismatch==null)mismatch=new IOException("Du lieu ca nhan thay doi, huy cap nhat: "+dest);
    try{
     Path obj=objects.resolve(h);
     require(obj.toRealPath().equals(obj)&&hash(obj).equals(h),"Ban sao hong "+obj);
     if(!dest.getParent().equals(game))safeConfigParents(game,dest.getParent());
     if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){
      require(Files.isRegularFile(dest,LinkOption.NOFOLLOW_LINKS)&&dest.toRealPath().equals(dest),"Kiem tra "+dest);
      Files.copy(dest,Files.createTempFile(dir,"conflict-",".bak"),StandardCopyOption.REPLACE_EXISTING);
     }
     Path tmp=Files.createTempFile(dest.getParent(),".restore-",".tmp");
     try{
      Files.copy(obj,tmp,StandardCopyOption.REPLACE_EXISTING);
      require(hash(tmp).equals(h),"Loi khoi phuc "+dest);
      Files.move(tmp,dest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
      require(hash(dest).equals(h),"Sai du lieu "+dest);
     }finally{Files.deleteIfExists(tmp);}
    }catch(Exception error){mismatch.addSuppressed(error);}
   }
   if(mismatch!=null)throw mismatch;
  }
 }
 static boolean validLevel(Path file)throws IOException{
  if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||!file.toRealPath().equals(file.toAbsolutePath().normalize()))return false;
  try{level500(Files.readString(file));return true;}catch(IOException bad){return false;}
 }
 static byte[] historyFile(String url)throws Exception{
  var req=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).build();
  var res=http.send(req,HttpResponse.BodyHandlers.ofByteArray());
  require(res.statusCode()==200&&res.body().length<=262144,"Khong co danh sach cu");
  return res.body();
 }
 static void history(Path dir,boolean server,Map<Path,Map<String,String>> catalogs,Set<String> tried){
  if(tried.size()>=8)return;
  try(var list=Files.newDirectoryStream(dir.resolve(server?"Server/mods":"mods"),"Isekai-*.jar")){
   var it=list.iterator();
   if(!it.hasNext())return;
   String jar=it.next().getFileName().toString();
   if(it.hasNext()||!jar.matches("Isekai-[0-9]{1,3}[.][0-9]{1,3}[.][0-9]{1,4}[.]jar")
     ||catalogs.values().stream().anyMatch(m->m.containsKey(jar))||!tried.add(jar))return;
   String url=base+"download/v"+jar.substring(7,jar.length()-4)+"/";
   String digest=expectedBat(new String(historyFile(url+"SHA256.txt"),java.nio.charset.StandardCharsets.UTF_8),"MODS.txt");
   Path tmp=Files.createTempFile(state,"history-",".tmp");
   try{
    Files.write(tmp,historyFile(url+"MODS.txt"));
    require(hash(tmp).equalsIgnoreCase(digest),"Sai SHA-256");
    var jars=entries(tmp,server);
    require(jars.containsKey(jar),"Sai ban mod");
    Path file=state.resolve("mods-"+digest+".txt");
    Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
    catalogs.put(file,jars);
   }finally{Files.deleteIfExists(tmp);}
  }catch(Exception e){System.err.println("Giu backup chua xac minh: "+dir+" "+e);}
 }
 static void tidy(Path root,boolean server,Path index,Path fresh)throws IOException{
   if(!Files.notExists(journal(server))||!Files.notExists(committed))return;
   Path real=root.toRealPath();
   if(index==null)return;

  try{
   var catalogs=new LinkedHashMap<Path,Map<String,String>>();
   catalogs.put(index,entries(index,server));
   // The same cache serves both BATs. Retain verified release lists for future repairs.
   try(var files=Files.newDirectoryStream(state,"mods-*.txt")){
    for(Path f:files)if(!f.equals(index)&&Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)
      &&f.getFileName().toString().matches("mods-[a-fA-F0-9]{64}[.]txt")
      &&f.getFileName().toString().equalsIgnoreCase("mods-"+hash(f)+".txt")){
     var jars=entries(f,server);
     if(!jars.isEmpty())catalogs.put(f,jars);
    }
   }
   List<Path> old=new ArrayList<>();
   try(var dirs=Files.newDirectoryStream(real,"ISEKAI-backup-*")){
    for(Path dir:dirs)if(dir.getFileName().toString().matches("ISEKAI-backup-[0-9]+")){
     if(backupSize(dir,server)>=0)old.add(dir);
     else System.out.println("Giu rieng (can kiem tra): "+dir);
    }
   }
   if(fresh!=null&&!old.contains(fresh))return;
   old.sort(Comparator.comparingLong((Path p)->p.resolve(".absent").toFile().lastModified()).reversed());
   if(fresh!=null){old.remove(fresh);old.add(0,fresh);}
   Path keep=null,prior=null;
   var verified=new HashMap<Path,Path>();
   var tried=new HashSet<String>();
   for(Path candidate:old){
    if(old.size()>1)history(candidate,server,catalogs,tried);
    Path match=backupIndex(candidate,server,catalogs);
    if(match==null){System.out.println("Giu backup khong khop ban phat hanh: "+candidate);continue;}
    verified.put(candidate,match);
    if(keep==null)keep=candidate;
    if(prior==null&&!catalogs.get(match).equals(catalogs.get(index)))prior=candidate;
   }
   long bytes=0;int count=0;
   if(keep!=null){
    System.out.println("Backup gan nhat: "+keep);
    for(Path d:old)if(!d.equals(keep)&&!d.equals(prior)&&verified.containsKey(d)){
     var expected=catalogs.get(verified.get(d));
     long size=backupSize(d,server);
     if(size<0||backupSize(keep,server)<0)break;
     boolean custom=false;
     try(var files=Files.newDirectoryStream(d.resolve(server?"Server/mods":"mods"))){
      for(Path f:files){
       String name=f.getFileName().toString();
       // Only skip a known published binary. A matching filename is insufficient.
       if(name.equals("Isekai-0.1.12.jar")&&hash(f).equals("efa68d81f212e1b77594c6326c00f0b3495e6cb9cda47b435bb79fcc2ccf266c"))continue;
       if(!expected.containsKey(name)||!hash(f).equalsIgnoreCase(expected.get(name))){custom=true;break;}
      }
     }
     if(custom){System.out.println("Giu backup co mod rieng: "+d);continue;}
     // Preserve exact private settings before pruning an otherwise managed backup.
     if(server&&Files.exists(d.resolve(RPG),LinkOption.NOFOLLOW_LINKS)){
      Path cfg=d.resolve(RPG);
      Path archive=real.resolve("ISEKAI-RPG-"+hash(cfg)+".toml");
      if(Files.notExists(archive,LinkOption.NOFOLLOW_LINKS))Files.copy(cfg,archive);
      if(!Files.isRegularFile(archive,LinkOption.NOFOLLOW_LINKS)||Files.mismatch(cfg,archive)!=-1)continue;
     }
     clean(d);bytes+=size;count++;
    }
   }
   try(var files=Files.newDirectoryStream(state,"mods-*.txt")){
    for(Path f:files)if(!catalogs.containsKey(f)&&f.getFileName().toString().matches("mods-[a-fA-F0-9]{64}[.]txt")&&Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)
       &&Files.getLastModifiedTime(f).toMillis()<System.currentTimeMillis()-604800000L
       &&f.getFileName().toString().equalsIgnoreCase("mods-"+hash(f)+".txt")){
     long n=Files.size(f);Files.delete(f);bytes+=n;
    }
   }
   expireLogs(server?real.resolve("Server"):real);
   System.out.printf(Locale.ROOT,"[OK] Da don %d backup cu va cache | %.2f MiB%n",count,bytes/1048576.0);
  }catch(Exception e){System.err.println("Chua don het: "+e.getMessage());}
 }
 static void trim(Path folder)throws IOException{trim(folder,null);}
 static void trim(Path folder,Path keep)throws IOException{
  if(!folder.toRealPath().equals(folder.toAbsolutePath()))return;
  try(var entries=Files.list(folder)){
   var old=entries.filter(f->Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&f.getFileName().toString().matches("updater-[0-9]+[.]bak"))
    .sorted(Comparator.comparingLong((Path f)->f.toFile().lastModified()).reversed()).filter(f->!f.equals(keep)).skip(keep==null?1:0).toList();
   for(Path file:old)Files.deleteIfExists(file);
  }
 }
 static <T> T retry(java.util.concurrent.Callable<T> action)throws Exception{
  for(int i=1;;i++)try{return action.call();}
  catch(IOException e){if(i>=3||Launcher.live!=null&&Launcher.live.cancel)throw e;final int attempt=i+1;System.out.println("Thu lai ket noi "+(i+1)+"/3 ...");ui(()->{if(frame!=null)note.setText("Đang thử kết nối lại, lần "+(attempt)+"/3");});Thread.sleep(1000L*i);}
 }
 static final String UI_VERSION="9.2"; // monotonic legacy bootstrap protocol; UI brand is 1.0.2
 static final String[] UI_STEPS={"KẾT NỐI","CHỌN BẢN","TẢI GÓI","XÁC MINH","CẬP NHẬT","HOÀN TẤT"};
 static final String[] PLAIN_STEPS={"KET NOI","CHON BAN","TAI GOI","XAC MINH","CAP NHAT","HOAN TAT"};
 static String uiMode="CLIENT",uiTag="--",uiFile="";static int uiStep=0;
 static String uiStage="Đang chuẩn bị",uiDetail="";static boolean uiPreview=false,uiFailed=false;
 static final java.awt.Color UI_BG=new java.awt.Color(0x091424),UI_CARD=new java.awt.Color(0x14263d),UI_EDGE=new java.awt.Color(0x2f4865),UI_GOLD=new java.awt.Color(0xf0cc87),UI_ICE=new java.awt.Color(0x7ee7df),UI_TEXT=new java.awt.Color(0xe9f0f8),UI_MUTED=new java.awt.Color(0x9cb0c7);
 static boolean gui(){return Launcher.live==null&&!uiFailed&&!java.awt.GraphicsEnvironment.isHeadless()&&System.getenv("CI")==null&&!"plain".equalsIgnoreCase(System.getenv("ISEKAI_UI"))&&(System.console()!=null||uiPreview&&"1".equals(System.getenv("ISEKAI_FORCE_PREVIEW_GUI")));}
 static javax.swing.JFrame frame;
 static javax.swing.JProgressBar gauge;
 static javax.swing.JLabel titleLabel,modeLabel,versionLabel,stageLabel,detailLabel,percentLabel,metricsLabel,footerLabel;
 static javax.swing.JLabel[] stepLabels;
 static boolean rollback;
 static String chooseBuild(String latest,String current){uiCurrent=current;return latest;}
 static String displayMode(String side){return side.equals("both")?"CLIENT + SERVER":side.toUpperCase(Locale.ROOT);}
 static void uiStart(String side){
  uiMode=displayMode(side);System.out.println("ISEKAI Smart Updater "+UI_VERSION+" - "+side);
  System.out.println("  [ CHE DO: "+uiMode+" ]   [ KIEM TRA SHA-256 ]   [ BACKUP AN TOAN ]");
 }
 static boolean vt(){return System.console()!=null&&System.getenv("CI")==null&&!"plain".equalsIgnoreCase(System.getenv("ISEKAI_UI"))&&(System.getenv("WT_SESSION")!=null||System.getenv("ANSICON")!=null);}
 static String color(String s,String code){return vt()?"\u001b["+code+"m"+s+"\u001b[0m":s;}
 static void uiPhase(int n,String console,String title,String detail){
  if(Launcher.live!=null)Launcher.live.phase(n,title,detail);
  uiStep=Math.max(0,Math.min(5,n));uiStage=title;uiDetail=detail;
  System.out.println();System.out.println(color(String.format(Locale.ROOT,"  [ %02d / 06 ]  %s",uiStep+1,console),"1;36"));
  ui(()->{if(frame==null)return;refreshUi();gauge.setIndeterminate(n!=2&&n!=5);if(n==5){gauge.setValue(100);gauge.setIndeterminate(false);percentLabel.setText("100%");}else if(n!=2){percentLabel.setText("…");metricsLabel.setText("Đang xử lý an toàn");}});
 }
 static String progressLine(long n,long size,double speed){
  long done=Math.max(0,n),total=size;double rate=Double.isFinite(speed)&&speed>0?speed:0;
  int pc=total>0?(int)Math.max(0,Math.min(100,100.0*done/total)):0,full=pc*24/100;
  String bar=total>0?"["+("#".repeat(full))+(".".repeat(24-full))+"]":"[ DANG TAI             ]";
  String amount=total>0?String.format(Locale.ROOT,"%.1f / %.1f MiB",done/1048576.,total/1048576.):String.format(Locale.ROOT,"%.1f MiB",done/1048576.);
  String eta=total>0&&rate>0?Math.max(0,(long)Math.ceil((total-done)/rate))+" s":"--";
  return String.format(Locale.ROOT,"Da tai %s  %s  |  %s  |  %.1f MiB/s  |  con %s",total>0?pc+"%":"--",bar,amount,rate/1048576.,eta);
 }
 static javax.swing.JLabel label(String text,int size,java.awt.Color col,boolean bold){
  var l=new javax.swing.JLabel(text);l.setForeground(col);l.setFont(new java.awt.Font("SansSerif",bold?java.awt.Font.BOLD:java.awt.Font.PLAIN,size));l.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);return l;
 }
 static javax.swing.JPanel panel(java.awt.LayoutManager layout,java.awt.Color col){var p=new javax.swing.JPanel(layout);p.setBackground(col);return p;}
 static void ui(Runnable action){
  if(!gui())return;
  javax.swing.SwingUtilities.invokeLater(()->{try{action.run();}catch(RuntimeException err){uiFailed=true;if(frame!=null)frame.dispose();frame=null;System.err.println("Giao dien do hoa khong kha dung; tiep tuc bang console.");}});
 }
 static String uiCurrent="—";
 static javax.swing.JLabel note;
 static javax.swing.JLabel[] counters=new javax.swing.JLabel[3];
 static javax.swing.ImageIcon crest(){
  var img=new java.awt.image.BufferedImage(80,84,java.awt.image.BufferedImage.TYPE_INT_ARGB);
  var g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
  g.translate(36,42);g.setStroke(new java.awt.BasicStroke(1.5f));
  g.setColor(UI_EDGE);g.drawOval(-30,-30,60,60);g.setColor(UI_ICE);g.drawOval(-23,-23,46,46);
  for(int j=0;j<4;j++){
   g.setColor(UI_GOLD);g.fillPolygon(new int[]{0,7,0,-7},new int[]{-36,-6,0,-6},4);
   g.setColor(UI_BG);g.fillPolygon(new int[]{0,3,0},new int[]{-26,-7,0},3);
   g.rotate(Math.PI/2);
  }
  g.setColor(UI_ICE);g.fillPolygon(new int[]{0,8,0,-8},new int[]{-9,0,9,0},4);g.dispose();
  return new javax.swing.ImageIcon(img);
 }
 static void refreshUi(){
  if(frame==null)return;
  modeLabel.setText(uiMode);versionLabel.setText(uiCurrent+"   →   "+uiTag);
  detailLabel.setToolTipText(uiDetail);
  note.setText(new String[]{"Đang đọc thông tin phát hành","Xác nhận thư mục trong cửa sổ lệnh","Có thể thu nhỏ cửa sổ trong lúc tải.","Đối chiếu dữ liệu trước khi cài đặt.","Giữ cửa sổ mở cho đến khi hoàn tất.","Đã kết thúc quy trình."}[uiStep]);
  if(uiStep!=2){for(var c:counters)c.setText("—");}
  if(uiStep==5){note.setText(uiPreview?"Đây là bản thử giao diện.":"Có thể đóng cửa sổ lệnh.");}
  stageLabel.setText(uiStage);detailLabel.setText(uiDetail);
  for(int i=0;i<stepLabels.length;i++){
   var l=stepLabels[i];l.setText((i<uiStep||uiStep==5?"✓    ":String.format(Locale.ROOT,"%02d   ",i+1))+UI_STEPS[i]);
   l.setForeground(i==uiStep?UI_GOLD:i<uiStep?UI_ICE:UI_MUTED);l.setBackground(i==uiStep?new java.awt.Color(0x29445a):UI_CARD);
  }
  footerLabel.setText(uiPreview?"XEM TRƯỚC  •  Không tải xuống, không sửa file":"SHA-256  •  Sao lưu trước khi thay thế  •  Không reset world");
 }
 static void createUi(){
  frame=new javax.swing.JFrame("ISEKAI  |  CELESTIAL FORGE - SMART "+UI_VERSION);
  frame.setDefaultCloseOperation(javax.swing.JFrame.HIDE_ON_CLOSE);
  frame.setResizable(true);frame.setMinimumSize(new java.awt.Dimension(800,510));
  var root=panel(new java.awt.BorderLayout(0,15),UI_BG);root.setBorder(javax.swing.BorderFactory.createEmptyBorder(22,24,22,24));frame.setContentPane(root);
  var top=panel(new java.awt.BorderLayout(12,0),UI_BG);top.setPreferredSize(new java.awt.Dimension(730,95));
  var emblem=crest();frame.setIconImage(emblem.getImage());top.add(new javax.swing.JLabel(emblem),java.awt.BorderLayout.WEST);
  var heading=panel(new java.awt.GridLayout(3,1,0,1),UI_BG);
  heading.add(label("C E L E S T I A L    F O R G E",12,UI_GOLD,true));
  titleLabel=label("ISEKAI SMART UPDATER",25,UI_TEXT,true);heading.add(titleLabel);heading.add(label("Bộ cập nhật 8.4    •    Java "+Runtime.version().feature()+"",13,UI_MUTED,false));top.add(heading,java.awt.BorderLayout.CENTER);
  var badge=panel(new java.awt.GridLayout(2,1,0,5),UI_CARD);badge.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(UI_EDGE),javax.swing.BorderFactory.createEmptyBorder(9,15,9,15)));
  modeLabel=label(uiMode,13,UI_ICE,true);versionLabel=label("BẢN ĐÍCH   "+uiTag,12,UI_MUTED,false);badge.add(modeLabel);badge.add(versionLabel);top.add(badge,java.awt.BorderLayout.EAST);root.add(top,java.awt.BorderLayout.NORTH);
  var body=panel(new java.awt.BorderLayout(14,0),UI_BG);
  var side=panel(new java.awt.GridLayout(6,1,0,5),UI_BG);side.setPreferredSize(new java.awt.Dimension(160,220));stepLabels=new javax.swing.JLabel[6];
  for(int i=0;i<6;i++){var l=label("",12,UI_MUTED,true);l.setOpaque(true);l.setBackground(UI_CARD);l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,10,0,6));stepLabels[i]=l;side.add(l);}
  body.add(side,java.awt.BorderLayout.WEST);
  var card=panel(new java.awt.BorderLayout(0,10),UI_CARD);card.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(UI_EDGE),javax.swing.BorderFactory.createEmptyBorder(17,19,17,19)));
  var info=panel(new java.awt.GridLayout(3,1,0,3),UI_CARD);info.setPreferredSize(new java.awt.Dimension(440,74));
  info.add(label("TRẠNG THÁI CẬP NHẬT",11,UI_GOLD,true));stageLabel=label(uiStage,20,UI_TEXT,true);info.add(stageLabel);detailLabel=label(uiDetail,12,UI_MUTED,false);info.add(detailLabel);
  card.add(info,java.awt.BorderLayout.NORTH);
  var middle=panel(null,UI_CARD);middle.setLayout(new javax.swing.BoxLayout(middle,javax.swing.BoxLayout.Y_AXIS));
  percentLabel=label("—",36,UI_ICE,true);percentLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
  gauge=new javax.swing.JProgressBar(0,100);gauge.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());gauge.setForeground(UI_ICE);gauge.setBackground(new java.awt.Color(0x0a1729));gauge.setBorder(javax.swing.BorderFactory.createLineBorder(UI_EDGE));
  gauge.setStringPainted(false);gauge.setPreferredSize(new java.awt.Dimension(440,16));gauge.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,16));gauge.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);metricsLabel=label("Đang chuẩn bị",13,UI_MUTED,false);
  middle.add(javax.swing.Box.createVerticalGlue());middle.add(percentLabel);middle.add(javax.swing.Box.createVerticalStrut(7));middle.add(gauge);middle.add(javax.swing.Box.createVerticalStrut(10));middle.add(metricsLabel);middle.add(javax.swing.Box.createVerticalGlue());card.add(middle,java.awt.BorderLayout.CENTER);
  var lower=panel(new java.awt.GridLayout(2,1,0,8),UI_CARD);
  var values=panel(new java.awt.GridLayout(1,3,10,0),UI_CARD);
  for(int i=0;i<3;i++){
   var tile=panel(new java.awt.GridLayout(2,1,0,2),UI_BG);
   tile.setBorder(javax.swing.BorderFactory.createEmptyBorder(9,12,9,10));
   tile.add(label(new String[]{"DUNG LƯỢNG","TỐC ĐỘ","CÒN LẠI"}[i],11,UI_MUTED,true));
   counters[i]=label("—",14,UI_TEXT,true);tile.add(counters[i]);values.add(tile);
  }
  lower.add(values);
  note=label(" ",13,UI_GOLD,false);lower.add(note);
  card.add(lower,java.awt.BorderLayout.SOUTH);
  body.add(card,java.awt.BorderLayout.CENTER);root.add(body,java.awt.BorderLayout.CENTER);
  var end=panel(new java.awt.BorderLayout(),UI_BG);footerLabel=label("",12,UI_MUTED,false);end.add(footerLabel,java.awt.BorderLayout.WEST);
  end.add(label(uiPreview?"PREVIEW":"LIVE",12,UI_GOLD,true),java.awt.BorderLayout.EAST);root.add(end,java.awt.BorderLayout.SOUTH);
  frame.setSize(910,540);frame.setLocationRelativeTo(null);refreshUi();frame.setVisible(true);
 }
 static void progress(int percent,String text){
  if(Launcher.live!=null){if(percent>=0||percent==-2)Launcher.live.rate(percent,text);return;}
  if(percent==-1){if(!uiPreview&&uiStep==5&&gui()){try{Thread.sleep(1900);}catch(InterruptedException ex){Thread.currentThread().interrupt();}}if(gui()||frame!=null)javax.swing.SwingUtilities.invokeLater(()->{if(frame!=null)frame.dispose();frame=null;});return;}
  ui(()->{
   if(frame==null)createUi();refreshUi();
   gauge.setIndeterminate(percent<0);gauge.setValue(Math.max(0,Math.min(100,percent)));
   percentLabel.setText(percent<0?"…":percent+"%");
   String[] stats=text.split(" *• *");
   if(stats.length==3&&uiStep==2){
    for(int i=0;i<3;i++){counters[i].setText(stats[i].replaceFirst("^còn ",""));counters[i].setToolTipText(stats[i]);}
    metricsLabel.setText("Tiến độ tải gói hiện tại");
   }else metricsLabel.setText(text);
  });
 }
 static void uiDownload(String name){uiFile=name;uiPhase(2,"TAI GOI CAP NHAT","Đang tải gói cập nhật",name);progress(0,"Đang kết nối GitHub");}
 static void demoFrame(int stage,int percent,String console,String title,String detail,String metric){
  uiPhase(stage,console,title,detail);System.out.println("  "+progressLine(percent*1048576L,100*1048576L,12.5*1048576.));
  progress(percent,metric);
 }
 /** Visual preview is an explicit local-only path. It never selects a save,
  * opens a release, downloads an asset, creates updater state or applies files. */
 static void preview(String side)throws Exception{
  uiPreview=true;uiCurrent="0.3.23";uiTag="v0.3.24";uiStart(side);System.out.println("  PREVIEW ONLY - KHONG CAP NHAT, KHONG CHAM VAO WORLD");
  if(!gui()&&Launcher.live==null){
   for(int i=0;i<6;i++)demoFrame(i,i==5?100:i*17,PLAIN_STEPS[i],"Mô phỏng","Không sửa dữ liệu","Demo");
   return;
  }
  demoFrame(0,0,"KET NOI","Kết nối bản phát hành","Xem trước - không kết nối mạng","Đang mô phỏng");Thread.sleep(1000);
  demoFrame(1,0,"CHON BAN","Kiểm tra bản hiện tại","0.3.23   →   0.3.24","Không thay đổi file");Thread.sleep(1000);
  uiDownload(side.equals("both")?"Smart-Client.zip + Smart-Server.zip":"Smart-"+(side.equals("server")?"Server":"Client")+".zip");
  for(int i=0;i<=100;i+=2){progress(i,String.format(Locale.ROOT,"%.1f / 100 MiB   •   12.5 MiB/s   •   còn %d s",(double)i,(100-i)/12));Thread.sleep(90);}
  demoFrame(3,100,"XAC MINH","Đang xác minh SHA-256","Kiểm tra toàn vẹn gói mẫu","Mô phỏng kiểm tra");Thread.sleep(1800);
  demoFrame(4,100,"CAP NHAT","Đồng bộ và sao lưu","Giữ nguyên world / playerdata","Mô phỏng giao dịch");Thread.sleep(1800);
  demoFrame(5,100,"HOAN TAT","Sẵn sàng!","Chỉ xem trước. Không có file nào bị sửa.","Mô phỏng hoàn tất");Thread.sleep(2400);
  progress(-1,"");
 }
 static String mini(Path root,boolean server,String sums,Path index,String full)throws Exception{
  String name=server?"Smart-Server.zip":"Smart-Client.zip";
  if(!sums.contains("  "+name))return full;
  for(String line:Files.readAllLines(index)){
   String[] a=line.split("\t",3);
   if(a.length!=3||!a[0].equals(server?"SERVER":"CLIENT")||a[2].startsWith("Isekai-")||externalMod(a[2],a[1]))continue;
   Path file=root.resolve(server?"Server/mods":"mods").resolve(a[2]);
   if(!file.normalize().getParent().equals(root.resolve(server?"Server/mods":"mods"))||!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||!hash(file).equalsIgnoreCase(a[1]))return full;
  }
  System.out.println("Smart delta: "+name);return name;
 }
 static void expireLogs(Path game){
  for(String name:List.of("logs","crash-reports")){
   Path folder=game.resolve(name);
   try{
    if(!Files.isDirectory(folder)||!folder.toRealPath().equals(folder))continue;
    try(var files=Files.newDirectoryStream(folder)){
     for(Path f:files)if(Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&f.getFileName().toString().matches(name.equals("logs")?"[0-9]{4}-[0-9]{2}-[0-9]{2}-[0-9]+[.]log[.]gz":"crash-[0-9-]+_[0-9.]+-(client|server)[.]txt")&&Files.getLastModifiedTime(f).toMillis()<System.currentTimeMillis()-2592000000L)Files.delete(f);
    }
   }catch(IOException e){System.err.println(e.getMessage());}
  }
 }
 // The JDK body stream can stall after headers have already arrived.
 static final class IdleWatch implements AutoCloseable {
  final java.util.Timer timer=new java.util.Timer("ISEKAI-Download",true);
  volatile long last=System.nanoTime();
  IdleWatch(InputStream in,long seconds){
   timer.schedule(new java.util.TimerTask(){public void run(){
    Launcher ui=Launcher.live;
    if(ui!=null&&ui.paused&&!ui.cancel){last=System.nanoTime();return;}
    if((ui!=null&&ui.cancel)||System.nanoTime()-last>Duration.ofSeconds(seconds).toNanos()){
     cancel();
     try{in.close();}catch(IOException ignored){}
    }
   }},500,500);
  }
  public void close(){timer.cancel();}
 }
 // Persist partial downloads outside the process-local staging directory.
 // The key includes release, side, exact asset name and SHA-256.
 static Path cachedArchive(String tag,boolean server,String name,String digest)throws IOException{
  require(tag.matches("v[0-9]+[.][0-9]+[.][0-9]+"),"Sai phien ban tai");
  require(name.matches("[A-Za-z0-9._-]+")&&!name.equals(".")&&!name.equals(".."),"Sai ten goi");
  require(digest.matches("[a-fA-F0-9]{64}"),"SHA-256 khong hop le");
  configDirectory(state);
  Path cache=state.resolve("downloads");configDirectory(cache);
  Path dir=cache.resolve(tag);configDirectory(dir);
  Path slot=dir.resolve((server?"server-":"client-")+digest.toLowerCase(Locale.ROOT));configDirectory(slot);
  Path file=slot.resolve(name+".part");
  if(Files.notExists(file,LinkOption.NOFOLLOW_LINKS))Files.createFile(file);
  require(Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)&&file.toRealPath().equals(file),"Tep tai khong an toan");
  return file;
 }
 static void discardCached(Path file)throws IOException{
  Path cache=state.resolve("downloads");
  if(file.startsWith(cache)&&file.getFileName().toString().endsWith(".part"))Files.deleteIfExists(file);
 }
 static void verified(String url,Path archive,String digest)throws Exception{
  require(digest.matches("[a-fA-F0-9]{64}"),"SHA-256 khong hop le");
  if(Launcher.live!=null)Launcher.live.gate();
  if(Files.size(archive)>0&&hash(archive).equalsIgnoreCase(digest)){
   if(Launcher.live!=null)Launcher.live.gate();System.out.println("Goi da tai va khop SHA-256");progress(100,"Gói đã xác minh • Không tải lại");return;
  }
  retry(()->{
   if(Launcher.live!=null)Launcher.live.gate();
   download(url,archive);
   if(Launcher.live!=null)Launcher.live.gate();
   if(!hash(archive).equalsIgnoreCase(digest)){
    try(var f=Files.newOutputStream(archive)){}
    throw new IOException("Sai SHA-256. Da loai bo goi hong.");
   }
   if(Launcher.live!=null)Launcher.live.gate();
   return true;
  });
 }
 static void download(String url,Path archive)throws Exception{
  long offset=Files.size(archive);
  var builder=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(10)).header("User-Agent","Isekai-Launcher/1.0.2").header("Accept-Encoding","identity");
  if(offset>0)builder.header("Range","bytes="+offset+"-");
  var result=http.send(builder.build(),HttpResponse.BodyHandlers.ofInputStream());
  try(var in=result.body()){
   int status=result.statusCode();
   long left=result.headers().firstValueAsLong("Content-Length").orElse(-1),size=left;
   if(status==206){
    var m=Pattern.compile("bytes ([0-9]+)-([0-9]+)/([0-9]+)").matcher(result.headers().firstValue("Content-Range").orElse(""));
    boolean valid=false;
    if(offset>0&&m.matches())try{
     size=Long.parseLong(m.group(3));
     valid=Long.parseLong(m.group(1))==offset&&size>offset&&Long.parseLong(m.group(2))==size-1&&(left<0||left==size-offset);
    }catch(NumberFormatException ignored){}
    if(!valid){try(var f=Files.newOutputStream(archive)){}throw new IOException("Sai Content-Range");}
    left=size-offset;
    System.out.println("Tai tiep tu "+offset+" byte");
   }else{
    if(status==416&&offset>0){try(var f=Files.newOutputStream(archive)){}throw new IOException("Tai lai tu dau");}
    require(status==200,"HTTP "+status+" - tai khong thanh cong");offset=0;
   }
   require(left<0||Files.getFileStore(archive).getUsableSpace()>left,"Thieu cho trong o tam");
   try(var watch=new IdleWatch(in,45);var out=Files.newOutputStream(archive,StandardOpenOption.WRITE,offset>0?StandardOpenOption.APPEND:StandardOpenOption.TRUNCATE_EXISTING)){
    byte[] buf=new byte[131072];
    long n=offset,report=offset,start=System.nanoTime();
    if(offset>0&&Launcher.live!=null){Launcher ui=Launcher.live;javax.swing.SwingUtilities.invokeLater(()->ui.log("Đã nối lại lượt tải"));}
    for(int k;(k=in.read(buf))!=-1;){
     if(Launcher.live!=null)Launcher.live.gate();
     watch.last=System.nanoTime();
     require(size<0||k<=size-n,"Du lieu vuot kich thuoc");out.write(buf,0,k);n+=k;
     long now=System.nanoTime();
     if(now-start>=350_000_000L||n==size){
      double speed=(n-report)/Math.max(0.001,(now-start)/1e9);
      Launcher ui=Launcher.live;
      if(ui!=null)javax.swing.SwingUtilities.invokeLater(()->ui.sample(speed));
      System.out.println(progressLine(n,size,speed));
      progress(size>0?(int)Math.min(100,100.0*n/size):-2,String.format(Locale.ROOT,"%.1f / %s MiB   •   %.1f MiB/s   •   còn %s",n/1048576.,size>0?String.format(Locale.ROOT,"%.1f",size/1048576.):"--",speed/1048576,size>0?Math.max(0,(long)((size-n)/speed))+" s":"--"));
      report=n;start=now;
     }
    }
    require(size<0||n==size,"Tai chua du");
   }
  }
 }
 static String latestTag()throws Exception{
  var latest=http.send(request(base+"latest"),HttpResponse.BodyHandlers.discarding());
  String tag=latest.uri().getPath().replaceFirst("^/emtun1110/isekai/releases/tag/","");
  require(latest.statusCode()==200&&tag.matches("v[0-9]+[.][0-9]+[.][0-9]+"),"Khong tim thay ban chinh thuc");
  require(!tag.matches("v0[.][01][.][0-9]+"),"Ban 0.2.0 chua phat hanh. Dung cap nhat de giu nguyen du lieu.");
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
  var result=http.send(request(url),HttpResponse.BodyHandlers.ofFile(dest,StandardOpenOption.WRITE,StandardOpenOption.TRUNCATE_EXISTING));
  require(result.statusCode()==200,"Khong tai duoc BAT");
 }
 static Runtime.Version launcherVersion(Path path,String side)throws IOException{
  try(var input=Files.newInputStream(path)){
   var marker="::ISEKAI "+side+" ";
   for(String line:new String(input.readNBytes(1024),java.nio.charset.StandardCharsets.ISO_8859_1).split("[\r\n]+")){
    if(line.matches(marker+"[0-9]+[.][0-9]+"))try{return number(line.substring(marker.length()));}catch(IllegalArgumentException ignored){return null;}
   }
  }
  return null;
 }
 static void checkOnly(String side)throws Exception{
  System.out.println("ISEKAI "+UI_VERSION+" / "+displayMode(side)+" / KIEM TRA - KHONG CAI DAT");
  String tag=retry(Update::latestTag),dir=base+"download/"+tag+"/";
  String sums=retry(()->manifest(dir)),name="CAP-NHAT-"+side.toUpperCase(Locale.ROOT)+".bat";
  String want=expectedBat(sums,name);
  Path p=Files.createTempFile("isekai-check-",".tmp");
  try{
   retry(()->{fetchBat(dir+name,p);return true;});
   require(hash(p).equalsIgnoreCase(want),"Sai SHA-256 cua BAT");
   var remote=launcherVersion(p,side);require(remote!=null,"Sai loai BAT");
   System.out.println("Game Latest "+tag+" | BAT GitHub "+remote+" | SHA-256 OK");
   int c=remote.compareTo(number(UI_VERSION));
   System.out.println(c<0?"Ban dang dung moi hon GitHub. Giu nguyen BAT.":c>0?"Co BAT moi. Mo BAT va chon Cap nhat.":hash(Path.of(System.getenv("SELF"))).equalsIgnoreCase(want)?"BAT trung khop.":"Cung phien ban, khac noi dung.");
  }finally{Files.deleteIfExists(p);}
 }
 static boolean replaceBat(Path self,Path next,String digest,String side)throws Exception{
  require(hash(next).equalsIgnoreCase(digest),"Sai SHA-256 cua BAT");
  require(Files.size(next)<4194304,"BAT qua lon");
  String marker="::ISEKAI "+side+" ";
  String header=Files.readAllLines(next,java.nio.charset.StandardCharsets.ISO_8859_1).stream()
      .filter(line->line.startsWith(marker)).findFirst().orElse("");
  require(header.matches(marker+"[0-9]+[.][0-9]+"),"Sai loai BAT");
  System.out.println("Smart Updater moi: "+header.substring(marker.length()));
  if(number(header.substring(marker.length())).compareTo(number(UI_VERSION))<0){
   System.out.println("Giu Updater "+UI_VERSION+" vi BAT phat hanh cu hon. Tiep tuc kiem tra game.");return false;
  }
  Path folder=Files.createDirectories(state.resolve("backups").resolve(side));
  Path backup=Files.createTempFile(folder,"updater-", ".bak");
  Files.copy(self,backup,StandardCopyOption.REPLACE_EXISTING);
  require(hash(backup).equals(hash(self)),"Sao luu BAT that bai");
  System.out.println("Ban sao BAT: "+backup);
  Path ready=Path.of(System.getenv("UD"),"started");
  Path mark=Files.createTempFile(state,"self-",".tmp");
  try(var ch=java.nio.channels.FileChannel.open(next,StandardOpenOption.WRITE)){ch.force(true);}
  try(var ch=java.nio.channels.FileChannel.open(backup,StandardOpenOption.WRITE)){ch.force(true);}
  Files.write(mark,List.of(self.toString(),backup.toString(),hash(backup),digest),StandardOpenOption.WRITE,StandardOpenOption.SYNC);
  Files.move(mark,receipt(side),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  Files.move(next,self,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  try{
   if(Launcher.live!=null)Launcher.live.restarting();
   var cmd=new ProcessBuilder("cmd.exe","/d","/v:off","/c","if","defined","SELF","\"%SELF%\"").inheritIO();
   cmd.environment().put("ISEKAI_PARENT_LOCK","1");
   cmd.environment().put("ISEKAI_RESTART",ready.toString());
   if(Launcher.live!=null)cmd.environment().put("ISEKAI_LAUNCH_TARGET",Launcher.live.modeSide());
   int result=cmd.start().waitFor();
   require(Files.deleteIfExists(ready),"BAT moi khong khoi dong duoc");
   Files.deleteIfExists(receipt(side));
   try{if(result==0)trim(folder,backup);}catch(IOException e){System.err.println(e);}
   if(result!=0)System.exit(1);
   return true;
  }catch(Exception failure){
   if(hash(self).equalsIgnoreCase(digest)){
    Path restore=Files.createTempFile(self.getParent(),".restore-",".tmp");
    Files.copy(backup,restore,StandardCopyOption.REPLACE_EXISTING);
    Files.move(restore,self,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
    Files.deleteIfExists(receipt(side));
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
   retry(()->{fetchBat(dir+name,next);return true;});
   if(hash(self).equalsIgnoreCase(digest))return false;
   return replaceBat(self,next,digest,side);
  }finally{Files.deleteIfExists(next);}
 }
 /**
  * GUI restart only: acknowledge the exact new BAT to the old updater, then
  * wait for its wrapper to return and parent to consume the acknowledgement.
  * The real process lock is acquired afterwards, never inherited/bypassed.
  * CLI remains a one-shot synchronous delegated restart.
  */
 static String prepareGuiRestart(String side,String restart)throws Exception{
  if(restart==null||Launcher.live==null)return restart;
  require("1".equals(System.getenv("ISEKAI_RESTART_ASYNC")),"Khong the ban giao BAT. Hay dong cua so va mo lai.");
  Path ready=Path.of(restart);
  require(validRestartPath(ready),"Sai thu muc khoi dong");
  String tag=retry(Update::latestTag),dir=base+"download/"+tag+"/";
  String sums=retry(()->manifest(dir));
  Path self=Path.of(System.getenv("SELF")).toRealPath();
  String name="CAP-NHAT-"+side.toUpperCase(Locale.ROOT)+".bat";
  require(hash(self).equalsIgnoreCase(expectedBat(sums,name)),"BAT khoi dong khong khop");
  acknowledgeGuiRestart(ready);
  return null; // lock normally, revalidate manifests and run only as lock owner
 }
 static boolean validRestartPath(Path ready){
  return ready.isAbsolute()&&ready.getFileName()!=null&&ready.getFileName().toString().equals("started")
   &&ready.getParent()!=null&&ready.getParent().getFileName()!=null
   &&ready.getParent().getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}");
 }
 static void acknowledgeGuiRestart(Path ready)throws Exception{
  require(validRestartPath(ready)&&Files.isDirectory(ready.getParent(),LinkOption.NOFOLLOW_LINKS),"Sai thu muc khoi dong");
  Files.createFile(ready); // parent can now return instead of waiting for window close
  long until=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(60);
  while(Files.exists(ready,LinkOption.NOFOLLOW_LINKS)){
   require(System.nanoTime()<until,"BAT cu chua ban giao. Hay dong cua so va mo lai.");
   Thread.sleep(100);
  }
 }
 static java.nio.channels.FileLock acquire(java.nio.channels.FileChannel channel,boolean handoff)throws Exception{
  // Acknowledge precedes the parent's deletion of its receipt and release of
  // its process lock. Allow that final short interval, but never bypass lock.
  long until=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(handoff?15:0);
  while(true){
   java.nio.channels.FileLock held;
   try{held=channel.tryLock();}catch(java.nio.channels.OverlappingFileLockException locked){held=null;}
   if(held!=null)return held;
   require(System.nanoTime()<until,"Updater dang chay. Hay dong cua so BAT khac va thu lai.");
   Thread.sleep(100);
  }
 }
 public static void main(String[] args)throws Exception{
  boolean server=args[0].equals("server");
  if("1".equals(System.getenv("ISEKAI_PREVIEW"))){preview(args[0]);return;}
  if("1".equals(System.getenv("ISEKAI_CHECK"))){checkOnly(args[0]);return;}
  Files.createDirectories(state);
  String inherited=Launcher.live==null?System.getenv("ISEKAI_RESTART"):Launcher.live.restart();
  try{
   String restart=prepareGuiRestart(Launcher.live==null?args[0]:Launcher.live.side,inherited);
   boolean handoff=inherited!=null&&restart==null;
   try(var channel=java.nio.channels.FileChannel.open(state.resolve(args[0]+".lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);
       var held=restart==null||System.getenv("ISEKAI_PARENT_LOCK")==null?acquire(channel,handoff):null){
    require(held!=null||restart!=null&&System.getenv("ISEKAI_PARENT_LOCK")!=null,"Updater dang chay");
    try{run(args[0],server,restart);}finally{progress(-1,"");}
   }
  }catch(Exception e){
   try(var log=new PrintWriter(Files.newBufferedWriter(state.resolve("updater.log"),StandardOpenOption.CREATE,StandardOpenOption.APPEND))){
    log.println(java.time.Instant.now()+" "+args[0]);e.printStackTrace(log);
   }
   throw e;
  }
 }
 static boolean recoverBeforeSingle(boolean server)throws Exception{
  Path other=state.resolve(server?"client.lock":"server.lock");
  try(var channel=java.nio.channels.FileChannel.open(other,StandardOpenOption.CREATE,StandardOpenOption.WRITE);
      var lock=channel.tryLock()){
   require(lock!=null,"Updater dang chay");
   completed(false);completed(true);
   Files.deleteIfExists(committed);
   boolean paired=Files.exists(journal(!server))||
    (Files.exists(journal(server))&&Files.exists(Path.of(Files.readString(journal(server))).resolve(".paired")));
   recoverTogether();
   if(paired)System.out.println("Da khoi phuc. Hay chay CAP-NHAT-BOTH.bat de cap nhat ca hai.");
   return paired;
  }
 }
 static void run(String side,boolean server,String restart)throws Exception{
  uiStart(side);uiPhase(0,"KET NOI VA KIEM TRA","Kết nối bản phát hành","GitHub · kiểm tra phiên bản");
  if(recoverBeforeSingle(server))return;
  String boot=Launcher.live==null?side:Launcher.live.side;
  checkRestart(boot);
  String tag=retry(Update::latestTag),dir=base+"download/"+tag+"/";
  String sums=retry(()->manifest(dir));uiTag=tag;
  String bat="CAP-NHAT-"+boot.toUpperCase(Locale.ROOT)+".bat";
  String digest=expectedBat(sums,bat);
  String pack=(server?"Isekai-":"ISEKAI-")+tag.substring(1)+(server?"-Server.zip":"-Client.mrpack");
  expectedBat(sums,pack);
  if(restart!=null){
   Path ready=Path.of(restart);
   require(ready.getFileName().toString().equals("started")&&ready.getParent().getFileName().toString().matches("isekai-[a-fA-F0-9-]{36}"),"Sai thu muc khoi dong");
   require(hash(Path.of(System.getenv("SELF"))).equalsIgnoreCase(digest),"BAT khoi dong khong khop");
   Files.createFile(ready);
  }else if(gameVersion(tag.substring(1)).compareTo(gameVersion("0.1.12"))>0&&updateSelf(boot,dir,sums))System.exit(42);
  Path memory=Path.of(System.getProperty("user.home"),".isekai",side+".txt");
  var input=new BufferedReader(System.console()==null?new InputStreamReader(System.in):System.console().reader());
  var saved=new LinkedHashMap<Path,String>();
  if(!(Launcher.live==null?"1".equals(System.getenv("PAIR_RESET")):Launcher.live.resetPath)&&Files.isRegularFile(memory))try{
   Path previous=Path.of(Files.readString(memory).strip());
   if(previous.isAbsolute())inspect(saved,previous,server);
  }catch(IOException|InvalidPathException ignored){}
  uiPhase(1,"CHON BAN CAI DAT","Chọn bản cài đặt","Thu mục game hiện tại");
  Path root=saved.isEmpty()?choose(server,input):saved.keySet().iterator().next();
  if(root==null)return;
  if(Launcher.live!=null)Launcher.live.roots=new Path[]{root};
  String current=version(root,server);
  if(Launcher.live!=null)Launcher.live.guard(new Path[]{root},tag);
  require(current!=null,"Khong dung ban ISEKAI");
  System.out.println("Da chon "+root+" ("+current+")");
  idle(root,server);
  Path lock=root.resolve(".isekai-update.lock");
  try(var channel=java.nio.channels.FileChannel.open(lock,StandardOpenOption.CREATE,StandardOpenOption.WRITE);var held=channel.tryLock()){
   require(held!=null,"Dang co mot ban cap nhat khac");
   System.out.println("Ban moi nhat: "+tag);
   String target=chooseBuild(tag,current);if(target==null)return;
   String source=base+"download/"+target+"/";
   String checks=rollback?manifest(source):sums;
   Path checkedIndex=catalog(source,checks);
   boolean same=target.equals("v"+current);
   boolean repair=current.equals("can sua")||same&&!healthy(root,server,checkedIndex);
   if(!same&&!repair&&!rollback)require(gameVersion(tag.substring(1)).compareTo(gameVersion(current))>=0,"Tu choi ha phien ban");
   if(saved.isEmpty()){
    System.out.println("Go Y de nho va tu cap nhat "+root+". Mod rieng se chuyen vao sao luu.");
    if(Launcher.live!=null?!Launcher.live.confirm(root.toString()):!"Y".equalsIgnoreCase(input.readLine()))return;
    Files.writeString(memory,root.toString());
   }
   if(Launcher.live!=null&&(!same||repair)&&!Launcher.live.allow(current,target))return;
   if(same&&!repair){if(server)giftFile(root);tidy(root,server,checkedIndex,null);uiPhase(5,"DA LA BAN MOI NHAT","Đã là bản mới nhất","Không cần tải lại");System.out.println("Da la ban moi nhat");return;}

   Care.protect(root,server);space(state,root);
   String asset=mini(root,server,checks,checkedIndex,rollback?pack.replace(tag.substring(1),target.substring(1)):pack);
   String expected=expectedBat(checks,asset);
   System.out.println("Dang tai "+asset);uiDownload(asset);
   Path archive=cachedArchive(target,server,asset,expected);
   {
    verified(source+asset,archive,expected);
    uiPhase(3,"XAC MINH SHA-256","Xác minh gói cập nhật","Kiểm tra toàn vẹn trước khi cài");
    System.out.println("Kiem tra SHA-256...");
    idle(root,server);
    require(current.equals(version(root,server)),"Thu muc da thay doi");
    uiPhase(4,"SAO LUU VA DONG BO","Sao lưu và đồng bộ","Giữ dữ liệu người chơi, kiểm tra trước khi thay thế");
    if(Launcher.live!=null)Launcher.live.guard(new Path[]{root},target);
   Path fresh=apply(root,server,archive,expected,p->{},true);
    require(target.equals("v"+version(root,server))&&healthy(root,server,checkedIndex),"Kiem tra lai mod");
    Files.deleteIfExists(journal(server));
    if(server)giftFile(root);
    tidy(root,server,checkedIndex,fresh);
    uiPhase(5,"HOAN TAT","Cập nhật thành công",target+" · đã xác minh mod");
    System.out.println("Hoan tat "+target);
    try{discardCached(archive);}catch(IOException e){System.err.println(e.getMessage());}
   }
  }
 }
}
