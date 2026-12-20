package vn.isekai;

/** Charge recovery bank for near-ready ordinary weapon hits; never changes attack attributes. */
final class PactTreeCadenceMath {
 private double bank;
 static double repair(double charge){
  if(!Double.isFinite(charge)||charge<.90||charge>=.9999)return 0;
  return 1/(.2+.8*charge*charge)-1;
 }
 void clear(){bank=0;}
 void earn(double basis){
  if(Double.isFinite(basis)&&basis>0)bank=Math.min(.20,bank+Math.min(87,basis)/10_000);
 }
 double offer(double charge){
  double needed=repair(charge);
  if(needed<=0||bank+1.0e-12<needed)return 0;
  bank=Math.max(0,bank-needed);
  return needed;
 }
}
