package vn.isekai;
public class Gift3UiCheck{
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] a){
  for(int w:new int[]{240,320,480,640,960})for(int h:new int[]{160,180,240,360,540}){
   var b=PactGiftUi.layout(w,h);
   check(b.x()>=0&&b.y()>=0&&b.x()+b.w()<=w&&b.y()+b.h()<=h);
   check(b.buttonsY()>b.inputY()+18&&b.statusY()>b.buttonsY()+20&&b.backY()>b.statusY()+18&&b.backY()+20<=b.y()+b.h());
  }
  check(new PactGiftUi.Request(1,42,"NOEL").valid());
  check(!new PactGiftUi.Request(1,42,"a b").valid());
  check(!new PactGiftUi.Request(0,42,"other").valid());
  check(!new PactGiftUi.Request(3,42,"").valid());
  check(!new PactGiftUi.Request(1,0,"NOEL").valid());
  System.out.println("GIFT3 UI PASS");
 }
}
