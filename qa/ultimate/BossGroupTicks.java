package vn.isekai;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class BossGroupTicks{
 static Isekai.Room r;
 static int age,casts,prep;
 static long prepStart;
 static final long[] entryWall=new long[600];
 static final Map<UUID,Integer> paid=new HashMap<>();
 static final Set<UUID> originalTeam=new HashSet<>();
 static int playerDamageHits,phaseNudges;
 static boolean finished;
 static long cpuStart,wallStart;
 static long[] cpu=new long[1200],elapsed=new long[1200];
 static final java.lang.management.ThreadMXBean bean=java.lang.management.ManagementFactory.getThreadMXBean();
 static PactSkillQuote.Offer offer(net.minecraft.server.level.ServerPlayer p,int slot){
  var detail=PactSkillInfo.decode(PactJobCombat.detail(p,slot-1));
  var q=detail==null?null:PactSkillQuote.find(detail.lines());
  if(q==null)throw new AssertionError("missing native SP quote");
  return q;
 }
 // Real connected player, disposable progression only. Check the native
 // server-owned quote and actual career ledger, not a separate fake wallet.
 static void skillPurchase(net.minecraft.server.level.ServerPlayer p,int base){
  Isekai.set(p,"job",0);Pact.set(p,"base",base);Pact.set(p,"job",0);Pact.set(p,"page",0);
  Pact.set(p,"career1.career.high",500);
  var k=PactJobCombat.kit(p);if(k==null)throw new AssertionError("fixture kit");
  var q=offer(p,1);
  if(!q.data().ready()||q.data().balance()!=PactJobCombat.spare(p))throw new AssertionError("SP quote not ready");
  Pact.set(p,"page",1);
  int alternate=PactJobCombat.rank(p,0),balance=PactJobCombat.spare(p);
  if(!PactJobCombat.purchaseQuote(p,k.id(),1,q.token()).equals(PactSkillQuote.STALE)||
      PactJobCombat.rank(p,0)!=alternate||PactJobCombat.spare(p)!=balance)throw new AssertionError("stale page debited");
  Pact.set(p,"page",0);
  q=offer(p,1);var other=offer(p,2);int rank=PactJobCombat.rank(p,0);
  balance=PactJobCombat.spare(p);
  var result=PactJobCombat.purchaseQuote(p,k.id(),1,q.token());
  if(!result.startsWith("Đã ")||PactJobCombat.rank(p,0)!=rank+1||PactJobCombat.spare(p)!=balance-q.data().cost())
   throw new AssertionError("native SP debit "+result);
  if(!PactJobCombat.purchaseQuote(p,k.id(),1,q.token()).equals(result)||!result.equals(PactJobCombat.skillReceipt(p,q.token()))||
      PactJobCombat.rank(p,0)!=rank+1||PactJobCombat.spare(p)!=balance-q.data().cost())throw new AssertionError("duplicate SP debit");
  int rank2=PactJobCombat.rank(p,1);
  if(!PactJobCombat.purchaseQuote(p,k.id(),2,other.token()).equals(PactSkillQuote.STALE)||PactJobCombat.rank(p,1)!=rank2)
   throw new AssertionError("parallel stale SP debit");
  var receipt=PactActionReceipt.get(p,PactActionReceipt.SKILL);
  if(receipt==null||receipt.stage()!=PactActionReceipt.Stage.DONE||receipt.kind()!=k.id()||receipt.cost()!=q.data().cost())
   throw new AssertionError("SP durable receipt");
  System.out.println("OBS SP NATIVE PASS kit="+k.id()+" before="+balance+" after="+PactJobCombat.spare(p));
 }
 static void encounter(MinecraftServer s,List<net.minecraft.server.level.ServerPlayer> team){
  var l=Isekai.tower(s);
  if(r==null){
   n=0;originalTeam.addAll(team.stream().map(Isekai::id).toList());
   if(originalTeam.size()!=4)throw new AssertionError("require four actual clients");
   prepStart=System.nanoTime();
   System.out.println("OBS ARENA ENTRY: controlled arena placement, actual live clients; 30 seconds preparation as in production");
   var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
   r=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(125),false,false),false);
   game.rooms.put(r.id,r);PactAscent.runs.put(r,new PactAscent.Run());
   Isekai.at(l,r,"forceload add ~-14 ~-14 ~14 ~14");
   if(!new ArenaCache().prepare(l,r))throw new AssertionError("arena");
   int fixtureBase=0;
   for(var p:team)skillPurchase(p,++fixtureBase);
   int i=0;
   for(var p:team){
    r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);
    p.m_8999_(l,r.x-3.5+i++*2,80,6.5,180,0);
    p.m_143403_(net.minecraft.world.level.GameType.ADVENTURE);
    r.spire.enter(r,p);Isekai.fx(p,"resistance",600,4);
    Isekai.set(p,"job",0);Pact.set(p,"base",i);Pact.set(p,"job",0);
    var kit=PactJobCombat.kit(p);
    if(kit==null)throw new AssertionError("fixture kit missing");
    for(int j=0;j<4;j++)Pact.set(p,PactJobCombat.prefix(p,kit)+"r"+j,1);
    p.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(1024);
    p.m_21153_(p.m_21233_());
   }
   // Offset the fixture clock by two seconds so the normal room tick
   // cannot auto-spawn wave one before our controlled boss start.
   PactAscent.runs.get(r).count=team.size();r.seconds=-2;
  }
  if(finished)return;
  if(prep<600){
   // The regular room has a preparation period. Keep transition evidence
   // separate from the active boss windows; never erase a cold-entry spike.
   entryWall[prep++]=System.nanoTime()-wallStart;
   return;
  }
  if(prep==600){
   if(r.phase!=0||r.chief!=null)throw new AssertionError("unexpected automatic wave during prep");
   long[] entry=entryWall.clone();Arrays.sort(entry);
   System.out.println("OBS ENTRY TPS="+600e9/(System.nanoTime()-prepStart)+" p95="+entry[569]/1e6+" p99="+entry[593]/1e6+" max="+entry[599]/1e6);
   prep++;n=0;r.seconds=30;
   System.out.println("OBS BOSS START: synthetic health/mana/phase workload, actual live clients");
   PactTerrain.start(l,r,team);r.phase=r.plan.waves-1;
   if(!Isekai.wave(l,r))throw new AssertionError("wave");
   for(var p:team){
    var rows=Pact.partyReadiness(p);
    if(rows.size()!=5||!rows.get(0).startsWith("Tổ đội: 4/4 online")||rows.stream().skip(1).anyMatch(row->!row.endsWith("Trong trận")))
     throw new AssertionError("actual party roster "+rows);
    var summary=PactTowerView.checkpointSummary(p,r.plan,r);
    if(!summary.contains("Tổ đội")||!summary.contains("5 phút"))throw new AssertionError("current room resume rule "+summary);
    System.out.println("OBS PARTY NATIVE PASS "+rows.get(0));
   }

  }
  if(r.party.size()!=4||!r.party.equals(originalTeam)||!new HashSet<>(team.stream().map(Isekai::id).toList()).equals(originalTeam))
   throw new AssertionError("party membership changed");
  for(var p:team)if(p.m_284548_()!=l||!p.m_6084_()||PactRescue.fallen(p))throw new AssertionError("member lost "+Isekai.id(p));
  var life=Titan.alive.get(r.chief);
  if(life==null||!r.chief.m_6084_())throw new AssertionError("boss lost "+age);
  if(age%40==0){
   for(var p:team){
    int slot=(age/40)%4;
    // Synthetic aim and mana setup only. Normal survival and key binding tests are separate.
    double dx=r.chief.m_20185_()-p.m_20185_(),dz=r.chief.m_20189_()-p.m_20189_();
    p.m_146922_((float)Math.toDegrees(Math.atan2(-dx,dz)));p.m_146926_(0);
    Pact.set(p,"mana",200);
    long hpBefore=life.hp;
    PactJobCombat.cast(p,slot,false,slot+1);
    if(life.hp<hpBefore)playerDamageHits++;
    int balance=Pact.n(p,"mana");
    if(balance<200){
     paid.merge(Isekai.id(p),1,Integer::sum);casts++;
     PactJobCombat.cast(p,slot,false,slot+1);
     if(Pact.n(p,"mana")!=balance)throw new AssertionError("duplicate skill debit");
    }
   }
  }
  // Exercise the complete boss phase machine even when controlled rank-one
  // skills are weak. Phase stimulus is separately reported, never a claim
  // about progression difficulty or a human victory.
  if(age>1200&&age%100==0&&life.phase<life.phases){life.take(life.max/20);phaseNudges++;}
  if(age%200==0)System.out.println("OBS ARENA ticks="+age+" phase="+life.phase+"/"+life.phases+" turn="+life.turn+" playersPaid="+paid.size()+" casts="+casts+" party="+r.party.size());
  if(age==9710){
   if(paid.size()!=4||paid.values().stream().anyMatch(n->n<3)||playerDamageHits<4||life.phase!=life.phases||life.turn<=0)
    throw new AssertionError("missing combat workload: "+paid+" damageHits="+playerDamageHits+" phase="+life.phase);
   finished=true;
   System.out.println("OBS COMBAT PASS paid="+paid.values()+" damageHits="+playerDamageHits+" phaseNudges="+phaseNudges);
  }
  age++;
 }
 static long[] rolling,window=new long[1200];
 static int n;static java.lang.reflect.Field players;
 static long start,gc;
 static long pauses(){return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(g->Math.max(0,g.getCollectionTime())).sum();}
 @SubscribeEvent public static void end(TickEvent.ServerTickEvent tick)throws Exception{
  if(tick.phase!=TickEvent.Phase.END){cpuStart=bean.getCurrentThreadCpuTime();wallStart=System.nanoTime();return;}
  var s=tick.getServer();
  if(players==null){players=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11196_");players.setAccessible(true);}
  if(((List<?>)players.get(s.m_6846_())).size()!=4){
   if(r!=null&&!finished)throw new AssertionError("lost four-client group");n=0;return;
  }
  if(r!=null||java.nio.file.Files.exists(java.nio.file.Path.of("start-qa")))encounter(s,new ArrayList<>((List<net.minecraft.server.level.ServerPlayer>)players.get(s.m_6846_())));
  if(r!=null&&prep<=600)return;
  if(n>=100){cpu[n-100]=bean.getCurrentThreadCpuTime()-cpuStart;elapsed[n-100]=System.nanoTime()-wallStart;}
  if(rolling==null)for(var f:MinecraftServer.class.getDeclaredFields()){
   if(f.getType()!=long[].class)continue;f.setAccessible(true);long[] v=(long[])f.get(s);
   if(v!=null&&v.length==100)rolling=v;
  }
  if(rolling==null)throw new AssertionError("missing server tick time ring");
  if(++n==100){gc=pauses();start=System.nanoTime();}
  if(n>100&&n%100==0&&rolling!=null)System.arraycopy(rolling,0,window,n-200,100);
  if(n==1300){
   long now=System.nanoTime();Arrays.sort(window);Arrays.sort(cpu);Arrays.sort(elapsed);System.out.println("OBS CPU95="+cpu[1139]/1e6+" wall95="+elapsed[1139]/1e6);
   var rt=Runtime.getRuntime();
   System.out.println("OBS TPS="+1200e9/(now-start)+" p95="+window[1139]/1e6+" p99="+window[1187]/1e6+" over50="+Arrays.stream(window).filter(v->v>50000000L).count()+" gc="+(pauses()-gc)+" heap="+(rt.totalMemory()-rt.freeMemory())/1048576);
   n=100;start=now;gc=pauses();
  }
 }
}
