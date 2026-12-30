package vn.isekai;
class BossSkinPlanCheck{
 public static void main(String[]args){
  var uid=new java.util.UUID(1,2);var id=new BossSkinPlan.Identity(uid,125,0,800,-12,12);
  if(!id.matches(uid,20,800,0,804,2)||id.matches(new java.util.UUID(1,3),20,800,0,804,2)||id.matches(uid,101,800,0,804,2)||id.matches(uid,-1,800,0,804,2)||id.matches(uid,20,1000,0,804,2)||id.matches(uid,20,800,0,900,2))throw new AssertionError("room and UUID isolation");
  java.util.Set<Integer> signatures=new java.util.HashSet<>();
  for(int f=0;f<10;f++){
   var m=BossSkinPlan.MODELS[f]; if(m.pivots().size()<65||m.pivots().size()>150||m.faces().size()<500||m.faces().size()>3000)throw new AssertionError(m.name()+" "+m.faces().size());
   for(int j=1;j<m.pivots().size();j++)if(m.pivots().get(j).parent()<0||m.pivots().get(j).parent()>=j)throw new AssertionError("invalid joint parent");
   int parts=m.parts().stream().mapToInt(java.util.List::size).sum();if(parts!=m.faces().size())throw new AssertionError("grouped faces");
   signatures.add(m.faces().size());for(var q:m.faces()){if(q.part()<0||q.part()>=m.pivots().size()||q.mat()<0||q.mat()>7||!Float.isFinite(q.nx()+q.ny()+q.nz()))throw new AssertionError("face");}
   System.out.println(m.name()+"  "+m.faces().size()+" faces / "+m.pivots().size()+" joints");
  }
  if(signatures.size()<7)throw new AssertionError("too few profiles");
  var variants=new java.util.HashSet<Integer>();
  for(int f=5;f<=2500;f+=5){
   var m=BossSkinPlan.get(f);if(m.faces().size()<500||m.pivots().size()<65||m.pivots().size()>150)throw new AssertionError("variant "+f);
   if(!variants.add(m.faces().hashCode()))throw new AssertionError("duplicate variant "+f);
   if(BossSkinPlan.get(f)!=m)throw new AssertionError("cache");
  }
  System.out.println("Distinct parameterized geometry variants "+variants.size());
  for(int f=5;f<=10000;f+=5)if(BossSkinPlan.skin(f)<0||BossSkinPlan.skin(f)>499)throw new AssertionError("skin");
 }
}
