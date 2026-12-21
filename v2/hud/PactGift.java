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
 record Reward(int[] amounts,int limit,Instant expiry){}
 static void init(Path path)throws IOException{
  try{
   Files.writeString(path,"# Mỗi dòng một mã. Bỏ # để bật. Giờ Việt Nam.\n# TANTHU=2000xu,2vecaocap\n# LEHOI=5000xu,5vethuong|luot=50|han=01/01/2028 00:00\n",StandardOpenOption.CREATE_NEW);
  }catch(FileAlreadyExistsException ok){}
 }
 @SubscribeEvent public static void start(ServerStartingEvent e){
  try{init(file);}catch(IOException ex){System.err.println("ISEKAI giftcode.txt "+ex);}
 }
 @SubscribeEvent public static void register(RegisterCommandsEvent e){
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
 static Reward lookup(Path file,String code)throws IOException{
  Reward result=null;
  try(var reader=Files.newBufferedReader(file)){
   for(String line;(line=reader.readLine())!=null;){
    line=line.replace("\uFEFF","").strip();
    if(line.isEmpty()||line.startsWith("#"))continue;
    int eq=line.indexOf('=');
    if(eq<0||!line.substring(0,eq).strip().equalsIgnoreCase(code))continue;
    if(result!=null)throw new IllegalArgumentException();
    String[] fields=line.substring(eq+1).split("\\|",-1);
    int limit=0;
    Instant expiry=null;
    for(int n=1;n<fields.length;n++){
     String opt=fields[n].strip();
     if(limit==0&&opt.matches("luot=[1-9][0-9]{0,8}"))limit=Integer.parseInt(opt.substring(5));
     else if(expiry==null&&opt.startsWith("han=")){
      expiry=LocalDateTime.parse(opt.substring(4),date).atZone(zone).toInstant();
     }else throw new IllegalArgumentException();
    }
    int[] amounts=new int[3];
    result=new Reward(amounts,limit,expiry);
    for(String item:fields[0].split(",",-1)){
     Matcher m=part.matcher(item.strip().toLowerCase(Locale.ROOT));
     if(!m.matches())throw new IllegalArgumentException();
     int i=switch(m.group(2)){case "xu"->0;case "vethuong"->1;default->2;};
     if(amounts[i]!=0)throw new IllegalArgumentException();
     amounts[i]=Integer.parseInt(m.group(1));
    }
   }
  }
  return result;
 }
 static CompoundTag child(CompoundTag tag,String key){
  if(tag.m_128441_(key)&&!tag.m_128425_(key,10))throw new IllegalArgumentException();
  return tag.m_128469_(key);
 }
 static String redeem(ServerPlayer p,String raw,Path path,Instant now)throws IOException{
  if(!raw.matches("[A-Za-z0-9_-]{1,48}"))return "Mã không hợp lệ.";
  String code=raw.toUpperCase(Locale.ROOT);
  CompoundTag data=p.getPersistentData(),root=child(data,"PlayerPersisted"),wallet=child(root,"isekai"),
   history=child(wallet,"giftcode1"),bag=child(wallet,"vanbao14");
  if(history.m_128441_(code))return "Bạn đã dùng mã này.";
  Reward reward=lookup(path,code);
  if(reward==null)return "Mã không tồn tại.";
  if(reward.expiry()!=null&&!now.isBefore(reward.expiry()))return "Mã đã hết hạn.";
  // Forge dispatches player commands serially on the server thread.
  CompoundTag world=Pact.world(p),counts=child(world,"giftUses115");
  if(counts.m_128441_(code)&&!counts.m_128425_(code,3))throw new IllegalArgumentException();
  int used=counts.m_128451_(code);
  if(used<0||used==Integer.MAX_VALUE||reward.limit()>0&&used>=reward.limit())return "Mã đã hết lượt.";
  int[] q=reward.amounts();
  int a=bag.m_128451_("ticket"),b=bag.m_128451_("gold");
  if(a<0||b<0||q[1]>0&&a>1000000-q[1]||q[2]>0&&b>1000000-q[2])return "Ví vé không đủ chỗ. Mã vẫn còn hiệu lực.";
  String old=wallet.m_128461_("big_coin");
  if(wallet.m_128441_("big_coin")&&(!old.matches("[0-9]+")||old.length()>=65000))return "Cần kiểm tra ví xu.";
  BigInteger coins=(old.isEmpty()?BigInteger.valueOf(Math.max(0,wallet.m_128451_("coin"))):new BigInteger(old)).add(BigInteger.valueOf(q[0]));
  if(coins.toString().length()>=65000)return "Ví xu đã đầy.";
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
  counts.m_128405_(code,used+1);
  world.m_128365_("giftUses115",counts);
  return "Đã nhận "+items+".";
 }
}
