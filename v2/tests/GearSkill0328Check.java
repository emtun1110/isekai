package vn.isekai;
public final class GearSkill0328Check {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[]args){
  int total=0;
  for(int f=1;f<=PactGearCatalog.FAMILIES;f++)for(int g=1;g<=12;g++){
   if(!PactGearCatalog.hasG(f,g))continue;total++;
   check(PactGearCatalog.mana(f,g)==0,"G mana");
   for(int count=1;count<=3;count++){float sum=0;for(int i=0;i<count;i++)sum+=PactGearCatalog.castWeight(f,count,i);check(Math.abs(sum-1)<.001,"target budget");}
   int hits=PactGearCatalog.hits(f,g);float sum=0;for(int i=0;i<hits;i++)sum+=PactGearCatalog.chainWeight(f,hits,i);
   check(Math.abs(sum-1)<.001,"chain budget");
  }
  check(total==136,"passive/active catalog unchanged");
  check(PactGearCatalog.castLineWidth(5)<PactGearCatalog.castLineWidth(29)&&PactGearCatalog.castLineWidth(29)<PactGearCatalog.castLineWidth(41),"three distinct corridor widths");
  check(PactGearCatalog.castAimDot(42)>PactGearCatalog.castAimDot(7)&&PactGearCatalog.castAimDot(7)>PactGearCatalog.castAimDot(9),"different focus precision");
  check(PactGearCatalog.chainTicks(2)>PactGearCatalog.chainTicks(32)&&PactGearCatalog.chainWeight(32,3,2)>PactGearCatalog.chainWeight(32,3,0),"two different chain mechanics");
  check(PactGearCatalog.castCluster(40)<PactGearCatalog.castCluster(34)&&PactGearCatalog.castCluster(34)<PactGearCatalog.castCluster(36),"distinct area clusters");
  check(PactGearCatalog.castWeakness(33,12)==3&&PactGearCatalog.castWeakness(8,12)==0,"different control effects");
  check(PactGearCatalog.castPush(26,0)>0&&PactGearCatalog.castPush(29,0)==0&&PactGearCatalog.castPush(29,1)>0,"different knockback mechanics");
  check(PactGearCatalog.castSelf(9,.25)>1&&PactGearCatalog.castSelf(9,.75)==1,"drain low HP bonus");
  System.out.println("GEAR0328 SKILL DISTINCT PROFILES PASS "+total);
 }
}
