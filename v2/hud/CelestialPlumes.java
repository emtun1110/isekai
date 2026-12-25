package vn.isekai;
import java.util.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/** Render-only articulated wing fans. Dimensions are in model pixels. */
public final class CelestialPlumes {
 private record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz,int rgb,boolean lit){}
 private static final ResourceLocation[] atlas=new ResourceLocation[13];
 private static final List<List<Vertex>> fans=new ArrayList<>();
 private static final int WHITE=1,SILVER=0,BLUE=2,GOLD=4,PALE=5,ICE=8,CORE=9;
 static {
  fans.add(List.of());
  for(int g=1;g<=12;g++){
   atlas[g]=new ResourceLocation("isekai","textures/item/gear/f25_b"+g+".png");
   fans.add(create(g));
  }
 }
 private static void point(List<Vertex> out,double x,double y,double z,int m,double u,double v,int color,double nx,double ny,double nz){
  out.add(new Vertex((float)x/16,(float)y/16,(float)z/16,(float)((m%4+u)*.25),(float)((m/4+v)*.25),(float)nx,(float)ny,(float)nz,color,m==CORE||m==ICE));
 }
 // A long tapered lozenge, with two bevels on each side of the central ridge.
 private static void facet(List<Vertex> out,double x,double y,double X,double Y,double w,double z,int m,int edge){
  double dx=X-x,dy=Y-y,h=Math.hypot(dx,dy),nx=-dy/h*w,ny=dx/h*w;
  double a=x+dx*.35,b=y+dy*.35;
  for(int face:new int[]{1,-1})for(int s:new int[]{-1,1}){
   int tint=s==1?0xe1eafa:0xffffff;
   int mat=s==1?m:edge;
   // The diagonal cross product gives each bevel its own outward normal.
   // Both faces receive real lighting; mirror X again in render().
   double rise=face*Math.min(w*.55,.48);
   double vx=dy*rise,vy=-dx*rise,vz=dx*(-s*ny)-dy*(-s*nx);
   double len=Math.sqrt(vx*vx+vy*vy+vz*vz),dir=Math.copySign(1,face*vz);
   vx=vx*dir/len;vy=vy*dir/len;vz=vz*dir/len;
   point(out,x,y,z,mat,.5,.08,tint,vx,vy,vz);
   point(out,a+s*nx,b+s*ny,z,mat,.09,.38,tint,vx,vy,vz);
   point(out,X,Y,z,mat,.5,.94,tint,vx,vy,vz);
   point(out,a,b,z+rise,mat,.89,.38,tint,vx,vy,vz);
  }
 }
 private static List<Vertex> create(int g){
  var out=new ArrayList<Vertex>();boolean high=g>=9;
  int count=6+(g-1)/4;
  double span=15+g*.75;
  for(int i=0;i<count;i++){
   double t=i/(count-1.0),x=2+t*span*.64,y=1.3-7*t,z=.10*i;
   double X=3.7+t*(span-1)+3.6*Math.sin(Math.PI*t),Y=18-20*t-10*Math.pow(t,4);
   double w=2.72-.72*t;
   double dx=X-x,dy=Y-y;
   // Second swept vane with a slender gold leading edge.
   double ax=x+dx*.56,ay=y+dy*.56;
   facet(out,ax,ay,X+1.1*t,Y+1.65*(1-t),w*.60,z-.31,SILVER,PALE);
   facet(out,x,y,X,Y,w,z,SILVER,WHITE);
   facet(out,x,y,X-.38,Y-.74,w*.77,z+.34,BLUE,i%2==0?SILVER:WHITE);
   facet(out,x,y,X,Y,.15,z+.73,g>=5?GOLD:SILVER,PALE);
   if(g>=5)facet(out,x-.3,y-.45,x+(X-x)*.78,y+(Y-y)*.76,1.42,z+.91,BLUE,ICE);
   if(high){
    facet(out,x+.17,y+.14,x+dx*.76+.14,y+dy*.76+.14,.19,z+1.42,PALE,GOLD);
    facet(out,x+dx*.52,y+dy*.52,x+dx*.76,y+dy*.76,.47,z+1.57,ICE,CORE);
   }
   if(high)facet(out,x,y,x+(X-x)*.55,y+(Y-y)*.55,.21,z+1.32,CORE,ICE);
  }
  double tip=span*.63;
  facet(out,-.6,2,tip+3,-8.2,1.48,1.91,GOLD,PALE);
  facet(out,.1,2.2,tip+2.2,-7.6,.81,2.39,BLUE,ICE);
  for(int j=0;j<3;j++){
   double x=1.5+j*2.35,y=.66-j*1.53;
   facet(out,x,y,x+3,-5.4-j*1.76,.99,2.63,WHITE,SILVER);
   facet(out,x,y,x+3,-5.4-j*1.76,.19,2.94,GOLD,PALE);
  }
  if(high){
   facet(out,1,1,5.6,19.1,1.04,1.8,BLUE,GOLD);
   facet(out,5.6,17,5.6,21,.76,1.9,ICE,CORE);
   facet(out,2,1,span+1,-4,.20,2.1,GOLD,PALE);
   facet(out,span+1,-5.4,span+1,-2.2,.56,2.18,ICE,CORE);
  }
  if(g==12){
   for(int i=0;i<8;i++){
    double a=i*Math.PI/4,b=a+Math.PI/4;
    facet(out,5.3+3*Math.cos(a),-1.2+3*Math.sin(a),5.3+3*Math.cos(b),-1.2+3*Math.sin(b),.24,3.16,GOLD,PALE);
   }
  }
  if(g>=9){
   for(int i=0;i<4;i++){
    double a=i*Math.PI*.5,dx=3.56*Math.cos(a),dy=3.56*Math.sin(a);
    facet(out,5.3,-1.2,5.3+dx,-1.2+dy,.34,3.65,PALE,GOLD);
   }
   facet(out,span*.81,-4.78,span*.81,.33,.085,2.58,PALE,GOLD);
   facet(out,span*.81,-.86,span*.81,1.36,.47,2.67,ICE,CORE);
  }
  facet(out,5.3,-4.4,5.3,2.5,1.88,3.3,GOLD,PALE);
  facet(out,5.3,-3.94,5.3,1.54,1.31,3.81,ICE,CORE);
  if(g>=9){
   facet(out,5.3,-3.54,5.3,1.36,.54,4.5,CORE,CORE);
   facet(out,3.28,-1.85,7.32,-1.85,.24,4.54,ICE,CORE);
   facet(out,.15,.3,.15,5.52,1.09,3.78,GOLD,PALE);
   facet(out,.15,.72,.15,4.65,.61,4.22,ICE,CORE);
  }
  return List.copyOf(out);
 }
 // Render-only, per-entity motion. Weak keys prevent a world change or a remote
 // player leaving from retaining player objects. No tick, physics or network hook.
 static final class Motion {
  private float lastAge,lastYaw;
  float fold,glide,gait,bank,airspeed;
  private boolean ready;
  private static float cap(float x,float lo,float hi){return Math.max(lo,Math.min(hi,x));}
  private static float chase(float from,float to,float dt,float rate){
   return from+(to-from)*(float)(1-Math.exp(-dt*rate));
  }
  void update(float age,float yaw,boolean crouch,boolean fly,float walk,float speed,boolean sprint){
   if(!Float.isFinite(age))return;
   if(!Float.isFinite(yaw))yaw=ready?lastYaw:0;
   if(!Float.isFinite(walk))walk=0;if(!Float.isFinite(speed))speed=0;
   float f=fly?0:crouch?1:0,g=fly?1:0;
   float moving=cap(Math.max(walk,speed*(fly?.55f:3.3f))+(sprint?.18f:0),0,1);
   float air=fly?cap(speed/1.25f,0,1):0;
   if(!ready||age<lastAge||age-lastAge>20){
    ready=true;lastAge=age;lastYaw=yaw;fold=f;glide=g;gait=moving;bank=0;airspeed=air;return;
   }
   float dt=cap(age-lastAge,0,4);if(dt==0)return;
   float turn=(float)Math.IEEEremainder(yaw-lastYaw,360.0);
   float tilt=cap(turn/(dt*23f),-1,1)*(fly?1:.32f);
   fold=chase(fold,f,dt,.32f);glide=chase(glide,g,dt,.26f);
   gait=chase(gait,moving,dt,.23f);bank=chase(bank,tilt,dt,.20f);
   airspeed=chase(airspeed,air,dt,.17f);lastAge=age;lastYaw=yaw;
  }
 }
 private static final Map<LivingEntity,Motion> motion=new WeakHashMap<>();
 private static float mix(float a,float b,float t){return a+(b-a)*t;}
 public static boolean render(LivingEntity entity,ItemStack x,PoseStack pose,MultiBufferSource buffers,int light,float age,float walk,float stride){
  if(!(entity instanceof net.minecraft.client.player.AbstractClientPlayer p))return false;
  if(p.m_108562_()&&p.m_108563_()!=null||p.m_108555_()&&p.m_108561_()!=null&&p.m_36170_(net.minecraft.world.entity.player.PlayerModelPart.CAPE))return false;
  int g=PactGearIdentity.tower(x);
  if(g<1||g>12||PactGearAffixes.family(x)!=25)return false;
  if(p.m_20145_()||PactShadowVeilClient.hidden(p))return true;
  boolean fly=p.m_21255_(),crouch=p.m_6144_();
  var velocity=p.m_20184_();float speed=(float)Math.hypot(velocity.f_82479_,velocity.f_82481_);
  var m=motion.computeIfAbsent(p,key->new Motion());m.update(age,p.m_146908_(),crouch,fly,walk,speed,p.m_20142_());
  float fold=m.fold*(1-m.glide),glide=m.glide;
  var v=net.minecraft.client.renderer.entity.ItemRenderer.m_115184_(buffers,RenderType.m_110473_(atlas[g]),false,x.m_41790_());
  // Gentle idle breathing, stride-linked stagger, and bank into turns; velocity
  // opens the wing fan on a glide, without changing the player's actual flight.
  float cinematic=CelestialFxMotion.effective(CelestialFxSettings.get().motion(),PactGearClient.density())==2?1.55f:1f;
  float beat=cinematic*(float)Math.sin(age*.094+p.m_19879_()*.4)*(.045f+m.gait*.068f)*(1-.77f*glide);
  for(int s=-1;s<=1;s+=2){
   float step=(float)Math.sin(stride*.65+s*Math.PI*.45)*m.gait*(1-glide)*.035f*cinematic;
   float yaw=mix(mix(.63f,.98f,fold),.12f-.07f*m.airspeed,glide)+beat+step;
   float pitch=mix(.08f,.52f,fold)-.035f*m.airspeed*glide;
   float roll=s*mix(.17f+beat*.45f+step,-.22f,glide)+m.bank*(.07f+.15f*glide)*cinematic;
   // A subtle, continuous flex of the outer vanes makes a turn read as motion
   // rather than a rigid accessory. Differing left/right flex is intentional.
   float flex=(beat*.55f+step*.65f+s*m.bank*.065f*glide+m.airspeed*.026f)* (1-.65f*fold)*cinematic;
   var fit=CelestialWingFit.resolve(fold,glide);
   pose.m_85836_();
   pose.m_252880_(s*fit.x(),fit.y(),fit.z());
   pose.m_252781_(new Quaternionf().rotationXYZ(pitch,-s*yaw,roll));
   pose.m_85841_(fit.sx(),fit.sy(),fit.sz());
   var mat=pose.m_85850_();
   for(var a:fans.get(g)){
    float w=Math.min(1,Math.max(0,a.x/1.65f));float bend=flex*w*w+(float)Math.sin(age*.13-w*2.2)*w*w*.018f*(1-fold)*(1-glide);
    float slope=2*flex*w/1.65f+(float)(2*w*Math.sin(age*.13-w*2.2)-2.2*w*w*Math.cos(age*.13-w*2.2))*.018f*(1-fold)*(1-glide)/1.65f;
    v.m_252986_(mat.m_252922_(),s*a.x,a.y,a.z+bend).m_6122_(a.rgb>>16,(a.rgb>>8)&255,a.rgb&255,255)
     .m_7421_(a.u,a.v).m_86008_(655360).m_85969_(a.lit&&g>=9?15728880:light).m_252939_(mat.m_252943_(),s*(a.nx-slope*a.nz),a.ny,a.nz).m_5752_();
   }
   pose.m_85849_();
  }
  return true;
 }
}
