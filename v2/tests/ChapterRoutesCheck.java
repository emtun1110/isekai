package vn.isekai;
import java.util.*;
import java.math.BigInteger;

// Conservative ground-only routes through structural pieces, before decorative blocks.
final class ChapterRoutesCheck {
 static boolean raised(TowerLayout t,int x,int z,int pattern){
  int a=Math.abs(x),b=Math.abs(z),edge=t.hi-2;
  boolean same=x*z>0;
  return a==edge&&b>=2&&b<=5&&(pattern==0||pattern==2&&same)
    ||b==edge&&a>=2&&a<=5&&(pattern==1||pattern==2&&!same)
    ||!t.sky&&t.style!=2&&a==2&&b>=3&&b<=5&&(pattern==1||pattern==2&&same);
 }
 public static void main(String[] args){
  int cases=0,largest=0;
  for(int f=1;f<=2500;f++){
   var stage=new Stage(BigInteger.valueOf(f),false,false);
   var room=new Isekai.Room(1,stage,false);
   var m=PactFrontier.map(room);
   var t=new TowerLayout(m.seed,f,5,stage.groupSize(5,1),stage.boss,m.kind!=0,PactSky.active(room));
   int s=t.size;
   for(int g=0;g<(f>=400&&stage.boss?3:1);g++){
    int[] dist=new int[s*s],queue=new int[s*s];
    Arrays.fill(dist,-1);
    for(var p:t.pieces)for(int x=p.x();x<=p.u();x++)for(int z=p.z();z<=p.w();z++)dist[(x-t.lo)*s+z-t.lo]=-2;
    if(f>=400&&stage.boss)for(int k=0;k<dist.length;k++)if(raised(t,k/s+t.lo,k%s+t.lo,g))dist[k]=-2;
    int start=-t.lo*s+4-t.lo;
    if(dist[start]!=-1)throw new AssertionError("lobby "+f);
    queue[0]=start;dist[start]=0;
    int tail=1;
    int[] offsets={-s,s,-1,1};
    int[] safe=new int[14];
    for(int j=0;j<tail;j++){
     int k=queue[j],x=k/s+t.lo,z=k%s+t.lo;
     if(stage.boss&&f>=500&&dist[k]<=18)for(int mode=0;mode<14;mode++)
      if(PactPantheon.safe(mode,x,z)&&safe[mode]++==4)largest=Math.max(largest,dist[k]);
     for(int d:offsets){
      int q=k+d;
      if(q<0||q>=dist.length||dist[q]!=-1||Math.abs(q%s-k%s)>1)continue;
      dist[q]=dist[k]+1;queue[tail++]=q;
     }
    }
    if(dist[-t.lo*s-t.lo]<0||dist[-t.lo*s+s-1]<0)throw new AssertionError("exit "+f);
    if(f>=500&&stage.boss)for(int n:safe)if(n<5)throw new AssertionError("dodge "+f);
    cases++;
   }
  }
  System.out.println("ROUTES PASS floor/gate cases="+cases+" max steps from lobby to fifth safe cell="+largest);
 }
}
