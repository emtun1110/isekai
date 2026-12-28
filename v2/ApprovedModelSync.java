import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.Duration;
import java.util.*;
/** Only release-reviewed, explicitly shareable .ysm assets. No private repo or network settings access. */
public final class ApprovedModelSync {
 record Entry(String code,String id,long size,String sha,URI source,URI permission){}
 interface Fetcher{void fetch(Entry entry,Path target)throws Exception;}
 static final Set<String> RESTRICTED=Set.of("C033","F01","F06","F17","M01","M02","M07","N001","N018","N029","N032","P025","P034","P062","P138","P178");
 static void need(boolean b,String msg)throws IOException{if(!b)throw new IOException(msg);}
 static Path safe(Path p)throws IOException{
  p=p.toAbsolutePath().normalize();Path at=p.getRoot();
  for(Path x:p){at=at.resolve(x);need(!Files.isSymbolicLink(at),"Linked path not allowed: "+at);}
  return p;
 }
 static URI https(String value)throws IOException{
  try{URI u=URI.create(value);need(value.length()<=500&&"https".equals(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null,"HTTPS required");return u;}
  catch(IllegalArgumentException ex){throw new IOException("Invalid HTTPS source",ex);}
 }
 static List<Entry> parse(List<String> lines,Map<String,String> catalog,Set<String> restricted)throws IOException{
  need(lines.size()<=300,"Too many approval records");var codes=new HashSet<String>();var ids=new HashSet<String>();var out=new ArrayList<Entry>();
  for(String l:lines){
   if(l.isBlank()||l.stripLeading().startsWith("#"))continue;
   String[] f=l.split("\\t",-1);need(f.length==6,"Invalid approved model record");
   need(catalog.containsKey(f[0])&&catalog.get(f[0]).equals(f[1])&&!restricted.contains(f[0]),"Model not approved for this catalog");
   need(f[1].matches("[A-Za-z0-9_-]{1,95}\\.ysm")&&codes.add(f[0])&&ids.add(f[1].toLowerCase(Locale.ROOT)),"Unsafe or duplicate model");
   long n;try{n=Long.parseLong(f[2]);}catch(NumberFormatException e){throw new IOException("Bad size",e);}
   need(n>0&&n<=150_000_000L&&f[3].matches("[a-fA-F0-9]{64}"),"Bad model checksum/size");
   out.add(new Entry(f[0],f[1],n,f[3].toLowerCase(Locale.ROOT),https(f[4]),https(f[5])));
  }return List.copyOf(out);
 }
 static String sha(Path p)throws Exception{
  var digest=MessageDigest.getInstance("SHA-256");try(var in=Files.newInputStream(p)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;)digest.update(b,0,n);}
  return HexFormat.of().formatHex(digest.digest());
 }
 static boolean matches(Path p,Entry e)throws Exception{return Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&Files.size(p)==e.size&&sha(p).equals(e.sha);}
 static int install(Path root,List<Entry> entries,Fetcher fetch)throws Exception{
  if(entries.isEmpty())return 0;
  root=safe(root.toRealPath());Path s=safe(root.resolve("Server")),props=safe(s.resolve("server.properties"));
  Properties p=new Properties();try(var in=Files.newInputStream(props)){p.load(in);}
  String world=p.getProperty("level-name","world");need(!world.equals(".")&&!world.equals("..")&&!world.contains("/")&&!world.contains("\\")&&!world.contains(":"),"Unsafe world name");
  Path lock=safe(s.resolve(world).resolve("session.lock"));FileChannel fc=null;FileLock fl=null;
  Path cfg=safe(s.resolve("config")),auth=safe(cfg.resolve("yes_steve_model/auth")),custom=safe(cfg.resolve("yes_steve_model/custom")),policy=safe(cfg.resolve("isekai-cosmetics-authorized.tsv"));
  Path stage=null;var created=new ArrayList<Path>();
  try{
   if(Files.exists(lock)){fc=FileChannel.open(lock,StandardOpenOption.WRITE);fl=fc.tryLock();need(fl!=null,"Please stop the server first");}
   String old=Files.exists(policy)?Files.readString(policy):"";
   need(old.length()<=65536,"Authorization config too large");
   var records=new LinkedHashMap<String,String>();var ids=new HashSet<String>();
   for(String line:old.split("\\R")){if(line.isBlank()||line.stripLeading().startsWith("#"))continue;String[] a=line.split("\\t",-1);need(a.length==3&&records.putIfAbsent(a[0],line)==null&&ids.add(a[1]),"Invalid authorization config");}
   var added=new StringBuilder();
   var missing=new ArrayList<Entry>();
   for(Entry e:entries){
    String row=e.code+"\t"+e.id+"\t"+e.permission;
    if(records.containsKey(e.code))need(row.equals(records.get(e.code)),"Preserve admin authorization: "+e.code);
    else{need(ids.add(e.id),"Duplicate authorized ID");added.append(row).append('\n');}
    Path a=safe(auth.resolve(e.id)),b=safe(custom.resolve(e.id));
    need(!(Files.exists(a)&&Files.exists(b)),"Duplicate model: "+e.id);
    if(Files.exists(a))need(matches(a,e),"Preserve changed model: "+e.id);
    else if(Files.exists(b)){throw new IOException("Model already in custom; leave it unchanged: "+e.id);}
    else missing.add(e);
   }
   if(missing.isEmpty()&&added.length()==0)return 0;
   stage=Files.createTempDirectory(root,"ISEKAI-approved-stage-");
   for(Entry e:missing){Path dst=stage.resolve(e.id);fetch.fetch(e,dst);need(matches(dst,e),"Download checksum mismatch: "+e.code);}
   Files.createDirectories(auth);
   for(Entry e:missing){Path dst=safe(auth.resolve(e.id));need(Files.notExists(dst),"Model changed during install");Files.move(stage.resolve(e.id),dst,StandardCopyOption.ATOMIC_MOVE);created.add(dst);}
   if(added.length()>0){
    need(old.equals(Files.exists(policy)?Files.readString(policy):""),"Authorization config changed");
    Path tmp=stage.resolve("approved.tsv");Files.writeString(tmp,old+(old.isEmpty()||old.endsWith("\n")?"":"\n")+added,StandardCharsets.UTF_8);
    Files.move(tmp,policy,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   }
   return created.size();
  }catch(Exception ex){for(Path dst:created)try{Files.deleteIfExists(dst);}catch(IOException err){ex.addSuppressed(err);}throw ex;}
  finally{
   if(stage!=null)try(var stream=Files.walk(stage)){for(Path x:stream.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(x);}
   if(fl!=null)fl.close();if(fc!=null)fc.close();
  }
 }
 static boolean restoreLocal(Path root,Entry e,Path target)throws Exception{
  root=safe(root.toRealPath());
  try(var dirs=Files.list(root)){
   for(Path backup:dirs.filter(x->Files.isDirectory(x,LinkOption.NOFOLLOW_LINKS)&&x.getFileName().toString().matches("ISEKAI-da-tat-rieng-[A-Za-z0-9_-]+")).sorted().toList()){
    for(String folder:List.of("auth","custom")){
     Path old=safe(backup.resolve("Server/config/yes_steve_model").resolve(folder).resolve(e.id));
     if(matches(old,e)){Files.copy(old,target,StandardCopyOption.REPLACE_EXISTING);need(matches(target,e),"Local backup changed");return true;}
    }
    Path archive=safe(backup.resolve("ISEKAI-private-model-cache").resolve(PrivateAssetSync.ASSET));
    if(Files.isRegularFile(archive,LinkOption.NOFOLLOW_LINKS)&&Files.size(archive)<=150_000_000L){
     try(var zip=new java.util.zip.ZipFile(archive.toFile())){
      var member=zip.getEntry("models/"+e.id);
      if(member==null||member.isDirectory()||member.getSize()!=e.size)continue;
      try(var in=zip.getInputStream(member);var out=Files.newOutputStream(target,StandardOpenOption.CREATE_NEW)){
       byte[] b=new byte[65536];long written=0;
       for(int n;(n=in.read(b))!=-1;){written+=n;need(written<=e.size,"Archived model too large");out.write(b,0,n);}
      }
      if(matches(target,e))return true;Files.deleteIfExists(target);
     }catch(java.util.zip.ZipException bad){Files.deleteIfExists(target);}
    }

   }
  }return false;
 }
 static URI resolveSource(HttpClient client,Entry e)throws Exception{
  URI source=e.source;
  if(!"ysmhub.top".equals(source.getHost())||!source.getPath().matches("/api/models/[0-9]+/download"))return source;
  need(source.getRawQuery()!=null&&source.getRawQuery().matches("version_id=[0-9]+"),"Invalid model version link");
  var response=client.send(HttpRequest.newBuilder(source).timeout(Duration.ofSeconds(30)).header("Origin","https://ysmhub.top").header("Referer",e.permission.toString()).POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofInputStream());
  String json;try(var in=response.body()){need(response.statusCode()==200,"Model source temporarily unavailable");byte[] b=in.readNBytes(16385);need(b.length<=16384,"Invalid download response");json=new String(b,StandardCharsets.UTF_8);}
  // The published site's download button returns a short-lived URL; never persist or log it.
  var match=java.util.regex.Pattern.compile("\"url\"\\s*:\\s*\"([^\"\\\\\r\n]+)\"").matcher(json);
  need(match.find(),"Missing public download URL");
  URI u;try{u=URI.create(match.group(1));}catch(IllegalArgumentException ex){throw new IOException("Invalid download URL");}
  need("https".equals(u.getScheme())&&u.getUserInfo()==null&&"models-private.a9080c864d28fe9ed20db3d625f3b533.r2.cloudflarestorage.com".equals(u.getHost()),"Unexpected model storage host");
  need(u.getPath().startsWith("/models/"+source.getPath().split("/")[3]+"/"),"Unexpected model storage path");
  return u;
 }
 static void download(Entry e,Path target)throws Exception{
  var client=HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(15)).build();
  var response=client.send(HttpRequest.newBuilder(resolveSource(client,e)).timeout(Duration.ofMinutes(3)).GET().build(),HttpResponse.BodyHandlers.ofInputStream());
  try(var in=response.body()){
   need(response.statusCode()==200&&"https".equals(response.uri().getScheme()),"Model download failed");
   try(var out=Files.newOutputStream(target,StandardOpenOption.CREATE_NEW)){byte[] b=new byte[65536];long size=0;for(int n;(n=in.read(b))!=-1;){size+=n;need(size<=e.size,"Model download too large");out.write(b,0,n);}need(size==e.size,"Model download incomplete");}
  }
 }
 public static int sync(Path root)throws Exception{
  try(var manifest=ApprovedModelSync.class.getResourceAsStream("/approved-model-catalog.tsv")){
   if(manifest==null)return 0;
   List<String> lines=new String(manifest.readAllBytes(),StandardCharsets.UTF_8).lines().toList();
   if(lines.stream().allMatch(l->l.isBlank()||l.stripLeading().startsWith("#")))return 0;
   return install(root,parse(lines,PrivateAssetSync.catalog(),RESTRICTED),(entry,target)->{if(!restoreLocal(root,entry,target))download(entry,target);});
  }
 }
}

