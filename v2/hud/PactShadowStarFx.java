package vn.isekai;
import java.util.ArrayList;
import java.util.List;
/** Local cosmetic geometry. No network traffic, no entities, no damage. */
final class PactShadowStarFx {
 static final int BUDGET=48;
 record Point(double x,double y,double z,boolean silver){}
 static double vertex(double angle,int index,boolean x){
  double a=angle+index*Math.PI*.8;
  return 1.65*(x?Math.cos(a)-Math.cos(angle):Math.sin(a)-Math.sin(angle));
 }
 private static void add(List<Point> out,double x,double y,double z,boolean silver){if(out.size()<BUDGET)out.add(new Point(x,y,z,silver));}
 private static void line(List<Point> out,double angle,int edge,double upto,int count,double y,boolean core){
  double x=vertex(angle,edge,true),z=vertex(angle,edge,false);
  double dx=vertex(angle,edge+1,true)-x,dz=vertex(angle,edge+1,false)-z;
  for(int i=0;i<count;i++){
   double t=upto*i/Math.max(1,count-1);
   add(out,x+dx*t,y,z+dz*t,core||i%3==0);
  }
 }
 private static void ring(List<Point> out,double cx,double cz,double radius,double y,int n,double angle,boolean core){
  for(int j=0;j<n;j++){
   double a=j*Math.PI*2/n+angle;
   add(out,cx+Math.cos(a)*radius,y+.06*Math.sin(a*5),cz+Math.sin(a)*radius,core||j%3==0);
  }
 }
 static List<Point> frame(int age,double angle){
  if(age<0||age>=140||age%2!=0||!Double.isFinite(angle))return List.of();
  var out=new ArrayList<Point>(BUDGET);
  double cx=-1.65*Math.cos(angle),cz=-1.65*Math.sin(angle);
  if(age<40){
   // Draw the actual pentagram, then close it with concentric rings.
   double progress=Math.min(5,(age+2)/8.);
   for(int i=0;i<5&&i<progress;i++)line(out,angle,i,Math.min(1,progress-i),6,.14,false);
   double ring=1.75+.58*age/40.;
   ring(out,cx,cz,ring,.14,10,angle+age*.025,false);
   int edge=Math.min(4,(int)progress);
   double t=progress-edge,ax=vertex(angle,edge,true),az=vertex(angle,edge,false);
   double ex=ax+(vertex(angle,edge+1,true)-ax)*t,ez=az+(vertex(angle,edge+1,false)-az)*t;
   for(int j=0;j<8;j++)add(out,ex,.22+j*.18,ez,j%2==0);
  }else if(age<110){
   int edge=Math.min(4,(age-40)/14);
   double progress=Math.min(1,((age-40)%14+2)/14.);
   // Two high-contrast slash ribbons over the five-edge floor seal.
   for(int i=0;i<5;i++)line(out,angle,i,1,3,.12,false);
   line(out,angle,edge,progress,12,.63,true);
   int n=8;
   for(int j=0;j<n;j++){
    double t=progress*j/(n-1d);
    double x=vertex(angle,edge,true),z=vertex(angle,edge,false);
    double dx=vertex(angle,edge+1,true)-x,dz=vertex(angle,edge+1,false)-z;
    add(out,x+dx*t,.94+.45*Math.sin(Math.PI*t),z+dz*t,j%2==0);
   }
   double ax=vertex(angle,edge,true),az=vertex(angle,edge,false);
   double ex=ax+(vertex(angle,edge+1,true)-ax)*progress,ez=az+(vertex(angle,edge+1,false)-az)*progress;
   ring(out,ex,ez,.23+.13*Math.sin(Math.PI*progress),.78,8,angle+age*.23,true);
   if(age>40&&(age-40)%14==0)ring(out,ax,az,.55,.45,5,angle,true);
  }else if(age<120){
   // All five hits landed at 110; draw the convergence only during the real
   // final windup before the 120-tick finisher.
   for(int edge=0;edge<5;edge++)line(out,angle,edge,1,4,.15,false);
   double phase=(age-110)/10.;
   for(int i=0;i<5;i++){
    double x=vertex(angle,i,true),z=vertex(angle,i,false);
    for(int j=0;j<4;j++){
     double t=Math.min(1,phase*.72+j*.14);
     add(out,x+(cx-x)*t,.20+.97*t,z+(cz-z)*t,j%2==0);
    }
   }
   for(int j=0;j<8;j++)add(out,cx,.25+j*.16,cz,j%2==0);
  }else{
   int t=age-120;
   // The server authorizes this linger only on successful completion. Center
   // then radial shockwave, followed by a fading ground pentagram.
   if(t<=6){
    for(int edge=0;edge<5;edge++)line(out,angle,edge,1,4,.15,false);
    for(int i=0;i<5;i++){
     double x=vertex(angle,i,true),z=vertex(angle,i,false);
     for(int j=0;j<4;j++){
      double phase=Math.min(1,.28+t/12.+j*.13);
      add(out,x+(cx-x)*phase,.30+.86*phase,z+(cz-z)*phase,j%2==0);
     }
    }
    for(int j=0;j<8;j++)add(out,cx,.28+.19*j,cz,true);
   }else if(t<=16){
    double r=1.4+2.0*(t-6)/10.;
    ring(out,cx,cz,r,.25,22,angle,true);
    ring(out,cx,cz,r*.66,.68,14,angle-t*.055,false);
    for(int i=0;i<5;i++)add(out,cx+.8*Math.cos(angle+i*Math.PI*.4),1.24+.13*Math.sin(t*.3),cz+.8*Math.sin(angle+i*Math.PI*.4),true);
   }else{
    for(int edge=0;edge<5;edge++)line(out,angle,edge,1,4,.12,false);
    ring(out,cx,cz,2.05,.14,12,angle,false);
   }
  }
  return out;
 }
}
