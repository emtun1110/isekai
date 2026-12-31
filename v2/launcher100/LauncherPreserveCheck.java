import java.nio.file.*;
import java.util.*;
public class LauncherPreserveCheck {
 static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}
 static Map<Path,String> hashes(Path root,List<Path> files)throws Exception{Map<Path,String> h=new LinkedHashMap<>();for(Path p:files)h.put(p,Update.hash(p));return h;}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("launcher-preserve-").toRealPath();System.setProperty("user.home",home.toString());
  try{
   for(boolean server:new boolean[]{false,true}){
    Path root=Files.createDirectory(home.resolve(server?"host":"client")),game=server?root.resolve("Server"):root;
    Path mods=Files.createDirectories(game.resolve("mods"));
    for(String dep:Update.EXTERNAL_MODS.keySet())Files.copy(Path.of(args[1],dep),mods.resolve(dep));
    String bat="CAP-NHAT-"+(server?"SERVER":"CLIENT")+".bat";
    Path candidate=Path.of(args[2],bat),installed=root.resolve(bat);Files.copy(candidate,installed);
    Path archive=Path.of(args[0],server?"Isekai-0.3.51-Server.zip":"ISEKAI-0.3.51-Client.mrpack");
    String digest=Update.hash(archive);Update.apply(root,server,archive,digest);
    ok(Files.mismatch(candidate,installed)==-1,"old bundled BAT cannot downgrade launcher");
    Path cfg=Files.createDirectories(game.resolve("config"));List<Path> protectedFiles=new ArrayList<>();
    for(int i=0;i<58;i++){Path model=cfg.resolve("yes_steve_model/custom/model-"+i+".ysm");Files.createDirectories(model.getParent());Files.writeString(model,"synthetic fixture "+i);protectedFiles.add(model);}
    for(String key:List.of("hud","hud65","quick13","hud-studio","food","celestial-fx")){Path f=cfg.resolve("isekai-"+key+".properties");Files.writeString(f,"custom="+key+"\r\n");protectedFiles.add(f);}
    for(int i=0;i<2;i++){Path world=game.resolve((server?"world":"saves")+(i==0?"":"/Other"));Files.createDirectories(world.resolve("serverconfig"));Path f=world.resolve("serverconfig").resolve(Update.YSM_CONFIG);Files.writeString(f,"CanSwitchModel = "+(i==0?"true":"false")+"\r\nDefaultModelId = \"world"+i+"\"\r\n");protectedFiles.add(f);Path data=world.resolve("level.dat");Files.writeString(data,"world "+i);protectedFiles.add(data);}
    Path options=game.resolve(server?"server.properties":"options.txt");if(!server){Files.writeString(options,"key_key.custom:key.keyboard.f10\r\nkey_key.yes_steve_model.animation_roulette.desc:key.keyboard.z\r\n");protectedFiles.add(options);}
    for(int run=0;run<2;run++){
     Files.writeString(cfg.resolve("isekai-hud.properties"),"custom=HUD"+run+"\r\n");
     Map<Path,String> pre=hashes(root,protectedFiles);long count=LauncherHealth.manifests(root,server).size();
     Files.writeString(root.resolve(server?"ISEKAI-SERVER.txt":"ISEKAI-CLIENT.txt"),"stale marker "+run);
     Update.apply(root,server,archive,digest);
     ok(pre.equals(hashes(root,protectedFiles)),"all protected fixtures byte identical run "+run);
     ok(Files.mismatch(candidate,installed)==-1,"launcher retained run "+run);
     ok(LauncherHealth.manifests(root,server).size()>count,"new backup manifest run "+run);
    }
    System.out.println("SAME-VERSION X2 PASS "+(server?"Server":"Client")+" 58 synthetic model files + settings + two world configs, launcher retained");
   }
  }finally{Update.clean(home);}
 }
}
