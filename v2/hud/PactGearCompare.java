package vn.isekai;
import java.util.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;

/** Read-only comparison of complete server inventory snapshots. No appraisal, rolls or equip action. */
final class PactGearCompare {
 record Target(EquipmentSlot slot,int inventory){}
 static Target target(ItemStack x,List<PactAppraisalShop.View> views){
  if(x==null||x.m_41619_())return null;
  if(x.m_41720_() instanceof ArmorItem a)return new Target(a.m_40402_(),36+a.m_40402_().m_20749_());
  if(x.m_41720_() instanceof ElytraItem)return new Target(EquipmentSlot.CHEST,38);
  if(x.m_41720_() instanceof ShieldItem)return new Target(EquipmentSlot.OFFHAND,40);
  int family=PactGearAffixes.family(x);
  if(family==17||family>=21&&family<=24)return null; // Curios can have different typed slots.
  if(family==0&&x.m_41638_(EquipmentSlot.MAINHAND).isEmpty())return null;
  for(var row:views)if(row.slot()<36&&row.reason().equals("Đang cầm trên tay"))return new Target(EquipmentSlot.MAINHAND,row.slot());
  return new Target(EquipmentSlot.MAINHAND,-1); // empty hand in server snapshot
 }
 static ItemStack item(List<PactAppraisalShop.View> views,int slot){
  for(var row:views)if(row.slot()==slot)return row.item();return ItemStack.f_41583_;
 }
 static Map<String,Double> attrs(ItemStack x,EquipmentSlot slot){
  var m=new TreeMap<String,Double>();
  if(x.m_41619_())return m;
  for(var entry:x.m_41638_(slot).entries()){
   var mod=entry.getValue();String key=entry.getKey().m_22087_();
   double n=mod.m_22218_();if(!Double.isFinite(n))continue;
   boolean percent=mod.m_22217_()!=AttributeModifier.Operation.ADDITION||key.equals("attribute.name.generic.knockback_resistance");
   String operation=switch(mod.m_22217_()){case ADDITION->" • cộng";case MULTIPLY_BASE->" • nhân gốc";case MULTIPLY_TOTAL->" • nhân tổng";};
   m.merge(PactStatus.attributeName(key)+operation+(percent?" (%)":""),percent?n*100:n,Double::sum);
  }
  return m;
 }
 static String number(double n){return java.math.BigDecimal.valueOf(n).setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();}
 static String name(ItemStack x){return x.m_41619_()?"Trống":PactGearDetail.clean(x.m_41786_().getString(),96);}
 static String rarity(ItemStack x){
  if(x.m_41619_())return "—";
  int grade=PactGearAffixes.grade(x);
  return grade>0?PactGearCatalog.rarity(grade)+" "+PactGearDetail.roman(grade):x.m_41791_().name();
 }
 static String base(ItemStack x){
  int f=PactGearAffixes.family(x),g=PactGearAffixes.grade(x);
  return f==0||g==0?"—":PactGearCatalog.family(f).base().describe(PactGearCatalog.base(f,g,0));
 }
 static String gem(ItemStack x){
  if(x.m_41619_())return "—";
  int g=Math.min(3,PactAwake.value(x,"G")),a=Math.min(3,PactAwake.value(x,"A"));
  return (g>0?PactAwake.GEM[g]+" "+PactAwake.value(x,"Q"):PactAwake.value(x,"O")>0?"Ô trống":"Chưa mở ô")+
   " • "+PactAwake.AFF[a]+(a>0?" "+PactAwake.value(x,"V")+"%":"");
 }
 static boolean known(ItemStack x){
  return x.m_41619_()||PactGearAffixes.family(x)==0||x.m_41783_()!=null&&x.m_41783_().m_128441_(PactGearAffixes.SEED);
 }
 static String relics(List<PactAppraisalShop.View> views,int override,ItemStack next){
  int top=0,sum=0;
  for(int i=36;i<40;i++){
   int rank=Relics.tier(i==override?next:item(views,i));
   if(rank>0){top=Math.max(top,rank);sum+=Rarity.POWER[rank-1];}
  }
  return top==0?"Không có Thánh vật":"Bậc "+PactGearDetail.roman(top)+" • lực "+sum+" • "+Rarity.EFFECT[top-1]+" · "+Rarity.desc(top);
 }
 static void paired(List<String> out,String label,String a,String b){out.add(label+" | Đang dùng: "+a+" → Đã chọn: "+b);}
 static List<String> compare(List<PactAppraisalShop.View> views,PactAppraisalShop.View selected){
  var x=selected.item();var target=target(x,views);
  if(target==null)return List.of("Không có vị trí trang bị đối chiếu xác định; xem chi tiết riêng của món.");
  var old=item(views,target.inventory());var out=new ArrayList<String>();
  out.add("SO SÁNH • "+switch(target.slot()){case MAINHAND->"Tay chính";case OFFHAND->"Tay phụ";case FEET->"Chân";case LEGS->"Quần";case CHEST->"Ngực";case HEAD->"Đầu";});
  paired(out,"Vật phẩm",name(old),name(x));
  paired(out,"Độ hiếm",rarity(old),rarity(x));
  paired(out,"Độ bền",old.m_41619_()?"—":PactGearDurability.line(old),PactGearDurability.line(x));
  paired(out,"Rèn / sao",old.m_41619_()?"—":"+"+PactAwake.tier(old)+" / +"+Economy.plus(old),"+"+PactAwake.tier(x)+" / +"+Economy.plus(x));
  paired(out,"Khảm / phụ tố",gem(old),gem(x));
  var before=attrs(old.m_41619_()?old:new ItemStack(old.m_41720_()),target.slot());
  var after=attrs(new ItemStack(x.m_41720_()),target.slot());
  var keys=new TreeSet<String>();keys.addAll(before.keySet());keys.addAll(after.keySet());
  for(String key:keys)paired(out,"Gốc Minecraft • "+key,number(before.getOrDefault(key,0d)),number(after.getOrDefault(key,0d)));
  before=attrs(old,target.slot());after=attrs(x,target.slot());keys.clear();keys.addAll(before.keySet());keys.addAll(after.keySet());
  for(String key:keys)paired(out,"Hiện tại Minecraft • "+key,number(before.getOrDefault(key,0d)),number(after.getOrDefault(key,0d)));
  paired(out,"Gốc RPG (chưa rèn)",base(old),base(x));
  if(!known(old)||!known(x))out.add("Có món chờ giám định; không suy ra chỉ số RPG chưa được lưu.");
  else {
   int[] a=PactGearAffixes.contribution(old),b=PactGearAffixes.contribution(x);
   for(var stat:PactGearCatalog.Stat.values()){
    int i=stat.ordinal();if(a[i]==0&&b[i]==0)continue;
    paired(out,"RPG riêng món",stat.describe(a[i]),stat.describe(b[i]));
   }
  }
  paired(out,"Bộ Thánh vật",relics(views,-1,ItemStack.f_41583_),relics(views,target.inventory(),x));
  out.add("Hiệu ứng có điều kiện (không cộng giả vào tổng chỉ số)");
  for(String line:PactGearAffixes.details(old))if(line.startsWith("Cộng minh")||line.startsWith("Phối hợp")||line.startsWith("Thức tỉnh")||line.startsWith("Nội tại"))out.add("Đang dùng • "+line);
  for(String line:PactGearAffixes.details(x))if(line.startsWith("Cộng minh")||line.startsWith("Phối hợp")||line.startsWith("Thức tỉnh")||line.startsWith("Nội tại"))out.add("Đã chọn • "+line);
  out.add("Chỉ xem; thuộc tính nhân, điều kiện và giới hạn chiến đấu giữ nguyên.");
  return List.copyOf(out);
 }
 static boolean sameSnapshot(List<PactAppraisalShop.View> a,List<PactAppraisalShop.View> b,int selected){
  if(!ItemStack.m_41728_(item(a,selected),item(b,selected)))return false;
  var left=target(item(a,selected),a);var right=target(item(b,selected),b);
  if(!Objects.equals(left,right))return false;
  if(left!=null&&!ItemStack.m_41728_(item(a,left.inventory()),item(b,left.inventory())))return false;
  for(int i=36;i<=40;i++)if(!ItemStack.m_41728_(item(a,i),item(b,i)))return false;
  return true;
 }
}
