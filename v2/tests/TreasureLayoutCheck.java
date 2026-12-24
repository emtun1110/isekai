package vn.isekai;
public class TreasureLayoutCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  for(int[] dim:new int[][]{{320,240},{240,180},{480,270},{960,540},{1920,1080},{180,128}}){
   var l=TreasureLayout.make(dim[0],dim[1]);
   check(l.x()>=0&&l.y()>=0&&l.x()+l.w()<=dim[0]&&l.y()+l.h()<=dim[1],"screen bounds");
   var one=l.card();check(Math.abs((one.x()*2+one.w())-(l.x()*2+l.w()))<=1,"single card centered");
   check(one.w()>20&&one.h()>24&&one.y()+one.h()<l.button().y(),"card and button don't overlap");
   int lastY=Integer.MAX_VALUE;
   for(int step=0;step<=100;step++){
    double t=step/100.0;
    var m=l.revealMotion(t);
    check(m.openStage()==(t>=.62?2:t>=.43?1:0),"deterministic hinge stage");
    check(m.chestSize()>0&&m.chestCenter()>=l.y()+34&&m.chestCenter()<=l.y()+l.h()-45,"chest center in art");
    check(m.beamStrength()>=0&&m.beamStrength()<=1,"bounded glow");
    check(t<.62?m.beamStrength()==0:true,"no burst before full lid opens");
    if(m.orbSize()>0){
     check(t>=.70&&l.h()>=158,"orb only after lid opens, compact safe");
     check(m.orbY()-m.orbSize()/2>=l.y()+34&&m.orbY()+m.orbSize()/2<=l.y()+l.h()-48,"orb art bounds");
     check(m.orbY()<=lastY,"orb rises smoothly");
     lastY=m.orbY();
    }
   }
  }
  for(int sealed=0;sealed<=12;sealed++)for(int actual=1;actual<=12;actual++){
   check(TreasureLayout.visibleGrade(sealed,actual,false)==sealed,"never leak reward grade before reveal");
   check(TreasureLayout.visibleGrade(sealed,actual,true)==actual,"reveal actual grade only at end");
   check(TreasureLayout.signature(actual)==(actual>=11?3:actual>=9?2:actual>=5?1:0),"grade-specific visual signature");
  }
  check(TreasureLayout.celebration(-.1)==0&&TreasureLayout.celebration(0)==0&&TreasureLayout.celebration(.36)>0&&TreasureLayout.celebration(1)==0,"single bounded celebration, no repeating flash");
  TreasureLayout.BurstProfile previous=null;
  for(int grade=1;grade<=12;grade++){
   var f=TreasureLayout.burst(grade);
   check(f.rays()>=4&&f.rays()<=24&&f.layers()>=1&&f.layers()<=4&&f.particles()<=64,"bounded draw work");
   check(f.duration()>=.55&&f.duration()<=1.85&&f.span()>0&&f.span()<=1,"bounded animation");
   if(previous!=null)check(f.rays()>=previous.rays()&&f.layers()>=previous.layers()&&f.particles()>previous.particles()&&f.span()>previous.span()&&f.duration()>previous.duration(),"every tier visibly progresses");
   check(TreasureLayout.burstFade(f,-.1)==0&&TreasureLayout.burstFade(f,0)==0&&TreasureLayout.burstFade(f,.2)>0&&TreasureLayout.burstFade(f,f.duration())==0,"single smooth bloom");
   previous=f;
  }
  check(TreasureLayout.seamGlow(.20)==0&&TreasureLayout.seamGlow(.43)>.6&&TreasureLayout.seamGlow(.65)==0,"light leaks before the lid opens");
  for(int i=0;i<=100;i++){
   double t=i/100.0;check(Math.abs(TreasureLayout.hingeKick(t))<=3,"subtle damped lid recoil");
   double scale=TreasureLayout.rewardSettle(t);check(scale>=.35&&scale<=1.08,"bounded reveal scale");
  }
  check(TreasureLayout.rewardSettle(0)<.5&&TreasureLayout.rewardSettle(.6)==1,"reward emerges and settles");
  for(int step=0;step<=100;step++){
   double t=step/100.0;
   check(TreasureLayout.cameraZoom(t)>=.82&&TreasureLayout.cameraZoom(t)<=1.08,"safe cinematic zoom");
   check(Math.abs(TreasureLayout.cameraYaw(t))<=.28,"safe cinematic yaw");
   check(TreasureLayout.sceneFocus(t)>=0&&TreasureLayout.sceneFocus(t)<=1,"bounded focus");
  }
  check(TreasureLayout.cameraZoom(.58)>TreasureLayout.cameraZoom(0),"camera moves toward chest");
  for(int g=1;g<=12;g++){
   check(TreasureLayout.shards(g)==(g>=9?4+2*(g-9):0),"elite shard budget");
   for(int stage=0;stage<5;stage++){
    var c=TreasureLayout.soundCue(stage,0,g);
    check(c!=null&&c.volume()>=0&&c.volume()<=.65f&&c.pitch()>=.65f&&c.pitch()<=1.5f,"bounded game sound");
    if(stage<3)check(c.equals(TreasureLayout.soundCue(stage,0,1)),"no sound spoiler before reveal");
   }
  }
  check(!TreasureLayout.soundCue(3,0,1).id().equals(TreasureLayout.soundCue(3,0,12).id()),"rare final sound distinct");
  // Vanilla GuiGraphics renders with +150 local Z; rotate around that pivot.
  for(double a:new double[]{-.4,-.15,.15,.4})check(Math.abs(TreasureLayout.previewOffset(a))<.0001,"no lateral shift from 150Z");
  System.out.println("TREASURE LAYOUT PASS");
 }
}
