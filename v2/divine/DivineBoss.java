package vn.isekai;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Draw after native layers, before the renderer restores its pose. Never change a ModelPart. */
public final class DivineBoss implements DivinePlan.Sink {
    static final ResourceLocation ATLAS=new ResourceLocation("isekai","textures/entity/divine53.png");
    static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
    static final int[][] NORMAL={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
    final PoseStack stack;
    final VertexConsumer sink;
    final int light;
    final HumanoidModel<?> model;
    final double[] xyz=new double[24];
    boolean hidden;
    DivineBoss(PoseStack stack,VertexConsumer sink,int light,HumanoidModel<?> model){
        this.stack=stack;this.sink=sink;this.light=light;this.model=model;
    }
    public static void draw(LivingEntity actor,float partial,PoseStack stack,MultiBufferSource buffers,
                            int light,EntityModel<?> model){
        if(actor.m_20145_())return;
        PactBossFxClient.divine(actor,partial,stack,buffers,light,model);
    }
    static int crowd(int q,int recent){
        // Do not let concurrent casts multiply the full-detail cost.
        if(recent>3)return Math.min(q,1);
        return recent>=2?Math.min(q,2):q;
    }
    static void emit(PactBossFxPlan.Scene s,double age,double tick,int motion,double distance,int recent,
                     LivingEntity actor,PoseStack stack,MultiBufferSource buffers,int light,EntityModel<?> model){
        int q=crowd(DivinePlan.detail(distance,PactGearClient.density(),s.lite()),recent);
        if(q<0)return;
        HumanoidModel<?> human=model instanceof HumanoidModel<?> h?h:null;
        var mesh=new DivineBoss(stack,buffers.m_6299_(RenderType.m_110473_(ATLAS)),light,human);
        stack.m_85836_();
        try{
            if(human==null)stack.m_252880_(0,1.5f-Math.min(4,actor.m_20206_())*.85f,0);
            stack.m_85836_();
            try{
                new DivinePlan(mesh,s.floor(),s.phase(),s.move(),s.stage(),age,s.span(),tick,motion,q,
                    human!=null,human==null?actor.m_20205_():1).draw();
            }finally{stack.m_85849_();}
        }finally{stack.m_85849_();}
    }
    public void joint(DivinePlan.Bone b){
        stack.m_85849_();stack.m_85836_();
        ModelPart part=switch(b){
            case ROOT->null;
            case HEAD->model.f_102808_;
            case CHEST->model.f_102810_;
            case LEFT->model.f_102812_;
            case RIGHT->model.f_102811_;
            case LEFT_LEG->model.f_102814_;
            case RIGHT_LEG->model.f_102813_;
        };
        hidden=part!=null&&!part.f_104207_;
        if(part!=null&&!hidden)part.m_104299_(stack);
    }
    public void piece(double x,double y,double z,double a,double b,double height,double depth,
                      double angle,double pitch,int rgb,int tile,boolean lit){
        if(hidden)return;
        var pos=stack.m_85850_();
        var mat=pos.m_252922_();var normal=pos.m_252943_();
        double c=Math.cos(angle),s=Math.sin(angle),cp=Math.cos(pitch),sp=Math.sin(pitch);
        for(int i=0;i<8;i++){
            double dx=((i&3)==1||(i&3)==2?1:-1)*((i&2)==0?b:a);
            double dy=(i&2)==0?-height*.5:height*.5,dz=i<4?-depth*.5:depth*.5;
            double py=cp*dy-sp*dz;
            xyz[3*i]=(x+c*dx-s*py)/16;
            xyz[3*i+1]=(y+s*dx+c*py)/16;
            xyz[3*i+2]=(z+sp*dy+cp*dz)/16;
        }
        for(int i=0;i<6;i++){
            int[] n=NORMAL[i];
            double ny=cp*n[1]-sp*n[2];
            float nx=(float)(c*n[0]-s*ny),fy=(float)(s*n[0]+c*ny),nz=(float)(sp*n[1]+cp*n[2]);
            for(int j=0;j<4;j++){
                int k=3*FACES[i][j];
                sink.m_252986_(mat,(float)xyz[k],(float)xyz[k+1],(float)xyz[k+2])
                    .m_6122_(rgb>>16&255,rgb>>8&255,rgb&255,255)
                    .m_7421_((tile*64+(j==0||j==3?1:63))/256f,(j<2?1:63)/64f)
                    .m_86008_(655360).m_85969_(lit?15728880:light)
                    .m_252939_(normal,nx,fy,nz).m_5752_();
            }
        }
    }
}
