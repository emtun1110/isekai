package vn.isekai;
final class ShadowAllFxCheck {
 static void ok(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  for(int kind=0;kind<=8;kind++){
   int span=kind==5?300:kind==8?120:kind==3?30:14;
   for(int age=0;age<span;age++){
    var frame=PactShadowFxPlan.frame(kind,age,span,1,0,5,0,2,1);
    ok(frame.size()<=32,"bounded shadow skill fx");
    for(var p:frame)ok(Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z())&&Math.hypot(p.x(),p.z())<20&&Math.abs(p.y())<=5,"safe local points");
   }
  }
  Object world=new Object();int n=0;
  for(int i=0;i<200;i++)if(PactClientFxBudget.claim(world,1,false))n++;
  ok(n==144,"career cap leaves room for shadow");
  for(int i=0;i<200;i++)if(PactClientFxBudget.claim(world,1,true))n++;
  ok(n==240,"combined 240 local particle cap");
  ok(PactClientFxBudget.claim(world,2,true)&&PactClientFxBudget.claim(new Object(),2,false),"new tick and world reset");
  System.out.println("SHADOW ALL FIVE VISUAL PLANS AND SHARED BUDGET PASS");
 }
}
