import java.nio.file.*;
import java.io.*;
import java.util.zip.*;
public class MissingDefaults {
 static void add(ZipOutputStream out,String n,byte[] data)throws Exception{
  out.putNextEntry(new ZipEntry("overrides/"+n));out.write(data);out.closeEntry();
 }
 public static void main(String[] args)throws Exception {
  Path home=Files.createTempDirectory("upgrade").toRealPath();
  System.setProperty("user.home",home.toString());
  try{
   Path client=Files.createDirectory(home.resolve("Client"));
   Files.writeString(client.resolve("ISEKAI-CLIENT.txt"),"old");
   Path previous=client.resolve("mods/Isekai-0.3.45.jar");
   PlannerTest.jar(previous,"isekai","0.3.45");
   Path cfg=Files.createDirectory(client.resolve("config"));
   Path hud=Files.writeString(cfg.resolve("isekai-hud.properties"),"custom");
   Path fx=cfg.resolve("isekai-celestial-fx.properties");
   Path ysm=client.resolve("defaultconfigs").resolve(Update.YSM_CONFIG);
   Path jar=home.resolve("new.jar");PlannerTest.jar(jar,"isekai","0.3.46");
   Path archive=home.resolve("new.zip");
   try(var z=new ZipOutputStream(Files.newOutputStream(archive))){
    add(z,"CAP-NHAT-CLIENT.bat","example".getBytes());
    add(z,"mods/Isekai-0.3.46.jar",Files.readAllBytes(jar));
    add(z,"mods/"+Update.YSM_MOD,"dummy".getBytes());
   }
   String digest=Update.hash(archive);
   for(boolean modified:new boolean[]{false,true}){
    Update.apply(client,false,archive,digest,p->{},true);
    assert Files.exists(fx)&&Files.exists(ysm)&&Files.readString(hud).equals("custom");
    if(modified)Files.writeString(fx,"new local setting");
    Update.recover(false);
    assert Files.exists(previous)&&Files.readString(hud).equals("custom");
    if(Files.exists(ysm)||(!modified&&Files.exists(fx)))throw new AssertionError("partial defaults after interrupted pair");
    if(modified)assert Files.readString(fx).equals("new local setting");
   }
   // Both config generations must be recoverable by content after a second update.
   Path objects=client.resolve("ISEKAI-backups/objects");
   var hashes=new java.util.ArrayList<String>();
   for(int v=1;v<=2;v++){
    Files.writeString(hud,"hud-"+v);
    Files.writeString(fx,"fx-"+v);
    hashes.add(Update.hash(hud));hashes.add(Update.hash(fx));
    Update.apply(client,false,archive,digest,p->{},true);
    Update.recover(false);
    for(String h:hashes)assert Update.hash(objects.resolve(h)).equals(h);
    assert Files.readString(hud).equals("hud-"+v)&&Files.readString(fx).equals("fx-"+v);
    assert Files.notExists(ysm);
   }
   System.out.println("Original and latest HUD/FX content-addressed backup PASS");
   System.out.println("Interrupted update preserved HUD, reverted new defaults and retained later edits PASS");
  }finally{Update.clean(home);}
 }
}
