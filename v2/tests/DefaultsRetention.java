import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;

public class DefaultsRetention {
 public static void main(String[] args)throws Exception{
  Path tmp=Files.createTempDirectory("retention").toRealPath();
  System.setProperty("user.home",tmp.toString());
  try{
   Files.createDirectories(Update.state);
   for(boolean server:List.of(false,true)){
    Path root=Files.createDirectory(tmp.resolve(server?"server":"client"));
    Path config=root.resolve("config");
    if(!server)Files.writeString(Files.createDirectory(config).resolve("isekai-food.properties"),"custom");
    Path index=root.resolve("index");
    var dirs=new ArrayList<Path>();
    for(int i=0;i<4;i++){
     Path d=Files.createDirectory(root.resolve("ISEKAI-backup-"+(100-i)));
     dirs.add(d);
     Files.setLastModifiedTime(Files.createFile(d.resolve(".absent")),FileTime.fromMillis(100000L*i));
     Path mods=Files.createDirectories(d.resolve(server?"Server/mods":"mods"));
     String jar="Isekai-0.3.32.jar";
     String digest=Update.hash(Files.writeString(mods.resolve(jar),"original"));
     String data=(server?"SERVER":"CLIENT")+"\t"+digest+"\t"+jar+"\n";
     if(server){
      Files.writeString(d.resolve("CHAY-SERVER.bat"),"original");
      data+="LAUNCHER\t"+digest+"\tCHAY-SERVER.bat\n";
      if(i==1)Files.writeString(Files.createDirectories(d.resolve(Update.RPG).getParent()).resolve("player.toml"),"private");
     }
     Files.writeString(index,data);
     if(i==0)Files.writeString(mods.resolve(jar),"custom");
    }
    Path world=Files.createDirectories(root.resolve("ISEKAI-backup-444/world"));
    Files.createFile(Update.journal(server));
    Update.tidy(root,server,index,null);
    assert dirs.stream().allMatch(Files::exists);
    Files.delete(Update.journal(server));
    Update.tidy(root,server,index,null);
    assert Files.exists(dirs.get(0))&&Files.exists(dirs.get(3))&&Files.exists(world);
    assert !Files.exists(dirs.get(1))&&!Files.exists(dirs.get(2));
    if(server){
     assert Files.notExists(config);
     try(var files=Files.newDirectoryStream(root,"ISEKAI-RPG-*.toml")){
      assert Files.readString(files.iterator().next()).equals("private");
     }
    }else{
     assert Files.readString(config.resolve("isekai-food.properties")).equals("custom");
     try(var files=Files.list(config)){assert files.count()==6;}
     assert !Files.readString(config.resolve("isekai-hud65.properties")).contains("recent");
    }
   }
   System.out.println("DEFAULTS RETENTION PASS");
  }finally{Update.clean(tmp);}
 }
}
