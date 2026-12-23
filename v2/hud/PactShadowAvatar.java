package vn.isekai;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraftforge.fml.common.Mod;

/** Local cosmetic avatar; not added to ClientLevel and never ticked as a real entity. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactShadowAvatar {
 private static final int DRAW=40, EDGE=14, END=120;
 private static final DustParticleOptions SILVER=new DustParticleOptions(new Vector3f(.90f,.85f,1f),.85f);
 private static final DustParticleOptions VIOLET=new DustParticleOptions(new Vector3f(.45f,.12f,.84f),1.25f);
 private static final DustParticleOptions CORE=new DustParticleOptions(new Vector3f(.96f,.90f,1f),1.35f);
 private static final DustParticleOptions BURST=new DustParticleOptions(new Vector3f(.66f,.26f,.98f),1.55f);
 private record After(Scene scene,long born){}
 private static final Map<Integer,After> endings=new HashMap<>();
 private static final Map<Integer,Scene> scenes=new HashMap<>();
 private static ClientLevel level;private static long lastFxTick=-1;
 private record Scene(ClientLevel world,Player caster,RemotePlayer visual,long born,int duration,double x,double y,double z,double angle) {}
 private static void sync(ClientLevel current){if(level!=current){scenes.clear();endings.clear();level=current;lastFxTick=-1;}}
 public static void accept(String body){
  var game=Minecraft.m_91087_();
  sync(game.f_91073_);
  if(level==null||body==null||body.length()>160)return;
  try {
   String[] f=body.split("[|]",-1);
   if(f.length!=2&&f.length!=6)return;
   int id=Integer.parseInt(f[0]), duration=Integer.parseInt(f[1]);
   if(f.length==2&&(duration==0||duration==-1)){
    var old=scenes.remove(id);
    if(duration==-1&&old!=null&&endings.size()<32)endings.put(id,new After(old,gameTime(level)));
    else endings.remove(id);
    return;
   }
   if(duration!=END||f.length!=6||scenes.size()>=32||scenes.containsKey(id))return;
   double x=Double.parseDouble(f[2]),y=Double.parseDouble(f[3]),z=Double.parseDouble(f[4]),angle=Double.parseDouble(f[5]);
   if(!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z)||!Double.isFinite(angle)||Math.abs(angle)>7)return;
   if(!(level.m_6815_(id) instanceof Player caster)||caster.m_20182_().m_82554_(new net.minecraft.world.phys.Vec3(x,y,z))>64)return;
   var visual=new RemotePlayer(level,caster.m_36316_());
   ((Player)(Object)visual).m_8061_(EquipmentSlot.MAINHAND,caster.m_21205_().m_41777_());
   endings.remove(id);
   scenes.put(id,new Scene(level,caster,visual,gameTime(level),duration,x,y,z,angle));
  }catch(NumberFormatException ignored){}
 }
 public static boolean anchorHidden(Entity entity){
  var world=Minecraft.m_91087_().f_91073_;sync(world);
  if(world==null||entity==null)return false;
  var s=scenes.get(entity.m_19879_());
  if(s==null||s.caster!=entity)return false;
  long elapsed=gameTime(world)-s.born;
  return elapsed>=0&&elapsed<s.duration;
 }
 private static long gameTime(ClientLevel level){return ((net.minecraft.world.level.Level)(Object)level).m_46467_();}
 private static double p(double base,double angle,int index,boolean x){return base+PactShadowStarFx.vertex(angle,index,x);}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  var game=Minecraft.m_91087_();sync(game.f_91073_);
  if(level==null)return;
  long now=gameTime(level);if(now==lastFxTick)return;lastFxTick=now;int budget=240;
  for(var s:scenes.values()){
   long age=now-s.born;
   if(age>=0&&age<s.duration&&s.caster.m_6084_()&&!s.caster.m_20145_()&&!PactShadowVeilClient.hidden(s.caster))
    budget=emit(s,(int)age,budget);
  }
  var it=endings.values().iterator();
  while(it.hasNext()){
   var end=it.next();long age=now-end.born;
   if(age<0||age>=20||!end.scene.caster.m_6084_()||end.scene.caster.m_20145_()||PactShadowVeilClient.hidden(end.scene.caster)){it.remove();continue;}
   budget=emit(end.scene,120+(int)age,budget);
  }
 }
 private static int emit(Scene s,int age,int budget){
  if(budget<=0)return 0;
  var w=(net.minecraft.world.level.Level)(Object)level;
  for(var pt:PactShadowStarFx.frame(age,s.angle)){
   if(budget<=0)break;
   double x=s.x+pt.x(),y=s.y+pt.y(),z=s.z+pt.z();
   var block=net.minecraft.core.BlockPos.m_274561_(x,y,z);
   if(w.m_46805_(block)&&w.m_8055_(block).m_60795_()){
    if(!PactClientFxBudget.claim(level,gameTime(level),true))return 0;
    w.m_7106_(pt.silver()?(age>=110?CORE:SILVER):(age>=120&&age<138?BURST:VIOLET),x,y,z,0,0,0);budget--;
   }
  }
  return budget;
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;
  var game=Minecraft.m_91087_();
  sync(game.f_91073_);
  if(level==null||scenes.isEmpty())return;
  var camera=event.getCamera().m_90583_();
  var buffers=game.m_91269_().m_110104_();
  long now=gameTime(level);
  var it=scenes.entrySet().iterator();
  while(it.hasNext()){
   var entry=it.next();var s=entry.getValue();long age=now-s.born;
   if(age<0||age>=s.duration+20||s.world!=level||level.m_6815_(entry.getKey())!=s.caster||!s.caster.m_6084_()){
    it.remove();continue;
   }
   if(age<DRAW||age>=110||s.caster.m_20145_()||PactShadowVeilClient.hidden(s.caster))continue;
   float partial=event.getPartialTick();
   double edge=Math.min(4.999,(age+partial-DRAW)/EDGE);int i=(int)edge;double t=edge-i;
   double x0=p(s.x,s.angle,i,true),x1=p(s.x,s.angle,i+1,true),z0=p(s.z,s.angle,i,false),z1=p(s.z,s.angle,i+1,false);
   double x=x0+(x1-x0)*t,z=z0+(z1-z0)*t;
   var where=net.minecraft.core.BlockPos.m_274561_(x,s.y,z);
   if(!((net.minecraft.world.level.Level)(Object)level).m_8055_(where).m_60795_())continue;
   float yaw=(float)Math.toDegrees(Math.atan2(-(x1-x0),z1-z0));
   var visual=(Player)(Object)s.visual;
   visual.m_6034_(x,s.y,z);
   visual.m_146922_(yaw);
   visual.m_5618_(yaw);
   visual.m_5616_(yaw);
   visual.f_19859_=yaw;
   visual.f_20884_=visual.f_20883_=yaw;
   visual.f_20886_=visual.f_20885_=yaw;
   game.m_91290_().m_114384_((Entity)visual,x-camera.f_82479_,s.y-camera.f_82480_,z-camera.f_82481_,
      yaw,partial,event.getPoseStack(),buffers,0x300030);
  }
 }
 private PactShadowAvatar(){}
}
