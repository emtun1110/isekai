import java.nio.file.*;

// Rehearse the combined BAT's Java transaction with local release files.
class PairCosmetic0333Check {
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("pair020").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   Path old=Path.of(args[0]),next=Path.of(args[1]);
   Path[] roots={Files.createDirectory(home.resolve("client")),Files.createDirectory(home.resolve("host"))};
   Files.createDirectories(Update.state);
   for(Path release:new Path[]{old,next}){
    Path index=release.resolve("MODS.txt");
    Files.copy(index,Update.state.resolve("mods-"+Update.hash(index)+".txt"));
   }
   for(int i=0;i<2;i++){
    Files.createDirectories(roots[i].resolve(i==1?"Server/mods":"mods"));
    for(String dep:Update.EXTERNAL_MODS.keySet())Files.copy(Path.of(args[2],dep),roots[i].resolve(i==1?"Server/mods":"mods").resolve(dep));
    Path archive=old.resolve(i==1?"Isekai-0.3.32-Server.zip":"ISEKAI-0.3.32-Client.mrpack");
    Update.apply(roots[i],i==1,archive,Update.hash(archive));
   }
   Path gift=Files.writeString(roots[1].resolve("Server/giftcode.txt"),"# private");
   Path treasure=Files.writeString(roots[1].resolve("Server/treasure.txt"),"# private chest pool");
   Path world=Files.writeString(Files.createDirectories(roots[1].resolve("Server/world")).resolve("level.dat"),"world");
   Path save=Files.writeString(Files.createDirectories(roots[0].resolve("saves/Test")).resolve("level.dat"),"save");
   String sums=Files.readString(next.resolve("SHA256.txt"));
   for(int pass=0;pass<2;pass++){
    Pair.install(roots,"v0.3.33",sums,next);
    for(int i=0;i<2;i++){
     if(!Update.healthy(roots[i],i==1,next.resolve("MODS.txt"))||Files.exists(Update.journal(i==1)))throw new AssertionError("pair commit");
     int count=0;
     try(var dirs=Files.newDirectoryStream(roots[i],"ISEKAI-backup-*")){
      for(Path dir:dirs)if(Update.backupSize(dir,i==1)>=0&&Update.healthyMods(dir,i==1,old.resolve("MODS.txt")))count++;
     }
     if(count!=1)throw new AssertionError("pair backup "+i);
    }
    if(!Files.readString(gift).equals("# private")||!Files.readString(world).equals("world")||
       !Files.readString(save).equals("save")||!Files.readString(treasure).equals("# private chest pool"))throw new AssertionError("pair data");
   }
   System.out.println("PAIR 0.3.32 -> 0.3.33 AND REPEAT PASS");
  }finally{Update.clean(home);}
 }
}
