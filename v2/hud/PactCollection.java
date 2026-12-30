package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PacketDistributor;
import vn.isekai.Isekai.Room;

/** Personal codex. Records only observable gameplay or exact existing ledgers; no material reward. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactCollection {
 static final String KEY="collection51";
 static final Pattern ID=Pattern.compile("[a-z0-9_.-]{1,50}:[a-z0-9_./-]{1,100}");
 static final Pattern BOSS=Pattern.compile("best34/(Đơn|Đôi|3–5)/(?:sky2/)?([0-9]{1,1234})/(true|false)/(true|false)");
 static final Map<ServerPlayer,Long> requested=new WeakHashMap<>();
 static boolean player(ServerPlayer p){return p!=null&&!(p instanceof net.minecraftforge.common.util.FakePlayer)&&p.m_6084_()&&!p.m_5833_()&&!p.m_7500_();}
 static boolean monster(LivingEntity e){return e instanceof Enemy||e.m_6095_().m_20674_()==MobCategory.MONSTER;}
 static CompoundTag own(ServerPlayer p){return Pact.d(p).m_128469_(KEY);}
 static void mark(ServerPlayer p,LivingEntity actor,int state){
  if(!player(p)||actor==null||!monster(actor)||actor.m_9236_()!=p.m_284548_()||actor.m_19880_().contains("ik_guard"))return;
  var raw=ForgeRegistries.ENTITY_TYPES.getKey(actor.m_6095_());if(raw==null||!ID.matcher(raw.toString()).matches())return;
  String key=raw.toString();var root=own(p);var seen=root.m_128469_("seen");
  if(seen.m_128451_(key)>=state||!seen.m_128441_(key)&&seen.m_128431_().size()>=512)return;
  seen.m_128405_(key,state);root.m_128365_("seen",seen);Pact.d(p).m_128365_(KEY,root);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void hit(LivingDamageEvent e){
  if(e.isCanceled()||!(e.getAmount()>0))return;
  var source=e.getSource().m_7639_();
  if(source instanceof ServerPlayer p)mark(p,e.getEntity(),1);
  if(e.getEntity() instanceof ServerPlayer p&&source instanceof LivingEntity mob)mark(p,mob,1);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void killed(LivingDeathEvent e){
  if(!e.isCanceled()&&e.getSource().m_7639_() instanceof ServerPlayer p)mark(p,e.getEntity(),2);
 }
 static void skill(ServerPlayer p,int kit,int slot,int rank){
  if(kit<0||kit>=32||slot<0||slot>=5||rank<1||rank>10)return;
  var root=own(p);var careers=root.m_128469_("career");String key=kit+"."+slot;
  if(careers.m_128451_(key)>=rank)return;
  careers.m_128405_(key,rank);root.m_128365_("career",careers);Pact.d(p).m_128365_(KEY,root);
 }
 static void victory(ServerPlayer p,Room r,int size,int falls,int rescues,double given){
  if(r.training||!r.plan.bossWave(r.phase)||size<1||size>5||falls<0||rescues<0||!Double.isFinite(given)||given<0)return;
  var root=own(p);var row=new CompoundTag();
  row.m_128359_("floor",r.plan.depth.toString());row.m_128405_("size",size);row.m_128405_("seconds",Math.max(1,PactAscent.elapsed(r)-30));
  row.m_128405_("falls",falls);row.m_128405_("rescues",rescues);row.m_128347_("given",given);root.m_128365_("latestBoss",row);Pact.d(p).m_128365_(KEY,root);
 }
 static BigInteger depth(String raw){
  try{if(raw==null||raw.length()>1234||!raw.matches("[0-9]+"))return BigInteger.ZERO;var n=new BigInteger(raw);return n.bitLength()<=4096?n:BigInteger.ZERO;}
  catch(NumberFormatException ignored){return BigInteger.ZERO;}
 }
 static Map<BigInteger,Integer> bosses(ServerPlayer p){
  var data=Pact.d(p);Map<BigInteger,Integer> best=new TreeMap<>();
  for(String key:data.m_128431_()){
   var m=BOSS.matcher(key);if(!m.matches())continue;
   BigInteger floor=depth(m.group(2));int time=data.m_128451_(key);
   if(floor.signum()>0&&floor.mod(BigInteger.valueOf(5)).signum()==0&&time>0)best.merge(floor,time,Math::min);
  }return best;
 }
 static List<PactCollectionPage.Row> mobs(ServerPlayer p){
  var stored=own(p).m_128469_("seen");var known=new TreeMap<String,String>();
  for(var type:ForgeRegistries.ENTITY_TYPES)if(type.m_20674_()==MobCategory.MONSTER){
   var k=ForgeRegistries.ENTITY_TYPES.getKey(type);if(k!=null&&ID.matcher(k.toString()).matches())known.put(k.toString(),type.m_20676_().getString());
  }
  for(String k:stored.m_128431_())if(ID.matcher(k).matches()&&!known.containsKey(k))known.put(k,k);
  var out=new ArrayList<PactCollectionPage.Row>();
  for(var e:known.entrySet()){
   int state=Math.max(0,Math.min(2,stored.m_128451_(e.getKey())));
   out.add(new PactCollectionPage.Row(state,e.getValue(),(state==2?"Đã hạ":state==1?"Đã gặp trong giao tranh":"Chưa ghi nhận gặp")+" • "+e.getKey()));
  }return out;
 }
 static List<PactCollectionPage.Row> bossRows(ServerPlayer p){
  var records=bosses(p);var floors=new TreeSet<BigInteger>(records.keySet());
  for(int i=5;i<=2500;i+=5)floors.add(BigInteger.valueOf(i));
  var result=new ArrayList<PactCollectionPage.Row>();for(var floor:floors){
   Integer time=records.get(floor);result.add(new PactCollectionPage.Row(time==null?0:2,"Boss tầng "+Journey.fmt(floor),time==null?"Chưa có bằng chứng hạ boss":"Đã hạ • Kỷ lục "+time+" giây"));
  }return result;
 }
 static List<PactCollectionPage.Row> cosmetic(ServerPlayer p){
  long mask=PactCosmeticServer.ownedMask(p);var rows=new ArrayList<PactCollectionPage.Row>();int j=0;
  for(var model:PactCosmeticCatalog.models()){
   boolean own=(mask&(1L<<j++))!=0;rows.add(new PactCollectionPage.Row(own?2:0,model.name(),(own?"Đã sở hữu":"Chưa sở hữu")+" • "+PactCosmeticCatalog.ROMAN[model.tier()]));
  }return rows;
 }
 static PactJobSkills.Kit kit(int id){
  return id>=24?PactJobSkills.journey(id-23):id<6?PactJobSkills.kit(id+1,-1):PactJobSkills.kit((id-6)/3+1,id-6);
 }
 static List<PactCollectionPage.Row> careers(ServerPlayer p){
  var data=Pact.d(p);var historic=own(p).m_128469_("career");var rows=new ArrayList<PactCollectionPage.Row>();
  for(int i=0;i<32;i++){
   var k=kit(i);if(k==null)continue;int learned=0,master=0,max=0;
   for(int slot=0;slot<5;slot++){
    int r=historic.m_128451_(i+"."+slot);
    for(int page=0;page<3;page++)r=Math.max(r,data.m_128451_("career1."+i+"."+page+".r"+slot));
    r=Math.max(0,Math.min(10,r));if(r>0)learned++;if(r==10)master++;max=Math.max(max,r);
   }
   rows.add(new PactCollectionPage.Row(learned==0?0:master==5?2:1,k.name(),"Đã học "+learned+"/5 • Tối đa "+master+"/5 • Bậc cao nhất "+max));
  }return rows;
 }
 static void shopReceipt(ServerPlayer p,int id,int q,int cost,String token,long time){
  if(id<0||id>=PactStore.goods.length||q<1||q>64||PactStore.total(id,q)!=cost)return;
  var root=own(p);var list=root.m_128437_("shopHistory",10);
  for(var existing:list)if(((CompoundTag)existing).m_128461_("token").equals(token))return;
  var row=new CompoundTag();row.m_128359_("token",token);row.m_128405_("id",id);row.m_128405_("q",q);row.m_128405_("cost",cost);row.m_128356_("at",time);
  list.add(0,row);while(list.size()>10)list.remove(list.size()-1);
  root.m_128365_("shopHistory",list);Pact.d(p).m_128365_(KEY,root);
 }
 static String shopTime(long t){
  return t<=0?"":java.time.Instant.ofEpochMilli(t).atZone(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm"));
 }
 static List<PactCollectionPage.Row> records(ServerPlayer p){
  var best=bosses(p);var rows=new ArrayList<PactCollectionPage.Row>();var latest=own(p).m_128469_("latestBoss");
  if(latest.m_128425_("floor",8)&&depth(latest.m_128461_("floor")).signum()>0&&latest.m_128425_("seconds",3)){
   String detail=latest.m_128451_("seconds")+" giây • "+latest.m_128451_("size")+" người";
   if(latest.m_128425_("rescues",3)&&latest.m_128425_("given",6)&&latest.m_128425_("falls",3))detail+=" • Cứu "+latest.m_128451_("rescues")+" • Hồi "+Math.round(latest.m_128459_("given"))+" • Gục "+latest.m_128451_("falls");
   else detail+=" • Chưa có số hỗ trợ";
   rows.add(new PactCollectionPage.Row(2,"Trận boss gần nhất • T"+Journey.fmt(depth(latest.m_128461_("floor"))),detail));
  }else rows.add(new PactCollectionPage.Row(0,"Trận boss gần nhất","Chưa có bản ghi chi tiết; không suy đoán số hỗ trợ"));
  rows.add(new PactCollectionPage.Row(best.isEmpty()?0:2,"Mốc boss cao nhất có bằng chứng",best.isEmpty()?"Chưa ghi nhận":"T"+Journey.fmt(best.keySet().stream().max(Comparator.naturalOrder()).orElseThrow())));
  String side=PactSideTrial.personal(p);
  rows.add(new PactCollectionPage.Row(side.contains("Chưa có chiến tích")?0:2,"Thử thách phụ",side));
  var owner=Pact.db(p).root.m_128469_(PactCheckpoint.owner(Isekai.id(p)));var queue=PactCheckpoint.queue(owner);
  if(queue==null)rows.add(new PactCollectionPage.Row(1,"Thư thắng tầng","Cần kiểm tra dữ liệu thư • không tự nhận lại"));
  else{
   int pending=queue.size()+(owner.m_128441_(PactCheckpoint.RESERVE)?1:0)+(!owner.m_128461_("ticket").isEmpty()?1:0);
   boolean orphan=owner.m_128461_("ticket").isEmpty()&&Arrays.stream(PactCheckpoint.RECEIPT_FIELDS).anyMatch(owner::m_128441_);
   rows.add(new PactCollectionPage.Row(pending>0||orphan?1:0,"Thư thắng tầng",orphan?"Có thư cũ cần kiểm tra":pending>0?pending+" biên nhận đang chờ kiểm tra/nhận":"Không còn thư thắng tầng chờ"));
  }
  try{
   var last=PactCosmeticReceiptStore.latest(PactGift3.wallet(p));
   if(last!=null&&last.index()>=0&&last.index()<PactCosmeticCatalog.models().size()){
    String outcome=switch(last.stage()){case PENDING->"Đang xử lý • không mua lại";case GRANTED->"Đã cấp";case REFUNDED->"Đã hoàn";};
    rows.add(new PactCollectionPage.Row(last.stage()==PactCosmeticReceipt.Stage.PENDING?1:2,"Ngoại trang • "+PactCosmeticCatalog.models().get(last.index()).name(),PactCosmeticCatalog.money(last.price())+" • "+outcome));
   }
  }catch(RuntimeException bad){rows.add(new PactCollectionPage.Row(1,"Ngoại trang • biên nhận","Cần kiểm tra; không tự mua lại"));}
  try{
   var order=PactStoreReceipt.get(p);
   if(order!=null&&!order.done())rows.add(new PactCollectionPage.Row(1,"Đơn hàng • "+PactStore.goods[order.id()].label(),
    "Mã "+order.token().substring(0,12)+" • "+shopTime(order.time())+" • đang đối soát • "+order.qty()+" gói • −"+order.cost()+" xu; mở Cửa hàng → Biên nhận"));
  }catch(RuntimeException bad){rows.add(new PactCollectionPage.Row(1,"Đơn hàng • biên nhận","Cần đối soát; không mua lại"));}
  for(String key:List.of(PactActionReceipt.APPRAISAL,PactActionReceipt.ORBIT,PactActionReceipt.SKILL))try{
   var receipt=PactActionReceipt.get(p,key);
   if(receipt!=null)rows.add(new PactCollectionPage.Row(receipt.stage()==PactActionReceipt.Stage.DONE?2:1,
    key.equals(PactActionReceipt.APPRAISAL)?"Thu mua • biên nhận":key.equals(PactActionReceipt.SKILL)?"Kỹ năng • biên nhận":"Vòng quay • biên nhận",PactActionReceipt.label(receipt)));
  }catch(RuntimeException bad){rows.add(new PactCollectionPage.Row(1,"Biên nhận giao dịch","Cần đối soát; không xác nhận lại"));}
  for(var raw:own(p).m_128437_("shopHistory",10)){
   if(!(raw instanceof CompoundTag t))continue;int id=t.m_128451_("id"),q=t.m_128451_("q"),cost=t.m_128451_("cost");
   if(id<0||id>=PactStore.goods.length||PactStore.total(id,q)!=cost)continue;
   rows.add(new PactCollectionPage.Row(2,"Mua "+PactStore.goods[id].label(),(t.m_128461_("token").matches("[0-9a-f]{32}")?"Mã "+t.m_128461_("token").substring(0,12)+" • ":"")+shopTime(t.m_128454_("at"))+" • "+q+" gói • −"+cost+" xu • "+(PactStore.goods[id].ticket()?"Đã cộng vé":"Đã gửi thư")));
  }
  String floor=Journey.fmt(Isekai.book(p).best());
  rows.add(new PactCollectionPage.Row(Isekai.book(p).best().signum()>0?1:0,"Tiến độ Tháp","Mốc đã lưu: "+floor+" • không suy đoán boss đã hạ"));
  return rows;
 }
 static List<PactCollectionPage.Row> travel(ServerPlayer p){
  var data=Pact.db(p).root.m_128469_("garden003").m_128469_(Isekai.id(p).toString());
  var rows=new ArrayList<PactCollectionPage.Row>();
  for(int i=0;i<7;i++){boolean visited=Realm.get(data,"visit"+i)>0;rows.add(new PactCollectionPage.Row(visited?2:0,PactIsles.N[i],visited?"Đã khám phá":"Chưa có dấu khám phá"));}
  return rows;
 }
 static int handle(ServerPlayer p,String raw){
  if(p==null||raw==null||!raw.matches("collection51 [1-9][0-9]{0,9} [0-5] [0-2] [0-9]{1,4}")||!PactWire.uiCurrent(p,p.f_8906_)||PactWire.channel==null)return 0;
  var parts=raw.split(" ");int serial;try{serial=Integer.parseInt(parts[1]);}catch(NumberFormatException ex){return 0;}
  int category=Integer.parseInt(parts[2]),filter=Integer.parseInt(parts[3]),page=Integer.parseInt(parts[4]);
  long now=System.nanoTime(),before=requested.getOrDefault(p,Long.MIN_VALUE/2);if(now-before<180_000_000L)return 0;
  requested.put(p,now);
  List<PactCollectionPage.Row> rows=switch(category){case 0->mobs(p);case 1->bossRows(p);case 2->cosmetic(p);case 3->careers(p);case 4->records(p);default->travel(p);};
  var result=PactCollectionPage.page(serial,category,filter,page,rows);
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book("~C"+result.wire()));return 1;
 }
}
