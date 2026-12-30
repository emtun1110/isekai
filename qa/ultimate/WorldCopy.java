import java.nio.file.*;
import java.io.IOException;
import java.util.zip.ZipFile;
import java.nio.channels.FileChannel;

class WorldCopy {
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("Thử sao lưu ").toRealPath();
  try{
   Path game=Files.createDirectory(root.resolve("Server"));
   assert Update.backupWorld(root)==null;
   Path props=Files.writeString(game.resolve("server.properties"),"level-name=Thế giới\nonline-mode=true\n");
   Path world=Files.createDirectory(game.resolve("Thế giới"));
   Path data=Files.writeString(Files.createDirectory(world.resolve("playerdata")).resolve("a.dat"),"coins1");
   Path level=Files.writeString(world.resolve("level.dat"),"level");
   assert Files.isRegularFile(Update.backupWorld(root));
   Path session=Files.createFile(world.resolve("session.lock"));
   try(var c=FileChannel.open(session,StandardOpenOption.WRITE);var ignored=c.lock()){
    try{Update.backupWorld(root);throw new AssertionError("live");}catch(IOException expected){}
   }
   Path zip=Update.backupWorld(root);
   Files.writeString(data,"coins2");
   Path second=Update.backupWorld(root);
   assert !zip.equals(second);
   for(Path f:new Path[]{zip,second})try(var z=new ZipFile(f.toFile())){
    assert z.getEntry("session.lock")==null;
    assert z.size()==2;
    assert new String(z.getInputStream(z.getEntry("playerdata/a.dat")).readAllBytes()).equals(f.equals(zip)?"coins1":"coins2");
   }
   assert Files.readString(data).equals("coins2")&&Files.readString(level).equals("level");
   assert Files.readString(props).contains("online-mode=true");
   if(!System.getProperty("os.name").startsWith("Windows")){
    Path link=Files.createSymbolicLink(world.resolve("other"),props);
    try{Update.backupWorld(root);throw new AssertionError("link");}catch(IOException expected){}
    Files.delete(link);
   }
   Files.writeString(props,"level-name=../another\n");
   try{Update.backupWorld(root);throw new AssertionError("parent");}catch(IOException expected){}
   System.out.println("World backup, lock, previous copy, links and containment PASS");
  }finally{Update.clean(root);}
 }
}
