package vn.isekai;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

final class PactAtlasIcons {
 private static final Map<String,ItemStack> icons=new HashMap<>();
 static int shopId(PactIndex.Entry e){return PactAtlasPeek.index(e.cmd(),"khue mua "," #",0,PactStore.goods.length-1);}
 static String itemKey(PactIndex.Entry e){
  if(e.cmd().equals("@43")||e.cmd().equals("khue travel enter"))return "minecraft:quartz_block";
  if(e.cmd().equals("@44")||e.cmd().equals("khue travel home"))return "minecraft:oak_door";
  if(e.cmd().equals("khue travel exit"))return "minecraft:grass_block";
  if(e.cmd().equals("khue travel info"))return "minecraft:map";
  if(e.cmd().equals("khue travel set"))return "minecraft:compass";
  if(e.cmd().equals("@39"))return "minecraft:wheat_seeds";
  if(e.cmd().equals("@40"))return "minecraft:repeater";
  if(e.cmd().equals("@42"))return "minecraft:iron_pickaxe";
  int id=shopId(e);return id>=0&&!PactStore.goods[id].ticket()?"minecraft:"+PactStore.goods[id].key():"";
 }
 static int glyph(PactIndex.Entry e){
  String cmd=e.cmd();
  if(cmd.equals(PactMenuHub.ENTRY))return 17;
  if(cmd.matches("@[0-9]{1,2}")){int id=Integer.parseInt(cmd.substring(1));return id<PactGlyph.glyphs.length?id:-1;}
  int id=shopId(e);if(id==20)return 35;if(id==21)return 28;
  return switch(cmd){
   case "@directory"->17;case "@odds36"->37;case "khue hoso"->8;case "khue so"->16;case "vi"->13;case "khue doi tao"->2;default->-1;
  };
 }
 static boolean draw(PactOverlay p,PactIndex.Entry e,int x,int y,int color){
  String key=itemKey(e);
  if(!key.isEmpty()&&Minecraft.m_91087_().f_91073_!=null){
   ItemStack stack=icons.computeIfAbsent(key,k->new ItemStack(Economy.item(k)));
   if(!stack.m_41619_()){p.g.m_280480_(stack,x,y);return true;}
  }
  int glyph=glyph(e);if(glyph<0)return false;
  PactGlyph.drawThin(p,glyph,x+4,y+4,color);return true;
 }
}
