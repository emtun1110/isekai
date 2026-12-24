package vn.isekai;
import java.util.*;
/** Motion clips existing meshes and keeps prior budget, world and preference contracts. */
public final class FxMotionCheck{
 static void require(boolean b,String label){if(!b)throw new AssertionError(label);}
 static boolean within(double a,double b,double x){return x>=Math.min(a,b)-1e-8&&x<=Math.max(a,b)+1e-8;}
 static void edge(PactGearFxPlan.Vertex a,PactGearFxPlan.Vertex b,PactGearFxPlan.Vertex x){require(within(a.x(),b.x(),x.x())&&within(a.y(),b.y(),x.y())&&within(a.z(),b.z(),x.z()),"existing mesh bounds");require(x.alpha()>=0&&x.alpha()<=1&&Float.isFinite(x.alpha()),"valid opacity");}
 public static void main(String[] args){
  int cases=0;
  for(int choice=0;choice<3;choice++)for(int density=0;density<3;density++)require(CelestialFxMotion.effective(choice,density)<=2-density,"FPS cap");
  for(int quality=0;quality<4;quality++)for(int mask=0;mask<=63;mask++)for(int m=0;m<3;m++){var s=new CelestialFxPreferences.Value(quality,mask,m);require(CelestialFxPreferences.load(CelestialFxPreferences.save(s)).equals(s),"persistence");require(s.toggle(CelestialFxPreferences.Layer.CAST).motion()==m&&s.preset(0).motion()==m,"preserve motion choice");}
  Properties legacy=new Properties();legacy.setProperty("mode","2");legacy.setProperty("layers","31");var pref=CelestialFxPreferences.load(legacy);require(pref.mode()==2&&pref.mask()==31&&pref.motion()==2,"upgrade old config");
  var scenes=new ArrayList<PactGearFxPlan.Cast>();for(int f=1;f<=46;f++)for(int g=5;g<=12;g++)if(PactGearCatalog.hasG(f,g))scenes.add(new PactGearFxPlan.Cast(f,g,false,0,0,0,0,3,0,0));
  scenes.add(new PactGearFxPlan.Cast(PactGearFxPlan.GUARD,0,"minecraft:overworld",12,12,false,0,0,0,0,0,0,0));
  for(var cast:scenes){var mesh=PactGearFxPlan.ribbon(cast,0);for(int i=0;i<mesh.size();i++)for(int motion=0;motion<3;motion++)for(double age=-.25;age<=12;age+=.25){
   var q=mesh.get(i);var animated=CelestialFxMotion.sample(q,i,mesh.size(),age,motion);cases++;
   if(age<0||age>=CelestialFxMotion.lifetime(motion)){require(animated==null,"expiry");continue;}
   if(animated==null)continue;
   edge(q.a(),q.a(),animated.a());edge(q.a(),q.b(),animated.b());edge(q.d(),q.c(),animated.c());edge(q.d(),q.d(),animated.d());
  }}
  for(int g=5;g<=12;g++){var ring=PactGearFxPlan.ordinaryRibbon(9,g,0,true,0);require(ring.size()==20&&PactGearFxPlan.ordinaryRibbon(9,g,0,true,1).size()==12&&PactGearFxPlan.ordinaryRibbon(9,g,0,true,2).isEmpty(),"ordinary seal density");for(var q:ring)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))require(Math.hypot(v.z(),v.y()-1.1)<=.76000001,"bounded magic hit seal");}
  require(cases>100000,"coverage");require(CelestialFxMotion.progress(.2,2)<CelestialFxMotion.progress(4,2),"animation reaches finish");
  System.out.println("CELESTIAL CINEMATIC MOTION PASS "+cases+" bounded mesh frames, 768 preferences, legacy config and density safety");
 }
}
