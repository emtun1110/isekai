package vn.isekai;
import java.io.*;import java.util.*;import vn.isekai.PactCareerMeshPlan.*;
class ExportAll {
 static void pos(DataOutputStream o,V p)throws Exception{o.writeFloat((float)p.x());o.writeFloat((float)p.y());o.writeFloat((float)p.z());}
 public static void main(String[] args)throws Exception{
  try(var o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(args[0])))){
   for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++)for(double t:new double[]{8.5,14.7,20.5}){
    FrameBudget.begin(0,3,0,0);FrameBudget.quality=0;var q=SigilFx.frameAt(k,s,t,30,1,0,5,List.of(new V(3.6,.10,0)),0,2,true,true,new V(7,3,9));
    o.writeInt(q.size());for(var a:q)for(var v:List.of(a.a(),a.b(),a.c(),a.d())){pos(o,v.p());o.writeFloat(v.color()&0xffffff);o.writeFloat(v.alpha());}
    if(q instanceof SigilFx.Batch b){o.writeInt(b.decals.size());for(var d:b.decals){o.writeInt(d.id());o.writeInt(d.rgb());o.writeFloat(d.opacity());pos(o,d.a());pos(o,d.b());pos(o,d.c());pos(o,d.d());o.writeInt(d.id()>=103?((d.id()-103)%8)*128:SigilDraw.col(d.id()));o.writeInt(d.id()>=103?((d.id()-103)/8)*128:SigilDraw.row(d.id()));o.writeInt(d.id()>=103?128:SigilDraw.size(d.id()));}}
    else o.writeInt(0);
   }
  }
 }
}
