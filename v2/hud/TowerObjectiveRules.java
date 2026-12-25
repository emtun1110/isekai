package vn.isekai;

/** Shared, deterministic objective calculations; gameplay does not require simultaneous players. */
final class TowerObjectiveRules {
 record Point(int x,int z,double radius){}
 static boolean peace(TowerDirector.Objective o){return switch(o.family()){case REST,TREASURE,TRADE,RUNE->true;default->false;};}
 static boolean spatial(TowerDirector.Objective o){return switch(o.family()){
  case ESCORT,BREACH,PROTECT,CAPTURE,COLLAPSE->true;
  case HUNT,BATTLE->o.target()>0;
  default->false;
 };}
 static Point point(TowerDirector.Objective o,int progress,int seed){
  int pad=Math.floorMod(seed,3),turn=Math.max(0,progress);
  return switch(o.family()){
   case PROTECT->o.variant()==0?new Point(0,0,4):new Point(6*(pad-1),3,2);
   case CAPTURE->new Point(6*(Math.floorMod(pad+(o.variant()==0?0:turn/3),3)-1),3,2);
   case ESCORT->{int[] xs={0,-6,-6,0,6,6},zs={0,0,3,6,3,0};int i=Math.floorMod(turn+seed,xs.length);yield new Point(xs[i],zs[i],2);}
   case BREACH->{int i=Math.floorMod(turn+seed,3);yield new Point((i-1)*6,3,2);}
   case HUNT->new Point(6*(pad-1),3,2);
   case BATTLE->new Point(0,0,4);
   case COLLAPSE->o.variant()==0?new Point((turn%2==0?-4:4),0,3):new Point(6*(Math.floorMod(pad+turn,3)-1),3,2);
   default->new Point(0,0,2);
  };
 }
 static boolean near(Point p,double x,double z){return Double.isFinite(x)&&Double.isFinite(z)&&Math.hypot(x-p.x,z-p.z)<=p.radius;}
 static boolean needsTap(TowerDirector.Objective o){return o.family()==TowerDirector.Family.BREACH||o.family()==TowerDirector.Family.HUNT;}
 static boolean needsHold(TowerDirector.Objective o){return o.family()==TowerDirector.Family.PROTECT||o.family()==TowerDirector.Family.CAPTURE;}
 static int core(int integrity,int pressure,boolean defended){
  int damage=8*Math.max(0,Math.min(3,pressure));
  int repair=defended?pressure==0?16:10:0;
  return Math.max(0,Math.min(100,integrity+repair-damage));
 }
 static boolean coreReady(int integrity,int pressure){return integrity>=40&&pressure<=1;}
 static int advance(int progress,int goal,boolean qualifying){return qualifying&&progress<goal?progress+1:Math.min(progress,goal);}
 static boolean done(TowerDirector.Objective o,int progress,int t,boolean clear){
  if(!peace(o)&&!clear)return false;
  if(spatial(o)&&progress<o.target())return false;
  if(o.family()==TowerDirector.Family.SURVIVE||o.family()==TowerDirector.Family.COLLAPSE)return t>=o.seconds();
  return true;
 }
}
