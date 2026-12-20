package vn.isekai;
public final class SkillTreeTechniqueCheck {
 static void ok(boolean test,String why){if(!test)throw new AssertionError(why);}
 public static void main(String[] args){
  var gauge=new PactTreeTechniqueMath.Gauge();
  ok(gauge.plan(8).paid()==8,"baseline");
  gauge.restore(0,true,5,0);
  ok(gauge.reserve==500,"capacity alone grants fractional reserve");
  int paid=0;
  for(int j=0;j<20;j++){
   var plan=gauge.plan(8); paid+=plan.paid();gauge.apply(plan);
   gauge.restore(0,true,5,0);
  }
  ok(paid==159,"twenty fractions of capacity save one actual mana");
  gauge=new PactTreeTechniqueMath.Gauge();
  for(int i=0;i<40;i++)gauge.restore(5,false,0,5);
  ok(gauge.reserve==1000,"regen actually accrues per unit of normal restoration");
  gauge.landed(8,125);
  ok(gauge.discount==1000,"successful eight-mana cast grants exact one tenth");
  gauge.discount=20000;
  ok(gauge.plan(1).paid()==1,"never free");
  gauge=new PactTreeTechniqueMath.Gauge();
  int ticks=0;
  for(int i=0;i<40;i++){var status=gauge.duration(0,60,5);ticks+=status.extra();gauge.apply(status);}
  ok(ticks==1,"fractional vanilla status durations eventually materialize");
  ok(gauge.duration(0,60,1000000).extra()<=3,"effect cap");
  System.out.println("SKILL TREE TECHNIQUE MATH PASS");
 }
}
