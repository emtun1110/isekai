package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.V;

class Probe {
 static int draw(int n, boolean dim, int id, float alpha) {
  var near=new V(.5,0,0);var far=new V(3,0,0);
  var frames=new ArrayList<PactCareerMeshRenderer.Frame>();
  for(int i=0;i<n;i++){
   var batch=new SigilFx.Batch();
   for(int j=0;j<60;j++){
    V p=(j%2==0&&dim)?near:far;
    batch.decals.add(new SigilFx.Tile(id,p,p,p,p,0xffffff,alpha));
   }
   frames.add(new PactCareerMeshRenderer.Frame(new Vec3(),batch));
  }
  SigilDraw.vertices=FrameBudget.spent=0;
  SigilDraw.draw(frames,new Vec3(),new MultiBufferSource.BufferSource(),new Matrix4f());
  System.out.println("frames="+n+" id="+id+" spent="+FrameBudget.spent+" drawn="+SigilDraw.vertices/4);
  return SigilDraw.vertices/4;
 }
 static int load(int n,boolean stagger){
  GalleryPacer clock=new GalleryPacer();
  int max=0;int[] still=new int[n],anim=new int[n];
  for(int t=0;t<265;t++){
   clock.advance();int bytes=0;
   for(int i=0;i<n;i++){
    if(stagger&&t<i)continue;
    UUID id=new UUID(0,i);
    if(still[i]<58&&clock.due(id,false)){bytes+=192;still[i]++;}
    if(anim[i]<64&&clock.due(id,true)){bytes+=64;anim[i]++;}
   }
   max=Math.max(max,bytes);
  }
  for(int i=0;i<n;i++){
   assert still[i]==58&&anim[i]==64;
   clock.leave(new UUID(0,i));
  }
  System.out.println("players="+n+" stagger="+stagger+" max KiB per tick="+max);
  return max;
 }
 public static void main(String[] args){
  int peak=load(5,false),visible=draw(4,true,20,.06f);
  assert peak<=448 && visible==120;
  assert load(5,true)<=448 && load(2,false)<=192 && load(1,false)==192;
  assert draw(2,false,20,1)==120;
  assert draw(4,true,20,0)==0&&FrameBudget.spent==0;
  assert draw(4,true,103,.06f)==36;
  assert draw(4,true,1,1)==120;
  assert draw(1,true,20,.06f)==30&&FrameBudget.spent==30;
 }
}
