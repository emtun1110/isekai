package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
/** Local-only targeting. No target/coordinates are trusted from the client. */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="isekai",value=net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class PactStaffClient {
 private record Pose(int kind,long born,int duration){}
 private static final java.util.Map<Integer,Pose> poses=new java.util.HashMap<>();
 static void pose(String data){
  var bits=data.split(":");if(bits.length!=3)return;
  try{
   int id=Integer.parseInt(bits[0]),kind=Integer.parseInt(bits[1]),duration=Integer.parseInt(bits[2]);
   if(id<0||kind<0||kind>6||duration<0||duration>60)return;
   var mc=Minecraft.m_91087_();if(mc.f_91073_==null)return;
   if(kind==0){poses.remove(id);return;}
   if(poses.size()>=32&&!poses.containsKey(id))return;
   poses.put(id,new Pose(kind,mc.f_91073_.m_46467_(),duration));
  }catch(NumberFormatException ignored){}
 }
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void hand(net.minecraftforge.client.event.RenderHandEvent e){
  if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null)return;
  var item=mc.f_91074_.m_21205_();if(!PactStaffSpell.available(PactGearAffixes.family(item),PactGearAffixes.grade(item)))return;
  var p=poses.get(mc.f_91074_.m_19879_());if(p==null)return;
  double t=(mc.f_91073_.m_46467_()-p.born+e.getPartialTick())/p.duration;if(t<0||t>=1)return;
  float curve=(float)Math.sin(Math.PI*t);
  float angle=switch(p.kind){case 1->-.25f;case 2->-.45f;case 3->-.65f;case 5->.4f;case 6->.6f;default->0;};
  float sway=p.kind==2?(float)Math.sin(2*Math.PI*t)*.18f:p.kind==3?.12f:0;
  e.getPoseStack().m_252781_(new org.joml.Quaternionf().rotationXYZ(angle*curve,sway*curve,.12f*curve));
  e.getPoseStack().m_85837_(0,.055*curve,-.10*curve);
 }
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void chargeGlow(net.minecraftforge.event.TickEvent.ClientTickEvent e){
  if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null){poses.clear();return;}
  var level=(Level)(Object)mc.f_91073_;long tick=level.m_46467_();
  poses.entrySet().removeIf(e2->tick<e2.getValue().born||tick-e2.getValue().born>=e2.getValue().duration);
  if(tick%5!=0)return;
  for(var entry:poses.entrySet()){
   var pose=entry.getValue();if(pose.kind!=2&&pose.kind!=3)continue;
   var actor=mc.f_91073_.m_6815_(entry.getKey());if(!(actor instanceof net.minecraft.world.entity.player.Player p)||p.m_20145_()&&p!=mc.f_91074_)continue;
   var stack=p.m_21205_();var profile=PactStaffSpell.profile(PactGearAffixes.family(stack));if(profile==null)continue;
   var at=p.m_20182_();double age=(double)(tick-pose.born)/pose.duration,r=.9-age*.45;
   for(int i=0;i<8;i++){if(!PactClientFxBudget.claim(level,tick,false))return;double a=2*Math.PI*i/8+tick*.18;
    level.m_7106_(PactSignals.dust(i%2==0?profile.core():profile.color(),.85f),at.f_82479_+r*Math.cos(a),at.f_82480_+1.2+.2*Math.sin(a),at.f_82481_+r*Math.sin(a),0,0,0);
   }
  }
 }
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void previewCircle(net.minecraftforge.client.event.RenderLevelStageEvent e){
  if(e.getStage()!=net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES||!selecting||preview==null)return;
  var mc=Minecraft.m_91087_();if(mc.f_91073_!=world||mc.f_91080_!=null)return;
  var p=PactStaffSpell.profile(family);if(p==null)return;
  var cam=e.getCamera().m_90583_();double cx=preview.f_82479_-cam.f_82479_,cy=preview.f_82480_-cam.f_82480_+.025,cz=preview.f_82481_-cam.f_82481_;
  var type=net.minecraft.client.renderer.RenderType.m_269166_();var buf=mc.m_91269_().m_110104_();var v=buf.m_6299_(type);var m=e.getPoseStack().m_85850_().m_252922_();
  // A fixed, live ground circle; no lingering particles or server traffic.
  int segments=32;
  for(int i=0;i<segments;i++){
   double a=2*Math.PI*i/segments,b=2*Math.PI*(i+1)/segments;
   int color=i%4==0?p.core():p.color();
   vertex(v,m,cx,cy,cz,2.92,a,color,210);vertex(v,m,cx,cy,cz,2.92,b,color,210);
   vertex(v,m,cx,cy,cz,3.02,b,color,240);vertex(v,m,cx,cy,cz,3.02,a,color,240);
   vertex(v,m,cx,cy+.005,cz,1.48,a,p.color(),80);vertex(v,m,cx,cy+.005,cz,1.48,b,p.color(),80);
   vertex(v,m,cx,cy+.005,cz,1.52,b,p.core(),105);vertex(v,m,cx,cy+.005,cz,1.52,a,p.core(),105);
  }
  buf.m_109912_(type);
 }
 private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer v,org.joml.Matrix4f m,double cx,double cy,double cz,double r,double angle,int color,int alpha){
  v.m_252986_(m,(float)(cx+r*Math.cos(angle)),(float)cy,(float)(cz+r*Math.sin(angle))).m_6122_(color>>16&255,color>>8&255,color&255,alpha).m_5752_();
 }
 private static ItemStack held;
 private static Object world;
 private static int family, grade;
 private static boolean selecting;
 private static Vec3 preview;
 static void cancel(){selecting=false;held=null;world=null;preview=null;}
 static boolean input(Minecraft mc,KeyMapping key,boolean inGame,boolean clicked){
  if(mc.f_91074_==null||mc.f_91073_==null){cancel();return false;}
  var item=mc.f_91074_.m_21205_();
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  boolean staff=PactStaffSpell.available(f,g);
  if(selecting&&(!inGame||world!=mc.f_91073_||held!=item)){cancel();return true;}
  if(!selecting&&inGame&&clicked&&staff&&PactGearCatalog.hasG(f,g)){selecting=true;held=item;world=mc.f_91073_;family=f;grade=g;}
  if(!selecting)return staff;
  var level=(Level)(Object)mc.f_91073_;
  Vec3 eye=mc.f_91074_.m_146892_(),end=eye.m_82549_(mc.f_91074_.m_20154_().m_82541_().m_82490_(PactGearCatalog.range(family,grade)));
  var hit=level.m_45547_(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mc.f_91074_));
  boolean valid=hit.m_6662_()==HitResult.Type.BLOCK&&hit.m_82434_()==net.minecraft.core.Direction.UP;
  if(!key.m_90857_()){if(valid)PactWire.requestStaffUltimate(family,grade,hit.m_82450_());cancel();return true;}
  preview=valid?hit.m_82450_():null;
  return true;
 }
}
