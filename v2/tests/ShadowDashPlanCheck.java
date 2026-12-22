package vn.isekai;
final class ShadowDashPlanCheck {
 static void check(boolean v,String s){if(!v)throw new AssertionError(s);}
 public static void main(String[] args){
  var a=new PactShadowDashPlan(10);
  for(int i=1;i<=30;i++){
   var result=a.advance(x->PactShadowDashPlan.Contact.CLEAR);
   check(Math.abs(result.distance()-i/3.0)<1e-9,"linear motion tick "+i);
   check(result.end()==(i==30?PactShadowDashPlan.End.MISS:PactShadowDashPlan.End.RUNNING),"30 tick travel");
  }
  check(a.advance(x->PactShadowDashPlan.Contact.HOSTILE).end()==PactShadowDashPlan.End.MISS,"terminal state cannot be changed");
  var b=new PactShadowDashPlan(3);
  for(int i=0;i<15;i++){
   var r=b.advance(x->x>=1.15?PactShadowDashPlan.Contact.HOSTILE:PactShadowDashPlan.Contact.CLEAR);
   if(r.end()!=PactShadowDashPlan.End.RUNNING){check(r.end()==PactShadowDashPlan.End.HIT&&r.distance()<1.15&&r.distance()>=1.04,"stop before first contact");break;}
  }
  check(b.result().end()==PactShadowDashPlan.End.HIT,"hit reached");
  var c=new PactShadowDashPlan(5);
  check(c.advance(x->PactShadowDashPlan.Contact.BLOCKED).end()==PactShadowDashPlan.End.INTERRUPTED&&c.result().distance()==0,"wall no movement");
  var d=new PactShadowDashPlan(6);
  d.advance(x->PactShadowDashPlan.Contact.CLEAR);d.interrupt();
  check(d.result().end()==PactShadowDashPlan.End.INTERRUPTED&&d.result().distance()==.2,"interrupt at last safe position");
  check(PactShadowDashPlan.cooldown(400,PactShadowDashPlan.End.MISS)==280&&PactShadowDashPlan.cooldown(400,PactShadowDashPlan.End.HIT)==400&&PactShadowDashPlan.cooldown(400,PactShadowDashPlan.End.INTERRUPTED)==400,"only full miss refunds 30%");
  System.out.println("SHADOW DASH 30 TICK SWEPT PLAN PASS");
 }
}
