package vn.isekai;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import vn.isekai.Isekai.Room;
import vn.isekai.PactRegions.Kind;
import static vn.isekai.PactRegions.*;
import static vn.isekai.PactSummit.fill;

/** State owned by a single ascent. Never holds the room, world or players alive. */
final class PactSky {
 static final String[] COLORS={"Đỏ","Vàng","Lam"};
 static final String[] TILES={"red_concrete","yellow_concrete","light_blue_concrete"};
 static final String[] ELEMENT={"Hỏa","Lôi","Băng"};
 static final String[] LIGHT={"sea_lantern","shroomlight","pearlescent_froglight","glowstone","ochre_froglight"};
 static final int TOKEN=1,POWER=2,WARD=4;
 final Map<UUID,Integer> perks=new HashMap<>();
 final Set<UUID> chosen=new HashSet<>(),earnedTreasure=new HashSet<>();
 // Each new objective requires a release followed by a press in the correct place.
 final Set<UUID> ready=new HashSet<>(),holding=new HashSet<>();
 int charge,lit,coreIntegrity=100;
 static final int TIMEOUT=60;
 int start,progress,seal,armor,phase,deadline;
 boolean done;
 Kind kind=Kind.BATTLE;
 static boolean active(Room r){
  return r!=null&&!r.training&&r.plan.n>=15&&!PactHeritage.active(r.plan);
 }
 static int chapter(Room r){return index(r.plan.n)/10;}
 static boolean has(Room r,int c){return r.plan.n>=501&&r.plan.n<=2500&&(chapter(r)==c||chapter(r)==4);}
 static TowerDirector.Encounter current(Room r){return encounter(r,Math.max(1,Math.min(r.phase,r.plan.waves)));}
 static TowerDirector.Encounter encounter(Room r,int wave){return TowerDirector.preview(r.plan.depth,wave,r.plan.waves,r.plan.boss,r.training);}
 static TowerDirector.Objective objective(Room r){return current(r).objective();}
 static Kind round(Room r,int wave){return wave<1||wave>r.plan.waves?Kind.BATTLE:PactRegions.kind(encounter(r,wave).objective());}
 int seed(Room r){return TowerDirector.mod(r.plan.depth,997)+phase;}
 int targetGoal(Room r){return objective(r).target();}
 static String progressText(Room r){var a=PactAscent.runs.get(r);return a==null?current(r).objective().goal():a.sky.hint(r,Math.max(0,r.seconds-a.sky.start));}

 static boolean elite(Room r){
  if(!active(r))return false;
  Kind k=round(r,r.phase);
  return k==Kind.HUNT||k==Kind.MINI;
 }
 static boolean quiet(Room r){
  return active(r)&&peace(round(r,r.phase));
 }
 static boolean peace(Kind k){return k==Kind.REST||k==Kind.TRADE||k==Kind.TREASURE||k==Kind.PUZZLE;}
 static void build(ServerLevel l,Room r){
  int i=index(r.plan.n),c=chapter(r),h=84+i%5;
  var env=TowerDirector.zone(r.plan.depth); String stone=env.stone(),light=LIGHT[c];
  // Keep the four corners free for the existing exploration rooms.
  fill(l,r,-8,80,-8,8,84,8,"air");
  fill(l,r,-8,79,-8,8,79,8,stone);
  for(int d:new int[]{-1,1}){
   fill(l,r,14*d,80,-8,14*d,h,8,stone);
   for(int z=-8;z<=8;z+=4){
    fill(l,r,13*d,80,z,13*d,h+(z==0?2:0),z,env.accent());
    fill(l,r,13*d,h+1,z,13*d,h+1,z,light);
   }
   fill(l,r,-8,h,d*13,8,h,d*13,stone);
   if(has(r,0)){
    // Narrow void with a catch floor, outside all spawn points.
    fill(l,r,-8,76,9*d,8,76,10*d,"light_blue_stained_glass");
    fill(l,r,-8,77,9*d,8,81,10*d,"air");
    fill(l,r,-1,79,8*d,1,79,13*d,"bamboo_planks");
    fill(l,r,-4,79,11*d,4,79,14*d,"calcite");
    fill(l,r,0,79,12*d,0,79,12*d,light);
   }
   if(has(r,1)){
    fill(l,r,9*d,83,-4,9*d,87,4,"polished_blackstone_bricks");
    for(int z:new int[]{-3,0,3})fill(l,r,9*d,82,z,9*d,82,z,"dragon_head[rotation="+(d>0?4:12)+"]");
   }
   if(has(r,2)){
    for(int j=0;j<2;j++){
     int sign=((i+j)%2==0?1:-1)*d;
     fill(l,r,d*(9+2*j),80,-6*sign,d*(9+2*j),83,2*sign,"purple_stained_glass");
    }
    fill(l,r,7*d,79,-3,7*d,79,-3,"crying_obsidian");
   }
   if(has(r,3)){
    fill(l,r,4*d,80,-4,4*d,85,-4,"quartz_pillar");
    fill(l,r,4*d,86,-4,4*d,86,-4,light);
    fill(l,r,4*d,83,-4,4*d,83,3,"yellow_stained_glass");
   }
  }
  // A distinct skyline for each of the ten districts in a chapter.
  for(int d:new int[]{-1,1}){
   switch(env.style()){
    case 0 -> { // landing docks
     for(int x:new int[]{-6,6})fill(l,r,x,84,7*d,x,84,12*d,stone);
     fill(l,r,-6,85,7*d,6,85,7*d,light);
    }
    case 1 -> { // four vanes
     fill(l,r,-5,86,7*d,5,86,7*d,stone);
     fill(l,r,0,82,7*d,0,90,7*d,stone);
     fill(l,r,0,86,7*d,0,86,7*d,light);
    }
    case 2 -> {for(int j=0;j<6;j++)fill(l,r,d*j,85+j%3,-7,d*j,85+j%3,7,stone);}
    case 3 -> {for(int j=0;j<4;j++)fill(l,r,5*d,85+j,3*j-5,5*d,90,3*j-5,light);}
    case 4 -> {
     fill(l,r,-6,85,8*d,6,85,8*d,stone);
     for(int x=-6;x<=6;x+=3)fill(l,r,x,86,8*d,x,87,8*d,light);
    }
    case 5 -> {for(int j=0;j<5;j++)fill(l,r,d*(j+1),90-j,-6,d*(j+2),90-j,-6,light);}
    case 6 -> {for(int j=0;j<4;j++)fill(l,r,-6+j,89-j,6*d,6-j,89-j,6*d,stone);}
    case 7 -> {for(int j=0;j<4;j++)fill(l,r,6*d,84+j,-6+j,6*d,84+j,6-j,stone);}
    case 8 -> {
     fill(l,r,6*d,85,-6,6*d,89,-6,stone);
     fill(l,r,6*d-1,88,-7,6*d+1,88,-5,light);
    }
    case 9 -> {for(int j=0;j<4;j++)fill(l,r,d*(6-j),84+j,-7,d*(5-j),84+j,-7,stone);}
   }
  }
  if(r.plan.n==1000){
   for(int k=0;k<=4;k++)fill(l,r,-7+k,86+k,-7+k,7-k,86+k,7-k,"gold_block outline");
   fill(l,r,0,86,0,0,90,0,"sea_lantern");
  }
  for(int d:new int[]{-1,1}){
   // Flat paths, never block spawn/center/waypoints.
   if(env.style()%2==0)fill(l,r,d*3,79,-8,d*3,79,8,env.accent().equals("lightning_rod")?"copper_block":env.accent().equals("magma_block")?"polished_basalt":env.accent());
   else fill(l,r,-8,79,d*3,8,79,d*3,env.accent().equals("lightning_rod")?"copper_block":env.accent().equals("magma_block")?"polished_basalt":env.accent());
  }
  for(int j=0;j<3;j++)fill(l,r,6*j-7,79,2,6*j-5,79,4,TILES[j]);
 }
 static boolean nativeMob(Room r,int slot){
  return active(r)&&!quiet(r)&&!r.plan.bossWave(r.phase)&&(
    r.plan.n>=501&&r.plan.n<=2500&&(slot==0&&r.spire.elite==0&&!elite(r)||slot==1&&has(r,2))||
    slot>=2&&slot%2==0);
 }
 static int spawn(ServerLevel l,Room r,String cmd,int slot){
  var story=zone(r.plan.n);var env=TowerDirector.zone(r.plan.depth);String mob=slot%4==0?env.mob():env.secondMob();
  String name=(slot==1?"Ảo ảnh • ":elite(r)?(round(r,r.phase)==Kind.MINI?"Tiểu vương • ":"Tinh anh • "):"")+story.enemy();
  // Retain the scaled attributes, room tags and kill accounting of Zones.spawn.
  int pos=cmd.indexOf(" ~"),nbt=cmd.indexOf('{');
  if(pos<0||nbt<0||!cmd.endsWith("}"))return Expedition.summon(l,r,cmd,false,slot);
  String body=cmd.substring(nbt,cmd.length()-1);
  body=body.replace("Tags:[","Tags:[\""+(slot==1&&has(r,2)?"ik_echo":slot==0?"ik_sky":"ik_region")+"\",");
  int hand=body.indexOf(",HandItems:");
  if(hand>=0)body=body.substring(0,hand);
  int label=body.indexOf(",CustomNameVisible:");
  if(label>=0)body=body.substring(0,label);
  String gear=switch(mob){case "skeleton","stray"->"bow";case "pillager"->"crossbow";default->"iron_sword";};
  String actor="summon minecraft:"+mob+cmd.substring(pos,nbt)+body+
   ",CustomNameVisible:1b,CustomName:'{\"text\":\""+name+"\"}',DeathLootTable:\"minecraft:empty\",HandItems:[{id:\"minecraft:"+gear+"\",Count:1b},{}],HandDropChances:[0f,0f]"+
   (has(r,1)?",ArmorItems:[{},{},{},{id:\"minecraft:dragon_head\",Count:1b}],ArmorDropChances:[0f,0f,0f,0f]":"")+
   (elite(r)?",Glowing:1b":"")+"}";
  int ok=Isekai.at(l,r,actor);
  if(ok<=0)return Expedition.summon(l,r,cmd,false,slot);
  return ok;
 }
 static boolean wave(ServerLevel l,Room r){
  if(!PactTowerStats.reach(l,r)){PactTowerStats.waitNotice(l,r);return false;}
  if(!active(r))return Isekai.wave(l,r);
  var sky=PactAscent.runs.computeIfAbsent(r,k->new PactAscent.Run()).sky;
  sky.phase=r.phase+1;
  sky.kind=round(r,sky.phase);
  sky.start=r.seconds;
  sky.progress=sky.seal=0;
  sky.armor=3;
  sky.done=false;
  sky.deadline=Math.max(1,encounter(r,sky.phase).objective().seconds());
  sky.chosen.clear();sky.ready.clear();sky.holding.clear();
  sky.charge=sky.lit=0;sky.coreIntegrity=100;
  if(!peace(sky.kind))return Isekai.wave(l,r);
  r.clock=0;r.eclipse.stop();r.chief=null;
  r.phase++;r.spire.begin(r);r.spire.elite=0;
  r.dead=0;r.expected=1;
  if(sky.kind==Kind.TRADE)
   Isekai.at(l,r,"summon wandering_trader ~ ~ ~-2 {Tags:[\"ik_room_"+r.id+"\",\"ik_sky_shop\",\"ik_guard\"],Offers:{Recipes:[]},NoAI:1b,Invulnerable:1b,Silent:1b,DespawnDelay:400,CustomName:'{\"text\":\"Lữ khách • Đổi ấn trên ô màu\"}',CustomNameVisible:1b}");
  return true;
 }
 static int pad(Room r,ServerPlayer p){
  if(Math.abs(p.m_20189_()-3.5)>1.5||Math.abs(p.m_20186_()-80)>.6)return -1;
  double x=p.m_20185_()-r.x-.5;
  for(int j=0;j<3;j++)if(Math.abs(x-6*(j-1))<1.5)return j;
  return -1;
 }
 void restore(UUID id,int bits){if(bits>0&&bits<=7)perks.put(id,bits);}
 boolean earnedTreasure(UUID id){return earnedTreasure.contains(id);}
 void restoreTreasure(UUID id){earnedTreasure.add(id);}
 boolean choose(UUID id,int j){
  if(j<0||j>2||chosen.contains(id))return false;
  int bits=perks.getOrDefault(id,0);
  if(kind==Kind.TREASURE){bits|=TOKEN;earnedTreasure.add(id);}
  else if(kind==Kind.TRADE){
   if((bits&TOKEN)==0||j==1)return false;
   bits=(bits&~TOKEN)|(j==0?POWER:WARD);
  }else if(kind!=Kind.REST)return false;
  chosen.add(id);perks.put(id,bits);
  return true;
 }
 static final int[] PLACE={27,9,3,1};
 static int puzzle(int floor,int step){
  // A permutation of the 81 four-rune combinations. Adjacent zones differ.
  return ((index(floor)*31+15)%81)/PLACE[step]%3;
 }
 static int puzzle(Room r,int step){return (TowerDirector.mod(r.plan.depth.multiply(java.math.BigInteger.valueOf(31)).add(java.math.BigInteger.valueOf(r.phase*15L)),81))/PLACE[step]%3;}
 int target(Room r){int base=Math.floorMod(seed(r),3);return objective(r).family()==TowerDirector.Family.TREASURE&&objective(r).variant()==1?Math.floorMod(base+1,3):base;}
 String hint(Room r,int t){
  var o=objective(r);
  if(kind==Kind.PUZZLE)return o.name()+" • "+missionHint(r)+" • "+Math.max(0,TIMEOUT-t)+"s";
  if(kind==Kind.REST||kind==Kind.TRADE)return o.name()+" • "+o.goal();
  if(kind==Kind.TREASURE)return o.name()+" • Nhặt ấn tại ô "+COLORS[target(r)]+" • Rương khi thắng lần đầu";
  if(kind==Kind.RACE)return o.name()+" • "+(t<=deadline?"Dọn quái trong "+(deadline-t)+" giây để nhận hộ thuẫn":"Hết giờ thưởng • Dọn quái");
  if(kind==Kind.SURVIVE)return o.name()+" • Sống thêm "+Math.max(0,o.seconds()-t)+"s và dọn quái";
  if(TowerObjectiveRules.spatial(o)&&progress<o.target()){
   var pt=TowerObjectiveRules.point(o,progress,seed(r));
   return o.name()+" • "+o.goal()+" • "+progress+"/"+o.target()+(o.family()==TowerDirector.Family.PROTECT?" • Lõi "+coreIntegrity+"%":"")+" • tới X"+pt.x()+" Z"+pt.z();
  }
  return o.name()+" • Dọn quái"+(o.target()>0?" • "+o.target()+"/"+o.target():"");
 }
 enum Mission { CODE, RELAY, CHARGE, LIGHTS, PATROL }
 static Mission mission(int floor){return Mission.values()[Math.floorMod(floor-501+index(floor),5)];}
 static Mission mission(Room r){return Mission.values()[Math.floorMod(objective(r).variant(),5)];}

 String missionHint(Room r){
  if(progress>=4)return "Hoàn thành";
  int j=puzzle(r,progress);
  String goal=switch(mission(r)){
   case CODE->cipher(r);
   case RELAY->progress%2==0?"Lấy năng lượng ở ô "+COLORS[j]:"Truyền năng lượng tại tâm";
   case CHARGE->"Giữ ô "+COLORS[j]+" • "+charge+"/3 giây";
   case LIGHTS->"Thắp đủ 3 ô • Đã sáng "+((lit&1)>0?"Đỏ ":"")+((lit&2)>0?"Vàng ":"")+((lit&4)>0?"Lam":"");
   case PATROL->"Tuần tra • "+direction(r,progress)+" cách tâm 6 ô";
  };
  return goal+" • "+(mission(r)==Mission.LIGHTS?Integer.bitCount(lit)+"/3":progress+"/4");
 }
 static String direction(Room r,int step){
  return new String[]{"Đông","Nam","Tây","Bắc"}[(r.plan.n+step)%4];
 }
 static boolean patrol(Room r,int step,double x,double z){
  int i=(r.plan.n+step)%4;
  return Math.abs(x-new int[]{6,0,-6,0}[i])<=1.5&&Math.abs(z-new int[]{0,6,0,-6}[i])<=1.5;
 }
 boolean press(UUID id,boolean down){
  if(!down){ready.add(id);holding.remove(id);return false;}
  return ready.remove(id);
 }
 boolean hold(UUID id,boolean inside,boolean tap){
  if(!inside)holding.remove(id);
  else if(tap)holding.add(id);
  return holding.contains(id);
 }
 // At most one step per second, regardless of party size.
 boolean objective(Room r,UUID id,int j,double x,double z,boolean tap){
  if(progress>=4)return false;
  int target=puzzle(r,progress);
  switch(mission(r)){
   case CODE -> {
    if(!tap||j<0)return false;
    if(j!=target){progress=0;return false;}
   }
   case RELAY -> {if(!tap||!(progress%2==0?j==target:x*x+z*z<=2.25))return false;}
   case CHARGE -> {
    if(!hold(id,j==target,tap))return false;
    if(++charge<3)return true;
    charge=0;holding.clear();
   }
   case LIGHTS -> {
    if(!tap||j<0||(lit&(1<<j))!=0)return false;
    lit|=1<<j;
    progress=lit==7?4:Integer.bitCount(lit);
    return true;
   }
   case PATROL -> {if(!tap||!patrol(r,progress,x,z))return false;}
  }
  progress++;
  return true;
 }
 String cipher(Room r){
  StringBuilder code=new StringBuilder();
  int c=chapter(r);
  for(int j=0;j<4;j++){
   int k=c==2?3-j:j;
   int rune=puzzle(r,k);
   code.append(k<progress?"✓":switch(c){
    case 1->ELEMENT[rune];
    case 3->new String[]{"☀","✦","☾"}[rune];
    case 4->Integer.toString(3-rune);
    default->Integer.toString(1+rune);
   }).append(" ");
  }
  return code+switch(c){
   case 1->"• Hỏa Đỏ, Lôi Vàng, Băng Lam";
   case 2->"• Đọc ngược • 1 Đỏ  2 Vàng  3 Lam";
   case 3->"• ☀ Đỏ  ✦ Vàng  ☾ Lam";
   case 4->"• 3 Đỏ  2 Vàng  1 Lam";
   default->"• 1 Đỏ  2 Vàng  3 Lam";
  };
 }
 static void damage(LivingHurtEvent e){
  var src=e.getSource().m_7639_();
  if(src instanceof ServerPlayer p){
   Room r=PactEncounter.room(p);
   if(!active(r)||!PactAscent.inRoom(p,r)||!PactAscent.roomFoe(e.getEntity(),r))return;
   var s=PactAscent.runs.get(r).sky;
   float dmg=e.getAmount();
   if((s.perks.getOrDefault(Isekai.id(p),0)&POWER)!=0)dmg*=1.08f;
   if(e.getEntity().m_19880_().contains("ik_sky")){
    if(has(r,1)){
     if(pad(r,p)==s.target(r))s.armor=0;
     if(s.armor>0){s.armor--;dmg*=.72f;}
     else dmg*=1.20f;
    }
    if(has(r,3)&&s.seal<2)dmg*=.65f;
    if(s.kind==Kind.MINI)dmg*=.6f;
   }
   e.setAmount(dmg);
  }else if(e.getEntity() instanceof ServerPlayer p){
   Room r=PactEncounter.room(p);
   if(src==null||!active(r)||!PactAscent.inRoom(p,r)||!PactAscent.roomFoe(src,r))return;
   var s=PactAscent.runs.get(r).sky;
   if((s.perks.getOrDefault(Isekai.id(p),0)&WARD)!=0)e.setAmount(e.getAmount()*.92f);
   if(src.m_19880_().contains("ik_echo"))e.setAmount(e.getAmount()*.5f);
  }
 }
 static boolean tick(ServerLevel l,Room r,PactAscent.Run a,List<ServerPlayer> players){
  var s=a.sky;
  if(r.phase==0){
   if(r.seconds==30){
    var z=zone(r.plan.n);
    for(var p:players){
     Isekai.say(p,"§d"+TowerDirector.zone(r.plan.depth).name()+" • "+TowerDirector.zone(r.plan.depth).hazard());
     if(r.plan.n>=501&&r.plan.n<=2500)Isekai.say(p,"§d"+z.story()+" §e"+z.task()+" • "+z.enemy());
     Isekai.say(p,"§bÔ màu ở phía Nam • Đỏ phía Tây, Vàng giữa, Lam phía Đông.");
     if(has(r,0))Isekai.say(p,"§fGió đổi chiều • Qua cầu giữa, rơi sẽ được đưa về tâm.");
     if(has(r,1))Isekai.say(p,"§6Long giáp • Đánh 3 lần hoặc đứng trên ô điểm yếu để phá giáp.");
     if(has(r,2))Isekai.say(p,"§dPhân thân đánh yếu hơn • Giữ Shift trên đá tím phía Bắc để dịch chuyển.");
     if(has(r,3))Isekai.say(p,"§eKết giới • Nhả rồi nhấn Shift cạnh từng trụ phía Bắc để phá khiên và nhận thần lực.");
    }
   }
   return false;
  }
  if(s.phase!=r.phase||s.done||a.rest>0||r.plan.bossWave(r.phase))return false;
  int t=r.seconds-s.start;
  if(s.kind==Kind.PUZZLE&&t>=TIMEOUT){
   for(var p:players)Isekai.say(p,"§7Hết giờ • Bỏ qua nhiệm vụ, không tính thêm đóng góp.");
   r.dead=r.expected;s.done=true;
   return false;
  }
  var o=objective(r);boolean qualified=false,pressed=false;
  int pressure=0;
  if(o.family()==TowerDirector.Family.PROTECT&&s.progress<o.target()&&r.dead<r.expected){
   var pt=TowerObjectiveRules.point(o,s.progress,s.seed(r));double cx=r.x+.5+pt.x(),cz=.5+pt.z();
   pressure=Math.min(3,l.m_6443_(LivingEntity.class,new AABB(cx-4,79,cz-4,cx+4,84,cz+4),
      e->e.m_6084_()&&e.m_19880_().contains("ik_foe")&&e.m_19880_().contains("ik_room_"+r.id)).size());
  }
  // Draw once per active room, not once per player, even if the original
  // first seat is disconnected. Geometry cues also have plain text.
  if((s.kind==Kind.BATTLE||s.kind==Kind.HUNT||s.kind==Kind.SURVIVE)&&t%20==16&&r.dead<r.expected){
   var env=TowerDirector.zone(r.plan.depth);int turn=t/20;
   for(int i=-6;i<=6;i+=3)for(int j=-6;j<=6;j+=3)if(env.safe(i,j,turn))
    Isekai.at(l,r,"particle minecraft:happy_villager ~"+i+" 80 ~"+j+" 0.15 0.2 0.15 0 2");
  }
  for(var p:players){
   if(!PactAscent.inRoom(p,r)||p.m_5833_())continue;
   UUID id=Isekai.id(p);
   double x=p.m_20185_()-r.x-.5,z=p.m_20189_()-.5;
   int j=pad(r,p);
   if(t==1&&s.kind!=Kind.BATTLE){
    if(s.kind==Kind.PUZZLE)Isekai.say(p,"§b"+zone(r.plan.n).task()+" • Tự qua sau 60 giây nếu chưa giải được.");
    Isekai.say(p,"§6Đợt "+r.phase+" • "+s.hint(r,t));
    if(peace(s.kind)||s.kind==Kind.CLAIM||s.kind==Kind.DEFEND)
     Isekai.say(p,"§eNhả Shift 1 giây rồi nhấn lại tại mục tiêu.");
   }
   boolean tap=s.press(id,p.m_6144_());
   if(s.kind==Kind.PUZZLE&&!pressed){
    if(s.objective(r,id,j,x,z,tap)){
     pressed=true;
     a.hits.add(id);
     Isekai.at(l,r,"particle minecraft:end_rod ~"+(int)x+" 80 ~"+(int)z+" 0.5 0.4 0.5 0.03 16");
    }else if(tap&&j>=0&&mission(r)==Mission.CODE)Isekai.say(p,"§cSai ấn • Thử lại từ đầu");
   }else if(j>=0&&tap&&peace(s.kind)&&s.kind!=Kind.PUZZLE){
    if(s.kind==Kind.TREASURE&&j!=s.target(r))Isekai.say(p,"§eTìm ô "+COLORS[s.target(r)]);
    else if(!a.contributed(id))Isekai.say(p,"§7Cần tham chiến trước khi nhận phúc lợi");
    else if(s.choose(id,j)){
     if(s.kind==Kind.REST){
      if(j==0)p.m_5634_(o.variant()==0?10:12);
      else Isekai.fx(p,j==1?"speed":"resistance",o.variant()==0?35:25,0);
     }
     Isekai.say(p,s.kind==Kind.TREASURE?"§aĐã nhặt ấn • Rương + tối đa 4 mảnh khi thắng lần đầu (không cộng dồn)":s.kind==Kind.REST?"§aĐã chọn phúc lợi":j==0?"§aCông +8%":"§aGiảm sát thương 8%");
    }else if(s.kind==Kind.TRADE)Isekai.say(p,"§7Cần ấn kho báu • Chọn Đỏ hoặc Lam");
   }
   if(TowerObjectiveRules.spatial(o)&&s.progress<o.target()){
    var pt=TowerObjectiveRules.point(o,s.progress,s.seed(r));
    boolean near=TowerObjectiveRules.near(pt,x,z)&&p.m_20186_()>=79.5&&p.m_20186_()<=81.6;
    boolean timing=o.family()!=TowerDirector.Family.COLLAPSE||t>0&&t%6==0;
    if(o.family()==TowerDirector.Family.COLLAPSE&&t>=3){
     if(t%6>=3)Isekai.say(p,"§eSàn cảnh báo • Vào vòng xanh X"+pt.x()+" Z"+pt.z()+" sau "+(6-t%6)+" giây");
     if(timing&&!near)Isekai.fx(p,"slowness",2,0);
    }
    // A virtual escort advances one waypoint if any living player accompanies it.
    // If left behind, the current point remains visible and reachable; no fragile AI actor.
    boolean ok=timing&&near&&(TowerObjectiveRules.needsTap(o)?tap:
       TowerObjectiveRules.needsHold(o)?s.hold(id,near,tap):true);
    if(!near&&TowerObjectiveRules.needsHold(o))s.holding.remove(id);
    if(ok&&!qualified){qualified=true;a.hits.add(id);}
   }
   if(!peace(s.kind)&&r.dead<r.expected)s.mechanics(l,r,p,x,z,t,a,tap);
   if(s.kind==Kind.PUZZLE&&s.progress<4)
    Isekai.bar(p,"§e"+s.hint(r,t));
   else if(s.kind!=Kind.PUZZLE&&(s.kind!=Kind.BATTLE||o.target()>0))
    Isekai.bar(p,"§e"+s.hint(r,t)+(peace(s.kind)?" • "+Math.max(0,s.deadline-t)+"s":""));
  }
  if(TowerObjectiveRules.spatial(o)&&s.progress<o.target()){
   if(t%2==0){var pt=TowerObjectiveRules.point(o,s.progress,s.seed(r));mark(l,r,pt);}
   if(o.family()==TowerDirector.Family.PROTECT){
    int old=s.coreIntegrity;s.coreIntegrity=TowerObjectiveRules.core(old,pressure,qualified);
    if(old>0&&s.coreIntegrity==0){
     s.progress=Math.max(0,s.progress-2);
     for(var p:players)Isekai.say(p,"§cLõi vỡ! Dọn địch cạnh lõi rồi giữ Shift để sửa. Không mất mốc tầng.");
    }
    qualified=qualified&&TowerObjectiveRules.coreReady(s.coreIntegrity,pressure);
   }
   s.progress=TowerObjectiveRules.advance(s.progress,o.target(),qualified);
  }
  if(peace(s.kind)){
   if(s.kind==Kind.PUZZLE){
    if(!pressed)s.charge=0;
    if(s.progress<4)return true;
    for(var p:players)Isekai.say(p,"§aHoàn thành • "+zone(r.plan.n).task());
   }else if(t<s.deadline&&(t<3||!s.chosen.containsAll(r.party)))return true;
   if(s.kind==Kind.TRADE)for(var m:actors(l,r,"ik_sky_shop"))m.m_146870_();
   r.dead=r.expected;
  }else{
   if(r.dead<r.expected)return false;
   if(!TowerObjectiveRules.done(o,s.progress,t,true))return true;
   if(s.kind==Kind.RACE&&t<=s.deadline)for(var p:players)
    if(a.hits.contains(Isekai.id(p)))Isekai.fx(p,"absorption",o.variant()==0?40:55,0);
  }
  s.done=true;
  return false;
 }
 CompoundTag snapshot(){
  var t=new CompoundTag();t.m_128405_("v",1);t.m_128359_("kind",kind.name());
  int[] ns={start,progress,seal,armor,phase,deadline,charge,lit,coreIntegrity};
  String[] keys={"start","progress","seal","armor","phase","deadline","charge","lit","core"};
  for(int i=0;i<keys.length;i++)t.m_128405_(keys[i],ns[i]);
  t.m_128379_("done",done);
  var p=new CompoundTag();perks.forEach((id,bits)->p.m_128405_(id.toString(),bits));t.m_128365_("perks",p);
  writeSet(t,"treasure",earnedTreasure);writeSet(t,"chosen",chosen);writeSet(t,"ready",ready);writeSet(t,"holding",holding);
  return t;
 }
 static void writeSet(CompoundTag t,String k,Set<UUID> ids){
  var c=new CompoundTag();for(var id:ids)c.m_128379_(id.toString(),true);t.m_128365_(k,c);
 }
 static void readSet(CompoundTag t,String k,Set<UUID> to){
  to.clear();var c=t.m_128469_(k);if(c.m_128431_().size()>32)throw new IllegalArgumentException("objective roster");
  for(var id:c.m_128431_())if(c.m_128471_(id))to.add(UUID.fromString(id));
 }
 void restoreSnapshot(CompoundTag t){
  if(t.m_128451_("v")!=1)throw new IllegalArgumentException("objective schema");
  kind=Kind.valueOf(t.m_128461_("kind"));start=t.m_128451_("start");progress=t.m_128451_("progress");
  seal=t.m_128451_("seal");armor=t.m_128451_("armor");phase=t.m_128451_("phase");deadline=t.m_128451_("deadline");
  charge=t.m_128451_("charge");lit=t.m_128451_("lit");coreIntegrity=t.m_128441_("core")?t.m_128451_("core"):100;done=t.m_128471_("done");
  if(start<0||progress<0||progress>64||seal<0||seal>2||armor<0||armor>3||phase<0||phase>64||deadline<0||deadline>120||charge<0||charge>3||lit<0||lit>7||coreIntegrity<0||coreIntegrity>100)throw new IllegalArgumentException("objective state");
  var p=t.m_128469_("perks");if(p.m_128431_().size()>32)throw new IllegalArgumentException("objective roster");
  perks.clear();for(var id:p.m_128431_()){int b=p.m_128451_(id);if(b<0||b>7)throw new IllegalArgumentException("perk flags");perks.put(UUID.fromString(id),b);}
  readSet(t,"treasure",earnedTreasure);readSet(t,"chosen",chosen);readSet(t,"ready",ready);readSet(t,"holding",holding);
 }
 static List<LivingEntity> actors(ServerLevel l,Room r,String tag){
  return l.m_6443_(LivingEntity.class,new AABB(r.x-52,74,-52,r.x+53,92,53),
   e->e.m_6084_()&&e.m_19880_().contains("ik_room_"+r.id)&&e.m_19880_().contains(tag));
 }
 static void mark(ServerLevel l,Room r,TowerObjectiveRules.Point p){
  Isekai.at(l,r,"particle minecraft:happy_villager ~"+p.x()+" 80 ~"+p.z()+" 0.8 0.3 0.8 0.01 12");
 }
 void mechanics(ServerLevel l,Room r,ServerPlayer p,double x,double z,int t,PactAscent.Run a,boolean tap){
  var env=TowerDirector.zone(r.plan.depth);
  if((kind==Kind.BATTLE||kind==Kind.HUNT||kind==Kind.SURVIVE)&&t>=3){
   int beat=t%20,turn=t/20;
   if(beat>=16)Isekai.say(p,"§e"+env.name()+" • "+env.safeHint(turn)+" • "+(20-beat)+" giây");
   if(beat==0&&!env.safe(x,z,turn-1))Isekai.fx(p,env.effect(),2,0);

  }
  if(has(r,0)&&t%12==9)Isekai.bar(p,"§bGió sau 3 giây • Giữ Shift để trụ");
  if(has(r,0)&&t%12==0&&!p.m_6144_()){
   Isekai.fx(p,"slow_falling",4,0);
   p.m_5997_((t/12%2==0?.45:-.45),.32,0);
   p.f_19864_=true;
  }
  if(has(r,1)){
   int element=target(r);
   if(t==1)Isekai.say(p,"§6"+ELEMENT[element]+" • Điểm yếu ở ô "+COLORS[element]);
   if(t%14==11)Isekai.bar(p,"§6Long tức sau 3 giây • Ô "+COLORS[element]+" an toàn");
   if(t%14==0&&armor>0&&pad(r,p)!=element)Isekai.fx(p,new String[]{"weakness","darkness","slowness"}[element],3,0);
  }
  if(has(r,2)&&Math.abs(Math.abs(x)-7)<.8&&Math.abs(z+3)<.8&&p.m_6144_())
   p.m_8999_(l,r.x+.5+(x>0?-6:6),80,-.5,0,0);
  if(has(r,3)&&seal<2&&Math.abs(z+4)<2.6&&Math.abs(x-(seal==0?-4:4))<2.6&&tap){
   seal++;a.hits.add(Isekai.id(p));
   Isekai.at(l,r,"particle minecraft:enchant ~"+(seal==1?-4:4)+" 82 ~-4 1 1 1 0.1 40");
   Isekai.say(p,seal==1?"§eTrụ Tây đã mở • Tiếp tục trụ Đông":"§aKết giới tan • Thần lực");
   if(seal==2)Isekai.fx(p,"strength",18,0);
  }
  if(kind==Kind.MINI){
   boolean ring=objective(r).variant()==0;
   if(t%8==5)Isekai.say(p,ring?"§cTiểu vương chấn địa sau 3 giây • Ra ngoài tâm 5 ô":"§cSong luân sau 3 giây • Rời dải X giữa");
   if(t%8==0&&(ring?x*x+z*z<=25:Math.abs(x)<3)){Isekai.fx(p,"slowness",4,1);Isekai.fx(p,"weakness",4,0);}
  }
 }
 static void rescue(ServerLevel l,Room r,List<ServerPlayer> team){
  if(!active(r)||!has(r,0))return;
  for(var p:team)if(p.m_20186_()<79&&p.m_6084_()&&!PactRescue.fallen(p)){
   p.f_19789_=0;
   p.m_8999_(l,r.x+.5,80,.5,0,0);
   Isekai.bar(p,"§bGió nâng bạn về tâm");
  }
  if(r.phase>0&&r.dead<r.expected&&!quiet(r))
   for(var e:actors(l,r,"ik_foe"))if(e.m_20186_()<79)e.m_6021_(r.x+.5,80,-2.5);
 }
}
