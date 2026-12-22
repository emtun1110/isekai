package vn.isekai;
import java.util.function.DoubleFunction;
/** A fixed-duration swept dash. Only all thirty unobstructed ticks count as a miss. */
final class PactShadowDashPlan {
 static final int TICKS=30;
 static final double STEP=.10;
 enum Contact {CLEAR,HOSTILE,BLOCKED}
 enum End {RUNNING,HIT,MISS,INTERRUPTED}
 record Result(double distance,End end){}
 private final double range;
 private int age;
 private double distance;
 private End end=End.RUNNING;
 PactShadowDashPlan(double range){this.range=Math.max(0,Math.min(10,range));}
 Result result(){return new Result(distance,end);}
 int remaining(){return end==End.RUNNING?TICKS-age:0;}
 Result advance(DoubleFunction<Contact> probe){
  if(end!=End.RUNNING)return result();
  double next=range*(++age)/TICKS, start=distance;
  int count=Math.max(1,(int)Math.ceil((next-start)/STEP));
  for(int i=1;i<=count;i++){
   double at=start+(next-start)*i/count;
   Contact c=probe.apply(at);
   if(c!=Contact.CLEAR){end=c==Contact.HOSTILE?End.HIT:End.INTERRUPTED;return result();}
   distance=at;
  }
  if(age>=TICKS)end=End.MISS;
  return result();
 }
 void interrupt(){if(end==End.RUNNING)end=End.INTERRUPTED;}
 static int cooldown(int full,End end){return end==End.MISS?full*70/100:full;}
}
