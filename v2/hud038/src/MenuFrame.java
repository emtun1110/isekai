package vn.isekai;

/** Compact shared Sổ Dị Giới footprint. No animation or data can change its geometry. */
final class MenuFrame {
 private MenuFrame(){}
 record Bounds(int x,int y,int w,int h,int rail){
  int content(){return w-rail;}
 }
 static Bounds bounds(int sw,int sh){
  double z=Math.max(.01,Math.min(5./6,Math.min((sw-8.)/540,(sh-8.)/300)));
  int w=Math.max(1,(int)Math.floor(540*z)),h=Math.max(1,(int)Math.floor(300*z));
  int rail=w>=420&&h>=220?Math.round(w*105f/540):0;
  return new Bounds((sw-w)/2,(sh-h)/2,w,h,rail);
 }
 static boolean towerAction(String a){
  return switch(a){case "nhanh","hai","ba","bon","nam","vao","tiep","huy","san","ve","phuc"->true;default->false;};
 }
}
