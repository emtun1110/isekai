import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.zip.*;
import java.util.regex.*;
import javax.swing.*;
import vn.isekai.PrivateAccessConfig;

/** Private server only. No credential is read, printed, embedded, or copied. */
public final class PrivateAssetSync {
 static final String REPO="emtun1110/isekai-models-private", TAG="private-models-2026-12-28",
    ASSET="ISEKAI-PRIVATE-MODELS-2026-12-28.zip",
    SHA="8412004045aa76032a9800a2cfa8df833077d4e9e95db19ea9f17fcb2232c30a",
    HEADER="ISEKAI-PRIVATE-PERSONAL-v1\t"+SHA;
 static final long SIZE=83276932L;
 static final Set<String> TYPES=Set.of(".ysm",".json",".png",".ogg",".molang",".txt",".md");
 static void require(boolean b,String why)throws IOException{if(!b)throw new IOException(why);}
 static Path safe(Path p)throws IOException{
  p=p.toAbsolutePath().normalize();Path r=p.getRoot();
  for(Path x:p){r=r.resolve(x);require(!Files.isSymbolicLink(r),"Không dùng tệp liên kết: "+r);}
  return p;
 }
 static Map<String,String> catalog()throws IOException{
  var ids=new LinkedHashMap<String,String>();try(var stream=PrivateAssetSync.class.getResourceAsStream("/private-model-catalog.tsv")){
   require(stream!=null,"Thiếu danh mục model");
   for(String line:new String(stream.readAllBytes(),StandardCharsets.UTF_8).split("\n")){
    if(line.isBlank())continue;String[] p=line.strip().split("\t",-1);require(p.length==2&&ids.put(p[0],p[1])==null,"Sai danh mục");
   }
  }
  require(ids.size()==58&&new HashSet<>(ids.values()).size()==58,"Danh mục không đủ 58 ID");return Collections.unmodifiableMap(ids);
 }
 static Properties props(Path root)throws IOException{
  Properties p=new Properties();try(var in=Files.newInputStream(safe(root.resolve("Server/server.properties")))){p.load(in);}return p;
 }
 static boolean privateServer(Path root){
  try{var p=props(root);return ("true".equalsIgnoreCase(p.getProperty("white-list","false"))&&"true".equalsIgnoreCase(p.getProperty("online-mode","true")))||PrivateAccessConfig.ready(root.resolve("Server"),p);}catch(Exception e){return false;}
 }
 static boolean valid(String s){
  if(s.isEmpty()||s.startsWith("/")||s.contains("\\")||s.contains(":")||s.indexOf('\0')>=0)return false;
  for(String p:s.split("/",-1))if(p.isEmpty()||p.equals(".")||p.equals("..")||p.endsWith(".")||p.endsWith(" ")||p.matches("(?i)(CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(\\..*)?")||p.matches(".*[<>|?*\"].*"))return false;return true;
 }
 static boolean same(Path a,Path b)throws IOException{
  safe(a);safe(b);
  if(Files.isRegularFile(a)&&Files.isRegularFile(b))return Files.mismatch(a,b)==-1;
  if(!Files.isDirectory(a)||!Files.isDirectory(b))return false;
  List<Path> x,y;
  try(var s=Files.walk(a)){x=s.map(a::relativize).sorted().toList();}
  try(var s=Files.walk(b)){y=s.map(b::relativize).sorted().toList();}
  if(!x.equals(y))return false;
  for(Path p:x){Path u=safe(a.resolve(p)),v=safe(b.resolve(p));if(Files.isDirectory(u)!=Files.isDirectory(v))return false;if(Files.isRegularFile(u)&&(!Files.isRegularFile(v)||Files.mismatch(u,v)!=-1))return false;}
  return true;
 }
 static int install(Path root,Path archive,String digest,Map<String,String> catalog)throws Exception{
  root=safe(root);archive=safe(archive);require(privateServer(root),"Chỉ đồng bộ server riêng có whitelist và xác thực hợp lệ");
  require(Files.isRegularFile(archive)&&Files.size(archive)<=150_000_000L&&Update.hash(archive).equals(digest),"Gói model sai SHA-256");
  Path server=safe(root.resolve("Server")),mods=safe(server.resolve("mods"));
  try(var s=Files.list(mods)){require(s.anyMatch(p->p.getFileName().toString().startsWith("ysm-2.6.5-forge")&&p.toString().endsWith(".jar")),"Cần YSM 2.6.5 trên server");}
  var expected=new TreeMap<String,String>();for(var e:catalog.entrySet())if(!e.getValue().startsWith("wine_fox/")){
   String name=e.getValue().split("/")[0];require(valid(name)&&expected.put(name,e.getValue())==null,"Danh mục model trùng");
  }
  String worldName=props(root).getProperty("level-name","world");require(valid(worldName)&&!worldName.contains("/"),"Tên world không hợp lệ");
  Path lockPath=safe(server.resolve(worldName).resolve("session.lock"));FileChannel fc=null;FileLock lock=null;
  Path tmp=Files.createTempDirectory(root,"ISEKAI-model-stage-");var moved=new ArrayList<Path>();
  try{
   if(Files.exists(lockPath)){fc=FileChannel.open(lockPath,StandardOpenOption.WRITE);lock=fc.tryLock();require(lock!=null,"Tắt server trước khi cập nhật model");}
   Set<String> paths=new HashSet<>(),found=new HashSet<>();long sum=0;
   try(var z=new ZipFile(archive.toFile())){
    var es=z.entries();while(es.hasMoreElements()){
     var e=es.nextElement();String name=e.getName();
     if(e.isDirectory())continue;
     if(name.equals("catalog.json")||name.equals("NOTICE.txt"))continue;
     require(name.startsWith("models/"),"Gói chứa tệp ngoài danh mục");
     String rel=name.substring(7),top=rel.split("/")[0];
     require(valid(rel)&&expected.containsKey(top)&&paths.add(rel.toLowerCase(Locale.ROOT))&&TYPES.stream().anyMatch(rel.toLowerCase(Locale.ROOT)::endsWith),"Tệp model không hợp lệ: "+rel);
     require(!top.endsWith(".ysm")||top.equals(rel),"Model .ysm phải là tệp nguyên gốc");
     long size=e.getSize();require(size>=0&&size<=150_000_000L&&(sum+=size)<=350_000_000L&&paths.size()<=10000,"Kích thước model không hợp lệ");
     Path file=tmp.resolve(rel);Files.createDirectories(file.getParent());
     try(var in=z.getInputStream(e);var out=Files.newOutputStream(file,StandardOpenOption.CREATE_NEW)){
      byte[] buf=new byte[65536];long n=0;for(int k;(k=in.read(buf))!=-1;){n+=k;require(n<=size,"Model bị lỗi");out.write(buf,0,k);}require(n==size,"Model thiếu dữ liệu");
     }
     found.add(top);
    }
   }
   require(found.equals(expected.keySet()),"Thiếu model trong gói riêng");
   Path cfg=safe(server.resolve("config")),ys=safe(cfg.resolve("yes_steve_model")),auth=safe(ys.resolve("auth")),custom=safe(ys.resolve("custom"));
   var inserts=new LinkedHashMap<Path,Path>();
   for(String top:expected.keySet()){
    Path a=safe(auth.resolve(top)),c=safe(custom.resolve(top)),source=tmp.resolve(top);
    require(!(Files.exists(a)&&Files.exists(c)),"Model trùng giữa auth và custom: "+top);
    if(Files.exists(a)||Files.exists(c))require(same(source,Files.exists(a)?a:c),"Giữ model cũ khác dữ liệu: "+top);
    else inserts.put(source,a);
   }
   var profile=new StringBuilder("ISEKAI-PRIVATE-PERSONAL-v1\t"+digest+"\n");
   catalog.forEach((code,id)->profile.append(code).append('\t').append(id).append('\n'));
   Path policy=safe(cfg.resolve("isekai-cosmetics-private.tsv"));
   if(Files.exists(policy))require(Files.isRegularFile(policy)&&Files.readString(policy).equals(profile.toString()),"Cấu hình model riêng đã khác; giữ nguyên, không ghi đè.");
   Files.createDirectories(auth);for(var e:inserts.entrySet()){Files.move(e.getKey(),e.getValue(),StandardCopyOption.ATOMIC_MOVE);moved.add(e.getValue());}
   if(Files.notExists(policy)){
    Path stage=Files.createTempFile(cfg,"private-profile-",".tmp");Files.writeString(stage,profile.toString(),StandardCharsets.UTF_8);Files.move(stage,policy,StandardCopyOption.ATOMIC_MOVE);
   }
   return moved.size();
  }catch(Exception failure){for(Path p:moved)try{Update.clean(p);}catch(Exception suppressed){failure.addSuppressed(suppressed);}throw failure;}
  finally{Update.clean(tmp);if(lock!=null)lock.close();if(fc!=null)fc.close();}
 }
 static String run(Path gh,String... arguments)throws Exception{
  var args=new ArrayList<String>();args.add(gh.toString());args.addAll(List.of(arguments));var b=new ProcessBuilder(args);
  b.environment().put("GH_PROMPT_DISABLED","1");b.environment().put("GH_NO_UPDATE_NOTIFIER","1");b.environment().remove("GH_DEBUG");
  b.redirectError(ProcessBuilder.Redirect.DISCARD);
  Path out=Files.createTempFile("isekai-gh-",".txt");
  try{
   b.redirectOutput(out.toFile());var p=b.start();p.getOutputStream().close();
   boolean finished=p.waitFor(240,TimeUnit.SECONDS);
   if(!finished){p.destroy();return null;}
   if(p.exitValue()!=0||Files.size(out)>4096)return null;
   return Files.readString(out,StandardCharsets.UTF_8).strip();
  }finally{Files.deleteIfExists(out);}
 }
 static Path portableGh()throws Exception{
  require(System.getProperty("os.name","").toLowerCase(Locale.ROOT).contains("win"),"Cần GitHub CLI trên máy host");
  String os=System.getProperty("os.arch","").toLowerCase(Locale.ROOT);
  boolean arm=os.equals("aarch64")||os.equals("arm64");
  require(arm||os.equals("amd64")||os.equals("x86_64"),"Không hỗ trợ kiến trúc máy host");
  String arch=arm?"arm64":"amd64",zipHash=arm?"b5c83ab9c836e89ebbe779902495565903b9eddf98688c7bf4af8898693c087e":"fbf16c540c4c167fd0b55da15e52cd62ee47a36bdb54e3092583699eff301ef7",exeHash=arm?"d216e0f79972f67483bad2b48ee9c5b4a3d05f215091ec414601cda50e2c5dc7":"0f91a3524706cd8dd4842ba269d972952683e5380dbf73c86330195e7a6e8cab";
  Path tool=safe(Update.state.resolve("private-gh-2.108.0-"+arch+".exe"));
  if(Files.isRegularFile(tool)&&Update.hash(tool).equals(exeHash))return tool;
  Files.createDirectories(tool.getParent());Path zip=Files.createTempFile(Update.state,"gh-",".zip"),next=Files.createTempFile(Update.state,"gh-",".exe");
  try{
   Update.download("https://github.com/cli/cli/releases/download/v2.108.0/gh_2.108.0_windows_"+arch+".zip",zip);
   require(Update.hash(zip).equals(zipHash),"GitHub CLI sai checksum");
   try(var z=new ZipFile(zip.toFile());var in=z.getInputStream(z.getEntry("bin/gh.exe"))){Files.copy(in,next,StandardCopyOption.REPLACE_EXISTING);}
   require(Update.hash(next).equals(exeHash),"GitHub CLI thực thi sai checksum");
   Files.move(next,tool,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);return tool;
  }finally{Files.deleteIfExists(zip);Files.deleteIfExists(next);}
 }
 static boolean login(Path gh)throws Exception{
  if(Launcher.live==null)return false;
  if(!Launcher.live.ask(()->JOptionPane.showConfirmDialog(Launcher.live.win,"Kho model riêng cần quyền GitHub của chủ server.\nChỉ đăng nhập một lần nếu máy chưa có phiên GitHub CLI.\nKhông gửi mật khẩu hoặc token cho ISEKAI.","Kết nối kho model riêng",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION))return false;
  var b=new ProcessBuilder(gh.toString(),"auth","login","--hostname","github.com","--git-protocol","https","--web","--clipboard");
  b.environment().remove("GH_PROMPT_DISABLED");b.environment().remove("GH_DEBUG");
  b.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD);
  Process p=b.start();try{p.getOutputStream().write('\n');p.getOutputStream().close();}catch(IOException ignored){}
  Launcher.live.ask(()->{JOptionPane.showMessageDialog(Launcher.live.win,"GitHub sẽ mở trình duyệt, mã thiết bị được sao chép vào clipboard.\nXác nhận quyền cho GitHub CLI rồi quay lại cập nhật.\nChỉ dùng tài khoản có quyền đọc kho model riêng.","Đăng nhập GitHub",JOptionPane.INFORMATION_MESSAGE);return true;});
  if(!p.waitFor(180,TimeUnit.SECONDS)){p.destroy();return false;}return p.exitValue()==0;
 }
 static String whitelistOn(String raw)throws IOException{
  Matcher m=Pattern.compile("(?m)^\\s*white-list\\s*=\\s*(?:true|false)\\s*(?=\\r?$)").matcher(raw);
  // Target only the literal value; preserve line endings and all other properties.
  m=Pattern.compile("(?m)^(white-list[ \\t]*=[ \\t]*)(true|false)([ \\t]*)(?=\\r?$)").matcher(raw);
  if(m.find()){
   int a=m.start(2),b=m.end(2);require(!m.find(),"Trùng cấu hình whitelist");
   return raw.substring(0,a)+"true"+raw.substring(b);
  }
  require(!Pattern.compile("(?m)^\\s*white-list\\s*=").matcher(raw).find(),"Cấu hình whitelist không hợp lệ");
  String sep=raw.contains("\r\n")?"\r\n":"\n";
  return raw+(raw.endsWith("\n")||raw.isEmpty()?"":sep)+"white-list=true"+sep;
 }
 record Player(String name,String uuid){}
 static List<Player> knownPlayers(Path server)throws IOException{
  var by=new LinkedHashMap<String,Player>();
  for(String name:List.of("whitelist.json","ops.json","usercache.json")){
   Path p=safe(server.resolve(name));if(Files.notExists(p)||Files.size(p)>1_000_000)continue;
   String raw=Files.readString(p,StandardCharsets.UTF_8);
   Matcher objects=Pattern.compile("\\{[^{}]*}").matcher(raw);
   while(objects.find()){
    String v=objects.group();
    Matcher u=Pattern.compile("[\"]uuid[\"]\\s*:\\s*[\" ]*([A-Fa-f0-9-]{36})[\"]").matcher(v);
    Matcher n=Pattern.compile("[\"]name[\"]\\s*:\\s*[\" ]*([A-Za-z0-9_]{1,16})[\"]").matcher(v);
    if(u.find()&&n.find())try{String id=UUID.fromString(u.group(1)).toString();by.putIfAbsent(id,new Player(n.group(1),id));}catch(IllegalArgumentException ignored){}
   }
  }
  return List.copyOf(by.values());
 }
 static boolean ensurePrivate(Path root)throws Exception{
  if(privateServer(root))return true;
  if("false".equalsIgnoreCase(props(root).getProperty("online-mode","true")))return OfflineSetup.ensure(root);
  if(!"true".equalsIgnoreCase(props(root).getProperty("online-mode","true"))||Launcher.live==null)return false;
  var players=knownPlayers(root.resolve("Server"));if(players.isEmpty()){
   Launcher.live.ask(()->{JOptionPane.showMessageDialog(Launcher.live.win,"Model riêng chỉ đồng bộ khi server có danh sách bạn bè (whitelist).\nChưa thấy tài khoản Minecraft từng vào server. Vào server một lần rồi bấm Cập nhật lại.","Giữ model riêng tư",JOptionPane.INFORMATION_MESSAGE);return true;});return false;
  }
  var selected=Launcher.live.ask(()->{
   String[] names=players.stream().map(Player::name).toArray(String[]::new);
   var list=new JList<String>(names);list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
   list.setVisibleRowCount(Math.min(12,names.length));var panel=new JPanel(new java.awt.BorderLayout());
   panel.add(new JLabel("<html>Chọn chính xác bạn bè được phép vào server.<br>Server sẽ bật whitelist; người khác sẽ không thể tham gia.<br>Không đổi UUID, không xóa tiến trình.</html>"),java.awt.BorderLayout.NORTH);
   panel.add(new JScrollPane(list),java.awt.BorderLayout.CENTER);
   return JOptionPane.showConfirmDialog(Launcher.live.win,panel,"Xác nhận danh sách server riêng",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION?list.getSelectedIndices():new int[0];
  });
  if(selected.length==0)return false;
  Path server=root.resolve("Server"),properties=safe(server.resolve("server.properties")),white=safe(server.resolve("whitelist.json"));
  Path backup=Files.createTempDirectory(root,"ISEKAI-private-access-");
  Files.copy(properties,backup.resolve("server.properties"));boolean existed=Files.exists(white);if(existed)Files.copy(white,backup.resolve("whitelist.json"));
  Path ptemp=Files.createTempFile(server,".white-props-",".tmp"),wtemp=Files.createTempFile(server,".white-players-",".tmp");
  try{
   StringBuilder json=new StringBuilder("[");for(int i:selected){var who=players.get(i);if(json.length()>1)json.append(',');json.append("{\"uuid\":\"").append(who.uuid).append("\",\"name\":\"").append(who.name).append("\"}");}json.append("]\n");
   Files.writeString(wtemp,json,StandardCharsets.UTF_8);
   Files.writeString(ptemp,whitelistOn(Files.readString(properties,StandardCharsets.UTF_8)),StandardCharsets.UTF_8);
   Files.move(wtemp,white,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
   try{Files.move(ptemp,properties,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
   catch(Exception e){if(existed)Files.copy(backup.resolve("whitelist.json"),white,StandardCopyOption.REPLACE_EXISTING);else Files.deleteIfExists(white);throw e;}
   return privateServer(root);
  }finally{Files.deleteIfExists(ptemp);Files.deleteIfExists(wtemp);}
 }
 public static int sync(Path root)throws Exception{
  root=safe(root);Path opt=safe(root.resolve("ISEKAI-private-model-sync.txt"));
  if(Files.notExists(opt)){
   if(Launcher.live==null)return 0;
   boolean yes=Launcher.live.ask(()->JOptionPane.showConfirmDialog(Launcher.live.win,"Bạn có muốn nút Cập nhật tự đồng bộ 58 ngoại trang từ kho GitHub cá nhân?\nChỉ server riêng, không thương mại; máy host đăng nhập GitHub một lần nếu cần.","Model riêng",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION);
   if(!yes)return 0;Files.writeString(opt,REPO+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
  }
  if(!Files.readString(opt,StandardCharsets.UTF_8).strip().equals(REPO))return 0;
  boolean offline="false".equalsIgnoreCase(props(root).getProperty("online-mode","true"));
  if(offline){OfflineSetup.recover(root);if(!privateServer(root)&&Launcher.live==null)return 0;}
  else if(!ensurePrivate(root)){System.out.println("Model riêng: server chưa đủ quyền riêng tư.");return 0;}
  Path cache=safe(root.resolve("ISEKAI-private-model-cache"));Files.createDirectories(cache);Path zip=safe(cache.resolve(ASSET));
  if(!Files.isRegularFile(zip)||Files.size(zip)!=SIZE||!Update.hash(zip).equals(SHA)){
   Path gh=portableGh();
   String privateRepo=run(gh,"repo","view",REPO,"--json","isPrivate","--jq",".isPrivate");
   if(privateRepo==null&&login(gh))privateRepo=run(gh,"repo","view",REPO,"--json","isPrivate","--jq",".isPrivate");
   require("true".equals(privateRepo),"Kho model chưa truy cập được hoặc không còn riêng tư");
   Update.uiPhase(4,"TAI MODEL RIENG","Đang tải ngoại trang riêng","GitHub Private • 55 model");
   Path stage=Files.createTempDirectory(cache,".download-");try{
    require(run(gh,"release","download",TAG,"--repo",REPO,"--pattern",ASSET,"--dir",stage.toString())!=null,"Chưa tải được model từ GitHub riêng");
    Path downloaded=stage.resolve(ASSET);require(Files.isRegularFile(downloaded)&&Files.size(downloaded)==SIZE&&Update.hash(downloaded).equals(SHA),"File model không khớp checksum");
    Files.move(downloaded,zip,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   }finally{Update.clean(stage);}
  }
  if(offline&&!ensurePrivate(root)){System.out.println("Model riêng: cổng mã hóa chưa được bật.");return 0;}
  int n=install(root,zip,SHA,catalog());System.out.println("Model riêng: đã đồng bộ "+n+" model mới; danh mục 58, giữ dữ liệu và xu.");
  return n;
 }
}
