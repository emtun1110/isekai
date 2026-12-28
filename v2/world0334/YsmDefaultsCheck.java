import java.nio.file.*;
import java.util.*;
public class YsmDefaultsCheck {
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("ysm-defaults").toRealPath();
  try{
   Path server=Files.createDirectory(root.resolve("Server")),mods=Files.createDirectory(server.resolve("mods"));
   Files.copy(Path.of(args[0],Update.YSM_MOD),mods.resolve(Update.YSM_MOD));
   Files.writeString(server.resolve("server.properties"),"level-name=My World\n");
   Path world=Files.createDirectory(server.resolve("My World")),config=Files.createDirectory(world.resolve("serverconfig"));
   Files.writeString(world.resolve("level.dat"),"old world sentinel");
   String raw="# preserve comment\r\nCanSwitchModel = true # own\r\nDefaultModelId = \"original\"\r\n[server_scheduler]\r\nThreadCount = 2\r\n";
   Path ysm=config.resolve("yes_steve_model-server.toml");
   Files.writeString(ysm,raw);
   Path existing=Files.createDirectory(server.resolve("config")).resolve("isekai-cosmetics-authorized.tsv");
   Files.writeString(existing,"# existing authorization sentinel");
   Update.ysmDefaults(root,true);
   need(Files.readString(ysm).equals(raw.replace("true","false")),"only switching changes");
   need(Files.readString(world.resolve("level.dat")).equals("old world sentinel"),"world data untouched");
   need(Files.readString(existing).equals("# existing authorization sentinel"),"ownership/allowlist untouched");
   need(Files.readString(server.resolve("defaultconfigs/yes_steve_model-server.toml")).contains("CanSwitchModel = false"),"fresh default");
   try(var stream=Files.walk(server.resolve("ISEKAI-config-original/ysm"))){need(stream.filter(Files::isRegularFile).anyMatch(p->{try{return Files.readString(p).equals(raw);}catch(Exception e){return false;}}),"backed up old config");}
   Update.ysmDefaults(root,true);need(Files.readString(ysm).equals(raw.replace("true","false")),"idempotent");
   boolean rejected=false;try{Update.ysmFixed("CanSwitchModel = true\nCanSwitchModel = false\n");}catch(java.io.IOException e){rejected=true;}need(rejected,"duplicate malformed rejected");
   System.out.println("YSM DEFAULT CONFIG MIGRATION PASS");
  }finally{Update.clean(root);}
 }
}
