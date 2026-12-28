package vn.isekai;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Read-only view of the same skill catalogue used by combat. No purchases or stat changes here. */
final class SkillUpgradeView {
 record Row(String label, String before, String after, String delta, int tone) {}
 static String number(float v) { return new BigDecimal(Float.toString(v)).stripTrailingZeros().toPlainString(); }
 static String number(int v) {return Integer.toString(v);}
 static String format(BigDecimal n) {return n.stripTrailingZeros().toPlainString();}
 static Row row(String label,String a,String b,String unit,int direction) {
  String diff="—";int tone=0;
  if(!a.isEmpty()&&!b.isEmpty()){
   var d=new BigDecimal(b).subtract(new BigDecimal(a));
   diff=(d.signum()>0?"+":"")+format(d)+unit;
   tone=d.signum()*direction;
  }
  return new Row(label,a.isEmpty()?"—":a+unit,b.isEmpty()?"—":b+unit,diff,tone);
 }
 static String action(int rank,int max,String serverAction){
  if(rank>=max)return "MAX";
  if(serverAction.startsWith("Học"))return "↑ Học";
  if(serverAction.startsWith("Nâng"))return "↑ Nâng cấp";
  if(serverAction.startsWith("Cần Lv"))return serverAction;
  if(serverAction.equals("Thiếu SP"))return "Thiếu SP";
  return "Xem chi tiết";
 }
 static String summary(int kit,int slot,int rank){
  if(rank<=0)return "Chưa học";
  var base=PactCareerFxPlan.skill(kit,slot).stats(rank);
  return base.mana()+" MP · "+base.cooldown()+"s";
 }
 static List<Row> rows(int kit,int slot,int rank){
  if(kit<0||kit>=32||slot<0||slot>=5||rank<0||rank>10)return List.of();
  var skill=PactCareerFxPlan.skill(kit,slot);
  var a=rank==0?null:skill.stats(rank);
  var b=rank==skill.maxRank()?null:skill.stats(rank+1);
  var rows=new ArrayList<Row>();
  rows.add(row("MP tiêu hao",a==null?"":number(a.mana()),b==null?"":number(b.mana())," MP",-1));
  rows.add(row("Hồi chiêu",a==null?"":number(a.cooldown()),b==null?"":number(b.cooldown()),"s",-1));
  if((a!=null&&a.power()>0)||(b!=null&&b.power()>0))
   rows.add(row(skill.effect()==PactJobSkills.Effect.HEAL||skill.effect()==PactJobSkills.Effect.CLEANSE?"Hồi máu gốc":"Sức mạnh gốc",
     a==null?"":number(a.power()),b==null?"":number(b.power()),"",1));
  if((a!=null&&a.seconds()>0)||(b!=null&&b.seconds()>0))
   rows.add(row("Thời gian gốc",a==null?"":number(a.seconds()),b==null?"":number(b.seconds()),"s",1));
  return List.copyOf(rows);
 }
}
