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
    Path[] a=new Path[5];
    for(int i=0;i<5;i++){
     a[i]=Files.createTempDirectory(root,"ISEKAI-backup-");
     Files.createFile(a[i].resolve(".absent"));
     if(server)Files.createFile(a[i].resolve("CHAY-SERVER.bat"));
     Path mods=Files.createDirectories(a[i].resolve(server?"Server/mods":"mods"));
     if(i!=1)Files.createFile(mods.resolve("Isekai-0.0.7.jar"));
     if(i==1)Files.writeString(mods.resolve("Isekai-0.1.12.jar"),"private build");
    }
    Path privateMod=Files.createFile(a[4].resolve(server?"Server/mods/mine.jar":"mods/mine.jar"));
    Path custom=Files.createFile(a[2].resolve("notes.txt"));
    Path world=Files.createFile(root.resolve("level.dat"));
    Path cache=Files.writeString(Update.state.resolve("test"),"index");
    cache=Files.move(cache,Update.state.resolve("mods-"+Update.hash(cache)+".txt"));
    Files.setLastModifiedTime(cache,java.nio.file.attribute.FileTime.fromMillis(1000));
    Path catalog=Files.writeString(root.resolve("mods.txt"),(server?"SERVER":"CLIENT")+"\t"+Update.hash(a[3].resolve(server?"Server/mods/Isekai-0.0.7.jar":"mods/Isekai-0.0.7.jar"))+"\tIsekai-0.0.7.jar\n");
    if(server)Files.writeString(catalog,"LAUNCHER\t"+Update.hash(a[0].resolve("CHAY-SERVER.bat"))+"\tCHAY-SERVER.bat\n",StandardOpenOption.APPEND);
    Files.createFile(Update.journal(server));
    Update.tidy(root,server,catalog,a[0]);check(Files.exists(a[3]));
    Files.delete(Update.journal(server));
    Update.tidy(root,server,catalog,a[0]);
    check(Files.exists(privateMod)&&Files.exists(a[0])&&Files.exists(custom)&&Files.exists(world)&&Files.exists(a[1])&&Files.notExists(a[3])&&Files.notExists(cache));
    Path damaged=Files.createTempDirectory(root,"ISEKAI-backup-");
    Files.createFile(damaged.resolve(".absent"));
    if(server)Files.createFile(damaged.resolve("CHAY-SERVER.bat"));
    Files.writeString(Files.createDirectories(damaged.resolve(server?"Server/mods":"mods")).resolve("Isekai-0.0.7.jar"),"damaged");
    Update.tidy(root,server,catalog,damaged);
    check(Files.exists(a[0])&&Update.healthyMods(a[0],server,catalog));
   }
   System.out.println("SMART CLEAN PASS");
  }finally{Update.clean(home);}
 }
}
