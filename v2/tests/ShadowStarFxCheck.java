package vn.isekai;
final class ShadowStarFxCheck {
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
  for(int age=0;age<140;age++){
   var points=PactShadowStarFx.frame(age,0);
   check(points.size()<=48,"bounded client particle count per frame at "+age);
   for(var p:points)check(Double.isFinite(p.x())&&Double.isFinite(p.z())&&Math.hypot(p.x(),p.z())<=5.5&&p.y()>=0&&p.y()<3,"bounded local effect");
  }
  check(!PactShadowStarFx.frame(0,0).isEmpty(),"starts drawing");
  check(PactShadowStarFx.frame(40,0).size()>0,"start slash");
  check(PactShadowStarFx.frame(120,0).size()>=24,"finisher burst");
  // End of five edges: converge at center before a broad radial burst.
  var convergence=PactShadowStarFx.frame(126,0);
  var burst=PactShadowStarFx.frame(134,0);
  check(convergence.stream().anyMatch(p->Math.hypot(p.x()+1.65,p.z())<.3&&p.y()>.4),"five rays resolve into bright raised center");
  check(burst.stream().anyMatch(p->Math.hypot(p.x()+1.65,p.z())>2.6),"post-finisher expanding outer ring");
  check(PactShadowStarFx.frame(140,0).isEmpty(),"one second linger then none");
  check(Math.abs(PactShadowStarFx.vertex(0,5,true))<1e-9&&Math.abs(PactShadowStarFx.vertex(0,5,false))<1e-9,"returns to anchor");
  System.out.println("SHADOW STAR CLIENT FX BUDGET PASS");
 }
}
