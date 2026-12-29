package vn.isekai;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
@Mod.EventBusSubscriber(modid="isekai")
public final class LiveTicks{
 static Isekai.Room r;
 static int age,casts;
 static final Set<UUID> paid=new HashSet<>();
 static long cpuStart,wallStart;
 static long[] cpu=new long[1200],elapsed=new long[1200];
 static final java.lang.management.ThreadMXBean bean=java.lang.management.ManagementFactory.getThreadMXBean();
 static void encounter(MinecraftServer s,List<net.minecraft.server.level.ServerPlayer> team){
  var l=Isekai.tower(s);
  if(r==null){
   n=0;System.out.println("OBS BOSS START");
   var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
   r=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(125),false,false),false);
   game.rooms.put(r.id,r);PactAscent.runs.put(r,new PactAscent.Run());
   Isekai.at(l,r,"forceload add ~-14 ~-14 ~14 ~14");
   if(!new ArenaCache().prepare(l,r))throw new AssertionError("arena");
   int i=0;
   for(var p:team){
    r.party.add(Isekai.id(p));Isekai.set(p,"inside",1);
    p.m_8999_(l,r.x-3.5+i++*2,80,6.5,180,0);
    p.m_143403_(net.minecraft.world.level.GameType.ADVENTURE);
    r.spire.enter(r,p);Isekai.fx(p,"resistance",600,4);
    Isekai.set(p,"job",0);Pact.set(p,"base",i);Pact.set(p,"job",0);
    var kit=PactJobCombat.kit(p);
    for(int j=0;j<4;j++)Pact.set(p,PactJobCombat.prefix(p,kit)+"r"+j,1);
    p.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(1024);
    p.m_21153_(p.m_21233_());
   }
   PactAscent.runs.get(r).count=team.size();r.seconds=30;
   PactTerrain.start(l,r,team);r.phase=r.plan.waves-1;
   if(!Isekai.wave(l,r))throw new AssertionError("wave");
  }
  var life=Titan.alive.get(r.chief);
  if(life==null||!r.chief.m_6084_())throw new AssertionError("boss lost "+age);
  if(age%40==0){
   int i=0;
   for(var p:team){
    if(p.m_284548_()!=l||!p.m_6084_())throw new AssertionError("member lost");
    int slot=(age/40)%4;
    Pact.set(p,"mana",200);
    PactJobCombat.cast(p,slot,false,slot+1);
    int balance=Pact.n(p,"mana");
    if(balance<200){
     paid.add(Isekai.id(p));casts++;
     PactJobCombat.cast(p,slot,false,slot+1);
     if(Pact.n(p,"mana")!=balance)throw new AssertionError("duplicate skill debit");
    }
   }
  }
  if(age>1200&&age%100==0&&life.phase<life.phases)life.take(life.max/20);
  if(age%200==0)System.out.println("OBS ARENA ticks="+age+" phase="+life.phase+"/"+life.phases+" turn="+life.turn+" playersPaid="+paid.size()+" casts="+casts+" party="+r.party.size());
  if(age==9710&&paid.size()==team.size()&&casts>=team.size()*3&&life.phase==life.phases&&life.turn>0&&team.size()==r.party.size())System.out.println("OBS COMBAT PASS");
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
  if(((List<?>)players.get(s.m_6846_())).size()!=Integer.getInteger("check.players",2)){n=0;return;}
  if(r!=null||java.nio.file.Files.exists(java.nio.file.Path.of("start-qa")))encounter(s,new ArrayList<>((List<net.minecraft.server.level.ServerPlayer>)players.get(s.m_6846_())));
  if(n>=100){cpu[n-100]=bean.getCurrentThreadCpuTime()-cpuStart;elapsed[n-100]=System.nanoTime()-wallStart;}
  if(rolling==null)for(var f:MinecraftServer.class.getDeclaredFields()){
   if(f.getType()!=long[].class)continue;f.setAccessible(true);long[] v=(long[])f.get(s);
   if(v!=null&&v.length==100)rolling=v;
  }
  if(++n==100){gc=pauses();start=System.nanoTime();}
  if(n>100&&n%100==0&&rolling!=null)System.arraycopy(rolling,0,window,n-200,100);
  if(n==1300){
   long now=System.nanoTime();Arrays.sort(window);Arrays.sort(cpu);Arrays.sort(elapsed);System.out.println("OBS CPU95="+cpu[1139]/1e6+" wall95="+elapsed[1139]/1e6);
   var rt=Runtime.getRuntime();
   System.out.println("OBS TPS="+1200e9/(now-start)+" p95="+window[1139]/1e6+" p99="+window[1187]/1e6+" gc="+(pauses()-gc)+" heap="+(rt.totalMemory()-rt.freeMemory())/1048576);
   n=100;start=now;gc=pauses();
  }
 }
}
