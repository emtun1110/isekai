package vn.isekai;
final class ShadowUltimateMathCheck {
 static void close(double a,double b){if(Math.abs(a-b)>0.00001)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  close(PactShadowUltimateMath.bonus(20),0);close(PactShadowUltimateMath.bonus(40),.125);
  close(PactShadowUltimateMath.bonus(120),.25);
  close(5*PactShadowUltimateMath.pulse(5,1,60),105);
  close(5*PactShadowUltimateMath.pulse(5,2,60),70);
  close(5*PactShadowUltimateMath.pulse(5,3,60),52.5);
  close(5*PactShadowUltimateMath.pulse(5,4,60),26.25);
  close(PactShadowUltimateMath.cooldown(5,0),1000);
  close(PactShadowUltimateMath.cooldown(5,1),2000);
  close(PactShadowUltimateMath.pulse(5,0,60),0);
  int hits=0;for(int i=0;i<=120;i++)if(PactShadowUltimateMath.edge(i)>=0)hits++;
  close(hits,5);
  close(PactShadowUltimateMath.edge(56),0);
  close(PactShadowUltimateMath.edge(120),4);
  System.out.println("SHADOW ULTIMATE MATH PASS");
 }
}
