package vn.isekai;
import java.util.*;
final class CareerMesh0329Check{
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static String geometry(List<PactCareerMeshPlan.Quad> q){StringBuilder b=new StringBuilder();for(var x:q)for(var v:List.of(x.a(),x.b(),x.c(),x.d()))b.append(Math.round(v.p().x()*100)).append(',').append(Math.round(v.p().y()*100)).append(',').append(Math.round(v.p().z()*100)).append(';');return b.toString();}
 public static void main(String[] args){
  var fingerprints=new HashSet<String>();int faces=0;
  for(int kit=0;kit<32;kit++)if(kit!=26)for(int slot=0;slot<5;slot++){
   var target=List.of(new PactCareerMeshPlan.V(4,.3,2),new PactCareerMeshPlan.V(6,1,3));
   StringBuilder sig=new StringBuilder();
   for(double age:new double[]{.5,5.25,11.75,18.5}){
    var q=PactCareerMeshPlan.frame(kit,slot,age,20,1,0,8,target,0,2,true,true);
    need(!q.isEmpty()&&q.size()<=PactCareerMeshPlan.MAX_FACES,"frame budget "+kit+"/"+slot);
    for(var x:q)for(var v:List.of(x.a(),x.b(),x.c(),x.d())){
     need(Double.isFinite(v.p().x()+v.p().y()+v.p().z())&&Math.hypot(v.p().x(),v.p().z())<=37&&Math.abs(v.p().y())<=12,"bounded mesh");
     need(Float.isFinite(v.alpha())&&v.alpha()>=0&&v.alpha()<=1,"alpha");
    }
    faces=Math.max(faces,q.size());sig.append(geometry(q)).append('|');
   }
   need(fingerprints.add(sig.toString()),"same geometry for "+kit+"/"+slot);
   var before=PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,target,0,2,true,true);
   var after=PactCareerMeshPlan.frame(kit,slot,5.5,20,1,0,8,target,0,2,true,true);
   need(!geometry(before).equals(geometry(after)),"smooth partial motion");
   need(PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,target,0,2,false,false).isEmpty(),"disabled layers");
   need(PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,List.of(),0,2,false,true).isEmpty(),"no fake impact on miss");
   need(!PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,target,0,2,false,true).isEmpty(),"real target impact only");
   need(PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,target,2,2,true,true).isEmpty(),"low density falls back");
   need(PactCareerMeshPlan.frame(kit,slot,20,20,1,0,8,target,0,2,true,true).isEmpty(),"expired");
   need(PactCareerMeshPlan.frame(kit,slot,5,20,Double.NaN,0,8,target,0,2,true,true).isEmpty(),"bad packet");
   if(PactCareerCatalog.requiresTarget(kit,slot))need(PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,List.of(),0,2,true,true).isEmpty(),"lock target");
   else need(!PactCareerMeshPlan.frame(kit,slot,5,20,1,0,8,List.of(),0,2,true,true).isEmpty(),"free cast");
  }
  var shadow=new HashSet<String>();for(int kind=0;kind<9;kind++){
   var q=PactCareerMeshPlan.shadow(kind,4.25,40,1,0,4,0,1,3,0,2,true,true);
   need(!q.isEmpty()&&q.size()<=PactCareerMeshPlan.MAX_FACES,"shadow budget");
   need(shadow.add(geometry(q)),"shadow shape duplicate");
  }
  var high=PactCareerMeshPlan.frame(10,0,4,20,1,0,28,List.of(new PactCareerMeshPlan.V(2,24,0)),0,2,false,true);
  need(!high.isEmpty()&&high.stream().allMatch(q->q.a().p().y()>24&&q.b().p().y()>24&&q.c().p().y()>24&&q.d().p().y()>24),"retain actual cliff-top hit offset");
  need(PactCareerMeshPlan.shadow(4,4,40,1,0,4,0,1,3,0,2,true,false).isEmpty(),"shadow impact separate from cast");
  need(PactCareerMeshPlan.shadow(3,4,40,1,0,4,0,1,3,0,2,false,true).isEmpty(),"shadow dash not impact");
  need(fingerprints.size()==155&&shadow.size()==9,"coverage");
  System.out.println("CAREER MESH 0329 PASS "+fingerprints.size()+" career skills + "+shadow.size()+" Ảnh Bộ scene motifs maxFaces="+faces);
 }
}
