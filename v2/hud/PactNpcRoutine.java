package vn.isekai;

import java.util.function.Predicate;

/** Motion requested by a resident's job, never triggered by a passerby's position. */
final class PactNpcRoutine {
 static final int GREETING_TICKS=36;
 record Point(double x,double z) {
  Point plus(Point other){return new Point(x+other.x,z+other.z);}
  double distance(Point other){return Math.hypot(x-other.x,z-other.z);}
 }
 record Frame(Point point,float yaw,boolean greeting){}
 static final Point HOME=new Point(0,0);
 // Kitchen, fish, orchard, post, bell, lake, stars, tea, seedlings, pilot.
 private static final Point[][] LEGACY={
  path(.85,0,1.55,.25),path(.85,0,1.70,0),path(-.85,0,-1.65,.30),path(0,.85,-.20,1.90),
  path(-.65,0,-1.25,0),path(-.85,0,-1.7,.15),path(-.65,0,-1.45,-.15),path(.90,0,1.60,-.20),
  path(0,.70,.35,1.35),path(-.75,0,-1.90,.15)
 };
 private static final Point[][] VALE={
  path(-.75,0,-1.20,.55),path(.75,0,1.45,.45),path(0,-.75,1.25,-1.2),path(.75,0,1.4,.1),
  path(-.75,0,-1.50,-.2),path(0,-.8,-.7,-1.2),path(0,-.65,.65,-1.15),path(0,-.7,.8,-1.1),
  path(.7,0,1.6,.15),path(0,-.8,-.5,-1.6)
 };
 private static Point[] path(double x,double z,double w,double v){return new Point[]{HOME,new Point(x,z),new Point(w,v),new Point(x,z)};}
 static Point[] route(int id,boolean vale){return (vale?VALE:LEGACY)[id].clone();}
 static Point task(int id,boolean vale,long time,int period){
  if(period==3)return HOME;
  int duration=75+8*id+(period==1?0:16);
  int slot=(int)Math.floorMod(Math.floorDiv(time+39L*id,duration),4);
  return (vale?VALE:LEGACY)[id][slot];
 }
 static Point caravan(long time,int period){
  return period!=3&&Math.floorMod(Math.floorDiv(time,90),2)==1?new Point(-1.4,0):HOME;
 }
 static float toward(Point from,Point to){return (float)Math.toDegrees(Math.atan2(from.x-to.x,to.z-from.z));}
 static float wrap(float yaw){return ((yaw+180)%360+360)%360-180;}
 static float turn(float current,float wanted,float max){
  return wrap(current+Math.max(-max,Math.min(max,wrap(wanted-current))));
 }
 static final class Motion {
  private Point visitor;
  private long until=Long.MIN_VALUE;
  void greet(Point visitor,long now){this.visitor=visitor;until=now+GREETING_TICKS;}
  Frame update(Point current,Point target,float yaw,long now,double stride,float degrees,Predicate<Point> walkable){
   if(visitor!=null&&now<until&&until-now<=GREETING_TICKS){
    return new Frame(current,current.distance(visitor)<.04?yaw:turn(yaw,toward(current,visitor),degrees),true);
   }
   visitor=null;
   double d=current.distance(target);
   if(d<.005)return new Frame(current,yaw,false);
   double fraction=Math.min(1,stride/d);
   var next=new Point(current.x+(target.x-current.x)*fraction,current.z+(target.z-current.z)*fraction);
   return walkable.test(next)?new Frame(next,turn(yaw,toward(current,target),degrees),false):new Frame(current,yaw,false);
  }
 }
}
