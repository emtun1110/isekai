package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import com.mojang.authlib.GameProfile;
final class GearPreservationForgeCheck {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 static void run(net.minecraft.server.MinecraftServer server){
  var level=server.m_129783_();var stage=new Stage(BigInteger.valueOf(500),false,false);
  int allowed=0,blocked=0,recovered=0;
  for(int id=1;id<=32;id++)for(int g=3;g<=12;g++){
   var old=TowerKit.make(stage,id,g);String key=PactGearAffixes.id(old),prefix=g<=5?"simplyswords:diamond_":"simplyswords:netherite_";
   if(!key.startsWith(prefix))continue;
   var recipe=(SmithingRecipe)level.m_7465_().m_44043_(new ResourceLocation((g<=5?"simplyswords:netherite_":"simplyswords:runic_")+key.substring(prefix.length()))).orElseThrow();
   PactGearAffixes.ensure(old);PactAwake.put(old,"L",7);PactAwake.put(old,"G",2);PactAwake.put(old,"Q",3);
   var inv=new SimpleContainer(new ItemStack(Economy.item(g<=5?"minecraft:netherite_upgrade_smithing_template":"simplyswords:runic_tablet")),old,new ItemStack(Economy.item(g<=5?"minecraft:netherite_ingot":"minecraft:diamond")));
   if(g<=5){check(recipe.m_5818_(inv,level),"legitimate smithing allowed");var out=recipe.m_5874_(inv,level.m_9598_());check(PactGearAffixes.grade(out)==g&&PactGearAffixes.family(out)==PactGearAffixes.family(old)&&Dawn.tier(out)==g&&PactAppraisal.rank(out)==g&&old.m_41783_().equals(out.m_41783_()),"material-only tier/metadata loss "+id+"/"+g);allowed++;}
   else {check(!recipe.m_5818_(inv,level)&&recipe.m_5874_(inv,level.m_9598_()).m_41619_(),"runic rare transform must not stack native powers "+id+"/"+g);blocked++;}
   // Simulate exact material output of the old native transform with its original tag.
   var legacy=new ItemStack(Economy.item("simplyswords:runic_"+key.substring(prefix.length())));legacy.m_41751_(old.m_41783_().m_6426_());
   var repaired=PactGearIdentity.recovery(legacy);check(!repaired.m_41619_()&&PactGearAffixes.grade(repaired)==g&&PactGearAffixes.family(repaired)==PactGearAffixes.family(old)&&PactAppraisal.rank(repaired)==g&&old.m_41783_().equals(repaired.m_41783_()),"exact recoverable original "+id+"/"+g);check(PactGearIdentity.recovery(repaired).m_41619_(),"already valid item not recovered again");recovered++;
  }
  check(allowed==51&&blocked==119&&recovered==170,"smithing fixture totals "+allowed+"/"+blocked+"/"+recovered);
  var repair=(RepairItemRecipe)level.m_7465_().m_44043_(new ResourceLocation("minecraft:repair_item")).orElseThrow();int protectedCount=0;
  var menu=new AbstractContainerMenu(null,0){public boolean m_6875_(Player p){return true;}public ItemStack m_7648_(Player p,int slot){return ItemStack.f_41583_;}};
  for(int g:new int[]{5,7,12})for(int id:new int[]{1,7,14}){
   var rare=TowerKit.make(stage,id,g);PactGearAffixes.ensure(rare);PactAwake.put(rare,"L",7);var inv=new TransientCraftingContainer(menu,2,2);inv.m_6836_(0,rare);inv.m_6836_(1,new ItemStack(rare.m_41720_()));check(!repair.m_5818_(inv,level)&&repair.m_5874_(inv,level.m_9598_()).m_41619_(),"destructive repair blocked");protectedCount++;
  }
  var vanilla=new ItemStack(Economy.item("minecraft:diamond_sword"));PactGearAffixes.ensure(vanilla);vanilla.m_41721_(100);var ordinary=new TransientCraftingContainer(menu,2,2);ordinary.m_6836_(0,vanilla);ordinary.m_6836_(1,new ItemStack(vanilla.m_41720_()));check(repair.m_5818_(ordinary,level)&&!repair.m_5874_(ordinary,level.m_9598_()).m_41619_(),"ordinary seeded vanilla repairs preserved");
  PactAwake.put(vanilla,"L",1);check(!repair.m_5818_(ordinary,level),"modern meaningful ordinary upgrade protected");
  var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"SafeGearCheck")){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
  };var rare=TowerKit.make(stage,7,12);PactGearAffixes.ensure(rare);PactAwake.put(rare,"L",20);PactAwake.put(rare,"O",1);PactAwake.put(rare,"G",2);PactAwake.put(rare,"Q",3);p.m_8061_(EquipmentSlot.MAINHAND,rare);
  check(Dawn.block(p,5,rare,ItemStack.f_41583_)!=null,"Dawn modern upgraded protected");rare.m_41784_().m_128405_("forge11scrap",1);check(!PactHarbor.eligible(rare,0),"Harbor modern valuable protected");
  var repairable=TowerKit.make(stage,1,5);PactGearAffixes.ensure(repairable);PactAwake.put(repairable,"L",7);PactAwake.put(repairable,"G",2);PactAwake.put(repairable,"Q",3);repairable.m_41721_(repairable.m_41776_()/2);
  var anvil=new AnvilMenu(0,p.m_150109_());anvil.m_38853_(0).m_5852_(repairable);anvil.m_38853_(1).m_5852_(new ItemStack(Economy.item("minecraft:diamond")));anvil.m_6640_();var fixed=anvil.m_38853_(2).m_7993_();
  check(!fixed.m_41619_()&&fixed.m_41773_()<repairable.m_41773_()&&PactGearAffixes.grade(fixed)==5&&PactGearAffixes.seed(fixed)==PactGearAffixes.seed(repairable)&&PactGearAffixes.lines(fixed).equals(PactGearAffixes.lines(repairable))&&PactAwake.tier(fixed)==7&&PactAwake.value(fixed,"G")==2&&PactAwake.value(fixed,"Q")==3,"native anvil diamond material repair preserves rare gear");
  var source=TowerKit.make(stage,1,12);PactGearAffixes.ensure(source);PactAwake.put(source,"L",20);PactAwake.put(source,"G",2);PactAwake.put(source,"Q",3);
  var wrong=new ItemStack(Economy.item("simplyswords:runic_rapier"));wrong.m_41751_(source.m_41783_().m_6426_());check(PactGearIdentity.recovery(wrong).m_41619_()&&PactGearAffixes.tower(wrong)==0,"wrong material family cannot spoof recovery");p.m_150109_().m_6836_(9,wrong);check(!PactAppraisal.reason(p,9,wrong).isEmpty()&&PactGearIdentity.harborProtected(wrong,5),"unknown raw Tower identity protected, not promoted");p.m_150109_().m_6836_(9,ItemStack.f_41583_);
  var nativePower=new ItemStack(Economy.item("simplyswords:runic_longsword"));nativePower.m_41751_(source.m_41783_().m_6426_());nativePower.m_41784_().m_128359_("runic_power","immolation");nativePower.m_41784_().m_128359_("nether_power","radiance");nativePower.m_41784_().m_128359_("otherOriginalData","unchanged");
  var restoredPower=PactGearIdentity.recovery(nativePower);var archive=restoredPower.m_41783_().m_128469_("ikRecoveredRunic0315");
  check(!restoredPower.m_41783_().m_128441_("runic_power")&&!restoredPower.m_41783_().m_128441_("nether_power")&&archive.m_128461_("runic_power").equals("immolation")&&archive.m_128461_("nether_power").equals("radiance")&&restoredPower.m_41783_().m_128461_("otherOriginalData").equals("unchanged")&&nativePower.m_41783_().m_128441_("runic_power"),"archive active native powers only, retain all data and do not change source");
  var legacy=new ItemStack(Economy.item("simplyswords:runic_longsword"));legacy.m_41751_(source.m_41783_().m_6426_());p.m_8061_(EquipmentSlot.MAINHAND,legacy);
  check(Pact.action(p,"khoiphucdo")==1,"controlled recovery preview");var quote=PactGearIdentity.recoveryQuotes.get(p);check(quote!=null&&p.m_21205_()==legacy,"preview read-only");
  check(Pact.action(p,"khoiphucdo "+(quote.token()==1?2:1))==0&&p.m_21205_()==legacy,"wrong token preserves original");
  p.m_150109_().m_6836_(9,legacy.m_41777_());check(!PactAppraisal.reason(p,9,p.m_150109_().m_8020_(9)).isEmpty(),"legacy runic unsellable before recovery");p.m_150109_().m_6836_(9,ItemStack.f_41583_);
  check(Pact.action(p,"khoiphucdo "+quote.token())==1&&PactGearAffixes.grade(p.m_21205_())==12&&p.m_21205_().m_41783_().equals(source.m_41783_()),"actual recovery preserves NBT");
  check(Pact.action(p,"khoiphucdo "+quote.token())==0&&PactGearAffixes.grade(p.m_21205_())==12,"recovery replay rejected");
  System.out.println("GEAR PRESERVATION FORGE PASS smithing="+allowed+" blocked="+blocked+" legacy="+recovered+" repair="+protectedCount+" + salvage");
 }
}
