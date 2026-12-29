package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactCareerVisualClient {
 private record Scene(int kit,int slot,Vec3 origin,double dx,double dz,int range,int duration,long born,List<Vec3> target,List<PactCareerMeshPlan.V> meshTargets,DustParticleOptions[] palette){}
 private static ClientLevel world;
 private static long lastTick=-1;
 private static final ArrayDeque<Scene> scenes=new ArrayDeque<>();
 private static void sync(ClientLevel current){if(current!=world){world=current;scenes.clear();lastTick=-1;}}
 static void accept(String data){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(world==null||mc.f_91074_==null||data==null||data.length()>384)return;
  try{
   String[] p=data.split("\\|",-1);
   if(p.length!=10)return;
   int kit=Integer.parseInt(p[0]),slot=Integer.parseInt(p[1]),range=Integer.parseInt(p[7]),duration=Integer.parseInt(p[8]);
   if(kit<0||kit>=32||kit==26||slot<0||slot>=5||range<0||range>32||duration<12||duration>80)return;
   Vec3 origin=new Vec3(Double.parseDouble(p[2]),Double.parseDouble(p[3]),Double.parseDouble(p[4]));
   double dx=Double.parseDouble(p[5]),dz=Double.parseDouble(p[6]);
   if(!Double.isFinite(dx)||!Double.isFinite(dz)||Math.abs(dx)>1.01||Math.abs(dz)>1.01||!Double.isFinite(origin.f_82479_)||!Double.isFinite(origin.f_82480_)||!Double.isFinite(origin.f_82481_)
      ||((net.minecraft.world.entity.Entity)(Object)mc.f_91074_).m_20182_().m_82554_(origin)>4096)return;
   var targets=new ArrayList<Vec3>();
   if(!p[9].isEmpty())for(String raw:p[9].split(";")){
    if(targets.size()>=6)return;
    String[] xyz=raw.split(",");if(xyz.length!=3)return;
    Vec3 q=new Vec3(Double.parseDouble(xyz[0]),Double.parseDouble(xyz[1]),Double.parseDouble(xyz[2]));
    if(!Double.isFinite(q.f_82479_)||!Double.isFinite(q.f_82480_)||!Double.isFinite(q.f_82481_)||q.m_82556_()>1024)return;
    targets.add(q);
   }
   if(scenes.size()>=32)scenes.removeFirst();
   if(PactCareerCatalog.requiresTarget(kit,slot)&&targets.isEmpty())return;
   if(PactCareerMeshRenderer.castEnabled()||PactCareerMeshRenderer.impactEnabled())scenes.addLast(new Scene(kit,slot,origin,dx,dz,range,duration,time(),List.copyOf(targets),targets.stream().map(q->new PactCareerMeshPlan.V(q.f_82479_,q.f_82480_,q.f_82481_)).toList(),palette(kit)));
  }catch(NumberFormatException ignored){}
 }
 private static long time(){return ((net.minecraft.world.level.Level)(Object)world).m_46467_();}
 private static DustParticleOptions color(int c,float size){return new DustParticleOptions(new Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),size);}
 private static final float[] SIZE={.60f,.85f,1.10f,1.35f,1.60f};
 private static DustParticleOptions[] palette(int kit){
  var style=PactCareerFxPlan.style(kit);var colors=new DustParticleOptions[SIZE.length*2];
  for(int i=0;i<SIZE.length;i++){colors[i]=color(style.primary(),SIZE[i]);colors[SIZE.length+i]=color(style.accent(),SIZE[i]);}
  return colors;
 }
 private static DustParticleOptions paint(Scene s,boolean accent,float size){
  int index=Math.max(0,Math.min(SIZE.length-1,Math.round((size-SIZE[0])/.25f)));
  return s.palette[index+(accent?SIZE.length:0)];
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  sync(Minecraft.m_91087_().f_91073_);
  if(world==null)return;
  long now=time();if(now==lastTick)return;lastTick=now;
  var level=(net.minecraft.world.level.Level)(Object)world;
  int density=PactCareerMeshRenderer.density();
  int globalBudget=density==0?96:density==1?48:24;
  boolean cast=PactCareerMeshRenderer.castEnabled(),impact=PactCareerMeshRenderer.impactEnabled();
  if(!cast&&!impact){scenes.clear();return;}
  var viewer=Minecraft.m_91087_().f_91074_;
  if(viewer==null){scenes.clear();return;}
  var position=((net.minecraft.world.entity.Entity)(Object)viewer).m_20182_();
  scenes.removeIf(s->now<s.born||now-s.born>=s.duration||position.m_82554_(s.origin)>4096);
  // Round robin instead of letting an early cast always starve newer effects.
  if(scenes.isEmpty())return;
  var active=new ArrayList<Scene>(scenes.size());for(var s:scenes)if((now-s.born)%2==0)active.add(s);
  if(active.isEmpty())return;
  int start=Math.floorMod((int)(now/2),active.size());
  for(int sceneIndex=0;sceneIndex<active.size()&&globalBudget>0;sceneIndex++){
   var s=active.get((start+sceneIndex)%active.size());int age=(int)(now-s.born);
   var target=s.target.isEmpty()?new Vec3(0,0,0):s.target.get(0);
   var points=PactCareerFxPlan.frame(s.kit,s.slot,age,s.duration,s.dx,s.dz,target.f_82479_,target.f_82480_,target.f_82481_,s.range,!s.target.isEmpty());
   var stage=PactCareerFxPlan.stage(age,s.duration);
   int local=Math.min(density==0?28:density==1?16:8,Math.max(4,globalBudget/Math.min(6,active.size()-sceneIndex)));
   // Decimate across the whole silhouette. This retains the shape even in a
   // crowded arena: corners and arc endpoints don't vanish in priority order.
   boolean extra=impact&&!s.target.isEmpty()&&(age==0||stage==PactCareerFxPlan.Stage.IMPACT&&age%4==0);
   int reserved=extra?Math.min(local/3,s.target.size()*2):0;
   int emit=cast?Math.min(local-reserved,points.size()):0;
   for(int j=0;j<emit&&globalBudget>0;j++){
    var pt=points.get(j*points.size()/emit);
    double x=s.origin.f_82479_+pt.x(),y=s.origin.f_82480_+pt.y(),z=s.origin.f_82481_+pt.z();
    var block=BlockPos.m_274561_(x,y,z);
    if(!level.m_46805_(block)||!level.m_8055_(block).m_60795_())continue;
    if(!PactClientFxBudget.claim(world,now,false)){globalBudget=0;break;}
    level.m_7106_(paint(s,pt.accent(),pt.size()),x,y,z,0,0,0);globalBudget--;local--;
   }
   // Accent the server's actual target positions. Friendly skills have the
   // same bounded recipient list; the marker is a rising soft glyph.
   if(extra&&globalBudget>0){
    boolean aid=PactCareerCatalog.target(s.kit,s.slot)==PactCareerCatalog.Target.AID;
    for(int j=0;j<Math.min(local,reserved)&&globalBudget>0;j++){
     var q=s.target.get((j/2)%s.target.size());
     double sign=j%2==0?1:-1,a=s.dx*sign*.28,b=s.dz*sign*.28;
     double x=s.origin.f_82479_+q.f_82479_-b,y=s.origin.f_82480_+q.f_82480_+(aid?.35:1)+.3*(j%2),z=s.origin.f_82481_+q.f_82481_+a;
     var block=BlockPos.m_274561_(x,y,z);
     if(!level.m_46805_(block)||!level.m_8055_(block).m_60795_())continue;
     if(!PactClientFxBudget.claim(world,now,false)){globalBudget=0;break;}
     level.m_7106_(paint(s,true,aid?.85f:1.35f),x,y,z,0,aid?.025:.008,0);globalBudget--;
    }
   }
  }
 }
 static List<PactCareerMeshRenderer.Frame> meshFrames(Vec3 camera,float partial,int density,int motion,boolean cast,boolean impact,int limit){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(world==null||scenes.isEmpty())return List.of();
  long now=time();var nearby=new ArrayList<Scene>(scenes.size());for(var s:scenes)if(now>=s.born&&now-s.born<s.duration&&camera.m_82554_(s.origin)<=48*48)nearby.add(s);
  if(nearby.isEmpty())return List.of();
  int start=Math.floorMod((int)(now/3),nearby.size());var out=new ArrayList<PactCareerMeshRenderer.Frame>();
  for(int i=0;i<nearby.size()&&out.size()<limit;i++){
   var s=nearby.get((start+i)%nearby.size());
   var target=s.meshTargets;
   var q=PactCareerMeshPlan.frame(s.kit,s.slot,now-s.born+Math.max(0,Math.min(1,partial)),s.duration,s.dx,s.dz,s.range,target,density,motion,cast,impact);
   if(!q.isEmpty())out.add(new PactCareerMeshRenderer.Frame(s.origin,q));
  }
  return List.copyOf(out);
 }
 private PactCareerVisualClient(){}
}
