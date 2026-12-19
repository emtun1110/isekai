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
 final ServerPlayer player;final Vec3 origin,to;final int branch,shape;final boolean ult;int age;
 PactArt(ServerPlayer p,int branch,int shape,boolean fin,Vec3 target){
  this.player=p;this.branch=branch;this.shape=shape;ult=fin;
  origin=p.m_20182_().m_82520_(0,1,0);
  to=target==null?origin.m_82549_(p.m_20154_().m_82490_(4)):target.m_82520_(0,1,0);
 }
 static void play(ServerPlayer p,int b,int k,boolean fin,Vec3 target){
  p.m_6674_(InteractionHand.MAIN_HAND);
  if(!busy){
   if(b<3||b>=6&&b<=8)PactWire.move(p,fin?4:k);
   String sound=list("force_impact|entity.dead_king.attack_swing|force_impact|magic_spell_reverse_3|ice_impact|abyssal_teleport|dark_spell_02|dark_magic_buff_03_custom_1|entity.dead_king.attack_swing|magic_arrow_release|magic_arrow_charge|magic_arrow_release|magic_spell_reverse_3|arial_summoning_5_custom_1|force_impact|dark_spell_02|heartstop_cast|lightning_lance_cast")[b];
   Isekai.cmd(p,"playsound irons_spellbooks:"+sound+" player @s ~ ~ ~ 0.45 "+(fin?"0.85":"1.15"));
  }
  if(!busy&&active.size()<16)active.put(id(p),new PactArt(p,b,k,fin,target));
 }
 static void dot(ServerPlayer q,String kind,Vec3 at){
  var particle=ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft",kind));
  if(particle instanceof SimpleParticleType a)q.m_284548_().m_8624_(q,a,false,at.f_82479_,at.f_82480_,at.f_82481_,1,0,0,0,0);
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
    int count=reduced?1:a.ult?7:3;
    for(int j=0;j<count&&left>0;j++,left--){
     double angle=2*Math.PI*(t+j/(double)count)+a.branch*.35,rad=a.ult?1+2*t:.55+t;
     Vec3 point;
     if(a.ult)point=a.to.m_82520_(Math.cos(angle)*rad,3*t-1,Math.sin(angle)*rad);
     else if(a.shape==0)point=a.origin.m_165921_(a.to,t).m_82520_(0,Math.sin(t*Math.PI)*.7,j*.08);
     else if(a.shape==1)point=a.origin.m_82520_(Math.cos(angle)*rad,.35*Math.sin(angle*2),Math.sin(angle)*rad);
     else if(a.shape==2)point=a.to.m_82520_(Math.cos(angle),2-3*t,Math.sin(angle));
     else point=a.origin.m_165921_(a.to,t).m_82520_(Math.cos(angle),Math.sin(angle),0);
     dot(q,colors[a.branch],point);
    }
   }
  }
 }
}
