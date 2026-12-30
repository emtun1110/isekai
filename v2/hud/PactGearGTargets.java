package vn.isekai;

import java.util.*;
import java.util.function.*;

/** Bounded recipient ordering. All candidates are already valid server-owned hostile targets. */
final class PactGearGTargets {
 enum Pattern { RICOCHET, FORK, CLUSTER }
 static Pattern pattern(int family){return switch(family){case 34,41->Pattern.RICOCHET;case 36->Pattern.FORK;default->Pattern.CLUSTER;};}
 static <T> List<T> secondary(int family,T first,List<T> eligible,int limit,double radius,ToDoubleBiFunction<T,T> distSq,BiPredicate<T,T> visible){
  if(first==null||limit<=0)return List.of();
  var result=new ArrayList<T>();result.add(first);
  var remaining=new ArrayList<>(eligible);remaining.removeIf(t->Objects.equals(first,t));
  double reach=radius*radius;var pattern=pattern(family);
  while(result.size()<limit){
   T anchor=pattern==Pattern.RICOCHET?result.get(result.size()-1):first;
   T chosen=null;double best=pattern==Pattern.FORK?Double.NEGATIVE_INFINITY:Double.POSITIVE_INFINITY;
   for(T target:remaining){
    double d=distSq.applyAsDouble(anchor,target);
    if(!Double.isFinite(d)||d<0||d>reach||!visible.test(anchor,target))continue;
    if(chosen==null||(pattern==Pattern.FORK?d>best:d<best)){best=d;chosen=target;}
   }
   if(chosen==null)break;
   result.add(chosen);remaining.remove(chosen);
  }
  return List.copyOf(result);
 }
 private PactGearGTargets(){}
}
