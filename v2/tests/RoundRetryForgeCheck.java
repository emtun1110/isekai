package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class RoundRetryForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var s=e.getServer();var l=Isekai.tower(s);
   var p=new ServerPlayer(s,l,new GameProfile(UUID.randomUUID(),"RoundRetry")) {
    @Override public void m_213846_(net.minecraft.network.chat.Component message){}
   };
   var id=Isekai.id(p);
   var r=new Isekai.Room(79,new Stage(BigInteger.valueOf(1000),false,false),false);
   r.party.add(id);r.phase=r.plan.waves;r.seconds=80;
   var run=new PactAscent.Run();run.hits.add(id);PactAscent.runs.put(r,run);
   var t=PactCheckpoint.write(p,id,r);
   t.m_128405_("round",r.plan.waves-1);t.m_128405_("phase",5);
   t.m_128356_("bossHP",100);t.m_128356_("bossMax",1000);
   t.m_128405_("minute",PactCheckpoint.minute());
   check(PactEncounter.saved(p,r)==1,"old boss phase restored");
   check(PactAscent.saved(p,r)==r.plan.waves-1,"completed round lost");
   check(PactCheckpoint.anchor(501,1,15,false),"completed round 1 not saved");
   r.chief=new Zombie(l);
   var life=new Titan.Life(r.plan,1);Titan.alive.put(r.chief,life);
   check(life.phase==1&&life.hp==life.max,"fresh life invalid");
   PactEncounter.restore(r);
   check(life.phase==1&&life.hp==life.max,"new attempt not at full HP");
   // Continuous live run (e.g. someone disconnected) must not be reset by bookkeeping.
   life.hp-=123;long remaining=life.hp;life.phase=2;
   PactCheckpoint.clock(p,r,true);PactEncounter.track(r,List.of(p));
   check(life.phase==2&&life.hp==remaining,"live run reset");
   check(PactEncounter.saved(p,r)==1,"durable partial boss restored");
   PactCheckpoint.clear(p,id,r);Titan.alive.remove(r.chief);PactAscent.runs.remove(r);
   var r1=new Isekai.Room(79,new Stage(BigInteger.valueOf(36),false,false),false);
   var r2=new Isekai.Room(80,r1.plan,false);
   r1.phase=r2.phase=2;PactAscent.roll(r1);PactAscent.roll(r2);
   check(r1.spire.elite==r2.spire.elite&&r1.spire.elite>0,"rerolled elite");
   var wide=new Isekai.Room(81,new Stage(BigInteger.valueOf(2500),false,false),false);
   var layout=new TowerLayout(7L,2500,5,8,true,false,true);
   PactTerrain.plans.put(wide,layout);
   for(int x:new int[]{layout.lo+1,layout.hi-1})for(int z:new int[]{layout.lo+1,layout.hi-1}){
    p.m_7678_(wide.x+.5+x,80,.5+z,0,0);
    check(p.m_20275_(wide.x+.5,80,.5)>625,"test corner must exceed old radius");
    check(PactTerrain.distanceGate(p,wide.x+.5,80,.5,wide)==0,"valid corner ejected");
   }
   p.m_7678_(wide.x+80,80,.5,0,0);
   check(PactTerrain.distanceGate(p,wide.x+.5,80,.5,wide)>625,"outside room not rejected");
   var farBoss=new Zombie(l);
   double beforeRange=farBoss.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_);
   var focus=new PactBossFocus();focus.chaseRange(wide,farBoss);
   double afterRange=farBoss.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_);
   check(afterRange>=140&&afterRange>=beforeRange,"boss pursuit range too small");
   focus.chaseRange(wide,farBoss);
   check(farBoss.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22277_)==afterRange,"range doubled");
   check(PactBossFocus.impulseWeight(0)==0&&Math.abs(PactBossFocus.impulseWeight(6))<1e-9&&PactBossFocus.impulseWeight(3)==1,
      "motion envelope");
   for(int mode=0;mode<PactPantheon.SAFE.length;mode++){
    final int m=mode;
    var marks=PactSignals.geometry(wide,0,0,(x,z)->PactPantheon.safe(m,x,z));
    check(!marks.isEmpty()&&marks.size()<=36,"particle budget "+m);
    for(var mark:marks)check(mark.safe()==PactPantheon.safe(m,mark.x(),mark.z()),"warning mismatch "+m);
   }
   for(int type=0;type<4;type++)for(int move=0;move<(type==0?10:type==3?12:14);move++){
    var fx=new PactBossFxPlan.Scene(1,2500,3,5,type,move,0,wide.x,layout.lo,layout.hi,2,-3,0,0,60,0xe0aaff,false);
    for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
     boolean expected=switch(type){
      case 0->Arena.danger(move,x,z,2,-3);
      case 1->!PactPantheon.safe(move,x,z);
      case 2->TowerProfiles.danger(new TowerProfiles.Profile("",TowerProfiles.Move.values()[move],TowerProfiles.Hit.STRIKE,0),x,z,2,-3,5,3);
      default->!Myth.safe(move,x,z,2,-3);
     };
     check(PactBossFxPlan.danger(fx,x,z)==expected,"runtime telegraph mismatch "+type+"/"+move);
    }
   }
   System.out.println("BOSS VISUAL PREDICATE FORGE PASS");
   PactTerrain.plans.remove(wide);
   System.out.println("ROUND RETRY FORGE PASS");
  }catch(Throwable t){System.out.println("ROUND RETRY FORGE FAIL");t.printStackTrace();}
 }
}
