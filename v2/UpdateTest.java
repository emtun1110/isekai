import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
class UpdateTest {
 public static void main(String[] args)throws Exception{
  for(String file:args){
   Path archive=Path.of(file),root=Files.createTempDirectory("isekai test ").toRealPath();
   boolean server=file.endsWith(".zip");
   String modDir=server?"Server/mods":"mods";
   try{
    Path mods=Files.createDirectories(root.resolve(modDir));
    Files.writeString(mods.resolve("stale.jar"),"old");
    Path save=Files.createDirectories(root.resolve(server?"Server/world":"saves/World")).resolve("level.dat");
    Files.writeString(save,"unchanged");
    Files.writeString(root.resolve(server?"Server/server.properties":"options.txt"),"local");
    if(server)Files.createDirectories(root.resolve("Server/backup"));
    try{Update.apply(root,server,archive,"bad");throw new AssertionError();}catch(java.io.IOException expected){}
    if(!Files.exists(mods.resolve("stale.jar")))throw new AssertionError();
    String sum=Update.hash(archive);
    Update.apply(root,server,archive,sum);
    try(var z=new ZipFile(archive.toFile());var installed=Files.list(mods)){
     var desired=z.stream().filter(e->e.getName().startsWith(server?"Server/mods/":"overrides/mods/")).toList();
     if(installed.count()!=desired.size())throw new AssertionError();
     for(var e:desired)try(var in=z.getInputStream(e)){
      if(!Arrays.equals(in.readAllBytes(),Files.readAllBytes(mods.resolve(Path.of(e.getName()).getFileName()))))throw new AssertionError();
     }
     System.out.println("SYNC OK "+desired.size());
    }
    Update.apply(root,server,archive,sum);
    try(var paths=Files.list(root)){
     var backups=paths.filter(p->p.getFileName().toString().startsWith("ISEKAI-backup")).toList();
     if(backups.size()!=1||!Files.exists(backups.get(0).resolve(modDir+"/stale.jar")))throw new AssertionError();
    }
    if(!Files.readString(save).equals("unchanged")||!Files.readString(root.resolve(server?"Server/server.properties":"options.txt")).equals("local"))throw new AssertionError();
   }finally{Update.clean(root);}
  }
 }
}
