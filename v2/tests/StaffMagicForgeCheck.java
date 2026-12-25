package vn.isekai;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Real server spell damage, mana, gear identity and native rejection. */
@Mod.EventBusSubscriber(modid="isekai")
public final class StaffMagicForgeCheck {
 static void ck(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static net.minecraft.world.item.ItemStack staff(int family,int grade){
  if(family!=19)return GearFreeCastForgeCheck.weapon(family,grade);
  var item=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks:ice_staff")));
  ck(PactGearAffixes.family(item)==19&&PactGearAffixes.grade(item)==grade,"ordinary native staff category");
  return item;
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var w=server.m_129783_();var old=Star.srv;
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  try{
   Star.srv=server;int checks=0;
   for(int f:new int[]{8,9,19,40,41}){
    int grade=f==19?1:5;
    var wire=new GearFreeCastForgeCheck.Wire();var p=GearFreeCastForgeCheck.player(server,wire,"StaffProbe"+f);
    w.m_6907_().add(p);p.m_7678_(x,y,z,0,0);
    try{
     var item=staff(f,grade);var profile=PactStaffSpell.profile(f);
     p.m_8061_(EquipmentSlot.OFFHAND,item);Pact.set(p,"mana",100);
     ck(!PactStaffMagic.cast(p,f,grade),"offhand rejected");p.m_8061_(EquipmentSlot.OFFHAND,net.minecraft.world.item.ItemStack.f_41583_);
     p.m_8061_(EquipmentSlot.MAINHAND,item);
     ck(net.bettercombat.logic.WeaponRegistry.getAttributes(item)==null,"Better Combat no sword ownership for staff");
     ck(!PactStaffMagic.cast(p,f,grade+1)&&!PactStaffMagic.cast(p,1,5),"forged item identity rejected");
     Pact.set(p,"mana",0);ck(!PactStaffMagic.cast(p,f,grade)&&wire.casts.isEmpty(),"insufficient mana blocks secondary");
     var mob=GearFreeCastForgeCheck.target(w,x,y,z+2.5);try{
      var melee=new AttackEntityEvent(p,mob);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(melee);
      ck(melee.isCanceled(),"native attack with staff cancelled");
      var use=new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(use);
      ck(use.isCanceled(),"native use with staff cancelled");
      float hp=mob.m_21223_();ck(PactGearCombat.normalPress(p),"primary magic accepted");
      ck(mob.m_21223_()<hp&&wire.casts.stream().anyMatch(c->c.kind()==PactGearFxPlan.NORMAL_LAUNCH),"primary deals and emits actual packet");
      hp=mob.m_21223_();wire.casts.clear();mob.f_19802_=0;Pact.set(p,"mana",100);
      long gReady=PactGearCombat.ready(p);
      ck(!PactStaffMagic.cast(p,f,grade)&&Pact.n(p,"mana")==100&&wire.casts.isEmpty(),"LMB recovery blocks immediate RMB");
      PactGearCombat.NORMAL_READY.put(p,System.nanoTime()-1);
      ck(PactStaffMagic.cast(p,f,grade),"secondary accepted");
      ck(mob.m_21223_()<hp&&Pact.n(p,"mana")==100-profile.mana(),"secondary costs mana and damages actual target");
      ck(wire.casts.size()==1&&wire.casts.get(0).kind()==PactGearFxPlan.STAFF_SECONDARY,"distinct bounded cue");
      ck(PactGearCombat.ready(p)==gReady,"G independent");
      int mana=Pact.n(p,"mana");
      ck(!PactGearCombat.normalPress(p),"RMB recovery blocks immediate LMB");
      var swapped=staff(f==8?9:8,5);p.m_8061_(EquipmentSlot.MAINHAND,swapped);
      ck(!PactGearCombat.normalPress(p)&&!PactStaffMagic.cast(p,f==8?9:8,5),"slot swap cannot bypass either cooldown");
      p.m_8061_(EquipmentSlot.MAINHAND,item);
      ck(!PactStaffMagic.cast(p,f,grade)&&Pact.n(p,"mana")==mana&&wire.casts.size()==1,"repeat blocked by server timer");
     }finally{mob.m_146870_();}
     var sword=GearFreeCastForgeCheck.weapon(1,5);ck(net.bettercombat.logic.WeaponRegistry.getAttributes(sword)!=null,"sword keeps Better Combat identity");p.m_8061_(EquipmentSlot.MAINHAND,sword);ck(!PactStaffMagic.cast(p,1,5),"other weapons unaffected");
    }finally{w.m_6907_().remove(p);}
    // Fresh player, empty location: an intentional miss pays mana and emits
    // one scene but cannot produce a fake mob or target.
    var mw=new GearFreeCastForgeCheck.Wire();var miss=GearFreeCastForgeCheck.player(server,mw,"StaffMiss"+f);
    w.m_6907_().add(miss);try{
     miss.m_7678_(x,y,z,180,0);miss.m_8061_(EquipmentSlot.MAINHAND,staff(f,grade));Pact.set(miss,"mana",100);
     int n=GearFreeCastForgeCheck.projectedEntities(miss);
     ck(PactStaffMagic.cast(miss,f,grade)&&Pact.n(miss,"mana")==100-PactStaffSpell.profile(f).mana()&&mw.casts.size()==1,"valid empty cast charges exactly once");
     ck(GearFreeCastForgeCheck.projectedEntities(miss)==n,"no invented projectile");
    }finally{w.m_6907_().remove(miss);}
    checks++;
   }
   System.out.println("STAFF MAGIC FORGE PASS "+checks+" reachable staff families, native rejection, hit/miss, cost, duplicate, offhand, identity, G independence");
  }catch(Throwable t){System.out.println("STAFF MAGIC FORGE FAIL");t.printStackTrace();}
  finally{Star.srv=old;}
 }
}
