package vn.isekai;
import java.util.*;
import java.math.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Read-only view of the very same pools used by PactOrbit.tick.
 * No roll, stack issuance or RNG call occurs while browsing. */
final class PactOrbitCatalog {
 record Row(String name,int id,int grade,int weight,int denominator,int pity,String icon){}
 private static final String[] ICONS={"gold_nugget","amethyst_shard","chest","enchanted_book","ender_pearl","iron_chestplate","chest","ender_chest"};
 static int grades(int type){return type<2?1:PactOrbit.odds(type).length;}
 static int size(int type){return type<2?Luck.wheel.length:PactOrbit.pools[type-4].length;}
 static List<Row> rows(int type,int gradeIndex){
  int[] odds=PactOrbit.odds(type);
  var list=new ArrayList<Row>();
  if(type<2){
   for(int i=0;i<odds.length;i++)list.add(new Row(Luck.wheel[i]+(i>=2?" ×1":""),-1,PactOrbit.rarity(type,i),odds[i],100,i<5?0:new int[]{50,35,15}[i-5],ICONS[i]));
  }else {
   int i=Math.max(0,Math.min(odds.length-1,gradeIndex)),tier=PactOrbit.floor(type)+i;
   int[] ids=PactOrbit.pools[type-4];
   for(int id:ids)list.add(new Row(TowerKit.ITEMS[id].name()+" "+PactGearDetail.roman(tier)+" ×1",id,tier,odds[i],10000*ids.length,-1,""));
  }
  return List.copyOf(list);
 }
 static String chance(Row r){
  BigDecimal n=BigDecimal.valueOf(100L*r.weight),d=BigDecimal.valueOf(r.denominator);
  try{return n.divide(d).stripTrailingZeros().toPlainString()+"%";}
  catch(ArithmeticException ex){return "≈"+n.divide(d,4,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+"%";}
 }
 static ItemStack icon(Row r){
  ResourceLocation key=r.id<0?new ResourceLocation("minecraft",r.icon):TowerKit.key(r.id,r.grade);
  var item=ForgeRegistries.ITEMS.getValue(key);
  return item==null?ItemStack.f_41583_:new ItemStack(item);
 }
 static int pageSize(int panelHeight){return Math.max(1,(panelHeight-114)/37);}
 static int maxPage(int type,int panelHeight){return Math.max(0,(size(type)-1)/pageSize(panelHeight));}
 static final String BONUS="Mốc chung 5/10/20/30: + Gỗ / Vé cao / Bạc / Sao";
 static String disclaimer(int type){return type<2?"Tỷ lệ gốc; lần bảo đảm thứ "+Luck.guarantee[type]+" nếu chưa trúng 3 quà cuối.":"Bậc × loại (đều nhau); ngoại hình và thuộc tính có thể khác.";}
}
