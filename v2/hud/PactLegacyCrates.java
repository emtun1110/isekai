package vn.isekai;

import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Only old virtual Vạn Bảo crates. These icons are read-only representations,
 * never new item tokens; redemption still uses the legacy server confirmation. */
final class PactLegacyCrates {
 static final String ENTRY="@legacycrates";
 static final String TITLE="Rương Vạn Bảo • Gỗ / Bạc / Sao";
 static final String[] CHESTS={"chest","trapped_chest","ender_chest"};
 static final String[] LOOT={"gold_nugget","amethyst_shard","paper","enchanted_book","ender_pearl","iron_chestplate","diamond_chestplate","netherite_chestplate"};
 static String count(String label){
  var m=java.util.regex.Pattern.compile("(\\d+)$").matcher(PactMayaData.clean(label));return m.find()?m.group(1):"";
 }
 static void icon(SmartDesk d,boolean box,int i,int cx,int cy,int size){
  String[] ids=box?CHESTS:LOOT;if(i<0||i>=ids.length)return;
  var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",ids[i]));if(item==null)return;
  var pose=d.gui.m_280168_();pose.m_85836_();
  try{pose.m_85837_(cx,cy,0);pose.m_85841_(size/16f,size/16f,1);d.gui.m_280480_(new ItemStack(item),-8,-8);}
  finally{pose.m_85849_();}
 }
}
