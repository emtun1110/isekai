import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.nio.channels.FileChannel;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
/** Read-only diagnostics; explicit snapshot uses the existing verified copy format. */
final class LauncherHealth {
 record Report(String side,String version,long free,long worlds,long configFiles,long ysmFiles,long previewFiles,long snapshots,String lastSnapshot,boolean writable,String idle,String warning,String models,String detail,long needed){}
 record Download(String tag,String side,String name,long bytes,long updated){}
 static long countFiles(Path dir){
  if(Files.notExists(dir,NOFOLLOW_LINKS))return 0;
  if(!Files.isDirectory(dir,NOFOLLOW_LINKS)||Files.isSymbolicLink(dir))return -1;
  try(var walk=Files.walk(dir,16)){
   var paths=walk.limit(20001).toList();if(paths.size()>20000||paths.stream().anyMatch(f->Files.isSymbolicLink(f)||dir.relativize(f).getNameCount()>=16&&Files.isDirectory(f,NOFOLLOW_LINKS)))return -1;
   return paths.stream().filter(f->Files.isRegularFile(f,NOFOLLOW_LINKS)).count();
  }catch(Exception e){return -1;}
 }
 static long worlds(Path game,boolean server){
  try{
   if(server){
    Path world=Care.active(game.getParent());
    if(!world.startsWith(game)||world.equals(game)||Files.isSymbolicLink(world))return -1;
    return Files.isRegularFile(world.resolve("level.dat"),NOFOLLOW_LINKS)?1:0;
   }
   Path saves=game.resolve("saves");if(Files.notExists(saves,NOFOLLOW_LINKS))return 0;
   if(!Files.isDirectory(saves,NOFOLLOW_LINKS))return -1;
   try(var files=Files.list(saves)){return files.filter(f->Files.isDirectory(f,NOFOLLOW_LINKS)&&Files.isRegularFile(f.resolve("level.dat"),NOFOLLOW_LINKS)).count();}
  }catch(Exception ex){return -1;}
 }
 static java.util.List<Path> manifests(Path root,boolean server)throws IOException{
  Path dir=root.resolve("ISEKAI-backups");if(Files.notExists(dir,NOFOLLOW_LINKS))return List.of();
  if(!Files.isDirectory(dir,NOFOLLOW_LINKS))throw new IOException("Thư mục sao lưu không an toàn.");
  try(var ls=Files.list(dir)){return ls.filter(p->Files.isRegularFile(p,NOFOLLOW_LINKS)&&p.getFileName().toString().startsWith(server?"server-":"client-")&&p.getFileName().toString().endsWith(".sha256")).sorted(Comparator.comparingLong(LauncherHealth::mtime).reversed()).toList();}
 }
 static long mtime(Path p){try{return Files.getLastModifiedTime(p,NOFOLLOW_LINKS).toMillis();}catch(IOException e){return 0;}}
 static String time(long millis){return millis<=0?"—":DateTimeFormatter.ofPattern("dd/MM HH:mm").format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()));}
 static Report scan(Path root,boolean server)throws Exception{
  Path real=root.toRealPath();String version=Update.version(real,server);
  Update.require(version!=null,"Không nhận diện bản cài ISEKAI.");
  Path game=server?real.resolve("Server"):real;long space=Files.getFileStore(game).getUsableSpace();
  long w=worlds(game,server),cfg=countFiles(game.resolve("config")),ysm=countFiles(game.resolve("config/yes_steve_model")),portraits=countFiles(game.resolve("config/isekai-previews")),motion=countFiles(game.resolve("config/isekai-motion"));
  List<Path> backups=manifests(real,server);String idle;
  try{Update.idle(real,server);idle="Không thấy tiến trình game";}catch(Exception e){idle="Cần đóng game/kiểm tra quyền";}
  boolean write=Files.isWritable(game)&&Files.isWritable(real);String warn=!write?"Không có quyền ghi":space<1073741824L?"Dung lượng thấp":w<0||ysm<0||cfg<0||portraits<0||motion<0?"Có thư mục cần kiểm tra":"Chưa phát hiện cảnh báo cục bộ";
  Care.Models models=Care.models(real,server);
  long valid=0,legacy=0;StringBuilder errors=new StringBuilder();
  Set<Path> checkedObjects=new HashSet<>();
  for(var f:backups)try{
   Care.inventory(real,server,f,checkedObjects);if(Care.verified(f))valid++;else legacy++;
  }catch(Exception failure){errors.append(f.getFileName()).append(" • ").append(failure.getMessage()).append("\n");}
  long need=Care.reserve(real,server)+536870912L;
  if(space<need)warn="Thiếu dung lượng dự phòng";
  if(!errors.isEmpty())warn="Bản sao hỏng hoặc thiếu tệp";
  if(models.local()&&models.good()!=58)warn="YSM thiếu hoặc sai • "+models.label();
  String info="Bản cũ chưa có hash bản kê: "+legacy+"\n"+errors+(models.local()?models.detail():"Không thấy bộ 58 cài cục bộ.");
  return new Report(server?"Server":"Client",version,space,w,cfg,ysm,portraits<0||motion<0?-1:portraits+motion,valid,backups.isEmpty()?"Chưa có":time(mtime(backups.get(0))),write,idle,warn,models.label(),info,need);
 }
 static Path snapshot(Path root,boolean server,String version)throws Exception{
  Path real=root.toRealPath();Update.require(Update.version(real,server)!=null,"Không nhận diện bản cài.");
  Update.idle(real,server);
  try(var channel=FileChannel.open(real.resolve(".isekai-update.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=channel.tryLock()){
   Update.require(lock!=null,"Đang có bản cập nhật khác.");
   var snap=new Update.Snapshot(real,server,version);
   // Manual backup is read-only toward game data even if another process edits it.
   // A non-coherent snapshot is not offered as a valid restoration point.
   try{
    for(var e:snap.files.entrySet())Update.require(Files.isRegularFile(e.getKey(),NOFOLLOW_LINKS)&&e.getKey().toRealPath().equals(e.getKey())&&Update.hash(e.getKey()).equals(e.getValue()),"Tệp đã thay đổi trong lúc sao lưu: "+e.getKey());
   }catch(Exception ex){Files.deleteIfExists(snap.index);throw ex;}
   return snap.index;
  }
 }
 static java.util.List<Download> downloads()throws IOException{
  Path cache=Update.state.resolve("downloads");
  if(Files.notExists(cache,NOFOLLOW_LINKS))return List.of();
  Update.require(Files.isDirectory(cache,NOFOLLOW_LINKS),"Kho tải không an toàn.");
  try(var walk=Files.walk(cache,3)){
   List<Download> entries=new ArrayList<>();
   for(Path p:walk.filter(f->Files.isRegularFile(f,NOFOLLOW_LINKS)&&f.getFileName().toString().endsWith(".part")).limit(1000).toList()){
    Path rel=cache.relativize(p);if(rel.getNameCount()!=3)continue;
    String tag=rel.getName(0).toString(),slot=rel.getName(1).toString(),name=rel.getName(2).toString();
    if(!tag.matches("v[0-9]+[.][0-9]+[.][0-9]+")||!slot.matches("(client|server)-[a-f0-9]{64}"))continue;
    entries.add(new Download(tag,slot.startsWith("server")?"Server":"Client",name.substring(0,name.length()-5),Files.size(p),mtime(p)));
   }
   return entries.stream().sorted(Comparator.comparingLong(Download::updated).reversed()).toList();
  }
 }
 /** Explicitly clear only recognized partial files, never during any updater transaction. */
 static long clearDownloads()throws Exception{
  Path cache=Update.state.resolve("downloads");
  if(Files.notExists(cache,NOFOLLOW_LINKS))return 0;
  Update.require(Files.isDirectory(cache,NOFOLLOW_LINKS)&&cache.toRealPath().equals(cache),"Kho tải không an toàn.");
  try(var both=FileChannel.open(Update.state.resolve("both.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var bl=both.tryLock();
      var client=FileChannel.open(Update.state.resolve("client.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var cl=client.tryLock();
      var server=FileChannel.open(Update.state.resolve("server.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var sl=server.tryLock()){
   Update.require(bl!=null&&cl!=null&&sl!=null,"Đang có lượt cập nhật khác.");
   long removed=0;
   try(var walk=Files.walk(cache,3)){
    for(Path p:walk.filter(f->Files.isRegularFile(f,NOFOLLOW_LINKS)&&f.getFileName().toString().endsWith(".part")).toList()){
     Path rel=cache.relativize(p);
     if(rel.getNameCount()==3&&rel.getName(0).toString().matches("v[0-9]+[.][0-9]+[.][0-9]+")&&rel.getName(1).toString().matches("(client|server)-[a-f0-9]{64}")&&p.toRealPath().equals(p)){
      if(Files.deleteIfExists(p))removed++;
     }
    }
   }
   return removed;
  }
 }
}
