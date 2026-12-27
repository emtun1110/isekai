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
    if(!server)assert Files.readString(config.resolve("isekai-food.properties")).equals("custom");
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
     Path original=root.resolve("ISEKAI-config-original/isekai-food.properties");
     assert Files.readString(original).equals("custom");
     for(int pass=0;pass<2;pass++){
      try(var files=Files.list(config)){
       for(Path f:files.toList())Files.writeString(f,"local");
      }
      Update.tidy(root,false,index,null);
      try(var files=Files.list(config)){
       for(Path f:files.toList())try(var in=Update.class.getResourceAsStream("/"+f.getFileName())){
        assert Arrays.equals(Files.readAllBytes(f),in.readAllBytes());
       }
      }
      assert Files.readString(original).equals("custom");
     }
     Path other=Files.writeString(config.resolve("other.toml"),"safe");
     Path last=config.resolve("isekai-quick13.properties");
     Files.delete(last);Files.createDirectory(last);
     Path first=Files.writeString(config.resolve("isekai-food.properties"),"untouched");
     try{Update.clientDefaults(root);throw new AssertionError();}catch(java.io.IOException expected){}
     assert Files.readString(first).equals("untouched");
     Files.delete(last);Update.clientDefaults(root);
     assert Files.readString(other).equals("safe");Files.delete(other);
     try(var files=Files.list(config)){assert files.count()==6;}
     assert !Files.readString(config.resolve("isekai-hud65.properties")).contains("recent");
    }
   }
   System.out.println("DEFAULTS RETENTION PASS");
  }finally{Update.clean(tmp);}
 }
}
