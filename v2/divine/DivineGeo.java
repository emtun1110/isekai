package vn.isekai;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.*;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.*;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.core.animation.Animation;
import static java.lang.Math.*;

/** Flat bone channels from studio.js. No writes to the global GeckoLib bone cache. */
final class DivineGeo {
    static final String[] IDS={"luna","origin","abyss","chronos","eternity"};
    record Entry(ResourceLocation model,ResourceLocation anim,ResourceLocation texture){
        Entry(String id){this(res("geo/"+id+".geo.json"),res("animations/"+id+".animation.json"),
            res("textures/entity/"+id+".png"));}
    }
    static ResourceLocation res(String path){return new ResourceLocation("isekai",path);}
    static final Entry[] FILES=java.util.Arrays.stream(IDS).map(Entry::new).toArray(Entry[]::new);
    interface Output {
        void cube(GeoCube cube,double x,double y,double z,double roll,int tile);
    }
    static double rotation(Animation anim,String name,double ticks){
        for(var channel:anim.boneAnimations())if(channel.boneName().equals(name)){
            double time=ticks%40;
            for(var frame:channel.rotationKeyFrames().zKeyframes()){
                double duration=frame.length();
                if(duration<=0)continue;
                if(time<=duration){
                    double u=time/duration;
                    return frame.startValue().get()*(1-u)+frame.endValue().get()*u;
                }
                time-=duration;
            }
        }
        return 0;
    }
    static void sample(BakedGeoModel model,BakedAnimations animations,DivineBody rig,double tick,int motion,Output out){
        var anim=animations.animations().get("animation.divine.pulse");
        if(anim==null)return;
        for(var bone:model.topLevelBones()){
            String name=bone.getName();
            if(rig.art.q==2&&(name.startsWith("veil")||name.startsWith("piston")||name.startsWith("velvet")))continue;
            double theta=motion==0?0:rotation(anim,name,tick)*(motion==1?.32:1);
            if(name.startsWith("escapement")&&motion!=0)theta+=(name.endsWith("west")?1:-1)*tick*(motion==1?.009:.038);
            double co=cos(theta),si=sin(theta),px=bone.getPivotX(),py=24-bone.getPivotY();
            for(var cube:bone.getCubes()){
                var v=cube.quads()[0].vertices()[0];
                int tile=(int)(v.texU()*4)+4*(int)(v.texV()*4);
                double dx=cube.pivot().f_82479_-px,dy=24-cube.pivot().f_82480_-py;
                out.cube(cube,px+co*dx-si*dy,py+si*dx+co*dy,cube.pivot().f_82481_,
                    theta-cube.rotation().f_82481_,tile);
            }
        }
    }
    static void render(DivineBoss mesh,MultiBufferSource buffers,double tick,int motion){
        var rig=mesh.rig;
        if(rig.style>=5||rig.art.q<2)return;
        var entry=FILES[rig.style];
        var model=GeckoLibCache.getBakedModels().get(entry.model());
        var animation=GeckoLibCache.getBakedAnimations().get(entry.anim());
        if(model==null||animation==null)return;
        var sink=buffers.m_6299_(RenderType.m_110473_(entry.texture()));
        var pose=mesh.stack.m_85850_();
        sample(model,animation,rig,tick,motion,(cube,x,y,z,r,tile)->{
            double h=mesh.shatter*mesh.shatter;
            double scale=1-.96*h;
            double c=cos(r),s=sin(r);
            var pivot=cube.pivot();
            int light=tile==4?15728880:mesh.light;
            for(var face:cube.quads()){
                var n=face.normal();
                float nx=(float)(n.x()*c+n.y()*s),ny=(float)(n.x()*s-n.y()*c);
                for(int j=3;j>=0;j--){
                    var v=face.vertices()[j];var p=v.position();
                    double u=(p.x()-pivot.f_82479_/16)*scale,w=(pivot.f_82480_/16-p.y())*scale;
                    float vx=(float)((x+signum(x)*h*4)/16+u*c-w*s);
                    float vy=(float)((y-h*5)/16+u*s+w*c);
                    float vz=(float)(z/16+(p.z()-pivot.f_82481_/16)*scale);
                    sink.m_252986_(pose.m_252922_(),vx,vy,vz).m_6122_(255,255,255,255)
                        .m_7421_(v.texU(),v.texV()).m_86008_(mesh.overlay).m_85969_(light)
                        .m_252939_(pose.m_252943_(),nx,ny,n.z()).m_5752_();
                }
            }
        });
    }
}
