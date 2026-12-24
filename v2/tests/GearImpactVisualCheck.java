package vn.isekai;
import java.util.*;
public final class GearImpactVisualCheck{
 public static void main(String[] args){
  int cases=0,max=0;
  for(int f=1;f<=46;f++)for(int g=5;g<=12;g++){
   if(!PactGearCatalog.valid(f,g))continue;
   int n=0;
   for(boolean proc:new boolean[]{false,true}){
    var pts=PactGearFxPlan.trace(f,g,proc,91.3);
    if(pts.isEmpty()||pts.size()>7||proc&&pts.size()<=n)throw new AssertionError(f+"/"+g);
    var colors=new HashSet<Integer>();for(var pt:pts){colors.add(pt.color());if(!PactGearFxPlan.finite(pt.x(),pt.y(),pt.z())||Math.hypot(pt.x(),pt.z())>.57||pt.y()<.6||pt.y()>1.1||pt.size()>.53f)throw new AssertionError(pt);}
    if(colors.size()>3)throw new AssertionError("rainbow scatter");
    n=pts.size();max=Math.max(max,n);cases++;
   }
  }
  if(!PactGearFxPlan.trace(7,4,true,0).isEmpty()||!PactGearFxPlan.trace(7,12,true,Double.NaN).isEmpty())throw new AssertionError("invalid");
  System.out.println("GEAR IMPACT VISUAL PLAN PASS "+cases+" REAL PROFILE CASES MAX "+max+" POINTS");
 }
}
