package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual server target ordering, using the existing isolated Forge fixture. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearIdentity0331ForgeCheck {
 static void ck(boolean b,String s){if(!b)throw new AssertionError(s);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();ServerLevel w=server.m_129783_();var wire=new GearFreeCastForgeCheck.Wire();
  var p=GearFreeCastForgeCheck.player(server,wire,"GearIdentityProbe");
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=308;
  var old=Star.srv;var spawned=new ArrayList<Zombie>();
  try{
   Star.srv=server;p.m_7678_(x,y,z,0,0);w.m_6907_().add(p);
   for(double offset:new double[]{0,2,5,-3})spawned.add(GearFreeCastForgeCheck.target(w,x+offset,y,z+4));
   var center=spawned.get(0);var near=spawned.get(1);var far=spawned.get(2);var side=spawned.get(3);
   ck(PactGearCombat.targets(p,34,12).equals(List.of(center,near,far)),"chakram follows actual successive hostile mobs");
   ck(PactGearCombat.targets(p,36,12).equals(List.of(center,side,near)),"lightning forks widely from actual center");
   ck(PactGearCombat.targets(p,40,12).equals(List.of(center,near)),"fire stays in tight cluster");
   System.out.println("GEAR IDENTITY 0331 FORGE PASS");
  }finally{for(var m:spawned)m.m_146870_();w.m_6907_().remove(p);Star.srv=old;}
 }
}
