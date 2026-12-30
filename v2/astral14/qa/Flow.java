package vn.isekai;
import java.util.*;import vn.isekai.PactCareerMeshPlan.*;
class Flow{
 public static void main(String[] args){
 int n=0,peak=0;double max=0;
 for(int k:new int[]{2,9,10})for(int mode=0;mode<2;mode++)for(int count=1;count<=6;count++)for(boolean hit:new boolean[]{true,false}){
 var targets=new ArrayList<V>();for(int j=0;j<count;j++)targets.add(new V(4,.1,j*.38));
 List<Quad> prev=null;
 for(int t=0;t<180;t++){
 FrameBudget.begin(0,mode,0,0);FrameBudget.quality=mode;
 var q=SigilFx.frameAt(k,4,t/6.,30,1,0,5,targets,mode,2,true,hit,new V(1,2,6));
 if(q.size()>(mode==0?(k==9&&count==1?68:64):32))throw new AssertionError(k+" cap "+mode+" "+count+" "+t+" "+q.size());
 if(!hit&&k==10&&t>=92&&!q.isEmpty())throw new AssertionError("false frost "+t);
 if(prev!=null&&k!=10&&t>=35&&t<142&&q.size()==prev.size())for(int i=0;i<q.size();i++){
 double delta=q.get(i).a().p().sub(prev.get(i).a().p()).norm();if(!Double.isFinite(delta))throw new Error();max=Math.max(max,delta);}
 prev=q;peak=Math.max(peak,q.size());n++;
 }
 }
 System.out.println("PASS samples="+n+" peak="+peak+" largest same-count moon/bird A step @120Hz="+max);
 }
}
