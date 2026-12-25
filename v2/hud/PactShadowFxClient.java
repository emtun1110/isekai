package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactShadowFxPlan.*;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactShadowFxClient {
 private record Scene(int caster,int kind,int target,int span,Vec3 origin,Vec3 offset,double dx,double dz,int variant,long born){}
 private static final ArrayDeque<Scene> scenes=new ArrayDeque<>();
 private static ClientLevel world;private static long lastTick=-1;
 private static final float[] SIZES={.40f,.65f,.90f,1.15f,1.40f,1.65f};
 private static final DustParticleOptions[][] PALETTE=new DustParticleOptions[2][SIZES.length];
 static {
  for(int i=0;i<SIZES.length;i++){
   PALETTE[0][i]=new DustParticleOptions(new Vector3f(.35f,.10f,.74f),SIZES[i]);
   PALETTE[1][i]=new DustParticleOptions(new Vector3f(.93f,.90f,1f),SIZES[i]);
  }
 }
 private static DustParticleOptions color(PactShadowFxPlan.Point pt){
  return PALETTE[pt.silver()?1:0][Math.max(0,Math.min(SIZES.length-1,Math.round((pt.size()-SIZES[0])/.25f)))];
 }
 private static boolean concealed(Entity e){return e.m_20145_()||PactShadowVeilClient.hidden(e);}
 private static void sync(ClientLevel w){if(w!=world){world=w;scenes.clear();lastTick=-1;}}
 private static long time(){return ((net.minecraft.world.level.Level)(Object)world).m_46467_();}
 static void accept(String data){
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(world==null||mc.f_91074_==null||data==null||data.length()>230)return;
  try{
   var a=data.split("\\|",-1);if(a.length!=2&&a.length!=13)return;
   int caster=Integer.parseInt(a[0]),kind=Integer.parseInt(a[1]);
   if(a.length==2){if(kind==-DASH||kind==-MARK||kind==-CHARGE)scenes.removeIf(s->s.caster==caster&&s.kind==-kind);return;}
   int target=Integer.parseInt(a[2]),span=Integer.parseInt(a[3]),variant=Integer.parseInt(a[12]);
   if(kind<0||kind>8||span<=0||span>300||variant<0||variant>9)return;
   Vec3 origin=new Vec3(Double.parseDouble(a[4]),Double.parseDouble(a[5]),Double.parseDouble(a[6])),
    offset=new Vec3(Double.parseDouble(a[7]),Double.parseDouble(a[8]),Double.parseDouble(a[9]));
   double dx=Double.parseDouble(a[10]),dz=Double.parseDouble(a[11]);
   if(!Double.isFinite(origin.f_82479_)||!Double.isFinite(origin.f_82480_)||!Double.isFinite(origin.f_82481_)||
      !Double.isFinite(offset.m_82556_())||offset.m_82556_()>289||!Double.isFinite(dx)||!Double.isFinite(dz)||Math.abs(dx)>1.01||Math.abs(dz)>1.01||
      ((Entity)(Object)mc.f_91074_).m_20182_().m_82554_(origin)>4096)return;
   if(kind==DASH||kind==MARK||kind==CHARGE)scenes.removeIf(s->s.caster==caster&&s.kind==kind);
   if(!PactCareerMeshRenderer.castEnabled()&&!PactCareerMeshRenderer.impactEnabled())return;
   if(scenes.size()>=32)scenes.removeFirst();
   scenes.addLast(new Scene(caster,kind,target,span,origin,offset,dx,dz,variant,time()));
  }catch(NumberFormatException ignored){}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  sync(Minecraft.m_91087_().f_91073_);if(world==null)return;
  long tick=time();if(tick==lastTick)return;lastTick=tick;
  var l=(net.minecraft.world.level.Level)(Object)world;
  boolean cast=PactCareerMeshRenderer.castEnabled(),impact=PactCareerMeshRenderer.impactEnabled();
  if(!cast&&!impact){scenes.clear();return;}
  int density=PactCareerMeshRenderer.density();
  var it=scenes.iterator();
  while(it.hasNext()){
   var s=it.next();int age=(int)(tick-s.born);
   if(age<0||age>=s.span){it.remove();continue;}
   var r=resolve(s);if(r==null){it.remove();continue;}
   Vec3 origin=r.origin,offset=r.offset;double dx=r.dx,dz=r.dz;
   if(!cast&&!(impact&&(s.kind==STAB||s.kind==IMPACT||s.kind==COMBO)))continue;
   var points=PactShadowFxPlan.frame(s.kind,age,s.span,dx,dz,offset.f_82479_,offset.f_82480_,offset.f_82481_,s.variant);
   // Explicitly separate legacy trail particles from actual hit accents
   // when the user has disabled only one layer.
   int split=s.kind==STAB?20:s.kind==COMBO?24:s.kind==IMPACT?0:points.size();
   split=Math.min(split,points.size());
   if(!cast)points=points.subList(split,points.size());
   else if(!impact)points=points.subList(0,split);
   int count=Math.min(points.size(),density==0?28:density==1?16:10);
   for(int j=0;j<count;j++){var pt=points.get(j*points.size()/count);
    double x=origin.f_82479_+pt.x(),y=origin.f_82480_+pt.y(),z=origin.f_82481_+pt.z();
    var block=BlockPos.m_274561_(x,y,z);if(!l.m_46805_(block)||!l.m_8055_(block).m_60795_())continue;
    if(!PactClientFxBudget.claim(world,tick,true))break;
    l.m_7106_(color(pt),x,y,z,0,.005,0);
   }
  }
 }
 private record Resolved(Vec3 origin,Vec3 offset,double dx,double dz){}
 private static Resolved resolve(Scene s){
  Vec3 origin=s.origin,offset=s.offset;double dx=s.dx,dz=s.dz;
  // The only stealth exception is the fixed-position fade where the caster was
  // last visible. No scene may track their new hidden location.
   Entity caster=world.m_6815_(s.caster);
   if(s.kind!=VANISH&&(caster==null||!caster.m_6084_()||concealed(caster))){return null;}
   if(s.kind==DASH||s.kind==CHARGE||s.kind==MARK){
    Entity actor=world.m_6815_(s.kind==MARK?s.target:s.caster);
    if(actor==null||!actor.m_6084_()||concealed(actor)){return null;}
    origin=actor.m_20182_();
    if(s.kind==DASH){
     offset=new Vec3(origin.f_82479_-s.origin.f_82479_,origin.f_82480_-s.origin.f_82480_,origin.f_82481_-s.origin.f_82481_);
    // A correction unrelated to the swept dash cannot leave a long trace.
     if(offset.m_82556_()>144){return null;}
    }else if(s.kind==CHARGE){var look=actor.m_20154_();dx=look.f_82479_;dz=look.f_82481_;}
   }
  return new Resolved(origin,offset,dx,dz);
 }
 static List<PactCareerMeshRenderer.Frame> meshFrames(Vec3 camera,float partial,int density,int motion,boolean cast,boolean impact,int limit){
  sync(Minecraft.m_91087_().f_91073_);if(world==null||scenes.isEmpty())return List.of();
  long now=time();var nearby=scenes.stream().filter(s->now>=s.born&&now-s.born<s.span).toList();
  if(nearby.isEmpty())return List.of();
  int start=Math.floorMod((int)(now/3),nearby.size());var out=new ArrayList<PactCareerMeshRenderer.Frame>();
  for(int i=0;i<nearby.size()&&out.size()<limit;i++){
   var s=nearby.get((start+i)%nearby.size());var r=resolve(s);
   if(r==null||camera.m_82554_(r.origin)>48*48)continue;
   var q=PactCareerMeshPlan.shadow(s.kind,now-s.born+Math.max(0,Math.min(1,partial)),s.span,r.dx,r.dz,r.offset.f_82479_,r.offset.f_82480_,r.offset.f_82481_,s.variant,density,motion,cast,impact);
   if(!q.isEmpty())out.add(new PactCareerMeshRenderer.Frame(r.origin,q));
  }
  return List.copyOf(out);
 }
 private PactShadowFxClient(){}
}
