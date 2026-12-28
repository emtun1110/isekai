package vn.isekai;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import java.security.*;
import java.security.cert.Certificate;

/** Strict local-only private access metadata. Never add these files to an archive or source tree. */
public final class PrivateAccessConfig{
 private PrivateAccessConfig(){}
 public static final String HEADER="ISEKAI-OFFLINE-TLS-v1";
 public static final Path HOST=Path.of("config","isekai-private-access","host.tsv"),
     KEYSTORE=Path.of("config","isekai-private-access","host.p12"),
     CLIENT=Path.of("config","isekai-private-access-client.txt");
 public static final int LOCAL_PORT=25567;
 static void require(boolean ok){if(!ok)throw new IllegalArgumentException("Invalid private access configuration");}
 static boolean hex(String s){return s!=null&&s.matches("[0-9a-f]{64}");}
 static boolean port(int p){return p>=1024&&p<=65535;}
 static boolean host(String h){return h!=null&&h.length()<=253&&h.matches("[A-Za-z0-9][A-Za-z0-9.-]*")&&!h.contains("..")&&!h.endsWith(".");}
 public record Host(String id,String address,int port,int backend,String password,String pin,Map<String,String> credentials){
  public Host{
   require(OfflineAccess.serverId(id)&&host(address)&&PrivateAccessConfig.port(port)&&PrivateAccessConfig.port(backend)&&port!=backend&&hex(password)&&hex(pin)&&credentials!=null&&credentials.size()>0&&credentials.size()<=64);
   Set<String> names=new HashSet<>(),keys=new HashSet<>();
   credentials.forEach((name,key)->require(OfflineAccess.name(name)&&hex(key)&&names.add(name.toLowerCase(Locale.ROOT))&&keys.add(key)));
   credentials=Map.copyOf(credentials);
  }
  public String encode(){
   var b=new StringBuilder(HEADER+"\t"+id+"\t"+address+"\t"+port+"\t"+backend+"\t"+password+"\t"+pin+"\n");
   new TreeMap<>(credentials).forEach((n,k)->b.append(n).append('\t').append(k).append('\n'));return b.toString();
  }
  public Invite invite(String name){String key=credentials.get(name);require(key!=null);return new Invite(id,address,port,name,key,pin);}
  public Map<String,byte[]> keys(){var m=new HashMap<String,byte[]>();credentials.forEach((n,k)->m.put(n,HexFormat.of().parseHex(k)));return m;}
  @Override public String toString(){return "PrivateHost[configured,"+credentials.size()+" players]";}
 }
 public record Invite(String id,String address,int port,String name,String secret,String pin){
  public Invite{require(OfflineAccess.serverId(id)&&host(address)&&PrivateAccessConfig.port(port)&&OfflineAccess.name(name)&&hex(secret)&&hex(pin));}
  public byte[] key(){return HexFormat.of().parseHex(secret);}
  public String encode(){return "ISEKAI1."+Base64.getUrlEncoder().withoutPadding().encodeToString((id+"\t"+address+"\t"+port+"\t"+name+"\t"+secret+"\t"+pin).getBytes(StandardCharsets.US_ASCII));}
  @Override public String toString(){return "PrivateInvite[configured]";}
 }
 public static Host parseHost(String text){
  require(text!=null&&text.length()<=16000);
  String[] lines=text.strip().split("\\r?\\n",-1);require(lines.length>=2&&lines.length<=65);
  String[] h=lines[0].split("\\t",-1);require(h.length==7&&HEADER.equals(h[0]));
  var keys=new HashMap<String,String>();for(int i=1;i<lines.length;i++){var row=lines[i].split("\\t",-1);require(row.length==2&&keys.putIfAbsent(row[0],row[1])==null);}
  return new Host(h[1],h[2],Integer.parseInt(h[3]),Integer.parseInt(h[4]),h[5],h[6],keys);
 }
 public static Invite parseInvite(String text){
  require(text!=null&&text.length()<=1000&&text.strip().startsWith("ISEKAI1."));
  var fields=new String(Base64.getUrlDecoder().decode(text.strip().substring(8)),StandardCharsets.US_ASCII).split("\\t",-1);
  require(fields.length==6);return new Invite(fields[0],fields[1],Integer.parseInt(fields[2]),fields[3],fields[4],fields[5]);
 }
 public static Host loadHost(Path root)throws IOException{
  var p=root.resolve(HOST);if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>16000)throw new IOException("Invalid private host config");
  return parseHost(Files.readString(p,StandardCharsets.UTF_8));
 }
 public static Invite loadInvite(Path root)throws IOException{
  var p=root.resolve(CLIENT);if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>1000)throw new IOException("Invalid private invite");
  return parseInvite(Files.readString(p,StandardCharsets.UTF_8));
 }
 public static KeyStore loadStore(Path root,Host h)throws IOException,GeneralSecurityException{
  var p=root.resolve(KEYSTORE);if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>65536)throw new IOException("Invalid private keystore");
  var store=KeyStore.getInstance("PKCS12");try(var in=Files.newInputStream(p)){store.load(in,h.password().toCharArray());}
  Certificate cert=store.getCertificate("isekai");if(cert==null||!store.isKeyEntry("isekai")||!h.pin().equals(PrivateTunnel.pin(cert)))throw new GeneralSecurityException("Host certificate mismatch");
  return store;
 }
 public static boolean ready(Path root,Properties p){
  try{
   if(!"false".equalsIgnoreCase(p.getProperty("online-mode","true"))||!"true".equalsIgnoreCase(p.getProperty("white-list","false"))||!"true".equalsIgnoreCase(p.getProperty("enforce-whitelist","false"))||!"127.0.0.1".equals(p.getProperty("server-ip")))return false;
   Host h=loadHost(root);if(!Integer.toString(h.backend()).equals(p.getProperty("server-port")))return false;
   loadStore(root,h);return true;
  }catch(IOException|GeneralSecurityException|RuntimeException ex){return false;}
 }
}
