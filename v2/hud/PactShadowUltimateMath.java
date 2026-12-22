package vn.isekai;
final class PactShadowUltimateMath {
 static final int MIN=20,CAP=60;
 static float bonus(int ticks){return Math.max(0,Math.min(CAP-MIN,ticks-MIN))/160f;}
 static float total(int tier,int targets,int ticks){
  float b=bonus(ticks);
  return PactShadowCatalog.stats(4,tier).power()*switch(targets){case 1->1.25f+b;case 2->.8f*(1+b);case 3->.6f*(1+b);case 4->.3f*(1+b);default->0f;};
 }
 static float pulse(int tier,int targets,int ticks){return total(tier,targets,ticks)*3f/20f;}
 static float finisher(int tier,int targets,int ticks){return total(tier,targets,ticks)*.25f;}
 static int cooldown(int tier,int targets){return PactShadowCatalog.stats(4,tier).cooldown()*(targets==0?10:20);}
 static final int DRAW=40, END=120;
 static int edge(int ticks){return ticks>=54&&ticks<=110&&(ticks-DRAW)%14==0?(ticks-DRAW)/14-1:-1;}
 private PactShadowUltimateMath(){}
}
