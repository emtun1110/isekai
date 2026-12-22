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
 private static void line(List<Point> out,double angle,int edge,double upto,int count,double y){
  double x=vertex(angle,edge,true),z=vertex(angle,edge,false);
  double dx=vertex(angle,edge+1,true)-x,dz=vertex(angle,edge+1,false)-z;
  for(int i=0;i<count&&out.size()<BUDGET;i++){
   double t=upto*i/Math.max(1,count-1);
   out.add(new Point(x+dx*t,y,z+dz*t,i%3==0));
  }
 }
 static List<Point> frame(int age,double angle){
  if(age<0||age>=140||age%2!=0)return List.of();
  var out=new ArrayList<Point>(BUDGET);
  if(age<40){
   if(age%4!=0)return List.of();
   double progress=Math.min(5,(age+4)/8.);
   for(int i=0;i<5&&i<progress;i++)line(out,angle,i,Math.min(1,progress-i),8,.15);
  }else if(age<120){
   int edge=Math.min(4,(age-40)/14);
   if(age%4==0)for(int i=0;i<5;i++)line(out,angle,i,1,5,.12);
   double progress=Math.min(1,((age-40)%14+2)/14.);
   line(out,angle,edge,progress,11,.65);
   line(out,angle,edge,progress,6,1.05);
  }else{
   int t=age-120;double cx=-1.65*Math.cos(angle),cz=-1.65*Math.sin(angle);
   if(t%4==0){
    for(int i=0;i<5;i++)line(out,angle,i,1,5,.18);
    double radius=1.2+2.2*t/20.;
    for(int i=0;i<22&&out.size()<BUDGET;i++){
     double a=Math.PI*2*i/22;
     out.add(new Point(cx+Math.cos(a)*radius,.28+Math.sin(Math.PI*t/20)*.25,cz+Math.sin(a)*radius,i%2==0));
    }
   }else{
    for(int i=0;i<5;i++){
     double x=vertex(angle,i,true),z=vertex(angle,i,false);
     double u=t/20.;
     for(int k=1;k<=4;k++){double f=Math.min(1,u+.16*k);out.add(new Point(x+(cx-x)*f,.35+.25*k,z+(cz-z)*f,k%2==0));}
    }
   }
  }
  return out;
 }
}
