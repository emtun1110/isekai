package vn.isekai;
import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Stable generation identifier. Never derive this filename from mod version. Legacy ledger remains intact. */
final class PactGiftJournal {
 static final int MAX_SNAPSHOT=512*1024;
 static Path path(Path world){return world.resolve("isekai-giftcode-v3.log");}
 private record Key(String code,UUID player){}
 private final Path path;
 private final Map<String,Integer> totals=new HashMap<>();
 private final Set<Key> claimed=new HashSet<>();
 private final Map<Key,byte[]> pending=new LinkedHashMap<>();
 private long length;
 PactGiftJournal(Path path)throws IOException{
  this.path=path;if(Files.notExists(path))return;
  length=Files.size(path);
  try(var file=new RandomAccessFile(path.toFile(),"r")){
   if(length>0){file.seek(length-1);if(file.read()!=10)throw new IOException("Nhật ký Giftcode 3 chưa ghi xong");}
  }
  try(var in=Files.newBufferedReader(path)){for(String row;(row=in.readLine())!=null;){try{read(row);}catch(IllegalArgumentException e){throw new IOException("Nhật ký Giftcode 3 không hợp lệ",e);}}}
 }
 int total(String code){return totals.getOrDefault(code,0);}
 boolean claimed(String code,UUID p){return claimed.contains(new Key(code,p));}
 byte[] pending(String code,UUID p){var data=pending.get(new Key(code,p));return data==null?null:data.clone();}
 List<String> pending(UUID p){return pending.keySet().stream().filter(k->k.player.equals(p)).map(Key::code).toList();}
 List<String> history(UUID p){return claimed.stream().filter(k->k.player.equals(p)).map(Key::code).sorted().toList();}
 static void key(String code,UUID p){if(!code.matches("[A-Z0-9_-]{1,48}")||p==null)throw new IllegalArgumentException("code");}
 void reserve(String code,UUID p,byte[] snapshot)throws IOException{
  key(code,p);if(claimed(code,p)||snapshot==null||snapshot.length==0||snapshot.length>MAX_SNAPSHOT||total(code)==Integer.MAX_VALUE)throw new IllegalArgumentException("reservation");
  append("P "+code+" "+p+" "+(total(code)+1)+" "+Base64.getEncoder().encodeToString(snapshot));
 }
 void seal(String code,UUID p)throws IOException{
  key(code,p);if(!pending.containsKey(new Key(code,p)))throw new IllegalArgumentException("not pending");
  append("D "+code+" "+p);
 }
 private void read(String row){
  String[] f=row.split(" ",-1);if(f.length<3)throw new IllegalArgumentException("row");
  String code=f[1];UUID p=UUID.fromString(f[2]);key(code,p);var k=new Key(code,p);
  if(f[0].equals("D")&&f.length==3){if(pending.remove(k)==null)throw new IllegalArgumentException("seal");return;}
  if(!f[0].equals("P")||f.length!=5||claimed.contains(k)||total(code)==Integer.MAX_VALUE||Integer.parseInt(f[3])!=total(code)+1||f[4].length()>4*((MAX_SNAPSHOT+2)/3))throw new IllegalArgumentException("reservation");
  byte[] snap=Base64.getDecoder().decode(f[4]);if(snap.length==0||snap.length>MAX_SNAPSHOT)throw new IllegalArgumentException("snapshot");
  totals.put(code,total(code)+1);claimed.add(k);pending.put(k,snap);
 }
 private void append(String row)throws IOException{
  try(var out=FileChannel.open(path,StandardOpenOption.CREATE,StandardOpenOption.WRITE,StandardOpenOption.APPEND)){
   if(out.size()!=length)throw new IOException("Nhật ký Giftcode 3 đã thay đổi");
   var bytes=StandardCharsets.UTF_8.encode(row+"\n");while(bytes.hasRemaining())out.write(bytes);out.force(true);length=out.size();
  }
  read(row);
 }
}
