package vn.isekai;
import java.util.*;
public class BossPose0331Check {
 static void ck(boolean v,String why){if(!v)throw new AssertionError(why);}
 static float[] a(PactBossPosePlan.Pose p){return new float[]{p.pitch(),p.yaw(),p.roll(),p.lift(),p.width(),p.height(),p.head(),p.chest(),p.left(),p.right(),p.spread()};}
 static double diff(PactBossPosePlan.Pose p,PactBossPosePlan.Pose q){double d=0;var aa=a(p);var bb=a(q);for(int i=0;i<aa.length;i++)d=Math.max(d,Math.abs(aa[i]-bb[i]));return d;}
 static PactBossPosePlan.Pose pose(int f,int phase,int move,int stage,double t,int motion){return PactBossPosePlan.sample(f,phase,2,move,stage,t,20,100,.07,motion);}
 public static void main(String[] args){
  int n=0;var motifs=new HashSet<String>();
  for(int f=5;f<=50;f+=5)for(int phase:new int[]{1,5,10,30})for(int move=0;move<14;move++){
   var idle=pose(f,phase,move,6,0,2);
   ck(diff(idle,pose(f,phase,move,6,0,0))>0,"idle breath");
   ck(pose(f,phase,move,1,8,0)==PactBossPosePlan.REST,"motion off");
   ck(diff(pose(f,phase,move,1,19.999,2),pose(f,phase,move,2,0,2))<.01,"continuous release");
   ck(diff(pose(f,phase,move,2,19.999,2),idle)<.01,"recovery to idle");
   var wind=pose(f,phase,move,1,10,2);
   motifs.add(Arrays.toString(a(wind)));
   ck(diff(wind,pose(f,phase,move,2,3,2))>.20,"visible follow-through");
   for(int stage=0;stage<7;stage++)for(double t=0;t<=20;t+=.25){
    var p=pose(f,phase,move,stage,t,2);for(float v:a(p))ck(Float.isFinite(v),"finite");
    ck(Math.abs(p.pitch())<.25&&Math.abs(p.yaw())<.23&&Math.abs(p.roll())<.20&&Math.abs(p.lift())<.05,"bounded body");
    ck(p.width()>.90&&p.width()<1.1&&p.height()>.88&&p.height()<1.12,"bounded visual scale");
    ck(Math.abs(p.left())<1.4&&Math.abs(p.right())<1.4,"bounded arm movement");n++;
   }
  }
  ck(motifs.size()>10,"distinct pose signatures");
  ck(PactBossPosePlan.sample(5,1,0,1,2,Double.NaN,20,0,0,2)==PactBossPosePlan.REST,"invalid safe");
  System.out.println("BOSS POSE PASS "+n+" samples / "+motifs.size()+" motifs / idle, anticipation, release, recovery, phase and low-motion");
 }
}
