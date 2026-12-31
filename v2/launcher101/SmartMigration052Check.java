import java.nio.file.*;
import java.util.*;
public class SmartMigration052Check {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception {
  Path home=Files.createTempDirectory("smart-migration").toRealPath();System.setProperty("user.home",home.toString());
  try {for(boolean server:new boolean[]{false,true}) {
   Path root=Files.createDirectories(home.resolve(server?"host":"client")),game=server?root.resolve("Server"):root,mods=Files.createDirectories(game.resolve("mods"));
   for(String dep:Update.EXTERNAL_MODS.keySet())Files.copy(Path.of(args[2],dep),mods.resolve(dep));
   Path old=Path.of(args[0],server?"Isekai-0.3.54-Server.zip":"ISEKAI-0.3.54-Client.mrpack"),smart=Path.of(args[1],server?"Smart-Server.zip":"Smart-Client.zip");
   Update.apply(root,server,old,Update.hash(old));
   Path cfg=Files.createDirectories(game.resolve("config")),world=Files.createDirectories(game.resolve(server?"world":"saves/Fixture"));
   var protectedFiles=new LinkedHashMap<Path,String>();
   for(int i=0;i<58;i++)protectedFiles.put(cfg.resolve("yes_steve_model/custom/fixture-"+i+".ysm"),"synthetic "+i);
   protectedFiles.put(cfg.resolve("isekai58-consent.txt"),"local only");protectedFiles.put(cfg.resolve("isekai-hud.properties"),"custom settings");protectedFiles.put(world.resolve("level.dat"),"world bytes");protectedFiles.put(world.resolve("playerdata/sample.dat"),"private progress");
   for(var e:protectedFiles.entrySet()){Files.createDirectories(e.getKey().getParent());Files.writeString(e.getKey(),e.getValue());}
   check(Update.healthy(root,server,old.resolveSibling("MODS.txt")),"initial healthy");
   Update.apply(root,server,smart,Update.hash(smart));
   check("0.3.55".equals(Update.version(root,server))&&Update.healthy(root,server,smart.resolveSibling("MODS.txt")),"smart exact migration");
   for(var e:protectedFiles.entrySet())check(Files.readString(e.getKey()).equals(e.getValue()),"preserve "+e.getKey().getFileName());
   System.out.println("SMART .54 -> .55 PASS "+(server?"server":"client")+" with 58 synthetic model fixtures");
  }}finally{Update.clean(home);}
 }
}
