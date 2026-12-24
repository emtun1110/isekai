package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Actual compact FX wire only: no fake target/projectile, game stats or cooldown mutation. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearOrdinaryFxForgeCheck {
 static void ck(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static void clear(PactGearVisualFxFixture f){
  PactGearVisualFx.last.remove(f.p);
  for(var wire:List.of(f.own,f.near,f.far)) {wire.casts.clear();wire.impacts.clear();wire.particles.clear();}
 }
 private record PactGearVisualFxFixture(ServerPlayer p,ServerPlayer nearPlayer,ServerPlayer farPlayer,
  GearFreeCastForgeCheck.Wire own,GearFreeCastForgeCheck.Wire near,GearFreeCastForgeCheck.Wire far){}
 static void equip(PactGearVisualFxFixture f,int family,int grade){
  f.p.m_8061_(EquipmentSlot.MAINHAND,GearFreeCastForgeCheck.weapon(family,grade));clear(f);
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var w=server.m_129783_();
  var own=new GearFreeCastForgeCheck.Wire();var near=new GearFreeCastForgeCheck.Wire();var far=new GearFreeCastForgeCheck.Wire();
  var p=GearFreeCastForgeCheck.player(server,own,"OrdinaryFXSelf");var n=GearFreeCastForgeCheck.player(server,near,"OrdinaryFXNear");var r=GearFreeCastForgeCheck.player(server,far,"OrdinaryFXFar");
  var f=new PactGearVisualFxFixture(p,n,r,own,near,far);var old=Star.srv;
  double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5,y=309;
  try{
   Star.srv=server;p.m_7678_(x,y,z,0,0);n.m_7678_(x+3,y,z,0,0);r.m_7678_(x+100,y,z,0,0);
   w.m_6907_().add(p);w.m_6907_().add(n);w.m_6907_().add(r);
   int swings=0,launches=0;
   for(int family:new int[]{1,2,5,26,29,32,33,38})for(int grade:new int[]{1,5,12}){
    equip(f,family,grade);long deadline=Pact.d(p).m_128454_(PactGearCombat.READY);int mana=Pact.n(p,"mana");
    PactGearVisualFx.normalSwing(p,family,grade,p.m_20182_(),false);
    ck(own.casts.size()==1&&near.casts.size()==1&&far.casts.isEmpty(),"ordinary air animation audience");
    var c=own.casts.get(0);ck(c.kind()==PactGearFxPlan.NORMAL_SWING&&c.family()==family&&c.grade()==grade&&c.dx()==0&&c.dy()==0&&c.dz()==0&&c.actor()==p.m_19879_(),"actual air-swing exact payload");
    ck(!PactGearFxPlan.frame(c).isEmpty()&&Pact.d(p).m_128454_(PactGearCombat.READY)==deadline&&Pact.n(p,"mana")==mana,"no hit required and no skill cost");
    PactGearVisualFx.ordinary(p,family,grade,new Vec3(x,y,z+2),false,false);PactGearVisualFx.normalSwing(p,family,grade,p.m_20182_(),false);
    ck(own.casts.size()==1&&near.casts.size()==1&&own.impacts.isEmpty(),"same-tick click and hit fallback dedup");
    // Wrong held family invalid even with rate gate clear.
    clear(f);PactGearVisualFx.normalSwing(p,family==1?2:1,grade,p.m_20182_(),false);ck(own.casts.isEmpty(),"wrong held family reject");
    swings++;
   }
   for(int family:new int[]{8,9,34,40,41})for(int grade:new int[]{1,5,12}){
    equip(f,family,grade);Vec3 at=new Vec3(x,y+1.6,z+8);
    PactGearVisualFx.normalSwing(p,family,grade,at,true);
    ck(own.casts.size()==1&&near.casts.size()==1&&far.casts.isEmpty(),"ordinary magic/throw audience");
    var c=own.casts.get(0);ck(c.kind()==PactGearFxPlan.NORMAL_LAUNCH&&c.family()==family&&c.grade()==grade&&Math.abs(c.dy()-1.6)<1e-6&&c.dx()==0&&c.dz()==8&&c.valid(),"actual bounded endpoint packet");
    ck(PactGearFxPlan.frame(c).stream().anyMatch(v->Math.abs(v.x()-c.dx())<1e-7&&Math.abs(v.y()-c.dy())<1e-7&&Math.abs(v.z()-c.dz())<1e-7),"visual ends at server endpoint");
    clear(f);PactGearVisualFx.normalSwing(p,family,grade,new Vec3(x,y,z+1000),true);ck(own.casts.isEmpty(),"unbounded endpoint ignored");
    launches++;
   }
   equip(f,1,12);p.m_6842_(true);PactGearVisualFx.normalSwing(p,1,12,p.m_20182_(),false);
   ck(own.casts.size()==1&&near.casts.isEmpty()&&far.casts.isEmpty(),"invisible actor own cue only");p.m_6842_(false);clear(f);
   Pact.set(n,"fps",1);PactGearVisualFx.normalSwing(p,1,12,p.m_20182_(),false);ck(own.casts.size()==1&&near.casts.isEmpty(),"remote FPS gate, own cue retained");Pact.set(n,"fps",0);
   equip(f,7,12);PactGearVisualFx.normalSwing(p,7,12,p.m_20182_(),false);PactGearVisualFx.normalSwing(p,7,12,new Vec3(x,y,z+8),true);ck(own.casts.isEmpty(),"native bow not duplicated");
   System.out.println("GEAR ORDINARY FX FORGE PASS "+swings+" actual air swing profiles "+launches+" actual ordinary launch packet profiles, hit dedup, held identity, bounded endpoints, owner/radius/concealment/FPS.");
  }catch(Throwable t){System.out.println("GEAR ORDINARY FX FORGE FAIL");t.printStackTrace();}
  finally{p.m_6842_(false);PactGearVisualFx.last.remove(p);w.m_6907_().remove(p);w.m_6907_().remove(n);w.m_6907_().remove(r);Star.srv=old;}
 }
}
