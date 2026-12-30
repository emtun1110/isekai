package vn.isekai;

/** Responsive shared Sổ Dị Giới footprint. No animation or data can change its geometry. */
final class MenuFrame {
 private MenuFrame(){}
 record Bounds(int x,int y,int w,int h,int rail){
  int content(){return w-rail;}
 }
 static Bounds bounds(int sw,int sh){
  double z=Math.max(.01,Math.min(2.0,Math.min((sw-(sw>=560?24.:8.))/540,(sh-(sh>=330?18.:8.))/300)));
  int w=Math.max(1,(int)Math.floor(540*z)),h=Math.max(1,(int)Math.floor(300*z));
  int rail=w>=400&&h>=220?Math.round(w*116f/540):0;
  return new Bounds((sw-w)/2,(sh-h)/2,w,h,rail);
 }
 // Screen-space rectangles shared by keyboard, pointer and renderer.
 record Cell(int x,int y,int w,int h){
  boolean contains(int a,int b){return a>=x&&a<x+w&&b>=y&&b<y+h;}
 }
 record Toolbar(int x,int y,int w,int h,boolean narrow){
  int titleWidth(){return narrow?w-12:w-324;}
  Cell cell(int k){
   if(narrow){
    int l=(w-8)*(k%5)/5,r=(w-8)*(k%5+1)/5;
    return new Cell(x+5+l,y+19+(k/5)*18,r-l-2,16);
   }
   if(k>=14){
    int[] edges={0,71,150,172,194,257,314};int j=k-14;
    return new Cell(x+w-318+edges[j],y+4,edges[j+1]-edges[j]-2,16);
   }
   int l=(w-8)*(k%7)/7,r=(w-8)*(k%7+1)/7;
   return new Cell(x+5+l,y+23+k/7*19,r-l-2,17);
  }
  int hit(int a,int b){
   if(a<x||b<y||a>=x+w||b>=y+h)return -1;
   for(int k=0;k<20;k++)if(cell(k).contains(a,b))return k;
   return -2;
  }
 }
 static boolean compact(int w,int h){return h<310||w<488&&h<360;}
 static final int[] quick={16,17,18,8,11,20,12,13};
 static Cell quickCell(int sw,int sh,boolean top,int j){
  int width=Math.min(sw-8,480),caption=width>=375?110:width>=300?70:0;
  int x=(sw-width)/2+caption,y=top?4:sh-22;
  int span=width-caption;
  return new Cell(x+j*span/8,y,(j+1)*span/8-j*span/8-2,18);
 }
 static Toolbar toolbar(int sw,int sh,boolean top){
  int w=Math.min(540,Math.max(8,sw-8));boolean narrow=w<480;
  int h=narrow?94:64;
  return new Toolbar((sw-w)/2,top?3:sh-h-3,w,h,narrow);
 }
 static boolean towerAction(String a){
  return switch(a){case "nhanh","hai","ba","bon","nam","vao","tiep","huy","san","ve","phuc"->true;default->false;};
 }
}
