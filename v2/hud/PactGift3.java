package vn.isekai;
import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactGift3 {
 static final String HISTORY="giftcode3Claims",INBOX="giftcode3Inbox";
 static final Path FILE=Path.of("giftcode.txt");
 static final int MAIL_CAP=1024;
 static volatile PactGiftJournal journal;
 static final Map<ServerPlayer,Long> times=new WeakHashMap<>();
 static CompoundTag wallet(ServerPlayer p){return PactGift.child(PactGift.child(p.getPersistentData(),"PlayerPersisted"),"isekai");}
 static void save(ServerPlayer p,CompoundTag wallet){var root=PactGift.child(p.getPersistentData(),"PlayerPersisted");root.m_128365_("isekai",wallet);p.getPersistentData().m_128365_("PlayerPersisted",root);}
 static ListTag inbox(CompoundTag w){
  if(w.m_128441_(INBOX)&&!w.m_128425_(INBOX,9))throw new IllegalArgumentException("Thư quà lỗi");
  if(w.m_128441_(INBOX)){var raw=w.m_128423_(INBOX);if(!(raw instanceof ListTag q)||(!q.isEmpty()&&!(q.get(0) instanceof CompoundTag)))throw new IllegalArgumentException("Thư quà lỗi");}
  return w.m_128437_(INBOX,10);
 }
 static CompoundTag history(CompoundTag w){return PactGift.child(w,HISTORY);}
 record Config(Map<String,PactGiftConfig.Reward> codes,Set<String> bad){}
 static Config read(Path path)throws IOException{
  if(Files.size(path)>2*1024*1024)throw new IOException("File mã quá lớn");
  var stamp=PactGift.stamp(path);var codes=new HashMap<String,PactGiftConfig.Reward>();var bad=new HashSet<String>();
  try(var in=Files.newBufferedReader(path)){int lines=0;for(String line;(line=in.readLine())!=null;){
   if(++lines>20000)throw new IOException("Quá nhiều mã");
   line=line.replace("\uFEFF","").strip();if(line.isEmpty()||line.startsWith("#"))continue;
   int eq=line.indexOf('=');String name=(eq<0?line:line.substring(0,eq)).strip().toUpperCase(Locale.ROOT);
   try{if(eq<1||!name.matches("[A-Z0-9_-]{1,48}")||bad.contains(name)||codes.containsKey(name))throw new IllegalArgumentException("Tên mã");
    codes.put(name,PactGiftConfig.parse(line.substring(eq+1)));
   }catch(IllegalArgumentException ex){bad.add(name);codes.remove(name);}
  }}
  if(!stamp.equals(PactGift.stamp(path)))throw new IOException("File đang thay đổi");
  return new Config(Map.copyOf(codes),Set.copyOf(bad));
 }
 static int reload(Path path)throws IOException{
  var c=read(path);int invalid=c.bad.size();
  for(var r:c.codes.values())try{TreasureGift.validate(r);}catch(IllegalArgumentException e){invalid++;}
  return invalid;
 }
 static PactGiftJournal log(ServerPlayer p)throws IOException{
  if(journal==null)journal=new PactGiftJournal(PactGiftJournal.path(p.m_20194_().m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_)));
  return journal;
 }
 static byte[] snapshot(PactGiftConfig.Reward r)throws IOException{return snapshot(r,null,null);}
 static byte[] snapshot(PactGiftConfig.Reward r,UUID owner,String code)throws IOException{
  CompoundTag tag=new CompoundTag();tag.m_128405_("coins",r.coins());tag.m_128405_("ticket",r.ticket());tag.m_128405_("gold",r.gold());var list=new ListTag();
  for(var x:PactGiftItems.materialize(r))list.add(x.m_41739_(new CompoundTag()));
  TreasureGift.freeze(r,owner,code,tag,list);
  if(list.size()>512)throw new IllegalArgumentException("Quá nhiều ô quà");
  tag.m_128365_("items",list);
  ByteArrayOutputStream buf=new ByteArrayOutputStream();NbtIo.m_128947_(tag,buf);byte[] raw=buf.toByteArray();
  if(raw.length>PactGiftJournal.MAX_SNAPSHOT)throw new IllegalArgumentException("Gói quà quá lớn");return raw;
 }
 static CompoundTag unpack(byte[] raw)throws IOException{
  return NbtIo.m_128939_(new ByteArrayInputStream(raw));
 }
 static String preflight(CompoundTag w,CompoundTag q,UUID owner){
  try{TreasureGift.merge(w.m_6426_(),q,owner);}catch(IOException|IllegalArgumentException ex){return "Không đủ chỗ hoặc nhóm rương đã hết loại. Mã chưa được dùng; báo quản trị viên kiểm tra."; }
  int coin=q.m_128451_("coins"),a=q.m_128451_("ticket"),b=q.m_128451_("gold");
  if(coin<0||a<0||b<0||a>1000000||b>1000000)return "Quà không hợp lệ.";
  var bag=PactGift.child(w,"vanbao14");
  int at=bag.m_128451_("ticket"),bt=bag.m_128451_("gold");
  if(at<0||bt<0||(a>0&&at>1000000-a)||(b>0&&bt>1000000-b))return "Ví vé không đủ chỗ. Mã vẫn còn hiệu lực.";
  String old=w.m_128461_("big_coin");
  if(w.m_128441_("big_coin")&&(!old.matches("[0-9]+")||old.length()>=65000))return "Cần kiểm tra ví xu.";
  if(coins(w,coin).toString().length()>=65000)return "Ví xu đã đầy.";
  var list=q.m_128437_("items",10);
  if(inbox(w).size()+list.size()>MAIL_CAP)return "Hộp thư quà đầy. Nhận bớt quà rồi thử lại.";
  for(var row:list){var x=ItemStack.m_41712_((CompoundTag)row);if(x.m_41619_()||x.m_41613_()>x.m_41741_())return "Vật phẩm trong quà không hợp lệ.";}
  return null;
 }
 static BigInteger coins(CompoundTag w,int q){String old=w.m_128461_("big_coin");return (old.isEmpty()?BigInteger.valueOf(Math.max(0,w.m_128451_("coin"))):new BigInteger(old)).add(BigInteger.valueOf(q));}
 static String redeem(ServerPlayer p,String raw,Path file,PactGiftJournal log,Instant now)throws IOException{
  if(!raw.matches("[A-Za-z0-9_-]{1,48}"))return "Mã không hợp lệ.";
  String code=raw.toUpperCase(Locale.ROOT);UUID id=p.m_20148_();var w=wallet(p);
  if(history(w).m_128441_(code))return "Bạn đã dùng mã này.";
  byte[] order=log.pending(code,id);
  if(log.claimed(code,id)&&order==null)return "Bạn đã dùng mã này.";
  CompoundTag q;
  if(order==null){
   var c=read(file);if(c.bad.contains(code))return "Mã không hợp lệ. Báo admin kiểm tra.";
   var r=c.codes.get(code);if(r==null||r.disabled())return "Mã không tồn tại hoặc đã tắt.";
   if(!r.allowed(p.m_36316_().getName(),id))return "Mã không dành cho bạn.";
   if(r.expiry()!=null&&!now.isBefore(r.expiry()))return "Mã đã hết hạn.";
   if(log.total(code)==Integer.MAX_VALUE||(r.limit()>0&&log.total(code)>=r.limit()))return "Mã đã hết lượt.";
   try{order=snapshot(r,id,code);}catch(IllegalArgumentException ex){return "Quà không hợp lệ. Báo admin kiểm tra.";}
   q=unpack(order);String error=preflight(w,q,id);if(error!=null)return error;
   log.reserve(code,id,order);
  }else{q=unpack(order);String error=preflight(w,q,id);if(error!=null)return error;}
  // Apply to a detached copy; only one player-save root swap, together with receipt.
  var copy=w.m_6426_();TreasureGift.merge(copy,q,id);var bag=PactGift.child(copy,"vanbao14");
  int coin=q.m_128451_("coins"),a=q.m_128451_("ticket"),b=q.m_128451_("gold");
  if(coin>0){var amount=coins(copy,coin);copy.m_128359_("big_coin",amount.toString());copy.m_128405_("coin",amount.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue());}
  if(a>0)bag.m_128405_("ticket",bag.m_128451_("ticket")+a);
  if(b>0)bag.m_128405_("gold",bag.m_128451_("gold")+b);
  copy.m_128365_("vanbao14",bag);
  var list=inbox(copy);int items=0;for(var row:q.m_128437_("items",10)){list.add(row.m_6426_());items++;}
  copy.m_128365_(INBOX,list);
  var h=history(copy);h.m_128379_(code,true);copy.m_128365_(HISTORY,h);save(p,copy);
  deliver(p);
  var summary=new StringJoiner(", ");if(coin>0)summary.add(coin+" xu");if(a>0)summary.add(a+" vé thường");if(b>0)summary.add(b+" vé cao cấp");if(items>0)summary.add(items+" ô vật phẩm");
  return "Đã nhận "+summary+(inbox(wallet(p)).isEmpty()?".":". Còn quà trong hộp thư Giftcode.");
 }
 static void insert(ServerPlayer p,ItemStack x){
  var inv=p.m_150109_();
  for(int slot=0;slot<36&&!x.m_41619_();slot++){
   var old=inv.m_8020_(slot);
   if(old.m_41619_()||!ItemStack.m_150942_(old,x))continue;
   int n=Math.min(x.m_41613_(),Math.max(0,Math.min(old.m_41741_(),64)-old.m_41613_()));
   if(n>0){old.m_41764_(old.m_41613_()+n);x.m_41774_(n);}
  }
  for(int slot=0;slot<36&&!x.m_41619_();slot++){
   if(!inv.m_8020_(slot).m_41619_())continue;
   int n=Math.min(x.m_41613_(),Math.min(x.m_41741_(),64));var copy=x.m_41777_();copy.m_41764_(n);
   inv.m_6836_(slot,copy);x.m_41774_(n);
  }
 }
 static int deliver(ServerPlayer p){
  var w=wallet(p);var list=inbox(w);int moved=0;
  // Inventory and wallet are saved together in player.dat. Do not use drop or /give.
  for(int i=0;i<list.size()&&i<MAIL_CAP;){
   var original=list.m_128728_(i);var x=ItemStack.m_41712_(original);
   if(x.m_41619_()){i++;continue;}
   int before=x.m_41613_();insert(p,x);moved+=before-x.m_41613_();
   if(x.m_41619_())list.remove(i);else{list.set(i,x.m_41739_(new CompoundTag()));i++;}
  }
  w.m_128365_(INBOX,list);save(p,w);return moved;
 }
 static void recover(ServerPlayer p,PactGiftJournal log)throws IOException{
  for(String code:log.pending(p.m_20148_())){
   // Only login/loaded player data seals an already-durable receipt.
   if(history(wallet(p)).m_128441_(code))log.seal(code,p.m_20148_());
   else redeem(p,code,FILE,log,Instant.now());
  }
  deliver(p);
 }
 @SubscribeEvent public static void start(ServerStartingEvent e){
  times.clear();journal=null;
  try{PactGift.init(FILE);journal=new PactGiftJournal(PactGiftJournal.path(e.getServer().m_129843_(net.minecraft.world.level.storage.LevelResource.f_78182_)));}
  catch(IOException ex){System.err.println("Giftcode 3: "+ex);}
 }
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer p)try{recover(p,log(p));}catch(IOException|IllegalArgumentException ex){System.err.println("Giftcode 3 recovery: "+ex);}
 }
 static String perform(ServerPlayer p,String code){
  long now=System.nanoTime();Long last=times.get(p);if(last!=null&&now-last<1_000_000_000L)return "Chờ 1 giây rồi nhập lại.";times.put(p,now);
  try{return redeem(p,code,FILE,log(p),Instant.now());}catch(IOException|IllegalArgumentException ex){return "Không thể xử lý giftcode. Hãy báo quản trị viên.";}
 }
 static String state(ServerPlayer p){
  var list=new ArrayList<>(history(wallet(p)).m_128431_());Collections.sort(list);
  if(list.size()>20)list=new ArrayList<>(list.subList(list.size()-20,list.size()));
  return "Thư quà: "+inbox(wallet(p)).size()+" ô | Đã nhận: "+history(wallet(p)).m_128440_()+" mã"+(list.isEmpty()?"":" | "+String.join(", ",list));
 }
 static void send(ServerPlayer p,String msg){p.m_213846_(Component.m_237113_(msg));}
 @SubscribeEvent public static void commands(RegisterCommandsEvent e){
  var d=e.getDispatcher();
  d.register(Commands.m_82127_("giftcode").executes(c->{send(c.getSource().m_81375_(),"Nhập /giftcode MÃ hoặc mở Giftcode trong N.");return 1;}).then(Commands.m_82129_("ma",StringArgumentType.word()).executes(c->{var p=c.getSource().m_81375_();String r=perform(p,StringArgumentType.getString(c,"ma"));send(p,r);return r.startsWith("Đã nhận")?1:0;})));
  d.register(Commands.m_82127_("giftmail").executes(c->{var p=c.getSource().m_81375_();int n=deliver(p);send(p,"Đã lấy "+n+" vật phẩm. "+state(p));return 1;}));
  d.register(Commands.m_82127_("gifthistory").executes(c->{var p=c.getSource().m_81375_();send(p,state(p));return 1;}));
  d.register(Commands.m_82127_("giftreload").requires(src->src.m_6761_(3)).executes(c->{try{int bad=reload(FILE);c.getSource().m_288197_(()->Component.m_237113_("Giftcode 3 • "+bad+" mã lỗi"),false);return bad==0?1:0;}catch(IOException ex){return 0;}}));
  d.register(Commands.m_82127_("giftcatalog").requires(src->src.m_6761_(3)).executes(c->{
   try{var rows=new ArrayList<String>();rows.add("# ID vật phẩm thật • số lượng theo ô");
    ForgeRegistries.ITEMS.getKeys().stream().sorted(Comparator.comparing(Object::toString)).forEach(k->rows.add(k.toString()));
    rows.add("# Rương thưởng • chest:ID; xem treasure.txt");PactTreasure.config.current().keySet().stream().sorted().forEach(k->rows.add("chest:"+k));
    rows.add("# Dòng trang bị Vọng Tinh • tower:ID@I-XII");for(int f=1;f<TowerKit.ITEMS.length;f++)if(TowerKit.ITEMS[f]!=null)rows.add("tower:"+f+" • "+TowerKit.ITEMS[f].name());
    Files.write(Path.of("giftcode-items.txt"),rows);c.getSource().m_288197_(()->Component.m_237113_("Đã xuất giftcode-items.txt"),false);return 1;
   }catch(IOException ex){return 0;}}));
 }
}
