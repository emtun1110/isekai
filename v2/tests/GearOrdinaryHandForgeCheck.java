package vn.isekai;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class GearOrdinaryHandForgeCheck {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var s=e.getServer();var previous=Star.srv;var w=s.m_129783_();
  var wire=new GearFreeCastForgeCheck.Wire();var p=GearFreeCastForgeCheck.player(s,wire,"OrdinaryHand0328");
  Star.srv=s;w.m_6907_().add(p);
  try{
   var main=GearFreeCastForgeCheck.weapon(1,12);var other=GearFreeCastForgeCheck.weapon(2,6);
   p.m_8061_(EquipmentSlot.MAINHAND,main);p.m_8061_(EquipmentSlot.OFFHAND,other);
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(!PactGearCombat.normalPress(p,true,1,12)&&wire.casts.isEmpty(),"mismatched actual offhand not applied");
   ck(!PactGearCombat.normalPress(p,false,1,11)&&wire.casts.isEmpty(),"stale grade not applied");
   ck(PactGearCombat.normalPress(p,true,2,6)&&wire.casts.size()==1,"offhand accepted");
   var cue=wire.casts.get(0);ck(cue.kind()==PactGearFxPlan.NORMAL_SWING&&cue.family()==2&&cue.grade()==6,"offhand exact family/grade");
   PactGearCombat.normalPress(p,false,1,12);ck(wire.casts.size()==1,"shared cosmetic rate limit");
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(PactGearCombat.normalPress(p,false,1,12)&&wire.casts.size()==1&&wire.casts.get(0).family()==1,"mainhand accepted");
   p.m_8061_(EquipmentSlot.OFFHAND,GearFreeCastForgeCheck.weapon(8,12));
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(!PactGearCombat.normalPress(p,true,8,12)&&wire.casts.isEmpty(),"no offhand custom launch");
   System.out.println("GEAR ORDINARY HAND FORGE PASS stale request dual wield correct family grade rate gate no offhand launch");
  }catch(Throwable t){System.out.println("GEAR ORDINARY HAND FORGE FAIL");t.printStackTrace();}finally{w.m_6907_().remove(p);PactGearVisualFx.last.remove(p);PactGearCombat.NORMAL_READY.remove(p);Star.srv=previous;}
 }
}
