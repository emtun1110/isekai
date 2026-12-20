import java.nio.file.*;
public class CleanTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("smartcheck").toRealPath();
  System.setProperty("user.home",home.toString());
  Files.createDirectories(Update.state);
  try{
   for(boolean server:new boolean[]{true,false}){
    Path root=Files.createDirectory(home.resolve(""+server));
    Path[] a=new Path[4];
    for(int i=0;i<4;i++){
     a[i]=Files.createTempDirectory(root,"ISEKAI-backup-");
     Files.createFile(a[i].resolve(".absent"));
     Path mods=Files.createDirectories(a[i].resolve(server?"Server/mods":"mods"));
     Files.createFile(mods.resolve("Isekai-0.0.7.jar"));
    }
    Path custom=Files.createFile(a[2].resolve("notes.txt"));
    Path world=Files.createFile(root.resolve("level.dat"));
    Path cache=Files.writeString(Update.state.resolve("test"),"index");
    cache=Files.move(cache,Update.state.resolve("mods-"+Update.hash(cache)+".txt"));
    Files.setLastModifiedTime(cache,java.nio.file.attribute.FileTime.fromMillis(1000));
    Files.createFile(Update.journal(server));
    Update.tidy(root,server,null,a[0]);check(Files.exists(a[3]));
    Files.delete(Update.journal(server));
    Update.tidy(root,server,null,a[0]);
    check(Files.exists(a[0])&&Files.exists(custom)&&Files.exists(world)&&Files.notExists(a[1])&&Files.notExists(a[3])&&Files.notExists(cache));
   }
   System.out.println("SMART CLEAN PASS");
  }finally{Update.clean(home);}
 }
}
