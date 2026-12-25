package vn.isekai;

/** Distinct visual identities. The server owns the winner and timing. All geometry
 * remains inside the allocated wheel panel and is bounded independent of FPS. */
final class PactOrbitVisual {
 record Theme(int primary,int accent,int points,int loops,int motif){}
 static Theme theme(int t){return switch(t){
  case 0 -> new Theme(0xff65eed8,0xff69b9ff,8,3,0);
  case 1 -> new Theme(0xffc681ff,0xffffc8fc,10,4,1);
  case 4 -> new Theme(0xfffba26b,0xffffd380,12,4,2);
  case 5 -> new Theme(0xff8ecadf,0xffdbf6ff,8,3,3);
  case 6 -> new Theme(0xffff6c91,0xffffdc95,12,5,4);
  case 7 -> new Theme(0xff75b9ff,0xffe8efff,10,4,5);
  case 8 -> new Theme(0xff8af4b7,0xffe4ffa2,6,3,6);
  default -> new Theme(0xffffd06e,0xffff99ed,12,6,7);
 };}
 static void draw(PactOverlay p,int t,boolean spin,int grade,double u,int cx,int cy,int r,int color){
  Theme th=theme(t);u=Math.max(0,Math.min(1,u));
  double angle=spin?Math.PI*2*th.loops*(1-Math.pow(1-u,3)):u*1.5;
  int rings=spin?3:Math.min(5,2+grade/2);
  for(int ring=0;ring<rings;ring++){
   int rr=Math.max(4,r-5-ring*5);int opacity=ring==0?210:125;
   for(int j=0;j<96;j++){
    double theta=j*Math.PI/48+angle*(ring%2==0?1:-1);
    int radius=rr+(int)(Math.cos(theta*th.points)*Math.min(3,rr/5));
    int px=cx+(int)(Math.cos(theta)*radius),py=cy+(int)(Math.sin(theta)*radius);
    int c=(opacity<<24)|((j%12<3?th.accent:color)&0xffffff);
    p.rect(px,py,j%12==0?2:1,j%12==0?2:1,c);
   }
  }
  int n=spin?th.points:Math.min(60,th.points+grade*7);
  for(int j=0;j<n;j++){
   double a=j*2.399963+angle*(j%2==0?1:-1);
   double frac=spin?.40+.42*(.5+.5*Math.sin(j*1.91+u*14)):.18+.76*Math.min(1,u*2)*(1-(j%5)*.12);
   int x=cx+(int)(Math.cos(a)*r*frac),y=cy+(int)(Math.sin(a)*r*frac),s=grade>=4&&!spin?2:1;
   int c=j%3==0?th.accent:color;
   p.rect(x-s,y,s*2+1,1,c);p.rect(x,y-s,1,s*2+1,c);
  }
  // Different central motifs: arcane spokes, star, blade, orbit, blade cross,
  // arrow arc, crystal, or celestial crown; not a pretend winning item.
  int spokes=th.points/2;
  for(int j=0;j<spokes;j++){
   double a=j*Math.PI*2/spokes+(spin?angle*.25:0)+th.motif*.18;
   int len=Math.max(4,r/3);
   for(int z=2;z<len;z++){
    int x=cx+(int)(Math.cos(a)*z),y=cy+(int)(Math.sin(a)*z);
    p.rect(x,y,1,1,j%2==0?th.accent:color);
   }
  }
  int core=Math.max(3,r/8);
  for(int row=-core;row<=core;row++){
   int half=Math.max(0,core-Math.abs(row));p.rect(cx-half,cy+row,half*2+1,1,row%3==0?th.accent:color);
  }
 }
}
