package vn.isekai;
import java.util.*;
public final class CinematicIdentity0331Check {
 static final int[] F={1,2,3,4,5,6,7,8,9,10,11,18,19,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42};
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static PactGearFxPlan.Cast cast(int family,int grade,double yaw,boolean charged) {
  double r=PactGearCatalog.range(family,grade);
  return new PactGearFxPlan.Cast(PactGearFxPlan.G,1,"minecraft:overworld",family,grade,charged,0,80,0,yaw,Math.cos(yaw)*r,.25,Math.sin(yaw)*r);
 }
 static void mesh(List<PactGearFxPlan.Quad> qs,int cap){
  check(qs.size()<=cap,"cap exceeded");
  for(var q:qs)for(var v:List.of(q.a(),q.b(),q.c(),q.d())){
   check(Double.isFinite(v.x())&&Double.isFinite(v.y())&&Double.isFinite(v.z())&&Float.isFinite(v.alpha()),"nonfinite");
   check(Math.abs(v.x())<=40&&Math.abs(v.y())<=40&&Math.abs(v.z())<=40&&v.alpha()>=0&&v.alpha()<=1,"bounds");
  }
 }
 static String silhouette(List<PactGearFxPlan.Quad> qs){
  StringBuilder s=new StringBuilder();
  for(var q:qs)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))s.append(Math.round(v.x()*50)).append(':').append(Math.round(v.y()*50)).append(':').append(Math.round(v.z()*50)).append(';');
  return s.toString();
 }
 public static void main(String[] args){
  int samples=0;Set<String> identities=new HashSet<>();
  for(int f:F)for(int g=5;g<=12;g++)for(double yaw:new double[]{0,Math.PI/2,-Math.PI/2,Math.PI}){
   var c=cast(f,g,yaw,(f==7||f==26)&&g>=9);
   for(int motion=0;motion<=2;motion++){
    var s=PactCinematicGearFx.scene(c,0,motion);check(!s.parts().isEmpty(),"missing G "+f);
    for(double age:new double[]{.25,1.5,3.5,5.5,7.5,s.lifetime()-.25}){
     for(int cap:new int[]{1,32,104,288})for(int density=0;density<=2;density++){
      var m=PactCinematicGearFx.frame(s,age,density,cap);mesh(m,cap);check(density!=2||m.isEmpty(),"minimal mode");samples++;
     }
    }
    if(g==12&&yaw==0&&motion==2)check(identities.add(silhouette(PactCinematicGearFx.frame(s,5.5,0,288))),"duplicate visual identity "+f);
   }
  }
  check(identities.size()==30,"30 different G silhouettes");
  System.out.println("CINEMATIC IDENTITY 0331 PASS "+samples+" bounded frames; "+identities.size()+" distinctive G silhouettes");
 }
}
