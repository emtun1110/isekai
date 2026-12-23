package vn.isekai;
/** Pure responsive geometry. Display order never changes Minecraft slots: 0–8 hotbar, 9–35 backpack. */
final class PactAppraisalLayout {
 record Box(int x,int y,int w,int h){
  boolean has(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
  int right(){return x+w;}int bottom(){return y+h;}
 }
 final boolean wide;
 final int x,y,w,h,cell,gridX,gridY,hotY,equipY,topY,listRows,footerY,summaryY;
 final Box sell,back,inventory,inspection,focus,list,detailButton;
 PactAppraisalLayout(int sw,int sh){
  w=Math.min(660,sw-8);h=Math.min(sw>=420?300:360,sh-8);x=(sw-w)/2;y=(sh-h)/2;wide=w>=412&&h>=232;
  int sellWidth=Math.min(w-64,wide?132:108);
  footerY=y+h-21;sell=new Box(x+w-sellWidth-7,footerY,sellWidth,16);
  back=new Box(x+6,y+5,wide?66:15,14);
  topY=y+22;summaryY=topY;
  if(wide){
   int left=(w-24)/2,right=w-24-left,bodyY=y+35,bodyH=footerY-bodyY-6;
   inventory=new Box(x+8,bodyY,left,bodyH);inspection=new Box(inventory.right()+8,bodyY,right,bodyH);
   cell=Math.max(17,Math.min(25,Math.min((left-12)/9,(bodyH-68)/5)));
   gridX=inventory.x()+(left-cell*9)/2;equipY=bodyY+28;
   gridY=equipY+cell+14;hotY=gridY+cell*3+13;
   int focusH=Math.min(78,Math.max(62,bodyH*36/100));
   focus=new Box(inspection.x()+6,bodyY+22,right-12,focusH);
   detailButton=new Box(focus.right()-53,focus.bottom()-15,49,12);
   int listY=focus.bottom()+14,listBottom=inspection.bottom()-28;
   listRows=Math.max(1,(listBottom-listY)/19);
   list=new Box(inspection.x()+6,listY,right-12,listRows*19);
  }else{
   inventory=new Box(x+5,y+39,w-10,footerY-y-42);
   inspection=new Box(x+5,summaryY,w-10,20);focus=inspection;
   cell=Math.max(17,Math.min(25,Math.min((w-36)/9,(h-73)/5)));
   gridX=x+w-9*cell-9;equipY=y+42;gridY=equipY+cell+4;hotY=gridY+cell*3+3;
   detailButton=new Box(inspection.right()-49,inspection.y()+2,46,13);
   listRows=0;list=new Box(0,0,0,0);
  }
 }
 Box slot(int i){if(i<0||i>=36)throw new IllegalArgumentException("inventory slot");int visual=i<9?i:i-9;return new Box(gridX+visual%9*cell,i<9?hotY:gridY+visual/9*cell,cell-1,cell-1);}
 Box equipment(int pageIndex){return new Box(gridX+pageIndex*cell,equipY,cell-1,cell-1);}
}
