package vn.isekai;
final class PactNormalAim {
 static double hit(double x,double y,double z,double dx,double dy,double dz,double ax,double ay,double az,double bx,double by,double bz,double limit){
  double[] origin={x,y,z},direction={dx,dy,dz},min={ax,ay,az},max={bx,by,bz};
  if(!Double.isFinite(limit)||limit<0)return Double.POSITIVE_INFINITY;
  double lo=0,hi=limit;
  for(int i=0;i<3;i++){
   if(!Double.isFinite(origin[i])||!Double.isFinite(direction[i])||!Double.isFinite(min[i])||!Double.isFinite(max[i])||min[i]>max[i])return Double.POSITIVE_INFINITY;
   if(Math.abs(direction[i])<1e-8){if(origin[i]<min[i]||origin[i]>max[i])return Double.POSITIVE_INFINITY;continue;}
   double a=(min[i]-origin[i])/direction[i],b=(max[i]-origin[i])/direction[i];
   lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));if(lo>hi)return Double.POSITIVE_INFINITY;
  }
  return lo;
 }
}
