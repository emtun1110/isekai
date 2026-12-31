import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

// Offline repair for an unpacked server. No release lookup or mod replacement.
public final class RepairRpg {
 static final String VERSION="0.3.53";
 public static void main(String[] args)throws Exception{
  Path root=Path.of(".").toRealPath(),server=root.resolve("Server");
  Update.require(server.toRealPath().equals(server)&&Files.isRegularFile(root.resolve("CHAY-SERVER.bat"))
      &&Files.isRegularFile(server.resolve("mods/Isekai-"+VERSION+".jar"),LinkOption.NOFOLLOW_LINKS)
      &&VERSION.equals(Update.version(root,true)),"Chay trong thu muc chua CHAY-SERVER.bat cua "+VERSION);
  Update.idle(root,true);
  try(var channel=FileChannel.open(root.resolve(".isekai-update.lock"),StandardOpenOption.CREATE,
       StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);var held=channel.tryLock()){
   Update.require(held!=null&&Files.notExists(Update.journal(true)),"Can hoan tat cap nhat truoc");
   Path mods=server.resolve("mods");
   Update.require(mods.toRealPath().equals(mods),"Kiem tra thu muc mods");
   try(var entries=Files.list(mods)){
    var jars=entries.filter(x->x.getFileName().toString().matches("(?i)isekai-.*[.]jar")).toList();
    Update.require(jars.size()==1&&Files.isRegularFile(jars.get(0),LinkOption.NOFOLLOW_LINKS),
        "Chi giu mot ban ISEKAI dung phien ban trong Server/mods");
   }
   Path stage=Files.createTempDirectory(root,".rpg-");
   try{
    Path file=root.resolve(Update.RPG),incoming=stage.resolve(Update.RPG);
    Files.createDirectories(incoming.getParent());
    try(var in=RepairRpg.class.getResourceAsStream("/player.toml")){Files.copy(in,incoming);}
    var targets=new ArrayList<>(List.of(Update.RPG));
    Update.prepareLevel(root,stage,targets);
    if(targets.isEmpty()){System.out.println("RPG OK: maxLevel = 500");return;}
    if(Files.exists(file,LinkOption.NOFOLLOW_LINKS)){
     Path backup=Files.createTempDirectory(root,"ISEKAI-RPG-").resolve("player.toml");
     Files.copy(file,backup);
     Update.require(Files.mismatch(file,backup)==-1,"Sao luu that bai");
     System.out.println("Backup: "+backup);
     Files.move(incoming,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
    }else Files.move(incoming,file);
    Update.require(Update.levelOK(file),"Kiem tra lai "+file);
    System.out.println("Da sua RPG: maxLevel = 500");
   }finally{Update.clean(stage);}
  }
 }
}


