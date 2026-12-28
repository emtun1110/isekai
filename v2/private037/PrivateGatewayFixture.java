import java.nio.file.*;import java.util.*;import java.net.*;import vn.isekai.*;
/** QA only, never included in the game or updater release. */
public class PrivateGatewayFixture{
 public static void main(String[] a)throws Exception{
  Path root=Path.of(a[1]).toRealPath(),dest=Path.of(a[2]);
  String name="ShieldQA";
  if(a[0].equals("setup")){
   var h=OfflineSetup.configure(root,"127.0.0.1",List.of(new PrivateAssetSync.Player(name,OfflineAccess.offlineUuid(name).toString()),new PrivateAssetSync.Player("OtherQA",OfflineAccess.offlineUuid("OtherQA").toString())));
   Files.writeString(dest,h.invite(name).encode());
  }else if(a[0].equals("rotate")){
   var server=root.resolve("Server");var h=PrivateAccessConfig.loadHost(server);var keys=new HashMap<>(h.credentials());keys.put(name,HexFormat.of().formatHex(OfflineAccess.random()));
   var rotated=new PrivateAccessConfig.Host(h.id(),h.address(),h.port(),h.backend(),h.password(),h.pin(),keys);
   OfflineSetup.atomic(server.resolve(PrivateAccessConfig.HOST),rotated.encode());Files.writeString(dest,rotated.invite(name).encode());
  }else if(a[0].equals("bridge")){
   var i=PrivateAccessConfig.parseInvite(Files.readString(dest));
   try(var bridge=new PrivateTunnel.Bridge(new InetSocketAddress("127.0.0.1",29650),new InetSocketAddress(i.address(),i.port()),i.id(),i.name(),i.key(),i.pin())){
    bridge.start();System.out.println("FIXTURE BRIDGE READY");System.out.flush();while(System.in.read()!=-1){}
   }
  }
 }
}
