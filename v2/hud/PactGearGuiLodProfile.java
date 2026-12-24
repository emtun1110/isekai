package vn.isekai;
/** Mathematical guard for small native GUI icons. Full-size render models
 * remain untouched; malformed/unknown vertices are always retained. */
final class PactGearGuiLodProfile {
 static final double MAX_PHYSICAL_ICON=40.,MAX_MODEL_PIXEL_AREA=.08;
 static boolean smallIcon(double poseScale,double guiScale){return Double.isFinite(poseScale)&&Double.isFinite(guiScale)&&poseScale>0&&guiScale>0&&poseScale*guiScale<=MAX_PHYSICAL_ICON;}
 static double area(int[] packed){
  if(packed==null||packed.length%4!=0||packed.length/4<3)return Double.NaN;
  int s=packed.length/4;double[] p=new double[12];
  for(int i=0;i<4;i++)for(int j=0;j<3;j++){p[i*3+j]=Float.intBitsToFloat(packed[i*s+j]);if(!Double.isFinite(p[i*3+j]))return Double.NaN;}
  return 128*(cross(p,0,3,6)+cross(p,0,6,9)); // normalized area x 16^2
 }
 private static double cross(double[] p,int a,int b,int c){
  double x=p[b]-p[a],y=p[b+1]-p[a+1],z=p[b+2]-p[a+2],u=p[c]-p[a],v=p[c+1]-p[a+1],w=p[c+2]-p[a+2];
  return Math.sqrt((y*w-z*v)*(y*w-z*v)+(z*u-x*w)*(z*u-x*w)+(x*v-y*u)*(x*v-y*u));
 }
 static boolean omit(int[] packed){double v=area(packed);return Double.isFinite(v)&&v<MAX_MODEL_PIXEL_AREA;}
}
