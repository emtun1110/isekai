package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.say;
import static vn.isekai.Star.id;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactAwake {
 static float incoming(int size){return size<=1?.90f:size==2?.96f:1f;}
 static final String[] GEM={"","Hồng","Lam","Lục"};
 static final String[] AFF={"Chưa giám định","Cuồng nộ","Hộ mệnh","Sinh lực"};
 static final String[] QUALITY={"Thường","Hiếm","Sử thi","Huyền thoại"};
 static final String[] BOON={"","Tốc độ","Kháng đòn","Hồi phục"};
 static final String[] PATH={"Chưa chọn","Tiên phong","Hộ vệ","Y sư"};
 static final String[] TROPHY={"Nanh","Vảy","Ấn","Sừng","Lông","Tim"};
 static int value(ItemStack x,String key){return x.m_41783_()==null?0:Math.max(0,Math.min(20,x.m_41783_().m_128451_("ik33"+key)));}
 static void put(ItemStack x,String key,int v){x.m_41784_().m_128405_("ik33"+key,v);}
 static int tier(ItemStack x){return value(x,"L");}
 static boolean gear(ItemStack x){return !x.m_41619_()&&x.m_41613_()==1&&x.m_41776_()>0;}
 static int cost(int level){return 2+level;}
 static int chance(int level,int fails){return Math.min(100,100-level*4+10*fails);}
 static String key(int color,int grade){return "jewel33_"+color+"_"+grade;}
 static int rank(ServerPlayer p){return Math.min(3,Math.max(0,n(p,"beast33_"+Eternal.pet(p))));}
 static int pet(ServerPlayer p){return (Eternal.pet(p)+rank(p)*3)%14;}
 static int floor(ServerPlayer p){return Isekai.book(p).best().min(java.math.BigInteger.valueOf(1000000)).intValue();}
 static int branch(ServerPlayer p){return Math.min(3,Math.max(0,n(p,"path33_"+job(p))));}
 static int mask(ServerPlayer p){return n(p,"book33")&63;}
 static String trophy(int i){return TROPHY[i]+" "+Boss13.NAME[i];}
 static String goal(ServerPlayer p){
  int i=n(p,"pin33")-1;
  return i<0||i>=6?"":trophy(i)+" • tầng "+(5+i*5)+" + 30n";
 }
 static void loot(ServerPlayer p,Isekai.Room r){loot(p,r.plan);}
 static void loot(ServerPlayer p,Stage stage){
  int i=Boss13.family(stage.depth),color=i%3+1;
  String seal="seal33_"+stage.depth;
  if(n(p,seal)==0){
   set(p,seal,1);
   say(p,"§dẤn "+Rift.title(stage).split(" • ")[0]+" • T"+stage.depth);
   int next=Math.max(1,n(p,"nextSeal33"));
   while(next<20000000&&n(p,"seal33_"+(next*5))>0)next++;
   set(p,"nextSeal33",next);
  }
  int old=mask(p);
  set(p,"book33",old|(1<<i));
  inc(p,"trophy33_"+i,1);
  inc(p,key(color,1),1);
  if(n(p,"pin33")==i+1)set(p,"pin33",0);
  say(p,"§6Tự nhặt • "+trophy(i)+" +1 • Ngọc "+GEM[color]+" I +1");
  if(old!=63&&mask(p)==63)say(p,"§dĐạt danh hiệu Tinh Chủ • +3% sát thương quái vĩnh viễn");
 }
 static String describe(ItemStack x){
  int k=Math.min(3,value(x,"A")),g=Math.min(3,value(x,"G"));
  return "+"+tier(x)+" • "+AFF[k]+(k>0?" "+value(x,"V")+"%":"")+" • "+(g>0?GEM[g]+" "+value(x,"Q"):value(x,"O")>0?"Ô trống":"Chưa mở ô");
 }
 static String pages(ServerPlayer p){
  String all=view(p);int at=all.lastIndexOf("|Tinh Chủ");
  return all.substring(0,at)+"\n"+all.substring(at+1);
 }
 static String view(ServerPlayer p){
  var x=p.m_21205_();int level=tier(x),rank=rank(p),stage=floor(p);
  var lines=new StringJoiner("|");
  lines.add("Ví "+Star.get(p,"star")+" ★ • Đỉnh "+stage);
  if(gear(x)){
   lines.add(describe(x));
   if(level<20)lines.add("Rèn +"+(level+1)+" • "+cost(level)+"★ • "+chance(level,value(x,"F"))+"%").add("Bảo hiểm +5★ • trượt giữ cấp");
  }else lines.add("Cầm món có độ bền để rèn");
  for(int i=1;i<=3;i++)lines.add(GEM[i]+" I/II/III • "+n(p,key(i,1))+"/"+n(p,key(i,2))+"/"+n(p,key(i,3)));
  lines.add(Artisan.label(Eternal.pet(p))+" • "+QUALITY[rank]+" • "+BOON[rank]);
  if(rank<3)lines.add("→ "+Artisan.label((Eternal.pet(p)+3*(rank+1))%14)+" • "+QUALITY[rank+1]+" • "+BOON[rank+1]+" • "+(10+rank*10)+"★");
  int path=n(p,"petPath34_"+Eternal.pet(p));
  if(rank>0&&path>0&&path<4)lines.add("Linh thú • "+PATH[path]+" • "+Math.max(0,n(p,"petReady34")-Star.now())+"s");
  lines.add(role(p)+" • "+PATH[branch(p)]).add("Tầng 50 chọn nhánh • 100 mở chiêu");
  lines.add(mask(p)==63?"Tinh Chủ • +3% công":"Tinh Chủ • "+Integer.bitCount(mask(p))+"/6");
  for(int i=0;i<6;i++)lines.add((n(p,"pin33")==i+1?"★ ":"")+trophy(i)+" ×"+n(p,"trophy33_"+i)+" • T"+(i*5+5)+" + 30n");
  return lines.toString();
 }
 static boolean upgrade(ItemStack x,boolean insured,int roll){
  int l=tier(x),fail=value(x,"F");
  if(l>=20)return false;
  if(roll<chance(l,fail)){put(x,"L",l+1);put(x,"F",0);return true;}
  put(x,"F",Math.min(10,fail+1));
  if(!insured&&l>0)put(x,"L",l-1);
  return false;
 }
 static int fail(ServerPlayer p,String why){PactWire.feedback(p,why);say(p,"§e"+why);return 0;}
 static int act(ServerPlayer p,int op,int arg){
  var x=p.m_21205_();
  if(op==0){for(String line:view(p).split("[|]"))say(p,line);return 1;}
  if(op==12){say(p,"§60.3.13 • Vô tận sau T2500 • N → Tháp Vọng Tinh • Bấm ô hôm nay để điểm danh • Mốc 3, 7, 15 ngày • Tân làng Mây Đào • Đến làng rồi mở /vuondao");return 1;}
  if(op==11&&arg>=0&&arg<=6){set(p,"pin33",arg);say(p,arg==0?"Đã bỏ ghim":goal(p));return 1;}
  if(op==10)return cast(p);
  if(op==22){
   int path=n(p,"petPath34_"+Eternal.pet(p));
   if(path<1||path>3||rank(p)<1||PactRescue.fallen(p)||p.m_5833_())return fail(p,"Chọn nhánh cho thú đã tiến hóa trước.");
   int wait=n(p,"petReady34")-Star.now();
   if(wait>0)return fail(p,"Linh thú còn hồi "+wait+"s");
   set(p,"petReady34",Star.now()+60);
   String fx=new String[]{"","strength","resistance","regeneration"}[path];
   Isekai.fx(p,fx,2+rank(p)+Math.min(3,n(p,"bond010_"+Eternal.pet(p))),0);
   var r=PactEncounter.room(p);
   if(path==3&&r!=null&&r.plan.bossWave(r.phase)){
    for(var id:r.party){
     var ally=p.m_20194_().m_6846_().m_11259_(id);
     if(ally==null||ally==p||PactRescue.fallen(ally)||!ally.m_6084_()||!Star.near(p,ally,8))continue;
     float hp=ally.m_21223_();
     ally.m_5634_(2*rank(p));
     float gain=ally.m_21223_()-hp;
     if(gain>0){
      PactEncounter.stats(r,p).given+=gain;
      PactAscent.runs.get(r).hits.add(Isekai.id(p));
     }
    }
   }
   return 1;
  }
  if(op==18||op==19)return PactChallenge.show(p,op==18);
  if(op==20||op==17){var lines=new java.util.ArrayList<String>();boolean ok=towerCheck(p,op,lines::add);if(!ok)return fail(p,lines.get(0));say(p,lines.get(0));return 1;}
  if(!idle(p)||Star.deals.containsKey(id(p))||p.m_5833_())return fail(p,"Chỉ thao tác ngoài trận và giao dịch.");
  if(op==34||op==35){
   if(arg!=token(p))return fail(p,"Trang bị đã đổi, chọn lại.");
   quotes.remove(p);
  }
  if(op>=30&&op<=44){
   int done=PactSaga.act(p,op,arg);
   if(done==1&&op>=33)PactWire.feedback(p,op==34?describe(x):"Đã thực hiện • Xem chi tiết trong chat");
   return done;
  }
  if(op==21&&arg>=1&&arg<=3){
   if(rank(p)==0)return fail(p,"Tiến hóa thú trước.");
   set(p,"petPath34_"+Eternal.pet(p),arg);say(p,"Linh thú • "+PATH[arg]);return 1;
  }
  if((op==23||op==24)&&arg>=1&&arg<=3){
   PactKit.hands(p,arg,op==23);return 1;
  }
  if(op==16){set(p,"pick33",1-n(p,"pick33"));say(p,"Hút đồ "+(n(p,"pick33")==1?"bật":"tắt"));return 1;}
  if(op==14){PactKit.sort(p);say(p,"Đã xếp túi • giữ thanh nhanh và món khóa");return 1;}
  if(op==15){set(p,"sort33",1-n(p,"sort33"));say(p,"Tự xếp "+(n(p,"sort33")==1?"bật":"tắt"));return 1;}
  if(op==13){
   int next=Math.max(1,n(p,"nextSeal33"));
   for(int k=0;k<10;k++){
    int f=(next+k)*5;var st=new Stage(java.math.BigInteger.valueOf(f),false,false);
    say(p,(n(p,"seal33_"+f)>0?"§a✓ ":"§7○ ")+"Ấn "+Rift.title(st).split(" • ")[0]+" • T"+f);
   }
   return 1;
  }
  if(op==2||op==3||op==8){
   int token=token(p);
   if(arg!=token)return fail(p,"Xác nhận đúng món và giá • /khue tinh33 "+op+" "+token+" • "+offer(p));
   quotes.remove(p);
  }
  if(op==8){
   int t=rank(p);
   if(t>=3||Isekai.val(p,"job")==0||!Star.spend(p,10+t*10))return fail(p,"Cần nghề Hội, đủ sao và thú chưa tối đa.");
   set(p,"beast33_"+Eternal.pet(p),t+1);say(p,QUALITY[t+1]+" • "+BOON[t+1]);return 1;
  }
  if(op==9&&arg>=1&&arg<=3){
   if(job(p)<0||floor(p)<50)return fail(p,"Cần nghề và kỷ lục tầng 50.");
   set(p,"path33_"+job(p),arg);say(p,PATH[arg]);return 1;
  }
  if(op==7&&arg>=1&&arg<=3){
   for(int i=1;i<=2;i++)if(n(p,key(arg,i))>=3){
    inc(p,key(arg,i),-3);inc(p,key(arg,i+1),1);say(p,GEM[arg]+" +"+(i+1));return 1;
   }
   return fail(p,"Cần 3 viên cùng màu và cùng bậc I hoặc II.");
  }
  if(!gear(x)||locked(x))return fail(p,"Cầm một trang bị có độ bền và mở khóa trước.");
  int l=tier(x),g=value(x,"G");
  switch(op){
   case 1 -> {
    if(value(x,"A")>0)return fail(p,"Đã giám định.");
    put(x,"A",ThreadLocalRandom.current().nextInt(1,4));put(x,"V",ThreadLocalRandom.current().nextInt(1,6));
   }
   case 2,3 -> {
    if(l>=20||!Star.spend(p,cost(l)+(op==3?5:0)))return 0;
    boolean ok=upgrade(x,op==3,ThreadLocalRandom.current().nextInt(100));
    say(p,ok?"§aThành công":"§eTrượt • lần sau "+chance(tier(x),value(x,"F"))+"%");
   }
   case 4 -> {
    if(value(x,"O")>0||!Star.spend(p,5))return 0;
    put(x,"O",1);
   }
   case 5 -> {
    if(g!=0||value(x,"O")!=1||arg<1||arg>3)return fail(p,"Cần một ô khảm trống.");
    int i=3;while(i>0&&n(p,key(arg,i))<1)i--;
    if(i==0)return fail(p,"Chưa có ngọc màu này.");
    inc(p,key(arg,i),-1);put(x,"G",arg);put(x,"Q",i);
   }
   case 6 -> {
    if(g<1||g>3||value(x,"Q")<1||value(x,"Q")>3)return 0;
    inc(p,key(g,value(x,"Q")),1);put(x,"G",0);put(x,"Q",0);
   }
   default -> {return 0;}
  }
  say(p,describe(x));return 1;
 }
 // Only move fresh drops of the killer's own mobs. Vanilla still handles pickup and full inventories.
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void lootNearby(net.minecraftforge.event.entity.living.LivingDropsEvent e){
  if(!(e.getEntity() instanceof Mob mob)||!(e.getSource().m_7639_() instanceof ServerPlayer p)||
     p.m_284548_()!=mob.m_9236_()||p.m_20280_(mob)>64||p.m_5833_()||!p.m_6084_()||n(p,"pick33")!=1)return;
  for(var drop:e.getDrops())drop.m_6034_(p.m_20185_(),p.m_20186_(),p.m_20189_());
 }
 @SubscribeEvent public static void picked(net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&n(p,"sort33")==1&&!p.m_5833_()&&p.f_36096_==p.f_36095_&&!Star.deals.containsKey(id(p)))PactKit.sort(p);
 }
 record Quote(ItemStack item,String state,int token){}
 static final Map<ServerPlayer,Quote> quotes=new WeakHashMap<>();
 static int token(ServerPlayer p){
  var x=p.m_21205_();
  String state=String.valueOf(x.m_41783_())+"/"+Eternal.pet(p)+"/"+rank(p);
  var old=quotes.get(p);
  if(old==null||old.item!=x||!old.state.equals(state)){
   old=new Quote(x,state,ThreadLocalRandom.current().nextInt(1,Integer.MAX_VALUE));
   quotes.put(p,old);
  }
  return old.token;
 }
 static String offer(ServerPlayer p){
  var x=p.m_21205_();int l=tier(x),t=rank(p);
  return (!gear(x)?"Cầm trang bị có độ bền":l==20?"Đã tối đa":"+"+(l+1)+" • "+chance(l,value(x,"F"))+"% • "+cost(l)+"★ / "+(cost(l)+5)+"★ BH")
   +"|"+(t==3?"Đã tối đa":Artisan.label((Eternal.pet(p)+3*(t+1))%14)+" • "+BOON[t+1]+" • "+(10+t*10)+"★");
 }
 static int cast(ServerPlayer p){
  int b=branch(p);
  if(job(p)<0||b==0||floor(p)<100||PactRescue.fallen(p)||p.m_5833_())return fail(p,"Cần nhánh nghề và tầng 100.");
  if(n(p,"burst33")>Star.now())return fail(p,"Đang hồi chiêu.");
  set(p,"burst33",Star.now()+60);
  Isekai.fx(p,new String[]{"","strength","resistance","regeneration"}[b],6,0);
  Isekai.fx(p,new String[]{"","speed","absorption","haste"}[b],6,0);
  Isekai.cmd(p,"particle minecraft:end_rod ~ ~1 ~ 1 0.6 1 0.05 34");return 1;
 }
 static int stat(ItemStack x,int type){
  return (value(x,"A")==type?value(x,"V"):0)+(value(x,"G")==type?2*value(x,"Q"):0);
 }
 @SubscribeEvent public static void combat(LivingHurtEvent e){
  if(e.getAmount()<=0)return;
  PactSaga.hit(e);
  if(e.getSource().m_7639_() instanceof ServerPlayer p&&e.getEntity() instanceof Mob){
   var x=PactSaga.weapon(p,e);if(x==null)x=ItemStack.f_41583_;
   int a=tier(x)+stat(x,1)+(branch(p)==1?5:0)+(mask(p)==63?3:0);
   int heal=stat(x,3)+(branch(p)==3?5:0);
   for(var armor:p.m_6168_()){a+=stat(armor,1);heal+=stat(armor,3);}
   e.setAmount(e.getAmount()*(1+Math.min(45,a)*.01f));
   if(heal>0&&n(p,"mend33")<=Star.now()){set(p,"mend33",Star.now()+6);PactAscent.drain(p,Math.min(3,heal*.2f));}
   int rank=rank(p);
   if(rank>0&&n(p,"boon33")<=Star.now()){
    set(p,"boon33",Star.now()+25);Isekai.fx(p,new String[]{"","speed","resistance","regeneration"}[rank],4,0);
   }
  }else if(e.getSource().m_7639_() instanceof Mob&&e.getEntity() instanceof ServerPlayer p){
   if(e.getSource().m_7639_().m_19880_().contains("ik_chief")){
    var r=PactEncounter.room(p);if(r!=null)e.setAmount(e.getAmount()*incoming(PactAscent.count(r)));
   }
   int def=stat(p.m_21205_(),2)+(branch(p)==2?5:0);
   for(var x:p.m_6168_())def+=stat(x,2)+tier(x)/4;
   e.setAmount(e.getAmount()*(1-Math.min(30,def)*.01f));
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void toss(ItemTossEvent e){
  if(e.getPlayer() instanceof ServerPlayer p){
   var x=e.getEntity().m_32055_();
   if(locked(x)&&p.m_150109_().m_36054_(x)){e.setCanceled(true);say(p,"Đồ đã khóa • /khue khoa để mở");}
  }
 }
 static boolean towerCheck(ServerPlayer p,int op,java.util.function.Consumer<String> reply){
  if(op==20){
   var room=PactEncounter.room(p);
   if(room==null){reply.accept("Hãy vào phòng tháp để xem mốc.");return false;}
   reply.accept("T"+room.plan.depth+" • Đợt "+(PactAscent.saved(p,room)+1)+" • P"+PactEncounter.saved(p,room)+" • "+PactCheckpoint.value(p,room,"elapsed")+"s"+PactCheckpoint.expires(p,room));
   return true;
  }
  if(op==17){
   var r=PactEncounter.room(p);
   if(r==null||r.phase!=0||r.training){reply.accept("Chỉ chọn khi đang chuẩn bị trong tháp.");return false;}
   var a=PactAscent.runs.get(r);
   if(a==null){reply.accept("Phòng đang thay đổi • thử lại sau.");return false;}
   if(!a.votes.add(Isekai.id(p)))a.votes.remove(Isekai.id(p));
   reply.accept("Chơi lại từ đầu • "+a.votes.size()+"/"+r.party.size()+" phiếu • cần cả đội, bấm lại để hủy.");
   return true;
  }
  return false;
 }
 static String towerRoomSummary(ServerPlayer p){
  var r=PactEncounter.room(p);
  return r==null?"Ngoài phòng tháp":"Tầng "+r.plan.depth+(r.phase==0?" • Đang chuẩn bị":" • Đợt "+r.phase+"/"+r.plan.waves);
 }
 static String towerMenu(ServerPlayer p,int op){
  if(op==45)return PactHeritage.enter(p);
  if(op>=48&&op<=53)return op==48||idle(p)&&!Star.deals.containsKey(id(p))?PactChapters.workshop(p,op):"Chỉ đổi ngoài trận và giao dịch.";
  if(op==46)return PactPantheon.journal(p);
  if(op==47)return idle(p)&&!Star.deals.containsKey(id(p))?PactPantheon.claim(p):"Chỉ nhận ngoài trận và giao dịch.";
  var lines=new java.util.ArrayList<String>();
  if(op==17||op==20)towerCheck(p,op,lines::add);
  else if(op==18||op==19)PactChallenge.info(p,op==18,lines::add);
  else if(op>=30&&op<=32)PactSaga.towerInfo(p,op,lines::add);
  else if(op==33){
   if(!idle(p)||Star.deals.containsKey(id(p))||p.m_5833_())return "Chỉ thao tác ngoài trận và giao dịch.";
   PactSaga.seasonCheck(p);
   PactSaga.trader(p,lines::add);
  }
  return String.join("\n",lines.stream().map(line->line.replaceAll("§[0-9a-fk-or]","")).toList());
 }
}
