package vn.isekai;
public final class CosmeticRevealCheck {
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  int last=0;
  for(int tier=1;tier<=8;tier++){
   var p=PactCosmeticReveal.profile(tier);
   need(p.durationMs()>last,"tier duration increases");last=p.durationMs();
   need(p.rings()>=1&&p.rings()<=5&&p.particles()<=80,"bounded visuals");
   need(!PactCosmeticReveal.ready(tier,0),"no early close");
   need(!PactCosmeticReveal.ready(tier,p.durationMs()-1),"no premature close");
   need(PactCosmeticReveal.ready(tier,p.durationMs()),"finish enabled");
   need(PactCosmeticReveal.progress(tier,-1)==0&&PactCosmeticReveal.progress(tier,Long.MAX_VALUE)==1,"clamp");
  }
  need(PactCosmeticReveal.profile(8).particles()>PactCosmeticReveal.profile(1).particles(),"higher tier richer");
  try{PactCosmeticReveal.profile(0);throw new AssertionError("invalid tier accepted");}catch(IllegalArgumentException expected){}
  System.out.println("COSMETIC REVEAL PASS");
 }
}
