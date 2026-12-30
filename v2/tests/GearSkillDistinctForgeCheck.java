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
   w.m_6907_().add(p);p.m_7678_(x,y,z,0,0);
   var near=GearFreeCastForgeCheck.target(w,x,y,z+2.5);
   var weak=GearFreeCastForgeCheck.target(w,x,y,z+3.6);weak.m_21153_(1000);
   try{
    check(PactGearCombat.targets(p,38,5).get(0)==weak,"eclipse prioritizes low-health target");
    check(PactGearCombat.targets(p,1,5).get(0)==near,"dawn prioritizes near target");
    var ring=GearFreeCastForgeCheck.weapon(8,5);p.m_8061_(EquipmentSlot.MAINHAND,ring);
    // The approved staff G is an element-specific ground-targeted charge,
    // free even with both energy pools empty. Use real ground and native collision.
    var floor=new net.minecraft.core.BlockPos((int)Math.floor(x),(int)Math.floor(y)-1,(int)Math.floor(z+3));
    var oldFloor=w.m_8055_(floor);
    float frostBefore=near.m_21223_();
    try{
     w.m_7731_(floor,Island.block("stone"),3);p.m_7678_(x,y,z,0,30f);
     Pact.set(p,"mana",0);StaffMagicForgeCheck.mana(p,0);check(!PactGearCombat.cast(p),"frost legacy direct G guard");
     check(PactStaffMagic.ultimate(p,8,5),"actual frost G charge starts");
     var queued=PactStaffMagic.PENDING.get(p);
     check(queued!=null&&queued.ultimate()&&queued.until()-PactGearAffixes.ticks(p)==PactStaffSpell.ultimate(8).cast(),"actual frost cast deadline");
     check(Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0&&near.m_21223_()==frostBefore&&PactGearCombat.ready(p)==0,"no early debit, damage or cooldown");
     PactGearCombat.tick(p);
     check(PactStaffMagic.pending(p)&&near.m_21223_()==frostBefore,"no early release before frost cast deadline");
     // ServerStartedEvent is synchronous; advance only this fixture deadline,
     // never the global clock or production state, then invoke the real tick.
     PactStaffMagic.PENDING.put(p,new PactStaffMagic.Pending(queued.item(),queued.f(),queued.g(),0L,queued.ultimate(),queued.point(),queued.level(),queued.room(),queued.phase(),queued.hp()));
     PactGearCombat.tick(p);
     check(!PactStaffMagic.pending(p)&&Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0&&near.m_21223_()<frostBefore&&PactGearCombat.ready(p)>=(PactStaffSpell.ultimate(8).cooldown()-2)*1000L,"frost G landed free and starts its own cooldown");
    }finally{w.m_7731_(floor,oldFloor,3);p.m_7678_(x,y,z,0,0);}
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
  finally{w.m_6907_().remove(p);Star.srv=old;}
 }
}
