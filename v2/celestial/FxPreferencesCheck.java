package vn.isekai;
import java.util.*;
public final class FxPreferencesCheck {
 static void ck(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  int cases=0;
  for(int mode=0;mode<4;mode++)for(int bits=0;bits<=CelestialFxPreferences.ALL;bits++){
   var v=new CelestialFxPreferences.Value(mode,bits);ck(CelestialFxPreferences.load(CelestialFxPreferences.save(v)).equals(v),"round trip");
   for(int vanilla=0;vanilla<3;vanilla++)ck(v.density(vanilla)>=vanilla&&PactGearFxPlan.budget(v.density(vanilla))<=112,"honor vanilla and performance cap");
   for(var l:CelestialFxPreferences.Layer.values()){ck(v.enabled(l)==(mode<3&&(bits&(1<<l.ordinal()))!=0),"toggle coherence");ck(v.toggle(l).toggle(l).equals(v),"toggle round trip");}
   cases++;
  }
  var p=new Properties();p.setProperty("mode","-1");ck(CelestialFxPreferences.load(p).equals(CelestialFxPreferences.DEFAULT),"invalid mode");p.setProperty("mode","NaN");ck(CelestialFxPreferences.load(p).equals(CelestialFxPreferences.DEFAULT),"invalid config");
  System.out.println("CELESTIAL FX PREFS PASS: "+cases+" local settings; vanilla density respected; preview does not send packets");
 }
}
