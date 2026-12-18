package vn.isekai;
import java.nio.file.*;
import java.util.zip.*;
public class BackupTest {
 public static void main(String[] args)throws Exception{
  var root=Files.createTempDirectory(Path.of("."),"test-").toAbsolutePath().normalize();
  Files.writeString(root.resolve("level.dat"),"test");
  Files.writeString(root.resolve("session.lock"),"lock");
  for(int i=0;i<4;i++){
   Files.writeString(root.resolve("region.dat"),"data"+i);
   assert Fast.background(()->Keeper.save(root)).get();
   Thread.sleep(15);
  }
  var dir=Path.of("Backups","Live",root.getFileName().toString());
  var copies=Files.list(dir).sorted().toList();assert copies.size()==3;
  try(var z=new ZipFile(copies.get(2).toFile())){
    assert z.size()==2;
    assert new String(z.getInputStream(z.getEntry(root.getFileName()+"/region.dat")).readAllBytes()).equals("data3");
  }
  System.out.println("Backup pass: four snapshots, three retained, latest content recovered");
 }
}
