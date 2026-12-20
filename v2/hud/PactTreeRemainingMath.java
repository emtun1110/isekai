package vn.isekai;

import static vn.isekai.PactTreeBalance.Stat.*;
import static vn.isekai.PactTreeProtection.basis;

final class PactTreeRemainingMath {
 static double hp(PactTreeBalance.State s){return basis(s,MAX_HEALTH,93)/10_000;}
 static float knockback(PactTreeBalance.State s,float original){
  return original>0&&Float.isFinite(original)?(float)(original*(1-basis(s,KNOCKBACK_RESIST,99)/10_000)):original;
 }
 static boolean direction(double dx,double dz,double x,double z){
  double a=Math.hypot(dx,dz),b=Math.hypot(x,z);
  return a>.05&&b>.05&&Double.isFinite(a)&&Double.isFinite(b)&&(dx*x+dz*z)/(a*b)>.97;
 }
 static boolean inAid(PactTreeBalance.State s,double squared){
  double radius=32*(1+basis(s,AID_RANGE,171)/10_000);
  return squared>1024&&squared<=radius*radius;
 }
 static int cleanseWindow(PactTreeBalance.State s,int seconds){
  double rate=basis(s,CLEANSE_COOLDOWN,195)/10_000;
  return rate<=0||seconds<2?0:Math.max(50,Math.min(250,(int)Math.round(seconds*1000*rate)));
 }
 static boolean early(long armed,long ready,long now,int window){
  return window>0&&now>=armed&&now<ready&&now>=ready-window;
 }
}
