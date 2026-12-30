package vn.isekai;
import java.util.*;import vn.isekai.PactCareerMeshPlan.*;
class Full50 {
public static void main(String[]args){
int frames=0,peak=0,empty=0;
for(int preset=0;preset<4;preset++)for(int crowd:new int[]{1,2,5,6,12})for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
 var skill=PactCareerFxPlan.skill(k,s);
 var ts=new ArrayList<V>();for(int i=0;i<Math.min(5,skill.targets());i++)ts.add(new V(3+i,0,i));
 boolean seen=false;
 for(int j=0;j<30;j++)for(double d:new double[]{0,1,15,21,27,40}){
 FrameBudget.begin(0,preset,crowd,0);
 var m=SigilFx.frameAt(k,s,j+.37,30,1,0,skill.range(),ts,0,2,true,true,new V(d,1.62,0));
 int n=m.size();if(m instanceof SigilFx.Batch b){n+=b.decals.size();for(var a:b.decals)assert a.a().valid()&&a.b().valid()&&a.c().valid()&&a.d().valid()&&a.opacity()>=0&&a.opacity()<=1;}
 for(var q:m)for(var a:List.of(q.a(),q.b(),q.c(),q.d()))assert a.p().valid()&&a.alpha()>=0&&a.alpha()<=1;
 assert n<=144:n;peak=Math.max(peak,n);seen|=n>0;frames++;
 }
 if(!seen)empty++;
}
assert empty==0;System.out.println("frames="+frames+" peak="+peak+" empty scenes="+empty);
}}
