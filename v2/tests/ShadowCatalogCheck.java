package vn.isekai;
final class ShadowCatalogCheck {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 public static void main(String[] args){
  var s=PactJobSkills.journey(3).skills();
  check(s.get(0).stats(1).equals(new PactJobSkills.Stats(20,16,0,4)),"Ảnh Bộ Ẩn Thân tier 1");
  check(s.get(0).stats(5).equals(new PactJobSkills.Stats(20,12,0,10)),"Ẩn Thân MAX");
  check(s.get(1).stats(5).equals(new PactJobSkills.Stats(25,7,25,0)),"Đâm lén MAX");
  check(s.get(2).stats(5).equals(new PactJobSkills.Stats(30,13,30,0)),"Lướt MAX");
  check(s.get(3).stats(5).equals(new PactJobSkills.Stats(50,20,45,0)),"Combo MAX");
  check(s.get(4).stats(5).equals(new PactJobSkills.Stats(80,100,70,0)),"Ultimate MAX");
  int[][] levels={{5,10,15,20,30},{15,20,25,30,40},{25,30,35,40,50},{35,40,45,50,60},{55,60,65,70,80}};
  for(int i=0;i<5;i++)for(int r=0;r<5;r++){
   var skill=s.get(i);check(skill.level(r)==levels[i][r],"level "+i+"/"+r);
   check(skill.cost(r)==new int[]{1,5,10,15,30}[r],"SP price "+i+"/"+r);
   check(PactJobSkills.check(skill,r,r,levels[i][r]-1,100)==PactJobSkills.Result.LEVEL,"level gate");
  }
  check(PactJobSkills.check(s.get(0),5,5,100,100)==PactJobSkills.Result.MAX,"rank ceiling");
  check(PactJobSkills.journey(1).skills().get(0).cost(1)==1,"legacy job price");
  System.out.println("SHADOW CATALOG PASS");
 }
}
