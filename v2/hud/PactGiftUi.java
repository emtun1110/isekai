package vn.isekai;
final class PactGiftUi {
 record Request(int op,int serial,String code){
  boolean valid(){return serial>0&&op>=0&&op<=2&&code!=null&&(op==1?code.matches("[A-Za-z0-9_-]{1,48}"):code.isEmpty());}
 }
 record Layout(int x,int y,int w,int h,int inputY,int buttonsY,int statusY,int backY){}
 static Layout layout(int w,int h){
  int pw=Math.min(380,Math.max(1,w-12)),ph=Math.min(230,Math.max(1,h-8)),x=(w-pw)/2,y=(h-ph)/2;
  return new Layout(x,y,pw,ph,y+34,y+58,y+82,y+ph-23);
 }
}
