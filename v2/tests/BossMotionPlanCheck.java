package vn.isekai;
import java.util.*;
public final class BossMotionPlanCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static boolean near(double a,double b){return Math.abs(a-b)<1e-8;}
 public static void main(String[] args){
  Set<PactBossMotionPlan.Profile> unique=new HashSet<>();
  int strafes=0,retreats=0;
  for(int signature=0;signature<10;signature++){
   var p=PactBossMotionPlan.profile(signature);
   check(unique.add(p),"distinct movement profile "+signature);
   check(p.refresh()>=8&&p.refresh()<=20,"bounded path refresh");
   check(p.turn()>=6&&p.turn()<=16,"bounded rotation");
   check(p.rotation()>=80&&p.rotation()<=120,"bounded focus dwell");
   check(PactBossMotionPlan.mode(p,true,false,30,true,0,0)==PactBossMotionPlan.Mode.HOLD,"windup");
   check(PactBossMotionPlan.mode(p,false,false,30,true,0,0)==PactBossMotionPlan.Mode.SEARCH,"no visible player");
   check(PactBossMotionPlan.mode(p,false,true,30,true,0,0)==PactBossMotionPlan.Mode.CHASE,"far player");
   check(PactBossMotionPlan.mode(p,false,true,8,false,2,0)==PactBossMotionPlan.Mode.RECOVER,"blocked navigation");
   int retreat=0,strafe=0,approach=0;
   for(int t=0;t<p.cycle();t++){
    var mode=PactBossMotionPlan.mode(p,false,true,1.6,true,0,t);
    if(mode==PactBossMotionPlan.Mode.RETREAT)retreat++;
    if(mode==PactBossMotionPlan.Mode.STRAFE)strafe++;
    if(mode==PactBossMotionPlan.Mode.APPROACH)approach++;
    check(PactBossMotionPlan.pathSpeed(p,mode)>=.55&&PactBossMotionPlan.pathSpeed(p,mode)<=1.04,"speed cap");
   }
   check(retreat+strafe<p.cycle()/3&&approach>p.cycle()/2,"cannot kite indefinitely");
   if(strafe>0)strafes++;if(retreat>0)retreats++;
   var a=PactBossMotionPlan.offset(p,PactBossMotionPlan.Mode.STRAFE,10,0,0,1);
   var b=PactBossMotionPlan.offset(p,PactBossMotionPlan.Mode.STRAFE,10,0,0,-1);
   check(Math.abs(a.x())<1e-8&&near(a.z(),-b.z())&&a.z()>0,"two genuine strafing directions");
   var c=PactBossMotionPlan.offset(p,PactBossMotionPlan.Mode.RETREAT,10,0,0,1);
   check(c.x()<0&&Math.abs(c.z())<1e-8,"retreat is away from player");
   var d=PactBossMotionPlan.offset(p,PactBossMotionPlan.Mode.RECOVER,10,0,0,1);
   check(d.x()>0&&d.z()>0,"recovery goes around obstacle");
   check(Math.hypot(d.x(),d.z())<=p.lateral()+1e-8,"bounded recovery displacement");
  }
  check(strafes>=3&&retreats>=3,"boss families have distinct attack approaches");
  check(near(PactBossMotionPlan.turn(178,-178,8),182),"shortest wrap direction");
  check(near(PactBossMotionPlan.turn(0,90,12),12),"no snap on direction change");
  check(near(PactBossMotionPlan.turn(10,12,15),12),"no overshoot");
  check(near(PactBossMotionPlan.ease(.7,1,.035),.735),"smooth acceleration");
  check(near(PactBossMotionPlan.ease(1,.6,.035),.965),"smooth braking");
  var v=PactBossMotionPlan.limit(3,4,.55);check(near(Math.hypot(v.x(),v.z()),.55),"impulse cap");
  check(PactBossMotionPlan.swept(0,0,1,0,(x,z)->x<1.01),"free path");
  check(!PactBossMotionPlan.swept(0,0,1,0,(x,z)->x<.2||x>.8),"mid-path collision caught");
  check(!PactBossMotionPlan.swept(0,0,3,0,(x,z)->x<2),"room wall crossing caught");
  System.out.println("BOSS MOTION PROFILES 10 PASS");
 }
}
