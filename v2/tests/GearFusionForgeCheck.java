package vn.isekai;
import java.math.BigInteger;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import com.github.L_Ender.cataclysm.crafting.WeaponfusionRecipe;
import com.github.L_Ender.cataclysm.inventory.WeaponfusionMenu;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Real Cataclysm registered recipe plus native fusion menu preview/pickup guard. */
final class GearFusionForgeCheck {
 static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static ItemStack item(String key){return new ItemStack(Economy.item(key));}
 static ItemStack preview(WeaponfusionMenu menu,ItemStack base,ItemStack addition){
  menu.m_38853_(0).m_5852_(base);menu.m_38853_(1).m_5852_(addition);menu.m_6640_();return menu.m_38853_(2).m_7993_();
 }
 static void ordinary(MinecraftServer server,ServerPlayer p,String recipeKey,String baseKey,String addKey){
  var level=server.m_129783_();var recipe=(WeaponfusionRecipe)level.m_7465_().m_44043_(new ResourceLocation("cataclysm:weapon_infusion/"+recipeKey)).orElseThrow();
  var base=item(baseKey);PactGearAffixes.ensure(base);base.m_41784_().m_128359_("auditOriginalBase","keep");Dawn.put(base,"Lock",1);
  if(PactAwake.gear(base)){PactAwake.put(base,"L",7);PactAwake.put(base,"O",1);}
  var addition=item(addKey);require(!PactGearIdentity.protectRepair(addition),"ordinary secondary classification "+recipeKey);
  var inv=new SimpleContainer(base,addition);require(recipe.m_5818_(inv,level),"ordinary actual recipe "+recipeKey);
  var out=recipe.m_5874_(inv,level.m_9598_());
  require(!out.m_41619_()&&base.m_41783_().equals(out.m_41783_()),"native primary full NBT "+recipeKey);
  var menu=new WeaponfusionMenu(0,p.m_150109_());var actual=preview(menu,base,addition);
  require(ItemStack.m_41728_(out,actual)&&menu.m_38853_(2).m_8010_(p),"ordinary native menu retains primary metadata "+recipeKey);
  System.out.println("GEAR FUSION primary preserved "+recipeKey+" result="+PactGearAffixes.id(actual));
 }
 static void run(MinecraftServer server){
  var level=server.m_129783_();var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"GearFusionAudit"));
  // All shipped fusion paths keep the native base/result and ordinary secondary available.
  String[][] cases={
   {"brontes","cataclysm:infernal_forge","cataclysm:astrape"},
   {"gauntlet_of_bulwark","cataclysm:gauntlet_of_guard","cataclysm:bulwark_of_the_flame"},
   {"gauntlet_of_maelstrom","cataclysm:gauntlet_of_guard","cataclysm:sandstorm_in_a_bottle"},
   {"ignitium_elytra_chestplate","cataclysm:ignitium_chestplate","minecraft:elytra"},
   {"the_immolator","cataclysm:the_annihilator","cataclysm:ignitium_ingot"},
   {"void_assault_shoulder_weapon","cataclysm:wither_assault_shoulder_weapon","cataclysm:void_core"},
   {"void_forge","cataclysm:infernal_forge","cataclysm:void_core"},
   {"wrath_of_the_desert","cataclysm:cursed_bow","cataclysm:sandstorm_in_a_bottle"}
  };
  for(var a:cases)ordinary(server,p,a[0],a[1],a[2]);
  var recipe=(WeaponfusionRecipe)level.m_7465_().m_44043_(new ResourceLocation("cataclysm:weapon_infusion/ignitium_elytra_chestplate")).orElseThrow();
  var actualTower=TowerKit.make(new Stage(BigInteger.valueOf(500),false,false),15,12);
  require(PactGearAffixes.id(actualTower).equals("minecraft:elytra")&&PactGearIdentity.tower(actualTower)==12,"actual Cánh Ngân Hà B12 fixture");
  var menu=new WeaponfusionMenu(0,p.m_150109_());int errors=0;
  for(String kind:new String[]{"tower","paid","locked"}){
   var secondary=kind.equals("tower")?actualTower.m_41777_():item("minecraft:elytra");PactGearAffixes.ensure(secondary);
   if(kind.equals("paid")){PactAwake.put(secondary,"L",7);PactAwake.put(secondary,"O",1);PactAwake.put(secondary,"G",2);PactAwake.put(secondary,"Q",3);}
   if(kind.equals("locked"))Dawn.put(secondary,"Lock",1);
   require(PactGearIdentity.protectRepair(secondary),"actual protected Elytra "+kind);
   var base=item("cataclysm:ignitium_chestplate");PactGearAffixes.ensure(base);PactAwake.put(base,"L",7);
   var ordinary=item("minecraft:elytra");
   require(!preview(menu,base,ordinary).m_41619_()&&menu.m_38853_(2).m_8010_(p),"valid prior preview "+kind);
   var saved=secondary.m_41777_();var inv=new SimpleContainer(base,secondary);
   boolean matches=recipe.m_5818_(inv,level);var assembled=recipe.m_5874_(inv,level.m_9598_());
   var result=preview(menu,base,secondary);boolean take=menu.m_38853_(2).m_8010_(p);
   System.out.println("GEAR FUSION "+kind+" recipe="+matches+" assembled="+!assembled.m_41619_()+" menu="+!result.m_41619_()+" mayTake="+take);
   if(matches||!assembled.m_41619_()||!result.m_41619_()||take)errors++;
   require(ItemStack.m_41728_(saved,secondary)&&ItemStack.m_41728_(saved,menu.m_38853_(1).m_7993_()),"protected input retained while changing recipe");
   require(!preview(menu,base,ordinary).m_41619_()&&menu.m_38853_(2).m_8010_(p),"ordinary preview restored after protected removal");
  }
  require(errors==0,"protected native fusion secondary consumed preview "+errors+"/3");
  System.out.println("GEAR FUSION PRESERVATION FORGE PASS");
 }
}
