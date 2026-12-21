package gift.isekai;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.*;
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

@Mod("isekaicode")
@Mod.EventBusSubscriber(modid="isekaicode")
public final class Gift {
 static final Path file=Path.of("giftcode.txt");
 static final Pattern part=Pattern.compile("([1-9][0-9]{0,8}) *(xu|vethuong|vecaocap)");
 static final Map<ServerPlayer,Long> times=new WeakHashMap<>();
 @SubscribeEvent public static void start(ServerStartingEvent e){
  try(var in=Gift.class.getResourceAsStream("/giftcode.txt")){
   Files.copy(in,file);
  }catch(FileAlreadyExistsException ok){}catch(IOException ex){System.err.println("ISEKAI giftcode.txt "+ex);}
 }
 @SubscribeEvent public static void register(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.m_82127_("giftcode").then(Commands.m_82129_("ma",StringArgumentType.word()).executes(c->{
   ServerPlayer p=c.getSource().m_81375_();
   String code=StringArgumentType.getString(c,"ma");
   long now=System.nanoTime();
   String msg;
   if(times.containsKey(p)&&now-times.get(p)<1000000000L)msg="Chờ 1 giây rồi nhập lại.";
   else{
    times.put(p,now);
    try{msg=redeem(p,code);}catch(IOException|IllegalArgumentException ex){msg="Không đọc được mã. Hãy báo quản trị viên kiểm tra giftcode.txt.";}
   }
   p.m_213846_(Component.m_237113_(msg));
   return msg.startsWith("Đã nhận ")?1:0;
  })));
 }
 static int[] lookup(String code)throws IOException{
  int[] result=null;
  try(var reader=Files.newBufferedReader(file)){
   for(String line;(line=reader.readLine())!=null;){
    line=line.replace("\uFEFF","").strip();
    if(line.isEmpty()||line.startsWith("#"))continue;
    int eq=line.indexOf('=');
    if(eq<0||!line.substring(0,eq).strip().equalsIgnoreCase(code))continue;
    if(result!=null)throw new IllegalArgumentException();
    result=new int[3];
    for(String item:line.substring(eq+1).split(",",-1)){
     Matcher m=part.matcher(item.strip().toLowerCase(Locale.ROOT));
     if(!m.matches())throw new IllegalArgumentException();
     int i=switch(m.group(2)){case "xu"->0;case "vethuong"->1;default->2;};
     if(result[i]!=0)throw new IllegalArgumentException();
     result[i]=Integer.parseInt(m.group(1));
    }
   }
  }
  return result;
 }
 static CompoundTag child(CompoundTag tag,String key){
  if(tag.m_128441_(key)&&!tag.m_128425_(key,10))throw new IllegalArgumentException();
  return tag.m_128469_(key);
 }
 static String redeem(ServerPlayer p,String raw)throws IOException{
  if(!raw.matches("[A-Za-z0-9_-]{1,48}"))return "Mã không hợp lệ.";
  String code=raw.toUpperCase(Locale.ROOT);
  CompoundTag data=p.getPersistentData(),root=child(data,"PlayerPersisted"),wallet=child(root,"isekai"),
   history=child(wallet,"giftcode1"),bag=child(wallet,"vanbao14");
  if(history.m_128441_(code))return "Bạn đã dùng mã này.";
  int[] q=lookup(code);
  if(q==null)return "Mã không tồn tại hoặc đã hết hạn.";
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
  return "Đã nhận "+items+".";
 }
}
