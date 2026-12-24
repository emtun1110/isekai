package vn.isekai;
record TreasureLayout(int x,int y,int w,int h){
 record Box(int x,int y,int w,int h){boolean contains(double px,double py){return px>=x&&px<x+w&&py>=y&&py<y+h;}}
 static final int GUI_ITEM_Z=150;
 static TreasureLayout make(int screenW,int screenH){
  int w=Math.min(398,Math.max(1,screenW-16)),h=Math.min(236,Math.max(1,screenH-12));
  return new TreasureLayout((screenW-w)/2,(screenH-h)/2,w,h);
 }
 Box button(){int bw=Math.min(150,w-22);return new Box(x+(w-bw)/2,y+h-28,bw,21);}
 Box card(){
  int top=y+37,bottom=y+h-39,width=Math.min(204,w-24);
  return new Box(x+(w-width)/2,top,width,Math.max(25,bottom-top));
 }
 record RevealMotion(int openStage,int chestCenter,int chestSize,int mouthY,double beamStrength,int orbY,int orbSize){}
 static double clamp01(double v){return Math.max(0,Math.min(1,v));}
 static double smooth(double v){v=clamp01(v);return v*v*(3-2*v);}
 // Pure layout/timing: visual only, never controls receipt or claim eligibility.
 RevealMotion revealMotion(double t){
  t=clamp01(t);
  int stage=t>=.62?2:t>=.43?1:0;
  int base=y+h/2-8,originalSize=Math.max(16,Math.min(104,h-95));
  double lift=smooth((t-.70)/.30);
  boolean roomy=h>=158&&w>=132;
  int chestCenter=Math.max(y+34,Math.min(y+h-45,base+(roomy?(int)Math.round(13*lift):0)));
  int chestSize=Math.max(16,originalSize-(roomy?(int)Math.round(originalSize*.23*lift):0));
  int mouthY=Math.max(y+37,Math.min(y+h-49,chestCenter-chestSize/15));
  double beam=stage==2?Math.sin(Math.PI*clamp01((t-.62)/.38)):0;
  int size=roomy&&t>=.70?Math.max(16,Math.min(26,Math.min((h-110)/2,16+(int)(10*lift)))):0;
  int start=base-8,end=Math.min(start,y+54);
  int prizeY=Math.max(y+34+size/2,Math.min(y+h-48-size/2,start-(int)Math.round((start-end)*lift)));
  return new RevealMotion(stage,chestCenter,chestSize,mouthY,beam,prizeY,size);
 }
 static int visibleGrade(int sealed,int actual,boolean revealed){
  return Math.max(0,Math.min(12,revealed?actual:sealed));
 }
 static int signature(int grade){return grade>=11?3:grade>=9?2:grade>=5?1:0;}
 // Single one-second celebration envelope with a smooth attack and no strobe.
 static double celebration(double seconds){
  if(seconds<=0||seconds>=1)return 0;
  return smooth(seconds/.13)*(1-smooth((seconds-.18)/.82));
 }
 record BurstProfile(int rays,int layers,int particles,double duration,double span,double opacity){}
 static BurstProfile burst(int grade){
  int g=Math.max(1,Math.min(12,grade));
  return new BurstProfile(4+(g-1)*20/11,1+(g-1)/3,10+4*g,.55+.105*g,.30+.058*g,.40+.045*g);
 }
 static double burstFade(BurstProfile f,double seconds){
  if(seconds<=0||seconds>=f.duration())return 0;
  return smooth(seconds/.10)*(1-smooth((seconds-.18)/(f.duration()-.18)));
 }
 // Visual inertia: short damped recoil as each lid pose changes.
 static double hingeKick(double t){
  double v=0;
  for(double start:new double[]{.43,.62}){
   double dt=t-start;
   if(dt>=0&&dt<.18)v+=2.6*Math.exp(-dt*20)*Math.sin(dt*36);
  }
  return Math.max(-3,Math.min(3,v));
 }
 static double seamGlow(double t){return smooth((t-.25)/.18)*(1-smooth((t-.44)/.18));}
 static double rewardSettle(double seconds){
  if(seconds>=.60)return 1;
  double t=Math.max(0,seconds);
  if(t<=.31)return .40+.65*smooth(t/.31);
  return 1+.05*(1-smooth((t-.31)/.29));
 }
 static double cameraZoom(double t){return .86+.20*smooth(t/.58)-.10*smooth((t-.72)/.28);}
 static double cameraYaw(double t){return .24-.38*smooth(t/.66)+.14*smooth((t-.70)/.30);}
 static double sceneFocus(double t){return smooth(t/.40)*(1-.22*smooth((t-.80)/.20));}
 static int shards(int grade){return grade>=9?4+2*(Math.min(12,grade)-9):0;}
 record SoundCue(String id,float volume,float pitch){}
 // Existing vanilla game sound events, not generated audio. Sealed stages
 // never depend on the hidden reward; only the final two cues use actual grade.
 static SoundCue soundCue(int stage,int sealed,int actual){
  int known=Math.max(0,Math.min(12,sealed)),g=Math.max(1,Math.min(12,actual));
  return switch(stage){
   case 0->new SoundCue("block.enchantment_table.use",.28f,.88f+known*.018f);
   case 1->new SoundCue("block.chest.open",.48f,.88f+known*.018f);
   case 2->new SoundCue("block.amethyst_block.chime",.35f,1.03f+known*.020f);
   case 3->new SoundCue(g>=11?"entity.firework_rocket.large_blast":g>=9?"entity.firework_rocket.blast":g>=5?"block.amethyst_block.break":"block.amethyst_block.chime",.24f+g*.030f,1.22f-g*.034f);
   default->new SoundCue(g>=11?"block.beacon.activate":g>=9?"entity.firework_rocket.twinkle":"block.amethyst_block.chime",.10f+g*.025f,.94f+g*.027f);
  };
 }
 static double previewOffset(double angle){return Math.sin(angle)*(GUI_ITEM_Z-GUI_ITEM_Z);}
}
