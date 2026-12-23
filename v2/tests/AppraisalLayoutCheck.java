package vn.isekai;
final class AppraisalLayoutCheck {
 static void check(boolean yes,String msg){if(!yes)throw new AssertionError(msg);}
 static boolean overlap(PactAppraisalLayout.Box a,PactAppraisalLayout.Box b){return a.x()<b.x()+b.w()&&b.x()<a.x()+a.w()&&a.y()<b.y()+b.h()&&b.y()<a.y()+a.h();}
 public static void main(String[] args){
  int layouts=0;
  for(int w:new int[]{200,240,320,420,480,640,854})for(int h:new int[]{170,180,220,240,270,330,480}){
   var l=new PactAppraisalLayout(w,h);for(int i=0;i<36;i++){
    var a=l.slot(i);check(a.x()>=0&&a.y()>=0&&a.x()+a.w()<=w&&a.y()+a.h()<=h&&a.w()>=16&&a.h()>=16,"native item visible");
    check(i<9?a.y()==l.hotY:a.y()<l.hotY,"exact Minecraft slot mapping");
    for(int j=i+1;j<36;j++)check(!overlap(a,l.slot(j)),"inventory slots distinct");
    for(int j=0;j<9;j++)check(!overlap(a,l.equipment(j)),"equipment row distinct");
    check(!overlap(a,l.sell),"sell button does not cover slots");
   }
   check(l.sell.y()>=l.hotY+l.cell,"footer sell remains below all 36 slots");
   check(l.gridY>=l.equipY+l.cell,"equipment does not cover bag");
   check(l.hotY>=l.gridY+3*l.cell,"hotbar distinct after 27 backpack slots");
   for(int i=0;i<9;i++){check(l.slot(i).x()==l.slot(9+i).x(),"exact nine-column native slot IDs");check(l.equipment(i).x()==l.slot(i).x(),"equipment alignment");}
   if(l.wide){check(l.inventory.right()<l.inspection.x(),"separate side panels");for(int i=0;i<36;i++)check(!overlap(l.slot(i),l.inspection),"bag never covers appraisal card");}
   check(!overlap(l.sell,l.detailButton),"detail and sell controls distinct");layouts++;
  }
  System.out.println("APPRAISAL NATIVE GRID PASS "+layouts+" LAYOUTS 27+9");
 }
}
