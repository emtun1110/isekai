import java.nio.file.*;import java.util.*;
import vn.isekai.*;
public final class OfflineSetupCheck{
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("isekai-offline-setup-test-").toRealPath(),server=root.resolve("Server");
  try{
   Files.createDirectories(server.resolve("config"));Files.createDirectories(server.resolve("world/playerdata"));
   String original="# old\r\nonline-mode=false\r\nwhite-list=false\r\nenforce-whitelist=false\r\nserver-ip=\r\nserver-port=25565\r\nlevel-name=world\r\ncustom=keep\r\n";
   Files.writeString(server.resolve("server.properties"),original);
   Files.writeString(server.resolve("world/playerdata/"+OfflineAccess.offlineUuid("Alice")+".dat"),"fixture");
   Files.writeString(server.resolve("whitelist.json"),"[]\n");
   var players=List.of(new PrivateAssetSync.Player("Alice",OfflineAccess.offlineUuid("Alice").toString()),new PrivateAssetSync.Player("Bob",OfflineAccess.offlineUuid("Bob").toString()));
   var h=OfflineSetup.configure(root,"example.invalid",players);
   var props=PrivateAssetSync.props(root);
   check(PrivateAccessConfig.ready(server,props),"local TLS host config ready");
   check(h.port()==25565&&h.backend()!=25565,"external port unchanged");
   check(props.getProperty("online-mode").equals("false")&&props.getProperty("server-ip").equals("127.0.0.1")&&props.getProperty("white-list").equals("true")&&props.getProperty("enforce-whitelist").equals("true")&&props.getProperty("custom").equals("keep"),"targeted properties");
   check(Files.readString(server.resolve("world/playerdata/"+OfflineAccess.offlineUuid("Alice")+".dat")).equals("fixture"),"world untouched");
   check(h.credentials().size()==2,"exact friends");
   check(PrivateAccessConfig.parseInvite(h.invite("Alice").encode()).name().equals("Alice"),"owner invite");
   check(!Files.exists(root.resolve("ISEKAI-offline-setup.pending")),"transaction committed");
   boolean refused=false;try{OfflineSetup.configure(root,"example.invalid",players);}catch(Exception expected){refused=true;}check(refused,"no overwrite/rekey");
   Path backup;try(var stream=Files.list(root)){backup=stream.filter(p->p.getFileName().toString().startsWith("ISEKAI-private-access-backup-")).findFirst().orElseThrow();}
   Files.writeString(root.resolve("ISEKAI-offline-setup.pending"),backup.getFileName()+"\t"+h.id()+"\ttrue\n");
   OfflineSetup.recover(root);
   check(Files.readString(server.resolve("server.properties")).equals(original),"exact rollback settings");
   check(Files.readString(server.resolve("whitelist.json")).equals("[]\n"),"exact rollback whitelist");
   check(!Files.exists(server.resolve(PrivateAccessConfig.HOST)),"rollback removes candidate access only");
   check(Files.readString(server.resolve("world/playerdata/"+OfflineAccess.offlineUuid("Alice")+".dat")).equals("fixture"),"rollback preserves original world");
   System.out.println("OFFLINE WINDOWS/HOST CONFIG PASS");
  }finally{Update.clean(root);}
 }
}
