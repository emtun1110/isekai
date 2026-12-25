package vn.isekai;
import java.util.*;
/** CPU-side mesh rehearsal for five simultaneous actors, not a GPU FPS benchmark. */
public final class CombatVisualBudget0331Check {
 static void ck(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  int[] f={2,8,9,40,41};
  var scenes=new ArrayList<PactCinematicGearFx.Scene>();
  for(int i=0;i<f.length;i++){
   var c=new PactGearFxPlan.Cast(0,i,"minecraft:overworld",f[i],12,false,0,80,0,0,4,0,1);
   var s=PactCinematicGearFx.scene(c,0,2);scenes.add(s);
   ck(!s.parts().isEmpty()&&s.parts().size()<=48,"bounded part count "+f[i]);
  }
  long worst=0,count=0;long[] times=new long[2000];
  for(int frame=0;frame<2500;frame++){
   int density=frame%3,limit=density==0?540:density==1?240:0,budget=limit;
   long begin=System.nanoTime();
   for(int i=0;i<scenes.size();i++){
    int cap=Math.min(density==0?288:104,Math.max(0,budget/(scenes.size()-i)));
    double age=(frame*.31+i*.21)%scenes.get(i).lifetime();
    var mesh=PactCinematicGearFx.frame(scenes.get(i),age,density,cap);
    ck(mesh.size()<=cap,"single actor cap");budget-=mesh.size();
   }
   ck(budget>=0,"aggregate render cap");
   if(frame>=500){long elapsed=System.nanoTime()-begin;times[frame-500]=elapsed;worst=Math.max(worst,elapsed);count+=limit-budget;}
  }
  Arrays.sort(times);
  System.out.println("COMBAT VISUAL BUDGET 0331 PASS: 2500 simultaneous five-actor frames, exact 540/240/0 geometry caps; "+count+" quads after warmup; p95 CPU wall ms "+(times[1899]/1e6)+" max "+(worst/1e6)+" (not FPS)");
 }
}
