package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.*;
class PhoenixBody{
 public static void main(String[] a){
  FrameBudget.begin(0,2,0,0);FrameBudget.quality=0;
  var b=SigilFx.frameAt(9,4,15.,30,1,0,5,List.of(new V(4.75,0,0)),0,2,true,true,new V(2,3,6));
  // A fuller elliptical breast rather than the four-point diamond. The first six
  // faces connect the rump to six unique, symmetric cross-section vertices.
  var front=new HashSet<V>();
  for(int i=0;i<6;i++){front.add(b.get(i).b().p());front.add(b.get(i).c().p());}
  double x=b.get(0).b().p().x();
  long same=front.stream().filter(p->Math.abs(p.x()-x)<.00001).count();
  if(same!=6)throw new AssertionError("Expected six breast vertices, got "+same);
  if(b.size()>60||!(b instanceof SigilFx.Batch q)||q.decals.size()!=8)throw new AssertionError("mesh/flame budget");
  System.out.println("PASS six-point body, <=60 geometry faces and eight flame plumes");
 }
}
