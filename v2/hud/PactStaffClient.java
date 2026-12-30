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
   if(kind==0){poses.remove(id);if(mc.f_91074_!=null&&id==mc.f_91074_.m_19879_())clearLock();return;}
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
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null){poses.clear();clearLock();return;}
  var level=(Level)(Object)mc.f_91073_;long tick=level.m_46467_();
  poses.entrySet().removeIf(e2->tick<e2.getValue().born||tick-e2.getValue().born>=e2.getValue().duration);
  if(lockedWorld!=mc.f_91073_||lockedItem!=mc.f_91074_.m_21205_()||tick-lockTick>65||tick<lockTick)clearLock();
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
 // Thin depth-tested meshes: fixed budget, no new packets or combat decisions.
 // Render only actual accepted charge poses, and retain the local selected ground
 // point during an accepted G charge. A rejected request never shows a cast seal.
 private static int chargeQuads,lockedQuads;
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void previewCircle(net.minecraftforge.client.event.RenderLevelStageEvent e){
  if(e.getStage()!=net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  chargeQuads=lockedQuads=0;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||mc.f_91080_!=null)return;
  if(!(selecting&&preview!=null)&&poses.values().stream().noneMatch(q->q.kind==2||q.kind==3))return;
  var cam=e.getCamera().m_90583_();var type=net.minecraft.client.renderer.RenderType.m_269166_();
  var buf=mc.m_91269_().m_110104_();var v=buf.m_6299_(type);var m=e.getPoseStack().m_85850_().m_252922_();
  var horizontal=new Vec3(1,0,0);var across=new Vec3(0,0,1);
  if(selecting&&preview!=null&&mc.f_91073_==world){var p=PactStaffSpell.profile(family);if(p!=null){
   Vec3 at=relative(preview.m_82520_(0,.035,0),cam);
   var u=PactStaffSpell.ultimate(family);ring(v,m,at,horizontal,across,u.radius(),.07,32,0,p.color(),p.core(),205,u.polygon(),1);
   ring(v,m,at.m_82520_(0,.005,0),horizontal,across,u.radius()*.5,.035,32,0,p.color(),p.core(),95,u.polygon(),1);
  }}
  long now=mc.f_91073_.m_46467_();int rendered=0;
  for(var entry:poses.entrySet()){
   var pose=entry.getValue();if(pose.kind!=2&&pose.kind!=3||pose.duration<=0)continue;
   var actor=mc.f_91073_.m_6815_(entry.getKey());if(!(actor instanceof net.minecraft.world.entity.player.Player player)||player.m_20145_()&&player!=mc.f_91074_)continue;
   if(player.m_20182_().m_82554_(mc.f_91074_.m_20182_())>28)continue;
   var profile=PactStaffSpell.profile(PactGearAffixes.family(player.m_21205_()));if(profile==null)continue;
   double age=Math.max(0,Math.min(1,(now-pose.born+e.getPartialTick())/pose.duration));
   if(age>=1)continue;
   // Always reserve the local spell ring; cap remote meshes at four casters.
   if(player!=mc.f_91074_&&(PactGearClient.density()>=2||rendered++>=4))continue;
   var look=player.m_20154_();double yaw=Math.atan2(look.f_82481_,look.f_82479_);var forward=new Vec3(Math.cos(yaw),0,Math.sin(yaw));var side=new Vec3(-Math.sin(yaw),0,Math.cos(yaw));var up=new Vec3(0,1,0);
   var center=relative(player.m_20182_().m_82549_(forward.m_82490_(1.65)).m_82520_(0,1.43,0),cam);
   double spin=(now-pose.born+e.getPartialTick())*.12,r=.50+.16*age;
   int c=profile.color(),core=profile.core(),alpha=110+(int)(age*95);
   chargeQuads+=ring(v,m,center,side,up,r,.035,24,spin,c,core,alpha,0,1);
   chargeQuads+=ring(v,m,center.m_82549_(forward.m_82490_(.01)),side,up,r*.73,.025,18,-spin,core,c,alpha,3,1);
   // A counter-rotating set of rune ticks leaves the crosshair unobscured.
   chargeQuads+=ring(v,m,center,side,up,r*1.17,.012,24,-spin,c,core,alpha,0,.50);
   var feet=relative(player.m_20182_().m_82520_(0,.06,0),cam);
   chargeQuads+=ring(v,m,feet,horizontal,across,.85+.35*age,.04,24,spin,c,core,alpha,0,1);
   if(pose.kind==3&&player==mc.f_91074_&&lockedWorld==mc.f_91073_&&lockedItem==player.m_21205_()&&lockedGround!=null){
    var point=relative(lockedGround.m_82520_(0,.045,0),cam);var u=PactStaffSpell.ultimate(PactGearAffixes.family(player.m_21205_()));
    lockedQuads+=ring(v,m,point,horizontal,across,u.radius(),.08,36,spin,c,core,200,u.polygon(),1);
    lockedQuads+=ring(v,m,point.m_82520_(0,.009,0),horizontal,across,u.radius()*.67,.055,36,-spin,core,c,alpha,u.polygon(),1);
    lockedQuads+=ring(v,m,point.m_82520_(0,.018,0),horizontal,across,u.radius()*(.38+.20*age),.06,24,spin,c,core,alpha,3,1);
    lockedQuads+=ring(v,m,point.m_82520_(0,.025,0),horizontal,across,u.radius()*.92,.025,36,-Math.PI/2,core,c,235,u.polygon(),Math.max(.03,age));
   }
  }
  buf.m_109912_(type);
 }
 private static Vec3 relative(Vec3 at,Vec3 camera){return new Vec3(at.f_82479_-camera.f_82479_,at.f_82480_-camera.f_82480_,at.f_82481_-camera.f_82481_);}
 private static int ring(com.mojang.blaze3d.vertex.VertexConsumer v,org.joml.Matrix4f m,Vec3 center,Vec3 u,Vec3 w,double r,double width,int segments,double spin,int color,int core,int alpha,int polygon,double fill){
  int count=Math.min(segments,Math.max(1,(int)Math.ceil(segments*fill))),n=0;
  for(int i=0;i<count;i++){
   double a=2*Math.PI*i/segments+spin,b=2*Math.PI*(i+1)/segments+spin;
   double ra=radius(r,a-spin,polygon),rb=radius(r,b-spin,polygon);
   int tint=i%4==0?core:color;
   point(v,m,center,u,w,ra-width,a,tint,alpha/2);point(v,m,center,u,w,rb-width,b,tint,alpha/2);
   point(v,m,center,u,w,rb+width,b,tint,alpha);point(v,m,center,u,w,ra+width,a,tint,alpha);n++;
  }return n;
 }
 private static double radius(double r,double angle,int sides){if(sides<3)return r;double q=2*Math.PI/sides;return r*Math.cos(q/2)/Math.cos((angle+2*Math.PI)%q-q/2);}
 private static void point(com.mojang.blaze3d.vertex.VertexConsumer v,org.joml.Matrix4f m,Vec3 c,Vec3 u,Vec3 w,double radius,double angle,int color,int alpha){
  double a=radius*Math.cos(angle),b=radius*Math.sin(angle);
  v.m_252986_(m,(float)(c.f_82479_+u.f_82479_*a+w.f_82479_*b),(float)(c.f_82480_+u.f_82480_*a+w.f_82480_*b),(float)(c.f_82481_+u.f_82481_*a+w.f_82481_*b)).m_6122_(color>>16&255,color>>8&255,color&255,alpha).m_5752_();
 }
 private static ItemStack held;
 private static Object world;
 private static int family, grade;
 private static boolean selecting;
 private static Vec3 preview,lockedGround;
 private static ItemStack lockedItem;private static Object lockedWorld;private static long lockTick;
 private static void clearLock(){lockedGround=null;lockedItem=null;lockedWorld=null;lockTick=0;}
 private static void clearSelection(){selecting=false;held=null;world=null;preview=null;}
 static void cancel(){clearSelection();clearLock();}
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
  if(!key.m_90857_()){if(valid){lockedGround=hit.m_82450_();lockedItem=item;lockedWorld=world;lockTick=level.m_46467_();PactWire.requestStaffUltimate(family,grade,lockedGround);}clearSelection();return true;}
  preview=valid?hit.m_82450_():null;
  return true;
 }
}
