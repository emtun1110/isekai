package vn.isekai;
import net.minecraft.world.item.ItemStack;
/** Read-only durability presentation; never modifies an ItemStack or wear mechanics. */
final class PactGearDurability {
 static String value(ItemStack item){
  int max=item.m_41776_();var tag=item.m_41783_();
  boolean eternal=tag!=null&&tag.m_128471_("Unbreakable")||max>0&&!item.m_41763_();
  return PactGearDetail.durability(max,item.m_41773_(),eternal);
 }
 static String line(ItemStack item){return PactGearDetail.DURABILITY_PREFIX+value(item);}
}
