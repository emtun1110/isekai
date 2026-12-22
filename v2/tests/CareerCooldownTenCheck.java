package vn.isekai;
final class CareerCooldownTenCheck {
 static void ok(boolean b,String reason){if(!b)throw new AssertionError(reason);}
 public static void main(String[] args){
  long t=1_800_000_000_123L;
  long end=PactCareerCooldown.deadline(t,2000,1500);
  ok(end-t==85000,"100s*85%");
  ok(PactCareerCooldown.deadline(t,1000,1500)-t==42500,"refund then recovery, no double");
  ok(PactCareerCooldown.secondsLeft(end,t)==85&&PactCareerCooldown.secondsLeft(end,end-1)==1&&PactCareerCooldown.secondsLeft(end,end)==0,"HUD");
  int legacy=PactCareerCooldown.legacyCeil(end);
  ok(PactCareerCooldown.resolve(end,legacy)==end,"no extra +1 second");
  ok(PactCareerCooldown.resolve(0,legacy)==legacy*1000L,"old wall deadline");
  ok(PactCareerCooldown.resolve(end,legacy+5)==(legacy+5)*1000L,"explicit early cleanse extension");
  ok(PactCareerCooldown.resolve(end,0)==0,"explicit reset");
  System.out.println("ALL CAREERS COOLDOWN MIGRATION AND 15 PERCENT PASS");
 }
}
