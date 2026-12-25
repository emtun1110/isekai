package vn.isekai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import static vn.isekai.PactTreeBalance.Stat.*;

/** The selected player's authoritative ledger, evaluated using the existing combat math.
 * Each row describes the qualifying condition, never a permanent addition to vanilla stats. */
final class PactTreeSummary {
 record Row(PactTreeBalance.Stat stat,double percent,String qualification){}
 static int route(PactTreeBalance.Stat stat){
  for(int id=33;id<201;id+=6)if(PactTreeBalance.node(id).stat()==stat)return id;
  return -1;
 }
 static double basis(PactTreeBalance.State s,PactTreeBalance.Stat stat){
  return PactTreeProtection.basis(s,stat,route(stat));
 }
 static double guard(PactTreeBalance.State s,PactTreeBalance.Stat stat){
  return Math.max(0,Math.min(PactTreeImpact.LIMIT,s.guardBasis(id->id==route(stat))))/100;
 }
 static List<Row> rows(PactTreeReply reply){
  if(reply==null)return List.of();
  // Server advertises the exact enabled nodes/stats alongside ranks. Show no unsupported gains.
  var old=reply.state();int[] ranks=old.ranks();
  for(int id=1;id<ranks.length;id++)if(!reply.canUse(id))ranks[id]=0;
  var s=new PactTreeBalance.State(old.highest(),ranks,old.revision());
  var crit=PactTreeOffenseMath.critical(s,false);
  var out=new ArrayList<Row>();
  add(out,DAMAGE,PactTreeOffenseMath.flatBasis(s,false,false)/100,"đánh thường, quái thường");
  add(out,RANGED_DAMAGE,PactTreeOffenseMath.flatBasis(s,true,false)/100,"tổng cộng khi bắn quái thường");
  add(out,BOSS_DAMAGE,Math.min(PactTreeOffenseMath.LIMIT,basis(s,BOSS_DAMAGE)/10_000)*100,"boss hoang dã hợp lệ; giới hạn pha");
  add(out,CRIT_CHANCE,crit.proc()*100,"xác suất thêm, đòn gần đầy lực");
  add(out,CRIT_DAMAGE,(crit.naturalScale()-1)*100,"thêm vào hệ số chí mạng tự nhiên");
  add(out,ATTACK_SPEED,Math.min(87,basis(s,ATTACK_SPEED))/100,"nhịp tích mỗi đòn hợp lệ, không phải tốc độ vĩnh viễn");
  add(out,RIPOSTE_DAMAGE,(PactTreeOffenseMath.riposteFactor(s)-1)*100,"phần thêm trên phản kích hợp lệ; cạnh tranh tuyến cận chiến");
  add(out,GUARD,-guard(s,GUARD),"đòn cận chiến quái thường");
  add(out,PROJECTILE_GUARD,-guard(s,PROJECTILE_GUARD),"tổng giảm đạn từ quái thường");
  add(out,BOSS_GUARD,-guard(s,BOSS_GUARD),"tổng giảm đòn Wither tự nhiên hợp lệ");
  add(out,MAX_HEALTH,PactTreeRemainingMath.hp(s)*100,"máu tối đa khi đánh quái thường; không tự hồi");
  add(out,KNOCKBACK_RESIST,-basis(s,KNOCKBACK_RESIST)/100,"lực đẩy đòn cận chiến quái thường");
  add(out,FALL_GUARD,-guard(s,FALL_GUARD),"tổng giảm rơi hợp lệ");
  add(out,HAZARD_GUARD,-guard(s,HAZARD_GUARD),"tổng giảm hiểm họa hợp lệ");
  add(out,RECOVERY,-s.careerRecovery()/100.0,"hồi chiêu nghề; PvE có cửa sổ sớm riêng");
  add(out,SPELL_RANGE,(PactTreeOffenseMath.spellRange(1,s.basis(SPELL_RANGE,id->id==route(SPELL_RANGE)))-1)*100,"tầm kỹ năng hợp lệ");
  add(out,REGEN_MANA,PactTreeTechniqueMath.rate(basis(s,REGEN_MANA))/100,"tích mana dự trữ PvE đơn");
  add(out,MANA_CAP,PactTreeTechniqueMath.rate(basis(s,MANA_CAP))/100,"dự trữ mana PvE đơn; không đổi thanh chung");
  add(out,MANA_COST,-PactTreeTechniqueMath.rate(basis(s,MANA_COST))/100,"tích giảm chi phí khi đánh trúng hợp lệ");
  add(out,EFFECT_DURATION,PactTreeTechniqueMath.rate(basis(s,EFFECT_DURATION))/100,"chậm/độc trên quái thường; làm tròn tick");
  add(out,CAST_SPEED,PactTreeTechniqueMath.rate(basis(s,CAST_SPEED))/100,"tích nhịp thi triển chiêu cuối hợp lệ");
  add(out,SUPPORT_HEAL,(PactTreeImpact.heal(s,100,true)-100),"hồi máu đồng đội hợp lệ");
  add(out,SUPPORT_WARD,PactTreeProtection.shield(s,100),"lá chắn đồng đội hợp lệ");
  add(out,AID_RANGE,basis(s,AID_RANGE)/100,"tầm hồi máu hệ Sáng, có tầm nhìn");
  add(out,WARD_DURATION,basis(s,WARD_DURATION)/100,"thời lượng lá chắn; làm tròn tick");
  add(out,ALLY_MANA,basis(s,ALLY_MANA)/100,"tỷ lệ tích mana hỗ trợ");
  add(out,RESCUE_SPEED,-basis(s,RESCUE_SPEED)/100,"thời gian cứu đồng đội; làm tròn tick");
  add(out,CLEANSE_COOLDOWN,-basis(s,CLEANSE_COOLDOWN)/100,"cửa sổ thanh tẩy sớm hợp lệ; giới hạn 50–250 ms");
  return List.copyOf(out);
 }
 private static void add(List<Row> out,PactTreeBalance.Stat stat,double percent,String q){
  out.add(new Row(stat,Math.abs(percent)<1e-8?0:percent,q));
 }
 static String percent(double d){
  return (d>0?"+":d<0?"−":"")+String.format(Locale.ROOT,"%.2f",Math.abs(d)).replace('.',',')+"%";
 }
 private PactTreeSummary(){}
}
