package vn.isekai;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.*;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai.Room;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactAscent {
 @SubscribeEvent public static void cleanOuter(net.minecraftforge.event.TickEvent.ServerTickEvent event){
  if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
  PactTerrain.sweep();
  PactTerrain.prepareTick();
  var server=event.getServer();
  int tick=server.m_129921_();
  for(var p:server.m_6846_().m_11314_())if(Math.floorMod(tick+p.m_19879_(),5)==0)PactSignals.wear(p,tick);
 }
 @SubscribeEvent public static void stopOuter(net.minecraftforge.event.server.ServerStoppedEvent event){
  PactTerrain.cleanup.clear();PactTerrain.queue.clear();
 }
 static final int[] ROUNDS={3,5,7,10,15,20,25,30,30,32,34,36,38,40,40,40,40,40};
 static int phases(Stage s){
  if(PactHeritage.active(s))return 10;
  int n=s.n;
  if(n>1000)return PactChapters.phases(n);
  if(n==1000)return 20;
  if(n>500)return 11+(n-501)/100;
  return n<=25?3:n<=50?4:n<=100?5:n<=200?6:n<=300?7:n<=400?8:n<500?9:10;
 }
 static int waves(Stage s){return ROUNDS[Math.min(ROUNDS.length-1,phases(s)-3)];}
 static int limit(int base,Room r){
  return r==null?base:base+45*(r.plan.waves-3)+(r.plan.boss?25*(phases(r.plan)-3):0);
 }
 static final String[] PHASE={"","Bình minh","Nguyệt triều","Nhật thực","Tinh vỡ","Tận thế","Hư vô","Long nộ","Huyết nguyệt","Thiên phạt","Diệt tinh","Phong ấn","Long hồn","Ảo ảnh","Thần vực","Sụp đổ","Thời không","Vạn tượng","Vô cực","Tái sinh","Khởi Nguyên"};
 static final int[][] KING={{},{0,1,3},{6,7,8,5},{2,4,9,5},{0,8,2,9,5},{9,2,5,8,0,1},{3,7,4,6},{1,9,6,3,2},{7,0,5,4,8},{8,6,2,1,9,4},{9,3,6,0,4,8,2,5},{0,4,8,2,6},{3,7,2,5,9},{6,8,0,1,7},{5,9,1,6,8},{9,2,4,6,0,5},{7,0,4,9,3,1},{1,8,6,2,7,5},{9,4,0,5,8,1,2},{4,2,7,9,6,3,8},{0,9,1,8,2,7,3,6,4,5}};
 static void skill(Titan.Life life){
  int[] moves=KING[1+(life.phase-1)%20];
  life.cast=life.floor<500
    ?PactBossMotionPlan.skill(life.signature,PactBossMotionPlan.intensity(life.hp,life.max),life.turn)
    :moves[(life.turn+life.signature)%moves.length];
 }
 static final class Run {
  int terrainPhase,rest,last,count=1,form,prior;
  boolean finished,victory,mailed,preview,restart;
  int bossStart,week,size,members;
  final Set<UUID> votes=new HashSet<>(),paid=new HashSet<>();
  final String ticket; Run(){this(UUID.randomUUID().toString());} Run(String ticket){this.ticket=UUID.fromString(ticket).toString();} final Map<UUID,PactEncounter.Stats> stats=new HashMap<>();
  final Set<UUID> hits=new HashSet<>(),earlier=new HashSet<>();
  final Map<UUID,net.minecraft.nbt.CompoundTag> pendingVictory=new LinkedHashMap<>();
  final Set<UUID> mailTargets=new HashSet<>(),mailedRecipients=new HashSet<>(),mailBlocked=new HashSet<>();
  // Only restored or newly saved records belong to this attempt.
  final Set<UUID> activeCheckpoints=new HashSet<>();
  boolean contributed(UUID id){return hits.contains(id)||earlier.contains(id);}
  final PactSky sky=new PactSky();
  final PactRest.Wave blessing=new PactRest.Wave();
 }
 static final Map<Room,Run> runs=new WeakHashMap<>();
 static int count(Room r){
  if(PactSky.active(r)){
   int present=0;
   for(UUID id:r.party)if(!PactReturn.waiting(r,id))present++;
   return Math.max(1,Math.min(5,present));
  }
  return Math.min(Math.max(1,r.party.size()),runs.computeIfAbsent(r,k->new Run()).count);}
 static void roll(Room r){
  if(PactSky.elite(r)){r.spire.elite=1+r.plan.n%4;return;}
  if(!r.plan.bossWave(r.phase)&&(r.spire.elite!=0||r.phase%3==2))
   r.spire.elite=1+new Random(PactFrontier.map(r).seed ^ (long)r.phase*0x9e3779b97f4a7c15L).nextInt(4);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void hit(LivingDamageEvent e){
  if(e.getEntity() instanceof ServerPlayer target&&e.getAmount()>0){
   var room=PactEncounter.room(target);
   if(room!=null&&room.plan.bossWave(room.phase)&&!PactRescue.fallen(target))
    PactEncounter.stats(room,target).taken+=Math.min(e.getAmount(),target.m_21223_());
  }
  if(e.getAmount()<=0||!(e.getSource().m_7639_() instanceof ServerPlayer p))return;
  var tags=e.getEntity().m_19880_();
  if(!tags.contains("ik_foe"))return;
  UUID id=Isekai.id(p);
  runs.forEach((r,state)->{
   if(state.rest==0&&r.party.contains(id)&&tags.contains("ik_room_"+r.id)){state.hits.add(id);if(r.plan.bossWave(r.phase)&&r.chief!=e.getEntity())PactEncounter.stats(r,p).damage+=Math.round(e.getAmount());}
  });
 }
 static String key(Room r){return (r.plan.n>500?"sky2/":"")+r.plan.depth+"/"+r.plan.red+"/"+r.plan.risk;}
 static int elapsed(Room r){
  var a=runs.get(r);
  return PactVictory.elapsed(r,r.seconds+(a==null?0:a.prior));
 }
 static int saved(ServerPlayer p,Room r){
  int n=PactCheckpoint.value(p,r,"round");
  return n>0&&n<r.plan.waves?n:0;
 }
 static int commonPhase(List<ServerPlayer> players,Room r,int skip){
  return players.stream().filter(p->saved(p,r)==skip).mapToInt(p->PactEncounter.saved(p,r)).min().orElse(1);
 }
 static int resumeTime(List<ServerPlayer> players,Room r,int skip){
  int phase=commonPhase(players,r,skip);
  return players.stream().filter(p->saved(p,r)==skip&&PactEncounter.saved(p,r)==phase)
   .mapToInt(p->Math.max(0,Math.min(1000000,PactCheckpoint.value(p,r,"elapsed"))))
   .max().orElse(0);
 }
 static void save(ServerPlayer p,Room r){
  if(r.training||r.phase>=r.plan.waves||r.phase<=saved(p,r))return;
  PactCheckpoint.migrate(p,r);
  PactCheckpoint.save(p,Isekai.id(p),r,r.phase,1);
 }
 static boolean camp(ServerLevel l,Room r,List<ServerPlayer> players){
  Run a=runs.computeIfAbsent(r,k->new Run());
  if(!players.isEmpty()&&r.seconds%5==0)PactCheckpoint.clock(players.get(0),r,false);
  PactFrontier.step(l,r,players);
  PactTerrain.bridge(r,players);
  PactTerrain.recover(l,r,players);
  PactPantheon.pulse(l,r,players);
  if(r.chief!=null&&r.plan.bossWave(r.phase)){
   var life=Titan.alive.get(r.chief);
   if(life!=null&&life.phase!=a.terrainPhase){
    a.terrainPhase=life.phase;
    PactTerrain.shift(l,r,life.phase,players);
   }
  }
  if(r.plan.n>500&&r.phase>0&&r.plan.bossWave(r.phase))PactEncounter.syncTimer(r,players);
  PactSky.rescue(l,r,players);
  if(PactSky.active(r)&&PactSky.tick(l,r,a,players))return true;
  if(r.phase==0){
   if(!a.preview||a.members!=players.size()){
    a.members=players.size();
    a.preview=true;
    int shared=players.stream().mapToInt(p->saved(p,r)).min().orElse(0);
    int common=commonPhase(players,r,shared);
    boolean mixed=players.stream().anyMatch(p->saved(p,r)!=shared||PactEncounter.saved(p,r)!=common);
    for(var p:players){
     PactCheckpoint.migrate(p,r);
     if(mixed)Isekai.say(p,"§eMốc khác nhau • Đội bắt đầu đợt "+(shared+1)+" • Giữ mốc cao hơn khi hỗ trợ");
     if(saved(p,r)>0)Isekai.say(p,"§bMốc cá nhân • Đợt "+(saved(p,r)+1)+PactCheckpoint.expires(p,r)+" • Chọn chơi lại trong menu Tháp");
    }
   }
   if(r.seconds<30)PactTerrain.warm(l,r,players.size());
   if(r.seconds==30){
    PactTerrain.start(l,r,players);
    a.restart=!r.party.isEmpty()&&a.votes.containsAll(r.party);
    if(a.restart)for(var p:players)Isekai.say(p,"§6Cả đội chọn xuất phát từ đầu.");
    PactChallenge.start(r,players,a);
    int skip=players.stream().mapToInt(p->saved(p,r)).min().orElse(0);
    if(skip>0&&!a.restart){
     a.last=r.phase=skip;
     a.count=players.size();
     a.prior=resumeTime(players,r,skip);
     a.blessing.begin(skip);
     int startPhase=commonPhase(players,r,skip);
     for(var p:players)if(saved(p,r)==skip&&PactEncounter.saved(p,r)==startPhase){
      PactCheckpoint.migrate(p,r);
      PactCheckpoint.restore(p,r,a,skip);
      if(r.plan.n<=500&&!a.contributed(Isekai.id(p)))
       Isekai.say(p,"§eMốc cũ chưa ghi công. Hãy tham chiến hoặc hỗ trợ để nhận thưởng.");
     }
    a.rest=0;
    for(var p:players)Isekai.say(p,"§bTiếp tục từ đầu đợt "+(skip+1)+"/"+r.plan.waves+" • Quái/boss hồi đủ máu");
    }
   }
   return false;
  }
  if(r.dead<r.expected)return false;
  if(r.phase>=r.plan.waves)return false;
  if(a.last!=r.phase){
   a.last=r.phase;
   a.blessing.begin(r.phase);
   a.rest=PactRest.TRANSITION_SECONDS+1;
   boolean anchor=PactCheckpoint.anchor(r.plan.n,r.phase,r.plan.waves,r.plan.boss);
   if(anchor&&!r.training&&!players.isEmpty())for(var id:r.party)
    if(a.contributed(id)&&PactReturn.waiting(r,id))PactCheckpoint.save(players.get(0),id,r,r.phase,1);
   for(var p:players){
    grantRest(r,a,p,ThreadLocalRandom.current()::nextInt);
    if(anchor&&a.contributed(Isekai.id(p)))save(p,r);
   }
  }
  if(--a.rest>0){
   r.seconds--;
   Isekai.at(l,r,"particle minecraft:happy_villager ~ ~4 ~ 4 0.4 4 0 24");
   for(var p:players){
    Isekai.bar(p,"§b"+PactRest.transitionText(r.phase,r.plan.waves,a.rest,a.blessing.current(Isekai.id(p))));
   }

   return true;
  }
  a.hits.retainAll(r.party);
  a.count=Math.max(1,a.hits.size());
  a.earlier.addAll(a.hits);a.hits.clear();
  return false;
 }
 static boolean inRoom(ServerPlayer p,Room r){
  UUID id=Isekai.id(p);
  return r!=null&&r.phase>0&&r.party.contains(id)&&r.spire.runs.containsKey(id)
   &&p.m_6084_()&&!PactRescue.fallen(p)&&!PactReturn.waiting(r,id)
   &&Isekai.val(p,"inside")==1&&"isekai:tower".equals(Isekai.dim(p.m_284548_()));
 }
 static int grantRest(Room r,Run a,ServerPlayer p,java.util.function.IntUnaryOperator draw){
  if(a.rest<=0||a.finished||!inRoom(p,r))return 0;
  int gift=a.blessing.receive(r.phase,Isekai.id(p),p.m_21223_()>=p.m_21233_(),draw);
  if(gift==PactRest.HEAL)p.m_5634_(6);
  return gift;
 }
 static int restBonus(ServerPlayer p,Room r){
  var state=r==null?null:runs.get(r);
  if(state==null||state.finished||!inRoom(p,r))return 0;
  return state.blessing.current(Isekai.id(p));
 }
 static boolean roomFoe(net.minecraft.world.entity.Entity foe,Room r){
  return r!=null&&foe!=null&&(foe.m_19880_().contains("ik_foe")||foe.m_19880_().contains("ik_chief"))&&foe.m_19880_().contains("ik_room_"+r.id);
 }
 @SubscribeEvent(priority=EventPriority.LOW)
 public static void restCombat(LivingHurtEvent e){
  if(e.getAmount()<=0)return;
  PactSky.damage(e);
  if(e.getSource().m_7639_() instanceof ServerPlayer p){
   Room r=PactEncounter.room(p);
   boolean melee=e.getSource().m_7640_()==p;
   if(r!=null&&r.chief==e.getEntity()&&inRoom(p,r)){
    float hit=PactPantheon.strike(p,r,e.getAmount());
    e.setAmount(melee?PactPantheon.blade(p,r,hit):hit);
   }
   if(melee&&roomFoe(e.getEntity(),r))e.setAmount(PactRest.outgoing(restBonus(p,r),e.getAmount()));
  }
  if(e.getEntity() instanceof ServerPlayer p){
   Room r=PactEncounter.room(p);
   if(roomFoe(e.getSource().m_7639_(),r)||roomFoe(e.getSource().m_7640_(),r))
    e.setAmount(PactRest.incoming(restBonus(p,r),e.getAmount()));
  }
 }
 static void forgetRest(ServerPlayer p){
  UUID id=Isekai.id(p);
  for(Run a:runs.values()){
   a.blessing.remove(id);
   a.sky.ready.remove(id);
   a.sky.holding.remove(id);
  }
 }
 @SubscribeEvent public static void leaveRest(PlayerEvent.PlayerChangedDimensionEvent e){
  if(e.getEntity() instanceof ServerPlayer p)forgetRest(p);
 }
 @SubscribeEvent public static void logoutRest(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)forgetRest(p);
 }
 @SubscribeEvent public static void deathRest(LivingDeathEvent e){
  if(e.getEntity() instanceof ServerPlayer p)forgetRest(p);
 }
 static void pulse(ServerLevel l,Room r,List<ServerPlayer> party){
  if(r.chief==null)return;
  var life=Titan.alive.get(r.chief);
  if(life==null)return;
  Run a=runs.computeIfAbsent(r,k->new Run());
  if(a.form==life.phase)return;
  a.form=life.phase;
  String fx=a.form*3<=life.phases?"soul_fire_flame":a.form*3<=life.phases*2?"end_rod":"flame";
  Isekai.at(l,r,"execute at @e[tag=ik_chief,tag=ik_room_"+r.id+",limit=1] run particle minecraft:"+fx+" ~ ~2 ~ 1.2 1.4 1.2 0.08 90");
  if(!PactHeritage.active(r.plan)&&r.plan.n==1000&&(a.form%5==1||a.form==20)){
   String act=a.form==20?"Phán Quyết":new String[]{"Khai Thiên","Nghịch Lưu","Vỡ Giới","Tái Tạo"}[(a.form-1)/5];
   for(var p:party){
    Isekai.say(p,"§dOrigin • "+act+" • Theo dõi ấn trận trên thanh hành động");
    Isekai.cmd(p,"playsound minecraft:block.end_portal.spawn master @s ~ ~ ~ 0.45 1.2");
   }
  }
  for(var p:party)Isekai.say(p,"§6✦ "+PactChapters.label(r.plan.n,a.form)+" • P"+a.form+"/"+life.phases);
 }
 record Heal(long tick,float amount){}
 static final Map<ServerPlayer,Deque<Heal>> history=new WeakHashMap<>();
 static float budget(ServerPlayer p,float amount){
  long now=p.m_9236_().m_46467_();
  var q=history.computeIfAbsent(p,k->new ArrayDeque<>());
  while(!q.isEmpty()&&now-q.peek().tick>=20)q.remove();
  float left=3;
  for(var h:q)left-=h.amount;
  float gain=Math.max(0,Math.min(amount,left));
  if(gain>0)q.add(new Heal(now,gain));
  return gain;
 }
 static void drain(ServerPlayer p,float amount){float n=budget(p,amount);if(n>0)p.m_5634_(n);}
 static void siphon(ServerPlayer p,float amount){float n=budget(p,amount);if(n>0)PactFlow.heal(p,p,n);}
}
