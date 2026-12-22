import java.nio.file.*;
import java.util.*;
public class Crash{
 public static void main(String[] args)throws Exception{
  var map=new LinkedHashMap<Boolean,Path>();
  map.put(false,Path.of(args[0]));map.put(true,Path.of(args[1]));
  Files.createDirectories(Update.state);
  Rc2Offline.install(map,Files.createTempDirectory("crash"),p->{
   if(p.endsWith("CHAY-SERVER.bat"))Runtime.getRuntime().halt(44);
  });
 }
}
