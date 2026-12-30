package vn.isekai;
import java.util.*;import vn.isekai.PactCareerMeshPlan.V;
public class AllCost {
 static volatile int sink;
 public static void main(String[] args){
  var b=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
  long thread=Thread.currentThread().getId();var targets=List.of(new V(3.6,.1,0));V v=new V(7,3,9);
  for(int round=0;round<10;round++){
   FrameBudget.begin(0,3,0,0);FrameBudget.quality=0;
   long start=b.getCurrentThreadCpuTime(),mem=b.getThreadAllocatedBytes(thread);
   for(int i=0;i<9300;i++){int k=i/5%31;if(k>=26)k++;sink=SigilFx.frameAt(k,i%5,(i/155%30)+.4,30,1,0,5,targets,0,2,true,true,v).size();}
   if(round>=4)System.out.println((b.getCurrentThreadCpuTime()-start)/9300000.+" "+(b.getThreadAllocatedBytes(thread)-mem)/9300.);
  }
 }
}
