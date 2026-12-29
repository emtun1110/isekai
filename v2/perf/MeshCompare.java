package vn.isekai;
import java.util.*;
public class MeshCompare {
 static final List<PactCareerMeshPlan.V> t=new ArrayList<>();
 static final List<OldMesh.V> u=new ArrayList<>();
 static {for(int i=0;i<6;i++){t.add(new PactCareerMeshPlan.V(i,0,1));u.add(new OldMesh.V(i,0,1));}}
 static int run(boolean old,int n){
  var bean=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
  long id=Thread.currentThread().getId(),mem=bean.getThreadAllocatedBytes(id),start=System.nanoTime();
  int hash=0;
  for(int i=0;i<n;i++){
   int k=i%32,s=i/32%5,d=i/160%2,m=i/320%3;double a=i%25+.21;
   boolean cast=i%7!=0,impact=i%11!=0;
   List<?> q=old?OldMesh.frame(k,s,a,25,.8,.6,9,u,d,m,cast,impact):PactCareerMeshPlan.frame(k,s,a,25,.8,.6,9,t,d,m,cast,impact);
   hash=31*hash+q.hashCode();
  }
  System.out.printf("old=%s N=%d us=%d bytes=%d hash=%d%n",old,n,(System.nanoTime()-start)/1000,bean.getThreadAllocatedBytes(id)-mem,hash);
  return hash;
 }
 public static void main(String[] a){
  for(int i=0;i<4;i++)if(run(i%2==0,24000)!=run(i%2!=0,24000))throw new AssertionError();
 }
}
