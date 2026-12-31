import java.nio.file.*;
import java.io.IOException;

// Offline rehearsal. Pass the verified older release and candidate release directories.
class UpgradeLauncher052Check {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 public static void main(String[] args)throws Exception{
  if((args.length!=4&&args.length!=5)||!java.util.Set.of("0.3.47","0.3.49","0.3.50","0.3.52","0.3.54").contains(args[3]))throw new IllegalArgumentException("old version");
  String oldVersion=args[3];
  Path home=Files.createTempDirectory("isekai020").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   for(boolean server:new boolean[]{true,false}){
    Path root=Files.createDirectories(home.resolve("OneDrive").resolve(server?"Máy chủ thử nghiệm":"Máy khách thử nghiệm"));
    Path mods=Files.createDirectories(root.resolve(server?"Server/mods":"mods"));
    for(String dep:Update.EXTERNAL_MODS.keySet())if(!oldVersion.equals("0.3.47")||!dep.equals(Update.PHOTON_MOD))Files.copy(Path.of(args[2],dep),mods.resolve(dep));
    Path profile=root.resolve(server?"Server/world/playerdata/sample.dat":"saves/Test/playerdata/sample.dat");
    Files.createDirectories(profile.getParent());
    Files.writeString(profile,"profile");
    Path journal=profile.getParent().getParent().resolve("isekai-giftcode-v3.log");Files.writeString(journal,"stable receipt");
    Path config=root.resolve(server?"Server/giftcode.txt":"options.txt");
    Files.writeString(config,"custom");
    Path treasure=root.resolve(server?"Server/treasure.txt":"treasure.txt");Files.writeString(treasure,"private pool");
    Path inviteMarker=root.resolve(server?"Server/config/isekai-private-access-client-retain.txt":"config/isekai-private-access-client.txt");
    Files.createDirectories(inviteMarker.getParent());Files.writeString(inviteMarker,"private local fixture");
    Path privateAsset=root.resolve(server?"Server/config/yes_steve_model/custom/local.ysm":"resourcepacks/private.zip");
    Files.createDirectories(privateAsset.getParent());Files.writeString(privateAsset,"user supplied model or preview");
    Path gallery=root.resolve(server?"Server/config/isekai-previews/1.png":"config/isekai-previews/1.png");
    Path motion=root.resolve(server?"Server/config/isekai-motion/58.igm":"config/isekai-motion/58.igm");
    Files.createDirectories(gallery.getParent());Files.createDirectories(motion.getParent());
    Files.writeString(gallery,"local static preview");Files.writeString(motion,"local idle preview");
    Path auth=root.resolve("Server/config/yes_steve_model/auth/fixture.ysm");
    Path consent=root.resolve("Server/config/isekai58-consent.txt");
    if(server){
     Files.createDirectories(auth.getParent());
     Files.writeString(auth,"preserve model");Files.writeString(consent,"local setting");
    }
    String file=server?"Isekai-%s-Server.zip":"ISEKAI-%s-Client.mrpack";
    Path old=Path.of(args[0],file.formatted(oldVersion)),next=Path.of(args[1],file.formatted("0.3.55"));
    Path index=next.resolveSibling("MODS.txt");
    Update.apply(root,server,old,Update.hash(old));
    check(Update.healthy(root,server,old.resolveSibling("MODS.txt")),"old");
    check(Files.exists(mods.resolve(Update.PHOTON_MOD))!=oldVersion.equals("0.3.47"),"baseline Photon availability");
    // The pinned dependency's network path is verified by the manifest; seed
    // its exact bytes to exercise offline full and Smart update deterministically.
    check(Files.mismatch(Path.of(args[2],Update.YSM_MOD),mods.resolve(Update.YSM_MOD))==-1,"baseline YSM exact");
    Path world=profile.getParent().getParent();
    Files.writeString(world.resolve("level.dat"),"old world");
    Path ysm=Files.createDirectories(world.resolve("serverconfig")).resolve(Update.YSM_CONFIG);
    String ysmOld="CanSwitchModel = true\r\nDefaultModelId = \"existing\"\r\n";
    Files.writeString(ysm,ysmOld);
    Path cfgRoot=inviteMarker.getParent();
    String[] keys={"hud","hud65","quick13","hud-studio","food","celestial-fx"};
    for(String key:keys)Files.writeString(cfgRoot.resolve("isekai-"+key+".properties"),"custom="+key+"\r\n");
    String options="key_key.yes_steve_model.animation_roulette.desc:key.keyboard.z\r\n";
    if(!server)Files.writeString(config,options);
    Path region=world.resolve("region/r.0.0.mca");
    Files.createDirectories(region.getParent());Files.writeString(region,"world test");
    Path data=cfgRoot.resolve("yes_steve_model");
    for(int i=0;i<58;i++){Path f=data.resolve("custom/synthetic-"+i+".ysm");Files.createDirectories(f.getParent());Files.writeString(f,"model "+i);}

    if(args.length>4){
     Path source=Path.of(args[4]);
     try(var walk=Files.walk(source)){
      for(Path f:walk.filter(Files::isRegularFile).toList()){
       Path dest=data.resolve(source.relativize(f));
       Files.createDirectories(dest.getParent());Files.copy(f,dest);
      }
     }
    }
    String sum=Update.hash(next);
    // The older 8.1 baseline does not ship Photon. Reuse the verified file
    // after proving the old package is healthy; actual fresh download is a
    // separate PhotonFreshCheck against the official pinned provider.
    if(oldVersion.equals("0.3.47"))Files.copy(Path.of(args[2],Update.PHOTON_MOD),mods.resolve(Update.PHOTON_MOD));
    // Real Windows delete-sharing denial on an existing metadata file:
    // apply may have swapped mods already and must roll back the entire set.
    if(System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("win")){
     Path lockFile=root.resolve(server?"CAP-NHAT-SERVER.bat":"CAP-NHAT-CLIENT.bat");
     String originalBat=Update.hash(lockFile);
     @SuppressWarnings({"rawtypes","unchecked"}) OpenOption noDelete=(OpenOption)Enum.valueOf((Class)Class.forName("com.sun.nio.file.ExtendedOpenOption"),"NOSHARE_DELETE");
     try(var held=java.nio.channels.FileChannel.open(lockFile,StandardOpenOption.READ,noDelete)){
      try{Update.apply(root,server,next,sum);throw new AssertionError("Windows locked file accepted");}
      catch(IOException expected){}
      check(oldVersion.equals(Update.version(root,server))&&Update.hash(lockFile).equals(originalBat)&&Files.readString(profile).equals("profile"),"locked file restored old mods/metadata/data");
     }
     if(Files.exists(Update.journal(server)))Update.recover(server);
     check(oldVersion.equals(Update.version(root,server)),"locked recovery");
     System.out.println("WINDOWS FILE LOCK PASS "+oldVersion+" "+root.getFileName());
    }
    Path partial=root.resolve("partial");
    try(var in=Files.newInputStream(next)){Files.write(partial,in.readNBytes(4096));}
    try{Update.apply(root,server,partial,sum);throw new AssertionError("partial");}catch(IOException expected){}
    check(oldVersion.equals(Update.version(root,server)),"interrupted download");
    // Verify correct Photon reuse and fresh-path separately; source download hash already pinned.
    check(Files.mismatch(Path.of(args[2],Update.PHOTON_MOD),mods.resolve(Update.PHOTON_MOD))==-1,"baseline exact Photon");
    boolean[] triggered={false};
    try{
     Update.apply(root,server,next,sum,x->{
      if(triggered[0])return;
      triggered[0]=true;
      try{Files.delete(privateAsset);Files.writeString(config,"damaged");}
      catch(IOException e){throw new java.io.UncheckedIOException(e);}
     },false);
     throw new AssertionError("snapshot mismatch accepted");
    }catch(IOException expected){
     check(triggered[0]&&oldVersion.equals(Update.version(root,server)),"transaction rollback");
     check(Files.readString(privateAsset).equals("user supplied model or preview")&&Files.readString(config).equals(server?"custom":options),"automatic restoration");
    }
    Path previous=Update.apply(root,server,next,sum,x->{},false);
    Path oldIndex=old.resolveSibling("MODS.txt");
    Path cache=Update.state.resolve("mods-"+Update.hash(oldIndex)+".txt");
    Files.copy(oldIndex,cache,StandardCopyOption.REPLACE_EXISTING);
    Update.tidy(root,server,index,previous);
    check(Files.readString(ysm).equals(ysmOld)&&Files.readString(world.resolve("level.dat")).equals("old world"),"existing YSM config and world migration");
    check(Files.mismatch(mods.resolve(Update.YSM_MOD),Path.of(args[2],Update.YSM_MOD))==-1,"exact dependency downloaded or reused");
    check(Files.mismatch(mods.resolve(Update.PHOTON_MOD),Path.of(args[2],Update.PHOTON_MOD))==-1,"exact Photon installed");
    check(Files.exists(previous.resolve(server?"Server/mods/Isekai-"+oldVersion+".jar":"mods/Isekai-"+oldVersion+".jar")),"previous version retained");
    check("0.3.55".equals(Update.version(root,server))&&Update.healthy(root,server,index),"new");
    if(server){
     Path cfg=root.resolve(Update.RPG),smart=next.resolveSibling("Smart-Server.zip");
     String original=Files.readString(cfg),digest=Update.hash(smart);
     Files.delete(cfg);
     check(!Update.healthy(root,true,index),"missing config");
     Update.apply(root,true,smart,digest);
     check(Files.readString(cfg).equals(original),"restore defaults");
     String custom="[player]\r\n\tmaxLevel = 100 # keep\r\nxpBase = 77\r\n[private]\r\nmaxLevel = 42\r\n";
     Files.writeString(cfg,custom);
     check(Update.healthy(root,true,index),"custom cap valid");
     Update.apply(root,true,smart,digest);
     check(Files.readString(cfg).equals(custom),"custom cap preserved");
     Files.writeString(cfg,"[player]\nmaxLevel = invalid");
     try{Update.apply(root,true,smart,digest);throw new AssertionError("invalid config");}
     catch(IOException expected){check(Files.readString(cfg).endsWith("invalid"),"unchanged");}
     Files.writeString(cfg,custom);
    }
    Path jar=mods.resolve("Isekai-0.3.55.jar");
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
    for(String key:keys)check(Files.readString(cfgRoot.resolve("isekai-"+key+".properties")).equals("custom="+key+"\r\n"),key);
    check(Files.readString(region).equals("world test"),"region");
    if(args.length>4){
     Path source=Path.of(args[4]);
     try(var walk=Files.walk(source)){
      var files=walk.filter(Files::isRegularFile).toList();
      for(Path f:files)check(Files.mismatch(f,data.resolve(source.relativize(f)))==-1,"YSM file");
      System.out.println("Verified private files "+files.size());
     }
    }
    check(Files.readString(profile).equals("profile")&&Files.readString(config).equals(server?"custom":options)&&Files.readString(journal).equals("stable receipt")&&Files.readString(treasure).equals("private pool"),"private and v3 receipts");
    check(Files.readString(privateAsset).equals("user supplied model or preview"),"private assets preserved");
    for(int i=0;i<58;i++)check(Files.readString(data.resolve("custom/synthetic-"+i+".ysm")).equals("model "+i),"synthetic model "+i);
    if(server){try(var stream=Files.list(root.resolve("ISEKAI-backups/worlds"))){boolean found=false;for(Path copy:stream.filter(f->f.toString().endsWith(".zip")).toList())try(var zip=new java.util.zip.ZipFile(copy.toFile())){var entry=zip.getEntry("level.dat");if(entry!=null&&new String(zip.getInputStream(entry).readAllBytes()).equals("old world"))found=true;}check(found,"verified offline world backup");}}
    else {Path smart=next.resolveSibling("Smart-Client.zip");Files.delete(mods.resolve("Isekai-0.3.55.jar"));Update.apply(root,false,smart,Update.hash(smart));check(Update.healthy(root,false,index),"Smart client repair");}
    check(Files.readString(gallery).equals("local static preview")&&Files.readString(motion).equals("local idle preview"),"both portrait folders preserved");
    check(Files.readString(inviteMarker).equals("private local fixture"),"private invitation kept");
    if(server)check(Files.readString(auth).equals("preserve model")&&Files.readString(consent).equals("local setting"),"preserve YSM auth and local consent");
    System.out.println( "UPGRADE "+oldVersion+" -> 0.3.55 PASS "+root.getFileName());
   }
  }finally{Update.clean(home);}
 }
}
