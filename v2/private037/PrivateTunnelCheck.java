package vn.isekai;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.security.KeyStore;
public final class PrivateTunnelCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  Path store=Path.of(args[0]);char[] password="fixture-password".toCharArray();
  var key=OfflineAccess.random();var bogus=OfflineAccess.random();String id=UUID.randomUUID().toString();
  var ks=KeyStore.getInstance("PKCS12");try(var in=Files.newInputStream(store)){ks.load(in,password);}
  var pin=PrivateTunnel.pin(ks.getCertificate("isekai"));
  var ip=InetAddress.getByName("127.0.0.1");
  try(var backend=new ServerSocket(0,10,ip);
      var gateway=new PrivateTunnel.Gateway(PrivateTunnel.serverContext(ks,password),
         new InetSocketAddress(ip,0),new InetSocketAddress(ip,backend.getLocalPort()),id,Map.of("Alice",key))){
   var actual=gateway.start();
   try(var good=new PrivateTunnel.Bridge(new InetSocketAddress(ip,0),actual,id,"Alice",key,pin)){
    var endpoint=good.start();
    try(var client=new Socket()){client.connect(endpoint);client.setSoTimeout(10000);
     client.getOutputStream().write(71);client.getOutputStream().flush();
     backend.setSoTimeout(10000);
     try(var game=backend.accept()){
      game.setSoTimeout(10000);
      check(game.getInputStream().read()==71,"authorized stream forwarded");
      check(gateway.authorized(game.getRemoteSocketAddress(),"Alice",OfflineAccess.offlineUuid("Alice")),"exact session identity");
      check(!gateway.authorized(game.getRemoteSocketAddress(),"Bob",OfflineAccess.offlineUuid("Bob")),"spoofed name denied");
      check(!gateway.authorized(new InetSocketAddress(ip,game.getPort()+1),"Alice",OfflineAccess.offlineUuid("Alice")),"unmapped peer denied");
      game.getOutputStream().write(99);game.getOutputStream().flush();
      check(client.getInputStream().read()==99,"return encrypted forwarded");
     }
    }
   }
   try(var wrong=new PrivateTunnel.Bridge(new InetSocketAddress(ip,0),actual,id,"Alice",bogus,pin)){
    try(var c=new Socket()){c.connect(wrong.start());c.setSoTimeout(12000);c.getOutputStream().write(1);check(c.getInputStream().read()==-1,"bad key closes");}
   }
   try(var wrong=new PrivateTunnel.Bridge(new InetSocketAddress(ip,0),actual,id,"Alice",key,"0".repeat(64))){
    try(var c=new Socket()){c.connect(wrong.start());c.setSoTimeout(12000);c.getOutputStream().write(1);check(c.getInputStream().read()==-1,"wrong pin closes");}
   }
   backend.setSoTimeout(1000);try{backend.accept().close();throw new AssertionError("unauthorized connection reached Minecraft");}catch(SocketTimeoutException expected){}
  }
  // A real client may close the game and immediately reopen it or the host.
  // TIME_WAIT must not block the fixed local/public port, but a live listener
  // must never be silently replaced or shared with another process.
  try(var backend=new ServerSocket(0,10,ip)){
   var dest=new InetSocketAddress(ip,backend.getLocalPort());
   var tls=PrivateTunnel.serverContext(ks,password);
   var first=new PrivateTunnel.Gateway(tls,new InetSocketAddress(ip,0),dest,id,Map.of("Alice",key));
   var addr=first.start();var bridge=new PrivateTunnel.Bridge(new InetSocketAddress(ip,0),addr,id,"Alice",key,pin);var local=bridge.start();
   try(var other=new PrivateTunnel.Gateway(tls,addr,dest,id,Map.of("Alice",key))){
    try{other.start();throw new AssertionError("live host port shared");}catch(BindException expected){}
   }
   try(var other=new PrivateTunnel.Bridge(local,addr,id,"Alice",key,pin)){
    try{other.start();throw new AssertionError("live client port shared");}catch(BindException expected){}
   }
   try(var c=new Socket()){c.connect(local);c.setSoTimeout(10000);c.getOutputStream().write(5);c.getOutputStream().flush();
    backend.setSoTimeout(10000);
    try(var game=backend.accept()){game.setSoTimeout(10000);check(game.getInputStream().read()==5,"before restart data");first.close();bridge.close();}
   }finally{first.close();bridge.close();}
   try(var again=new PrivateTunnel.Gateway(tls,addr,dest,id,Map.of("Alice",key));var againClient=new PrivateTunnel.Bridge(local,addr,id,"Alice",key,pin)){
    again.start();againClient.start();
   }
  }
  System.out.println("PRIVATE TLS SAME PORT RESTART PASS");
  System.out.println("PRIVATE TLS GATEWAY PASS");
 }
}
