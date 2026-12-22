package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import vn.isekai.Isekai.Room;
import static vn.isekai.PactSummit.*;

final class PactTerrain {
 static final Map<Room,TowerLayout> plans=new WeakHashMap<>();
 static int lo(Room r){var t=plans.get(r);return t==null?-14:t.lo;}
 static int hi(Room r){var t=plans.get(r);return t==null?14:t.hi;}
 static boolean inside(Room r,double x,double y,double z){
  return x>=lo(r)-.5&&x<=hi(r)+.5&&z>=lo(r)-.5&&z<=hi(r)+.5&&y>=79.5&&y<90.5;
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
  int seat=0;
  for(var p:team){
   if(!within(p,r,a,b))p.m_8999_(l,r.x+.5+seat*2-(count-1),80,5.5,180,0);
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
   for(int d:new int[]{-1,1}){
    fill(l,r,d*2,79,a,d*2,79,b,lights[i]);
    fill(l,r,a,79,d*2,b,79,d*2,lights[i]);
   }
   if(t.style==2){
    for(int d:new int[]{-1,1}){
     fill(l,r,3*d,79,a,4*d,79,b,"cyan_stained_glass");
     for(int z=a+2;z<=b-2;z+=4)fill(l,r,3*d,84,z,3*d,90,z,"chain");
    }
    fill(l,r,-2,79,a,2,79,b,"spruce_planks");
   }
  }
  for(var v:t.pieces)if(free(l,r,v.x(),v.z(),v.u(),v.w()))
   fill(l,r,v.x(),80,v.z(),v.u(),79+v.height(),v.w(),v.height()==1?floors[i]:walls[i]);
  if(!sky&&m.kind!=0)PactFrontier.build(l,r);
  plans.put(r,t);
  for(var p:team)Isekai.say(p,"§b"+TowerLayout.NAMES[t.style]+" • "+t.size+" × "+t.size+" • "+count+" người");
 }
 static boolean within(ServerPlayer p,Room r,int a,int b){
  double x=p.m_20185_()-r.x,z=p.m_20189_();
  return x>=a+.5&&x<=b+.5&&z>=a+.5&&z<=b+.5;
 }
 static void shift(ServerLevel l,Room r,int phase,List<ServerPlayer> team){
  var t=plans.get(r);
  if(t==null||r.plan.n<400||phase<1)return;
  int i=PactFrontier.map(r).biome;
  for(int d:new int[]{-1,1})for(int e:new int[]{-1,1}){
   int x=d*(t.hi-2),z=e*5;
   if(PactSky.active(r)&&Math.abs(x)<=14)continue;
   boolean raised=(phase%2==0)==(d==e);
   fill(l,r,x,79,z,x,79,z,raised?lights[i]:floors[i]);
   if(!raised||free(l,r,x,z,x,z))fill(l,r,x,80,z,x,82,z,raised?walls[i]:"air");
  }
  for(var p:team)Isekai.say(p,"§6P"+phase+" • Trụ biên đổi vị trí");
 }
}
