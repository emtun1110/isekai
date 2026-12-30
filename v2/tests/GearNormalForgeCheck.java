package vn.isekai;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public class GearNormalForgeCheck{
 static void ck(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void fly(net.minecraft.server.level.ServerPlayer p){for(int i=0;i<20&&PactStaffMagic.flying(p);i++)PactStaffMagic.advance(p);ck(!PactStaffMagic.flying(p),"bounded flight ends");}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var prior=Star.srv;var w=server.m_129783_();
  var wire=new GearFreeCastForgeCheck.Wire();var p=GearFreeCastForgeCheck.player(server,wire,"NormalLaunchProbe");
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  Star.srv=server;w.m_6907_().add(p);
  int tested=0;
  try{
   for(int f:new int[]{8,9,19,34,40,41})for(int g:f==19?new int[]{1}:new int[]{1,6,12}){
    var item=f==19?new ItemStack(Economy.item("irons_spellbooks:ice_staff")):GearFreeCastForgeCheck.weapon(f,g);
    ck(PactGearAffixes.family(item)==f&&PactGearAffixes.grade(item)==g,"real family/rank");
    Pact.set(p,"mana",100);StaffMagicForgeCheck.mana(p,100);PactGearAffixes.ensure(item);p.m_8061_(EquipmentSlot.MAINHAND,item);p.m_7678_(x,y,z,0,5f);
    var mob=GearFreeCastForgeCheck.target(w,x,y,z+8);var ally=GearFreeCastForgeCheck.target(w,x+.8,y,z+7);ally.m_19880_().add("ally6");
    var other=GearFreeCastForgeCheck.target(w,x-.8,y,z+6);other.m_19880_().add("ik_room_900");
    try{
     long deadline=System.currentTimeMillis()+15000;item.m_41784_().m_128356_(PactGearCooldown.ITEM_READY,deadline);
     PactGearVisualFx.last.remove(p);PactGearCombat.NORMAL_READY.remove(p);wire.casts.clear();
     float before=mob.m_21223_(),a=ally.m_21223_(),b=other.m_21223_();
     var aim=PactGearCombat.normalAim(p,f,g);
     ck(aim.targets().contains(mob),"actual target at 8 blocks "+f+"/"+g+" eye="+p.m_146892_()+" look="+p.m_20154_()+" box="+mob.m_20191_()+" end="+aim.end()+" hostile="+PactGearAffixes.hostile(p,mob)+" los="+p.m_142582_(mob)+" ray="+PactGearCombat.rayHit(p.m_146892_(),p.m_20154_(),mob.m_20191_().m_82400_(.16),PactGearCatalog.normalRange(f,g))+" targets="+aim.targets().size());
     ck(PactGearCombat.normalPress(p),"normal ranged launched while G still cooling "+f+"/"+g);if(PactStaffSpell.available(f,g)){ck(mob.m_21223_()==before,"flight not hit at launch");fly(p);}ck(mob.m_21223_()<before,"normal ranged hit while G cooling");
     int nativeCost=PactStaffSpell.available(f,g)?PactStaffSpell.primary(f).mana():0;ck(PactCharacterMana.current(p)==100-nativeCost&&Pact.n(p,"mana")==100,"normal attack uses only character Mana when magical");
     ck(item.m_41784_().m_128454_(PactGearCooldown.ITEM_READY)==deadline&&(PactGearCombat.ready(p)>0)==PactGearCatalog.hasG(f,g),"normal attack independent of G countdown");
     ck(wire.casts.size()==1&&wire.casts.get(0).kind()==PactGearFxPlan.NORMAL_LAUNCH,"actual normal launch visual wire");
     ck(a==ally.m_21223_()&&b==other.m_21223_(),"no friendly or room damage");
     float after=mob.m_21223_();ck(!PactGearCombat.normalPress(p)&&after==mob.m_21223_(),"rate gate prevents immediate repeat");
     var attack=new AttackEntityEvent(p,mob);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(attack);ck(attack.isCanceled(),"ordinary melee cannot bypass launcher cooldown");
     // On a miss / solid wall the spell still displays a clipped visual, with no damage behind it.
     PactGearCombat.NORMAL_READY.remove(p);PactGearVisualFx.last.remove(p);wire.casts.clear();
     var block=new BlockPos((int)Math.floor(x),(int)Math.floor(y+1.6),(int)Math.floor(z+3));var old=w.m_8055_(block);
     try{
      w.m_7731_(block,Island.block("stone"),3);ck(PactGearCombat.normalAim(p,f,g).targets().isEmpty(),"wall blocks launch");
      ck(PactGearCombat.normalPress(p),"wall miss launched");if(PactStaffSpell.available(f,g))fly(p);
      ck(after==mob.m_21223_()&&wire.casts.size()==1,"wall miss visual, no damage");
      ck(PactCharacterMana.current(p)==100-2*nativeCost&&Pact.n(p,"mana")==100,"intentional miss pays only native character Mana");
      ck(wire.casts.get(0).dz()<=3.5,"ray clipped to actual wall");
     }finally{w.m_7731_(block,old,3);}
     tested++;
    }finally{mob.m_146870_();ally.m_146870_();other.m_146870_();PactGearAffixes.COMBOS.remove(p);}
   }
   var blade=GearFreeCastForgeCheck.weapon(1,12);p.m_8061_(EquipmentSlot.MAINHAND,blade);
   PactGearVisualFx.last.remove(p);wire.casts.clear();long deadline=blade.m_41784_().m_128454_(PactGearCooldown.ITEM_READY);
   ck(PactGearCombat.normalPress(p)&&wire.casts.size()==1&&wire.casts.get(0).kind()==PactGearFxPlan.NORMAL_SWING,"air melee produces actual packet");
   ck(blade.m_41784_().m_128454_(PactGearCooldown.ITEM_READY)==deadline,"air swing no G reset");
   PactGearCombat.normalPress(p);ck(wire.casts.size()==1,"duplicate ordinary FX throttled");
   System.out.println("GEAR NORMAL LAUNCH FORGE PASS "+tested+" ACTUAL RANGED PROFILES G INDEPENDENT WALL NO FRIENDLY DAMAGE AIR SWING");
  }catch(Throwable t){System.out.println("GEAR NORMAL LAUNCH FORGE FAIL");t.printStackTrace();}finally{w.m_6907_().remove(p);PactGearCombat.NORMAL_READY.remove(p);PactGearVisualFx.last.remove(p);Star.srv=prior;}
 }
}
