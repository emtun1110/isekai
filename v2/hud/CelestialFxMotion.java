package vn.isekai;

/** Pure, render-only choreography. No packet, hitbox, additional particle
 * or vertex budget. Sub-frame animation clips the existing calibrated mesh. */
final class CelestialFxMotion {
 static int effective(int choice,int density){return Math.max(0,Math.min(Math.min(2,choice),2-Math.max(0,Math.min(2,density))));}
 static int lifetime(int motion){return motion==2?12:8;}
 static double clamp(double x){return Math.max(0,Math.min(1,x));}
 static double smooth(double x){x=clamp(x);return x*x*(3-2*x);}
 static double progress(double age,int motion){if(!Double.isFinite(age))return 0;return smooth(age/(motion==2?4.0:2.5));}
 static PactGearFxPlan.Vertex lerp(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,double t){t=clamp(t);int w=(int)Math.round(t*255);return new PactGearFxPlan.Vertex(a.x()+(b.x()-a.x())*t,a.y()+(b.y()-a.y())*t,a.z()+(b.z()-a.z())*t,PactGearFxPlan.mix(a.color(),b.color(),w,255),(float)(a.alpha()+(b.alpha()-a.alpha())*t));}
 static PactGearFxPlan.Vertex tint(PactGearFxPlan.Vertex v,double alpha,double flash){
  return new PactGearFxPlan.Vertex(v.x(),v.y(),v.z(),PactGearFxPlan.mix(v.color(),0xfff0be,(int)(clamp(flash)*5),10),(float)clamp(v.alpha()*alpha));
 }
 /** Existing a->b and d->c edges are clipped in their own plane. Never
  * displace the effect beyond the server-authorized starting geometry. */
 static PactGearFxPlan.Quad sample(PactGearFxPlan.Quad q,int index,int count,double age,int motion){
  if(q==null||index<0||index>=count||!Double.isFinite(age)||age<0||age>=lifetime(motion))return null;
  double life=lifetime(motion),p=age/life,fade=motion==0?1-p:1-smooth((p-.29)/.71);
  if(motion==0)return new PactGearFxPlan.Quad(tint(q.a(),fade,0),tint(q.b(),fade,0),tint(q.c(),fade,0),tint(q.d(),fade,0));
  double head=progress(age+.33,motion)*count,local=clamp(head-index);
  if(local<=0)return null;
  double wave=1-Math.min(1,Math.abs(head-index-1)/Math.max(1,count*.20));
  double glow=motion==2?Math.max(0,wave*.8+.14*(1-p)):wave*.4;
  var a=tint(q.a(),fade*(.85+.15*wave),glow*.35);
  var b=tint(lerp(q.a(),q.b(),local),fade,glow);
  var c=tint(lerp(q.d(),q.c(),local),fade,glow*.65);
  var d=tint(q.d(),fade*(.85+.15*wave),glow*.25);
  return new PactGearFxPlan.Quad(a,b,c,d);
 }
 static double cycle(double age,double period){return !Double.isFinite(age)||!Double.isFinite(period)||period<=0?0:((age%period)+period)%period;}
 private CelestialFxMotion(){}
}
