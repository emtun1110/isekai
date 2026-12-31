import java.nio.file.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import com.sun.net.httpserver.HttpServer;
public class Launcher100Check {
 static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
  if(args[0].equals("cache")){
   byte[] content=new byte[384000];new Random(8675309).nextBytes(content);
   Path test=Files.createTempFile("expected",".zip");Files.write(test,content);String sha=Update.hash(test);
   var method=Update.class.getDeclaredMethod("cachedArchive",String.class,boolean.class,String.class,String.class);
   Path p=(Path)method.invoke(null,"v0.3.50",false,"Smart-Client.zip",sha);
   Files.write(p,Arrays.copyOf(content,91000));
   Path same=(Path)method.invoke(null,"v0.3.50",false,"Smart-Client.zip",sha);
   ok(same.equals(p)&&Files.size(same)==91000,"restart must preserve partial");
   ok(!p.equals(method.invoke(null,"v0.3.51",false,"Smart-Client.zip",sha)),"different tag isolated");
   ok(!p.equals(method.invoke(null,"v0.3.50",false,"Smart-Client.zip","0".repeat(64))),"digest isolated");
   ok(!p.equals(method.invoke(null,"v0.3.50",true,"Smart-Client.zip",sha)),"side isolated");
   Path invalid=(Path)method.invoke(null,"v0.3.52",false,"Smart-Client.zip",sha);
   Files.write(invalid,Arrays.copyOf(content,12300));
   Path full=(Path)method.invoke(null,"v0.3.53",false,"Smart-Client.zip",sha);
   Files.write(full,Arrays.copyOf(content,12345));
   Path corrupt=(Path)method.invoke(null,"v0.3.54",false,"Smart-Client.zip",sha);
   Files.write(corrupt,new byte[3000]);
   AtomicInteger calls=new AtomicInteger(); AtomicInteger resumed=new AtomicInteger();AtomicInteger badRanges=new AtomicInteger();
   HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
   server.createContext("/asset",ex->{try{
    calls.incrementAndGet();String range=ex.getRequestHeaders().getFirst("Range");int start=range==null?0:Integer.parseInt(range.substring(6,range.length()-1));
    if(start>0){resumed.set(start);ex.getResponseHeaders().add("Content-Range","bytes "+start+"-"+(content.length-1)+"/"+content.length);}
    ex.sendResponseHeaders(start>0?206:200,content.length-start);
    ex.getResponseBody().write(content,start,content.length-start);
   }finally{ex.close();}});
   server.createContext("/bad-range",ex->{try{
    String range=ex.getRequestHeaders().getFirst("Range");
    if(range!=null){badRanges.incrementAndGet();ex.getResponseHeaders().add("Content-Range","bytes 0-"+(content.length-1)+"/"+content.length);ex.sendResponseHeaders(206,content.length);}
    else ex.sendResponseHeaders(200,content.length);
    ex.getResponseBody().write(content);
   }finally{ex.close();}});
   server.createContext("/full",ex->{try{ex.sendResponseHeaders(200,content.length);ex.getResponseBody().write(content);}finally{ex.close();}});
   server.start();
   try{
    String url="http://127.0.0.1:"+server.getAddress().getPort()+"/asset";
    Update.verified(url,p,sha);ok(resumed.get()==91000&&Update.hash(p).equals(sha),"verified resumed bytes");
    int before=calls.get();Update.verified(url,p,sha);ok(calls.get()==before,"verified cache skips network");
    String host="http://127.0.0.1:"+server.getAddress().getPort();
    Update.verified(host+"/bad-range",invalid,sha);ok(badRanges.get()==1&&Update.hash(invalid).equals(sha),"bad range restarted");
    Update.verified(host+"/full",full,sha);ok(Update.hash(full).equals(sha),"HTTP 200 restarted instead of appending");
    Update.verified(url,corrupt,sha);ok(Update.hash(corrupt).equals(sha),"bad partial checksum restarted");
   }finally{server.stop(0);}
   System.out.println("CACHE RESUME PASS");
  }else if(args[0].equals("restart-prepare")||args[0].equals("restart-check")){
   Path p=Update.cachedArchive("v0.3.50",true,"Smart-Server.zip","a".repeat(64));
   if(args[0].equals("restart-prepare"))Files.writeString(p,"persistent-partial");
   else ok(Files.readString(p).equals("persistent-partial"),"separate JVM uses exact same partial");
   System.out.println(args[0]+" PASS");
  }else{
   ok(Launcher.class.getDeclaredField("DISPLAY_VERSION").get(null).equals("1.0.0"),"visible version");
   var ui=new Launcher("both",true);ok(ui.nav.length>=8,"new backup page");
   ok(ui.cards.size()==2,"both local cards");ok(ui.preview,"read-only preview");
   var mode=Launcher.class.getDeclaredMethod("switchMode",int.class);
   var target=Launcher.class.getDeclaredMethod("modeSide");
   for(int i=0;i<3;i++){mode.invoke(ui,i);ok(target.invoke(ui).equals(new String[]{"client","server","both"}[i]),"scope "+i);ok(ui.cards.size()==(i==2?2:1),"scope cards");}
   ui.busy=true;mode.invoke(ui,0);ok(target.invoke(ui).equals("both"),"no scope change during operation");ui.busy=false;
   for(int page:new int[]{0,1,2,3,4,5,6,7}){
    ui.go(page);if(page==2)ui.runHealth();ui.setSize(1440,918);BufferedImage image=new BufferedImage(1440,918,BufferedImage.TYPE_INT_RGB);
    var g=image.createGraphics();ui.paint(g);g.dispose();ImageIO.write(image,"png",Path.of(args[1],"page-"+page+".png").toFile());
    ok(ui.hits.size()>=6,"navigation at "+page);
   }
   System.out.println("LAUNCHER RENDER PASS");
  }
 }
}
