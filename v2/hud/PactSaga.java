package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.Pact.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactSaga {
 static final String[] chapters={"Dấu chân lữ khách","Người giữ tháp","Vương miện sao"};
 static final int[] goals={5,15,30};
 static int dayAt(long seconds){return Math.toIntExact(Math.floorDiv(seconds+7L*3600L,86400L));}
 // Preserve the guild's existing Thursday week boundary/index, shift only to VN midnight.
 static int guildWeekAt(long seconds){return Math.floorDiv(dayAt(seconds),7);}
 static int guildWeek(){return guildWeekAt(java.time.Instant.now().getEpochSecond());}
 static int seasonAt(long seconds){return Math.floorDiv(dayAt(seconds),28);}
 static int hoursRemainingAt(long seconds){return 672-(int)Math.floorMod(Math.floorDiv(seconds,3600L)+7L,672L);}
 static int season(){return PactVictory.season(seasonAt(java.time.Instant.now().getEpochSecond()));}
 static String seasonLabel(){
  int hours=hoursRemainingAt(java.time.Instant.now().getEpochSecond());
  return Math.max(1,season()-742)+" • còn "+hours/24+"n "+hours%24+"h";
 }
 static void seasonCheck(ServerPlayer p){
  if(n(p,"season010")==season())return;
  set(p,"season010",season());set(p,"points010",0);set(p,"chapter010",0);
 }
 static void progress(ServerPlayer p,int points){
  if(PactVictory.active.get()!=null&&n(p,"season010")>season())return;
  seasonCheck(p);
  int score=Math.min(30,n(p,"points010")+points);
  set(p,"points010",score);
  int c=n(p,"chapter010");
  while(c<3&&score>=goals[c]){
   inc(p,"shards010",3*(c+1));
   Isekai.say(p,new String[]{"§bTín hiệu từ đảo Mây Đào dẫn bạn tới tháp. Tìm người giữ cổng.","§bCánh cổng đã mở. Góp đủ 30 điểm để thắp sáng vương miện.","§dBạn thắp sáng vương miện. Mở Thế giới để bật đôi cánh Tinh Vân."}[c]);
   Isekai.say(p,"§d"+chapters[c]+" • +"+(3*(c+1))+" mảnh Tinh Vân");
   set(p,"chapter010",++c);
   if(c==3)set(p,"aura010",1);
   PactTreasure.earned(p,"event:season:"+season()+":chapter:"+c,c==3?"event":"grade_ii");
  }
 }
 static void guild(ServerPlayer p){
  var g=group(p,true);world(p);
  if(g.m_128451_("cycle010")!=season())g.m_128405_("boss010",0);
  int v=g.m_128451_("cycle010")==season()?g.m_128451_("stars010"):0;
  g.m_128405_("cycle010",season());g.m_128405_("stars010",v+1);
  if(v%5==4){fund(p,5);Isekai.say(p,"§aBang hội • Hạ 5 boss tháp mới, +5 sao vào quỹ.");}
 }
 static int setCount(ServerPlayer p){
  int k=job(p)+1,count=0;
  if(k<=0)return 0;
  for(var x:p.m_6168_())if(mark(x)==k)count++;
  if(handMark(p.m_21205_(),k))count++;
  if(handMark(p.m_21206_(),k))count++;
  return count;
 }
 static boolean handMark(ItemStack x,int k){
  return mark(x)==k&&!(x.m_41720_() instanceof ArmorItem)&&PactAwake.gear(x);
 }
 static int mark(ItemStack x){return x.m_41783_()==null?0:x.m_41783_().m_128451_("set6");}
 static int cost(ServerPlayer p,int price){
  if(n(p,"shards010")<price)return 0;
  inc(p,"shards010",-price);return 1;
 }
 static String info(ServerPlayer p){
  int points=n(p,"season010")==season()?n(p,"points010"):0;
  return "Tinh Vân • "+n(p,"shards010")+" mảnh • "+n(p,"trader010")+" phiếu|Mùa "+seasonLabel()+" • "+points+"/30 • "+target()+" "+(n(p,"day010")==day()?n(p,"kills010"):0)+"/8|Bộ nghề "+setCount(p)+"/6 • Liên kết thú "+n(p,"bond010_"+Eternal.pet(p))+"/3";
 }
 // Online offers reserve nothing. Both balances are checked on the game thread at purchase.
 static final Map<ServerPlayer,Integer> offers=new WeakHashMap<>();
 static int serial=9999;
 static int allocate(){
  for(int i=0;i<90000;i++){
   serial=serial==99999?10000:serial+1;
   if(!offers.containsValue(serial))return serial;
  }
  return 0;
 }
 static final Map<ServerPlayer,Map<Integer,UUID>> seen=new WeakHashMap<>();
 static String listings(ServerPlayer p){
  var quotes=new HashMap<Integer,UUID>();
  var lines=new StringJoiner("|");
  for(var q:Star.all()){
   if(q==p||!offers.containsKey(q)||n(q,PactAwake.key(1,2))<1)continue;
   quotes.put(offerCode(q),Isekai.id(q));
   lines.add(offerCode(q)+" • "+name(q)+" • Hồng II • 4 mảnh");
   if(quotes.size()==100)break;
  }
  seen.put(p,quotes);
  return lines.toString();
 }
 static int market(ServerPlayer p,int op,int index){

  if(op==40){
   if(offers.remove(p)!=null){Isekai.say(p,"Đã gỡ tin.");return 1;}
   if(n(p,PactAwake.key(1,2))<1)return PactAwake.fail(p,"Cần một ngọc Hồng II.");
   int code=allocate();if(code==0)return PactAwake.fail(p,"Chợ đã đầy.");
   offers.put(p,code);Isekai.say(p,"Đang bán Hồng II • 4 mảnh • Bấm lại để gỡ.");return 1;
  }
  if(op==41){
   String list=listings(p);
   for(String line:list.split("[|]"))Isekai.say(p,line.isEmpty()?"Chưa có người bán.":line);
   return 1;
  }
  UUID expected=seen.getOrDefault(p,Map.of()).get(index);
  var q=Star.all().stream().filter(v->Isekai.id(v).equals(expected)&&offerCode(v)==index).findFirst().orElse(null);
  if(q==null||n(q,PactAwake.key(1,2))<1)return PactAwake.fail(p,"Vui lòng xem lại tin.");
  if(q==p||!idle(q)||!Star.free(q)||q.f_36096_!=q.f_36095_||Star.deals.containsKey(Isekai.id(q))||cost(p,4)==0)
   return PactAwake.fail(p,"Người bán bận, trùng người mua hoặc thiếu 4 mảnh.");
  offers.remove(q);inc(q,PactAwake.key(1,2),-1);inc(q,"shards010",4);inc(p,PactAwake.key(1,2),1);
  d(p).m_128359_("gemLast012","Mua từ "+name(q)+" • −4 mảnh • "+index);
  d(q).m_128359_("gemLast012","Bán cho "+name(p)+" • +4 mảnh • "+index);
  Isekai.say(q,"Đã bán Hồng II • +4 mảnh");Isekai.say(p,"Đã mua Hồng II • −4 mảnh");return 1;
 }
 static int offerCode(ServerPlayer p){return offers.getOrDefault(p,0);}
 static int act(ServerPlayer p,int op,int arg){
  if(op>=40&&op<=42)return market(p,op,arg);
  if(op==44){
   if(!Star.open(p))return PactAwake.fail(p,"Đứng ở thế giới chính để đăng ký.");
   int hour=Star.now()/3600+1;
   set(p,"autoHunt010",n(p,"autoHunt010")>=hour-1?0:hour);
   Isekai.say(p,n(p,"autoHunt010")==hour?"Đã hẹn săn đầu giờ tới • ở nơi trống, xa nhà • bấm lại để hủy.":"Đã hủy hẹn săn.");
   return 1;
  }
  if(op==43){
   if(team(p,true).isEmpty())return PactAwake.fail(p,"Cần bang hội.");
   var g=group(p,true);
   if(g.m_128451_("cycle010")!=season()||g.m_128451_("stars010")/5<=g.m_128451_("boss010"))
    return PactAwake.fail(p,"Mỗi 5 tầng boss mới của bang mở một lần gọi.");
   if(Star.wild!=null||Star.all().stream().noneMatch(q->q!=p&&Star.near(p,q,16)&&team(p,true).equals(team(q,true))))return PactAwake.fail(p,"Cần đồng môn gần bạn và chưa có boss thế giới.");
   Star.hunt(p,4);
   if(Star.wild==null)return 0;
   world(p);g.m_128405_("boss010",g.m_128451_("boss010")+1);
   debuff(Star.wild,"resistance",120,0);return 1;
  }
  seasonCheck(p);
  var x=p.m_21205_();
  if(op>=30&&op<=32){towerInfo(p,op,line->Isekai.say(p,line));return 1;}
  if(op==33){var lines=new ArrayList<String>();if(!trader(p,lines::add))return PactAwake.fail(p,lines.get(0));Isekai.say(p,lines.get(0));return 1;}
  if(op==34||op==35){
   if(!PactAwake.gear(x)||locked(x))return PactAwake.fail(p,"Cầm trang bị bền, chưa khóa.");
   if(op==34){
    if(PactAwake.value(x,"A")==0)return PactAwake.fail(p,"Giám định trước.");
    if(cost(p,3)==0)return PactAwake.fail(p,"Cần 3 mảnh.");
    var rng=ThreadLocalRandom.current();
    PactAwake.put(x,"A",rng.nextInt(1,4));PactAwake.put(x,"V",rng.nextInt(1,6));
    Isekai.say(p,PactAwake.describe(x));return 1;
   }
   if(job(p)<0||mark(x)==job(p)+1||x.m_41720_() instanceof ArmorItem)return PactAwake.fail(p,"Cần nghề và món cầm tay chưa mang ấn nghề này.");
   if(cost(p,5)==0)return PactAwake.fail(p,"Cần 5 mảnh.");
   x.m_41784_().m_128405_("set6",job(p)+1);Isekai.say(p,"§aẤn "+role(p)+" • "+setCount(p)+"/6");return 1;
  }
  if(op==36){
   if(n(p,"aura010")==0)return PactAwake.fail(p,"Hoàn thành 30 điểm mùa để mở.");
   set(p,"glow010",1-n(p,"glow010"));Isekai.say(p,"Tinh quang "+(n(p,"glow010")==1?"bật":"tắt"));return 1;
  }
  if(op==37){
   if(Star.now()%3600>=600)return PactAwake.fail(p,"Săn thế giới mở 10 phút đầu mỗi giờ.");
   int boss=Star.now()/3600%Star.bosses.length;
   if(Star.wild!=null)return PactAwake.fail(p,"Đã có boss thế giới.");
   Star.hunt(p,boss);return Star.wild==null?0:1;
  }
  if(op==38){
   String k="bond010_"+Eternal.pet(p);
   if(PactAwake.rank(p)<1||n(p,k)>=3||cost(p,4)==0)return PactAwake.fail(p,"Thú đã tiến hóa, tối đa 3 liên kết, cần 4 mảnh.");
   Isekai.say(p,"§aLiên kết "+inc(p,k,1)+" • tăng thời gian chiêu thú");return 1;
  }
  if(op==39){
   if(cost(p,6)==0)return PactAwake.fail(p,"Cần 6 mảnh.");
   int made=inc(p,"crafted010",1);
   if(made%3==0){inc(p,PactAwake.key(day()%3+1,2),1);Isekai.say(p,"§dNghề ngọc • mỗi 3 lần nhận thêm ngọc II");}
   inc(p,PactAwake.key(1,1),1);inc(p,PactAwake.key(2,1),1);inc(p,PactAwake.key(3,1),1);
   Isekai.say(p,"§bChế tác • Ba ngọc màu bậc I");return 1;
  }
  return 0;
 }
 static int day(){return dayAt(java.time.Instant.now().getEpochSecond());}
 static String target(){return new String[]{"Zombie","Bộ xương","Nhện"}[day()%3];}
 @SubscribeEvent public static void slain(LivingDeathEvent e){
  if(!(e.getEntity() instanceof Monster m)||!(e.getSource().m_7639_() instanceof ServerPlayer p)||p.m_5833_()||p.m_7500_()||!Star.open(p))return;
  if(!(switch(day()%3){
   case 0->m instanceof net.minecraft.world.entity.monster.Zombie;
   case 1->m instanceof net.minecraft.world.entity.monster.AbstractSkeleton;
   default->m instanceof net.minecraft.world.entity.monster.Spider;
  }))return;
  if(n(p,"day010")!=day()){set(p,"day010",day());set(p,"kills010",0);}
  if(n(p,"kills010")<8&&inc(p,"kills010",1)==8){
   progress(p,2);inc(p,"shards010",2);Isekai.say(p,"§aSăn "+target()+" • +2 điểm mùa, +2 mảnh");
  }
 }
 static final class Rhythm {
  long retry,sprint=-100,dodge=-100,ready,until,last=-100,crack;
  boolean sneak;
  UUID enemy;
  int hits,style;
 }
 static final Map<ServerPlayer,Rhythm> rhythms=new WeakHashMap<>();
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!p.m_6084_()||p.m_5833_())return;

  var a=rhythms.computeIfAbsent(p,k->new Rhythm());
  long t=p.m_9236_().m_46467_();
  boolean crouch=p.m_6144_();
  if(t%20==0){
   PactSafe.check(p);
   int now=Star.now(),hour=now/3600,scheduled=n(p,"autoHunt010");
   if(scheduled>0&&(scheduled<hour||scheduled==hour&&now%3600>=600)){
    set(p,"autoHunt010",0);Isekai.say(p,"Hẹn săn đã hết hạn.");
   }
   if(now%3600<600){
    if(n(p,"huntHour010")!=hour){
     set(p,"huntHour010",hour);
     Isekai.say(p,"§6Săn thế giới • "+Star.bosses[hour%Star.bosses.length]+" • N → Thế giới • còn "+(600-now%3600)+"s");
    }
    if(scheduled==hour&&t>=a.retry&&Star.open(p)&&idle(p)&&Star.wild==null&&Star.huntCd<=0){
     a.retry=t+600;
     Star.hunt(p,hour%Star.bosses.length);
     if(Star.wild!=null)set(p,"autoHunt010",0);
    }
   }
  }
  if(t%40==0&&n(p,"glow010")==1&&n(p,"aura010")==1&&p.f_8906_!=null&&!p.m_6144_()){
   Isekai.cmd(p,"particle minecraft:end_rod ^0.45 ^1.3 ^-0.35 0.15 0.28 0.1 0.002 5");
   Isekai.cmd(p,"particle minecraft:end_rod ^-0.45 ^1.3 ^-0.35 0.15 0.28 0.1 0.002 5");
  }
  if(p.m_20142_())a.sprint=t;
  if(crouch&&!a.sneak&&t-a.sprint<=5&&t>=a.ready)a.dodge=t;
  a.sneak=crouch;
 }
 static int style(Item item){return item instanceof SwordItem?1:item instanceof AxeItem?2:item instanceof BowItem||item instanceof CrossbowItem?3:4;}
 static int need(int style){return style==2?2:style==1?4:3;}
 static int next(int hits,long delta,boolean same,int style){
  if(!same||delta<0||delta> (style==3?65:38))return 1;
  return delta<5?hits:hits%need(style)+1;
 }
 @SubscribeEvent(priority=EventPriority.HIGH) public static void evade(LivingAttackEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getSource().m_7639_() instanceof Monster)||PactRescue.fallen(p)||p.m_5833_())return;
  var a=rhythms.get(p);long t=p.m_9236_().m_46467_();
  if(a==null||t<a.ready||t<a.dodge||t-a.dodge>4)return;
  a.ready=t+100;a.until=t+32;e.setCanceled(true);
  Isekai.bar(p,"§bNé hoàn hảo • Phản công trong 1,6s");
  Isekai.cmd(p,"particle minecraft:cloud ~ ~1 ~ 0.4 0.3 0.4 0.02 12");
 }
 record Shot(UUID owner,ItemStack weapon,int pieces){}
 static final Map<net.minecraft.world.entity.Entity,Shot> shots=new WeakHashMap<>();
 @SubscribeEvent public static void launched(net.minecraftforge.event.entity.EntityJoinLevelEvent e){
  if(e.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow&&!e.getLevel().m_5776_()){
   if(e.loadedFromDisk()||arrow.getPersistentData().m_128441_("isekaiShot113")){
    var data=arrow.getPersistentData().m_128469_("isekaiShot113");
    if(data.m_128403_("owner")){
     var bow=ItemStack.m_41712_(data.m_128469_("bow"));
     if(style(bow.m_41720_())==3)shots.put(arrow,new Shot(data.m_128342_("owner"),bow,data.m_128451_("pieces")));
    }
    return;
   }
   // A newly added arrow alone does not prove a native bow/crossbow launch.
   // Native launch hooks mark the exact arrow before durability can empty the item.

  }
 }
 /** Exact native firing stack, before durability/charging mutation, with no inferred hand. */
 public static void markNativeArrow(net.minecraft.world.entity.projectile.AbstractArrow arrow,net.minecraft.world.entity.LivingEntity shooter,ItemStack weapon){
  if(!(shooter instanceof ServerPlayer p)||arrow.m_19749_()!=p||arrow.m_9236_().m_5776_()||weapon.m_41619_()||style(weapon.m_41720_())!=3||arrow.getPersistentData().m_128441_("isekaiShot113"))return;
  PactGearAffixes.ensure(weapon);
  var shot=new Shot(Isekai.id(p),weapon.m_41777_(),setCount(p));
  shots.put(arrow,shot);
  var data=Realm.child(arrow.getPersistentData(),"isekaiShot113");
  data.m_128362_("owner",shot.owner);
  data.m_128405_("pieces",shot.pieces);
  data.m_128365_("bow",shot.weapon.m_41739_(new net.minecraft.nbt.CompoundTag()));
 }
 static ItemStack weapon(ServerPlayer p,LivingHurtEvent e){
  return weapon(p,e.getSource());
 }
 static ItemStack weapon(ServerPlayer p,net.minecraft.world.damagesource.DamageSource src){
  if(src.m_7640_()==p&&src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268464_)){
   var w=p.m_21205_();
   return style(w.m_41720_())==3?null:w;
  }
  if(!src.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268739_))return null;
  var shot=shots.get(src.m_7640_());
  return shot!=null&&shot.owner.equals(Isekai.id(p))?shot.weapon:null;
 }
 static String rhythm(ServerPlayer p){
  var a=rhythms.get(p);if(a==null)return "";
  long t=p.m_9236_().m_46467_();
  String combo=a.hits>0&&t-a.last<=(a.style==3?65:38)?"Combo "+a.hits+"/"+need(a.style):"";
  return combo+(t<a.until?" Phản công!":t<a.ready?" Né "+((a.ready-t+19)/20)+"s":"");
 }
 static void hit(LivingHurtEvent e){
  if(e.getEntity() instanceof ServerPlayer q&&e.getSource().m_7639_() instanceof Mob mob){
   int protection=PactNebula.armor(q)+PactNebula.guard(q);
   if(protection>0)e.setAmount(e.getAmount()*(100-protection)/100f);
   if(setCount(q)>=4)e.setAmount(e.getAmount()*.96f);
   if(mob.m_19880_().contains("ik_elite")&&n(q,"elite010")<=Star.now()){
    set(q,"elite010",Star.now()+5);
    Isekai.fx(q,mob.m_20148_().hashCode()%2==0?"weakness":"slowness",2,0);
   }
  }
  if(!(e.getSource().m_7639_() instanceof ServerPlayer p)||!(e.getEntity() instanceof Monster m)||PactRescue.fallen(p))return;
  var a=rhythms.computeIfAbsent(p,k->new Rhythm());long t=p.m_9236_().m_46467_();
  var w=weapon(p,e);if(w==null)return;
  int s=style(w.m_41720_()),set=s==3?shots.get(e.getSource().m_7640_()).pieces:setCount(p);
  UUID id=m.m_20148_();
  boolean same=id.equals(a.enemy)&&s==a.style;
  float bonus=.01f*PactHarbor.power(w)+(set>=2?.03f:0)+(set>=6?.05f:0)+(same&&a.crack>t?.08f:0);
  if(set>=4&&job(p)>=0){
   var arena=PactEncounter.room(p);
   if(arena!=null&&m.m_19880_().contains("ik_room_"+arena.id))bonus+=.01f*(Math.min(32,n(p,"skyMaster"+job(p)))/4);
  }
  if(t<a.until){bonus+=.3f;a.until=0;Isekai.bar(p,"§6Phản công +30%");}
  if(!same||t-a.last>=5){
   a.hits=next(a.hits,t-a.last,same,s);a.last=t;a.enemy=id;a.style=s;
   if(!same)a.crack=0;
   if(a.hits==need(s)){
    bonus+=s==1?.25f:s==3?.20f:.12f;
    if(s==2)a.crack=t+60;
    if(s==3)debuff(m,"slowness",2,0);
    if(set>=6)PactAscent.drain(p,1);
    Isekai.bar(p,"§6"+new String[]{"","Kiếm • Chí mạng","Rìu • Phá giáp","Cung • Hãm chân","Liên kích"}[s]);
    Isekai.cmd(p,"particle minecraft:"+(n(p,"glow010")==1?"end_rod":"crit")+" ~ ~1 ~ 0.6 0.5 0.6 0.08 14");
   }
  }
  e.setAmount(e.getAmount()*(1+bonus));
 }
 static void towerInfo(ServerPlayer p,int op,java.util.function.Consumer<String> reply){
  if(op==30||op==31){
   var rows=PactFrontier.top(db(p).root.m_128469_("story/"+PactFrontier.board(op==31)));
   reply.accept("§6Top 10 • "+(op==30?"Solo":"Tổ đội")+" • Kỷ lục Tháp 1.000 tầng");
   String legacy=d(p).m_128461_(op==30?"legacy/frontierSoloBest":"legacy/frontierPartyBest");
   if(!legacy.isEmpty())reply.accept("§7Kỷ lục cá nhân bản cũ • T"+legacy);
   if(PactHeritage.old(p).compareTo(java.math.BigInteger.valueOf(500))>0)
    reply.accept("Di sản • T"+PactHeritage.old(p)+" • Quà đã nhận "+n(p,"legacy/paid")+" mảnh");
   if(rows.isEmpty())reply.accept("Chưa có thành tích.");
   int i=0;for(var row:rows)reply.accept("§e"+(++i)+". "+row.name()+" §bT"+row.depth());
   for(String key:new String[]{"endless/"+PactFrontier.board(op==31),op==31?"frontierParty":"frontierSolo"}){
    reply.accept(key.startsWith("endless/")?"§6Vô Tận mới":"§6Di sản • Kỷ lục cũ");
    i=0;
    for(var row:PactFrontier.top(db(p).root.m_128469_(key)))
     if(row.depth().compareTo(java.math.BigInteger.valueOf(500))>0)reply.accept((++i)+". "+row.name()+" • T"+row.depth());
    if(i==0)reply.accept("Chưa có thành tích.");
   }
   return;
  }
  if(op==32){
   boolean current=n(p,"season010")==season();
   int c=current?n(p,"chapter010"):0;
   reply.accept("§6Mùa "+seasonLabel()+" • "+(current?n(p,"points010"):0)+"/30 • "+(c<3?chapters[c]+" "+goals[c]:"Hoàn thành"));
   reply.accept("§bMảnh Tinh Vân "+n(p,"shards010")+" • Phiếu "+n(p,"trader010")+" • Bộ nghề "+setCount(p)+"/6");
   if(job(p)>=0)reply.accept("Tinh thông "+role(p)+" • "+n(p,"skyMaster"+job(p))+"/32 • 4 món bộ nghề • +1% mỗi 4 bậc");
   if(n(p,"skyOrigin")==1)reply.accept("§6Danh hiệu • Người viết lại Khởi Nguyên");
   reply.accept("T501–2500 • Mốc lưu 72 giờ • Boss kỷ lục tăng tinh thông nghề");
   reply.accept("Tầng kỷ lục mới +1 • Boss +3 • Săn quái mỗi ngày +2 • Sau T2500 mở Vô tận");
   reply.accept("Nhiệm vụ ngày • "+target()+" "+(n(p,"day010")==day()?n(p,"kills010"):0)+"/8");
   if(!team(p,true).isEmpty()){
    var g=group(p,true);reply.accept("Boss bang mùa này "+(g.m_128451_("cycle010")==season()?g.m_128451_("stars010"):0)+" • Mỗi 5 boss +5 sao quỹ");
   }
   return;
  }
 }
 static boolean trader(ServerPlayer p,java.util.function.Consumer<String> reply){
  if(n(p,"trader010")<1){reply.accept("Tìm thương nhân trong tháp để nhận phiếu.");return false;}
  inc(p,"trader010",-1);int color=day()%3+1;
  inc(p,PactAwake.key(color,2),1);reply.accept("§aThương nhân • Ngọc "+PactAwake.GEM[color]+" II");return true;
 }
}
