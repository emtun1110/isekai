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
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
  p.m_7678_(x,309,z,0,0);
  try{
   var main=GearFreeCastForgeCheck.weapon(1,12);var other=GearFreeCastForgeCheck.weapon(3,6);
   var mainAttr=net.bettercombat.logic.WeaponRegistry.getAttributes(main);var offAttr=net.bettercombat.logic.WeaponRegistry.getAttributes(other);
   ck(mainAttr!=null&&!mainAttr.isTwoHanded()&&offAttr!=null&&!offAttr.isTwoHanded(),"actual BetterCombat dual-wield legal pair");
   p.m_8061_(EquipmentSlot.MAINHAND,main);p.m_8061_(EquipmentSlot.OFFHAND,other);
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(!PactGearCombat.normalPress(p,true,1,12)&&wire.casts.isEmpty(),"mismatched actual offhand not applied");
   ck(!PactGearCombat.normalPress(p,false,1,11)&&wire.casts.isEmpty(),"stale grade not applied");
   ck(PactJobCombat.canCast(p),"legal survival player");
   ck(!p.m_5833_()&&!PactGearCombat.busy(p)&&!p.m_6117_(),"not blocked by unrelated state");
   ck(PactGearAffixes.family(p.m_21206_())==3&&PactGearAffixes.grade(p.m_21206_())==6,"offhand equipment identity");
   ck(PactGearCombat.normalPress(p,true,3,6),"offhand request accepted");
   ck(wire.casts.size()==1,"actual offhand payload delivered, got "+wire.casts.size());
   var cue=wire.casts.get(0);ck(cue.kind()==PactGearFxPlan.NORMAL_SWING&&cue.family()==3&&cue.grade()==6,"offhand exact family/grade");
   PactGearCombat.normalPress(p,false,1,12);ck(wire.casts.size()==1,"shared cosmetic rate limit");
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(PactGearCombat.normalPress(p,false,1,12)&&wire.casts.size()==1&&wire.casts.get(0).family()==1,"mainhand accepted");
   var katana=GearFreeCastForgeCheck.weapon(2,6);
   ck(net.bettercombat.logic.WeaponRegistry.getAttributes(katana).isTwoHanded(),"actual BetterCombat two-handed katana");
   p.m_8061_(EquipmentSlot.OFFHAND,katana);
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(p.m_21206_().m_41619_()&&p.m_150109_().f_35976_.get(0)==katana,"BetterCombat hides unavailable offhand without removing item");
   ck(!PactGearCombat.normalPress(p,true,2,6)&&wire.casts.isEmpty(),"two-handed offhand cannot emit cue");
   p.m_8061_(EquipmentSlot.MAINHAND,katana);p.m_8061_(EquipmentSlot.OFFHAND,other);
   ck(p.m_21206_().m_41619_()&&p.m_150109_().f_35976_.get(0)==other,"two-handed mainhand hides offhand");
   ck(!PactGearCombat.normalPress(p,true,3,6)&&wire.casts.isEmpty(),"offhand unavailable under two-handed mainhand");
   p.m_8061_(EquipmentSlot.MAINHAND,main);
   p.m_8061_(EquipmentSlot.OFFHAND,GearFreeCastForgeCheck.weapon(8,12));
   PactGearVisualFx.last.remove(p);wire.casts.clear();
   ck(!PactGearCombat.normalPress(p,true,8,12)&&wire.casts.isEmpty(),"no offhand custom launch");
   System.out.println("GEAR ORDINARY HAND FORGE PASS legal one-hand dual wield exact family grade rate gate two-handed hidden offhand no offhand launch");
  }catch(Throwable t){System.out.println("GEAR ORDINARY HAND FORGE FAIL");t.printStackTrace();}finally{w.m_6907_().remove(p);PactGearVisualFx.last.remove(p);PactGearCombat.NORMAL_READY.remove(p);Star.srv=previous;}
 }
}
