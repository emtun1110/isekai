package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.V;
class Sweep {
 public static void main(String[] args){
 int calls=0,peak=0;
 var hit=List.of(new V(4,.1,0));
 var many=List.of(hit.get(0),new V(2,0,-1),new V(3,1,1));
 for(int mode=0;mode<4;mode++){
 FrameBudget.begin(0,mode,0,0);
 for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
 int changed=0;
 for(int cam=0;cam<6;cam++)for(int test=0;test<4;test++)for(int i=0;i<30;i++){
 double r=new double[]{.15,4,9,17,24,40}[cam];
 V eye=new V(r*Math.cos(cam),1.62,r*Math.sin(cam));
 List<V> targets=test==0?List.of():test==3?many:hit;
 boolean cast=test!=2,confirmed=test!=0;
 var q=SigilFx.frameAt(k,s,i+.3,30,1,0,5,targets,0,2,cast,confirmed,eye);
 calls++;
 if(q instanceof SigilFx.Batch b){
 int n=b.size()+b.decals.size();
 if(n>144||b.decals.size()>70)throw new AssertionError(n);
 peak=Math.max(n,peak);
 for(var x:b.decals)if(x.id()<0||x.id()>(k==9&&s==4?166:102)||!x.a().valid()||!x.c().valid()||!(x.opacity()>=0&&x.opacity()<=1))throw new AssertionError();
 }
 if(cam==2&&test==1){
 var prev=OldFx.frameAt(k,s,i+.3,30,1,0,5,targets,0,2,cast,confirmed,eye);
 if(!q.equals(prev))changed++;
 }
 }
 System.out.println(mode+","+k+","+s+","+changed);
 }}
 System.err.println("calls="+calls+" peak="+peak);
 }
}
