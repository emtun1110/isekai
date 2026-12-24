package vn.isekai;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
@Mod.EventBusSubscriber(modid="isekai")
public class TreasureDropsForgeCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var s=e.getServer();var l=s.m_129783_();var p=TreasureTowerForgeCheck.player(s,l,"MobChest");
   check(PactWildEvents.eligible(p),"real combat fixture");
   var artificial=new Zombie(l);artificial.m_7678_(p.m_20185_(),p.m_20186_(),p.m_20189_(),0,0);
   var bad=new MobSpawnEvent.FinalizeSpawn(artificial,l,0,0,0,null,MobSpawnType.SPAWNER,null,null,null);
   TreasureDrops.spawn(bad);check(!artificial.getPersistentData().m_128471_(TreasureDrops.NATURAL),"spawner excluded");
   TreasureDrops.death(new LivingDeathEvent(artificial,p.m_269291_().m_269075_(p)));
   check(PactTreasure.live(p).size()==0,"artificial no reward");
   int rolls=1000;
   for(int i=0;i<rolls;i++){
    var mob=new Zombie(l);mob.m_7678_(p.m_20185_(),p.m_20186_(),p.m_20189_(),0,0);
    TreasureDrops.spawn(new MobSpawnEvent.FinalizeSpawn(mob,l,0,0,0,null,MobSpawnType.NATURAL,null,null,null));
    check(mob.getPersistentData().m_128471_(TreasureDrops.NATURAL),"natural marker");
    var death=new LivingDeathEvent(mob,p.m_269291_().m_269075_(p));
    TreasureDrops.death(death);check(mob.getPersistentData().m_128471_(TreasureDrops.ROLLED),"one roll per natural kill distance="+p.m_20280_(mob)+" source="+death.getSource().m_7639_()+" eligible="+PactWildEvents.eligible(p));
    int before=PactTreasure.live(p).size();TreasureDrops.death(death);check(PactTreasure.live(p).size()==before,"duplicate death no repeat");
   }
   int seen=PactTreasure.live(p).size();check(seen>=10&&seen<=60,"1000 eligible natural rolls observed "+seen);
   var boss=new Zombie(l);boss.m_7678_(p.m_20185_(),p.m_20186_(),p.m_20189_(),0,0);boss.getPersistentData().m_128405_(PactWild.STAR,2);boss.m_19880_().add(PactWildEvents.BOSS);
   var kill=new LivingDeathEvent(boss,p.m_269291_().m_269075_(p));TreasureDrops.death(kill);TreasureDrops.death(kill);
   check(PactTreasure.live(p).size()==seen+1,"earned event boss once");
   System.out.println("TREASURE DROPS FORGE PASS actual "+seen+"/1000 eligible kills; spawner rejected; event boss once");
  }catch(Throwable t){System.out.println("TREASURE DROPS FORGE FAIL");t.printStackTrace();}
 }
}
