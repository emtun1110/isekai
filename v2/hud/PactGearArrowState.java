package vn.isekai;
import java.util.*;
/** Bounded client-only visual cache keyed by UUID (entity ID reuse is harmless). */
final class PactGearArrowState{
 record Mark(int family,int grade){}
 static final Map<UUID,Mark> marks=new LinkedHashMap<>();
 record Impact(int family,int grade,boolean magic,double x,double y,double z,double yaw){}
 static final ArrayDeque<Impact> impacts=new ArrayDeque<>();
 static synchronized void impact(Impact value){
  if(value==null||!PactGearCatalog.weapon(value.family)||value.grade<5||value.grade>12||
    !Double.isFinite(value.x)||!Double.isFinite(value.y)||!Double.isFinite(value.z)||!Double.isFinite(value.yaw))return;
  if(impacts.size()>=24)impacts.removeFirst();
  impacts.addLast(value);
 }
 static synchronized Impact nextImpact(){return impacts.pollFirst();}
 static synchronized void receive(UUID id,int f,int g){
  if(id==null||PactGearVisualProfile.arrow(f,g)==null)return;
  marks.put(id,new Mark(f,g));
  while(marks.size()>256)marks.remove(marks.keySet().iterator().next());
 }
 static synchronized Mark get(UUID id){return marks.get(id);}
 static synchronized void clear(){marks.clear();impacts.clear();}
}
