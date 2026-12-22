package vn.isekai;
import java.util.*;

/** Cosmetic, bounded shadow skill geometry. Activation and reveal use fixed positions. */
final class PactShadowFxPlan {
 static final int VANISH=0,REVEAL=1,STAB=2,DASH=3,IMPACT=4,MARK=5,BLINK=6,COMBO=7,CHARGE=8;
 record Point(double x,double y,double z,boolean silver,float size){}
 private PactShadowFxPlan(){}
 static List<Point> frame(int kind,int age,int duration,double dx,double dz,double tx,double ty,double tz,int variation){
  if(kind<0||kind>8||age<0||duration<=0||age>=duration||age%2!=0)return List.of();
  if(kind==MARK&&age%6!=0||kind==CHARGE&&age%4!=0)return List.of();
  double len=Math.hypot(dx,dz);if(len<.001){dx=1;dz=0;}else{dx/=len;dz/=len;}
  double phase=(double)age/duration,fade=1-phase;
  double norm=Math.hypot(tx,tz);if(norm>16){tx*=16/norm;tz*=16/norm;}ty=Math.max(-3,Math.min(3,ty));
  var out=new ArrayList<Point>(32);
  switch(kind){
   case VANISH,REVEAL -> {
    double radius=kind==VANISH?.95*fade:.35+phase*1.2;
    for(int j=0;j<12;j++){
     double a=j*Math.PI/6+phase*2;
     out.add(new Point(Math.cos(a)*radius,.20+1.40*(j%3)/2*fade,Math.sin(a)*radius,j%3==0,.7f+(float)fade*.45f));
    }
    for(int j=0;j<8;j++){double a=j*Math.PI/4-phase*3;out.add(new Point(radius*.55*Math.cos(a),.25+1.5*phase,radius*.55*Math.sin(a),j%2==0,.65f));}
   }
   case STAB -> {
    for(int j=0;j<16;j++){
     double t=Math.min(1,(j+1)/16d*(.55+.45*phase)),b=.24*Math.sin(t*Math.PI)*(1+phase);
     out.add(new Point(tx*t-dz*b,.85+ty*t+.35*Math.sin(t*Math.PI),tz*t+dx*b,j%2==0,1.05f));
    }
    for(int j=0;j<10;j++){
     double a=j*Math.PI/5+phase*1.7,r=.45+phase*.65;
     out.add(new Point(tx+r*Math.cos(a),ty+.65+.16*Math.sin(a*2),tz+r*Math.sin(a),j%3==0,.85f));
    }
   }
   case DASH -> {
    for(int j=0;j<14;j++){
     double t=j/13d,side=.13+(.5*t),back=t*(1.7+phase*.75);
     for(int sign:new int[]{-1,1})out.add(new Point(-dx*back-dz*side*sign,.35+.9*t+Math.sin(phase*8+t*3)*.14,-dz*back+dx*side*sign,j%3==0,.65f+(float)(1-t)*.5f));
    }
   }
   case IMPACT -> {
    double r=.45+phase*1.85;
    for(int j=0;j<20;j++){
     double a=j*Math.PI/10;out.add(new Point(tx+r*Math.cos(a),ty+.10+.55*fade*Math.sin(a*2)*Math.sin(a*2),tz+r*Math.sin(a),j%2==0,1f));
    }
   }
   case MARK -> {
    double r=.70+.08*Math.sin(age*.13);
    for(int j=0;j<8;j++){
     double a=j*Math.PI/4+age*.04;out.add(new Point(Math.cos(a)*r,.12+(j%2)*.25,Math.sin(a)*r,j%2==0,.72f));
    }
    for(int j=0;j<4;j++){double a=age*.055+j*Math.PI/2;out.add(new Point(r*.4*Math.cos(a),1.75+Math.sin(a)*.15,r*.4*Math.sin(a),true,.65f));}
   }
   case BLINK -> {
    for(int j=0;j<20;j++){
     double t=j/19d;out.add(new Point(tx*t+.10*Math.sin(t*18),.4+ty*t+.65*Math.sin(t*Math.PI),tz*t+.10*Math.cos(t*18),j%3==0,.95f));
    }
   }
   case COMBO -> {
    double heading=Math.atan2(dz,dx)+variation*.8;
    for(int j=0;j<24;j++){
     double a=heading+(j/23d-.5)*2.8;double r=1.05+.85*phase;
     out.add(new Point(r*Math.cos(a),.65+.7*Math.sin(j*Math.PI/23)*(variation%2==0?1:-.4),r*Math.sin(a),j%3==0,1.05f));
    }
   }
   case CHARGE -> {
    double radius=1.0+Math.min(1,age/60d)*1.45;
    for(int j=0;j<16;j++){double a=j*Math.PI/8+age*.07;
     out.add(new Point(radius*Math.cos(a),.16+.60*Math.sin(a*5+age*.1)*Math.sin(a*5+age*.1),radius*Math.sin(a),j%3==0,.7f));
    }
    for(int j=0;j<6;j++){double a=j*Math.PI/3-age*.12;out.add(new Point(.6*radius*Math.cos(a),.32+1.15*(j%3)/2,.6*radius*Math.sin(a),j%2==0,.9f));}
    double aim=Math.atan2(dz,dx),spread=Math.acos(.64);
    for(int side:new int[]{-1,1})for(int j=1;j<=5;j++){double r=7*j/5d,a=aim+side*spread;
     out.add(new Point(Math.cos(a)*r,.08,Math.sin(a)*r,j==5,.65f));}
   }
  }
  return out;
 }
}
