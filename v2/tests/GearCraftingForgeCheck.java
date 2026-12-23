package vn.isekai;

import java.math.BigInteger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.entity.player.Player;

final class GearCraftingForgeCheck {
 static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static ItemStack item(String id){return new ItemStack(Economy.item(id));}
 static void run(MinecraftServer server){
  var level=server.m_129783_();
  var menu=new AbstractContainerMenu(null,0){public boolean m_6875_(Player p){return true;}public ItemStack m_7648_(Player p,int s){return ItemStack.f_41583_;}};
  var stage=new Stage(BigInteger.valueOf(500),false,false);
  int accepted=0;
  for(String key:new String[]{"minecraft:dispenser","cataclysm:bulwark_of_the_flame","irons_spellbooks:wandering_magician_helmet"}){
   var recipe=(CraftingRecipe)level.m_7465_().m_44043_(new ResourceLocation(key)).orElseThrow();
   var inv=new TransientCraftingContainer(menu,3,3);
   ItemStack valuable;
   int index;
   if(key.equals("minecraft:dispenser")){
    valuable=TowerKit.make(stage,7,12);index=4;
    for(int i:new int[]{0,1,2,3,5,6,8})inv.m_6836_(i,item("minecraft:cobblestone"));
    inv.m_6836_(7,item("minecraft:redstone"));
   }else if(key.equals("cataclysm:bulwark_of_the_flame")){
    valuable=TowerKit.make(stage,14,12);index=4;
    for(int i:new int[]{0,2,6,8})inv.m_6836_(i,item("minecraft:nether_brick"));
    for(int i:new int[]{1,7})inv.m_6836_(i,item("cataclysm:ignitium_ingot"));
    for(int i:new int[]{3,5})inv.m_6836_(i,item("minecraft:blaze_rod"));
   }else{
    valuable=item("minecraft:leather_helmet");index=0;
    inv.m_6836_(1,item("irons_spellbooks:arcane_essence"));
   }
   PactGearAffixes.ensure(valuable);PactAwake.put(valuable,"L",7);PactAwake.put(valuable,"G",2);PactAwake.put(valuable,"Q",3);
   require(PactGearIdentity.protectRepair(valuable),"protected actual fixture "+key);
   inv.m_6836_(index,new ItemStack(valuable.m_41720_()));
   require(recipe.m_5818_(inv,level)&&!recipe.m_5874_(inv,level.m_9598_()).m_41619_(),"ordinary recipe remains valid "+key);
   inv.m_6836_(index,valuable);
   boolean matches=recipe.m_5818_(inv,level);var output=recipe.m_5874_(inv,level.m_9598_());
   System.out.println("GEAR CRAFT "+key+" protected matches="+matches+" output="+PactGearAffixes.id(output)+" rank="+PactGearAffixes.grade(output));
   if(matches||!output.m_41619_())accepted++;
  }
  require(accepted==0,"destructive shaped/shapeless previews "+accepted+"/3");
  // Specialty dye recipe copies the source NBT; do not block these legitimate changes.
  var dye=(CraftingRecipe)level.m_7465_().m_44043_(new ResourceLocation("minecraft:armor_dye")).orElseThrow();
  var armor=item("minecraft:leather_helmet");PactGearAffixes.ensure(armor);PactAwake.put(armor,"L",7);PactAwake.put(armor,"G",2);PactAwake.put(armor,"Q",3);
  var dyeInput=new TransientCraftingContainer(menu,3,3);dyeInput.m_6836_(0,armor);dyeInput.m_6836_(1,item("minecraft:red_dye"));
  require(dye.m_5818_(dyeInput,level),"safe specialty dye remains enabled");
  var dyed=dye.m_5874_(dyeInput,level.m_9598_());
  require(GearStationsForgeCheck.retains(dyed,armor),"safe specialty dye preserves paid/affix NBT");
  System.out.println("GEAR CRAFT PRESERVATION FORGE PASS");
 }
}
