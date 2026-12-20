package vn.isekai;

import java.util.*;
import static vn.isekai.PactNpcRoutine.*;

final class NpcRoutineCheck {
 static void check(boolean test,String message){if(!test)throw new AssertionError(message);}
 static boolean equal(double a,double b){return Math.abs(a-b)<0.00001;}
 public static void main(String[]args){
  var paths=new HashSet<String>();
  for(int id=0;id<10;id++){
   paths.add(Arrays.toString(route(id,false)));
   for(var p:route(id,false))check(Math.hypot(p.x(),p.z())<=2.01,"legacy patrol remains near mission anchor");
  }
  check(paths.size()==10,"ten residents have distinct routes");
  check(!Arrays.equals(route(3,false),route(3,true)),"each settlement has separate waypoints");
  check(!caravan(100,1).equals(HOME)&&caravan(100,3).equals(HOME),"caravan patrols by day and rests at night");
  var n=new Motion();
  var player=new Point(4,0);
  var home=new Point(0,0);
  var work=new Point(0,1);
  var a=n.update(home,work,179f,100,.075,20,p->true);
  check(equal(a.point().z(),.075)&&equal(a.yaw(),159),"small bounded movement and eased turn");
  check(!a.greeting(),"passive proximity never creates greeting");
  n.greet(player,100);
  var b=n.update(a.point(),work,a.yaw(),105,.075,20,p->true);
  check(b.point().equals(a.point())&&b.greeting(),"click attention holds position");
  check(b.yaw()>a.yaw(),"turn shortest way toward player");
  var c=n.update(b.point(),work,b.yaw(),100+GREETING_TICKS,.075,20,p->true);
  check(c.point().z()>b.point().z()&&!c.greeting(),"resume exactly after greeting");
  var d=n.update(c.point(),work,c.yaw(),200,.075,20,p->false);
  check(d.point().equals(c.point()),"no walking into blocked space");
  check(equal(turn(179,-179,12),-179),"turn wraps at the seam");
  check(equal(toward(home,new Point(0,1)),0)&&equal(toward(home,new Point(1,0)),-90),"world-facing Minecraft yaw");
  System.out.println("MAY DAO NPC ROUTINE PASS");
 }
}
