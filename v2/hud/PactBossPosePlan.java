package vn.isekai;
/** Pure visual choreography. Angles are in radians, shifts normalized to
 * model height. No attack, movement, hitbox, phase or data authority. */
final class PactBossPosePlan {
 record Pose(float pitch,float yaw,float roll,float lift,float width,float height,float head,float chest,float left,float right,float spread){}
 static final Pose REST=new Pose(0,0,0,0,1,1,0,0,0,0,0);
 private static double clamp(double n){return Math.max(0,Math.min(1,n));}
 private static double ease(double n){n=clamp(n);return n*n*(3-2*n);}
 private static double pulse(double t,double start,double peak,double end){
  return t<=peak?ease((t-start)/(peak-start)):1-ease((t-peak)/(end-peak));
 }
 static Pose sample(int floor,int phase,int type,int move,int stage,double eventAge,double span,double tick,double velocity,int motion){
  if(motion<=0||!Double.isFinite(eventAge+span+tick+velocity)||span<=0)return REST;
  int family=Math.floorMod((floor-5)/5,10),style=Math.floorMod(type*14+move,5);
  double amp=(motion==1?.52:1)*(1+Math.min(4,Math.max(0,(phase-1)/5))*.055);
  double gait=clamp(velocity/.18), idle=Math.sin(tick*(.065+family*.004)+family*.6);
  double pitch=.018*idle+.027*gait, yaw=.012*Math.cos(tick*.073+family), roll=.019*Math.sin(tick*.09+family);
  double lift=.007*idle, width=1+.010*idle, height=1+.015*idle, head=-.025*idle, chest=.022*idle;
  double left=.04*idle,right=-.04*idle,spread=.012*idle;
  if(eventAge>=0&&eventAge<span&&stage>=0&&stage<=5){
   double t=clamp(eventAge/span),sign=(move+family)%2==0?1:-1;
   double winding=stage==0?ease(t*2.2):stage==1?1:stage==2?1-ease(t/.14):0;
   if(winding>0){
    pitch-=.09*winding;roll-=sign*.045*winding;lift-=.013*winding;height-=.045*winding;width+=.04*winding;
    chest-=.08*winding;head+=.09*winding;
    left-=winding*switch(style){case 1->.32;case 2->.78;case 3->.49;case 4->.27;default->.68;};
    right-=winding*switch(style){case 1->.85;case 2->.30;case 3->.47;case 4->.92;default->.72;};
    spread+=winding*(style==3?.16:style==4?.38:.30);yaw+=sign*.07*winding;
   }
   if(stage==2){
    // A fast impact with slower follow-through and recovery; one pose per
    // actual published cast, not an independently guessed attack.
    double hit=pulse(t,0,.15,.73),wake=(1-ease(t))*hit;
    pitch+=(style==2?.09:.15)*hit;roll+=sign*.085*hit;
    yaw+=sign*.11*hit;lift+=.022*pulse(t,0,.16,.54);height-=.045*hit;width+=.045*hit;
    chest+=.09*hit;head-=.11*hit;left+=.35*hit-.33*wake;right+=.48*hit-.42*wake;spread-=.13*hit;
   }else if(stage>=3){
    // Phase change opens body/arms. Stagger visibly folds in and steadies.
    double surge=pulse(t,0,.30,1);
    if(stage==5){pitch+=.13*surge;height-=.055*surge;lift-=.024*surge;chest+=.12*surge;head-=.10*surge;left+=.30*surge;right+=.30*surge;}
    else {pitch-=.10*surge;height+=.045*surge;lift+=.020*surge;width+=.035*surge;head+=.06*surge;left-=.72*surge;right-=.72*surge;spread+=.28*surge;}
   }
  }
  return new Pose((float)(amp*pitch),(float)(amp*yaw),(float)(amp*roll),(float)(amp*lift),
   (float)(1+(width-1)*amp),(float)(1+(height-1)*amp),(float)(amp*head),(float)(amp*chest),
   (float)(amp*left),(float)(amp*right),(float)(amp*spread));
 }
 private PactBossPosePlan(){}
}
