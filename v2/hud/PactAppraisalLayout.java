package vn.isekai;
/** Pure responsive geometry: inventory slots retain their Minecraft IDs (0-8 hotbar, 9-35 backpack). */
final class PactAppraisalLayout {
 record Box(int x,int y,int w,int h){boolean has(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}}
 final int x,y,w,h,cell,gridX,gridY,hotY,equipY,topY,listRows;
 final Box sell,back;
 PactAppraisalLayout(int sw,int sh){
  w=Math.min(480,sw-8);h=Math.min(330,sh-8);x=(sw-w)/2;y=(sh-h)/2;
  cell=Math.max(17,Math.min(22,Math.min((w-16)/9,(h-78)/5)));
  gridX=x+(w-cell*9)/2;hotY=y+h-cell-3;gridY=hotY-cell*3-3;equipY=gridY-cell-5;
  topY=y+25;listRows=Math.max(1,(equipY-topY-17)/20);
  sell=new Box(x+w-72,y+5,62,17);back=new Box(x+6,y+5,22,17);
 }
 Box slot(int i){if(i<0||i>=36)throw new IllegalArgumentException("inventory slot");int visual=i<9?i:i-9;return new Box(gridX+visual%9*cell,i<9?hotY:gridY+visual/9*cell,cell-1,cell-1);}
 Box equipment(int pageIndex){return new Box(gridX+pageIndex*cell,equipY,cell-1,cell-1);}
}
