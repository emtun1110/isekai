package vn.isekai;

import java.util.*;
final class BossFxPlanCheck {
 static void ok(boolean v,String s){if(!v)throw new AssertionError(s);}
 static boolean legacy(int move,double x,double z,double ax,double az){
  double radius=x*x+z*z,dist=(x-ax)*(x-ax)+(z-az)*(z-az);
  return switch(move){case 0->radius<25;case 1->radius>36;case 2->Math.abs(x)<2||Math.abs(z)<2;case 3->x>=0;case 4->x<=0;case 5->dist<36;case 6->z>=0;case 7->z<=0;case 8->Math.abs(Math.abs(x)-Math.abs(z))<2;default->radius<9||radius>64;};
 }
 static boolean ritualSafe(int m,double x,double z){double d=x*x+z*z;return switch(m){case 0->d<=36;case 1->d>=49;case 2->Math.abs(x)<=4;case 3->Math.abs(z)<=4;case 4->d>=16&&d<=81;case 5->Math.abs(Math.abs(x)-Math.abs(z))<=2;case 6->Math.abs(x)>=4;case 7->Math.abs(z)>=4;case 8->Math.pow(Math.abs(x)-6,2)+z*z<=12;case 9->x>=2&&z<=-2||x<=-2&&z>=2;case 10->Math.abs(Math.abs(z)-5)<=2;case 11->Math.abs(Math.abs(x)-Math.abs(z))>=3;case 12->Math.abs(x)>=4&&Math.abs(z)>=4;default->d>=36&&d<=81&&Math.abs(x)>1&&Math.abs(z)>1;};}
 static boolean mythSafe(int m,double x,double z,double a,double b){double d=x*x+z*z;return switch(m){case 0->d>25;case 1->d<=25;case 2->Math.abs(x)>2&&Math.abs(z)>2;case 3->Math.hypot(x-a,z-b)>3.5;case 4->Math.hypot(x-5,z)>4&&Math.hypot(x+5,z)>4;case 5->x>=2;case 6->Math.abs(Math.abs(x)-5)>1.5;case 7->d<16||d>49;case 8->Math.abs(Math.abs(x)-Math.abs(z))>2;case 9->Math.abs(z)<=3;case 10->z<=-2;default->Math.hypot(Math.abs(x)-5,Math.abs(z)-5)>3;};}
 static PactBossFxPlan.Scene scene(int type,int move,int stage,int floor){return new PactBossFxPlan.Scene(11,floor,4,7,type,move,stage,128,-49,50,2.7,-1.4,3.1,2.3,60,0x96d4fd,false);}
 public static void main(String[] args){
  Set<List<PactBossFxPlan.Point>> distinct=new HashSet<>();
  for(int kind=0;kind<4;kind++)for(int move=0;move<(kind==0?10:kind==3?12:14);move++){
   var s=scene(kind,move,0,500);
   ok(s.equals(PactBossFxPlan.decode(PactBossFxPlan.encode(s))),"round trip");
   for(double x=-15;x<=15;x+=.5)for(double z=-15;z<=15;z+=.5){
    boolean expected=kind==0?legacy(move,x,z,s.ax(),s.az()):kind==1?!ritualSafe(move,x,z):kind==3?!mythSafe(move,x,z,s.ax(),s.az()):TowerProfiles.danger(new TowerProfiles.Profile("",TowerProfiles.Move.values()[move],TowerProfiles.Hit.STRIKE,0),x,z,s.ax(),s.az(),s.turn(),s.phase());
    ok(PactBossFxPlan.danger(s,x,z)==expected,"exact hitbox "+kind+"/"+move);
   }
   for(double[] player:new double[][]{{0,0},{45,-42},{-25,22},{3,4}}){
    var points=PactBossFxPlan.warning(s,player[0],player[1]);
    ok(!points.isEmpty()&&points.size()<=32,"local warning budget");
    for(var p:points)ok(p.x()>=s.lo()-.5&&p.x()<=s.hi()+.5&&p.z()>=s.lo()-.5&&p.z()<=s.hi()+.5&&p.danger()==PactBossFxPlan.danger(s,p.x(),p.z()),"truthful marker");
   }
   var frame=PactBossFxPlan.frame(s,12);
   ok(frame.size()>8&&frame.size()<=44,"bounded detailed frame");
   distinct.add(frame);
  }
  ok(distinct.size()>=47,"independent boss skill motifs");
  ok(!PactBossFxPlan.frame(scene(0,2,0,500),12).equals(PactBossFxPlan.frame(scene(0,2,2,500),12)),"stages differ");
  ok(!PactBossFxPlan.frame(scene(0,2,2,500),12).equals(PactBossFxPlan.frame(scene(0,2,2,2500),12)),"chapter boss flair");
  ok(PactBossFxPlan.decode("NaN|bogus")==null&&PactBossFxPlan.decode(PactBossFxPlan.encode(scene(0,2,0,500)).replace("|2.7|","|NaN|"))==null,"malformed packets");
  ok(PactBossFxPlan.warningLift(0,0,false)==0&&PactBossFxPlan.warningLift(1,0,false)==0,"safe flat noncolor cue");
  ok(PactBossFxPlan.warningLift(0,0,true)>PactBossFxPlan.warningLift(1,0,true)&&PactBossFxPlan.warningLift(1,0,true)>0&&PactBossFxPlan.warningSize(true)>PactBossFxPlan.warningSize(false),"danger alternating raised cue");
  Object w=new Object();
  int n=0;for(int i=0;i<300;i++)if(PactClientFxBudget.claim(w,1,true))n++;
  int b=0;for(int i=0;i<80;i++)if(PactClientFxBudget.claimBoss(w,1))b++;
  ok(n==240&&b==40,"warning reserved even under full career FX; total <=280");
  ok(PactClientFxBudget.claimBoss(w,2),"boss quota reset");
  System.out.println("BOSS 50 ATTACK SHAPES EXACT WARNING AND SHARED BUDGET PASS");
 }
}
