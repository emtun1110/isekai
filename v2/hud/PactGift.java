package vn.isekai;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactGift {
 static final Path file=Path.of("giftcode.txt");
 static final Pattern part=Pattern.compile("([1-9][0-9]{0,8}) *(xu|vethuong|vecaocap)");
 static final Map<ServerPlayer,Long> times=new WeakHashMap<>();
 static final DateTimeFormatter date=DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm",Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
 static final ZoneId zone=ZoneId.of("Asia/Ho_Chi_Minh");
 record Reward(int[] amounts,int limit,int prior,Instant expiry){}
 static void init(Path path)throws IOException{
  try{
   Files.writeString(path,"# ISEKAI Giftcode 3.0 • UTF-8\n# CODE=500 xu,16 minecraft:diamond | luot=50\n",StandardOpenOption.CREATE_NEW);
  }catch(FileAlreadyExistsException ok){}
 }
 @SubscribeEvent public static void start(ServerStartingEvent e){
  cache=null;
  ledger=null;
  System.out.println("ISEKAI Giftcode 2.0 • "+file.toAbsolutePath());
  try{init(file);}catch(IOException ex){System.err.println("ISEKAI giftcode.txt "+ex);}
  try{journal(journalPath(e.getServer()));}catch(IOException ex){System.err.println("ISEKAI Giftcode "+ex);}
 }
 public static void register(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.m_82127_("giftreload").requires(src->src.m_6761_(3)).executes(c->{
   cache=null;
   try{
    var cfg=config(file);
    c.getSource().m_288197_(()->Component.m_237113_("Giftcode • "+cfg.rewards().size()+" mã, "+cfg.errors().size()+" lỗi"),false);
    return 1;
   }catch(IOException ex){System.err.println("Giftcode: "+ex);return 0;}
  }));
  e.getDispatcher().register(Commands.m_82127_("giftcode").executes(c->{
   c.getSource().m_81375_().m_213846_(Component.m_237113_("Nhập /giftcode MÃ"));
   return 1;
  }).then(Commands.m_82129_("ma",StringArgumentType.word()).executes(c->{
   ServerPlayer p=c.getSource().m_81375_();
   String code=StringArgumentType.getString(c,"ma");
   long now=System.nanoTime();
   String msg;
   if(times.containsKey(p)&&now-times.get(p)<1000000000L)msg="Chờ 1 giây rồi nhập lại.";
   else{
    times.put(p,now);
    try{msg=redeem(p,code,file,Instant.now());}catch(IOException|IllegalArgumentException|DateTimeException ex){msg="Không đọc được mã. Hãy báo quản trị viên kiểm tra giftcode.txt.";}
   }
   p.m_213846_(Component.m_237113_(msg));
   return msg.startsWith("Đã nhận ")?1:0;
  })));
 }
 record Stamp(Path path,java.nio.file.attribute.FileTime modified,long size,Object key){}
 record Config(Stamp stamp,Map<String,Reward> rewards,Map<String,Integer> errors){}
 static Config cache;
 static long loaded;
 static Stamp stamp(Path path)throws IOException{
  var a=Files.readAttributes(path,java.nio.file.attribute.BasicFileAttributes.class);
  return new Stamp(path,a.lastModifiedTime(),a.size(),a.fileKey());
 }
 static Config config(Path path)throws IOException{
  Stamp before=stamp(path);
  if(cache!=null&&System.nanoTime()-loaded<5000000000L&&before.equals(cache.stamp()))return cache;
  Map<String,Reward> rewards=new HashMap<>();
  Map<String,Integer> errors=new HashMap<>();
  try(var reader=Files.newBufferedReader(path)){
   int number=0;
   for(String line;(line=reader.readLine())!=null;){
    number++;
    line=line.replace("\uFEFF","").strip();
    if(line.isEmpty()||line.startsWith("#"))continue;
    int eq=line.indexOf('=');
    String name=(eq<0?line:line.substring(0,eq)).strip().toUpperCase(Locale.ROOT);
    try{
     if(eq<1||!name.matches("[A-Z0-9_-]{1,48}"))throw new IllegalArgumentException("tên mã hoặc dấu =");
     if(rewards.containsKey(name)||errors.containsKey(name))throw new IllegalArgumentException("trùng mã");
     rewards.put(name,parse(line.substring(eq+1)));
    }catch(IllegalArgumentException|DateTimeException bad){
     errors.put(name,number);
     rewards.remove(name);
     System.err.println("ISEKAI giftcode.txt dòng "+number+" sai "+(bad instanceof DateTimeException?"ngày giờ":bad.getMessage()));
    }
   }
  }
  if(!before.equals(stamp(path)))throw new IOException("giftcode.txt đang thay đổi");
  loaded=System.nanoTime();
  return cache=new Config(before,rewards,errors);
 }
 static Reward lookup(Path path,String code)throws IOException{
  Config c=config(path);
  if(c.errors().containsKey(code))throw new IllegalArgumentException("dòng "+c.errors().get(code));
  return c.rewards().get(code);
 }
 static Reward parse(String value){
    String[] fields=value.split("\\|",-1);
    int limit=0,prior=-1;
    Instant expiry=null;
    for(int n=1;n<fields.length;n++){
     String opt=fields[n].strip();
     if(limit==0&&opt.matches("luot=[1-9][0-9]{0,8}"))limit=Integer.parseInt(opt.substring(5));
     else if(prior<0&&opt.matches("dadung=(0|[1-9][0-9]{0,8})"))prior=Integer.parseInt(opt.substring(7));
     else if(expiry==null&&opt.startsWith("han=")){
      expiry=LocalDateTime.parse(opt.substring(4),date).atZone(zone).toInstant();
     }else throw new IllegalArgumentException("luot, dadung hoặc han");
    }
    int[] amounts=new int[3];

    for(String item:fields[0].split(",",-1)){
     Matcher m=part.matcher(item.strip().toLowerCase(Locale.ROOT));
     if(!m.matches())throw new IllegalArgumentException("phần thưởng");
     int i=switch(m.group(2)){case "xu"->0;case "vethuong"->1;default->2;};
     if(amounts[i]!=0)throw new IllegalArgumentException("trùng quà");
     amounts[i]=Integer.parseInt(m.group(1));
    }
    if(amounts[1]>1000000||amounts[2]>1000000)throw new IllegalArgumentException("vé vượt 1.000.000");
    return new Reward(amounts,limit,Math.max(0,prior),expiry);
 }
 // A reservation is durable before payout. Only a marker loaded from a
 // subsequent player save may seal it. Wallet and marker share one NBT file.
 record Pending(int total,int[] amounts){}
 static final class Ledger{
  final Path path;
  final Map<String,Integer> totals=new HashMap<>();
  final Set<String> claimed=new HashSet<>();
  final Map<String,Map<String,Pending>> pending=new HashMap<>();
  long length;
  Ledger(Path path)throws IOException{
   this.path=path;
   if(Files.notExists(path))return;
   length=Files.size(path);
   try(var check=new RandomAccessFile(path.toFile(),"r")){
    if(length>0){
     check.seek(length-1);
     if(check.read()!=10)throw new IOException("Nhật ký chưa ghi xong: "+path);
    }
   }
   try(var in=Files.newBufferedReader(path)){
    int n=0;
    for(String line;(line=in.readLine())!=null;){
     n++;
     try{read(line.split(" ",-1));}
     catch(IllegalArgumentException ex){throw new IOException("Nhật ký lỗi dòng "+n+" tại "+path);}
    }
   }
  }
  void read(String[] r){
   if((r.length!=3&&r.length!=4&&r.length!=7)||!r[0].matches("[A-Z0-9_-]{1,48}")||
      !UUID.fromString(r[1]).toString().equals(r[1])||!r[2].matches("[1-9][0-9]{0,9}"))throw new IllegalArgumentException();
   String code=r[0],id=r[1],key=code+" "+id;
   int total=Integer.parseInt(r[2]);
   if(r.length==4){
    Pending old=get(id,code);
    if(!r[3].equals("D")||old==null||old.total()!=total)throw new IllegalArgumentException();
    pending.get(id).remove(code);
    return;
   }
   if(!claimed.add(key)||total<=totals.getOrDefault(code,0))throw new IllegalArgumentException();
   if(r.length==7){
    if(!r[3].equals("P"))throw new IllegalArgumentException();
    int[] q=new int[3];
    for(int i=0;i<3;i++){
     if(!r[i+4].matches("0|[1-9][0-9]{0,8}"))throw new IllegalArgumentException();
     q[i]=Integer.parseInt(r[i+4]);
    }
    if(q[0]+q[1]+q[2]==0||q[1]>1000000||q[2]>1000000)throw new IllegalArgumentException();
    pending.computeIfAbsent(id,k->new LinkedHashMap<>()).put(code,new Pending(total,q));
   }
   totals.put(code,total);
  }
  Pending get(String id,String code){return pending.getOrDefault(id,Map.of()).get(code);}
  void append(String code,String id,int total,int[] q)throws IOException{
   String row=code+" "+id+" "+total+(q==null?" D":" P "+q[0]+" "+q[1]+" "+q[2]);
   try(var out=java.nio.channels.FileChannel.open(path,StandardOpenOption.CREATE,StandardOpenOption.WRITE,StandardOpenOption.APPEND)){
    if(out.size()!=length)throw new IOException("Nhật ký đã thay đổi");
    var bytes=java.nio.charset.StandardCharsets.UTF_8.encode(row+"\n");
    while(bytes.hasRemaining())out.write(bytes);
    out.force(true);
    length=out.size();
   }
   read(row.split(" "));
  }
 }
 static Ledger ledger;
 static Ledger journal(Path path)throws IOException{
  if(ledger==null||!ledger.path.equals(path))ledger=new Ledger(path);
  return ledger;
 }
 static Path journalPath(net.minecraft.server.MinecraftServer server){
  return server.m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_).resolve("isekai-giftcode.log");
 }
 static CompoundTag child(CompoundTag tag,String key){
  if(tag.m_128441_(key)&&!tag.m_128425_(key,10))throw new IllegalArgumentException();
  return tag.m_128469_(key);
 }
 @SubscribeEvent public static void login(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  try{
   var log=journal(journalPath(p.m_20194_()));
   for(String code:new ArrayList<>(log.pending.getOrDefault(Pact.uuid(p),Map.of()).keySet())){
    String msg=resume(p,code,file,log);
    if(msg!=null)p.m_213846_(Component.m_237113_("Giftcode • "+msg));
   }
  }catch(IOException|IllegalArgumentException ex){System.err.println("Giftcode: "+ex);}
 }
 static String resume(ServerPlayer p,String code,Path path,Ledger log)throws IOException{
  String id=Pact.uuid(p);
  Pending order=log.get(id,code);
  if(order==null)return null;
  var wallet=child(child(p.getPersistentData(),"PlayerPersisted"),"isekai");
  if(child(wallet,"giftcode1").m_128441_(code)){
   log.append(code,id,order.total(),null);
   return null;
  }
  return redeem(p,code,path,Instant.now());
 }
 static String redeem(ServerPlayer p,String raw,Path path,Instant now)throws IOException{
  if(!raw.matches("[A-Za-z0-9_-]{1,48}"))return "Mã không hợp lệ.";
  String code=raw.toUpperCase(Locale.ROOT);
  CompoundTag data=p.getPersistentData(),root=child(data,"PlayerPersisted"),wallet=child(root,"isekai"),
   history=child(wallet,"giftcode1"),bag=child(wallet,"vanbao14");
  Ledger log=journal(path.equals(file)?journalPath(p.m_20194_()):path.resolveSibling(path.getFileName()+".log"));
  String id=Pact.uuid(p);
  boolean recorded=log.claimed.contains(code+" "+id);
  if(history.m_128441_(code)&&!recorded)return "Bạn đã dùng mã này.";
  Reward reward=recorded?null:lookup(path,code);
  if(!recorded&&reward==null)return "Mã không tồn tại.";
  // Forge dispatches player commands serially on the server thread.
  CompoundTag world=Pact.world(p),counts=child(world,"giftUses115");
  if(counts.m_128441_(code)&&!counts.m_128425_(code,3))throw new IllegalArgumentException();
  int used=counts.m_128451_(code);
  if(used<0)throw new IllegalArgumentException();
  int known=log.totals.getOrDefault(code,0);
  if(known>used){
   counts.m_128405_(code,known);
   world.m_128365_("giftUses115",counts);
   used=known;
  }
  Pending order=log.get(id,code);
  if(recorded&&(order==null||history.m_128441_(code))){
   history.m_128379_(code,true);
   wallet.m_128365_("giftcode1",history);
   root.m_128365_("isekai",wallet);
   data.m_128365_("PlayerPersisted",root);
   return "Bạn đã dùng mã này.";
  }
  int[] q;
  if(order!=null)q=order.amounts();
  else{
   if(reward.expiry()!=null&&!now.isBefore(reward.expiry()))return "Mã đã hết hạn.";
  used=Math.max(used,reward.prior());
  if(used==Integer.MAX_VALUE||reward.limit()>0&&used>=reward.limit())return "Mã đã hết lượt.";
   q=reward.amounts();
  }
  int a=bag.m_128451_("ticket"),b=bag.m_128451_("gold");
  if(a<0||b<0||q[1]>0&&a>1000000-q[1]||q[2]>0&&b>1000000-q[2])return "Ví vé không đủ chỗ. Mã vẫn còn hiệu lực.";
  String old=wallet.m_128461_("big_coin");
  if(wallet.m_128441_("big_coin")&&(!old.matches("[0-9]+")||old.length()>=65000))return "Cần kiểm tra ví xu.";
  BigInteger coins=(old.isEmpty()?BigInteger.valueOf(Math.max(0,wallet.m_128451_("coin"))):new BigInteger(old)).add(BigInteger.valueOf(q[0]));
  if(coins.toString().length()>=65000)return "Ví xu đã đầy.";
  if(order==null)log.append(code,id,++used,q);
  var items=new StringJoiner(", ");
  if(q[0]>0){
   wallet.m_128359_("big_coin",coins.toString());
   wallet.m_128405_("coin",coins.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue());
   items.add(q[0]+" xu");
  }
  if(q[1]>0){bag.m_128405_("ticket",a+q[1]);items.add(q[1]+" vé thường");}
  if(q[2]>0){bag.m_128405_("gold",b+q[2]);items.add(q[2]+" vé cao cấp");}
  history.m_128379_(code,true);
  wallet.m_128365_("giftcode1",history);wallet.m_128365_("vanbao14",bag);
  root.m_128365_("isekai",wallet);data.m_128365_("PlayerPersisted",root);
  counts.m_128405_(code,used);
  world.m_128365_("giftUses115",counts);
  return "Đã nhận "+items+".";
 }
}
