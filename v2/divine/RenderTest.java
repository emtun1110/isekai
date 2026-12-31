package vn.isekai;

import com.mojang.blaze3d.vertex.*;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.model.geom.ModelPart;

public class RenderTest implements InvocationHandler {
    long vertices,lit,ends;
    public Object invoke(Object proxy,Method method,Object[] a)throws Throwable{
        if(method.isDefault())return InvocationHandler.invokeDefault(proxy,method,a);
        for(Object v:a==null?List.of():Arrays.asList(a))
            if(v instanceof Number n&&!Double.isFinite(n.doubleValue()))throw new AssertionError("vertex data");
        if(method.getName().equals("m_5752_"))ends++;
        if(method.getName().equals("m_5483_"))vertices++;
        if(a!=null&&a.length==2&&Integer.valueOf(240).equals(a[0])&&Integer.valueOf(240).equals(a[1]))lit++;
        return method.getReturnType()==void.class?null:proxy;
    }
    public static void main(String[] a)throws Exception{
        for(String name:List.of("vn.isekai.PactBossFxClient","vn.isekai.mixin.PactBossPoseMixin")){
            var cls=Class.forName(name,false,RenderTest.class.getClassLoader());
            assert cls.getDeclaredMethods().length>=3;
        }
        assert DivineBoss.crowd(3,1)==3&&DivineBoss.crowd(3,2)==2&&DivineBoss.crowd(3,6)==1;
        assert DivineBoss.crowd(-1,3)==-1&&DivineBoss.crowd(0,5)==0;
        var life=new DivineBoss.Life();
        for(int i=1;i<=3;i++){
            var scene=new PactBossFxPlan.Scene(1,500,i==3?2:1,1,0,0,1,0,-12,12,0,0,0,0,16,0xffffff,false);
            life.update(scene,i*10.);
            assert life.since==(i==3?30:10);
        }
        RenderTest test=new RenderTest();
        var sink=(VertexConsumer)Proxy.newProxyInstance(RenderTest.class.getClassLoader(),new Class[]{VertexConsumer.class},test);
        PoseStack stack=new PoseStack();
        var base=stack.m_85850_();
        var mesh=new DivineBoss(stack,sink,0,null);
        for(int f=5;f<=5000;f+=5){
            stack.m_85836_();
            new DivinePlan(mesh,f,1+f%40,3,0,10,20,130,2,3,false,1).draw();
            stack.m_85849_();
            assert stack.m_85850_()==base;
        }
        Map<String,ModelPart> bones=new HashMap<>();
        for(String name:List.of("head","hat","body","right_arm","left_arm","right_leg","left_leg"))
            bones.put(name,new ModelPart(List.of(),Map.of()));
        var human=new net.minecraft.client.model.HumanoidModel<>(new ModelPart(List.of(),bones),r->null);
        var armor=new DivineBoss(stack,sink,0,human);
        for(int f=5;f<=2500;f+=5){
            bones.get("left_arm").f_104203_=f*.0002f;
            stack.m_85836_();
            new DivinePlan(armor,f,1+f%40,3,0,10,20,130,2,3,true,1).draw();
            stack.m_85849_();
            assert bones.get("left_arm").f_104203_==f*.0002f;
            assert stack.m_85850_()==base;
        }
        var landmarks=new HashSet<DivineBody.Pose>();
        var royal=new DivineBoss(stack,sink,0,null);
        int frames=0,peak=0;
        for(int f=50;f<=3000;f+=50){
            int forms=f<=2500&&f%500==0?DivinePlan.FORMS[f/500]:1;
            for(int i=0;i<forms;i++)for(int q=0;q<4;q++)for(int motion=0;motion<=2;motion++){
                var art=new DivinePlan(royal,f,1+5*i,2,1,7,22,23,motion,q,true,1);
                var rig=new DivineBody(art,2,1,7,22,23,motion,.14);
                var later=new DivineBody(art,2,1,19,22,39,motion,.14);
                var pose=rig.pose(DivinePlan.Bone.RIGHT);
                if(motion==0)assert pose.equals(later.pose(DivinePlan.Bone.RIGHT));
                if(motion==2&&q==3&&i==0)assert landmarks.add(pose):f;
                long before=test.ends;
                stack.m_85836_();
                royal.rig=rig;
                royal.arrive=motion==0?0:motion==1?.2:1;
                royal.shatter=motion==0?0:q/3.;
                royal.pattern=1+(f/50-1)%50;
                rig.draw();
                stack.m_85849_();
                assert stack.m_85850_()==base;
                int pieces=(int)((test.ends-before)/24);
                assert pieces>=17&&pieces<=720:pieces;
                peak=Math.max(peak,pieces);
                frames++;
            }
        }
        System.out.println("Body frames="+frames+" unique arm samples="+landmarks.size()+" peak="+peak);
        System.out.println("vertices="+test.vertices+" ends="+test.ends+" lit="+test.lit);
        assert test.ends>100000&&test.ends%24==0&&test.vertices==test.ends&&test.lit>0;
    }
}
