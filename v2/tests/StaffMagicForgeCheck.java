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
 static void mana(net.minecraft.server.level.ServerPlayer p,int value){io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).setMana(value);}
 static void fly(net.minecraft.server.level.ServerPlayer p){for(int i=0;i<20&&PactStaffMagic.flying(p);i++)PactStaffMagic.advance(p);ck(!PactStaffMagic.flying(p),"bounded flight ends");}
 static void finish(net.minecraft.server.level.ServerPlayer p){
  var c=PactStaffMagic.PENDING.get(p);ck(c!=null,"pending actual cast");
  PactStaffMagic.PENDING.put(p,new PactStaffMagic.Pending(c.item(),c.f(),c.g(),0,c.ultimate(),c.point(),c.level(),c.room(),c.phase(),c.hp()));PactGearCombat.tick(p);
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
     p.m_8061_(EquipmentSlot.OFFHAND,item);mana(p,100);Pact.set(p,"mana",100);
     ck(!PactStaffMagic.cast(p,f,grade),"offhand rejected");p.m_8061_(EquipmentSlot.OFFHAND,net.minecraft.world.item.ItemStack.f_41583_);
     p.m_8061_(EquipmentSlot.MAINHAND,item);
     ck(net.bettercombat.logic.WeaponRegistry.getAttributes(item)==null,"Better Combat no sword ownership for staff");
     ck(!PactStaffMagic.cast(p,f,grade+1)&&!PactStaffMagic.cast(p,1,5),"forged item identity rejected");
     mana(p,0);Pact.set(p,"mana",100);ck(!PactStaffMagic.cast(p,f,grade)&&wire.casts.isEmpty(),"insufficient mana blocks secondary");
     var mob=GearFreeCastForgeCheck.target(w,x,y,z+2.5);try{
      var melee=new AttackEntityEvent(p,mob);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(melee);
      ck(melee.isCanceled(),"native attack with staff cancelled");
      var use=new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(use);
      ck(use.isCanceled(),"native use with staff cancelled");
      float hp=mob.m_21223_();ck(!PactGearCombat.normalPress(p),"primary needs mana");mana(p,100);Pact.set(p,"mana",0);ck(PactGearCombat.normalPress(p)&&PactCharacterMana.current(p)==100-PactStaffSpell.primary(f).mana()&&Pact.n(p,"mana")==0,"primary uses native Mana even with empty profession MP");
      ck(mob.m_21223_()==hp&&PactStaffMagic.flying(p),"no damage at launch");fly(p);ck(mob.m_21223_()<hp&&wire.casts.stream().anyMatch(c->c.kind()==PactGearFxPlan.NORMAL_LAUNCH),"primary deals and emits actual packet");
      hp=mob.m_21223_();wire.casts.clear();mob.f_19802_=0;mana(p,100);Pact.set(p,"mana",100);
      long gReady=PactGearCombat.ready(p);
      ck(!PactStaffMagic.cast(p,f,grade)&&PactCharacterMana.current(p)==100&&Pact.n(p,"mana")==100&&wire.casts.isEmpty(),"LMB recovery blocks immediate RMB");
      PactGearCombat.NORMAL_READY.put(p,System.nanoTime()-1);
      ck(PactStaffMagic.cast(p,f,grade),"secondary accepted");
      ck(PactStaffMagic.pending(p)&&PactCharacterMana.current(p)==100&&Pact.n(p,"mana")==100&&mob.m_21223_()==hp,"pending without premature damage or debit");
      ck(!PactGearCombat.normalPress(p),"pending blocks primary");finish(p);ck(mob.m_21223_()==hp&&PactStaffMagic.flying(p),"charged release launches rather than instant damage");fly(p);
      ck(mob.m_21223_()<hp&&PactCharacterMana.current(p)==100-profile.mana()&&Pact.n(p,"mana")==100,"secondary costs mana and damages actual target");
      ck(wire.casts.stream().filter(cue->cue.kind()==PactGearFxPlan.STAFF_SECONDARY).count()==1,"distinct bounded cue");
      ck(PactGearCombat.ready(p)==gReady,"G independent");
      int energy=PactCharacterMana.current(p);
      ck(!PactGearCombat.normalPress(p),"RMB recovery blocks immediate LMB");
      var swapped=staff(f==8?9:8,5);p.m_8061_(EquipmentSlot.MAINHAND,swapped);
      ck(!PactGearCombat.normalPress(p)&&!PactStaffMagic.cast(p,f==8?9:8,5),"slot swap cannot bypass either cooldown");
      p.m_8061_(EquipmentSlot.MAINHAND,item);
      ck(!PactStaffMagic.cast(p,f,grade)&&PactCharacterMana.current(p)==energy&&Pact.n(p,"mana")==100&&wire.casts.stream().filter(cue->cue.kind()==PactGearFxPlan.STAFF_SECONDARY).count()==1,"repeat blocked by server timer");
      // Real primary flight cancelled before contact if physical held item changes.
      PactGearCombat.NORMAL_READY.remove(p);mana(p,100);Pact.set(p,"mana",100);float after=mob.m_21223_();
      ck(PactGearCombat.normalPress(p)&&PactStaffMagic.flying(p),"primary flight before swap");
      p.m_8061_(EquipmentSlot.MAINHAND,swapped);PactStaffMagic.advance(p);
      ck(!PactStaffMagic.flying(p)&&mob.m_21223_()==after&&PactCharacterMana.current(p)==100-PactStaffSpell.primary(f).mana()&&Pact.n(p,"mana")==100,"cancel flight no damage or Mana refund");
      p.m_8061_(EquipmentSlot.MAINHAND,item);
     }finally{mob.m_146870_();}
     if(grade>=5){
      mana(p,0);Pact.set(p,"mana",0);ck(!PactGearCombat.cast(p),"legacy G bypass rejected");
      PactGearCombat.NORMAL_READY.remove(p);
      // Ray meets the top face of a real raised fixture 2–3 blocks ahead.
      p.m_7678_(x,y,z,0,30f);
      var floor=new net.minecraft.core.BlockPos((int)Math.floor(x),(int)Math.floor(y)-1,(int)Math.floor(z+3));
      var oldFloor=w.m_8055_(floor);try{
       w.m_7731_(floor,Island.block("stone"),3);
       ck(!PactStaffMagic.ultimate(p,f,grade,x+100,y,z),"stale target rejected");
       ck(PactStaffMagic.ultimate(p,f,grade),"valid ground target starts G");
       ck(Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0&&PactGearCombat.ready(p)==0,"G accepts zero energy before impact");
       ck(!PactStaffMagic.ultimate(p,f,grade),"duplicate prevented");
       // Swapping before impact cancels and does not charge for an uncast ultimate.
       var held=p.m_21205_();p.m_8061_(EquipmentSlot.MAINHAND,GearFreeCastForgeCheck.weapon(1,5));PactGearCombat.tick(p);
       ck(!PactStaffMagic.pending(p)&&PactCharacterMana.current(p)==0&&Pact.n(p,"mana")==0,"swapping cancels pending G");
       p.m_8061_(EquipmentSlot.MAINHAND,held);ck(PactStaffMagic.ultimate(p,f,grade),"valid recast");
       var center=GearFreeCastForgeCheck.target(w,x,y,z+2.9);var friend=GearFreeCastForgeCheck.target(w,x+.8,y,z+2.9);friend.m_19880_().add("ally6");
       try{float hp=center.m_21223_(),ally=friend.m_21223_();finish(p);
        ck(Pact.n(p,"mana")==0&&PactCharacterMana.current(p)==0&&PactGearCombat.ready(p)>0,"G is completely free and starts its own cooldown");
        ck(center.m_21223_()<hp&&friend.m_21223_()==ally,"G damages center and never damages ally");
        ck(PactGearCombat.ready(p)>=(PactStaffSpell.ultimate(f).cooldown()-2)*1000L&&PactGearCombat.ready(p)<=PactStaffSpell.ultimate(f).cooldown()*1000L,"G actual element-specific item timer");
       }finally{center.m_146870_();friend.m_146870_();}
      }finally{w.m_7731_(floor,oldFloor,3);}
     }
     var sword=GearFreeCastForgeCheck.weapon(1,5);ck(net.bettercombat.logic.WeaponRegistry.getAttributes(sword)!=null,"sword keeps Better Combat identity");p.m_8061_(EquipmentSlot.MAINHAND,sword);ck(!PactStaffMagic.cast(p,1,5),"other weapons unaffected");
    }finally{w.m_6907_().remove(p);}
    // Fresh player, empty location: an intentional miss pays mana and emits
    // one scene but cannot produce a fake mob or target.
    var mw=new GearFreeCastForgeCheck.Wire();var miss=GearFreeCastForgeCheck.player(server,mw,"StaffMiss"+f);
    w.m_6907_().add(miss);try{
     miss.m_7678_(x,y,z,180,0);miss.m_8061_(EquipmentSlot.MAINHAND,staff(f,grade));mana(miss,100);Pact.set(miss,"mana",0);
     int n=GearFreeCastForgeCheck.projectedEntities(miss);
     ck(PactStaffMagic.cast(miss,f,grade)&&PactCharacterMana.current(miss)==100&&Pact.n(miss,"mana")==0,"valid empty cast pending"); finish(miss);fly(miss);
     ck(PactCharacterMana.current(miss)==100-PactStaffSpell.profile(f).mana()&&Pact.n(miss,"mana")==0&&mw.casts.size()==1,"valid empty cast charges exactly once");
     ck(GearFreeCastForgeCheck.projectedEntities(miss)==n,"no invented projectile");
    }finally{w.m_6907_().remove(miss);}
    checks++;
   }
   System.out.println("STAFF MAGIC FORGE PASS "+checks+" reachable staff families, native rejection, hit/miss, cost, duplicate, offhand, identity, G independence");
  }catch(Throwable t){System.out.println("STAFF MAGIC FORGE FAIL");t.printStackTrace();}
  finally{Star.srv=old;}
 }
}
