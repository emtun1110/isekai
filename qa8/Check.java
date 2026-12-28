import java.nio.file.*;
import java.net.*;
import com.sun.net.httpserver.*;
import java.util.concurrent.atomic.*;
public class Check{
 public static void main(String[] args)throws Exception{
 var srv=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
 var p=Files.createTempFile("test",".zip");
 Files.writeString(p,"abcdef"); String h=Update.hash(p);
 var count=new AtomicInteger();
 srv.createContext("/",x->{
  String key=x.getRequestURI().getPath();
  int i=count.incrementAndGet();
  boolean partial=key.startsWith("/range");
  String body=partial?"def":key.equals("/bad")||key.equals("/retry")&&i==1?"xxxxxx":"abcdef";
  if(partial)x.getResponseHeaders().set("Content-Range",key.equals("/range")?"bytes 3-5/6":"bytes 2-4/6");
  if(partial&&!"bytes=3-".equals(x.getRequestHeaders().getFirst("Range")))throw new AssertionError();
  x.sendResponseHeaders(partial?206:200,body.length());
  try(var out=x.getResponseBody()){out.write(body.getBytes());}
 });
 srv.start();
 try{
 for(String k:new String[]{"range","full","rangeInvalid","retry","bad"}){
  Files.writeString(p,k.startsWith("range")||k.equals("full")?"abc":"");count.set(0);
  String url="http://127.0.0.1:"+srv.getAddress().getPort()+"/"+k;
  boolean invalid=k.equals("rangeInvalid")||k.equals("bad");
  try{if(k.equals("rangeInvalid"))Update.download(url,p);else Update.verified(url,p,h);if(invalid)throw new AssertionError();}
  catch(java.io.IOException e){if(!invalid)throw e;}
  if(!Files.readString(p).equals(invalid?"":"abcdef")||count.get()!=(k.equals("bad")?3:k.equals("retry")?2:1))throw new AssertionError(k);
  System.out.println("PASS "+k);
 }
 for(String side:new String[]{"both","client","server"})if(!Update.launcherVersion(Path.of("out/CAP-NHAT-"+side.toUpperCase()+".bat"),side).equals(Update.number("8.0")))throw new AssertionError();
 }finally{srv.stop(0);Files.delete(p);}
 }}
