package vn.isekai;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.net.ssl.*;

/** Personal transport: TLS 1.3, pinned certificate and separate player proof.
 * No Minecraft authentication is altered. All Minecraft traffic is tunneled. */
public final class PrivateTunnel {
 private PrivateTunnel(){}
 static final int MAGIC=0x49534b31, AUTH_MS=10000, LIMIT=16;
 public static String pin(java.security.cert.Certificate cert)throws GeneralSecurityException{
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded()));
 }
 public static SSLContext serverContext(KeyStore store,char[] password)throws GeneralSecurityException{
  KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
  km.init(store,password);SSLContext c=SSLContext.getInstance("TLS");c.init(km.getKeyManagers(),null,new SecureRandom());return c;
 }
 static SSLContext clientContext(String fingerprint)throws GeneralSecurityException{
  if(fingerprint==null||!fingerprint.matches("[0-9a-f]{64}"))throw new GeneralSecurityException("Invalid cert pin");
  X509TrustManager tm=new X509TrustManager(){
   public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}
   public void checkClientTrusted(X509Certificate[] chain,String type)throws CertificateException{throw new CertificateException("Not client auth");}
   public void checkServerTrusted(X509Certificate[] chain,String type)throws CertificateException{
    if(chain==null||chain.length==0)throw new CertificateException("Missing host certificate");
    chain[0].checkValidity();
    try{if(!MessageDigest.isEqual(HexFormat.of().parseHex(fingerprint),HexFormat.of().parseHex(pin(chain[0]))))throw new CertificateException("Host certificate mismatch");}
    catch(GeneralSecurityException|IllegalArgumentException e){throw new CertificateException("Host certificate verification failed",e);}
   }
  };
  SSLContext c=SSLContext.getInstance("TLS");c.init(null,new TrustManager[]{tm},new SecureRandom());return c;
 }
 static void close(Socket socket){if(socket!=null)try{socket.close();}catch(IOException ignored){}}
 static Thread daemon(Runnable job,String name){Thread t=new Thread(job,name);t.setDaemon(true);t.start();return t;}
 static void tune(Socket s)throws SocketException{s.setTcpNoDelay(true);s.setSoTimeout(AUTH_MS);}
 static void connect(Socket s,InetSocketAddress dst)throws IOException{s.connect(dst.isUnresolved()?new InetSocketAddress(dst.getHostString(),dst.getPort()):dst,AUTH_MS);tune(s);}
 static void copy(Socket from,Socket to){
  try{from.getInputStream().transferTo(to.getOutputStream());}catch(IOException ignored){}
  finally{close(from);close(to);}
 }
 static void bridge(Socket a,Socket b){
  try{a.setSoTimeout(0);b.setSoTimeout(0);daemon(()->copy(b,a),"isekai-private-downlink");copy(a,b);}
  catch(IOException e){close(a);close(b);}
 }
 abstract static class Endpoint implements AutoCloseable {
  final Set<Socket> sockets=ConcurrentHashMap.newKeySet();final AtomicInteger active=new AtomicInteger();
  volatile boolean closed; volatile ServerSocket listener;
  final ScheduledExecutorService deadlines=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"isekai-private-timeouts");t.setDaemon(true);return t;});
  ScheduledFuture<?> deadline(Socket... sockets){return deadlines.schedule(()->{for(Socket s:sockets)PrivateTunnel.close(s);},AUTH_MS*2L,TimeUnit.MILLISECONDS);}
  synchronized InetSocketAddress listen(ServerSocket server,InetSocketAddress bind)throws IOException{
   if(listener!=null||closed){server.close();throw new IOException("Already started or closed");}
   try{server.setReuseAddress(true);server.bind(bind,16);listener=server;}
   catch(IOException e){server.close();throw e;}
   daemon(()->{
    while(!closed){
     Socket s;try{s=server.accept();}catch(IOException e){break;}
     try{s.setReuseAddress(true);}catch(IOException e){PrivateTunnel.close(s);continue;}
     if(closed){PrivateTunnel.close(s);break;}
     if(active.incrementAndGet()>LIMIT){active.decrementAndGet();PrivateTunnel.close(s);continue;}
     add(s);daemon(()->{try{handle(s);}catch(IOException|GeneralSecurityException|RuntimeException ignored){}
       finally{drop(s);active.decrementAndGet();}},"isekai-private-connection");
    }
   },"isekai-private-listener");
   return (InetSocketAddress)server.getLocalSocketAddress();
  }
  abstract void handle(Socket incoming)throws IOException,GeneralSecurityException;
  void add(Socket s){sockets.add(s);if(closed)PrivateTunnel.close(s);}
  void drop(Socket s){sockets.remove(s);PrivateTunnel.close(s);}
  public synchronized void close(){closed=true;deadlines.shutdownNow();if(listener!=null)try{listener.close();}catch(IOException ignored){}for(Socket s:sockets)PrivateTunnel.close(s);sockets.clear();}
 }
 public static final class Gateway extends Endpoint {
  private final SSLContext tls;private final InetSocketAddress bind,backend;private final String id;private final Map<String,byte[]> keys;
  record Session(String name,Socket socket){}
  private final Map<InetSocketAddress,Session> verified=new ConcurrentHashMap<>();
  public Gateway(SSLContext tls,InetSocketAddress bind,InetSocketAddress backend,String id,Map<String,byte[]> keys){
   if(!OfflineAccess.serverId(id)||backend.getAddress()==null||!backend.getAddress().isLoopbackAddress()||backend.getPort()<1||keys.isEmpty()||keys.size()>64)
    throw new IllegalArgumentException("Invalid gateway configuration");
   var copy=new HashMap<String,byte[]>();
   var unique=new HashSet<String>();
   keys.forEach((name,key)->{if(!OfflineAccess.name(name)||key==null||key.length!=32||!unique.add(HexFormat.of().formatHex(key)))throw new IllegalArgumentException("Invalid player credentials");copy.put(name,key.clone());});
   this.tls=tls;this.bind=bind;this.backend=backend;this.id=id;this.keys=Map.copyOf(copy);
  }
  public InetSocketAddress start()throws IOException{
   SSLServerSocket s=(SSLServerSocket)tls.getServerSocketFactory().createServerSocket();
   s.setEnabledProtocols(new String[]{"TLSv1.3"});s.setNeedClientAuth(false);
   return listen(s,bind);
  }
  public boolean authorized(SocketAddress peer,String name,UUID uuid){
   if(closed||!(peer instanceof InetSocketAddress a)||a.getAddress()==null||!a.getAddress().isLoopbackAddress()||!OfflineAccess.name(name)||!OfflineAccess.offlineUuid(name).equals(uuid))return false;
   Session session=verified.get(a);return session!=null&&!session.socket().isClosed()&&name.equals(session.name());
  }
  @Override void handle(Socket incoming)throws IOException,GeneralSecurityException{
   SSLSocket client=(SSLSocket)incoming;var deadline=deadline(client);
   try{tune(client);client.startHandshake();
   var in=new DataInputStream(client.getInputStream());var out=new DataOutputStream(client.getOutputStream());
   byte[] nonce=OfflineAccess.random();out.writeInt(MAGIC);out.writeUTF(id);out.write(nonce);out.flush();
   String name=in.readUTF();byte[] proof=in.readNBytes(32);byte[] key=keys.get(name);
   if(!OfflineAccess.name(name)||key==null||!OfflineAccess.verify(key,id,name,OfflineAccess.offlineUuid(name),nonce,proof)){out.writeBoolean(false);out.flush();return;}
   Socket game=new Socket();add(game);InetSocketAddress peer=null;Session session=new Session(name,game);
   try{
    // The backend is never exposed; binding to 127.0.0.1 makes the identity
    // map refer to a concrete live local TCP connection, not a claimed IP.
    game.bind(new InetSocketAddress(backend.getAddress(),0));connect(game,backend);peer=(InetSocketAddress)game.getLocalSocketAddress();
    if(verified.putIfAbsent(peer,session)!=null)throw new IOException("Duplicate backend peer");
    out.writeBoolean(true);out.flush();deadline.cancel(false);bridge(client,game);
   }finally{if(peer!=null)verified.remove(peer,session);drop(game);}
   }finally{deadline.cancel(false);}
  }
  @Override public synchronized void close(){super.close();verified.clear();}
 }
 public static final class Bridge extends Endpoint {
  private final InetSocketAddress bind,target;private final String id,name;private final byte[] key;private final SSLContext tls;
  public Bridge(InetSocketAddress bind,InetSocketAddress target,String id,String name,byte[] key,String fingerprint)throws GeneralSecurityException{
   if(bind.getAddress()==null||!bind.getAddress().isLoopbackAddress()||!OfflineAccess.serverId(id)||!OfflineAccess.name(name)||key==null||key.length!=32||target.getPort()<1)
    throw new IllegalArgumentException("Invalid client invitation");
   this.bind=bind;this.target=target;this.id=id;this.name=name;this.key=key.clone();this.tls=clientContext(fingerprint);
  }
  public InetSocketAddress start()throws IOException{return listen(new ServerSocket(),bind);}
  @Override void handle(Socket local)throws IOException,GeneralSecurityException{
   if(!local.getInetAddress().isLoopbackAddress())return;
   SSLSocket remote=(SSLSocket)tls.getSocketFactory().createSocket();add(remote);
   var deadline=deadline(local,remote);
   try{
    remote.setEnabledProtocols(new String[]{"TLSv1.3"});connect(remote,target);remote.startHandshake();
    var in=new DataInputStream(remote.getInputStream());var out=new DataOutputStream(remote.getOutputStream());
    if(in.readInt()!=MAGIC||!id.equals(in.readUTF()))return;
    byte[] nonce=in.readNBytes(32);if(nonce.length!=32)return;
    out.writeUTF(name);out.write(OfflineAccess.proof(key,id,name,OfflineAccess.offlineUuid(name),nonce));out.flush();
    if(!in.readBoolean())return;
    deadline.cancel(false);bridge(local,remote);
   }finally{deadline.cancel(false);drop(remote);}
  }
 }
}
