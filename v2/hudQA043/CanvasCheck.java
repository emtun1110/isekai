package vn.isekai;
final class CanvasCheck {
 public static void main(String[] args){
  int checks=0;
  // Scale 1 at 1280x720 should no longer look like a tiny centered dialog.
  var lowScale=MenuFrame.bounds(1280,720);
  assert lowScale.w()==1080&&lowScale.h()==600&&lowScale.x()==100&&lowScale.y()==60;
  assert MenuFrame.bounds(640,360).w()>=600;
  for(int w=240;w<=1920;w+=7)for(int h=160;h<=1080;h+=13){
   var f=MenuFrame.bounds(w,h);
   assert f.x()>=4&&f.y()>=4&&f.x()+f.w()<=w-4&&f.y()+f.h()<=h-4;
   if(w>=640&&h>=360)assert f.w()>=600&&f.h()>=335&&f.rail()>=120;
   for(boolean top:new boolean[]{true,false}){
    var panel=MenuFrame.toolbar(w,h,top);
    for(int k=0;k<20;k++){
     var a=panel.cell(k);
     assert a.x()>=0&&a.y()>=0&&a.x()+a.w()<=w&&a.y()+a.h()<=h;
     assert panel.hit(a.x(),a.y())==k&&panel.hit(a.x()+a.w()-1,a.y()+a.h()-1)==k;
     assert panel.hit(a.x()+a.w(),a.y())==-2;
     checks++;
    }
   }
  }
  System.out.println("HUD CONTROL GEOMETRY PASS "+checks);
 }
}