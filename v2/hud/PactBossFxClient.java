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
 private record Active(PactBossFxPlan.Scene scene,long born){}
 private static final Map<Key,Active> active=new LinkedHashMap<>();
 private static ClientLevel world;
 private static long last=-1;
 private static void sync(ClientLevel level){if(level!=world){world=level;active.clear();last=-1;}}
 private static long time(){return ((net.minecraft.world.level.Level)(Object)world).m_46467_();}
 private static boolean tower(){return world!=null&&"isekai:tower".equals(((net.minecraft.world.level.Level)(Object)world).m_46472_().m_135782_().toString());}
 static void accept(String raw){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(!tower()||mc.f_91074_==null)return;
  var s=PactBossFxPlan.decode(raw);if(s==null)return;
  Key k=new Key(s.boss(),s.stage()>=3&&s.stage()<=5?s.type()+4:s.type());
  if(s.stage()==6){active.remove(k);return;}
  Entity viewer=(Entity)(Object)mc.f_91074_;
  if(!PactBossFxPlan.inside(s,viewer.m_20185_()-s.roomX()-.5,viewer.m_20189_()-.5)||viewer.m_20186_()<74||viewer.m_20186_()>95)return;
  if(active.size()>=6&&!active.containsKey(k))active.remove(active.keySet().iterator().next());
  active.put(k,new Active(s,time()));
 }
 private static DustParticleOptions color(int value,float size){return new DustParticleOptions(new Vector3f((value>>16&255)/255f,(value>>8&255)/255f,(value&255)/255f),size);}
 // Find the visible walkable surface of the room, including elevated platforms.
 private static double ground(net.minecraft.world.level.Level level,double x,double z){
  for(int y=89;y>=79;y--){
   var above=BlockPos.m_274561_(x,y+1,z);
   if(level.m_8055_(above).m_60795_()&&!level.m_8055_(BlockPos.m_274561_(x,y,z)).m_60795_())return y+1.0;
  }
  return Double.NaN;
 }
 private static boolean emit(net.minecraft.world.level.Level level,long tick,PactBossFxPlan.Scene s,PactBossFxPlan.Point p,boolean warning,boolean danger){
  double x=s.roomX()+.5+p.x(),z=.5+p.z(),y=ground(level,x,z);
  if(!Double.isFinite(y))return true;
  y+=p.y();
  if(!level.m_8055_(BlockPos.m_274561_(x,y,z)).m_60795_())return true;
  if(!PactClientFxBudget.claimBoss(world,tick))return false;
  int rgb=warning?(danger?PactBossFxPlan.DANGER:PactBossFxPlan.SAFE):p.color();
  float size=warning?(danger?1.35f:1.05f):s.stage()==2?1.7f:1.25f;
  level.m_7106_(color(rgb,size),x,y,z,0,warning?0:.015,0);
  return true;
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(!tower()||mc.f_91074_==null){active.clear();return;}
  long now=time();if(now==last)return;last=now;
  Entity p=(Entity)(Object)mc.f_91074_;var level=(net.minecraft.world.level.Level)(Object)world;
  active.values().removeIf(a->{
   var s=a.scene();var boss=world.m_6815_(s.boss());
   return now<a.born()||now-a.born()>=s.span()||boss!=null&&!boss.m_6084_()||
    !PactBossFxPlan.inside(s,p.m_20185_()-s.roomX()-.5,p.m_20189_()-.5)||p.m_20186_()<74||p.m_20186_()>95;
  });
  if(active.isEmpty())return;
  var warnings=active.values().stream().filter(a->PactBossFxPlan.warningStage(a.scene())).toList();
  // Prioritise readable hazards over decorative effects, and never colour another active danger green.
  if(now%4==0&&!warnings.isEmpty()){
   for(var a:warnings){
    var s=a.scene();int quota=Math.min(32,40/warnings.size());
    var points=PactBossFxPlan.warning(s,p.m_20185_()-s.roomX()-.5,p.m_20189_()-.5);
    for(var pt:points){if(quota--<=0)break;
     boolean bad=warnings.stream().anyMatch(b->b.scene().roomX()==s.roomX()&&PactBossFxPlan.danger(b.scene(),pt.x(),pt.z()));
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
