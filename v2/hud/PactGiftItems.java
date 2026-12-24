package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Construct only legal native stacks using the server's actual catalogue. */
final class PactGiftItems {
 static ItemStack prototype(PactGiftConfig.Item i){
  if(i.family()==0){
   if(i.id().startsWith("chest:")||i.id().equals("isekai:treasure_chest"))throw new IllegalArgumentException("Rương phải cấp bằng phiếu sở hữu");
   var key=new ResourceLocation(i.id());
   if(!ForgeRegistries.ITEMS.containsKey(key))throw new IllegalArgumentException("ID không tồn tại: "+i.id());
   var item=ForgeRegistries.ITEMS.getValue(key);
   var x=new ItemStack(item);
   if(x.m_41619_())throw new IllegalArgumentException("ID không tặng được");
   return x;
  }
  if(i.family()>=TowerKit.ITEMS.length||!TowerKit.valid(i.family(),i.grade()))throw new IllegalArgumentException("Dòng Vọng Tinh không hợp lệ");
  var x=TowerKit.make(new Stage(BigInteger.ONE,false,false),i.family(),i.grade());
  if(x.m_41619_()||PactGearIdentity.tower(x)!=i.grade())throw new IllegalArgumentException("Trang bị không hợp lệ");
  var tag=x.m_41784_();
  if(i.variant()>0){
   var desired=CelestialForge.DESIGNS.get(i.variant()-1);
   // Choose the existing seed-derived visual instead of inventing an identity.
   long start=java.util.concurrent.ThreadLocalRandom.current().nextLong();
   boolean found=false;
   for(int n=0;n<1024;n++){
    tag.m_128356_(PactGearAffixes.SEED,start+n);
    if(CelestialForge.preview(x).filter(k->k.design().equals(desired)).isPresent()){found=true;break;}
   }
   if(!found)throw new IllegalArgumentException("Dòng này không có biến thể Celestial");
   tag.m_128473_(PactGearAffixes.LINES);
  }
  PactGearAffixes.ensure(x);
  if((i.forge()>0||i.gem()>0)&&!PactAwake.gear(x))throw new IllegalArgumentException("Món này không hỗ trợ rèn/khảm");
  if(i.forge()>0)PactAwake.put(x,"L",i.forge());
  if(i.gem()>0){PactAwake.put(x,"O",1);PactAwake.put(x,"G",i.gem());PactAwake.put(x,"Q",i.gemGrade());}
  return x;
 }
 static List<ItemStack> materialize(PactGiftConfig.Reward r){
  var result=new ArrayList<ItemStack>();
  // Validate every option before consuming a use, even unselected choices.
  for(var group:r.items()){
   if(group.size()==1&&TreasureGift.is(group.get(0)))continue;
   for(var option:group)prototype(option);
   var spec=group.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(group.size()));
   int left=spec.count();
   while(left>0){
    var x=prototype(spec);int n=Math.min(left,x.m_41741_());
    if(n<1||result.size()>=512)throw new IllegalArgumentException("Quá nhiều ô quà");
    x.m_41764_(n);result.add(x);left-=n;
   }
  }
  return result;
 }
}
