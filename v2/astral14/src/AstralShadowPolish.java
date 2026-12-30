package vn.isekai;
import java.util.*;
/** Preserve frame order and exact cast/impact partition; taper only particle size. */
final class AstralShadowPolish {
 static List<PactShadowFxPlan.Point> frame(int kind,int age,int span,double dx,double dz,double x,double y,double z,int variant){
  var points=PactShadowFxPlan.frame(kind,age,span,dx,dz,x,y,z,variant);if(points.isEmpty())return points;
  double u=age/(double)span, f=switch(kind){
   case 0 -> .92+.22*(1-u);case 1 -> .82+.36*u;case 2 -> .86+.18*Math.sin(Math.PI*u);case 3 -> .68+.22*(1-u);case 4 -> 1.08-.30*u;case 5 -> .85+.12*Math.cos(u*Math.PI*4);case 6 -> .74+.38*u;case 7 -> .92+.15*Math.sin(Math.PI*u*2);case 8 -> .72+.25*u;default -> 1;};
  var out=new ArrayList<PactShadowFxPlan.Point>(points.size());for(int i=0;i<points.size();i++){
    var p=points.get(i);double q=i/(double)Math.max(1,points.size()-1);float size=(float)Math.max(.38,Math.min(1.65,p.size()*f*(p.silver()?1.06:.86+.14*Math.sin(q*Math.PI))));
    out.add(new PactShadowFxPlan.Point(p.x(),p.y(),p.z(),p.silver(),size));
  }return List.copyOf(out);
 }
}
