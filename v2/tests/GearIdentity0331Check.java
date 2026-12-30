package vn.isekai;
import java.util.*;
public final class GearIdentity0331Check{
 static void ck(boolean b,String s){if(!b)throw new AssertionError(s);}
 record Mob(int x,int z){}
 static double d(Mob a,Mob b){return Math.pow(a.x-b.x,2)+Math.pow(a.z-b.z,2);}
 public static void main(String[]args){
  Mob center=new Mob(0,0),near=new Mob(2,0),far=new Mob(5,0),side=new Mob(0,3);var all=List.of(center,near,far,side);
  ck(PactGearGTargets.secondary(34,center,all,3,3.5,GearIdentity0331Check::d,(a,b)->true).equals(List.of(center,near,far)),"actual chakram nearest hop reaches from second target");
  ck(PactGearGTargets.secondary(41,center,all,3,3.1,GearIdentity0331Check::d,(a,b)->true).equals(List.of(center,near,far)),"staff lightning follows successive real targets");
  ck(PactGearGTargets.secondary(36,center,all,3,4,GearIdentity0331Check::d,(a,b)->true).equals(List.of(center,side,near)),"actual wide fork chooses remote then nearby");
  ck(PactGearGTargets.secondary(40,center,all,3,2.5,GearIdentity0331Check::d,(a,b)->true).equals(List.of(center,near)),"actual flame confined cluster");
  ck(PactGearGTargets.secondary(34,center,all,3,3.5,GearIdentity0331Check::d,(a,b)->!b.equals(far)).equals(List.of(center,near)),"hop respects visibility");
  for(int g=5;g<=12;g++){
   int hits=PactGearCatalog.hits(2,g);ck(PactGearCatalog.chainWeight(2,hits,hits-1)>PactGearCatalog.chainWeight(2,hits,0),"moon cut finisher");
   ck(PactGearCatalog.castSlow(41,g,0)>PactGearCatalog.castSlow(41,g,1),"primary thunder control");
   ck(PactGearCatalog.castBurn(40,false,0)>PactGearCatalog.castBurn(40,false,1),"flame center burn");
   ck(PactGearCatalog.castWeight(40,3,0)>PactGearCatalog.castWeight(38,3,0),"flame center concentration");
   ck(PactGearCatalog.castWeight(36,3,0)>PactGearCatalog.castWeight(36,3,1),"primary lightning priority");
  }
  System.out.println("GEAR IDENTITY 0331 PASS: ricochet, fork, cluster and bounded signature mechanics");
 }
}
