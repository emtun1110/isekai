package vn.isekai;
final class SkillActiveHudCheck {
 static void expect(boolean good,String why){if(!good)throw new AssertionError(why);}
 public static void main(String[] args){
  expect(PactSkillActiveHud.seconds(200)==10,"max veil");
  expect(PactSkillActiveHud.seconds(181)==10&&PactSkillActiveHud.seconds(180)==9,"next second");
  expect(PactSkillActiveHud.seconds(1)==1&&PactSkillActiveHud.seconds(0)==0,"last tick and expiry");
  int[] a=PactSkillActiveHud.decode("10,0,0,15,6");
  expect(a.length==5&&a[0]==10&&a[3]==15&&a[4]==6,"physical slots");
  expect(PactSkillActiveHud.decode("10,0,0,31,7")[0]==0,"discard invalid frame");
  expect(PactSkillActiveHud.decode("10,0,0,16,7")[3]==16,"longer career effect");
  expect(PactSkillActiveHud.decode("0,0,0,0,0")[0]==0,"cancel restores cooldown");
  System.out.println("SKILL ACTIVE HUD PASS");
 }
}
