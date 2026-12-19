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
 "7f55552a41497f","0418377f7f361c","081c2a5d080808","77147700771477","081c36637f3e1c","7f493e2249497f","081c2a492a1c08","3f212d292d213f"};
 static void draw(PactOverlay p,int id,int x,int y,int c){
  String rows=glyphs[id];
  for(int i=0;i<7;i++){
   int bits=Integer.parseInt(rows,i*2,i*2+2,16);
   for(int j=0;j<7;j++)if((bits&(64>>j))!=0)p.rect(x+1+j,y+1+i,1,1,c);
  }
 }
}
