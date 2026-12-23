package vn.isekai;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai.Room;
import static vn.isekai.Pact.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactPantheon {
 static final Map<LivingEntity,String> wards=Collections.synchronizedMap(new WeakHashMap<>());
 static final String[] RANK={"Thủ lĩnh","Cấp cao","Đại boss","Chúa tể","Tối thượng"};
 static final String[] LORD={"Tinh Đế • Hai Mặt Trăng","Aelia • Nữ Vương Bão","Dravon • Long Hoàng",
  "Nihil • Kẻ Nuốt Gương","Solenne • Thần Phán Xét","Origin • Đấng Sáng Thế"};
 static final String[] GREAT={"Ưng Vương Bạc","Cốt Long Thái Cổ","Kẻ Dệt Hư Vô","Thiên Sứ Đọa Lạc","Tàn Tro Vĩnh Hằng"};
 static final String[] ELEMENT={"Nguyệt","Phong","Hỏa","Hư","Lôi","Băng"};
 static final String[] DEBUFF={"darkness","levitation","weakness","blindness","mining_fatigue","slowness"};
 static final String[] FX={"end_rod","cloud","flame","reverse_portal","electric_spark","snowflake"};
 static final String[] SOUND={"block.amethyst_block.chime","entity.phantom.flap","entity.ender_dragon.growl","entity.enderman.teleport","entity.lightning_bolt.thunder","block.glass.break"};
 static final String[] SAFE={"Tâm ≤6 ô","Ngoài tâm ≥7 ô","Trục Bắc–Nam","Trục Đông–Tây","Vành 4–9 ô","Hai đường chéo","Phía Đông hoặc Tây ≥4 ô","Phía Bắc hoặc Nam ≥4 ô",
  "Song Nguyệt • Hai tâm Đông/Tây 6 ô","Mắt Bão • Nấp góc Đông Bắc hoặc Tây Nam",
  "Long Mạch • Hai dải Bắc/Nam 5 ô","Kính Vỡ • Né cả hai đường chéo",
  "Cổng Trời • Bốn góc cách trục ≥4 ô","Nhật Thực • Vành 6–9 ô ngoài hai trục"};
 static final String[] ORIGIN={"Hạt sáng","Mạch gió","Vảy lửa","Gương vỡ","Thiên lôi","Đông kết","Trăng đôi","Bão nổi","Long tức","Nghịch chuyển","Song hệ","Băng hà","Nhật thực","Cánh trời","Tái rèn","Hố đen","Thần phạt","Tận diệt","Hư vô","Phán Quyết"};
 static final int[] SCRIPT={0,2,1,5,3,0,1,2,3,1,4,2,7,1,3,6,4,5,1,13};
 static final String[] RELIC={"Nguyệt Ảnh","Thiên Phong","Long Hỏa","Hư Kính","Thần Lôi","Khởi Nguyên","Ma Diệm","Dạ Nguyệt","Phệ Hồn","Hắc Long","Ma Kiếm Vĩnh Hằng","Thánh Quang","Chiến Thần","Không Giới","Thiên Phạt","Thần Kiếm Thời Không","Song Nguyệt","Thiên Khởi","Diệt Hồn","Vô Cực","Vĩnh Hằng Thần Kiếm"};
 static boolean applies(Stage st){return st.boss&&st.n>=500&&st.n<=2500&&!PactHeritage.active(st);}
 static int rank(int f){return f%500==0?4:f%100==0?3:f%100==50?2:f%10==0?1:0;}
 static int family(int f){return (f-401)/100;}
 static String name(int f){
  if(f>1000)return PactChapters.name(f);
  if(f%100==0)return LORD[family(f)];
  if(rank(f)==2)return GREAT[family(f)-1];
  return (rank(f)==0?"Kẻ săn ":"Vương vệ ")+PactRegions.zone(f).name();
 }
 static int element(int f,int phase){
  if(f==1000)return (phase-1)%6;
  if(f==500)return phase<=5?0:2;
  if(f>=1500&&f%500==0)return ((phase-1)/5+family(f))%6;
  if(f%100==0)return family(f)%6;
  return (family(f)+(f%100)/5+((phase-1)/4))%6;
 }
 static int mode(int f,int phase,int turn){
  if(f%100==0&&phase>=3&&turn%3==1)return 8+family(f)%6;
  if(f==1000&&turn==0)return SCRIPT[phase-1];
  if(f==1000)return (SCRIPT[phase-1]+turn*3)%8;
  return Math.floorMod((f/5)*3+phase*(1+rank(f))+turn*5,8);
 }
 static boolean safe(int mode,double x,double z){
  double d=x*x+z*z;
  return switch(mode){
   case 4->d>=16&&d<=81;case 5->Math.abs(Math.abs(x)-Math.abs(z))<=2;
   case 6->Math.abs(x)>=4;case 7->Math.abs(z)>=4;
   case 8->Math.pow(Math.abs(x)-6,2)+z*z<=12;
   case 9->(x>=2&&z<=-2)||(x<=-2&&z>=2);
   case 10->Math.abs(Math.abs(z)-5)<=2;
   case 11->Math.abs(Math.abs(x)-Math.abs(z))>=3;
   case 12->Math.abs(x)>=4&&Math.abs(z)>=4;
   case 13->d>=36&&d<=81&&Math.abs(x)>1&&Math.abs(z)>1;
   default->PactFrontier.safe(mode,x,z);
  };
 }
 static final String[] WEAK={"trong 4 ô","cách boss ít nhất 4 ô","đang cúi","khi boss đang niệm","khi boss vỡ giáp"};
 static int weakness(int floor,int phase){return ((floor-500)/5+(phase-1)/3)%5;}
 static float strike(ServerPlayer p,Room r,float damage){
  if(!applies(r.plan)||r.training)return damage;
  var life=Titan.alive.get(r.chief);
  if(life==null||life.lock>0)return damage;
  double d=p.m_20275_(r.chief.m_20185_(),r.chief.m_20186_(),r.chief.m_20189_());
  boolean exploit=switch(weakness(r.plan.n,life.phase)){
   case 0->d<=16;case 1->d>=16;case 2->p.m_6144_();
   case 3->life.cast>=0||PactFrontier.map(r).due>r.seconds;
   default->life.stun>0;
  };
  return exploit?damage*1.12f:damage;
 }
 // Keep one HP above the next threshold until the current seal resolves.
 // Applied inside Life.take, after counter and stun multipliers.
 static long limitHit(Titan.Life life,long damage){
  if(life.floor!=1000||life.lock>0)return damage;
  long floor=PactBossScale.ceiling(life.max,life.phase+1,life.phases);
  if(damage<life.hp-floor)return damage;
  for(Room r:PactAscent.runs.keySet()){
   if(r.training||r.chief==null||Titan.alive.get(r.chief)!=life)continue;
   if(PactFrontier.map(r).resolvedPhase!=life.phase)return Math.max(0,life.hp-floor-1);
   break;
  }
  return damage;
 }
 static int form(int phase,int phases){return Math.min(2,(phase-1)*3/phases);}
 static int formFor(int floor,int phase,int phases){
  return floor%500==0?(phase-1)/5:form(phase,phases);
 }
 static int model(int f,int form){return 720000+8*((f-500)/5)+form;}
 static String selector(Room r){return "@e[type=minecraft:item_display,tag=ik_crown_"+r.id+",distance=..75,limit=1]";}
 static String transform(int form,boolean spread){
  float w=1.1f+.24f*form+(spread?.48f:0);
  return "{translation:[0f,"+(spread?.95f:.55f)+"f,0f],scale:["+w+"f,"+w+"f,1f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}";
 }
 static void pose(ServerLevel l,Room r,int form,boolean spread){
  Isekai.at(l,r,"data merge entity "+selector(r)+" {start_interpolation:0,interpolation_duration:12,transformation:"+transform(form,spread)+"}");
 }
 static boolean crown(ServerLevel l,Room r,int form){
  String sel=selector(r);
  String item="{id:\"minecraft:knowledge_book\",Count:1b,tag:{CustomModelData:"+model(r.plan.n,form)+"}}";
  if(Isekai.at(l,r,"execute as "+Isekai.id(r.chief)+" on passengers if entity @s[tag=ik_crown_"+r.id+"]")>0){
   Isekai.at(l,r,"data merge entity "+sel+" {item:"+item+"}");
   pose(l,r,form,false);
   return true;
  }
  Isekai.at(l,r,"kill "+sel);
  if(Isekai.at(l,r,"summon item_display ~ ~2 ~ {Tags:[\"ik_guard\",\"ik_crown_"+r.id+"\"],billboard:\"vertical\",brightness:{sky:15,block:15},item_display:\"none\",item:"+item+",transformation:"+transform(form,false)+"}")<=0)return false;
  if(Isekai.at(l,r,"ride "+sel+" mount "+Isekai.id(r.chief))<=0){Isekai.at(l,r,"kill "+sel);return false;}
  pose(l,r,form,true);
  return true;
 }
 static void pulse(ServerLevel l,Room r,List<ServerPlayer> players){
  if(!applies(r.plan)||!r.plan.bossWave(r.phase)||r.training)return;
  var m=PactFrontier.map(r);
  var life=r.chief==null?null:Titan.alive.get(r.chief);
  if(life==null||life.hp<=0||!r.chief.m_6084_()){
   if(m.visual>0){PactSignals.clear(l,r);Isekai.at(l,r,"kill "+selector(r));m.visual=0;}
   return;
  }
  int f=r.plan.n,ph=life.phase,now=r.seconds,form=formFor(f,ph,life.phases);
  // Stagger checks across rooms. Recover a failed mount or a lost display.
  if(m.bossPhase==ph&&Math.floorMod(now+r.id,5)==0&&
     (m.visual==0||Isekai.at(l,r,"execute as "+Isekai.id(r.chief)+" on passengers if entity @s[type=minecraft:item_display,tag=ik_crown_"+r.id+"]")<=0)){
   m.visual=crown(l,r,form)?1+form:0;
   if(m.visual>0&&m.due==0)pose(l,r,form,false);
  }
  if(m.bossPhase!=ph){
   boolean first=m.bossPhase==0;
   m.bossPhase=ph;
   PactSignals.transition(l,r,players,ph);
   if(!first){m.due=0;m.turn=0;m.last=now;}
   if(first&&m.due==0)m.last=now;
   if(m.visual!=1+form){
    m.visual=1+form;
    if(!crown(l,r,form))m.visual=0;
    r.chief.m_6593_(Component.m_237113_(name(f)+" • "+(f%500==0?PactChapters.FORMS[f/500-1][form]:new String[]{"Thức tỉnh","Bộc phát","Siêu việt"}[form])));
    PactWild.label(r.chief,r.plan.depth.toString(),0,net.minecraft.ChatFormatting.AQUA);
    Isekai.at(l,r,"execute at "+Isekai.id(r.chief)+" run particle minecraft:totem_of_undying ~ ~1 ~ 1 1 1 0.2 48");
   }
   int e=element(f,ph);
   wards.put(r.chief,DEBUFF[e]);
   for(var p:players)if(PactAscent.inRoom(p,r)){
    Isekai.say(p,"§6"+name(f)+" • "+RANK[rank(f)]+" • P"+ph+" "+(PactChapters.label(f,ph)));
    Isekai.say(p,"§bHệ "+ELEMENT[e]+" • Kháng "+new String[]{"bóng tối","bay lên","suy yếu","mù","mệt mỏi","làm chậm"}[e]+" • +12% khi "+WEAK[weakness(f,ph)]);
   }
   Isekai.at(l,r,"playsound minecraft:"+SOUND[e]+" hostile @a[distance=..38] ~ ~ ~ 0.65 "+(0.8+.15*form));
  }
  if(life.lock>0||life.stun>0){if(m.due>0)m.due++;return;}
  if(m.due==0){
   int period=18-rank(f)*2-Math.min(2,form);
   boolean opening=f==1000&&m.turn==0;
   if(!opening&&(now-m.last<period||life.cast>=0))return;
   m.mode=mode(f,ph,m.turn++);m.due=now+5;
   pose(l,r,form,true);
  }
  int e=element(f,ph);
  boolean pair=f==1000&&ph>=11&&ph<=15||f>=2200&&ph>=11;
  boolean barrier=f==1000&&ph>=16&&ph<=19;
  int second=(e+3)%6;
  String warning=(barrier?"Phá kết giới • ":f==1000&&ph==20?"Phán Quyết • ":"")+ELEMENT[e]+(pair?" + "+ELEMENT[second]:"")+" • "+SAFE[m.mode]+" • Theo viền xanh";
  if(now<m.due){
   life.wait=Math.max(life.wait,m.due-now+1);
   for(var p:players)if(PactAscent.inRoom(p,r)){
    if(m.due-now==5&&p.f_8906_!=null&&Math.hypot(p.m_20185_()-r.x-.5,p.m_20189_()-.5)>12
       &&!safe(m.mode,p.m_20185_()-r.x-.5,p.m_20189_()-.5)){
     p.m_8999_(l,r.x+.5,80,4.5,180,0);
     Isekai.bar(p,"§bThu hồi về tâm • Chọn lối né");
    }
    boolean ok=safe(m.mode,p.m_20185_()-r.x-.5,p.m_20189_()-.5);
    if(m.due-now==5)Isekai.say(p,"§6"+warning+" • 5 giây");
    Isekai.bar(p,(ok?"§a✓ ":"§c⚠ ")+warning+" • "+(m.due-now)+"s");
   }
   return;
  }
  pose(l,r,form,false);
  r.chief.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND);
  if(pair)Isekai.at(l,r,"particle minecraft:"+FX[second]+" ~ ~1 ~ 5 1 5 0.1 60");
  boolean broken=false;
  Isekai.at(l,r,"particle minecraft:"+FX[e]+" ~ ~1 ~ 5 1 5 0.1 60");
  for(var p:players)if(PactAscent.inRoom(p,r)){
   UUID id=Isekai.id(p);
   if(safe(m.mode,p.m_20185_()-r.x-.5,p.m_20189_()-.5)){
    broken=true;
    life.open.merge(id,l.m_46467_()+80L,Math::max);
    Isekai.fx(p,"resistance",3,0);
    PactChapters.counter(p);
    Isekai.bar(p,"§aĐiểm yếu lộ ra • Phản công 4 giây để phá giáp");
   }else{
    if(pair)Isekai.fx(p,DEBUFF[second],1,0);
    Isekai.fx(p,DEBUFF[e],e==1?1:PactChapters.curse(p),0);
    Isekai.cmd(p,"damage @s "+(2+rank(f))+" minecraft:magic");
   }
  }
  if(!barrier||broken)m.resolvedPhase=ph;
  else for(var p:players)if(PactAscent.inRoom(p,r))Isekai.say(p,"§cKết giới còn nguyên • Một người cần vào vùng an toàn");
  m.last=now;m.due=0;
 }
 @SubscribeEvent public static void resist(MobEffectEvent.Applicable event){
  var entity=event.getEntity();
  if(!entity.m_19880_().contains("ik_chief")||!Titan.alive.containsKey(entity))return;
  String key=wards.getOrDefault(entity,"");
  if(!key.isEmpty()&&new ResourceLocation("minecraft",key).equals(ForgeRegistries.MOB_EFFECTS.getKey(event.getEffectInstance().m_19544_())))
   event.setResult(Event.Result.DENY);
 }
 static void defeat(ServerPlayer p,Stage st){
  if(!applies(st))return;
  String key="hunt020_"+st.n;
  if(n(p,key)==0){
   set(p,key,1);
   PactChapters.reward(p,st.n);
   if(st.n>500){
    int c=(st.n-1)/500;
    inc(p,"chapterEssence"+c,1);
    if(st.n%100==0)Isekai.say(p,"§b"+PactChapters.ESSENCE[c]+" • "+n(p,"chapterEssence"+c)+" • Khảm tự động khi nhận kiếm");
   }
   Isekai.say(p,"§6Nhật ký săn boss • "+name(st.n)+(st.n%100==0?" • Mở kiếm "+RELIC[family(st.n)]:""));
  }
 }
 static String journal(ServerPlayer p){
  int count=0,next=0;
  var lines=new StringJoiner("\n");
  for(int f=500;f<=2500;f+=5){
   boolean won=n(p,"hunt020_"+f)==1;
   if(won&&f>500)count++;
   if(!won&&next==0)next=f;
   if(f%100==0)lines.add("T"+f+" "+RELIC[family(f)]+" • "+(!won?"Chưa hạ":n(p,"blade020_"+f)==1?"Đã nhận":"Có thể nhận kiếm"));
  }
  if(next>0)lines.add("Còn thiếu T"+next+" • "+name(next)+" • "+RANK[rank(next)]+" • "+ELEMENT[element(next,1)]);
  for(int start=505;start<=2405;start+=100){
   var row=new StringJoiner(", ");
   for(int f=start;f<start+100;f+=5)if(n(p,"hunt020_"+f)==1)row.add(""+f);
   lines.add("Đã hạ "+start+"–"+(start+95)+" • "+(row.length()==0?"Chưa có":row));
  }
  for(int i=0;i<5;i++)if(n(p,"chapterPaid"+500*(i+1))==1)lines.add("✦ "+PactChapters.GIFT[i]);
  for(var entry:PactFrontier.top(Realm.child(world(p),"eternityHall")))lines.add("Vinh danh T2500 • "+entry.name());
  return "Nhật ký • "+count+"/400 • T500 riêng\n"+lines;
 }
 static String claim(ServerPlayer p){
  for(int f=500;f<=2500;f+=500)PactChapters.reward(p,f);
  for(int f=500;f<=2500;f+=100){
   String key="blade020_"+f;
   if(n(p,"hunt020_"+f)!=1||n(p,key)!=0)continue;
   boolean space=false;
   for(int slot=0;slot<36;slot++)if(p.m_150109_().m_8020_(slot).m_41619_()){space=true;break;}
   if(!space)return "Túi đầy • Dọn một ô rồi nhận lại.";
   var item=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft","netherite_sword")));
   item.m_41714_(Component.m_237113_("§6Kiếm "+RELIC[family(f)]+" • T"+f));
   item.m_41784_().m_128405_("skyBlade020",f);
   PactChapters.socket(p,item,f);
   item.m_41784_().m_128405_("Unbreakable",1);
   if(!p.m_150109_().m_36054_(item))return "Túi đầy • Dọn một ô rồi nhận lại.";
   set(p,key,1);
   return "Đã nhận kiếm "+RELIC[family(f)]+" • +8% sát thương cận chiến lên boss tháp, +15% trong chương tương ứng.";
  }
  return "Không có kiếm chờ nhận • Hạ boss mỗi 100 tầng từ T500.";
 }
 static float blade(ServerPlayer p,Room r,float damage){
  var stack=p.m_21205_();
  if(!applies(r.plan)||r.training||stack.m_41783_()==null)return damage;
  int floor=stack.m_41783_().m_128451_("skyBlade020");
  if(floor<500||floor>2500||floor%100!=0||n(p,"hunt020_"+floor)!=1)return damage;
  return damage*(family(floor)==family(r.plan.n)?1.15f:1.08f);
 }
}
