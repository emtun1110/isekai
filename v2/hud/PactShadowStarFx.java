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
   double progress=Math.min(5,(age+2)/8.);
   for(int i=0;i<5&&i<progress;i++)line(out,angle,i,Math.min(1,progress-i),6,.14);
   double cx=-1.65*Math.cos(angle),cz=-1.65*Math.sin(angle);
   double ring=1.7+.7*age/40.;
   for(int j=0;j<12&&out.size()<BUDGET;j++){
    double a=j*Math.PI/6+age*.025;
    out.add(new Point(cx+Math.cos(a)*ring,.12+.08*Math.sin(a*5),cz+Math.sin(a)*ring,j%2==0));
   }
   int edge=Math.min(4,(int)progress);
   double t=progress-edge,ax=vertex(angle,edge,true),az=vertex(angle,edge,false);
   double ex=ax+(vertex(angle,edge+1,true)-ax)*t,ez=az+(vertex(angle,edge+1,false)-az)*t;
   for(int j=0;j<5&&out.size()<BUDGET;j++)out.add(new Point(ex,.2+j*.20,ez,j%2==0));
  }else if(age<120){
   int edge=Math.min(4,(age-40)/14);
   if(age%4==0)for(int i=0;i<5;i++)line(out,angle,i,1,4,.12);
   double progress=Math.min(1,((age-40)%14+2)/14.);
   line(out,angle,edge,progress,12,.65);
   line(out,angle,edge,progress,7,1.05);
   double ax=vertex(angle,edge,true),az=vertex(angle,edge,false);
   double ex=ax+(vertex(angle,edge+1,true)-ax)*progress,ez=az+(vertex(angle,edge+1,false)-az)*progress;
   for(int j=0;j<8&&out.size()<BUDGET;j++){
    double a=j*Math.PI/4+age*.28,r=.26+.14*(j%2);
    out.add(new Point(ex+r*Math.cos(a),.72+.3*Math.sin(a*2),ez+r*Math.sin(a),j%2==0));
   }
  }else{
   int t=age-120;double cx=-1.65*Math.cos(angle),cz=-1.65*Math.sin(angle);
   if(t%4==0){
    for(int i=0;i<5;i++)line(out,angle,i,1,4,.18);
    double radius=1.4+2.1*t/20.;
    for(int i=0;i<18&&out.size()<BUDGET;i++){
     double a=Math.PI*2*i/18;
     out.add(new Point(cx+Math.cos(a)*radius,.28+Math.sin(Math.PI*t/20)*.25,cz+Math.sin(a)*radius,i%2==0));
    }
    for(int i=0;i<10&&out.size()<BUDGET;i++){
     double a=Math.PI*2*i/10-t*.08,r=radius*.62;
     out.add(new Point(cx+Math.cos(a)*r,.42+.45*Math.sin(Math.PI*t/20),cz+Math.sin(a)*r,true));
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
