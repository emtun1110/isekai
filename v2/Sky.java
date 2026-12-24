import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;
class Sky {
 Graphics2D g;Random r=new Random(571);
 Color c(int n){return new Color(n);}
 int rnd(int n){return r.nextInt(n);}
 void poly(int col,int...a){Polygon p=new Polygon();for(int i=0;i<a.length;i+=2)p.addPoint(a[i],a[i+1]);g.setColor(c(col));g.fill(p);}
 void box(int x,int y,int w,int h,int col){g.setColor(c(col));g.fillRect(x,y,w,h);}
 void blossom(int x,int y,int w){
 for(int i=0;i<90;i++){int dx=rnd(w*2)-w,dy=rnd(w)-w/2;if(dx*dx+dy*dy*3>w*w)continue;
 int s=2+rnd(7);box(x+dx,y+dy,s,s-1,(dy>0?new int[]{0x944766,0x73395f,0xc5688a}:new int[]{0xf797b3,0xffbfca,0xe67a9b})[rnd(3)]);}
 }
 void tower(int x,int y,int w,int h){
 int t=y-h;
 box(x-w,t,2*w,h,0xb8a7bc);box(x-w,t,w+3,h,0x605e87);box(x+w-3,t,3,h,0xffdebe);
 for(int j=t+5;j<y-3;j+=13){for(int i=x-w+3;i<x+w-2;i+=6)box(i,j,2,6,rnd(3)>0?0xffdf97:0x454775);}
 for(int i=0;i<2;i++){
 int b=t+3-i*w, q=w+5-i*3;
 poly(0x253359,x-q,b,x,b-w*2,x+q,b);poly(0x536692,x,b-w*2,x+q,b,x+2,b);
 box(x-q,b,q*2,2,0xffce91);}
 box(x-1,t-w*3-9,2,14,0xffcb80);
 poly(0xee687b,x+1,t-w*3-9,x+12,t-w*3-6,x+1,t-w*3-3);
 }
 BufferedImage render(){
 BufferedImage im=new BufferedImage(840,245,2);g=im.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
 g.setPaint(new GradientPaint(0,0,c(0x132446),0,236,c(0xee9da1)));g.fillRect(0,0,840,245);
 for(int i=0;i<170;i++){int x=rnd(840),y=rnd(130);box(x,y,1+rnd(2),1,0xffeddb);if(i%16==0){box(x-3,y,7,1,0xffe5bb);box(x,y-3,1,7,0xffe5bb);}}
 g.setPaint(new RadialGradientPaint(558,101,136,new float[]{0,1},new Color[]{c(0xffdfae),new Color(0xffb692,true)}));g.fillRect(400,0,350,245);
 g.setColor(c(0xffe4bf));g.fillOval(499,42,118,118);g.setColor(new Color(255,223,184,105));g.drawOval(491,34,134,134);
 for(int k=0;k<3;k++)for(int x=0;x<880;x+=20){int b=152+k*34+rnd(32);int m=new int[]{0x997d9f,0x766793,0x454672}[k];poly(m,x-70,245,x,b-48,x+75,245);}
 for(int i=0;i<180;i++){int x=rnd(900),y=149+rnd(98);g.setColor(new Color(255,207,208,30+rnd(60)));g.fillOval(x-80,y,50+rnd(145),2+rnd(12));}
 for(int x=520;x<756;x+=4){int d=Math.abs(x-638);int h=18+(120-d)/3+rnd(24);
 box(x,159+d/9,5,h,0x242847);box(x,163+d/9,4,h*2/3,0x3c395c);if(rnd(4)==0)box(x,160+d/9,2,h/2,0x71608a);}
 for(int i=0;i<36;i++){int x=520+rnd(234);box(x,154+rnd(18),17,8,0x403558);}
 for(int i=0;i<15;i++)tower(564+rnd(140),158,5+rnd(6),15+rnd(40));
 tower(623,147,13,76);tower(650,154,11,65);tower(677,157,9,44);tower(595,161,10,34);tower(636,162,15,31);
 for(int x:new int[]{544,568,699,725,752}){box(x,136,4,33,0x442f4c);blossom(x,134+rnd(14),19+rnd(9));}
 for(int x:new int[]{578,584,705})for(int j=0;j<20;j++)box(x+rnd(4),168+j*4,2+rnd(4),4,0x89c9ed);
 poly(0x291f38,840,13,740,47,669,56,757,35,800,0,840,0);
 for(int i=0;i<27;i++){int x=686+rnd(190);blossom(x,rnd(44)-10+(x>790?35:0),21+rnd(21));}
 for(int i=0;i<65;i++){int x=370+rnd(470),y=rnd(245);poly(0xffb3c8,x,y,x+5,y-2,x+3,y+1,x-1,y+2);}
 g.setPaint(new GradientPaint(130,0,c(0x101e34),538,0,new Color(0x101e34,true)));g.fillRect(0,0,840,245);
 g.setPaint(new GradientPaint(0,185,new Color(0x101e34,true),0,255,c(0x101e34)));g.fillRect(0,185,840,60);
 g.dispose();return im;
 }
}
