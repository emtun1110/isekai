package vn.isekai;
import java.util.*;
/** Read-only archetype profiles for the fourteen newly catalogued native families.
 * Style/wardrobe choices never enter this calculation. No extra NBT or native item
 * attribute is written. Only the confirmed direct PvE hit uses an extra profile. */
final class CelestialCombatProfile {
 enum Trigger { OPEN,SECOND,THIRD,CHAIN,PIERCE,FAR,LOW_TARGET,LOW_SELF,FROST,DRAIN }
 record Profile(String label,Trigger trigger,String explanation){}
 static Profile p(String n,Trigger t,String d){return new Profile(n,t,d);}
 static final Map<String,Profile> EXTRA=Map.ofEntries(
  Map.entry("axe",p("Trọng Phách",Trigger.SECOND,"Mỗi đòn cận chiến thứ hai cùng mục tiêu")),
  Map.entry("battlestaff",p("Song Mạch",Trigger.CHAIN,"Liên kích cùng mục tiêu")),
  Map.entry("claws",p("Ảnh Trảo",Trigger.THIRD,"Mỗi ba đòn cận chiến")),
  Map.entry("dagger",p("Dạ Tiễn",Trigger.LOW_TARGET,"Đòn cận chiến lên địch dưới 35% HP")),
  Map.entry("gauntlet",p("Thiết Quyền",Trigger.OPEN,"Đòn mở vào mục tiêu mới")),
  Map.entry("heavy_special",p("Tinh Chấn",Trigger.PIERCE,"Đòn cận chiến xuyên một phần giáp")),
  Map.entry("launcher",p("Cơ Quan Hộ",Trigger.LOW_SELF,"Đòn trực tiếp khi bản thân dưới 50% HP")),
  Map.entry("mace",p("Lôi Chùy",Trigger.FROST,"Mỗi ba đòn trực tiếp làm chậm quái thường")),
  Map.entry("shredder",p("Tinh Luân",Trigger.CHAIN,"Liên kích trực tiếp cùng mục tiêu")),
  Map.entry("sickle",p("Nguyệt Liêm",Trigger.DRAIN,"Hút máu cận chiến, hồi riêng 3 giây")),
  Map.entry("skillet",p("Hỏa Trù",Trigger.OPEN,"Đòn mở vào mục tiêu mới")),
  Map.entry("sword",p("Kiếm Tâm",Trigger.THIRD,"Mỗi đòn thứ ba cùng mục tiêu")),
  Map.entry("trident",p("Hải Ấn",Trigger.FAR,"Đâm tay từ 2,5 ô trở lên")),
  Map.entry("wand",p("Tinh Trượng",Trigger.LOW_SELF,"Đòn trực tiếp khi bản thân dưới 50% HP")));
 static boolean eligible(String group){return EXTRA.containsKey(group);}
 static int strength(int grade){return Math.max(0,Math.min(12,grade*1+2));}
 static PactGearCatalog.Proc evaluate(String group,int grade,PactGearCatalog.AttackContext c){
  var p=EXTRA.get(group);if(p==null||grade<1||grade>12||c==null||c.ranged()||c.magic()||!Double.isFinite(c.distanceSquared())||!Double.isFinite(c.targetHealth())||!Double.isFinite(c.playerHealth()))return new PactGearCatalog.Proc(0,0,0,0);
  int n=strength(grade),bonus=0,pierce=0,slow=0,leech=0;
  switch(p.trigger()){
   case OPEN->{if(c.hits()==1)bonus=n;}
   case SECOND->{if(c.hits()>0&&c.hits()%2==0)bonus=n;}
   case THIRD->{if(c.hits()>0&&c.hits()%3==0)bonus=n+1;}
   case CHAIN->{if(c.hits()>=2)bonus=Math.min(n+2,c.hits()*2);}
   case PIERCE->pierce=Math.min(10,n+1);
   case FAR->{if(c.distanceSquared()>=6.25)bonus=n+1;}
   case LOW_TARGET->{if(c.targetHealth()<.35)bonus=n+2;}
   case LOW_SELF->{if(c.playerHealth()<.5)bonus=n;}
   case FROST->{if(c.hits()>0&&c.hits()%3==0){bonus=n;slow=16+grade*2;}}
   case DRAIN->leech=Math.min(5,1+n/3);
  }
  return new PactGearCatalog.Proc(Math.min(14,bonus),pierce,Math.min(40,slow),leech);
 }
 static String description(String group,int grade){
  var p=EXTRA.get(group);return p==null?"":p.label()+" • "+p.explanation()+" (PvE, không cộng dồn nội tại cũ).";
 }
 // Legacy price, quality, damage, enchantment and rank remain the authority.
 // Cosmetic choice contributes exactly zero to item appraisal.
 static int cosmeticPremium(){return 0;}
}
