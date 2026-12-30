package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.*;
public class ArtCoverage {
 static int size(List<Quad> a){return a.size()+(a instanceof SigilFx.Batch b?b.decals.size():0);}
 static boolean eq(List<Quad> a,List<Quad>b){return a.equals(b)&&(!(a instanceof SigilFx.Batch x)||b instanceof SigilFx.Batch y&&x.decals.equals(y.decals));}
 public static void main(String[] args){
  int changed=0,total=0,frames=0,peak=0;
  var targets=List.of(new V(4,.1,0));V near=new V(6,2,6),far=new V(45,2,2);
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
   boolean hero=HeroConcept.selected(k,s),seen=false;total++;
   for(int preset=0;preset<4;preset++)for(int mode=0;mode<3;mode++)for(double t:new double[]{0,.6,3.4,7.5,12,15,18,22,26,29.9,30})for(int flags=0;flags<4;flags++){
    FrameBudget.begin(0,preset,0,0);FrameBudget.quality=mode==0?0:mode;
    boolean cast=(flags&1)!=0,hit=(flags&2)!=0;
    // Raw R12 frame call, with hero renderer applied to only the approved three.
    var raw=SigilFx.frameAtBase(k,s,t,30,1,0,5,targets,mode,2,cast,hit,near);
    var cur=SigilFx.frameAt(k,s,t,30,1,0,5,targets,mode,2,cast,hit,near);
    if(!hero&&mode<1&&cast&&t>=3&&t<29&&!eq(raw,cur))seen=true;
    if(!hero&&(mode>=1||t==0||t>=30||!cast&&!hit)&&!eq(raw,cur))throw new AssertionError("fallback "+k+"/"+s+" "+t+"/"+mode+"/"+flags);
    if(!hero&&!eq(raw,cur)&&cur.size()>64)throw new AssertionError("geometry share "+cur.size());
    if(size(cur)>144)throw new AssertionError("budget "+size(cur));
    for(var q:cur)for(var v:List.of(q.a(),q.b(),q.c(),q.d()))if(!v.p().valid()||v.p().norm()>40||!Float.isFinite(v.alpha())||v.alpha()<0||v.alpha()>1)throw new AssertionError("invalid "+k+"/"+s);
    peak=Math.max(peak,size(cur));frames++;
   }
   if(!hero){if(!seen)throw new AssertionError("no new art "+k+"/"+s);changed++;}
   FrameBudget.begin(0,3,0,0);FrameBudget.quality=0;
   var a=SigilFx.frameAtBase(k,s,15,30,1,0,5,targets,0,2,true,true,far);
   var b=SigilFx.frameAt(k,s,15,30,1,0,5,targets,0,2,true,true,far);
   if(!eq(a,b))throw new AssertionError("far changed");
  }
  System.out.println("PASS new art="+changed+" total="+total+" frames="+frames+" peak="+peak);
 }
}
