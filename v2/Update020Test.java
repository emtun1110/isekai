import java.nio.file.*;
import java.io.IOException;

// Offline rehearsal. Pass the verified 0.1.21 and candidate release directories.
class Update020Test {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("isekai020");
  System.setProperty("user.home",home.toString());
  try{
   for(boolean server:new boolean[]{true,false}){
    Path root=Files.createDirectory(home.resolve(server?"host":"client"));
    Path mods=Files.createDirectories(root.resolve(server?"Server/mods":"mods"));
    Path profile=root.resolve(server?"Server/world/playerdata/sample.dat":"saves/Test/playerdata/sample.dat");
    Files.createDirectories(profile.getParent());
    Files.writeString(profile,"profile");
    Path config=root.resolve(server?"Server/giftcode.txt":"options.txt");
    Files.writeString(config,"custom");
    String file=server?"Isekai-%s-Server.zip":"ISEKAI-%s-Client.mrpack";
    Path old=Path.of(args[0],file.formatted("0.1.21")),next=Path.of(args[1],file.formatted("0.2.0"));
    Path index=next.resolveSibling("MODS.txt");
    Update.apply(root,server,old,Update.hash(old));
    check(Update.healthy(root,server,old.resolveSibling("MODS.txt")),"old");
    String sum=Update.hash(next);
    Path partial=root.resolve("partial");
    try(var in=Files.newInputStream(next)){Files.write(partial,in.readNBytes(4096));}
    try{Update.apply(root,server,partial,sum);throw new AssertionError("partial");}catch(IOException expected){}
    check("0.1.21".equals(Update.version(root,server)),"interrupted download");
    Path previous=Update.apply(root,server,next,sum,x->{},false);
    Path oldIndex=old.resolveSibling("MODS.txt");
    Path cache=Update.state.resolve("mods-"+Update.hash(oldIndex)+".txt");
    Files.copy(oldIndex,cache,StandardCopyOption.REPLACE_EXISTING);
    Update.tidy(root,server,index,previous);
    check(Update.healthy(previous,server,oldIndex),"previous version retained");
    check("0.2.0".equals(Update.version(root,server))&&Update.healthy(root,server,index),"new");
    Path jar=mods.resolve("Isekai-0.2.0.jar");
    for(int i=0;i<3;i++){
     if(i==0)Files.delete(jar);
     if(i==1)Files.writeString(jar,"corrupt");
     if(i==2)Files.copy(jar,mods.resolve("extra.jar"));
     check(!Update.healthy(root,server,index),"detect "+i);
     Path broken=Update.apply(root,server,next,sum,x->{},false);
     Update.tidy(root,server,index,broken);
     check(Update.healthy(previous,server,oldIndex),"repair kept valid backup");
     check(Update.healthy(root,server,index),"repair "+i);
    }
    // Force a metadata-only replacement. An identical install creates no backup.
    Files.writeString(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"),"old marker");
    Path good=Update.apply(root,server,next,sum,x->{},false);
    Update.tidy(root,server,index,good);
    check(Files.notExists(previous)&&Update.healthy(good,server,index),"rotate versions");
    check(Files.readString(profile).equals("profile")&&Files.readString(config).equals("custom"),"private");
    System.out.println("UPGRADE 0.1.21 PASS "+root.getFileName());
   }
  }finally{Update.clean(home);}
 }
}
