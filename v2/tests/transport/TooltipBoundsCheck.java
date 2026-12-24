package vn.isekai;
import java.util.*;
final class TooltipBoundsCheck{
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var lines=new ArrayList<String>();for(int i=0;i<35;i++)lines.add("Thông tin trang bị cấp cao "+i);
  for(int w:new int[]{200,240,320,480,854})for(int h:new int[]{170,220,240,480}){
   int width=PactTooltipBounds.nativeWidth(w,-1);
   // Forge narrows a wide tooltip against pointer-side room after Gather.
   // The previous width estimate 304 at 320x240 rendered 278px tall.
   for(int mx=0;mx<w;mx++){int actual=mx>w/2?mx-20:w-16-mx;ok(width<=actual,"post-Gather native width at "+w+" pointer "+mx);}
   int n=PactTooltipBounds.prefix(lines,width,h,"Mở Thu mua → Chi tiết",x->x.length()*6);
   ok(width<=w-16&&n<=lines.size()&&n>0,"native bounds");
   if(h<=240)ok(n<lines.size(),"long native tooltip must be shortened");
   for(int mx:new int[]{0,w/2,w-1})for(int my:new int[]{0,h/2,h-1}){
    var b=PactTooltipBounds.summary(w,h,h-25,mx,my,170,5);ok(b.x()>=0&&b.y()>=0&&b.x()+b.w()<=w&&b.y()+b.h()<=h-25,"summary does not cover sale footer");
   }
  }
  // Exact vanilla DefaultTooltipPositioner clamps y to sh-textHeight-3,
  // but the background border extends 4px: 1px RED at actual 320x240.
  for(int w:new int[]{200,240,320,480,640,854})for(int h:new int[]{170,220,240,360,480})for(int mx:new int[]{0,w/2,w-1})for(int my:new int[]{0,h/2,h-1}){
   int tw=Math.min(140,w-16),th=Math.max(10,h-40);var a=PactTooltipBounds.clampDefault(w,h,mx,my,tw,th);
   int x=a.x()+12;if(x+tw>w)x=Math.max(4,a.x()-12-tw);int y=a.y()-12;if(y+th+3>h)y=h-th-3;
   ok(x>=4&&y>=4&&x+tw+4<=w&&y+th+4<=h,"native background border inside viewport");
  }
  ok(PactTooltipBounds.prefixRows(List.of(2,3,4,4,4,4,4),170,2)==3,"exact styled wrapping includes note budget");
  ok(PactTooltipBounds.prefix(List.of("Tên","Độ bền 10/10"),200,170,"Chi tiết",x->x.length()*6)==2,"short native tooltip remains intact");
  System.out.println("TOOLTIP BOUNDS PASS 180 HOVER POSITIONS LONG/SHORT NATIVE PREFIX");
 }
}
