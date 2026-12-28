import java.nio.file.*;import java.util.*;import java.security.*;import java.util.HexFormat;
public class ApprovedModelSyncCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
  Path r=Files.createTempDirectory("approved-models"),s=r.resolve("Server");Files.createDirectories(s.resolve("world/playerdata"));Files.createDirectories(s.resolve("config"));
  Files.writeString(s.resolve("server.properties"),"online-mode=false\nserver-port=25565\nserver-ip=\n");Files.writeString(s.resolve("world/playerdata/player.dat"),"keep");
  byte[] bytes="fixture model".getBytes();String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
  String row="C005\tC005_CatDad.ysm\t"+bytes.length+"\t"+sha+"\thttps://example.invalid/model.ysm\thttps://example.invalid/permission";
  int[] requests={0};
  var catalog=Map.of("C005","C005_CatDad.ysm","C033","C033_Shirou.ysm");
  var d=ApprovedModelSync.parse(List.of(row),catalog,Set.of("C033"));
  var f=(ApprovedModelSync.Fetcher)(entry,target)->{requests[0]++;Files.write(target,bytes);};
  check(ApprovedModelSync.install(r,d,f)==1,"first");
  Path model=s.resolve("config/yes_steve_model/auth/C005_CatDad.ysm"),policy=s.resolve("config/isekai-cosmetics-authorized.tsv");
  check(Files.readAllBytes(model).length==bytes.length&&Files.readString(policy).contains("C005\tC005_CatDad.ysm\thttps://example.invalid/permission"),"model and policy");
  check(ApprovedModelSync.install(r,d,f)==0&&requests[0]==1,"already installed: no download");
  Files.delete(model);check(ApprovedModelSync.install(r,d,f)==1&&requests[0]==2,"restore missing");
  Files.writeString(model,"local edit");try{ApprovedModelSync.install(r,d,f);throw new AssertionError("must preserve conflicting local model");}catch(java.io.IOException expected){}
  check(Files.readString(model).equals("local edit")&&requests[0]==2,"conflict preserved");
  try{ApprovedModelSync.parse(List.of(row.replace("C005","C033").replace("CatDad","Shirou")),catalog,Set.of("C033"));throw new AssertionError("restricted accepted");}catch(java.io.IOException expected){}
  check(ApprovedModelSync.install(r,List.of(),f)==0,"empty manifest no work");
  Path backup=Files.createDirectories(r.resolve("ISEKAI-da-tat-rieng-fixture/Server/config/yes_steve_model/auth"));
  Files.write(backup.resolve("C005_CatDad.ysm"),bytes);
  Path candidate=r.resolve("restore.ysm");
  check(ApprovedModelSync.restoreLocal(r,d.get(0),candidate)&&Files.mismatch(candidate,backup.resolve("C005_CatDad.ysm"))==-1,"restore approved local file");
  check(Files.exists(backup.resolve("C005_CatDad.ysm")),"original backup stays");
  Files.delete(candidate);Files.writeString(backup.resolve("C005_CatDad.ysm"),"edited");
  check(!ApprovedModelSync.restoreLocal(r,d.get(0),candidate)&&Files.notExists(candidate),"wrong local hash rejected");
  Path cache=Files.createDirectories(r.resolve("ISEKAI-da-tat-rieng-fixture/ISEKAI-private-model-cache"));
  try(var zip=new java.util.zip.ZipOutputStream(Files.newOutputStream(cache.resolve(PrivateAssetSync.ASSET)))){
   zip.putNextEntry(new java.util.zip.ZipEntry("models/C005_CatDad.ysm"));zip.write(bytes);zip.closeEntry();
   zip.putNextEntry(new java.util.zip.ZipEntry("models/RESTRICTED.ysm"));zip.write(new byte[]{1,2,3});zip.closeEntry();
  }
  check(ApprovedModelSync.restoreLocal(r,d.get(0),candidate)&&Files.readAllBytes(candidate).length==bytes.length,"only approved archive member");
  check(Files.notExists(r.resolve("RESTRICTED.ysm")),"other archived models not restored");

  Files.delete(model);
  try{ApprovedModelSync.install(r,d,(entry,target)->Files.writeString(target,"wrong"));throw new AssertionError("bad hash accepted");}catch(java.io.IOException expected){}
  check(Files.notExists(model),"bad download never installed");
  Files.writeString(s.resolve("world/session.lock"),"");
  try(var channel=java.nio.channels.FileChannel.open(s.resolve("world/session.lock"),StandardOpenOption.WRITE);var lock=channel.lock()){
   try{ApprovedModelSync.install(r,d,f);throw new AssertionError("running server modified");}catch(java.nio.channels.OverlappingFileLockException|java.io.IOException expected){}
  }
  check(Files.notExists(model),"live world preserved");
  check(Files.readString(s.resolve("world/playerdata/player.dat")).equals("keep")&&Files.readString(s.resolve("server.properties")).contains("server-port=25565"),"unchanged server");
  System.out.println("APPROVED MODEL SYNC PASS");
 }
}

