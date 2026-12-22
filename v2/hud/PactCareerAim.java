package vn.isekai;

import java.util.*;
import static vn.isekai.PactCareerCatalog.Target.*;

/** Pure horizontal targeting geometry. Caller filters alive hostile, room, distance and LOS first. */
final class PactCareerAim {
 record Point(int id,double x,double y,double z){
  double dist(){return x*x+y*y+z*z;}
  double dist(Point q){double dx=x-q.x,dy=y-q.y,dz=z-q.z;return dx*dx+dy*dy+dz*dz;}
 }
 private static double forward(Point p,double dx,double dz){return p.x*dx+p.z*dz;}
 private static boolean facing(Point p,double dx,double dz,double dot){
  double len=Math.hypot(p.x,p.z);return len<.4||forward(p,dx,dz)>=dot*len;
 }
 private static boolean line(Point p,double dx,double dz){
  return forward(p,dx,dz)>=0&&Math.abs(p.x*dz-p.z*dx)<=1.10;
 }
 static List<Integer> select(PactCareerCatalog.Target shape,List<Point> points,double lookX,double lookZ,int maximum,double linkRadius){
  if(maximum<=0||shape==SELF||shape==AID)return List.of();
  maximum=Math.min(6,maximum);
  double len=Math.hypot(lookX,lookZ);if(len<.001)return List.of();
  final double dx=lookX/len,dz=lookZ/len;
  var sorted=points.stream().filter(p->Double.isFinite(p.dist())).sorted(Comparator.comparingDouble((Point p)->p.dist()).thenComparingInt(Point::id)).toList();
  if(shape==RING)return sorted.stream().limit(maximum).map(Point::id).toList();
  if(shape==LINE)return sorted.stream().filter(p->line(p,dx,dz)).limit(maximum).map(Point::id).toList();
  if(shape==CONE)return sorted.stream().filter(p->facing(p,dx,dz,.32)).limit(maximum).map(Point::id).toList();
  var aimed=sorted.stream().filter(p->facing(p,dx,dz,.83)).findFirst();
  // Close melee self-defence is forgiving, but no targeting enemies at remote rear coordinates.
  Point first=aimed.orElseGet(()->sorted.stream().filter(p->p.dist()<=6.25).findFirst().orElse(null));
  if(first==null)return List.of();
  var picked=new ArrayList<Point>();picked.add(first);
  if(shape==DIRECT)return List.of(first.id);
  double link=Math.max(1,Math.min(6,linkRadius)),r2=link*link;
  if(shape==CLUSTER){
   sorted.stream().filter(p->p.id!=first.id&&p.dist(first)<=r2)
    .sorted(Comparator.comparingDouble(p->p.dist(first))).limit(maximum-1).forEach(picked::add);
  }else if(shape==CHAIN){
   while(picked.size()<maximum){
    Point from=picked.get(picked.size()-1);
    var next=sorted.stream().filter(p->!picked.contains(p)&&p.dist(from)<=r2)
      .min(Comparator.comparingDouble(p->p.dist(from)));
    if(next.isEmpty())break;picked.add(next.get());
   }
  }
  return picked.stream().map(Point::id).toList();
 }
}
