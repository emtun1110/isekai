package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import vn.isekai.Isekai.Room;
import static vn.isekai.PactSummit.*;

final class PactTerrain {
 static final Map<Room,TowerLayout> plans=new WeakHashMap<>();
 static int lo(Room r){var t=plans.get(r);return t==null?-14:t.lo;}
 static int hi(Room r){var t=plans.get(r);return t==null?14:t.hi;}
 static boolean inside(Room r,double x,double y,double z){
  return x>=lo(r)-.5&&x<=hi(r)+.5&&z>=lo(r)-.5&&z<=hi(r)+.5&&y>=78.9&&y<90.5;
 }
 static boolean free(ServerLevel l,Room r,int x,int z,int u,int w){
  return l.m_6443_(LivingEntity.class,new AABB(r.x+x-.4,79,z-.4,r.x+u+1.4,86,w+1.4),e->e.m_6084_()).isEmpty();
 }
 static void start(ServerLevel l,Room r,List<ServerPlayer> team){
  if(team.isEmpty()||r.training||plans.containsKey(r)||!"isekai:tower".equals(Isekai.dim(l)))return;
  var m=PactFrontier.map(r);
  int count=Math.min(5,team.size()),i=m.biome;
  boolean sky=PactSky.active(r);
  var t=new TowerLayout(ThreadLocalRandom.current().nextLong(),r.plan.n,count,r.plan.groupSize(count,1),r.plan.boss,m.kind!=0,sky);
  int a=t.lo,b=t.hi;
  for(int cx=(r.x+a-1)>>4;cx<=(r.x+b+1)>>4;cx++)
   for(int cz=(a-1)>>4;cz<=(b+1)>>4;cz++)l.m_6325_(cx,cz);
  // A compact event uses a single rune instead of a 5x5 shrine.
  boolean compact=!sky&&m.kind!=0&&t.hi<14;
  if(compact){m.x=Integer.signum(m.x)*(t.hi-1);m.z=Integer.signum(m.z)*(t.hi-1);}
  int seat=0;
  for(var p:team){
   if(!within(p,r,a,b)||(!sky&&p.m_20186_()<80)||(!sky&&m.kind!=0&&Math.abs(p.m_20185_()-r.x-.5-m.x)<3&&Math.abs(p.m_20189_()-.5-m.z)<3))p.m_8999_(l,r.x+.5+seat*2-(count-1),80,4.5,180,0);
   seat++;
  }
  // Sky puzzle pads and overhead clues occupy the original core.
  if(!sky){
   fill(l,r,a,80,a,b,90,b,"air");
   fill(l,r,a,79,a,b,79,b,floors[i]);
   fill(l,r,a,91,a,b,91,b,"tinted_glass");
  }else if(b>14||a< -14){
   for(int[] v:new int[][]{{a,a,-15,b},{15,a,b,b},{-14,a,14,-15},{-14,15,14,b}}){
    if(v[0]>v[2]||v[1]>v[3])continue;
    fill(l,r,v[0],80,v[1],v[2],90,v[3],"air");
    fill(l,r,v[0],79,v[1],v[2],79,v[3],floors[i]);
    fill(l,r,v[0],91,v[1],v[2],91,v[3],"tinted_glass");
   }
  }
  for(int edge:new int[]{a-1,b+1}){
   fill(l,r,edge,79,a-1,edge,91,b+1,walls[i]);
   fill(l,r,a,79,edge,b,91,edge,walls[i]);
   fill(l,r,edge,84,a,edge,84,b,lights[i]);
   fill(l,r,a,84,edge,b,84,edge,lights[i]);
  }
  if(!sky){
   // Keep the four original path shrines visible.
   for(int d:new int[]{-1,1}){
    fill(l,r,5*d,79,0,5*d,79,0,lights[i]);
    fill(l,r,0,79,5*d,0,79,5*d,lights[i]);
    fill(l,r,d*2,79,a,d*2,79,b,lights[i]);
    fill(l,r,a,79,d*2,b,79,d*2,lights[i]);
   }
   if(t.style==2){
    for(int d:new int[]{-1,1}){
     // A recessed side lane with a solid catch floor. Every drop is a single jump.
     fill(l,r,3*d,78,a,4*d,78,b,"cyan_stained_glass");
     fill(l,r,3*d,79,a,4*d,79,b,"air");
     for(int cross:new int[]{-t.crossing,0,t.crossing})fill(l,r,3*d,79,cross-1,4*d,79,cross+1,"spruce_planks");
     for(int z=a+2;z<=b-2;z+=4)fill(l,r,3*d,84,z,3*d,90,z,"chain");
    }
    fill(l,r,-2,79,a,2,79,b,"spruce_planks");
    for(int d:new int[]{-1,1}){
     for(int z=a+1;z<b;z++)if(Math.abs(z)>1&&Math.abs(Math.abs(z)-t.crossing)>1)
      if(free(l,r,2*d,z,2*d,z))fill(l,r,2*d,80,z,2*d,80,z,"spruce_fence");
     fill(l,r,d*3,79,-1,d*4,79,1,"gold_block");
    }
    for(var p:team)Isekai.say(p,"§eCầu treo • Băng qua ô vàng để tăng tốc. Lối bên thấp hơn để né và vòng sau.");

   }
  }
  for(var v:t.pieces)if(free(l,r,v.x(),v.z(),v.u(),v.w()))
   fill(l,r,v.x(),80,v.z(),v.u(),79+v.height(),v.w(),v.height()==1?floors[i]:walls[i]);
  if(compact)fill(l,r,m.x,79,m.z,m.x,79,m.z,PactFrontier.SIGNS[m.kind]);
  else if(!sky&&m.kind!=0)PactFrontier.build(l,r);
  plans.put(r,t);
  for(var p:team)Isekai.say(p,"§b"+(sky?"Thiên Giới • "+PactRegions.zone(r.plan.n).name():TowerLayout.NAMES[t.style])+" • "+t.size+" × "+t.size+" • "+count+" người");
 }
 static boolean within(ServerPlayer p,Room r,int a,int b){
  double x=p.m_20185_()-r.x,z=p.m_20189_();
  return x>=a+.5&&x<=b+.5&&z>=a+.5&&z<=b+.5;
 }
 // Only recover an immobile enemy after repeated blocked sight checks. Never move a boss.
 record Watch(double x,double z,int since){}
 private static final Map<Mob,Watch> blocked=new WeakHashMap<>();
 static void bridge(Room r,List<ServerPlayer> team){
  var t=plans.get(r);
  if(t==null||t.style!=2||t.sky||r.phase<1||r.seconds%3!=0)return;
  for(var p:team){
   double x=Math.abs(p.m_20185_()-r.x-.5);
   if(x>=2.5&&x<4.5&&Math.abs(p.m_20189_()-.5)<1.5&&PactAscent.inRoom(p,r))
    Isekai.fx(p,"speed",3,0);
  }
 }
 static void recover(ServerLevel l,Room r,List<ServerPlayer> team){
  if(!plans.containsKey(r)||r.phase<1||r.dead>=r.expected||r.seconds%4!=0||team.isEmpty())return;
  for(var actor:PactSky.actors(l,r,"ik_foe")){
   if(!(actor instanceof Mob mob)||mob==r.chief||!mob.m_6084_())continue;
   if(team.stream().anyMatch(p->p.m_6084_()&&!PactRescue.fallen(p)&&mob.m_142582_(p))){
    blocked.remove(mob);continue;
   }
   double x=mob.m_20185_(),z=mob.m_20189_();
   Watch prior=blocked.get(mob);
   if(prior==null||Math.hypot(x-prior.x,z-prior.z)>1.5){
    blocked.put(mob,new Watch(x,z,r.seconds));continue;
   }
   if(r.seconds-prior.since<12)continue;
   for(int dz:new int[]{-5,5,-2,2}){
    if(!free(l,r,-1,dz-1,1,dz+1)||team.stream().anyMatch(p->p.m_20275_(r.x+.5,80,dz+.5)<16))continue;
    mob.m_21573_().m_26573_();
    mob.m_6021_(r.x+.5,80,dz+.5);
    blocked.remove(mob);break;
   }
  }
 }
 static void gate(ServerLevel l,Room r,int x,int z,int u,int w,boolean raised,int i){
  int a=Math.min(x,u),b=Math.min(z,w),c=Math.max(x,u),d=Math.max(z,w);
  if(raised&&!free(l,r,a,b,c,d))return;
  fill(l,r,a,79,b,c,79,d,raised?lights[i]:floors[i]);
  fill(l,r,a,80,b,c,82,d,raised?walls[i]:"air");
 }
 static void shift(ServerLevel l,Room r,int phase,List<ServerPlayer> team){
  var t=plans.get(r);
  if(t==null||r.plan.n<400||phase<1)return;
  int i=PactFrontier.map(r).biome;
  int pattern=(phase-1)%3;
  // Alternate north/south, east/west and diagonal cover. The axes always stay open.
  for(int d:new int[]{-1,1})for(int e:new int[]{-1,1}){
   int edge=t.hi-2;
   boolean diagonal=pattern==2;
   gate(l,r,d*edge,e*2,d*edge,e*5,diagonal?d==e:pattern==0,i);
   gate(l,r,d*2,e*edge,d*5,e*edge,diagonal?d!=e:pattern==1,i);
   if(t.style!=2&&!t.sky)
    gate(l,r,d*2,e*3,d*2,e*5,diagonal?d==e:pattern==1,i);
   if(!t.sky)fill(l,r,d*6,91,e*2,d*6,91,e*8,pattern==0?lights[i]:"tinted_glass");
  }
  int f=r.plan.n;
  String signal=f==500?"Hộ thành • Đổi trụ":f==1000?"Origin • Đảo cực":"Trụ biên đổi vị trí";
  for(var p:team)Isekai.say(p,"§6P"+phase+" • "+signal+" • "+new String[]{"Mở Bắc – Nam","Mở Đông – Tây","Mở chéo"}[pattern]);
  if(f==500||f==1000){
   String fx=f==500?"flame":"end_rod";
   for(int d:new int[]{-1,1})for(int e:new int[]{-1,1})
    Isekai.at(l,r,"particle minecraft:"+fx+" ~"+(d*(t.hi-2))+" 83 ~"+(e*5)+" .5 1 .5 .04 20");
  }
 }
}
