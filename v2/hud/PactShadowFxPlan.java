package vn.isekai;
import java.util.*;

/** Cosmetic, bounded shadow skill geometry. Activation and reveal use fixed positions. */
final class PactShadowFxPlan {
 static final int VANISH=0,REVEAL=1,STAB=2,DASH=3,IMPACT=4,MARK=5,BLINK=6,COMBO=7,CHARGE=8;
 record Point(double x,double y,double z,boolean silver,float size){}
 private PactShadowFxPlan(){}
 private static void add(List<Point> out,double x,double y,double z,boolean silver,double size){
  if(out.size()<32)out.add(new Point(x,y,z,silver,(float)Math.max(.38,Math.min(1.7,size))));
 }
 private static void dashEcho(List<Point> out,double dx,double dz,double back,double opacity){
  // An anatomical silhouette of the old pose, not a second player/entity.
  double x=-dx*back,z=-dz*back;
  add(out,x,1.70,z,true,.62*opacity);
  add(out,x,1.45,z,false,.82*opacity);
  for(int side:new int[]{-1,1}){
   add(out,x-dz*.28*side,1.30,z+dx*.28*side,side==1,.75*opacity);
   add(out,x-dz*.37*side,.92,z+dx*.37*side,false,.65*opacity);
   add(out,x-dz*.16*side,.23,z+dx*.16*side,true,.58*opacity);
  }
 }
 static List<Point> frame(int kind,int age,int duration,double dx,double dz,double tx,double ty,double tz,int variation){
  if(kind<0||kind>8||age<0||duration<=0||age>=duration||age%2!=0)return List.of();
  if(kind==MARK&&age%6!=0||kind==CHARGE&&age%4!=0)return List.of();
  if(!Double.isFinite(dx)||!Double.isFinite(dz)||!Double.isFinite(tx)||!Double.isFinite(ty)||!Double.isFinite(tz))return List.of();
  double len=Math.hypot(dx,dz);if(len<.001){dx=1;dz=0;}else{dx/=len;dz/=len;}
  double phase=(double)age/duration,fade=1-phase;
  double norm=Math.hypot(tx,tz);if(norm>16){tx*=16/norm;tz*=16/norm;}ty=Math.max(-3,Math.min(3,ty));
  var out=new ArrayList<Point>(32);
  switch(kind){
   case VANISH,REVEAL -> {
    double radius=kind==VANISH?1.12*fade:.28+phase*1.3;
    for(int j=0;j<16;j++){
     double a=j*Math.PI/8+phase*2, r=radius*(.86+.14*Math.cos(a*5));
     add(out,Math.cos(a)*r,.11+.24*Math.sin(a*2)*Math.sin(a*2),Math.sin(a)*r,j%2==0,.85+fade*.45);
    }
    for(int j=0;j<12;j++){
     double a=j*Math.PI/6-phase*3,lower=kind==VANISH?fade:phase;
     add(out,radius*.52*Math.cos(a),.30+1.28*(j%4)/3.*lower,radius*.52*Math.sin(a),j%3==0,.70+lower*.25);
    }
   }
   case STAB -> {
    // Twin tapered edges follow the exact player-to-target vector, with a narrow
    // silver core and a cross-shaped hit flash around the selected enemy.
    for(int j=0;j<10;j++){
     double t=j/9d, b=.06+.28*Math.sin(t*Math.PI);
     for(int sign:new int[]{-1,1})add(out,tx*t-dz*b*sign,.85+ty*t+.35*Math.sin(t*Math.PI),tz*t+dx*b*sign,sign==1,.86+fade*.4);
    }
    for(int j=0;j<12;j++){
     double u=(j%6)/5d-.5,r=.30+1.0*phase;
     double k=(j<6?1:-1)*u*r;
     add(out,tx+u*2*r*dx-dz*k,ty+.82+.5*Math.abs(u)*fade,tz+u*2*r*dz+dx*k,j%2==0,.94+fade*.26);
    }
   }
   case DASH -> {
    // Client supplies measured displacement from the sweep start. Never predict
    // a trail behind that point, through walls, or while caster is hidden.
    double traveled=Math.min(3.0,norm);
    if(norm>.001){double actual=Math.hypot(tx,tz);dx=tx/actual;dz=tz/actual;}
    for(int i=0;i<3;i++)dashEcho(out,dx,dz,traveled*(i+1)/3.,1-i*.22);
    for(int i=1;i<=4;i++){
     double t=i/4.,back=traveled*t;
     for(int sign:new int[]{-1,1})add(out,-dx*back-dz*sign*.16,.42+.22*t,-dz*back+dx*sign*.16,i%2==0,.86-.28*t);
    }
   }
   case IMPACT -> {
    // Actual chain radius is two blocks. Keep shock ring within two blocks.
    double r=.30+phase*1.65;
    for(int j=0;j<20;j++){
     double a=j*Math.PI/10;add(out,tx+r*Math.cos(a),ty+.11+.48*fade*Math.sin(a*3)*Math.sin(a*3),tz+r*Math.sin(a),j%2==0,.8+fade*.45);
    }
    for(int j=0;j<12;j++){
     double a=j*Math.PI/6+phase,rr=r*.65;
     add(out,tx+rr*Math.cos(a),ty+.25+1.15*fade*(j%3)/2.,tz+rr*Math.sin(a),true,.7+fade*.5);
    }
   }
   case MARK -> {
    double r=.70+.08*Math.sin(age*.13);
    // Persistent seal is intentionally sparse and emits once per six ticks.
    for(int j=0;j<10;j++){
     double a=j*Math.PI/5+age*.04,rr=r*(j%2==0?1:.50);
     add(out,Math.cos(a)*rr,.13,Math.sin(a)*rr,j%2==0,.72);
    }
    for(int j=0;j<4;j++){
     double a=age*.055+j*Math.PI/2;
     add(out,r*.40*Math.cos(a),1.66+.17*Math.sin(a),r*.40*Math.sin(a),true,.65);
    }
   }
   case BLINK -> {
    // Real checked blink path, two converging ribbons and terminal ring.
    for(int j=0;j<10;j++){
     double t=j/9.,r=.26*Math.sin(Math.PI*t);
     for(int sign:new int[]{-1,1})add(out,tx*t-dz*r*sign,.35+ty*t+.52*Math.sin(Math.PI*t),tz*t+dx*r*sign,j%3==0,1.02-.24*t);
    }
    for(int j=0;j<12;j++){
     double a=j*Math.PI/6,r=.30+.58*phase;
     add(out,tx+r*Math.cos(a),ty+.16+.32*fade*(j%2),tz+r*Math.sin(a),j%2==0,.82);
    }
   }
   case COMBO -> {
    double heading=Math.atan2(dz,dx)+variation*1.04;
    // Each of the five successive cuts has a different crossing angle and height.
    for(int j=0;j<12;j++){
     double t=j/11.,a=heading+(t-.5)*2.75,r=1.03+.65*phase;
     for(int edge:new int[]{0,1})add(out,(r+edge*.15)*Math.cos(a),.58+(.7+.15*edge)*Math.sin(Math.PI*t)*((variation%2==0)?1:-.45)+edge*.12,(r+edge*.15)*Math.sin(a),edge==1,1.08+fade*.25);
    }
    for(int j=0;j<8;j++){
     double a=heading+j*Math.PI/4;
     add(out,.48*Math.cos(a),.80+.42*fade*Math.sin(a),.48*Math.sin(a),true,.62+fade*.30);
    }
   }
   case CHARGE -> {
    double radius=1.0+Math.min(1,age/60d)*1.45;
    for(int j=0;j<12;j++){
     double a=j*Math.PI/6+age*.07,r=radius*(j%2==0?1:.72);
     add(out,r*Math.cos(a),.13+.34*Math.sin(a*5+age*.1)*Math.sin(a*5+age*.1),r*Math.sin(a),j%3==0,.76);
    }
    double aim=Math.atan2(dz,dx),spread=Math.acos(.64);
    // Actual cone half-angle from the server, no extra telegraph outside range.
    for(int side:new int[]{-1,1})for(int j=1;j<=5;j++){
     double r=7*j/5d,a=aim+side*spread;
     add(out,Math.cos(a)*r,.08,Math.sin(a)*r,j==5,.65);
    }
    for(int j=0;j<10;j++){
     double a=aim-spread+2*spread*j/9.;
     add(out,7*Math.cos(a),.12,7*Math.sin(a),j%2==0,.75);
    }
   }
  }
  return out;
 }
}
