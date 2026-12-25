package vn.isekai;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class GearSkillDistinctForgeCheck {
 static void check(boolean yes,String msg){if(!yes)throw new AssertionError(msg);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var old=Star.srv;Star.srv=server;
  var wire=new GearFreeCastForgeCheck.Wire();var p=GearFreeCastForgeCheck.player(server,wire,"SkillDistinctProbe");
  var w=server.m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  try {
   p.m_7678_(x,y,z,0,0);
   var near=GearFreeCastForgeCheck.target(w,x,y,z+2.5);
   var weak=GearFreeCastForgeCheck.target(w,x,y,z+3.6);weak.m_21153_(1000);
   try{
    check(PactGearCombat.targets(p,38,5).get(0)==weak,"eclipse prioritizes low-health target");
    check(PactGearCombat.targets(p,1,5).get(0)==near,"dawn prioritizes near target");
    var ring=GearFreeCastForgeCheck.weapon(8,5);p.m_8061_(EquipmentSlot.MAINHAND,ring);
    check(PactGearCombat.cast(p),"actual frost G");
    check(near.m_21023_(net.minecraft.world.effect.MobEffects.f_19597_),"frost applies slowness");
    var weakness=net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","weakness"));
    check(!near.m_21023_(weakness),"frost is not sai weakness");
    var sai=GearFreeCastForgeCheck.weapon(33,5);p.m_8061_(EquipmentSlot.MAINHAND,sai);near.f_19802_=0;weak.f_19802_=0;
    check(PactGearCombat.cast(p),"actual sai G independently ready");
    check(near.m_21023_(weakness),"sai applies actual weakness");
    check(PactGearCombat.ready(p)>0,"sai own cooldown");
    p.m_8061_(EquipmentSlot.MAINHAND,ring);check(PactGearCombat.ready(p)>0,"frost still cooling");
   }finally{near.m_146870_();weak.m_146870_();}
   System.out.println("GEAR SKILL DISTINCT FORGE PASS");
  }catch(Throwable t){System.out.println("GEAR SKILL DISTINCT FORGE FAIL");t.printStackTrace();}
  finally{Star.srv=old;}
 }
}
