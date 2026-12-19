package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactBattle {
 static final String[] moves=list("Lôi thập tự • né hai trục giữa|Huyết hoàn • vào tâm hoặc ra rìa|Hỏa tức • né dải dọc theo mục tiêu|Rễ trói • rời vòng tròn|Thủy triều • né dải ngang giữa|Kim đồng hồ • né đường chéo|Thiên phạt • đứng gần tâm|Hắc tinh • rời tâm|Mây Đào|Ảnh sát • rời hai điểm đối xứng|Búa bang • né nửa sân");
 static final class Stats {float damage,taken,healed;int dodges,combos;}
 final Map<UUID,Stats> scores=new HashMap<>();
 Stats stats(ServerPlayer p){return scores.computeIfAbsent(id(p),u->new Stats());}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void damage(LivingDamageEvent e){
  float amount=Math.max(0,Math.min(e.getAmount(),e.getEntity().m_21223_()));
  if(e.getEntity() instanceof ServerPlayer p){
   var r=runs.get(id(p));
   if(r!=null&&sec>=r.start)r.battle.stats(p).taken+=amount;
  }else if(e.getEntity() instanceof Mob mob&&e.getSource().m_7639_() instanceof ServerPlayer p){
   var r=runs.get(id(p));
   if(r!=null&&r.foes.contains(mob))r.battle.stats(p).damage+=amount;
  }
 }
 record Zone(int type,int x,int z,int side,int due){
  boolean inside(double a,double b){
   double d=a*a+b*b;
   return switch(type){
    case 0 -> Math.abs(a)<1.5||Math.abs(b)<1.5;
    case 1 -> d>=6.25&&d<=30.25;
    case 2 -> Math.abs(a-x)<2.5;
    case 3 -> Math.hypot(a-x,b-z)<=3;
    case 4 -> Math.abs(b)<2.5;
    case 5 -> Math.abs(a-side*b)<2.5;
    case 6 -> d>12.25;
    case 7 -> d<=16;
    case 9 -> Math.min(Math.hypot(a-x,b-z),Math.hypot(a+x,b+z))<=2.5;
    case 10 -> a*side>=0;
    default -> false;
   };
  }
  // Always sample the room axes and edges, even in reduced-effects mode.
  boolean marker(int a,int b,boolean low){
   return (!low||a%6==0||b%6==0||Math.abs(a)==Math.abs(b))&&inside(a,b);
  }
  String alert(){return "⚠ "+(due-sec)+"s "+moves[type]+(type==10?(side>0?" X+":" X-"):"");}
 }
 Zone zone;
 int wave;
 String hud(Run r){return zone==null?raidNames[r.type]+" ◆"+r.phase+" "+Math.max(0,r.end-sec)+"s":zone.alert();}
 void step(Run r,List<ServerPlayer> ps,float hp){
  if(r.type==8||ps.isEmpty()||r.type==7&&r.phase==3){zone=null;return;}
  int t=sec-r.start;
  if(zone==null&&t%(hp<.35f?8:16)==6){
   var target=ps.get(wave%ps.size());
   zone=new Zone(r.type,target.m_146903_()-r.x,target.m_146907_()-8,(wave++%2==0?1:-1),sec+3);
   r.msg("§6"+zone.alert()+" • tránh vùng lửa!");
  }
  if(zone==null)return;
  double cx=r.x+.5,cz=8.5;
  if(sec>=zone.due){
   var impact=zone;zone=null;
   for(var p:ps){
    if(!free(p))continue;
    if(!impact.inside(p.m_20185_()-cx,p.m_20189_()-cz)){stats(p).dodges++;continue;}
    r.hurt(p,4+r.diff*2);
    if(r.type==1)r.boss.m_5634_(3);
    if(r.type==2)p.m_20254_(2);
    if(r.type==3||r.type==4||r.type==5)fx(p,"slowness",2);
    if(r.type==7||r.type==9)fx(p,"weakness",3);
   }
   return;
  }
  for(var p:ps){
   boolean danger=zone.inside(p.m_20185_()-cx,p.m_20189_()-cz);
   Isekai.bar(p,(danger?"§c⚠ NÉ NGAY ":"§a✓ AN TOÀN ")+(zone.due-sec)+"s");
   if(p.f_8906_==null)continue;
   boolean low=busy||n(p,"fps")==1;
   for(int i=-6;i<=6;i+=2)for(int j=-6;j<=6;j+=2)
    if(zone.marker(i,j,low))PactArt.dot(p,"flame",new Vec3(cx+i,150.18,cz+j));
  }
 }
 void report(Run r,List<ServerPlayer> players,boolean won){
  int seconds=Math.max(1,sec-r.start);
  if(sec<r.start)return;
  var lines=new ArrayList<String>();
  for(var p:players){
   var s=stats(p);
   lines.add(String.format(Locale.ROOT,"§b%s §f%.0f ST · %.1f DPS · %.0f hồi · %.0f chịu · %d né · %d combo",name(p),s.damage,s.damage/seconds,s.healed,s.taken,s.dodges,s.combos));
  }
  String best="";
  if(!players.isEmpty()){
   var top=players.stream().max(Comparator.comparingDouble(a->stats(a).damage)).orElseThrow();
   var healer=players.stream().max(Comparator.comparingDouble(a->stats(a).healed)).orElseThrow();
   if(stats(top).damage>0)best="§eSát thương • "+name(top);
   if(stats(healer).healed>0)best+=" §aHồi máu • "+name(healer);
  }
  for(var p:players){
   say(p,"§6"+raidNames[r.type]+(won?" • Thắng":" • Kết thúc")+" • "+seconds+"s");
   if(!best.isEmpty())say(p,best);
   for(var line:lines)say(p,line);
  }
 }
}
