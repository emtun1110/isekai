package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Boss visuals are local; packets merely describe locked geometry and time. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactBossFxClient {
 private record Key(int boss,int type){}
 private record Active(PactBossFxPlan.Scene scene,long born,PactBossFxPlan.WarningGrid grid){}
 private static final Map<Key,Active> active=new LinkedHashMap<>();
 // Small visual-only index of bosses witnessed via the authenticated room
 // cue. Entity UUID protects against recycling an entity number.
 private record Track(PactBossFxPlan.Scene scene,long born,java.util.UUID uuid){}
 private static final Map<Integer,Track> actors=new LinkedHashMap<>();
 private static ClientLevel world;
 private static long last=-1;
 private static void sync(ClientLevel level){if(level!=world){world=level;active.clear();actors.clear();last=-1;}}
 private static long time(){return ((net.minecraft.world.level.Level)(Object)world).m_46467_();}
 private static boolean tower(){return world!=null&&"isekai:tower".equals(((net.minecraft.world.level.Level)(Object)world).m_46472_().m_135782_().toString());}
 static void accept(String raw){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(!tower()||mc.f_91074_==null)return;
  var s=PactBossFxPlan.decode(raw);if(s==null)return;
  Key k=new Key(s.boss(),s.stage()>=3&&s.stage()<=5?s.type()+4:s.type());
  if(s.stage()==6){
   active.remove(k);
   var old=actors.get(s.boss());
   if(old!=null&&old.scene().stage()<2)actors.put(s.boss(),new Track(s,time(),old.uuid()));
   return;
  }
  Entity viewer=(Entity)(Object)mc.f_91074_;
  if(!PactBossFxPlan.inside(s,viewer.m_20185_()-s.roomX()-.5,viewer.m_20189_()-.5)||viewer.m_20186_()<74||viewer.m_20186_()>95)return;
  if(active.size()>=6&&!active.containsKey(k))active.remove(active.keySet().iterator().next());
  active.put(k,new Active(s,time(),PactBossFxPlan.warningStage(s)?new PactBossFxPlan.WarningGrid(s):null));
  var actor=world.m_6815_(s.boss());var known=actors.get(s.boss());
  if(actor!=null&&actor.m_6084_()){
   if(actors.size()>=6&&!actors.containsKey(s.boss()))actors.remove(actors.keySet().iterator().next());
   // A newer real special/impact stage takes priority over duplicate stage-0
   // warnings in the same tick. No guessed event when packet is absent.
   if(known==null||known.born()!=time()||known.scene().stage()<=s.stage())
    actors.put(s.boss(),new Track(s,time(),actor.m_20148_()));
  }
 }
 static PactBossPosePlan.Pose actorPose(net.minecraft.world.entity.LivingEntity actor,float partial){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  var track=actors.get(actor.m_19879_());if(track==null||!actor.m_20148_().equals(track.uuid()))return PactBossPosePlan.REST;
  if(!tower()||mc.f_91074_==null||!actor.m_6084_())return PactBossPosePlan.REST;
  var s=track.scene();long t=time();Entity viewer=(Entity)(Object)mc.f_91074_;
  if(t<track.born()||t-track.born()>480||!PactBossFxPlan.inside(s,viewer.m_20185_()-s.roomX()-.5,viewer.m_20189_()-.5)||
    !PactBossFxPlan.inside(s,actor.m_20185_()-s.roomX()-.5,actor.m_20189_()-.5)||viewer.m_20186_()<74||viewer.m_20186_()>95)return PactBossPosePlan.REST;
  if(!CelestialFxSettings.enable(CelestialFxPreferences.Layer.CAST))return PactBossPosePlan.REST;
  int motion=CelestialFxMotion.effective(CelestialFxSettings.get().motion(),PactGearClient.density());
  var vel=actor.m_20184_();double v=Math.hypot(vel.f_82479_,vel.f_82481_);
  return PactBossPosePlan.sample(s.floor(),s.phase(),s.type(),s.move(),s.stage(),t-track.born()+partial,s.span(),t+partial,v,motion);
 }
 private static DustParticleOptions color(int value,float size){return new DustParticleOptions(new Vector3f((value>>16&255)/255f,(value>>8&255)/255f,(value&255)/255f),size);}
 // Find the visible walkable surface of the room, including elevated platforms.
 private static double ground(net.minecraft.world.level.Level level,double x,double z){
  boolean aboveAir=level.m_8055_(BlockPos.m_274561_(x,90,z)).m_60795_();
  for(int y=89;y>=79;y--){
   boolean air=level.m_8055_(BlockPos.m_274561_(x,y,z)).m_60795_();
   if(aboveAir&&!air)return y+1.0;
   aboveAir=air;
  }
  return Double.NaN;
 }
 private static boolean emit(net.minecraft.world.level.Level level,long tick,PactBossFxPlan.Scene s,PactBossFxPlan.Point p,boolean warning,boolean danger){
  double x=s.roomX()+.5+p.x(),z=.5+p.z(),y=ground(level,x,z);
  if(!Double.isFinite(y))return true;
  y+=p.y();
  if(!level.m_8055_(BlockPos.m_274561_(x,y,z)).m_60795_())return true;
  if(warning){
   double raised=y+PactBossFxPlan.warningLift(p.x(),p.z(),danger);
   if(level.m_8055_(BlockPos.m_274561_(x,raised,z)).m_60795_())y=raised;
  }
  if(!PactClientFxBudget.claimBoss(world,tick))return false;
  int rgb=warning?(danger?PactBossFxPlan.DANGER:PactBossFxPlan.SAFE):p.color();
  float size=warning?PactBossFxPlan.warningSize(danger):s.stage()==2?1.7f:1.25f;
  level.m_7106_(color(rgb,size),x,y,z,0,warning?0:.015,0);
  return true;
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(!tower()||mc.f_91074_==null){active.clear();actors.clear();return;}
  long now=time();if(now==last)return;last=now;
  Entity p=(Entity)(Object)mc.f_91074_;var level=(net.minecraft.world.level.Level)(Object)world;
  active.values().removeIf(a->{
   var s=a.scene();var boss=world.m_6815_(s.boss());
   return now<a.born()||now-a.born()>=s.span()||boss!=null&&!boss.m_6084_()||
    !PactBossFxPlan.inside(s,p.m_20185_()-s.roomX()-.5,p.m_20189_()-.5)||p.m_20186_()<74||p.m_20186_()>95;
  });
  actors.entrySet().removeIf(e->{var tr=e.getValue();var a=world.m_6815_(e.getKey());return a==null||!a.m_6084_()||!tr.uuid().equals(a.m_20148_())||now<tr.born()||now-tr.born()>480;});
  if(active.isEmpty())return;
  if(now%2!=0)return;
  var warnings=new java.util.ArrayList<Active>(active.size());
  if(now%4==0)for(var a:active.values())if(a.grid()!=null)warnings.add(a);
  // Prioritise readable hazards over decorative effects, and never colour another active danger green.
  if(now%4==0&&!warnings.isEmpty()){
   for(var a:warnings){
    var s=a.scene();int quota=Math.min(32,40/warnings.size());
    var points=a.grid().at(p.m_20185_()-s.roomX()-.5,p.m_20189_()-.5);
    for(var pt:points){if(quota--<=0)break;
     boolean bad=pt.danger();
     if(!bad)for(var b:warnings)if(b!=a&&b.scene().roomX()==s.roomX()&&PactBossFxPlan.danger(b.scene(),pt.x(),pt.z())){bad=true;break;}
     if(!emit(level,now,s,pt,true,bad))return;
    }
   }
  }else if(now%2==0){
   int quota=Math.max(1,40/active.size());
   for(var a:active.values()){
    var s=a.scene();int left=quota;
    for(var pt:PactBossFxPlan.frame(s,(int)(now-a.born())/2*2)){
     if(left--<=0)break;if(!emit(level,now,s,pt,false,false))return;
    }
   }
  }
 }
 private PactBossFxClient(){}
}
