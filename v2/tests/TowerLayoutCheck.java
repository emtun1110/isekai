package vn.isekai;
import java.util.*;
public final class TowerLayoutCheck {
 public static void main(String[] args){
  Set<Integer> sizes=new TreeSet<>(),styles=new HashSet<>();
  for(int i=0;i<12000;i++){
   int team=i%5+1,f=1+(i*37)%1500,n=Math.min(8,team+1+f/75);
   var t=new TowerLayout(i*0x9E3779B97F4A7C15L,f,team,n,i%7==0,i%11==0,f>=15);
   int s=t.size;
   if(t.pieces.isEmpty()||s<15||s>100||t.hi-t.lo+1!=s||s>32&&f<15&&i%7!=0)throw new AssertionError(s);
   sizes.add(s);styles.add(t.style);
   boolean[] wall=new boolean[s*s];
   for(var v:t.pieces)for(int x=v.x();x<=v.u();x++)for(int z=v.z();z<=v.w();z++){
    if(t.gate(x,z))throw new AssertionError("phase overlap");
    wall[(x-t.lo)*s+z-t.lo]=true;
   }
   for(int[] pos:new int[][]{{0,-7},{-6,-5},{6,-5},{-8,2},{8,2},{0,5},{-4,0},{4,0}}){
    int x=pos[0],z=pos[1];
    if(Math.abs(x)==8&&t.hi<8){x=Integer.signum(x)*5;z=0;}
    if(x<t.lo||x>t.hi||wall[(x-t.lo)*s+z-t.lo])throw new AssertionError("spawn");
   }
   int[] queue=new int[s*s];int end=1;wall[0]=true;
   for(int j=0;j<end;j++){
    int k=queue[j];
    for(int q:new int[]{k-1,k+1,k-s,k+s})if(q>=0&&q<s*s&&!wall[q]&&
      Math.abs(q%s-k%s)+Math.abs(q/s-k/s)==1){wall[q]=true;queue[end++]=q;}
   }
   for(boolean seen:wall)if(!seen)throw new AssertionError("isolated pocket "+i);
   if(f>=15)for(int w=2;w<5;w++){
    var o=TowerDirector.preview(java.math.BigInteger.valueOf(f),w,5,false,false).objective();
    if(TowerObjectiveRules.spatial(o))for(int k=0;k<o.target();k++){
     var pt=TowerObjectiveRules.point(o,k,1);
     if(pt.x()<t.lo||pt.x()>t.hi||pt.z()<t.lo||pt.z()>t.hi)throw new AssertionError("objective outside");
    }
   }
  }
  for(int seed=0;seed<10000;seed++){
   var t=new TowerLayout(seed,1000,5,8,true,false,true);
   for(var v:t.pieces)for(int x=v.x();x<=v.u();x++)for(int z=v.z();z<=v.w();z++)
    if(t.gate(x,z))throw new AssertionError("Origin gate "+seed);
   if(new TowerLayout(seed,1,1,2,false,true,false).size>21)throw new AssertionError("oversized shrine");
  }
  if(sizes.size()!=86||styles.size()!=10)throw new AssertionError(sizes);
  System.out.println("LAYOUT PASS 12000 / 86 sizes / 10 styles");
 }
}
