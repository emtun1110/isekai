package vn.isekai;

import java.util.*;
import static vn.isekai.AstralGearPolish.*;

public class StaffArtCheck {
    public static void main(String[] args){
        if(!StaffArtCheck.class.desiredAssertionStatus())throw new IllegalStateException("Use -ea");
        int frames=0;
        Set<List<Double>> shapes=new HashSet<>();
        for(int f:new int[]{8,9,19,40,41})for(int grade=5;grade<=12;grade++)
        for(int motion=0;motion<=2;motion++)for(int mode=0;mode<=1;mode++){
            var cue=new PactGearFxPlan.Cast(PactGearFxPlan.G,7,"minecraft:overworld",f,grade,false,0,80,0,0,3,.6,1);
            var scene=staffScene(cue,mode,motion);
            assert scene.parts() instanceof StaffArt && scene.lifetime()==28;
            assert staffScene(cue,2,motion).parts().isEmpty();
            assert meshFrame(scene,8,mode,0).isEmpty();
            for(double age:new double[]{-1,28,Double.NaN,Double.POSITIVE_INFINITY})
                assert meshFrame(scene,age,mode,288).isEmpty();
            if(motion==0)assert meshFrame(scene,7,mode,288).equals(meshFrame(scene,12,mode,288));
            if(motion==2&&mode==0&&grade==5)
                shapes.add(meshFrame(scene,11,mode,288).stream().map(q->q.b().y()).toList());
            for(int cap:new int[]{1,2,8,12,24,54,72,95,96,104,180,240,247,248,288,540})
            for(double age:new double[]{0,.25,2,6,9,12,15,20,24,27.99}){
                var mesh=meshFrame(scene,age,mode,cap);
                assert !mesh.isEmpty()&&mesh.size()<=Math.min(cap,mode==0?288:104);
                if(cap>=3){
                    var v=mesh.get(0).a();
                    assert Math.abs(Math.hypot(v.x()-cue.dx(),v.z()-cue.dz())-PactStaffSpell.ultimate(f).radius())<1e-6;
                }
                for(var q:mesh)for(var v:List.of(q.a(),q.b(),q.c(),q.d())){
                    assert Double.isFinite(v.x()+v.y()+v.z());
                    assert v.alpha()>=0&&v.alpha()<=1&&(v.color()>>>24)==0;
                }
                frames++;
            }
        }
        assert shapes.size()==5;
        System.out.println("PASS "+frames+" frames, five distinct G meshes, radius, budgets, static mode, expiry");
    }
}
