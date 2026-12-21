package vn.isekai;
final class PactShadowUltimateMath {
 static final int MIN=20,CAP=60;
 static final int[] BASE={25,30,40,50,70}, COOLDOWN={120,115,110,105,100};
 static float bonus(int ticks){return Math.max(0,Math.min(CAP-MIN,ticks-MIN))/160f;}
 static float pulse(int tier,int targets,int ticks){
  float b=bonus(ticks);
  return BASE[tier-1]/5f*switch(targets){case 1->1.25f+b;case 2->.8f*(1+b);case 3->.6f*(1+b);case 4->.3f*(1+b);default->0f;};
 }
 static int cooldown(int tier,int targets){return COOLDOWN[tier-1]*(targets==0?10:20);}
 static final int DRAW=40, END=120;
 static int edge(int ticks){return ticks>=56&&ticks<=END&&(ticks-DRAW)%16==0?(ticks-DRAW)/16-1:-1;}
 private PactShadowUltimateMath(){}
}
