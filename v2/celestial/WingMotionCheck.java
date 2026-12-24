package vn.isekai;
/** Pure motion regression; compile against CelestialPlumes, without launching a world. */
public final class WingMotionCheck {
 static void require(boolean cond,String what){if(!cond)throw new AssertionError(what);}
 static void near(float a,float b){require(Math.abs(a-b)<.0001f,"frame-rate invariance "+a+" / "+b);}
 public static void main(String[] args){
  var m=new CelestialPlumes.Motion();m.update(0,0,false,false,0,0,false);
  require(m.fold==0&&m.glide==0&&m.gait==0&&m.bank==0,"idle");
  m.update(1,0,true,false,.5f,.15f,false);require(m.fold>0&&m.fold<1,"smooth crouch");
  float before=m.fold;m.update(1,20,true,false,1,.4f,true);near(m.fold,before);
  for(int t=2;t<=20;t++)m.update(t,0,true,false,0,0,false);
  require(m.fold>.99f,"settled crouch");
  m.update(21,0,false,true,.2f,.8f,false);require(m.glide>0&&m.glide<1&&m.fold<1,"smooth glide");
  for(int t=22;t<=40;t++)m.update(t,0,false,true,0,1.25f,false);
  require(m.glide>.99f&&m.airspeed>.96f&&m.fold<.01f,"settled glide");
  m.update(41,90,false,true,0,1,false);require(m.bank>0&&m.bank<1,"turn bank");
  for(int t=42;t<=65;t++)m.update(t,90,false,true,0,1,false);
  require(Math.abs(m.bank)<.01f,"bank decay");
  m.update(100,179,false,true,0,1,false);require(m.bank==0,"reset after gap");
  m.update(101,-179,false,true,0,1,false);require(m.bank>0&&m.bank<.08f,"yaw wrap");
  m.update(102,Float.NaN,false,false,Float.NaN,Float.NaN,false);require(Float.isFinite(m.bank)&&Float.isFinite(m.gait),"invalid input");
  var a=new CelestialPlumes.Motion();var b=new CelestialPlumes.Motion();
  a.update(0,0,false,false,0,0,false);b.update(0,0,false,false,0,0,false);
  for(int t=1;t<=12;t++)a.update(t,0,false,true,.4f,.7f,false);
  for(int t=1;t<=48;t++)b.update(t*.25f,0,false,true,.4f,.7f,false);
  near(a.glide,b.glide);near(a.gait,b.gait);near(a.airspeed,b.airspeed);near(a.fold,b.fold);
  m.update(10,0,false,false,0,0,false);require(m.fold==0&&m.glide==0&&m.bank==0,"world age reset");
  System.out.println("WING MOTION PASS: transition, turn, speed, reset, repeated-frame and timestep invariance");
 }
}
