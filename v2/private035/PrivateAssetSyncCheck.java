import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
public class PrivateAssetSyncCheck {
 static void yes(boolean value,String msg){if(!value)throw new AssertionError(msg);}
 static void zip(Path path,Map<String,String> files)throws Exception{try(var z=new ZipOutputStream(Files.newOutputStream(path))){for(var e:files.entrySet()){z.putNextEntry(new ZipEntry(e.getKey()));z.write(e.getValue().getBytes(StandardCharsets.UTF_8));z.closeEntry();}}}
 public static void main(String[] args)throws Exception{
  Path w=Files.createTempDirectory("privatesync"),root=w.resolve("host"),server=Files.createDirectories(root.resolve("Server"));
  Files.createDirectories(server.resolve("mods"));Files.writeString(server.resolve("mods/Isekai-0.3.35.jar"),"fixture");Files.writeString(server.resolve("mods/ysm-2.6.5-forge+mc1.20.1-release.jar"),"fixture");
  Path props=server.resolve("server.properties");Files.writeString(props,"online-mode=true\nwhite-list=false\n");
  Path pack=w.resolve("data.zip");
  zip(pack,Map.of("models/A.ysm","A-model","models/B/ysm.json","B-model","catalog.json","[]","NOTICE.txt","fixture"));
  Map<String,String> ids=new LinkedHashMap<>();ids.put("C005","A.ysm");ids.put("C033","B");ids.put("builtin","wine_fox/05_magical");
  String digest=Update.hash(pack);
  yes(!PrivateAssetSync.privateServer(root),"public-mode denied");
  String raw="server-ip=\r\nonline-mode=true\r\nwhite-list=false\r\nview-distance=8\r\n";
  yes(PrivateAssetSync.whitelistOn(raw).equals(raw.replace("white-list=false","white-list=true")),"targeted whitelist change only");
  boolean fail=false;try{PrivateAssetSync.install(root,pack,digest,ids);}catch(Exception e){fail=true;}yes(fail&&!Files.exists(server.resolve("config")),"no model on public server");
  Files.writeString(props,"online-mode=true\nwhite-list=true\n");
  yes(PrivateAssetSync.privateServer(root),"private-mode detected");
  yes(PrivateAssetSync.install(root,pack,digest,ids)==2,"two files imported");
  Path auth=server.resolve("config/yes_steve_model/auth"),policy=server.resolve("config/isekai-cosmetics-private.tsv");
  yes(Files.readString(auth.resolve("A.ysm")).equals("A-model")&&Files.readString(auth.resolve("B/ysm.json")).equals("B-model"),"actual original bytes");
  String before=Files.readString(policy);yes(before.contains("C005\tA.ysm")&&before.contains("C033\tB")&&before.contains("builtin\twine_fox/05_magical"),"exact mapping including native built-in");
  yes(PrivateAssetSync.install(root,pack,digest,ids)==0&&Files.readString(policy).equals(before),"idempotent");
  fail=false;try{PrivateAssetSync.install(root,pack,"0".repeat(64),ids);}catch(Exception e){fail=true;}yes(fail,"bad digest");
  Files.writeString(auth.resolve("A.ysm"),"private existing");fail=false;try{PrivateAssetSync.install(root,pack,digest,ids);}catch(Exception e){fail=true;}yes(fail&&Files.readString(auth.resolve("A.ysm")).equals("private existing")&&Files.readString(policy).equals(before),"no overwrite");
  Path bad=w.resolve("bad.zip");zip(bad,Map.of("models/A.ysm","A-model","models/B/../../escaped","evil"));
  fail=false;try{PrivateAssetSync.install(root,bad,Update.hash(bad),ids);}catch(Exception e){fail=true;}yes(fail&&!Files.exists(root.resolve("escaped")),"unsafe path rejected");
  yes(PrivateAssetSync.catalog().size()==58,"full pinned selection");
  System.out.println("PRIVATE SYNC CHECK PASS");
 }
}
