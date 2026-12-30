package vn.isekai;
class BossSkinPlanCheck{
 public static void main(String[]args){
  java.util.Set<Integer> signatures=new java.util.HashSet<>();
  for(int f=0;f<10;f++){
   var m=BossSkinPlan.MODELS[f]; if(m.pivots().size()!=20||m.faces().size()<500||m.faces().size()>3000)throw new AssertionError(m.name()+" "+m.faces().size());
   signatures.add(m.faces().size());for(var q:m.faces()){if(q.part()<0||q.part()>=20||q.mat()<0||q.mat()>7||!Float.isFinite(q.nx()+q.ny()+q.nz()))throw new AssertionError("face");}
   System.out.println(m.name()+"  "+m.faces().size()+" faces / 20 joints");
  }
  if(signatures.size()<7)throw new AssertionError("too few profiles");
  for(int f=5;f<=10000;f+=5)if(BossSkinPlan.skin(f)<0||BossSkinPlan.skin(f)>29)throw new AssertionError("skin");
 }
}
