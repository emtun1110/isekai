package vn.isekai;

import java.math.BigInteger;
import java.util.*;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import vn.isekai.Isekai.Room;
import static vn.isekai.Pact.*;

final class PactFrontier {
 static final String[] EVENTS={"","Mật thất","Kho báu","Thương nhân"};
 static final String[] SIGNS={"","amethyst_block","gold_block","emerald_block"};
 static final String[] CURSES={"Sương giá","Hoàng hôn","Kiệt lực"};
 static int event(int roll){return roll<12?1:roll<26?2:roll<38?3:0;}
 static int danger(Stage s){return (s.red?1:0)+(s.risk?1:0)+(s.late?1:0);}
 static int cycle(Stage s){return s.late?s.depth.subtract(BigInteger.valueOf(501)).divide(BigInteger.TEN).mod(BigInteger.valueOf(3)).intValue():-1;}
 static final class MapRoll {
  final int biome,kind,x,z;
  int size;
  boolean built;
  final Set<String> credited=new HashSet<>();
  final Set<UUID> visited=new HashSet<>();
  MapRoll(Room r){
   // A fresh Room for the same depth must not reroll its reward.
   var rng=new Random(r.plan.depth.hashCode()*0x9E3779B97F4A7C15L+0x510ADE);
   biome=rng.nextInt(6);
   kind=r.training?0:event(rng.nextInt(100));
   x=rng.nextBoolean()?11:-11;z=rng.nextBoolean()?11:-11;
  }
 }
 static final Map<Room,MapRoll> maps=new WeakHashMap<>();
 static MapRoll map(Room r){return maps.computeIfAbsent(r,MapRoll::new);}
 static void build(ServerLevel l,Room r){
  var m=map(r);
  if(m.kind==0)return;
  int x=m.x,z=m.z;
  PactSummit.fill(l,r,x-2,80,z-2,x+2,85,z+2,"air");
  PactSummit.fill(l,r,x-2,79,z-2,x+2,79,z+2,PactSummit.floors[m.biome]);
  PactSummit.fill(l,r,x-2,85,z-2,x+2,85,z+2,"tinted_glass");
  for(int a:new int[]{-2,2})for(int b:new int[]{-2,2})
   PactSummit.fill(l,r,x+a,80,z+b,x+a,84,z+b,PactSummit.walls[m.biome]);
  PactSummit.fill(l,r,x,79,z,x,79,z,SIGNS[m.kind]);
  PactSummit.fill(l,r,x,84,z,x,84,z,PactSummit.lights[m.biome]);
  if(m.kind==1){
   PactSummit.fill(l,r,x-2,80,z-2,x-2,83,z+2,"tinted_glass");
   PactSummit.fill(l,r,x+2,80,z-2,x+2,83,z+2,"tinted_glass");
   PactSummit.fill(l,r,x-1,80,z-2,x+1,83,z-2,"tinted_glass");
   PactSummit.fill(l,r,x-1,80,z+2,x+1,83,z+2,"tinted_glass");
   int gate=z-2*Integer.signum(z);
   PactSummit.fill(l,r,x,80,gate,x,82,gate,"air");
  }
 }
 static void step(ServerLevel level,Room r,List<ServerPlayer> players){
  if(r.training||!"isekai:tower".equals(Isekai.dim(level)))return;
  var m=map(r);
  if(!m.built&&!players.isEmpty()){
   PactSummit.expand(level,r);
   m.built=true;
  }
  if(m.size==0&&(r.seconds>=30||r.phase>0))m.size=Math.max(1,players.size());
  if(r.phase==0&&r.seconds==30)for(var p:players){
   String title=(r.plan.late?"Vô tận • "+CURSES[cycle(r.plan)]:"Vọng Tinh")+" • "+PactSummit.aspects[m.biome];
   Isekai.say(p,"§b"+title+" • T"+r.plan.depth);
   if(m.kind!=0)Isekai.say(p,"§e"+EVENTS[m.kind]+" • "+(m.kind==1?"Tìm ô thạch anh tím":(m.x>0?"Đông":"Tây")+" "+(m.z>0?"Nam":"Bắc"))+" • Giữ Shift trên ô màu rồi thắng tầng.");
  }
  if(r.phase<=0||r.dead>=r.expected)return;
  for(var p:players){
   if(!p.m_6084_()||PactRescue.fallen(p)||!PactAscent.inRoom(p,r))continue;
   double x=p.m_20185_()-r.x-.5,z=p.m_20189_()-.5;
   if(m.kind!=0&&Math.abs(x-m.x)<1.5&&Math.abs(z-m.z)<1.5&&p.m_6144_()&&m.visited.add(Isekai.id(p))){
    Isekai.fx(p,"regeneration",4,0);
    Isekai.say(p,"§a"+EVENTS[m.kind]+" • Đã khám phá. Tham chiến và thắng để nhận thưởng.");
   }
   if(r.plan.late&&r.dead<r.expected&&r.seconds%24==20)Isekai.bar(p,"§eVô tận • Về tâm 5 ô trong 4 giây");
   if(r.plan.late&&r.dead<r.expected&&r.seconds%24==0&&x*x+z*z>25)
    Isekai.fx(p,new String[]{"slowness","darkness","weakness"}[cycle(r.plan)],3,0);
  }
 }
 record Score(String id,String name,BigInteger depth){}
 static List<Score> top(CompoundTag b){
  var rows=new ArrayList<Score>();
  for(int i=0;i<10;i++){
   String d=b.m_128461_("d"+i);
   if(!d.isEmpty())rows.add(new Score(b.m_128461_("u"+i),b.m_128461_("n"+i),new BigInteger(d)));
  }
  return rows;
 }
 static void record(CompoundTag b,Score score){
  var rows=top(b);
  for(var row:rows)if(row.id.equals(score.id)&&row.depth.compareTo(score.depth)>=0)return;
  rows.removeIf(row->row.id.equals(score.id));rows.add(score);
  rows.sort(Comparator.comparing(Score::depth).reversed());
  for(int i=0;i<Math.min(10,rows.size());i++){
   var row=rows.get(i);
   b.m_128359_("u"+i,row.id);b.m_128359_("n"+i,row.name);b.m_128359_("d"+i,row.depth.toString());
  }
 }
 static String board(boolean team){return team?"frontierParty":"frontierSolo";}
 static void win(ServerPlayer p,Room r){
  var m=map(r);
  boolean party=(m.size==0?r.finishers:m.size)>1;
  int kind=m.visited.contains(Isekai.id(p))?m.kind:0;
  if(award(p,r.plan,party,kind)&&r.plan.boss)creditGuild(p,r);
 }
 static void creditGuild(ServerPlayer p,Room r){
  String guild=team(p,true);
  if(guild.isEmpty()||!map(r).credited.add(guild))return;
  PactSaga.guild(p);
  // Mark all outstanding letters for this fight before their recipients reconnect.
  var run=PactAscent.runs.get(r);
  if(run!=null&&run.mailed)PactCheckpoint.markGuild(p,r.party,run.ticket,guild);
 }
 static boolean award(ServerPlayer p,Stage stage,boolean party,int kind){
  var depth=stage.depth;
  if(!Isekai.book(p).best().equals(depth))return false;
  String personal=board(party)+"Best";
  String prior=d(p).m_128461_(personal);
  if(!prior.isEmpty()&&new BigInteger(prior).compareTo(depth)>=0)return false;
  d(p).m_128359_(personal,depth.toString());
  record(Realm.child(world(p),board(party)),new Score(uuid(p),name(p),depth));
  String best=d(p).m_128461_("frontierBest");
  if(!best.isEmpty()&&new BigInteger(best).compareTo(depth)>=0)return false;
  d(p).m_128359_("frontierBest",depth.toString());
  int shards=(stage.late?3:1)+(kind==1?2:kind==2?4:0);
  inc(p,"shards010",shards);
  if(kind==3)inc(p,"trader010",1);
  Isekai.say(p,"§b+"+shards+" mảnh Tinh Vân"+(kind==3?" • +1 phiếu thương nhân":"")+" • M → Tháp Vọng Tinh");
  if(depth.equals(BigInteger.valueOf(500)))Isekai.say(p,"§dMở Vô tận • T501 trở đi, dị biến đổi mỗi 10 tầng.");
  PactSaga.progress(p,stage.boss?3:1);
  return true;
 }
}
