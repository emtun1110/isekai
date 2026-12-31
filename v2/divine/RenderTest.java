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
        System.out.println("vertices="+test.vertices+" ends="+test.ends+" lit="+test.lit);
        assert test.ends>100000&&test.ends%24==0&&test.vertices==test.ends&&test.lit>0;
    }
}
