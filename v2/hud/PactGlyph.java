package vn.isekai;
final class PactGlyph {
 // Seven rows of seven pixels, one silhouette per destination.
 static final String[] glyphs={
 "083e6b7f6b3e08","41221408142241","2249773e1c3641","3e222a2622223e","7f49493e2a1c08",
 "41633e552a361c","63221408143663","3e417f49497f00","1c22361c3e6341","1c22221c060301",
 "1c2a494d41221c","0022552a081c36","081c3e7f222a3e","08127f00127f08","082a1c7f1c2a08",
 "3e140814223e7f","36497f2222223e","1c2a7f497f2a1c","082a773e772a08","1c22495d554141",
 "552a3e22362a7f","7f63554941417f","3c18142741017f","00366b41361c08","1c22494d41221c",
 "0808081c3e7f00","002a552a552a00","3e63415d41413e","492a1c087f081c","1c2a557f552a1c",
 "7f55552a41497f","0418377f7f361c","081c2a5d080808","77147700771477","081c36637f3e1c","7f493e2249497f","081c2a492a1c08","3f212d292d213f","227f417f45497f"};
 static String shape(int id){
  return switch(id){
   case 1->"0c183e0c187c30";
   case 3->"0036415549417f";
   case 16->"7f414949221c08";
   case 20->"2a3e3e2a3e3e3e";
   case 21->"007f635549417f";
   case 39->"08081c2a081c3e"; // farming
   case 40->"2263227f224163"; // redstone
   case 41->"083e7f1c3e7f00"; // Mây Đào
   case 42->"7f081c2a080808"; // tools
   case 43->"001c2a7f3e0000"; // Vân Mây
   case 44->"081c3e7f555d7f"; // home
   default->id>=0&&id<glyphs.length?glyphs[id]:glyphs[0];
  };
 }
 static void draw(PactOverlay p,int id,int x,int y,int c){drawShape(p,id,x,y,c,false);}
 static void drawThin(PactOverlay p,int id,int x,int y,int c){drawShape(p,id,x,y,c,true);}
 static boolean thinPixel(int[] rows,int i,int bit){
  return (rows[i]&bit)!=0&&(i==0||i==6||bit==1||bit==64||
   ((rows[i-1]&rows[i+1]&bit)==0)||(rows[i]&(bit<<1))==0||(rows[i]&(bit>>1))==0);
 }
 static void drawShape(PactOverlay p,int id,int x,int y,int c,boolean thin){
  String shape=shape(id);
  int[] rows=new int[7];
  for(int i=0;i<7;i++)rows[i]=Integer.parseInt(shape,i*2,i*2+2,16);
  for(int i=0;i<7;i++)for(int j=0;j<7;j++){
   int bit=64>>j;
   if(thin?thinPixel(rows,i,bit):(rows[i]&bit)!=0)p.rect(x+1+j,y+1+i,1,1,c);
  }
 }
}
