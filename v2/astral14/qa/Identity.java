package vn.isekai;
import java.util.*;
import java.security.*;
import java.nio.*;
import vn.isekai.PactCareerMeshPlan.*;
class Identity {
 static void put(MessageDigest m,double v){if(!Double.isFinite(v))throw new AssertionError(v);long n=Math.round(v*100000);m.update(ByteBuffer.allocate(8).putLong(n).array());}
 static void coord(MessageDigest m,V v){if(!v.valid())throw new AssertionError(v);put(m,v.x());put(m,v.y());put(m,v.z());}
 public static void main(String[] args)throws Exception{
 HashSet<String> descriptions=new HashSet<>(), geometric=new HashSet<>(), labels=new HashSet<>(); int count=0,all=0;
 for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
 var score=Score.all[k*5+s];if(score==null||!descriptions.add(score.toString()))throw new AssertionError("duplicate score: "+k+"/"+s);labels.add(score.kind());
 MessageDigest md=MessageDigest.getInstance("SHA-256"); boolean any=false;
 FrameBudget.begin(0,3,0,0);
 for(int t=0;t<30;t++){
 var q=SigilFx.frameAt(k,s,t+.3,30,1,0,5,List.of(new V(4,.1,0)),0,2,true,true,new V(9,2,3));all++;
 put(md,q.size());for(var v:q){coord(md,v.a().p());coord(md,v.b().p());coord(md,v.c().p());coord(md,v.d().p());}
 if(q instanceof SigilFx.Batch b){put(md,b.decals.size());for(var v:b.decals){put(md,v.id());coord(md,v.a());coord(md,v.b());coord(md,v.c());coord(md,v.d());} any|=!q.isEmpty()||!b.decals.isEmpty();}
 }
 var digest=HexFormat.of().formatHex(md.digest());if(!any||!geometric.add(digest))throw new AssertionError("empty/duplicate geometry: "+k+"/"+s);
 System.out.printf("%d,%d,%s,%s%n",k,s,score.kind(),digest);count++;
 }
 System.err.printf("PASS descriptions=%d unique geometry sequences=%d trajectories=%d frames=%d (no RGB or alpha in digest)%n",count,geometric.size(),labels.size(),all);
 }
}
