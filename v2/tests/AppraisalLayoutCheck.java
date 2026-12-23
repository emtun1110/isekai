package vn.isekai;
final class AppraisalLayoutCheck {
 static void check(boolean yes,String msg){if(!yes)throw new AssertionError(msg);}
 static boolean overlap(PactAppraisalLayout.Box a,PactAppraisalLayout.Box b){return a.x()<b.x()+b.w()&&b.x()<a.x()+a.w()&&a.y()<b.y()+b.h()&&b.y()<a.y()+a.h();}
 public static void main(String[] args){
  int layouts=0;
  for(int w:new int[]{200,240,320,480,854})for(int h:new int[]{170,220,330,480}){
   var l=new PactAppraisalLayout(w,h);for(int i=0;i<36;i++){
    var a=l.slot(i);check(a.x()>=0&&a.y()>=0&&a.x()+a.w()<=w&&a.y()+a.h()<=h&&a.w()>=16&&a.h()>=16,"native item visible");
    check(i<9?a.y()==l.hotY:a.y()<l.hotY,"exact Minecraft slot mapping");
    for(int j=i+1;j<36;j++)check(!overlap(a,l.slot(j)),"inventory slots distinct");
    for(int j=0;j<9;j++)check(!overlap(a,l.equipment(j)),"equipment row distinct");
    check(!overlap(a,l.sell),"sell button does not cover slots");
   }
   check(l.topY+11+17<=l.equipY-12,"detail and status above inventory");layouts++;
  }
  System.out.println("APPRAISAL NATIVE GRID PASS "+layouts+" LAYOUTS 27+9");
 }
}
