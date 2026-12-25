package vn.isekai;
import java.util.*;
/** Bounded client-only visual cache keyed by UUID (entity ID reuse is harmless). */
final class PactGearArrowState{
 record Mark(int family,int grade){}
 static final Map<UUID,Mark> marks=new LinkedHashMap<>();
 record Impact(int actor,String dimension,int family,int grade,boolean magic,double x,double y,double z,double yaw){
  Impact(int family,int grade,boolean magic,double x,double y,double z,double yaw){this(0,"minecraft:overworld",family,grade,magic,x,y,z,yaw);}
 }
 private record Timed<T>(T value,long received){}
 static final long MAX_AGE_NS=600_000_000L;
 static final ArrayDeque<Timed<PactGearFxPlan.Cast>> casts=new ArrayDeque<>();
 static synchronized void cast(PactGearFxPlan.Cast cast){if(cast!=null)cast(cast,cast.dimension(),System.nanoTime());}
 static synchronized void cast(PactGearFxPlan.Cast cast,String dimension,long now){
  if(cast==null||!cast.valid()||!cast.dimension().equals(dimension))return;
  if(casts.size()>=24)casts.removeFirst();casts.addLast(new Timed<>(cast,now));
 }
 static synchronized PactGearFxPlan.Cast nextCast(){return nextCast(System.nanoTime());}
 static synchronized PactGearFxPlan.Cast nextCast(long now){return poll(casts,now);}
 static final ArrayDeque<Timed<Impact>> impacts=new ArrayDeque<>();
 static synchronized void impact(Impact value){if(value!=null)impact(value,value.dimension(),System.nanoTime());}
 static synchronized void impact(Impact value,String dimension,long now){
  if(value==null||value.actor<0||!PactGearFxPlan.dimension(value.dimension)||!value.dimension.equals(dimension)||!PactGearCatalog.weapon(value.family)||!PactGearCatalog.valid(value.family,value.grade)||
    !Double.isFinite(value.x)||!Double.isFinite(value.y)||!Double.isFinite(value.z)||!Double.isFinite(value.yaw)||Math.abs(value.x)>30_000_000||Math.abs(value.z)>30_000_000||Math.abs(value.y)>4096||Math.abs(value.yaw)>Math.PI+1e-6)return;
  if(impacts.size()>=24)impacts.removeFirst();impacts.addLast(new Timed<>(value,now));
 }
 static synchronized Impact nextImpact(){return nextImpact(System.nanoTime());}
 static synchronized Impact nextImpact(long now){return poll(impacts,now);}
 static synchronized List<PactGearFxPlan.Cast> takeCasts(int limit,long now,int actor,double x,double y,double z){
  return take(casts,limit,now,Comparator.<PactGearFxPlan.Cast>comparingInt(c->c.actor()==actor?0:1).thenComparingDouble(c->distance(x,y,z,c.x(),c.y(),c.z())),c->distance(x,y,z,c.x(),c.y(),c.z())<=48*48);
 }
 static synchronized List<Impact> takeImpacts(int limit,long now,int actor,double x,double y,double z){
  return take(impacts,limit,now,Comparator.<Impact>comparingInt(c->c.actor()==actor?0:1).thenComparingDouble(c->distance(x,y,z,c.x(),c.y(),c.z())),c->distance(x,y,z,c.x(),c.y(),c.z())<=48*48);
 }
 private static double distance(double x,double y,double z,double a,double b,double c){double dx=x-a,dy=y-b,dz=z-c;return dx*dx+dy*dy+dz*dz;}
 private static <T>List<T> take(ArrayDeque<Timed<T>> q,int limit,long now,Comparator<T> priority,java.util.function.Predicate<T> visible){
  q.removeIf(f->{long age=now-f.received;return age<0||age>MAX_AGE_NS||!visible.test(f.value);});
  var ready=new ArrayList<>(q);ready.sort(Comparator.comparing(Timed<T>::value,priority));var out=new ArrayList<T>(Math.min(5,Math.max(0,limit)));
  for(int i=0;i<ready.size()&&out.size()<Math.min(5,Math.max(0,limit));i++){var f=ready.get(i);q.removeFirstOccurrence(f);out.add(f.value);}
  return List.copyOf(out);
 }
 private static <T>T poll(ArrayDeque<Timed<T>> q,long now){
  while(!q.isEmpty()){var f=q.removeFirst();long age=now-f.received;if(age>=0&&age<=MAX_AGE_NS)return f.value;}
  return null;
 }
 static synchronized void receive(UUID id,int f,int g){
  if(id==null||PactGearVisualProfile.arrow(f,g)==null)return;
  marks.put(id,new Mark(f,g));
  while(marks.size()>256)marks.remove(marks.keySet().iterator().next());
 }
 static synchronized Mark get(UUID id){return marks.get(id);}
 static synchronized void clear(){marks.clear();impacts.clear();casts.clear();}
}
