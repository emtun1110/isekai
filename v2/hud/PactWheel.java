package vn.isekai;
import static vn.isekai.PactWire.*;
final class PactWheel {
 static final int[] gem={0xff63edf3,0xffdd93ff,0xffffab68,0xffc1deff,0xffffdf66};
 static final int gold=0xffffda80;
 static void jewel(SmartDesk s,int x,int y,int c){
  s.box(x-3,y-3,7,7,0x45293251);
  s.box(x-1,y-3,3,7,c);s.box(x-3,y-1,7,3,c);s.box(x-1,y-1,2,2,0xffffffff);
 }
 static boolean decorate(boolean drawn,SmartDesk s){
  if(!drawn)return false;
  var v=Boutique.view(s);
  int winner=v.spin.charAt(5)-'0';
  double progress=Math.min(1,(System.nanoTime()-v.time)/1.5e9);
  int color=gem[palette==1?1:0],x=s.x+64,y=s.y+93;
  if(s.h<210){
   s.box(s.x+4,s.y+23,(int)((s.w-8)*progress),2,color);
   return true;
  }
  double angle=winner==8?(System.nanoTime()%8000000000L)/1e9:(16+winner)*(1-Math.pow(1-progress,3));
  for(int k=0;k<64;k++){
   double a=k/8.0;
   int dx=Boutique.dx(a,49),dy=Boutique.dx(a+2,49);
   if(k%8==0)jewel(s,x+dx,y-dy,k/8==winner&&progress>=1?0xffffffff:gold);
   else s.box(x+dx-1,y-dy-1,2,2,(k&1)==0?color:0xff977453);
  }
  for(int k=7;k>=0;k--){
   double a=angle-k*0.115;
   int size=k==0?5:3;
   s.box(x+Boutique.dx(a,46)-size/2,y-Boutique.dx(a+2,46)-size/2,size,size,((255-k*30)<<24)|(color&0xffffff));
  }
  return true;
 }
 /** Legacy renderer used to draw a second header at RETURN. Minecraft
  * batches text and fills at the same depth; both headers became visible.
  * All reveal visuals now live inside their actual content panel. */
 static void banner(SmartDesk s){}
 static void chestAccent(SmartDesk s,int type,int x,int y){
  double t=(System.nanoTime()-reveal)/1e9;
  if(reveal==0||t<0||t>4.2||palette!=type+2)return;
  int c=gem[palette];
  for(int i=0;i<(rare?14:8);i++){
   double a=i*2.4+t*3;
   s.box(x+(int)(Math.cos(a)*23),y+(int)(Math.sin(a)*8),2,2,i%2==0?gold:c);
  }
  jewel(s,x-25,y,c);jewel(s,x+25,y,c);
 }
}
