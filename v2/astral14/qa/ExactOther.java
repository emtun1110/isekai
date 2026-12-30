package vn.isekai;
import java.util.*;
import java.security.*;
import java.nio.ByteBuffer;
import vn.isekai.PactCareerMeshPlan.*;
public class ExactOther {
 static byte[] tmp=new byte[8];static ByteBuffer b=ByteBuffer.wrap(tmp);
 static void put(MessageDigest h,long n){b.putLong(0,n);h.update(tmp);}
 static void p(MessageDigest h,V v){put(h,Double.doubleToRawLongBits(v.x()));put(h,Double.doubleToRawLongBits(v.y()));put(h,Double.doubleToRawLongBits(v.z()));}
 static void vertex(MessageDigest h,Vertex v){p(h,v.p());put(h,v.color());put(h,Float.floatToRawIntBits(v.alpha()));}
 public static void main(String[] args)throws Exception{
  MessageDigest h=MessageDigest.getInstance("SHA-256");int n=0;
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++)if(!(k==9&&s==4))
  for(int mode=0;mode<3;mode++)for(int motion=0;motion<3;motion++)for(int f=0;f<4;f++){
   FrameBudget.begin(0,2,0,0);FrameBudget.quality=mode;
   for(double t:new double[]{.1,3.4,7.8,12.2,16.4,21.1,25.6,29.7}){
    var q=SigilFx.frameAt(k,s,t,30,.6,.8,5,List.of(new V(2.4,0,3.2)),mode,motion,(f&1)!=0,(f&2)!=0,new V(2,2,8));
    put(h,q.size());for(var v:q){vertex(h,v.a());vertex(h,v.b());vertex(h,v.c());vertex(h,v.d());}
    if(q instanceof SigilFx.Batch x){put(h,x.decals.size());for(var d:x.decals){put(h,d.id());p(h,d.a());p(h,d.b());p(h,d.c());p(h,d.d());put(h,d.rgb());put(h,Float.floatToRawIntBits(d.opacity()));}}
    else put(h,-1);
    n++;
   }
  }
  System.out.println(n+" other frames "+HexFormat.of().formatHex(h.digest()));
 }
}
