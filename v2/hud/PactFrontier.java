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
 // Preserve legacy records and never move a returning player twice.
 static void migrate(ServerPlayer p){
  var data=Pact.d(p);
  if(data.m_128451_("skyEpoch")>=1){split(p);return;}
  var book=Isekai.book(p);
  var cap=BigInteger.valueOf(500);
  var prior=book.best();
  for(String k:new String[]{"frontierBest","frontierPartyBest","frontierSoloBest"}){
   String raw=data.m_128461_(k);
   if(!raw.matches("[0-9]+"))continue;
   data.m_128359_("legacy/"+k,raw);
   data.m_128359_(k.replace("frontierParty","skyParty").replace("frontierSolo","skySolo"),new BigInteger(raw).min(cap).toString());
  }
  data.m_128359_("legacy/depth",book.depth().toString());
  data.m_128359_("legacy/best",prior.toString());
  if(prior.compareTo(cap)>0){
   book.save("best",cap);
   book.save("floor",book.depth().min(cap));
   Isekai.say(p,"§bKỷ lục Vô Tận cũ • "+prior+" • Đã lưu riêng");
  }
  data.m_128405_("skyEpoch",1);
  split(p);
 }
 // Earlier candidates used one ledger for both sides of floor 1000.
 static void split(ServerPlayer p){
  var t=d(p);
  if(t.m_128451_("skyEpoch")!=1)return;
  var cap=BigInteger.valueOf(1000);
  for(String k:new String[]{"frontierBest","skyPartyBest","skySoloBest"}){
   var raw=t.m_128461_(k);
   if(!raw.matches("[0-9]+"))continue;
   var depth=new BigInteger(raw);
   boolean common=k.equals("frontierBest");
   if(depth.compareTo(cap)>0){
    t.m_128359_(common?"endless/paid":"endless/"+k,raw);
    t.m_128359_(k,"1000");
    if(!common)record(Realm.child(world(p),"endless/"+board(k.equals("skyPartyBest"))),new Score(uuid(p),name(p),depth));
   }
   if(!common&&depth.signum()>0)record(Realm.child(world(p),"story/"+board(k.equals("skyPartyBest"))),new Score(uuid(p),name(p),depth.min(cap)));
  }
  t.m_128405_("skyEpoch",2);
 }
 static int danger(Stage s){return (s.red?1:0)+(s.risk?1:0)+(s.late?1:0);}
 static String region(Stage s){
  if(PactHeritage.active(s))return "Di sản • "+CURSES[cycle(s)];
  if(s.n<=500)return "Vọng Tinh";
  if(s.n>1000&&s.n<=2500)return PactChapters.area(s.n);
  if(s.n>2500)return "Vô tận • "+TowerDirector.zone(s.depth).name();
  if(s.n==1000)return "Thần Điện Khởi Nguyên";
  int i=(s.n-501)/10;
  return new String[]{"Thiên Không","Long Giới","Hư Không","Thần Giới","Tận Thế"}[i/10]+" • "+PactRegions.zone(s.n).name();
 }
 static int shards(Stage s){
  if(s.n<=500)return 1;
  if(s.n>1000)return 3+Math.min(5,(s.n-1001)/100)+(s.risk?2:s.red?1:0);
  return s.n==1000?100:new int[]{3,4,5,6,8}[(s.n-501)/100];
 }
 static boolean endless(Stage s){return s.n>2500||PactHeritage.active(s);}
 static int cycle(Stage s){return endless(s)?s.depth.subtract(BigInteger.valueOf(PactHeritage.active(s)?501:2501)).divide(BigInteger.TEN).mod(BigInteger.valueOf(3)).intValue():-1;}
 // Alternating telegraphs, one resolution per cycle even after lag.
 static boolean safe(int mode,double x,double z){
  return switch(mode){
   case 0 -> x*x+z*z<=36;
   case 1 -> x*x+z*z>=49;
   case 2 -> Math.abs(x)<=4;
   default -> Math.abs(z)<=4;
  };
 }
 static final class MapRoll {
  int due,last,mode,turn;
  int bossPhase,visual,resolvedPhase;
  final int biome,kind;
  int x,z;
  int size;
  boolean built;
  final Set<String> credited=new HashSet<>();
  final Set<UUID> visited=new HashSet<>();
  final long seed;
  final PactSidePlan side;
  MapRoll(Room r){
   // A fresh Room for the same depth must not reroll its reward.
   seed=r.plan.depth.hashCode()*0x9E3779B97F4A7C15L+0x510ADE;
   var rng=new Random(seed);
   int roll=rng.nextInt(6);
   biome=r.plan.n>500&&r.plan.n<=1000?PactSummit.theme(r.plan):r.plan.n>=15?TowerDirector.zone(r.plan.depth).style()%6:roll;
   kind=r.training?0:event(rng.nextInt(100));
   x=rng.nextBoolean()?11:-11;z=rng.nextBoolean()?11:-11;
   side=kind==1?new PactSidePlan(seed,Integer.signum(z)):null;
  }
 }
 static final Map<Room,MapRoll> maps=new WeakHashMap<>();
 static MapRoll map(Room r){return maps.computeIfAbsent(r,MapRoll::new);}
 static CompoundTag snapshot(Room r){
  var m=map(r);var t=new CompoundTag();t.m_128405_("v",1);t.m_128356_("seed",m.seed);
  int[] ns={m.due,m.last,m.mode,m.turn,m.bossPhase,m.visual,m.resolvedPhase,m.x,m.z,m.size,m.biome,m.kind};
  String[] ks={"due","last","mode","turn","bossPhase","visual","resolvedPhase","x","z","size","biome","kind"};
  for(int i=0;i<ks.length;i++)t.m_128405_(ks[i],ns[i]);t.m_128379_("built",m.built);
  PactSky.writeSet(t,"visited",m.visited);
  if(m.side!=null)t.m_128365_("side51",PactSideTrial.snapshot(m.side));
  var guild=new CompoundTag();for(String g:m.credited)guild.m_128379_(g,true);t.m_128365_("credited",guild);
  return t;
 }
 static void restoreSnapshot(Room r,CompoundTag t){
  var m=new MapRoll(r);
  if(t.m_128451_("v")!=1||t.m_128454_("seed")!=m.seed||t.m_128451_("biome")!=m.biome||t.m_128451_("kind")!=m.kind)
   throw new IllegalArgumentException("frontier identity");
  m.due=t.m_128451_("due");m.last=t.m_128451_("last");m.mode=t.m_128451_("mode");m.turn=t.m_128451_("turn");
  m.bossPhase=t.m_128451_("bossPhase");m.visual=t.m_128451_("visual");m.resolvedPhase=t.m_128451_("resolvedPhase");
  m.x=t.m_128451_("x");m.z=t.m_128451_("z");m.size=t.m_128451_("size");m.built=t.m_128471_("built");
  if(Math.abs(m.x)>50||Math.abs(m.z)>50||m.size<0||m.size>5)throw new IllegalArgumentException("frontier bounds");
  PactSky.readSet(t,"visited",m.visited);
  if(m.side!=null&&t.m_128441_("side51"))try{PactSideTrial.restore(m.side,t.m_128469_("side51"));}
  catch(IllegalArgumentException bad){com.mojang.logging.LogUtils.getLogger().warn("Ignored invalid optional side room state; main checkpoint retained",bad);}
  var guild=t.m_128469_("credited");if(guild.m_128431_().size()>5)throw new IllegalArgumentException("guild credit roster");
  for(String g:guild.m_128431_())if(guild.m_128471_(g))m.credited.add(g);
  maps.put(r,m);
 }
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
  if((r.training&&!PactHeritage.active(r.plan))||!"isekai:tower".equals(Isekai.dim(level)))return;
  var m=map(r);
  if(!m.built&&!players.isEmpty()){
   PactSummit.expand(level,r);
   m.built=true;
  }
  if(m.size==0&&(r.seconds>=30||r.phase>0))m.size=Math.max(1,players.size());
  if(r.phase==0&&r.seconds==30)for(var p:players){
   String title=region(r.plan)+" • "+PactSummit.aspects[m.biome];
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
   if(PactHeritage.active(r.plan)&&r.dead<r.expected&&r.seconds%24==20)Isekai.bar(p,"§eVô tận • Về tâm 5 ô trong 4 giây");
   if(PactHeritage.active(r.plan)&&r.dead<r.expected&&r.seconds%24==0&&x*x+z*z>25)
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
 static String board(boolean team){return team?"skyParty":"skySolo";}
 static int startingSize(Room r){
  int n=map(r).size;
  return Math.max(1,n>0?n:r.finishers);
 }
 static int rewardKind(Room r,UUID id){
  var m=map(r);int kind=m.visited.contains(id)?m.kind:0;
  var a=PactAscent.runs.get(r);
  // One extra reward at most, using the existing per-floor ledger and offline
  // receipt special012. Treasure copies never pay directly.
  if(a!=null&&a.contributed(id)&&a.sky.earnedTreasure.contains(id))kind=2;
  return kind;
 }
 static void win(ServerPlayer p,Room r){
  boolean party=startingSize(r)>1;
  int kind=rewardKind(r,Isekai.id(p));
  if(award(p,r.plan,party,kind)){PactVictory.specialReward(p,r);if(r.plan.boss)creditGuild(p,r);}
 }
 static void creditGuild(ServerPlayer p,Room r){
  String guild=team(p,true);
  if(guild.isEmpty()||!map(r).credited.add(guild))return;
  PactSaga.guild(p);
  // Mark all outstanding letters for this fight before their recipients reconnect.
  var run=PactAscent.runs.get(r);
  if(run!=null)PactCheckpoint.markGuild(p,r.party,run.ticket,guild);
 }
 static boolean award(ServerPlayer p,Stage stage,boolean party,int kind){
  var depth=stage.depth;
  PactEvolution.credit(p,stage);
  if(!Isekai.book(p).best().equals(depth))return false;
  if(PactHeritage.active(stage))return false;
  String ladder=stage.n>2500?"endless/"+board(party):board(party);
  String personal=ladder+"Best";
  String prior=d(p).m_128461_(personal);
  if(!prior.isEmpty()&&new BigInteger(prior).compareTo(depth)>=0)return false;
  d(p).m_128359_(personal,depth.toString());
  record(Realm.child(world(p),stage.n>2500?ladder:"story/"+ladder),new Score(uuid(p),name(p),depth));
  String reward=stage.n>2500?"endless/paid":"frontierBest";
  String best=d(p).m_128461_(reward);
  if(stage.n>1000&&stage.n<=2500){
   String archived=d(p).m_128461_("endless/paid");
   if(archived.matches("[0-9]+")&&new BigInteger(archived).compareTo(depth)>=0)return false;
  }
  if(!best.isEmpty()&&new BigInteger(best).compareTo(depth)>=0)return false;
  d(p).m_128359_(reward,depth.toString());
  int base=shards(stage),extra=kind==1?2:kind==2?4:0;
  int shards=base+extra;
  inc(p,"shards010",shards);
  if(stage.n>500&&stage.n<=2500&&stage.boss){
   int j=job(p);
   if(j>=0&&n(p,"skyMaster"+j)<32){
    int rank=inc(p,"skyMaster"+j,1);
    Isekai.say(p,"§bTinh thông "+role(p)+" • "+rank+"/32 • Mỗi 4 bậc tăng 1% sát thương trong tháp khi mặc đủ 4 món.");
   }
   if(stage.n%100==0){
    inc(p,"trader010",2);
    Isekai.say(p,"§6Hoàn thành "+region(stage)+" • +2 phiếu thương nhân");
   }
   if(stage.n==1000)set(p,"skyOrigin",1);
  }
  if(kind==3)inc(p,"trader010",1);
  Isekai.say(p,"§b+"+base+" mảnh Tinh Vân kỷ lục"+(extra>0?" • +"+extra+" mảnh phòng đặc biệt":"")+(kind==3?" • +1 phiếu thương nhân":"")+" • N → Tháp Vọng Tinh");
  if(depth.equals(BigInteger.valueOf(500)))Isekai.say(p,"§dCổng Thiên Giới đã mở • T501");
  if(depth.equals(BigInteger.valueOf(1000)))Isekai.say(p,"§dMở chương III • Vực Thẳm Vĩnh Hằng");
  if(stage.n==1500||stage.n==2000)Isekai.say(p,"§dMở chương • "+PactChapters.CH[stage.n/500]);
  if(stage.n==2500)Isekai.say(p,"§dMở Vô tận • T2501");
  PactSaga.progress(p,stage.boss?3:1);
  if(stage.boss)PactTreasure.earned(p,"tower:boss:"+depth,TreasureSourceRules.bossMilestoneKey(stage.n));
  return true;
 }
}
