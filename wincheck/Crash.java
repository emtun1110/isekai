import java.nio.file.*;
import java.util.*;
public class Crash{
 public static void main(String[] args)throws Exception{
  var map=new LinkedHashMap<Boolean,Path>();
  map.put(false,Path.of(System.getenv("CLIENT")));map.put(true,Path.of(System.getenv("HOST")));
  Files.createDirectories(Update.state);
  Rc2Offline.install(map,Files.createTempDirectory("crash"),p->{
   if(p.endsWith("CHAY-SERVER.bat"))Runtime.getRuntime().halt(44);
  });
 }
}
