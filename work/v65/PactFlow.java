package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;

/** Transient combat state. Never written to player NBT. */
final class PactFlow {
 static final String[] bonus=list("Kiếm vũ • quét 5 mục tiêu|Huyết nộ • hồi 4 HP khi trúng|Thành trì • kháng sát thương đội 4s|Hỏa ngục • cháy 9s|Băng ngục • suy yếu 5s|Hư không • hất lên|Ảnh kích • +40% lực|Độc chướng • làm chậm 5s|Song sát • +35% lực mỗi đòn|Xuyên tâm • +50% ở xa ≥10 ô|Truy dấu • phát sáng 8s|Ma tiễn • hồi 12 MP|Thánh lễ • thêm 5 HP cả đội|Hòa âm • thêm 8 MP cả đội|Hộ thuẫn • hấp thụ 6s|Tử khí • suy yếu II 6s|Huyết khế • hồi 5 HP khi trúng|Tinh vân • làm chậm 3s");
 static final class Chain {
  int mask,until;
  boolean add(int slot,int time){
   int bit=1<<slot;
   if(time>until||(mask&bit)!=0)mask=0;
   mask|=bit;until=time+80;
   if(Integer.bitCount(mask)<3)return false;
   mask=0;return true;
  }
 }
 static final Map<UUID,Chain> chains=new HashMap<>();
 record Charge(int start,ServerLevel level,Vec3 origin,Run room){}
 static final Map<UUID,Charge> charging=new HashMap<>();
 static void reset(UUID u){chains.remove(u);charging.remove(u);}
 static boolean link(ServerPlayer p,int slot){
  return chains.computeIfAbsent(id(p),u->new Chain()).add(slot,tick);
 }
 static String status(ServerPlayer p){
  if(charging.containsKey(id(p)))return "✦ Tụ lực";
  var c=chains.get(id(p));
  if(c==null||tick>c.until||c.mask==0)return role(p);
  return "Liên chiêu "+Integer.bitCount(c.mask)+"/3 · "+((c.until-tick+19)/20)+"s";
 }
 static void charge(ServerPlayer p){
  charging.put(id(p),new Charge(tick,p.m_284548_(),p.m_20182_(),runs.get(id(p))));
  Isekai.bar(p,"✦ Tụ lực • đứng trong 2 ô");
 }
 static void update(){
  if(tick%20==0)chains.values().removeIf(c->tick>c.until||c.mask==0);
  if(charging.isEmpty())return;
  for(var u:new ArrayList<>(charging.keySet())){
   var p=find(u);var c=charging.get(u);
   if(c==null)continue;
   if(!free(p)||job(p)<0||job(p)>=ult.length||p.m_284548_()!=c.level||runs.get(u)!=c.room||games.containsKey(u)||p.m_20182_().m_82554_(c.origin)>4||p.m_5803_()){
    charging.remove(u);if(p!=null)Isekai.bar(p,"Đã ngắt tụ lực");continue;
   }
   int age=tick-c.start;
   if(age>=20){charging.remove(u);cast(p,15,true);continue;}
   if(age%4!=0)continue;
   Isekai.bar(p,"✦ "+"▰".repeat(age/4)+"▱".repeat(5-age/4)+" • "+ult[job(p)]);
   if(!busy)for(int j=0;j<6;j++){
    double a=j*Math.PI/3+age*.14,r=1.7-age*.07;
    PactArt.dot(p,PactArt.colors[job(p)],p.m_20182_().m_82520_(Math.cos(a)*r,.15+age*.07,Math.sin(a)*r));
   }
  }
 }
 static void restore(ServerPlayer p,int amount){set(p,"mana",Math.min(100,n(p,"mana")+amount));}
 static void heal(ServerPlayer p,ServerPlayer q,float amount){
  float before=q.m_21223_();q.m_5634_(amount);
  float gain=Math.max(0,q.m_21223_()-before);
  if(gain<=0)return;
  assist(p,q);
  var r=runs.get(id(p));if(r!=null)r.battle.stats(p).healed+=gain;
 }
 static void support(ServerPlayer p,List<ServerPlayer> allies,int branch){
  if(branch==11)restore(p,12);
  for(var q:allies)switch(branch){
   case 2->fx(q,"resistance",4);
   case 12->heal(p,q,5);
   case 13->restore(q,8);
   case 14->fx(q,"absorption",6);
  }
 }
 static float impact(ServerPlayer p,Mob m,int branch){
  switch(branch){
   case 3->m.m_20254_(9);
   case 4->debuff(m,"weakness",5,0);
   case 5->m.m_5997_(0,.55,0);
   case 6->{return 1.4f;}
   case 7->debuff(m,"slowness",5,2);
   case 8->{return 1.35f;}
   case 9->{return p.m_20280_(m)>=100?1.5f:1;}
   case 10->debuff(m,"glowing",8,0);
   case 15->debuff(m,"weakness",6,1);
   case 17->debuff(m,"slowness",3,4);
  }
  return 1;
 }
}
