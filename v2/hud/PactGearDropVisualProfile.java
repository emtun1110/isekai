package vn.isekai;
/** Only bounds the existing optional rare-item beam; never increases the
 * installed Loot Beams user's own smaller or disabled config settings. */
final class PactGearDropVisualProfile {
 static final int ALPHA=0,RADIUS=1,HEIGHT=2,OFFSET=3,GLOW=4;
 static double clamp(int property,double existing,int grade,int mode){
  if(grade<5||grade>12||!Double.isFinite(existing))return existing;
  int quality=Math.max(0,Math.min(2,mode));double rank=(grade-5)/7.;
  double bound=switch(property){
   case ALPHA->quality==0?.46:quality==1?.30:.16;
   case RADIUS->quality==0?.31:quality==1?.22:.14;
   case HEIGHT->quality==0?.70+.22*rank:quality==1?.50+.15*rank:.32+.09*rank;
   case OFFSET->.12;
   case GLOW->quality==0?.34:quality==1?.24:.12;
   default->existing;
  };
  return Math.min(existing,bound);
 }
}
