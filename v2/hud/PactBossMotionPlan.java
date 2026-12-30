package vn.isekai;

/** Game-side locomotion choices. All offsets are proposals: collision/navigation stays server-side. */
final class PactBossMotionPlan {
 enum Mode { HOLD, SEARCH, CHASE, APPROACH, STRAFE, RETREAT, RECOVER }
 /** Movement cadence is deliberately independent of damage, phase timings, or cast anchoring. */
 record Profile(double chase,double close,double lateral,int refresh,int turn,int cycle,int strafe,int retreat,int rotation,
     double threat,double proximity) {}
 record Offset(double x,double z) {}
 @FunctionalInterface interface Free { boolean at(double x,double z); }
 private PactBossMotionPlan(){}
 private static final Profile[] PROFILES={
  // Close hunter; patient sentinel; evasive reaper; measured mage; iron ward; skirmisher;
  // swift spectre; slow frost guard; shadow dancer; relentless tyrant.
  new Profile(1.04,.98,1.8,10,15,84,10,0,110,1.1,1.10),
  new Profile(.94,.86,1.6,16,8,100,0,0,120,1.0,1.25),
  new Profile(1.02,.91,2.3,12,13,88,12,8,100,1.2,.90),
  new Profile(.95,.85,2.5,16,9,100,8,12,105,1.25,.90),
  new Profile(.91,.84,1.7,18,7,108,0,8,120,.95,1.25),
  new Profile(1.04,.96,2.2,10,16,86,14,6,95,1.05,1.10),
  new Profile(1.01,.88,2.7,12,14,94,12,10,90,1.3,.85),
  new Profile(.93,.82,1.9,18,7,110,8,0,120,.90,1.30),
  new Profile(1.00,.90,2.8,12,12,96,14,10,95,1.25,.85),
  new Profile(1.04,.98,2.1,10,10,90,6,0,110,1.15,1.00)
 };
 static Profile profile(int signature){return PROFILES[Math.floorMod(signature,PROFILES.length)];}
 // Stagger routine path refresh between rooms without delaying an initial
 // target change or changing cast/hit/cooldown scheduling.
 static int roomRefresh(Profile p,int room){return p.refresh()+Math.floorMod(room,3);}

 static Mode mode(Profile p,boolean holding,boolean target,double distance,boolean sight,int stalled,long clock){
  if(holding)return Mode.HOLD;
  if(!target)return Mode.SEARCH;
  if(!Double.isFinite(distance))return Mode.SEARCH;
  if(stalled>=2&&distance>3)return Mode.RECOVER;
  if(!sight||distance>6)return Mode.CHASE;
  int cadence=Math.floorMod(clock,p.cycle());
  // Side-steps and back-steps have short, separate windows. Spend the majority in actual melee range.
  if(distance<3.0&&cadence<p.retreat())return Mode.RETREAT;
  if(distance<5.0&&cadence>=p.retreat()&&cadence<p.retreat()+p.strafe())return Mode.STRAFE;
  return Mode.APPROACH;
 }
 static double pathSpeed(Profile p,Mode mode){
  return switch(mode){
   case HOLD,SEARCH -> .55;
   case CHASE -> p.chase();
   case APPROACH -> p.close();
   case STRAFE -> Math.min(.90,p.close());
   case RETREAT -> Math.min(.82,p.close());
   case RECOVER -> Math.min(1.04,p.chase());
  };
 }
 static Offset offset(Profile p,Mode mode,double towardX,double towardZ,int alternate,int direction){
  int sign=direction==0?1:Integer.signum(direction);
  double distance=Math.hypot(towardX,towardZ);
  if(distance<1e-8||!Double.isFinite(distance))return new Offset(0,0);
  double x=towardX/distance,z=towardZ/distance;
  return switch(mode){
   case STRAFE -> new Offset(-z*p.lateral()*sign,x*p.lateral()*sign);
   case RETREAT -> new Offset(-x*p.lateral()*.72,-z*p.lateral()*.72);
   case RECOVER -> {
    double angle=alternate==0?Math.PI*.38:Math.PI*.62;
    double sin=Math.sin(angle)*sign,cos=Math.cos(angle);
    yield new Offset((x*cos-z*sin)*p.lateral(),(z*cos+x*sin)*p.lateral());
   }
   default -> new Offset(x*d(p,distance),z*d(p,distance));
  };
 }
 private static double d(Profile p,double distance){return Math.min(distance,p.lateral());}
 static double ease(double current,double goal,double step){
  return current+Math.max(-step,Math.min(step,goal-current));
 }
 static double turn(double current,double desired,double step){
  double delta=((desired-current)%360+540)%360-180;
  return current+Math.max(-step,Math.min(step,delta));
 }
 static Offset limit(double x,double z,double max){
  double length=Math.hypot(x,z);
  if(!Double.isFinite(length)||max<0)return new Offset(0,0);
  return length<=max?new Offset(x,z):new Offset(x*max/length,z*max/length);
 }
 /** Check the live occupied volume throughout a short path, not merely its endpoint. */
 static boolean swept(double x,double z,double dx,double dz,Free free){
  double length=Math.hypot(dx,dz);
  if(!Double.isFinite(length)||length>6.4)return false;
  int n=Math.max(1,(int)Math.ceil(length/.2));
  for(int i=1;i<=n;i++)if(!free.at(x+dx*i/n,z+dz*i/n))return false;
  return true;
 }
}
