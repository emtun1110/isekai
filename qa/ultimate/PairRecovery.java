import java.nio.file.*;
import java.io.IOException;
import java.util.Map;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

/** Disposable journal fixtures. The command-line marker emulates a running server/client. */
public class PairRecovery {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError("unexpected partial recovery: "+a+" != "+b);}
 public static void main(String[] args)throws Exception {
  Path home=Files.createTempDirectory("Thử phục hồi BOTH ").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   Files.createDirectories(Update.state);
   Path[] roots={home.resolve("Client"),home.resolve("Host")};
   Path[] mods={roots[0].resolve("mods"),roots[1].resolve("Server/mods")};
   for(int i=0;i<2;i++){
    boolean server=i==1;
    Path relative=roots[i].relativize(mods[i]);
    Files.createDirectories(mods[i]);
    Files.writeString(mods[i].resolve("new.jar"),"new");
    Path backup=Files.createDirectory(roots[i].resolve("ISEKAI-backup-12345"));
    Files.createDirectories(backup.resolve(relative));
    Files.writeString(backup.resolve(relative).resolve("old.jar"),"old");
    Files.createFile(backup.resolve(".paired"));
    Update.record(backup,server);
    Files.createFile(roots[i].resolve(".isekai-update.lock"));
   }
   Map<String,String> client=PlannerTest.snapshot(roots[0]),host=PlannerTest.snapshot(roots[1]);
   String left=Files.readString(Update.journal(false)),right=Files.readString(Update.journal(true));
   boolean busy=args.length>0,locked=busy&&args[0].equals("locked");
   try(var ch=locked?FileChannel.open(roots[1].resolve(".isekai-update.lock"),StandardOpenOption.WRITE):null;
       var held=locked?ch.lock():null) {
    if(!Update.recoverBeforeSingle(true))throw new AssertionError("paired transaction not detected");
    if(busy)throw new AssertionError("busy recovery not blocked");
   }catch(IOException e){
    if(!busy||!e.getMessage().contains(locked?"Dang cap nhat":"Minecraft"))throw e;
    eq(client,PlannerTest.snapshot(roots[0]));eq(host,PlannerTest.snapshot(roots[1]));
    eq(left,Files.readString(Update.journal(false)));eq(right,Files.readString(Update.journal(true)));
   }
   if(!busy)for(int i=0;i<2;i++){
    assert Files.isRegularFile(mods[i].resolve("old.jar"));
    assert Files.notExists(mods[i].resolve("new.jar"));
    assert Files.notExists(Update.journal(i==1));
   }
   System.out.println("Pair recovery: "+(busy?args[0]+" no partial mutation":"both restored")+" PASS");
  }finally{Update.clean(home);}
 }
}
