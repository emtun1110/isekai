package vn.isekai;

import java.util.*;
import vn.isekai.PactCareerMeshPlan.*;
import static vn.isekai.HeroConcept.*;

final class Flow49 {
    // Distances to the cast and primary destination are independent of view-facing geometry.
    static double distance(V eye,List<V> targets,boolean showTarget) {
        if(eye==null)return 0;
        double d=eye.norm();
        if(showTarget&&!targets.isEmpty()){
            V p=targets.get(0);
            if(valid(p)){
                double x=eye.x()-p.x(),y=eye.y()-p.y(),z=eye.z()-p.z();
                d=Math.min(d,Math.sqrt(x*x+y*y+z*z));
            }
        }
        return d;
    }
    static double limit(){return FrameBudget.cinema?28:22;}
    static double visibility(double distance){
        double start=FrameBudget.cinema?13:14;
        return 1-ease((distance-start)/(limit()-start));
    }
    static double closeFade(V eye,V center){
        if(eye==null)return 1;
        double x=eye.x()-center.x(),y=eye.y()-center.y(),z=eye.z()-center.z();
        return .48+.52*ease((x*x+y*y+z*z-.08)/1.65);
    }
    static int maxPose(int kind){
        return kind==2?Math.max(PactStaffSpell.secondaryCast(9),PactStaffSpell.secondaryCast(40)):60;
    }
    static List<Quad> base(int k,int slot,double age,int life,double dx,double dz,double range,List<V> points,int density,int motion,boolean cast,boolean impact,V eye) {
        if(k<0||k>=32||k==26||slot<0||slot>4||life<1||life>80||age<0||age>=life||
           !Double.isFinite(age+dx+dz+range)||points==null||points.size()>6||density<0||density>=2||
           !cast&&!impact||eye!=null&&!eye.valid())return List.of();
        if(points.isEmpty()&&PactCareerCatalog.requiresTarget(k,slot))return List.of();
        for(int i=0;i<points.size();i++)if(!valid(points.get(i)))return List.of();
        if(!cast||density!=0||FrameBudget.quality!=0||
           distance(eye,points,impact)>(FrameBudget.cinema?28:22))
            return SigilFx.oldBase(k,slot,age,life,dx,dz,range,points,density,motion,cast,impact,eye);

        // A cast is a trajectory, never proof of damage. Actual impacts are driven
        // by PulseLedger / ResonanceHud from health deltas independently of the animation.
        var style=PactCareerFxPlan.style(k);
        var effect=PactCareerFxPlan.skill(k,slot).effect();
        double t=age/life,yaw=Math.atan2(dz,dx);
        SigilFx fx=new SigilFx(style.primary(),style.accent(),t,density,motion,slot);
        fx.view=eye;
        fx.motif=switch(effect){
          case FROST,SHATTER,ROOT->8;
          case HEAL,CLEANSE,INSPIRE,PET->9;
          case WARD,TAUNT,RESOLVE->10;
          case VEIL,AMBUSH,DRAIN,VENOM,CORRODE,WEAKEN->11;
          case HIT,PIERCE,HUNT,MARK->13;
          case PUSH,PULL,HASTE,DASH->14;
          case BURN,DETONATE,ELEMENT,SACRIFICE,EXECUTE->15;
          default->1;};
        boolean directed=impact&&!points.isEmpty();
        V target=directed?points.get(0):null;
        boolean grounded=switch(effect){
          case FROST,ROOT,SHATTER,DETONATE,ELEMENT,BURN,MARK,HUNT,DRAIN,VENOM,CORRODE,WEAKEN,PIERCE,HIT,EXECUTE,SACRIFICE->true;
          default->slot==4&&(k==3||k==27||k==14);};
        V origin=directed&&grounded?target:O;
        if(impact||points.isEmpty())fx.silk(origin,yaw,k,slot,motion,points.size()>1);
        fx.scaffold(origin,target,yaw,slot,effect.name(),false,false);
        fx.signature(origin,yaw,motion,slot,k,effect.name(),false);
        fx.sequence(origin,target,yaw,k,slot,motion,effect.name(),true,false);
        // Small stationary ground tracers, no speculative hit sparks at secondary targets.
        if(directed&&points.size()>1&&t>.08&&t<.92){
            double alpha=.48*ease((t-.08)/.18)*(1-ease((t-.68)/.24));
            for(int i=1;i<points.size();i++)
                fx.iris(4,points.get(i),.46,0,.065,style.accent(),alpha);
        }
        return fx.finish(List.of());
    }

    // Only the render thread touches this bounded identity cache. Clear on world change.
    private static int actor=-1;
    static final IdentityHashMap<Object,Boolean> local=new IdentityHashMap<>();
    static void packet(String s){
        actor=-1;
        int p=s.lastIndexOf('|');
        if(p<0||s.length()>4096||s.indexOf('|')==p)return;
        int fields=0;
        for(int i=0;i<=p;i++)if(s.charAt(i)=='|')fields++;
        if(fields!=10)return;
        try{actor=Integer.parseInt(s,p+1,s.length(),10);}catch(NumberFormatException ignored){}
    }
    static void track(Object scene,int self){
        if(actor>=0&&actor==self){
            if(local.size()>=32)local.clear();
            local.put(scene,true);
        }
        actor=-1;
    }
    static void reset(){local.clear();actor=-1;}
    static int order(int tick,int size,ArrayList<?> nearby){
        if(size<=4||local.isEmpty())return Math.floorMod(tick,size);
        // Reserve up to two slots, then rotate the rest to avoid starving party members.
        int count=0;
        for(int i=size-1;i>=count&&count<2;i--)
            if(local.containsKey(nearby.get(i))){Collections.swap(nearby,count++,i);i++;}
        if(count==0)return Math.floorMod(tick,size);
        Collections.rotate(nearby.subList(count,size),-Math.floorMod(tick,size-count));
        return 0;
    }
}
