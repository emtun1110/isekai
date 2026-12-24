package vn.isekai;
import java.util.*;
import java.util.function.ToIntFunction;
/** Display-only tooltip budget; full native lore remains accessible in scrollable detail. */
final class PactTooltipBounds {
 record Box(int x,int y,int w,int h){}
 record Anchor(int x,int y){}
 // DefaultTooltipPositioner measures only text and reserves three pixels
 // below it; TooltipRenderUtil actually paints a four-pixel background.
 // Adjust only an out-of-bounds default pointer anchor, not the tooltip text.
 static Anchor clampDefault(int sw,int sh,int mx,int my,int w,int h){
  if(w+8>sw||h+8>sh)return new Anchor(mx,my);
  int x=mx+12,y=my-12;if(x+w>sw)x=Math.max(4,mx-12-w);if(y+h+3>sh)y=sh-h-3;
  if(x<4||x+w+4>sw)mx=Math.max(4,Math.min(sw-w-4,x))-12;
  if(y<4||y+h+4>sh)my=Math.max(4,Math.min(sh-h-4,y))+12;
  return new Anchor(mx,my);
 }
 // Forge may narrow the native tooltip *after* Gather to the available
 // side of the pointer. At screen center the smaller possible room is
 // screen/2-20; budget at this safe width, never at screen-16.
 static int nativeWidth(int screen,int requested){return Math.max(1,Math.min(Math.max(1,screen/2-20),requested>0?Math.min(requested,300):300));}
 static int rowBudget(int height){return Math.max(1,(height-32)/10);}
 static int prefixRows(List<Integer> styledRows,int height,int noteRows){
  int budget=rowBudget(height),total=0;for(int n:styledRows){total+=Math.max(1,n);if(total>budget)break;}
  if(total<=budget)return styledRows.size();
  budget=Math.max(1,budget-Math.max(1,noteRows));int count=0,used=0;
  for(int n:styledRows){n=Math.max(1,n);if(used+n>budget)break;used+=n;count++;}return count;
 }
 private static int rows(String value,int width,ToIntFunction<String> measure,int limit){
  if(value==null||value.isBlank())return 1;int rows=0;String tail=value.strip();
  while(!tail.isEmpty()&&rows<limit){
   if(measure.applyAsInt(tail)<=width){rows++;break;}
   int lo=0,hi=tail.codePointCount(0,tail.length());
   while(lo<hi){int mid=(lo+hi+1)/2;int end=tail.offsetByCodePoints(0,mid);if(measure.applyAsInt(tail.substring(0,end))<=width)lo=mid;else hi=mid-1;}
   int n=tail.offsetByCodePoints(0,lo);
   if(n==0)n=tail.offsetByCodePoints(0,1);
   else if(n<tail.length()){int split=tail.lastIndexOf(' ',n);if(split>0)n=split;}
   rows++;tail=tail.substring(n).stripLeading();
  }return Math.max(1,rows);
 }
 static int prefix(List<String> lines,int width,int height,String note,ToIntFunction<String> measure){
  int budget=rowBudget(height),total=0;
  for(String line:lines){total+=rows(line,width,measure,budget-total+1);if(total>budget)break;}
  if(total<=budget)return lines.size();
  budget=Math.max(1,budget-rows(note,width,measure,budget+1));int used=0,count=0;
  for(String line:lines){int n=rows(line,width,measure,budget-used+1);if(used+n>budget)break;used+=n;count++;}
  return count;
 }
 static Box summary(int sw,int sh,int footer,int mx,int my,int desiredWidth,int lines){
  int w=Math.min(Math.max(1,sw-8),Math.max(1,desiredWidth));int h=Math.min(Math.max(1,footer-8),Math.max(1,lines*11+8));
  int x=mx+12+w<=sw-4?mx+12:mx-10-w;
  x=Math.max(4,Math.min(sw-w-4,x));int y=Math.max(4,Math.min(Math.min(sh-h-4,footer-h-3),my+8));
  return new Box(x,y,w,h);
 }
}
