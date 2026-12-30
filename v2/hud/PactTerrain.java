package vn.isekai;
import java.util.*;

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
 // Legacy tick compared a circular distance against 625, ejecting players
 // even in valid corners of a larger rectangular room.
 static double distanceGate(ServerPlayer p,double oldX,double oldY,double oldZ,Room r){
  if(!plans.containsKey(r)){
   double d=p.m_20275_(oldX,oldY,oldZ);
   if(d>625&&PactRoomSession.recover(p,r,p.m_284548_()))return 0;
   if(d>625)Isekai.say(p,"§eRời Tháp: bạn đã ra khỏi khu chờ.");
   return d;
  }
  double x=p.m_20185_()-r.x-.5,y=p.m_20186_(),z=p.m_20189_()-.5;
  if(inside(r,x,y,z))return 0;
  if(PactRoomSession.recover(p,r,p.m_284548_()))return 0;
  if(x>=lo(r)-3.5&&x<=hi(r)+3.5&&z>=lo(r)-3.5&&z<=hi(r)+3.5&&y>=74&&y<=95&&p.f_8906_!=null){
   // Knockback or an unusual movement can put the player just outside the
   // walkable area. Central cross is reserved by the layout generator.
   p.m_8999_(p.m_284548_(),r.x+.5,80,.5,p.m_146908_(),0);
   p.f_19789_=0;
   Isekai.bar(p,"§eĐã đưa bạn về vùng an toàn trong phòng.");
   return 0;
  }
  Isekai.say(p,"§eRời Tháp: bạn đã vượt xa giới hạn phòng. Khi vào lại, đánh từ đầu đợt chưa hoàn thành.");
  return 626;
 }
 static void exitNotice(ServerPlayer p,String previous,Isekai game){
  String reason=game.retreat.contains(Isekai.id(p))?"Hết HP hoặc đang rút lui":
    p.m_284548_()!=Isekai.tower(p.m_20194_())?"Đã rời chiều không gian của Tháp":"Phòng thử thách không còn hoạt động";
  Isekai.say(p,"§eRời Tháp: "+reason+" • Giữ các đợt đã vượt, đợt chưa hoàn thành đánh lại từ đầu.");
 }
 static boolean free(ServerLevel l,Room r,int x,int z,int u,int w){
  return l.m_6443_(LivingEntity.class,new AABB(r.x+x-.4,79,z-.4,r.x+u+1.4,86,w+1.4),e->e.m_6084_()).isEmpty();
 }
 static final Map<Room,Integer> warmed=new WeakHashMap<>();
 record Prep(int size,BitSet rows){}
 record Sweep(ServerLevel level,Room room,int row,int end){}
 static final Map<Integer,Sweep> cleanup=new LinkedHashMap<>();
 static void retire(ServerLevel l,Room r){
  PactRoomSession.retire(r);
  queue.remove(r.id);
  var t=plans.remove(r);
  var prep=prepared.remove(r);
  warmed.remove(r);
  int size=t!=null?t.size:prep==null?0:prep.size();
  if(size>29)cleanup.put(r.id,new Sweep(l,r,-size/2-1,size-size/2));
 }
 static void sweep(){
  if(cleanup.isEmpty())return;
  var task=cleanup.values().iterator().next();
  var r=task.room();
  int x=task.row(),b=task.end(),a=-b-1;
  for(int i=0;i<2&&x<=b;i++,x++){
   if(Math.abs(x)>15)fill(task.level(),r,x,78,a,x,91,b,"air");
   else if(b>15){
    fill(task.level(),r,x,78,a,x,91,-16,"air");
    fill(task.level(),r,x,78,16,x,91,b,"air");
   }
  }
  if(x>b)cleanup.remove(r.id);
  else cleanup.put(r.id,new Sweep(task.level(),r,x,b));
 }
 static final Map<Room,Prep> prepared=new WeakHashMap<>();
 // Stage the outer hall in strips while the lobby is still sealed.
 static void strip(ServerLevel l,Room r,TowerLayout t,int i,int x){
  if(Math.abs(x)>15)deck(l,r,i,x,t.lo,x,t.hi);
  else{
   deck(l,r,i,x,t.lo,x,-16);
   deck(l,r,i,x,16,x,t.hi);
  }
 }
 static void deck(ServerLevel l,Room r,int i,int x,int z,int u,int w){
  if(z>w||x>u)return;
  fill(l,r,x,80,z,u,90,w,"air");
  fill(l,r,x,79,z,u,79,w,floors[i]);
  fill(l,r,x,91,z,u,91,w,"tinted_glass");
 }
 record Task(ServerLevel level,Room room,TowerLayout plan,int biome){}
 static final Map<Integer,Task> queue=new LinkedHashMap<>();
 static void warm(ServerLevel l,Room r,int count){
  if(r.training||count==0||!"isekai:tower".equals(Isekai.dim(l)))return;
  cleanup.remove(r.id);
  if(prepared.containsKey(r)||queue.containsKey(r.id))return;
  var m=PactFrontier.map(r);
  var t=new TowerLayout(m.seed,r.plan.n,count,r.plan.groupSize(count,1),r.plan.boss,m.kind!=0,PactSky.active(r));
  queue.put(r.id,new Task(l,r,t,m.biome));
 }
 // Rotate rooms. One chunk request or up to four 100 x 13 strips per server tick.
 static void prepareTick(){
  if(queue.isEmpty())return;
  var job=queue.remove(queue.keySet().iterator().next());
  var l=job.level();var r=job.room();var t=job.plan();
  int a=(r.x+t.lo-1)>>4,b=(r.x+t.hi+1)>>4,c=(t.lo-1)>>4,d=(t.hi+1)>>4;
  int i=warmed.getOrDefault(r,0),width=d-c+1;
  if(i<(b-a+1)*width){
   l.m_6325_(a+i/width,c+i%width);
   warmed.put(r,i+1);
  }else{
   var prep=prepared.computeIfAbsent(r,k->new Prep(t.size,new BitSet()));
   if(t.size<33)return;
   int row=prep.rows().nextClearBit(0);
   for(int stop=Math.min(t.size,row+4);row<stop;row++){
    strip(l,r,t,job.biome(),t.lo+row);
    prep.rows().set(row);
   }
   if(row>=t.size)return;
  }
  queue.put(r.id,job);
 }
 static void start(ServerLevel l,Room r,List<ServerPlayer> team){
  if(!team.isEmpty())PactTowerStats.reach(l,r); // first entry, even if the round is peaceful/replayed
  if(team.isEmpty()||r.training||plans.containsKey(r)||!"isekai:tower".equals(Isekai.dim(l)))return;
  cleanup.remove(r.id);
  var m=PactFrontier.map(r);
  int count=Math.min(5,team.size()),i=m.biome;
  boolean sky=PactSky.active(r);
  var t=new TowerLayout(m.seed,r.plan.n,count,r.plan.groupSize(count,1),r.plan.boss,m.kind!=0,sky);
  int a=t.lo,b=t.hi;
  PactRoomSession.hold(l,r,a,b);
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
  queue.remove(r.id);
  var prep=prepared.remove(r);
  if(t.size>=33&&prep!=null&&prep.size()==t.size){
   for(int row=0;row<t.size;row++)if(!prep.rows().get(row))strip(l,r,t,i,a+row);
   a=-15;b=15;
  }
  if(!sky)deck(l,r,i,a,a,b,b);
  else for(int[] v:new int[][]{{a,a,-15,b},{15,a,b,b},{-14,a,14,-15},{-14,15,14,b}})
   deck(l,r,i,v[0],v[1],v[2],v[3]);
  a=t.lo;b=t.hi;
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
  for(var p:team)Isekai.say(p,"§b"+(sky?TowerDirector.zone(r.plan.depth).name()+(r.plan.n>=501&&r.plan.n<=2500?" • "+PactRegions.zone(r.plan.n).name():""):TowerLayout.NAMES[t.style])+" • "+t.size+" × "+t.size+" • "+count+" người");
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
