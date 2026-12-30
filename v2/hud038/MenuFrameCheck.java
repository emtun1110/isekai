package vn.isekai;
final class MenuFrameCheck {
 static void ok(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  for(int[] s:new int[][]{{1280,720},{1920,1080},{854,480},{640,360},{426,240},{320,180},{240,160}}){
   var f=MenuFrame.bounds(s[0],s[1]);ok(f.x()>=4&&f.y()>=4);
   ok(f.w()<=1080&&f.h()<=600&&f.x()*2+f.w()<=s[0]&&f.y()*2+f.h()<=s[1]);
   ok(f.rail()+f.content()==f.w());
   ok(Math.abs(f.w()/540.0-f.h()/300.0)<.005);
  }
  ok(MenuFrame.bounds(854,480).equals(MenuFrame.bounds(854,480)));
  ok(MenuFrame.towerAction("nhanh")&&MenuFrame.towerAction("hai")&&MenuFrame.towerAction("nam"));
  ok(!MenuFrame.towerAction("nv")&&!MenuFrame.towerAction("g0")&&!MenuFrame.towerAction("nhanh 1"));
  ok(!PactGlyph.shape(44).equals(PactGlyph.shape(0)));
  for(int id=-1;id<=80;id++){
   String glyph=PactGlyph.shape(id);ok(glyph.matches("[0-9a-f]{14}"));
  }
  System.out.println("MENU FRAME PASS");
 }
}
