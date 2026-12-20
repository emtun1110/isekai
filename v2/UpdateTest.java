import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
class UpdateTest {
 public static void main(String[] args)throws Exception{
  if(Update.gameVersion("0.0.1").compareTo(Update.gameVersion("3.8.4"))<=0||Update.gameVersion("0.0.2").compareTo(Update.gameVersion("0.0.1"))<=0)throw new AssertionError("version reset");
  Path home=Files.createTempDirectory("updater-test");
  System.setProperty("user.home",home.toString());
  for(String file:args){
   Path archive=Path.of(file),root=Files.createTempDirectory("isekai test ").toRealPath();
   boolean server=file.endsWith(".zip");
   var releaseName=java.util.regex.Pattern.compile("(?i)ISEKAI-([0-9]+[.][0-9]+[.][0-9]+)-(Client[.]mrpack|Server[.]zip)")
       .matcher(archive.getFileName().toString());
   if(!releaseName.matches())throw new AssertionError("Unexpected release archive name: "+archive.getFileName());
   String expectedVersion=releaseName.group(1);
   String modDir=server?"Server/mods":"mods";
   try{
    Path mods=Files.createDirectories(root.resolve(modDir));
    Files.writeString(mods.resolve("stale.jar"),"old");
    Path save=Files.createDirectories(root.resolve(server?"Server/world":"saves/World")).resolve("level.dat");
    Files.writeString(save,"unchanged");
    Files.writeString(root.resolve(server?"Server/server.properties":"options.txt"),"local");
    try{Update.apply(root,server,archive,"bad");throw new AssertionError();}catch(java.io.IOException expected){}
    if(!Files.exists(mods.resolve("stale.jar")))throw new AssertionError();
    String sum=Update.hash(archive);
    try{
     Update.apply(root,server,archive,sum,b->{
      if(!b.equals(mods))throw new IllegalStateException("simulated failure");
     });
     throw new AssertionError();
    }catch(IllegalStateException e){if(!"simulated failure".equals(e.getMessage()))throw e;}
    if(!Files.readString(mods.resolve("stale.jar")).equals("old"))throw new AssertionError();
    try(var paths=Files.list(root)){
     for(var f:paths.filter(p->p.getFileName().toString().startsWith("ISEKAI-backup")).toList())Update.clean(f);
    }
    Update.apply(root,server,archive,sum,x->{},true);
    if(!Update.recoverBeforeSingle(!server)||!Files.exists(mods.resolve("stale.jar"))
       ||Files.exists(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"))
       ||Files.exists(root.resolve(server?"CAP-NHAT-SERVER.bat":"CAP-NHAT-CLIENT.bat")))throw new AssertionError("pair rollback");
    try(var paths=Files.list(root)){
     for(var f:paths.filter(p->p.getFileName().toString().startsWith("ISEKAI-backup")).toList())Update.clean(f);
    }
    Update.apply(root,server,archive,sum);
    Path patch=archive.resolveSibling(server?"Smart-Server.zip":"Smart-Client.zip");
    if(Files.exists(patch)){Update.apply(root,server,patch,Update.hash(patch));if(!Update.healthy(root,server,archive.resolveSibling("MODS.txt")))throw new AssertionError("patch");System.out.println("DELTA PASS "+patch);}
    var found=new LinkedHashMap<Path,String>();
    Update.scan(found,root,!server,3,100);
    if(!found.isEmpty())throw new AssertionError("wrong side");
    Update.scan(found,root,server,3,100);
    if(!found.keySet().equals(Set.of(root)))throw new AssertionError(found);
    Path other=Files.createDirectories(root.resolve("PrismLauncher/instances/My pack/.minecraft"));
    Path fake=Files.createDirectories(other.resolve("mods"));
    Files.writeString(fake.resolve("Isekai-fake.jar"),"invalid");
    Update.inspect(found,other,false);
    if(found.size()!=1)throw new AssertionError();
    Files.delete(fake.resolve("Isekai-fake.jar"));
    Files.createFile(other.resolve("DANH-SACH-MOD.tsv"));
    try(var jars=Files.list(mods)){
     Path jar=jars.filter(p->p.getFileName().toString().startsWith("Isekai-")).findFirst().orElseThrow();
     Files.copy(jar,fake.resolve(jar.getFileName()));
    }
    Update.scan(found,root.resolve("PrismLauncher"),false,4,100);
    if(found.size()!=2)throw new AssertionError(found);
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
    Path interrupted=Files.createTempDirectory(root,"ISEKAI-backup-");
    Update.record(interrupted,server);
    Update.swap(mods,interrupted.resolve(modDir));
    Files.createDirectories(mods);
    Files.createFile(mods.resolve("partial"));
    Files.writeString(Update.committed,"ISEKAI-backup-0000");
    if(Update.completed(server)||!Files.exists(Update.journal(server)))throw new AssertionError("stale commit");
    Update.recover(server);
    if(!expectedVersion.equals(Update.version(root,server))||Files.exists(mods.resolve("partial")))throw new AssertionError();
    Path index=archive.resolveSibling("MODS.txt");
    if(!Update.healthy(root,server,index))throw new AssertionError("mod index");
    Path copy=Files.copy(mods.resolve("Isekai-"+expectedVersion+".jar"),mods.resolve("copy.jar"));
    if(Update.healthy(root,server,index))throw new AssertionError("duplicate");
    Path duplicate=Files.move(copy,mods.resolve("Isekai-duplicate.jar"));
    if(!"can sua".equals(Update.version(root,server)))throw new AssertionError("duplicate core");
    Files.delete(duplicate);
    try(var out=new java.util.zip.ZipOutputStream(Files.newOutputStream(copy))){
     out.putNextEntry(new java.util.zip.ZipEntry("META-INF/mods.toml"));
     out.write("[[mods]]\nmodId = 'isekai'\nversion='1.0'".getBytes());
    }
    if(Update.healthy(root,server,index))throw new AssertionError("old mod ID");
    Files.delete(copy);
    if(server){
     Path bat=root.resolve("CHAY-SERVER.bat");
     byte[] bytes=Files.readAllBytes(bat);
     Files.writeString(bat,"");
     if(Update.healthy(root,true,index))throw new AssertionError("broken launcher");
     Files.delete(bat);
     if(Update.version(root,true)==null||Update.healthy(root,true,index))throw new AssertionError("missing launcher");
     Files.write(bat,bytes);
    }
    Path victim;
    try(var list=Files.list(mods)){victim=list.filter(p->!p.getFileName().toString().startsWith("Isekai-")).findFirst().orElseThrow();}
    Files.writeString(victim,"invalid");
    if(Update.healthy(root,server,index))throw new AssertionError("corrupt jar");
    Files.delete(victim);
    if(Update.healthy(root,server,index))throw new AssertionError("missing jar");
    Update.record(interrupted,server);
    Update.commitPair();
    if(!Update.completed(server)||Files.exists(Update.journal(server)))throw new AssertionError("commit");
    if(!server){
     Files.createFile(root.resolve("CHAY-SERVER.bat"));
     if(Update.version(other,false)==null)throw new AssertionError();
    }
    if(!Files.readString(save).equals("unchanged")||!Files.readString(root.resolve(server?"Server/server.properties":"options.txt")).equals("local"))throw new AssertionError();
   }finally{Update.clean(root);}
  }
  Path history=Files.createDirectories(home.resolve("history"));
  for(int n=0;n<7;n++)Files.createTempFile(history,"updater-",".bak");
  Update.trim(history);
  try(var list=Files.list(history)){if(list.count()!=1)throw new AssertionError();}
  Update.clean(home);
 }
}
