package vn.isekai;
import java.util.*;
import vn.isekai.PactCareerMeshPlan.*;
class Continuity49 {
 static final V eye=new V(-5,2,3);
 static List<Quad> art(int k,int s,int life,double age,double r,List<V> p){
  List<Quad> a=SigilFx.frameAtBase(k,s,age,life,1,0,r,p,0,2,true,true,eye);
  List<Quad> b=SigilFx.frameAt(k,s,age,life,1,0,r,p,0,2,true,true,eye);
  assert b.size()+(b instanceof SigilFx.Batch batch?batch.decals.size():0)<=144;
  assert b.size()>=a.size()&&b.subList(0,a.size()).equals(a);
  return b.subList(a.size(),b.size());
 }
 static double x(List<Quad> q){
  double sum=0;
  for(var a:q)sum+=a.a().p().x()+a.b().p().x()+a.c().p().x()+a.d().p().x();
  return sum/(4*q.size());
 }
 public static void main(String[] args){
  FrameBudget.begin(0,2,0,0);int[] counts=new int[6];int cases=0;double peak=0;
  for(int k=0;k<32;k++)if(k!=26)for(int s=0;s<5;s++){
   if(HeroConcept.selected(k,s))continue;
   var skill=PactCareerFxPlan.skill(k,s);
   int r=skill.range();
   boolean burst=s==4&&skill.targets()>0&&skill.stats(1).power()>0;
   int life=PactCareerFxPlan.span(s,burst?PactCareerBurstPlan.forKit(k).duration():14);
   if(burst)for(int hz:new int[]{30,60,120}){
    double dt=20./hz,next=Math.ceil(.49*life/dt)*dt;
    var target=List.of(new V(Math.min(r,12),0,0));
    double jump=Math.abs(x(art(k,s,life,next,r,target))-x(art(k,s,life,next-dt,r,target)));
    assert jump<.75 : k+" / "+hz+" = "+jump;
    peak=Math.max(peak,jump);cases++;
   }
   var targets=new ArrayList<V>();
   for(int i=1;i<=skill.targets();i++){
    targets.add(new V(Math.min(r,5-i*.6),0,(i%2==0?-1:1)*.2*i));
    boolean seen=false;
    for(int j=0;j<life&&!seen;j++)seen=!art(k,s,life,j+.33,r,targets).isEmpty();
    assert seen : k+"/"+s+" with "+i;
    counts[i]++;
   }
  }
  assert cases==63&&counts[2]==73&&counts[3]==45;
  for(double d:new double[]{17,18,20.5}){
   var fx=(SigilFx.Batch)SigilFx.frameAt(15,4,22.4,40,1,0,23,List.of(new V(20,0,0)),0,2,true,true,new V(d,1.65,0));
   assert fx.size()>=24&&fx.decals.size()>=24;
  }
  for(int f:new int[]{8,9,19,40,41}){
   assert PactStaffSpell.secondaryCast(f)<=Flow49.maxPose(2);
   assert PactStaffSpell.ultimate(f).cast()<=Flow49.maxPose(3);
   for(int grade=5;grade<=12;grade++){
    var cue=new PactGearFxPlan.Cast(PactGearFxPlan.G,7,"minecraft:overworld",f,grade,false,0,80,0,0,3,.6,1);
    var mesh=AstralGearPolish.staffScene(cue,0,2).parts().get(0).quads();
    for(int i=0;i<mesh.size();i+=2){
     var v=mesh.get(i).c();
     assert Math.abs(Math.hypot(v.x()-cue.dx(),v.z()-cue.dz())-PactStaffSpell.ultimate(f).radius())<1e-6;
    }
   }
  }
  assert PulseBoard.format(999999).equals("1M")&&PulseBoard.format(999999999).equals("1B");
  var board=new PulseBoard();
  for(int i=0;i<12;i++)board.accept(PulseBoard.parse("!7,42,1,1,1,2,10,0,16777215",1000000000L+i*20000000L),false);
  assert board.labels.size()==1&&board.chain==12&&board.total==120;
  for(int i=0;i<17;i++)board.accept(PulseBoard.parse("!7,"+(100+i)+",1,1,1,2,10,"+(i==0?4:i==1?1:0)+",16777215",1250000000L+i*2000000L),false);
  assert board.labels.size()==12&&board.labels.get(0).hit.dead()&&board.labels.get(1).flags==4;
  for(int w:new int[]{320,480,640,960,1280}){
   int h=w*9/16;board.placed=0;
   for(int i=0;i<12;i++)board.place(w/2+(i%4-2)*21,h/2+(i/4-1)*14,30,10,w,h,1);
   assert board.placed>0;
   for(int i=0;i<board.placed;i++)assert Math.abs(board.x[i]+15-w/2)>=39||Math.abs(board.y[i]+5-h/2)>=26;
  }
  var own=new Object();
  Flow49.packet("0|1|2|3|4|5|6|7|8|9|77");Flow49.track(own,77);
  Set<Object> displayed=new HashSet<>();
  for(int i=0;i<8;i++){
   var list=new ArrayList<Object>(List.of(1,2,3,4,5,6,7,own));
   assert Flow49.order(i,list.size(),list)==0&&list.get(0)==own;
   displayed.addAll(list.subList(0,4));
  }
  Flow49.reset();assert displayed.size()==8&&Flow49.local.isEmpty();
  System.out.println("PASS local priority, labels, radii, distance, multi "+Arrays.toString(counts)+" jump peak "+peak);
 }
}
