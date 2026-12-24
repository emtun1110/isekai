package vn.isekai;
import java.util.*;
/** Least-recently shown rotation over eligible candidates, with existing distance order as tie-break. */
final class PactFxFair {
 static final class Cursor {
  private long tick;private final Map<Object,Long> served=new HashMap<>();
  void clear(){tick=0;served.clear();}
  <T> List<T> choose(List<T> ordered,int cap){
   int size=ordered.size(),count=Math.min(size,Math.max(0,cap));
   if(size==0){clear();return List.of();}if(count==0)return List.of();
   // No retained references to departed entities; movement/distance reorder
   // cannot continuously push an eligible actor outside the fixed cap.
   served.keySet().retainAll(new HashSet<>(ordered));
   var out=new ArrayList<T>(ordered);
   if(size>cap){out.sort(Comparator.comparingLong(x->served.getOrDefault(x,0L)));out.subList(count,size).clear();}
   for(T x:out)served.put(x,++tick);return out;
  }
 }
}
