import java.io.*;
import java.nio.file.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;
import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardCopyOption.*;
import static java.nio.file.StandardOpenOption.*;

final class Care {
 static final String BUILD="1.0.2 · 056";
 // Only ID digests and per-model tree digests. No private assets or filenames.
 static final String[] catalog="""
8d436bd65f9e592e904f7a35dfb42185eec02082e0996ae61c8c374c4658692089b03bd0dd8d2014d56a8d4298c3bc4ea09ed40f48fbb35269b22f76f53641f8
23cb2e57402c767e2d1d13af901e485e61b1914af43fd4a35123cc2772f2f9be408eb559e1dc8734e1a24b788469281cd35cd5e8edb0d037eb1d49641015e523
d19c02d44f5d8746b92c6b5d8b83ce05fd4c7c4fbc483c15999ccf8993d2911f4d36e7378c15c2eb3a3f51ccb03a980c16490c7d0f2e2b0ea55c1fd145658ebd
9a083da7aed9fd9832b55cc465fc3211ee6f7de670457641ef8831702373603d9230638ce1524177384ec32d320b2a138396f7ba514ae4148faa2e0c88df5d8c
246f910029269dc01df0f6bb639967d660934f7aa55cc8162f2edc03acd543d9f41fa15cad86c5c9f34b059bdc4e3ac216c27543590c4e0eb70d69aeb344bcfe
258e12acf34c22c2b2b158c41023bac883e0d991c0724c6450f4bf3bffea0f43dc626a4651caa80f226f3d07a01d07ba32dbf352c7135a070913fafa1e9787df
87a688fa8755a5f908fa8feb623712de430a33c92392b7b87a5fde4dedb3793405e75243aada804e8d934dd656b81b90d404d8c6de6c29906641e03faa9a98bf
3f505a6a1bd3b80b79657e853ed23415b9946e6f13a138272873b4b6ce26f322cb286d6ff80d0a4c4cda4472d4c4fdb27d3b38be5d60e63f0eae6decb88746c2
d27c98d31cf8c7b02caef3330cad624de3ebca0c09746da0fd802f2fbb5298bdfaa196413294b1f68b88b12592441143c692c5ce1fd0d6bebf76f815cfca7a1e
c2ada7d46d6c7ebb91e944398d365b14f8266e3f49294ddbac699b71f333892179ef296ae6978814880749c7ea440850c37d8fdc836903206e4133ecea8ab796
5f7f23b69f653814ac76e9878c1ff7afff72b0128ccd2c6a729dfdcd980a1be1aa1b9949c52af84d8ab82c44aef6f69bbb2a6ad4e9977aa7413bd466429a0167
a7c48a71d17a011d63d1343939e831b5f2a0a152233d6fb69324a6dd7f05e656cc8e960fbb727817eb5a47a3593b20fdceb11d87ccd48bf1f06c17290597ba44
5bcd36aeb91e7ec47afca4814a8418e1592c2f97457ba74cb94cd4b0f05fd79aab764e28e626df6fc41c0db2f1dbfdd9be795335970ec7dde5e51994e6dd4a54
e7afa287bf0d2622b733cca785db53e409eb39dfcd54d7bb3660df24de4c575bceeb3e8315c9956a208132930921cea14e061aec0c99618049f0061644ca262d
c169bfa2f379d79ea8ade08900c27e45cc78e4353d16891aa8cb9b25e0db34d9dc13a2d0fd6707fd0a3a740d876817fe45db0b0dad318d3bc449829ed1b6e3ba
ecf5a962f418ef63fc51933282afbdd043b1a085f9edae0d71614b89ba2e55c0a0a6a0b4c1629b8f0fffecfcf6809eae4e7d45517eeec328544c0973ffefd4d7
218490d20c993c35fb56dfda6f2893ff420b9b55aba5b69c6122bf417a162595aef2133fe57c6ae6c2080c3f6bb31e8708788bbf1be8a172456dcbd0f9193519
6dc317d0127d8544d5b1ee4cb62f25f09176441d91440292f9af3c193450940d6aaa49f6160bb564aa917effafa2e861e47a0feba6e091d8b7f815028b89e0fa
f6050e3e1fd966a02bb091c5303f24f3137edd5676ae134650706c52e56c4be207ba27949988b4be1776eb71f3ccbac799162adb87814b88249702bb34cb7dfa
6024443e8184949050200fed34efa28b2fb3c36a824626e86425ee1a3cb13e97b410817eb8220aef72501002d6dd2dfe68a205440b608f1c59eaab6020f425fc
ee20a32bc3e404d27807162b847c1a76b21f4166a40726dfa89f8fc84f5715669be105321d3707b3377202afd4a101538767c677d64947b5bfbd2938e7a44f24
becee0f436963399a9a265fbdac22807028fe271da7da6b8e5bf7f32b90e8fbd3c2e2d588525e65f0ea9d429bf4f1ec8efd353215a3fafc7b0aba0f6611ab03f
6acc0c75a124afc31f68b8622f5d9cf3870286c741b1e1457594ed405242210db702ca9eea5c3add5c65184efc0e6411ee31d7f5315801d1065e40dd06d2966d
3a2ec81b82bebafe4081e2a5a53fb76af82d8f6d58013cb001875732414fc4c90b4db1c30d2bc7642ae549c4d9e5691d1be620e02d1df198e16fbc07b8461c8f
1f63565174506b5e3f7e9140a4047bb241cae9ff0387231aa1bc2e39068f6b7c7c6fae0bc10a9acef6e246d869c0d69627354dd1a91256f00e34f727fbfee309
09b0776c06d4288dc27f14544ab62b29d50b95c9b5c4ab9bc908e6aa7fddeac9d345a7ef0d62ae5dccc24ec4ee3de9e08303ed01e077e2b4e383cac910c14f3a
78e465543ee15d8e57bf64a28b4f86cc37c621b31f0ea121e9ea9ee6cb82b9d7451d00bcc8dc9c0bb553d3a748b84f0163761a790601a0319befbe2c8c6cb021
0d916c6bbcc611540fba2a2aab1ea268f1c88bddedbf6f77486da2f5bfff02aa7a5f4c6bbf1ed72b70a787b6494509faabb2ff915f36eb2acc200b092332693b
172b4c1d23bd822437010a5fb1c2983dbdff15c45c83d95584a608e8e2c6e365b2b01a592b1edcd679f93e0f26f3b18847850fedc46b348a54dd1ab1270452a5
6035f9015aef4f2f79af96273d600b6fa9937d0e3875a2136d58117b6785aeda00cefd83fbbf3a07c1624329a25f1f48851e2997b759bb73d10939915a3a26d2
e3b5ca3520171ab63289669b855da6eaf86f58bfac1762db6cf1e74e3a20501358c6b3ca125c3ff56d2e538a1a85fa12e421215085f01c1be321efd634d15dad
39b004f9165c2a101bb30403c74f4331508967bad11c8ee3d9877f34d6b06ee16a7a052009ba9f745bb85cbe77667797fa89dc0e5df2722dd3d69481d21a1bf8
7f2c5460980e37f8109945253a797cc6ddff531f65499a832b3f586cd6acd5c585bb40192d125b4c7c4707cc54299d15c5d51496c059ef7f853b1dcf597ee9ab
6542498b0c59771a0217e6a6bf75194ab0b66767c509cc8fc953f0aab88828ce2828290366cda1bc82bd0548175922a7a73347f52a3b87177b4676e586c87333
3aa1c26b4861a8bacef8dded709d086165329a38e5250ec427a8c718a4789be5ed9d9866ecf64107b32af4f7246b09e4b2150467f13c95a007639cf9a360ede2
0fa3060757aa906491ba6c7300aa12e5552524687d3bf0c0b316797e81c5b780f4b2aff1bd3d8a923cf2ee5e589173b40e8aa9e0e5196e30a6e6e1469b9d132c
862afec13e3a16bdbed02daa1464fb14e4654cd41ead27cdb1590a8a45cb4c899543c6ad6f32b5580c99d0dc36684418219c6b53ab886f34da8f50e9475c4f6b
2119944a3131173859ca7d42c5f6b0a8b40a8ac74334617e1737954fb72d4baae574531e716c7ba2d98ee05d19ed629959f5ff08eece2ed613afb60eb4caceb1
ad2dd31dcef64afa303866f3011b816bd1c2b837cab5e6d13cb1f3fab4f600eb93a0bcc0a78a3660c7a2dbf7a65428f11a3a1eb55dfa51f966f618895ea28460
288c937d4059a2861e206b93afed8bff9522e1178b8806926ac47b0672c82d5f3a0f2c3a6a3f62e46c5fc202b0bee791ee4e9cf157bd89eb8d1ab1f0fdca9b69
4d7889a2002390ca2422fa79f2c2895bb890bc1d50a3a1ffa438348094b807dfb7d41a18d84e2b9b7a2f19ec9aa9ad91468f2d2d3f9626cd8dd21a1467d934bb
45aa989aaecc8725d5b14df9c474b0d039ad471f8c2bd2b74c2861d1d06d8b4610c6589e6bfd27710334622e2af61cd287d6d2f53aaf30df47acee9c62fe362b
b1b2b72192b8fe96d86ec269c2a127448b35979866710a55debcb23f5cd0dc2a9415fe71c79fba2081fe7aed4d6c210ece15a95b82205cc8a16146bc97fc1a5e
3a84e00c78c4497a6fc734b8340299c6bb35c2a50af9fd5ffca16126f758886c80a67f0b626bf771cb5548f0227dc1655272ed0204e96dde747185bdbd579822
007e6fad41fbe0bf2f5834facb4d01fb531843cfd565ac1605fd488425f5538d20f0eff270425fddd5d9cd204c971e39392accd49977c8ac10edccf4690991c0
df869926e149968d89a0eecd5f2d98c036a4ca50d57f647e6f4a9de0696550995155f01217e0380a1b4fb38abca4de0c25b8203b96a32eb097df342e99b2cdca
569d325e6316e55185cc38e7de74124cb13f2e99bbffe34221e26f718557b1d69b2398abfa8643e96fdb9d7c0b9c235b088f92805de34686b31c4286e432b6be
562024393d0b88f07888268bfde99b97878a758b5498280d30773b9c819abb5df9f19503ecb055211f1ecb70c235b0734e3bd6a6f227730eedf906f726291b17
e1c50c55e3b164ff26fdc6d6f87805cb5b5b25d098aa5cf6187261e282cc89a7c0780a2034526e561f6fe5cc668f76aaddbb6f6652a82cf4839ff8731866ef03
6430869e093312f8dcb9f9d4f0b48b998237e93c8104a5c5ccf5df0967a5fe30822b2c921365d3ab768ba39a138b02b01a079bd91b1b1310a0672e637d02d96f
bb20fcd35ed8f403a232d93bb8287ba42efb74e6e17e1e38f333ced550f7e72ffe599ed940949bf2fd4d84b956736cf0aa3dc431fa93fb147814b00928f5481e
73bf7a24b31e6c4b3de689e91c573e31f4cfaa9ccd5503e46a096631705829b0eb917785dca62f0aba89c1943be036ddce550bd66ee2e7be62087a062498295e
0b3dc6b5f703da51a59a5e2f852be06806d1fba87140a35310fc4769c6ecd7051a1f032c6a7ca8a5988b12bd4ae15acddd184849258ff55383f3a4513a671e17
e78c7c548023c4c1a114c84b397569b76c58b665816ebfe43b278b34a12a87ec42ee724ac25c24ff2a0ce452e5d86c2ba0866f24776773c76b6f5b7dd262a566
6f1b38528ba990c264ab54ec81d8d86e4293bc36cb70d425b17b898aaa714ba6bc360b377f7199fd2eae9167b2a019f7be61d331270104924babe774e8e6dbcf
adbca92095e4408d3e14d55f1b42b9765dc06418b7bb93088e453f920d52be6c98096ff5641b939701bb844444b1ca5320e62b2703a50b972f944e2e61b50f92
25f7a33277e55cf5912c61fadd48950d57823cd362cc92ebe0560f397837a9092a5cb4e25aea8019591e5998b6dac76856e9ce1b96c0c4c74d112c77dfcce040
d5e7726a4c9bceaab4b134dc8e1cbfdd5ba9ef39ef154f078a9e6dd5d26fd7eee63b290b0b8ff40963e0bfb8c148ec5d123bd6f7e6d985d5af6035ea763a95cf
""".strip().split("\\R");
 static void ok(boolean value,String why)throws IOException{if(!value)throw new IOException(why);}
 static String sha(String s)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}
 static Path game(Path r,boolean server){return server?r.resolve("Server"):r;}
 static Path base(Path r){return r.resolve("ISEKAI-backups");}
 static void plain(Path f)throws IOException{ok(f.toRealPath().equals(f)&&!Files.isSymbolicLink(f),"Đường dẫn liên kết: "+f);}
 static void file(Path f)throws IOException{plain(f);ok(Files.isRegularFile(f,NOFOLLOW_LINKS),"Thiếu tệp: "+f);}
 static String rel(Path p){return p.toString().replace(File.separatorChar,'/');}
 static String tree(Path p)throws Exception{
  var parts=new ArrayList<String>();
  try(var w=Files.walk(p)){var it=w.iterator();while(it.hasNext()){
   var f=it.next();plain(f);if(Files.isDirectory(f,NOFOLLOW_LINKS))continue;
   file(f);parts.add(sha(rel(p.relativize(f)))+Update.hash(f));
  }}
  Collections.sort(parts);return sha(String.join("",parts));
 }
 record Models(int good,boolean local,String detail){
  String label(){return local?good+"/58":"Chưa có bộ riêng";}
 }
 static Models models(Path root,boolean server)throws Exception{
  var y=game(root,server).resolve("config/yes_steve_model");
  Map<String,Path> ids=new HashMap<>();boolean local=Files.exists(base(root).resolve("verified58"),NOFOLLOW_LINKS);
  for(String dir:List.of("auth","builtin/wine_fox")){
   var d=y.resolve(dir);if(Files.notExists(d,NOFOLLOW_LINKS))continue;
   plain(d);try(var list=Files.list(d)){for(Path p:list.toList())ids.put(sha(rel(y.relativize(p))),p);}
  }
  int good=0,i=0;StringBuilder report=new StringBuilder();
  for(String row:catalog){
   i++;Path p=ids.get(row.substring(0,64));
   if(p==null){report.append("Thiếu ID #").append(i).append('\n');continue;}
   if(p.startsWith(y.resolve("auth")))local=true;
   if(tree(p).equals(row.substring(64)))good++;
   else report.append("Sai SHA-256 #").append(i).append("  ").append(p.getFileName()).append('\n');
  }
  return new Models(good,local,report.toString());
 }
 static void protect(Path root,boolean server)throws Exception{
  Models m=models(root,server);
  ok(!m.local||m.good==58,"Bộ YSM "+m.label()+". Dừng để bảo vệ dữ liệu. Mở Kiểm tra để xem chi tiết.\n"+m.detail);
  if(m.good==58){Update.configDirectory(base(root));var p=base(root).resolve("verified58");if(Files.notExists(p,NOFOLLOW_LINKS))Files.writeString(p,"58",CREATE_NEW);}
 }
 static Path safe(Path dir,String name)throws IOException{
  ok(!name.isBlank()&&!name.contains(":")&&!name.contains("\u0000")&&!name.startsWith("/")&&!name.startsWith("\\"),"Tên không hợp lệ");
  Path p=Path.of(name.replace('\\','/'));
  ok(!p.isAbsolute()&&p.normalize().equals(p)&&!p.startsWith("..")&&dir.resolve(p).startsWith(dir)&&!p.toString().equals("."),"Sai đường dẫn");
  return dir.resolve(p);
 }
 static Path seal(Path p){return p.resolveSibling(p.getFileName()+".sha256sum");}
 static void sign(Path p)throws Exception{Files.writeString(seal(p),Update.hash(p),CREATE_NEW,SYNC);}
 static boolean verified(Path p)throws Exception{
  file(p);Path s=seal(p);if(Files.notExists(s,NOFOLLOW_LINKS))return false;
  file(s);ok(Files.size(s)==64&&Files.readString(s).equals(Update.hash(p)),"Sai SHA-256: "+p.getFileName());return true;
 }
 static boolean isModel(String n){return n.startsWith("config/yes_steve_model/")||n.startsWith("config/isekai-previews/")||n.startsWith("config/isekai-motion/")||n.equals("config/isekai58-consent.txt");}
 static Map<Path,Path> inventory(Path root,boolean server,Path index)throws Exception{
  return inventory(root,server,index,new HashSet<>());
 }
 // One read-only scan only. Never carry verification across operations.
 static Map<Path,Path> inventory(Path root,boolean server,Path index,Set<Path> checked)throws Exception{
  Path b=base(root),g=game(root,server);plain(b);plain(g);
  ok(index.getParent().equals(b)&&index.getFileName().toString().startsWith(server?"server-":"client-"),"Sai bản sao");
  verified(index);Map<Path,Path> files=new LinkedHashMap<>();
  try(var in=Files.newBufferedReader(index)){String s;while((s=in.readLine())!=null){
   ok(s.length()>66&&s.substring(0,66).matches("[0-9a-f]{64}  "),"Bản kê bị lỗi");
   String h=s.substring(0,64);Path f=safe(g,s.substring(66));String n=rel(g.relativize(f));
   ok(n.startsWith("config/")||n.startsWith("resourcepacks/")||n.startsWith("defaultconfigs/")||Set.of("options.txt","optionsof.txt","servers.dat","server.properties","user_jvm_args.txt","giftcode.txt","treasure.txt").contains(n),"Ngoài phạm vi sao lưu");
   Path obj=b.resolve("objects").resolve(h);file(obj);
   ok(files.put(f,obj)==null&&(checked.contains(obj)||Update.hash(obj).equals(h)),"Bản sao hỏng: "+n);checked.add(obj);
  }}
  return files;
 }
 static long bytes(Path dir)throws IOException{
  if(Files.notExists(dir,NOFOLLOW_LINKS))return 0;
  long total=0;try(var walk=Files.walk(dir)){var it=walk.iterator();while(it.hasNext()){
   Path f=it.next();ok(!Files.isSymbolicLink(f),"Liên kết trong dữ liệu");if(Files.isRegularFile(f,NOFOLLOW_LINKS))total=Math.addExact(total,Files.size(f)+4096);
  }}return total;
 }
 static Path active(Path root)throws IOException{
  var g=root.resolve("Server");Properties p=new Properties();Path f=g.resolve("server.properties");
  if(!Files.notExists(f,NOFOLLOW_LINKS)){file(f);try(var r=Files.newBufferedReader(f)){p.load(r);}}
  String n=p.getProperty("level-name","world");ok(!n.contains("/")&&!n.contains("\\"),"Tên world không hợp lệ");return safe(g,n);
 }
 static long reserve(Path root,boolean server)throws IOException{
  long amount=1073741824L;Path g=game(root,server);
  for(String n:List.of("config","defaultconfigs","resourcepacks"))amount=Math.addExact(amount,bytes(g.resolve(n)));
  if(server)amount=Math.addExact(amount,bytes(active(root)));
  return amount;
 }
 static void archiveMarker(Path zip,boolean server,String name)throws Exception{
  Files.writeString(zip.resolveSibling(zip.getFileName()+".source"),(server?"server":"client")+"\n"+name,CREATE_NEW,SYNC);
  sign(zip);
 }
 static Path restoreWorld(Path r,boolean server,Path zip)throws Exception{
  Path g=game(r,server),dir=server?g:g.resolve("saves");
  ok(zip.getParent().equals(base(r).resolve("worlds"))&&verified(zip),"Chỉ phục hồi ZIP đã xác minh");
  Path metadata=zip.resolveSibling(zip.getFileName()+".source");file(metadata);
  ok(Files.readString(metadata).startsWith((server?"server":"client")+"\n"),"Sai loại world");
  Update.configDirectory(dir);
  Path temp=Files.createTempDirectory(dir,".isekai-restore-");
  try(var in=new ZipFile(zip.toFile())){
   long total=0;
   for(var e:Collections.list(in.entries())){ok(!e.isDirectory()&&e.getSize()>=0,"World không hợp lệ");total=Math.addExact(total,e.getSize()+4096);}
   Update.requireSpace(Files.getFileStore(dir).getUsableSpace(),Math.addExact(total,67108864),dir.toString());
   for(var e:Collections.list(in.entries())){
    Path f=safe(temp,e.getName());Files.createDirectories(f.getParent());
    var crc=new CRC32();try(var stream=new CheckedInputStream(in.getInputStream(e),crc)){
     ok(Files.copy(stream,f)==e.getSize()&&crc.getValue()==e.getCrc(),"World hỏng");}
   }
   file(temp.resolve("level.dat"));ok(verified(zip),"ZIP đã thay đổi");
   var out=dir.resolve("ISEKAI-Restored-"+System.currentTimeMillis());
   Files.move(temp,out,ATOMIC_MOVE);return out;
  }finally{if(Files.exists(temp,NOFOLLOW_LINKS))Update.clean(temp);}
 }
 static Path restoreFiles(Path r,boolean server,Path index,int kind,boolean trial)throws Exception{
  if(!trial)ok(verified(index),"Bản kê chưa xác minh. Chỉ có thể khôi phục thử.");
  var map=inventory(r,server,index);Path g=game(r,server);
  map.entrySet().removeIf(e->isModel(rel(g.relativize(e.getKey())))!=(kind==1));
  ok(!map.isEmpty(),"Bản sao không có nhóm tệp này");
  long reserve=67108864L;
  for(var e:map.entrySet()){
   reserve=Math.addExact(reserve,Files.size(e.getValue())+4096);
   if(!trial&&Files.isRegularFile(e.getKey(),NOFOLLOW_LINKS))reserve=Math.addExact(reserve,Math.multiplyExact(2L,Files.size(e.getKey())+4096));
  }
  Update.requireSpace(Files.getFileStore(base(r)).getUsableSpace(),reserve,r.toString());
  Path tmp=Files.createTempDirectory(base(r),"restore-");
  var done=new ArrayList<Path>();Path old=tmp.resolve("previous"),stage=tmp.resolve("checked");
  for(var entry:map.entrySet()){
   Path staged=stage.resolve(g.relativize(entry.getKey()));Files.createDirectories(staged.getParent());
   Files.copy(entry.getValue(),staged);ok(Update.hash(staged).equals(entry.getValue().getFileName().toString()),"Sai bản sao");
  }
  if(trial)return stage;
  if(kind==1&&(models(r,server).local()||models(stage,false).local()))ok(models(stage,false).good==58,"Bản sao không đủ bộ 58");
  ok(verified(index),"Bản kê đã thay đổi");
  new Update.Snapshot(r,server,"102");
  Update.idle(r,server);
  try{
   for(var entry:map.entrySet()){
    Path dest=entry.getKey(),rel=g.relativize(dest),before=old.resolve(rel);
    if(!dest.getParent().equals(g))Update.safeConfigParents(g,dest.getParent());
    if(!Files.notExists(dest,NOFOLLOW_LINKS)){
     file(dest);Files.createDirectories(before.getParent());Files.copy(dest,before);
     ok(Files.mismatch(dest,before)==-1,"Sao lưu trước phục hồi lỗi");
    }
    Files.move(stage.resolve(rel),dest,ATOMIC_MOVE,REPLACE_EXISTING);done.add(dest);
    ok(Update.hash(dest).equals(entry.getValue().getFileName().toString()),"Khôi phục lỗi");
   }
   if(kind==1)protect(r,server);
  }catch(Exception e){
   Collections.reverse(done);
   for(Path f:done)try{Path before=old.resolve(g.relativize(f));if(Files.exists(before))Files.move(before,f,ATOMIC_MOVE,REPLACE_EXISTING);else Files.delete(f);}catch(Exception x){e.addSuppressed(x);}
   throw e;
  }
  return g;
 }
}
