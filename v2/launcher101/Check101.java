import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.util.zip.*;
import javax.swing.SwingUtilities;

class Check101 {
 static void check(boolean result,String test){if(!result)throw new AssertionError(test);}
 static class Browser extends Launcher{
  boolean asked,clicked;
  Browser(){super("client",true);}
  @Override <V> V ask(Callable<V> action)throws Exception{asked=true;throw new IOException("dialog");}
  @Override void start(boolean reset,boolean repair,boolean selected){clicked=reset&&selected&&!repair;}
 }
 static Path client(Path p,String v)throws Exception{
  Files.createDirectories(p.resolve("mods"));
  Files.writeString(p.resolve("ISEKAI-CLIENT.txt"),"ISEKAI client");
  try(var z=new ZipOutputStream(Files.newOutputStream(p.resolve("mods/Isekai-"+v+".jar")))){
   z.putNextEntry(new ZipEntry("META-INF/mods.toml"));z.write(("modId=\"isekai\"\nversion=\""+v+"\"\n").getBytes());
  }
  return p;
 }
 static void route(Path h)throws Exception{
  Path a=client(h.resolve("A"),"0.3.50"),b=client(h.resolve("B"),"0.3.54");
  Files.createDirectories(Update.state);Files.writeString(Update.state.resolve("client.txt"),a.toString());
  var ui=new Browser();ui.opts[1]=false;ui.opts[2]=true;
  ui.plans=List.of(new Launcher.Plan("Client","0.3.54","0.3.55","Có bản cập nhật",1,0,1,1,"Smart-Client.zip",100,"",List.of()));
  ui.planRoots=new Path[]{b};ui.roots=new Path[]{b};ui.cards=List.of(new Launcher.LocalCard("Client",b,"0.3.54",1));
  SwingUtilities.invokeAndWait(ui::runHealth);
  for(int i=0;i<1000&&ui.planBusy;i++)Thread.sleep(50);
  SwingUtilities.invokeAndWait(()->{});
  check(ui.checked()&&ui.cards.get(0).root().equals(b)&&ui.healthRows.get(0).version().equals("0.3.54"),"B remains active");
  ui.go(2);ui.setSize(1120,714);var img=new java.awt.image.BufferedImage(1120,714,1);
  var g=img.createGraphics();ui.paint(g);g.dispose();
  for(var hit:ui.hits)if(hit.rect().contains(901,564))hit.action().run();
  check(ui.clicked,"repair path uses confirmed plan");
  ui.busy=true;ui.usePlan=true;ui.force=true;
  check(Update.choose(false,new BufferedReader(new StringReader(""))).equals(b),"B on install");
  try{ui.allow("0.3.54","0.3.55");throw new AssertionError("confirmation skipped");}catch(IOException prompt){check(ui.asked,"no dialog");}
  ui.guard(new Path[]{b},"v0.3.55");ui.roots=new Path[]{a};
  check(!ui.checked(),"stale plan");
  try{ui.guard(new Path[]{b},"v0.3.55");throw new AssertionError("lost guard");}catch(IOException good){}
  Launcher.live=null;
  System.out.println("PASS A/B, repair, confirmation, stale plan");
 }
 public static void main(String[] args)throws Exception{
  Path h=Files.createTempDirectory("care101").toRealPath();System.setProperty("user.home",h.toString());
  try{
   check(!Launcher.reason(new java.net.ConnectException()).isBlank(),"null error");
   check(!Launcher.reason(new IOException(" ")).isBlank(),"empty error");
   route(h);
   Path r=h.resolve("host"),g=Files.createDirectories(r.resolve("Server")),w=Files.createDirectories(g.resolve("Thế Giới"));
   Files.writeString(g.resolve("server.properties"),"level-name=Thế Giới\n");
   Files.writeString(w.resolve("level.dat"),"old");
   check(LauncherHealth.worlds(g,true)==1,"UTF-8");
   Path zip=Update.backupWorld(r);Files.writeString(w.resolve("level.dat"),"current");
   Path restored=Care.restoreWorld(r,true,zip);
   check(Files.readString(restored.resolve("level.dat")).equals("old")&&Files.readString(w.resolve("level.dat")).equals("current"),"world");
   Files.writeString(zip,"damage",StandardOpenOption.APPEND);
   try{Care.restoreWorld(r,true,zip);throw new AssertionError("damaged world");}catch(IOException good){}
   Path c=h.resolve("B"),opt=Files.writeString(c.resolve("options.txt"),"old");
   var s=new Update.Snapshot(c,false,"0.3.54");
   Files.writeString(opt,"new");
   Path trial=Care.restoreFiles(c,false,s.index,0,true);
   check(Files.readString(trial.resolve("options.txt")).equals("old")&&Files.readString(opt).equals("new"),"trial");
   Care.restoreFiles(c,false,s.index,0,false);
   check(Files.readString(opt).equals("old"),"options");
   Files.delete(s.objects.resolve(s.files.get(opt)));
   var report=LauncherHealth.scan(c,false);
   check(report.snapshots()==1&&report.warning().contains("hỏng"),"broken index");
   try{Care.restoreFiles(c,false,s.index,0,false);throw new AssertionError("corrupt restore");}catch(IOException good){}
   System.out.println("PASS UTF8 world, new world copy, damaged ZIP, trial, settings and missing objects");
   if(args.length==1){
    Path src=Path.of(args[0]),data=g.resolve("config/yes_steve_model");List<Path> files;
    try(var list=Files.walk(src)){files=list.filter(Files::isRegularFile).toList();}
    for(Path f:files){Path dest=data.resolve(src.relativize(f));Files.createDirectories(dest.getParent());Files.copy(f,dest);}
    var models=Care.models(r,true);check(models.good()==58&&models.local(),models.label()+" "+models.detail());
    Care.protect(r,true);
    Path modelIndex=new Update.Snapshot(r,true,"0.3.54").index;
    Files.delete(data.resolve(src.relativize(files.get(0))));
    Files.writeString(data.resolve(src.relativize(files.get(files.size()-1))),"changed");
    try{Care.protect(r,true);throw new AssertionError("damaged model");}catch(IOException good){}
    Care.restoreFiles(r,true,modelIndex,1,false);
    for(Path f:files)check(Files.mismatch(f,data.resolve(src.relativize(f)))==-1,"model mismatch");
    System.out.println("PASS 58 models "+files.size()+" files, missing, modified and restored");
   }
  }finally{Launcher.live=null;Update.clean(h);}
 }
}
