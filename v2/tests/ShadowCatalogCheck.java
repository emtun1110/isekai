package vn.isekai;
final class ShadowCatalogCheck {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static final int[][] LV={{5,10,20,40,75,125,250,500,800,1000},{25,50,80,125,200,350,500,800,1100,1500},{50,75,125,200,350,500,750,1000,1500,2000},{100,150,250,400,600,800,1100,1500,2000,2500},{150,225,350,500,750,1000,1400,1900,2500,3000}};
 static final int[][] MP={{20,20,25,25,30,30,35,35,40,40},{20,25,30,35,40,45,50,55,60,60},{30,35,40,45,50,55,60,65,70,75},{50,55,60,65,70,75,80,85,90,100},{90,95,100,105,110,115,125,135,145,150}};
 static final int[][] CD={{20,19,18,17,16,15,14,13,13,12},{14,13,12,11,10,9,8,8,7,7},{20,19,18,17,16,15,14,13,12,10},{50,48,46,44,42,40,38,36,34,30},{150,147,144,141,138,135,132,129,125,120}};
 static final int[][] DAMAGE={{0,0,0,0,0,0,0,0,0,0},{10,15,30,50,75,100,150,200,300,400},{15,20,30,50,75,90,115,130,150,250},{30,45,70,110,160,230,320,450,600,800},{60,100,150,225,330,500,750,1050,1500,2000}};
 static final int[] TIME={4,5,6,7,8,9,10,11,12,15},PRICE={1,5,10,15,30,50,100,200,350,500},PIERCE={10,15,20,25,30,35,40,45,50,60};
 static final double[] DASH={3,3.5,4,4.5,5,5.5,6,7,8,10};
 public static void main(String[] args){
  var skills=PactJobSkills.journey(3).skills();
  for(int i=0;i<5;i++){
   var s=skills.get(i);check(s.maxRank()==10,"ten ranks "+i);
   for(int r=0;r<10;r++){
    check(s.level(r)==LV[i][r],"level "+i+"/"+r);
    check(s.cost(r)==PRICE[r],"SP "+i+"/"+r);
    check(s.stats(r+1).equals(new PactJobSkills.Stats(MP[i][r],CD[i][r],DAMAGE[i][r],i==0?TIME[r]:0)),"stats "+i+"/"+r);
    check(PactJobSkills.check(s,r,r,LV[i][r]-1,1000)==PactJobSkills.Result.LEVEL,"level gate");
    check(PactJobSkills.check(s,r,r,LV[i][r],PRICE[r]-1)==PactJobSkills.Result.SP,"SP gate");
    check(PactShadowCatalog.penetration(r+1)==PIERCE[r]&&PactShadowCatalog.dash(r+1)==DASH[r],"effects "+r);
   }
  }
  check(PactJobSkills.check(skills.get(0),10,10,9999,9999)==PactJobSkills.Result.MAX,"rank ceiling");
  check(PactShadowCatalog.spent(5)==61&&PactShadowCatalog.spent(10)==1261,"legacy prices and total");
  check(PactShadowCatalog.points(0)==1&&PactShadowCatalog.points(1)==1&&PactShadowCatalog.points(1261)==1261,"1 SP / level");
  check(PactShadowCatalog.maxMana(49)==100&&PactShadowCatalog.maxMana(50)==105&&PactShadowCatalog.maxMana(1000)==200&&PactShadowCatalog.maxMana(100000)==200,"mana cap");
  check(PactJobSkills.journey(1).skills().get(0).maxRank()==10&&PactJobSkills.journey(1).skills().get(0).cost(1)==5,"all careers now share progression");
  System.out.println("SHADOW CATALOG PASS");
 }
}
