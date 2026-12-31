import java.nio.file.*;
import java.util.*;
public class LauncherHealthCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("health-").toRealPath();
  try{
   Files.writeString(root.resolve("ISEKAI-CLIENT.txt"),"ISEKAI client");
   Files.createDirectories(root.resolve("mods"));
   Files.createDirectories(root.resolve("saves/Test"));
   Files.writeString(root.resolve("saves/Test/level.dat"),"world");
   Files.createDirectories(root.resolve("config/yes_steve_model/custom"));
   Files.writeString(root.resolve("config/yes_steve_model/custom/example.ysm"),"one");
   Files.createDirectories(root.resolve("config/isekai-previews"));
   Files.writeString(root.resolve("config/isekai-previews/preview.png"),"two");
   Files.writeString(root.resolve("options.txt"),"first");
   long before;try(var walk=Files.walk(root)){before=walk.count();}
   var cls=Class.forName("LauncherHealth");var scan=cls.getDeclaredMethod("scan",Path.class,boolean.class);
   Object report=scan.invoke(null,root,false);Class<?> type=report.getClass();
   check(type.getDeclaredMethod("worlds").invoke(report).equals(1L),"one world");
   check(type.getDeclaredMethod("ysmFiles").invoke(report).equals(1L),"one YSM file");
   check(type.getDeclaredMethod("previewFiles").invoke(report).equals(1L),"one preview file");
   check((long)type.getDeclaredMethod("free").invoke(report)>0,"disk");
   try(var walk=Files.walk(root)){check(walk.count()==before,"scan read-only");}
   var snapshot=cls.getDeclaredMethod("snapshot",Path.class,boolean.class,String.class);
   Path a=(Path)snapshot.invoke(null,root,false,"0.3.50");
   Files.writeString(root.resolve("options.txt"),"second");
   Path b=(Path)snapshot.invoke(null,root,false,"0.3.50");
   check(!a.equals(b)&&Files.isRegularFile(a)&&Files.isRegularFile(b),"one manifest for each save");
   check(Files.readString(a).contains("options.txt")&&Files.readString(b).contains("options.txt"),"options protected");
   check(!Files.readString(a).equals(Files.readString(b)),"second edit not stale");
   check(Files.readString(root.resolve("saves/Test/level.dat")).equals("world"),"world unchanged");
   report=scan.invoke(null,root,false);
   check(type.getDeclaredMethod("snapshots").invoke(report).equals(2L),"2 history entries");
   Path cached=Update.cachedArchive("v0.3.98",false,"Smart-Client.zip","b".repeat(64));Files.writeString(cached,"partial");
   Path other=cached.resolveSibling("unrelated.txt");Files.writeString(other,"do not delete");
   var clear=cls.getDeclaredMethod("clearDownloads");
   try(var c=java.nio.channels.FileChannel.open(Update.state.resolve("client.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=c.tryLock()){
    try{clear.invoke(null);throw new AssertionError("active cache lock must block");}catch(java.lang.reflect.InvocationTargetException expected){}
   }
   check(Files.exists(cached),"active partial preserved");clear.invoke(null);
   check(Files.notExists(cached)&&Files.readString(other).equals("do not delete"),"only cache partials removed");
   System.out.println("HEALTH AND TWO SNAPSHOTS PASS; CACHE PURGE PASS");
  }finally{Update.clean(root);}
 }
}
