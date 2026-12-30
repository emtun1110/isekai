package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.vertex.*;
import org.joml.Quaternionf;
/** Replaces only a server-authenticated live boss's visual body. Native entity,
 * combat, hitbox, status, network ID and room state remain unchanged. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactBossSkinClient {
 
 static ClientLevel world;
 static final Map<Integer,BossSkinPlan.Identity> active=new LinkedHashMap<>();
 static final ResourceLocation[] TEXTURES=new ResourceLocation[500];
 static{for(int i=0;i<TEXTURES.length;i++)TEXTURES[i]=new ResourceLocation("isekai","textures/entity/boss/skin_"+i+".png");}
 static void sync(ClientLevel level){if(level!=world){world=level;active.clear();}}
 static long tick(){return ((net.minecraft.world.level.Level)(Object)world).m_46467_();}
 static boolean tower(){return world!=null&&"isekai:tower".equals(((net.minecraft.world.level.Level)(Object)world).m_46472_().m_135782_().toString());}
 public static boolean identity(String raw){
  String prefix="skin051|";
  if(raw==null||!raw.startsWith(prefix))return false;
  var scene=PactBossFxPlan.decode(raw.substring(prefix.length()));if(scene==null)return true;
  boolean marker=scene.stage()==6&&scene.type()==3&&scene.move()==11&&scene.color()==0x1b051a&&scene.span()==1;
  if(!marker)return true;
  if(Boolean.getBoolean("isekai.bossmodel051.client")&&active.isEmpty())System.out.println("BOSS SKIN 051 AUTHENTIC CUE "+scene.boss()+" floor="+scene.floor());
  var mc=Minecraft.m_91087_();sync(mc.f_91073_);
  if(!tower()||mc.f_91074_==null)return true;
  var actor=world.m_6815_(scene.boss());
  if(!(actor instanceof LivingEntity)||actor instanceof Player||!actor.m_6084_()||
   !PactBossFxPlan.inside(scene,actor.m_20185_()-scene.roomX()-.5,actor.m_20189_()-.5)||
   !PactBossFxPlan.inside(scene,mc.f_91074_.m_20185_()-scene.roomX()-.5,mc.f_91074_.m_20189_()-.5))return true;
  active.entrySet().removeIf(x->tick()-x.getValue().seen()>100||world.m_6815_(x.getKey())==null);
  if(active.size()>=8&&!active.containsKey(scene.boss()))active.remove(active.keySet().iterator().next());
  active.put(scene.boss(),new BossSkinPlan.Identity(actor.m_20148_(),scene.floor(),tick(),scene.roomX(),scene.lo(),scene.hi()));return true;
 }
 static BossSkinPlan.Identity track(LivingEntity a){var mc=Minecraft.m_91087_();sync(mc.f_91073_);if(!tower())return null;
  var t=active.get(a.m_19879_());return t!=null&&mc.f_91074_!=null&&t.matches(a.m_20148_(),tick(),mc.f_91074_.m_20185_(),mc.f_91074_.m_20189_(),a.m_20185_(),a.m_20189_())&&a.m_6084_()&&!a.m_20145_()?t:null;}
 static boolean replacing(LivingEntity a){return track(a)!=null;}
 static int lastFaces, lastFloor; // native QA observation
 // Clip to resource texture's tiles: 8 vertical swatches with 2px padding.
 static void v(VertexConsumer sink,PoseStack.Pose mat,BossSkinPlan.Quad q,BossSkinPlan.V p,int light){
  float u=(p.u()*28+2)/32f,w=(q.mat()*32+p.v()*28+2)/256f;
  int materialLight=q.mat()==6?15728880:q.mat()==3?((light&0xffff0000)|Math.max(light&0xffff,96)):light;
  sink.m_252986_(mat.m_252922_(),p.x(),p.y(),p.z()).m_6122_(255,255,255,255).m_7421_(u,w).m_86008_(655360).m_85969_(materialLight).m_252939_(mat.m_252943_(),q.nx(),q.ny(),q.nz()).m_5752_();
 }
 static void turn(PoseStack s,float x,float y,float z){s.m_252781_(new Quaternionf().rotationXYZ(x,y,z));}
 static float gait(float t,float velocity){return (float)Math.sin(t*.54)*Math.min(1,velocity/.16f)*.5f;}
 static void drawPart(PoseStack s,VertexConsumer sink,BossSkinPlan.Model m,int id,float t,float speed,PactBossPosePlan.Pose cast,int light){
  s.m_85836_();var p=m.pivots().get(id);s.m_252880_(p.x(),p.y(),p.z());
  float walk=gait(t,speed),idle=(float)Math.sin(t*.065),swing=(float)Math.cos(t*.12);
  switch(id){
   case 0->turn(s,cast.pitch(),cast.yaw(),cast.roll());
   case 1->turn(s,cast.chest()+idle*.017f,0,walk*.05f);
   case 2->turn(s,cast.head()+idle*.012f,0,swing*.015f);
   case 3->turn(s,cast.left()+walk*.50f,0,.10f-cast.spread());
   case 6->turn(s,cast.right()-walk*.50f,0,-.10f+cast.spread());
   case 4,7->turn(s,-.20f-Math.abs(walk)*.4f-Math.abs(id==4?cast.left():cast.right())*.35f,0,0);
   case 9->turn(s,-walk,0,-.035f);case 12->turn(s,walk,0,.035f);
   case 10->turn(s,Math.max(0,walk)*.70f,0,0);case 13->turn(s,Math.max(0,-walk)*.70f,0,0);
   case 11,14->turn(s,-Math.abs(walk)*.12f,0,0);
   case 15->turn(s,-idle*.03f+walk*.10f,0,swing*.035f);
   case 16->turn(s,.06f+Math.abs(walk)*.30f+swing*.06f,0,walk*.07f);
   case 17->turn(s,walk*.07f,0,walk*.04f);
   case 18->turn(s,0,idle*.12f+cast.spread()*.40f,-.06f+swing*.09f);
   case 19->turn(s,0,-idle*.12f-cast.spread()*.40f,.06f-swing*.09f);
   default -> {float wave=(float)Math.sin(t*.15+id*.57f);
    switch(p.flex()){
     case 1,2->turn(s,wave*.04f+walk*.07f,0,wave*.035f);
     case 3,4->turn(s,p.parent()%2==0?-.08f: .08f,0,wave*.009f);
     case 5->turn(s,walk*.17f+wave*.04f,0,walk*.025f);
     case 6,7->turn(s,.03f+Math.abs(walk)*.13f+wave*.06f,0,walk*.035f);
     case 8->turn(s,0,wave*.065f,cast.spread()*.05f+wave*.025f);
    }
   }
  }
  for(var q:m.parts().get(id)){var mat=s.m_85850_();v(sink,mat,q,q.a(),light);v(sink,mat,q,q.b(),light);v(sink,mat,q,q.c(),light);v(sink,mat,q,q.d(),light);}
  for(int j:m.children().get(id))drawPart(s,sink,m,j,t,speed,cast,light);
  s.m_85849_();
 }
 public static boolean render(Entity entity,double x,double y,double z,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  if(!(entity instanceof LivingEntity actor))return false;
  var track=track(actor);if(track==null)return false;
  var model=BossSkinPlan.get(track.floor());var tex=TEXTURES[BossSkinPlan.skin(track.floor())];
  var sink=buffers.m_6299_(RenderType.m_110473_(tex));
  float t=actor.f_19797_+partial;
  var motion=actor.m_20184_();float velocity=(float)Math.hypot(motion.f_82479_,motion.f_82481_);
  var cast=PactBossFxClient.actorPose(actor,partial);
  float height=Math.max(.5f,Math.min(7f,actor.m_20206_()))/1.04f;
  pose.m_85836_();pose.m_252880_((float)x,(float)y,(float)z);float yaw=actor.f_20884_+(float)Math.IEEEremainder(actor.f_20883_-actor.f_20884_,360)*partial;
  pose.m_252781_(new Quaternionf().rotationY((float)Math.toRadians(-yaw)));
  pose.m_252880_(0,cast.lift()*height,0);pose.m_85841_(height*cast.width(),height*cast.height(),height*cast.width());
  drawPart(pose,sink,model,0,t,velocity,cast,light);pose.m_85849_();
  lastFaces=model.faces().size();lastFloor=track.floor();return true;
 }
 private PactBossSkinClient(){}
}
