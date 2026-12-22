package vn.isekai;
final class ShadowUltimateMathCheck {
 static void close(double a,double b){if(Math.abs(a-b)>0.001)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  close(PactShadowUltimateMath.bonus(20),0);close(PactShadowUltimateMath.bonus(40),.125);
  close(PactShadowUltimateMath.bonus(120),.25);
  for(int n=1;n<=4;n++){
   float expected=new float[]{3000,2000,1500,750}[n-1];
   close(5*PactShadowUltimateMath.pulse(10,n,60),expected*.75);
   close(PactShadowUltimateMath.finisher(10,n,60),expected*.25);
  }
  close(PactShadowUltimateMath.cooldown(10,0),1200);
  close(PactShadowUltimateMath.cooldown(10,1),2400);
  close(PactShadowUltimateMath.cooldown(1,1),3000);
  close(PactShadowUltimateMath.pulse(10,0,60),0);
  int hits=0;for(int i=0;i<=120;i++)if(PactShadowUltimateMath.edge(i)>=0)hits++;
  close(hits,5);close(PactShadowUltimateMath.edge(54),0);close(PactShadowUltimateMath.edge(110),4);
  System.out.println("SHADOW ULTIMATE MATH PASS");
 }
}
