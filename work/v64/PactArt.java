package vn.isekai;
import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;

final class PactArt {
 static final Map<UUID,PactArt> active=new LinkedHashMap<>();
 static final String[] colors=list("crit|sweep_attack|wax_on|flame|snowflake|portal|reverse_portal|spore_blossom_air|enchanted_hit|crit|happy_villager|end_rod|heart|note|electric_spark|soul|soul_fire_flame|glow");
 final ServerPlayer player;final Vec3 origin,to;final int branch,shape;final boolean ult,linked;int age;
 PactArt(ServerPlayer p,int branch,int shape,boolean fin,boolean combo,Vec3 target){
  this.player=p;this.branch=branch;this.shape=shape;ult=fin;linked=combo;
  origin=p.m_20182_().m_82520_(0,1,0);
  to=target==null?origin.m_82549_(p.m_20154_().m_82490_(4)):target.m_82520_(0,1,0);
 }
 static final int[][] motions={
  {0,1,3,2,4},{7,3,4,0,11},{2,7,0,4,11},
  {5,6,2,7,10},{2,6,5,3,8},{8,9,10,8,9}
 };
 static void play(ServerPlayer p,int b,int k,boolean fin,boolean combo,Vec3 target){
  p.m_6674_(InteractionHand.MAIN_HAND);
  if(!busy){
   if(b<3||b>=6&&b<=8)PactWire.move(p,motions[b<3?b:b-3][fin?4:k]);
   String sound=list("force_impact|entity.dead_king.attack_swing|force_impact|magic_spell_reverse_3|ice_impact|abyssal_teleport|dark_spell_02|dark_magic_buff_03_custom_1|entity.dead_king.attack_swing|magic_arrow_release|magic_arrow_charge|magic_arrow_release|magic_spell_reverse_3|arial_summoning_5_custom_1|force_impact|dark_spell_02|heartstop_cast|lightning_lance_cast")[b];
   Isekai.cmd(p,"playsound irons_spellbooks:"+sound+" player @s ~ ~ ~ 0.45 "+(fin?"0.85":"1.15"));
  }
  if(!busy&&active.size()<16)active.put(id(p),new PactArt(p,b,k,fin,combo,target));
 }
 static void dot(ServerPlayer q,String kind,Vec3 at){
  var particle=ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft",kind));
  if(particle instanceof SimpleParticleType a)q.m_284548_().m_8624_(q,a,false,at.f_82479_,at.f_82480_,at.f_82481_,1,0,0,0,0);
 }
 // Six families of motion. Branch selects handedness, sweep and speed.
 Vec3 path(double t,int j,int count){
  double u=(j+.5)/count,turn=branch%3==1?-1:1;
  double angle=2*Math.PI*(turn*t*(1+.25*(branch%3))+u)+shape*.6;
  double c=Math.cos(angle),s=Math.sin(angle),r=(linked?1.4:1)*(.45+.2*shape);
  double dx=to.f_82479_-origin.f_82479_,dz=to.f_82481_-origin.f_82481_;
  double yaw=Math.atan2(dz,dx),arc=yaw+turn*(t*3.6-1.8)+u*.45;
  Vec3 mid=origin.m_165921_(to,t);
  if(ult){
   double radius=(1.2+branch%3*.45)*Math.sin(t*Math.PI);
   double rise=branch/3==4?3*t:3*(1-t);
   return switch(branch/3){
    case 0 -> origin.m_82520_(Math.cos(arc+u*2)*3,1.5-2*t,Math.sin(arc+u*2)*3);
    case 1 -> to.m_82520_(radius*c,rise+.25*Math.sin(2*angle),radius*s);
    case 2 -> to.m_82520_((2*t-1)*2,(j%2==0?1:-1)*(2*t-1)+.1*j,s*.4);
    case 3 -> to.m_82520_(c*(1+u),4*(1-t),s*(1+u));
    case 4 -> origin.m_82520_((1+2*t)*c,rise-1,(1+2*t)*s);
    default -> to.m_82520_(c*(2-t),3*t-1,s*(2-t));
   };
  }
  return switch(branch/3){
   case 0 -> origin.m_82520_(Math.cos(arc)*(1+r+u),(.5-t)*(branch%3+1),Math.sin(arc)*(1+r+u));
   case 1 -> mid.m_82520_(c*r*(1-t),Math.sin(t*Math.PI)*(1+shape*.3)+s*r*(1-t),s*r*(1-t));
   case 2 -> mid.m_82520_(Math.cos(yaw+Math.PI/2)*c*r,(u-.5)*1.6,Math.sin(yaw+Math.PI/2)*c*r);
   case 3 -> mid.m_82520_(-Math.sin(yaw)*c*r*(1-t),.6*Math.sin(Math.PI*t)+s*.15,Math.cos(yaw)*c*r*(1-t));
   case 4 -> origin.m_82520_(c*(.5+t*2*r),- .8+1.6*t,s*(.5+t*2*r));
   default -> to.m_82520_(c*r*(2-t),2.8*t-.7,s*r*(2-t));
  };
 }
 static void animate(){
  if(active.isEmpty())return;
  if(busy){active.clear();return;}
  int left=180;
  for(var it=active.values().iterator();it.hasNext();){
   var a=it.next();var p=a.player;
   if(!free(p)||p.m_20182_().m_82554_(a.origin)>26||++a.age>(a.ult?10:6)){it.remove();continue;}
   double t=a.age/(a.ult?10d:6d);
   if(left<=0)continue;
   for(var q:all()){
    if(left<=0)break;
    if(!near(p,q,20))continue;
    boolean reduced=n(q,"fps")==1;if(reduced&&p!=q)continue;
    int count=reduced?1:a.ult?8:a.linked?6:4;
    for(int j=0;j<count&&left>0;j++,left--){
     Vec3 point=a.path(t,j,count);
     dot(q,a.linked&&j==0?"end_rod":colors[a.branch],point);
    }
   }
  }
 }
}
