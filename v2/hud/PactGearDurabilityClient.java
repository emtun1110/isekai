package vn.isekai;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
/** Separate presentation subscriber; leaves rarity, affix, enchantment and model handlers untouched. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactGearDurabilityClient {
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tooltip(ItemTooltipEvent e){
  var item=e.getItemStack();if(PactGearAffixes.grade(item)==0&&item.m_41776_()<=0)return;
  var out=e.getToolTip();if(out.isEmpty())return;
  String line=PactGearDurability.line(item);
  var formatting=switch(PactGearDetail.durabilityColor(line)){
   case 0xffff655e->ChatFormatting.RED;case 0xffffd387->ChatFormatting.GOLD;case 0xff79e2da->ChatFormatting.AQUA;default->ChatFormatting.GRAY;
  };
  out.add(1,Component.m_237113_(line).m_130940_(formatting));
 }
}
