package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.*;
class Profile50 {
 static volatile Object sink;
 static com.sun.management.ThreadMXBean b=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
 static final V[] eyes={new V(0,1.62,.08),new V(-5,2,3),new V(-16,2,0),new V(-20,2,0),new V(-26,2,0)};
 static final List<V> targets=List.of(new V(3,0,0));
 static void profile(int preset,int crowd,int round){
  long id=Thread.currentThread().getId(),cpu=b.getCurrentThreadCpuTime(),mem=b.getThreadAllocatedBytes(id);
  int frames=0,total=0;
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
   var skill=PactCareerFxPlan.skill(k,s);
   for(int i=0;i<15;i++)for(V eye:eyes){
    FrameBudget.begin(0,preset,crowd,0);
    var m=SigilFx.frameAt(k,s,2*i+.37,30,1,0,skill.range(),targets,0,2,true,true,eye);
    sink=m;total+=m.size()+(m instanceof SigilFx.Batch batch?batch.decals.size():0);frames++;
   }
  }
  long dur=b.getCurrentThreadCpuTime()-cpu,alloc=b.getThreadAllocatedBytes(id)-mem;
  if(round>3)System.out.printf("%d %d %d %d %d %d %d%n",preset,crowd,round,frames,dur,alloc,total);
 }
 public static void main(String[] args){
  for(int r=0;r<11;r++)for(int p:new int[]{1,2,3})for(int c:new int[]{2,5})profile(p,c,r);
 }
}
