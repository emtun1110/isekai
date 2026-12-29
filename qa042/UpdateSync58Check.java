import java.nio.file.*;
import java.io.IOException;

// Offline rehearsal. Pass the verified 0.3.39 and candidate release directories.
class UpdateSync58Check {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("isekai020").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   for(boolean server:new boolean[]{true,false}){
    Path root=Files.createDirectory(home.resolve(server?"host":"client"));
    Path mods=Files.createDirectories(root.resolve(server?"Server/mods":"mods"));
    for(String dep:Update.EXTERNAL_MODS.keySet())Files.copy(Path.of(args[2],dep),mods.resolve(dep));
    Path profile=root.resolve(server?"Server/world/playerdata/sample.dat":"saves/Test/playerdata/sample.dat");
    Files.createDirectories(profile.getParent());
    Files.writeString(profile,"profile");
    String[] samples={"H4sIAAAAAAAA/+NiYOBi4A/ISaxMLQpILSrOLC5JTeFiYMssTs1OzORg4EjKTI9Pzs/MY+A0NYACZgYWkIjs2VQGIAAAHOackUIAAAA=","H4sIAAAAAAAA/3XUzU6DQBSG4dPQGCQabVzoZZyZ4W/WJu4w3AHBdmIm/aGWduHOSxemLqTnK8uHw4FJ3pAQJfRQb9pvd6jdoff90a0SuvG9W7c+pvjDfzbLzu/oNuWcwxXT81n7rTv6ZaOyZr05dbuupZmKaTG5+cqcQTYGcl4EfpzwG2uoJVIFN2gF1SI1cDZloBWj2YrRN1RagyO/898KwSVkxZCv7NZ4icHT+RW2kC3imlUKWReQDZ6GX1Irg45Tq2LkiOZjqC9m8RPRE6qTaBbR/TRNYUOXwoYog91NihRUClLywSFEQVaQkVNDfxc0xidIvHHM7uJEoTlppTTF0tA+DZ41YC5HZqVZYSEsYbqQZsCcfG+ISVgRjGho7PwLbNzXye/3bpWVlPxr6RczjDYEOQUAAA==","H4sIAAAAAAAA/23U3UrDQBAF4CkVicGiRaT4FrM/adI7oeBdy75BiOlSFttam3rhs/oyJlsVkjm5/HYyu7M5JCVK6c7tqi9/cv7UhObsNyldh8a/VSGh5DVsy/o9HOjGGlNw9yQ0u2iz9+dQl5yV+2ob6mpHI5XQY29Rq7KpwuEcl6a9pSVzDtnOI9/3+IUVVFirMqgFUm2QGoaaI7VotxVrpAr1XekFuIg1s8WMq3/HG7KeY8ZNDPoka54byAu0pWNG1Y51BtngaosO6BQcx6m8azKmqy6rT9/L5zE9oIASjcY0lemMPulHU1iby2i3vVAKklVtHAUVgtogDqlNoaBckBXtu/ANSYleXewGQ8bMSQN1fwNM+lGTBt414nJjwoQtxB4xW8J0Js2AOivOEvMkLI/vErUxu/wIS//xGY5Hv8kKSv5D8wNsL2dGPQUAAA==","H4sIAAAAAAAA/3WWW07DMBREXYFQqUBQAWIbfuX1h4TEXyrvIAptVFl90rQf7I4dsQVSN4WmM/TzXHs89zoedSDEQNy5eflZbVy1qX29rSYDceXralb6vui/+2kxXvmluDYmS+X+1xfPB1ovqq0fFzIqFuXUj8u56KnzooqK2Xy3Wq7KUHzqFLUq6tIvt6E07JRepYw4Tig2hmIbUxwfRO47+E0qSjWlMaUpoyqilHpQVEFTZ9pQmjFqJKVU11BnlipY1ltOJ5nTSeaSnZYrdlquqULbcfeSR7I1AdhynHLMtVt7gLlIaxsw+zgb/I8Id2K4tmHPZCRjvjpmr6fB/MiMG8zYaicl03ZSsWtwUrNX32DWjuOvvsFc23KDdCZO0dtxyrDmnUqoE5XsV1+Iy32EPr58f12IB5abQvROKyehGSpDTMzAb7txiSxB1owMWJOSwOJ2700nHwFpRDGiFJCKEOGJCjdqNKENogxQk4CAUMugCYsbLbjPcTg5DieXIL9PunOkceOxob8rCgGHzBKWEkb0jk46jOw92usw+IRCkCEj5xqiZ+DTDeGFDD7nEFvAMuIlg3UhrYApmGnIKWTg2ZHnFuIJmCVesN+QSsAM9BbyCFlYJ0QTU4f/d0X1sfPrdTWJUtH/jZYfZgJgJhQKAAA="};
    if(server)for(int i=0;i<4;i++)Files.write(profile.resolveSibling("test"+i+".dat"),java.util.Base64.getDecoder().decode(samples[i]));
    Path journal=profile.getParent().getParent().resolve("isekai-giftcode-v3.log");Files.writeString(journal,"stable receipt");
    Path config=root.resolve(server?"Server/giftcode.txt":"options.txt");
    Files.writeString(config,"custom");
    Path treasure=root.resolve(server?"Server/treasure.txt":"treasure.txt");Files.writeString(treasure,"private pool");
    Path inviteMarker=root.resolve(server?"Server/config/isekai-private-access-client-retain.txt":"config/isekai-private-access-client.txt");
    Files.createDirectories(inviteMarker.getParent());Files.writeString(inviteMarker,"private local fixture");
    Path privateAsset=root.resolve(server?"Server/config/yes_steve_model/custom/local.ysm":"resourcepacks/private.zip");
    Files.createDirectories(privateAsset.getParent());Files.writeString(privateAsset,"user supplied model or preview");
    Path auth=root.resolve("Server/config/yes_steve_model/auth/fixture.ysm");
    Path consent=root.resolve("Server/config/isekai58-consent.txt");
    if(server){
     Files.createDirectories(auth.getParent());
     Files.writeString(auth,"preserve model");Files.writeString(consent,"local setting");
    }
    String file=server?"Isekai-%s-Server.zip":"ISEKAI-%s-Client.mrpack";
    Path old=Path.of(args[0],file.formatted("0.3.39")),next=Path.of(args[1],file.formatted("0.3.42"));
    Path index=next.resolveSibling("MODS.txt");
    Update.apply(root,server,old,Update.hash(old));
    check(Update.healthy(root,server,old.resolveSibling("MODS.txt")),"old");
    // The pinned dependency's network path is verified by the manifest; seed
    // its exact bytes to exercise offline full and Smart update deterministically.
    check(Files.mismatch(Path.of(args[2],Update.YSM_MOD),mods.resolve(Update.YSM_MOD))==-1,"baseline YSM exact");
    Path customJar=mods.resolve("Isekai-0.3.39.jar");
    if(server)try(var fs=FileSystems.newFileSystem(customJar)){Files.writeString(fs.getPath("/fixture-custom.txt"),"custom build");}
    String prior=Update.hash(customJar);
    if(Boolean.getBoolean("smart"))next=next.resolveSibling(server?"Smart-Server.zip":"Smart-Client.zip");
    Path world=profile.getParent().getParent();
    Files.writeString(world.resolve("level.dat"),"old world");
    Path ysm=Files.createDirectories(world.resolve("serverconfig")).resolve(Update.YSM_CONFIG);
    String ysmOld="CanSwitchModel = true\r\nDefaultModelId = \"existing\"\r\n";
    Files.writeString(ysm,ysmOld);
    String sum=Update.hash(next);
    Path partial=root.resolve("partial");
    try(var in=Files.newInputStream(next)){Files.write(partial,in.readNBytes(4096));}
    try{Update.apply(root,server,partial,sum);throw new AssertionError("partial");}catch(IOException expected){}
    check("0.3.39".equals(Update.version(root,server)),"interrupted download");
    Path previous=Update.apply(root,server,next,sum,x->{},false);
    Path oldIndex=old.resolveSibling("MODS.txt");
    Path cache=Update.state.resolve("mods-"+Update.hash(oldIndex)+".txt");
    Files.copy(oldIndex,cache,StandardCopyOption.REPLACE_EXISTING);
    Update.tidy(root,server,index,previous);
    check(Files.readString(ysm).equals(ysmOld.replace("true","false"))&&Files.readString(world.resolve("level.dat")).equals("old world"),"existing YSM config and world migration");
    check(Files.mismatch(mods.resolve(Update.YSM_MOD),Path.of(args[2],Update.YSM_MOD))==-1,"exact dependency downloaded or reused");
    check(Files.exists(previous.resolve(server?"Server/mods/Isekai-0.3.39.jar":"mods/Isekai-0.3.39.jar")),"previous version retained");
    check("0.3.42".equals(Update.version(root,server))&&Update.healthy(root,server,index),"new");
    check(Update.hash(previous.resolve(server?"Server/mods/Isekai-0.3.39.jar":"mods/Isekai-0.3.39.jar")).equals(prior),"exact prior jar");
    check(Files.readString(profile).equals("profile")&&Files.readString(privateAsset).equals("user supplied model or preview"),"player model");
    if(server)check(Files.readString(auth).equals("preserve model")&&Files.readString(consent).equals("local setting"),"auth");
    if(server)for(int i=0;i<4;i++){
     var p=profile.resolveSibling("test"+i+".dat");
     check(java.util.Arrays.equals(Files.readAllBytes(p),java.util.Base64.getDecoder().decode(samples[i])),"NBT changed");
     Files.copy(p,Path.of("work","wallet-"+Boolean.getBoolean("smart")+"-"+i+".dat"));
    }
    System.out.println("DIRECT PASS "+root.getFileName()+" smart="+Boolean.getBoolean("smart"));
    if(Boolean.getBoolean("smart"))continue;
    if(server){
     Path cfg=root.resolve(Update.RPG),smart=next.resolveSibling("Smart-Server.zip");
     String original=Files.readString(cfg),digest=Update.hash(smart);
     Files.delete(cfg);
     check(!Update.healthy(root,true,index),"missing config");
     Update.apply(root,true,smart,digest);
     check(Files.readString(cfg).equals(original),"restore defaults");
     String custom="[player]\r\n\tmaxLevel = 100 # keep\r\nxpBase = 77\r\n[private]\r\nmaxLevel = 42\r\n";
     Files.writeString(cfg,custom);
     check(!Update.healthy(root,true,index),"low cap");
     Path saved=Update.apply(root,true,smart,digest,x->{},true);
     check(Files.readString(cfg).equals(custom.replace("100","500"))&&
           Files.readString(saved.resolve(Update.RPG)).equals(custom),"preserve settings");
     check(Update.recoverBeforeSingle(false)&&Files.readString(cfg).equals(custom),"config rollback");
     Files.writeString(cfg,"[player]\nmaxLevel = invalid");
     try{Update.apply(root,true,smart,digest);throw new AssertionError("invalid config");}
     catch(IOException expected){check(Files.readString(cfg).endsWith("invalid"),"unchanged");}
     Files.writeString(cfg,custom);
     Path repaired=Update.apply(root,true,next,sum,x->{},false);
     check(Update.backupSize(repaired,true)>=0,"recognized RPG backup");
     Update.tidy(root,true,index,repaired);
     check(Files.exists(repaired.resolve(Update.RPG)),"keep RPG backup");
     previous=repaired;oldIndex=index;
     check(Update.healthy(root,true,index)&&Files.readString(cfg).equals(custom.replace("100","500")),"full repair");
     System.out.println("RPG REPAIR AND ROLLBACK PASS");
    }
    Path jar=mods.resolve("Isekai-0.3.42.jar");
    for(int i=0;i<3;i++){
     if(i==0)Files.delete(jar);
     if(i==1)Files.writeString(jar,"corrupt");
     if(i==2)Files.copy(jar,mods.resolve("extra.jar"));
     check(!Update.healthy(root,server,index),"detect "+i);
     Path broken=Update.apply(root,server,next,sum,x->{},false);
     Update.tidy(root,server,index,broken);
     check(Files.exists(previous),"repair kept backup");
     check(Update.healthy(root,server,index),"repair "+i);
    }
    // Force a metadata-only replacement. An identical install creates no backup.
    Files.writeString(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"),"old marker");
    Path good=Update.apply(root,server,next,sum,x->{},false);
    Update.tidy(root,server,index,good);
    check(Update.healthyMods(good,server,index),"rotate versions");
    if(server)try(var configs=Files.newDirectoryStream(root,"ISEKAI-RPG-*.toml")){
     boolean found=false;
     for(Path archived:configs)if(Files.readString(archived).contains("maxLevel = 100 # keep"))found=true;
     check(found,"private RPG archive");
    }
    check(Files.readString(profile).equals("profile")&&Files.readString(config).equals(server?"custom":Update.ysmOptions("custom"))&&Files.readString(journal).equals("stable receipt")&&Files.readString(treasure).equals("private pool"),"private and v3 receipts");
    check(Files.readString(privateAsset).equals("user supplied model or preview"),"private assets preserved");
    check(Files.readString(inviteMarker).equals("private local fixture"),"private invitation kept");
    if(server)check(Files.readString(auth).equals("preserve model")&&Files.readString(consent).equals("local setting"),"preserve YSM auth and local consent");
    System.out.println("UPGRADE 0.3.39 -> 0.3.42 PASS "+root.getFileName());
   }
  }finally{Update.clean(home);}
 }
}
