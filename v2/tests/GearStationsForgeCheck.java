package vn.isekai;
import java.math.BigInteger;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;

/** Real synthetic native station previews: must not consume meaningful gear as repair material. */
final class GearStationsForgeCheck {
 static void require(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 static ItemStack rare(){var item=TowerKit.make(new Stage(BigInteger.valueOf(500),false,false),1,5);
  PactGearAffixes.ensure(item);PactAwake.put(item,"L",7);PactAwake.put(item,"G",2);PactAwake.put(item,"Q",3);
  item.m_41721_(item.m_41776_()/4);return item;}
 static ItemStack ordinary(ItemStack model){var item=new ItemStack(model.m_41720_());item.m_41721_(item.m_41776_()/2);return item;}
 static ItemStack result(AbstractContainerMenu menu,ItemStack first,ItemStack second){
  menu.m_38853_(0).m_5852_(first);menu.m_38853_(1).m_5852_(second);
  if(menu instanceof AnvilMenu anvil)anvil.m_6640_();
  return menu.m_38853_(2).m_7993_();
 }
 static boolean retains(ItemStack result,ItemStack source){return !result.m_41619_()&&PactGearAffixes.grade(result)==PactGearAffixes.grade(source)
  &&PactGearAffixes.seed(result)==PactGearAffixes.seed(source)&&PactAwake.tier(result)==PactAwake.tier(source)
  &&PactAwake.value(result,"G")==PactAwake.value(source,"G")&&PactAwake.value(result,"Q")==PactAwake.value(source,"Q");}
 static void run(MinecraftServer server){
  var player=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"GearStationsAudit"));
  int errors=0;
  for(String station:new String[]{"anvil","grindstone"}){
   java.util.function.Supplier<AbstractContainerMenu> menu=()->station.equals("anvil")?new AnvilMenu(0,player.m_150109_()):new GrindstoneMenu(0,player.m_150109_());
   var valuable=rare();var first=ordinary(valuable);
   var reusable=menu.get();
   var ordinaryFirst=ordinary(valuable);
   require(!result(reusable,ordinaryFirst,ordinary(valuable)).m_41619_(),station+" valid baseline preview");
   var lost=result(reusable,first,valuable);
   System.out.println("GEAR STATIONS "+station+" valuable secondary output="+!lost.m_41619_()+" preserved="+retains(lost,valuable));
   if(!lost.m_41619_())errors++;
   require(!result(reusable,first,ordinary(first)).m_41619_(),station+" valid preview restored after protected input removed");
   var preserved=result(menu.get(),rare(),ordinary(valuable));
   System.out.println("GEAR STATIONS "+station+" primary protected output="+!preserved.m_41619_());
   // Keep the full original custom identity when it is the base, and repair using ordinary equipment.
   var base=rare();var repair=result(menu.get(),base,ordinary(base));
   require(retains(repair,base),station+" ordinary sacrifice retains primary gear");
   require(repair.m_41773_()<base.m_41773_(),station+" durability improves");
   var plain=ordinary(valuable);var nativeRepair=result(menu.get(),plain,ordinary(plain));
   require(!nativeRepair.m_41619_(),station+" ordinary native repair remains");
  }
  var originals=TowerKit.make(new Stage(BigInteger.valueOf(500),false,false),1,12);
  PactGearAffixes.ensure(originals);PactAwake.put(originals,"L",20);
  var oldRunic=new ItemStack(Economy.item("simplyswords:runic_longsword"));oldRunic.m_41751_(originals.m_41783_().m_6426_());
  var copy=oldRunic.m_41783_().m_6426_();int power=java.util.Arrays.stream(PactGearAffixes.contribution(oldRunic)).sum();
  System.out.println("GEAR STATIONS incompatible identity family="+PactGearAffixes.family(oldRunic)+" grade="+PactGearAffixes.grade(oldRunic)+" custom stat sum="+power);
  require(PactGearIdentity.invalidTower(oldRunic)&&PactGearIdentity.oldRunic(oldRunic),"actual old runic fixture");
  require(oldRunic.m_41783_().equals(copy),"quarantined identity raw NBT remains unchanged");
  var corrected=PactGearIdentity.recovery(oldRunic);
  require(PactGearAffixes.grade(corrected)==12&&java.util.Arrays.equals(PactGearAffixes.contribution(corrected),PactGearAffixes.contribution(originals)),"exact high-tier power restored only after explicit recovery");
  if(power>0||PactGearAffixes.family(oldRunic)>0)errors++;
  String[] profile=new String[30];java.util.Arrays.fill(profile,"");profile[29]=PactStatus.gearDetails(0,oldRunic,"");
  var detail=PactGearDetail.detail(profile,0);
  require(detail!=null&&detail.lines().stream().anyMatch(x->x.contains("tạm dừng dòng phụ Vọng Tinh")&&x.contains("/khue khoiphucdo"))&&detail.lines().stream().noneMatch(x->x.startsWith("Cơ bản:")),"quarantine is visible in N without claiming inactive affixes");
  require(PactAwake.tier(oldRunic)==20&&detail.lines().stream().anyMatch(x->x.startsWith("Cường hóa: +20")),"generic paid upgrade retained without claiming it is paused");
  var unassessed=oldRunic.m_41777_();unassessed.m_41783_().m_128473_(PactGearAffixes.SEED);unassessed.m_41783_().m_128473_(PactGearAffixes.LINES);
  var oldTag=unassessed.m_41783_().m_6426_();boolean mutated=PactGearAffixes.ensure(unassessed);
  System.out.println("GEAR STATIONS incompatible unassessed modified="+mutated+" raw tag same="+unassessed.m_41783_().equals(oldTag));
  if(mutated||!unassessed.m_41783_().equals(oldTag))errors++;
  // Real vanilla ItemStack serialization and reloading retains the unassessed
  // legacy data untouched; only the user's explicit compatible recovery
  // returns it to the valid family and permits correct B12 appraisal.
  var disk=ItemStack.m_41712_(unassessed.m_41739_(new net.minecraft.nbt.CompoundTag()));
  require(oldTag.equals(disk.m_41783_())&&!PactGearAffixes.ensure(disk)&&oldTag.equals(disk.m_41783_()),"quarantined old raw metadata unchanged after serialize/load");
  var afterRecovery=PactGearIdentity.recovery(disk);
  require(!afterRecovery.m_41619_()&&PactGearAffixes.grade(afterRecovery)==12&&PactAwake.tier(afterRecovery)==20,"unassessed old Runic recovery retains grade and paid upgrades");
  require(PactGearAffixes.ensure(afterRecovery)&&PactGearAffixes.lines(afterRecovery).size()==PactGearCatalog.count(12),"only valid recovered identity receives full B12 affixes");
  // Existing two forge systems store mutually independent markers. Check their advertised cross-system guards with adequate funds.
  var plainTower=TowerKit.make(new Stage(BigInteger.valueOf(300),false,false),1,4);
  plainTower.m_41784_().m_128405_("forge11scrap",1);
  Isekai.book(player).save("coin",BigInteger.valueOf(1_000_000_000L));Isekai.set(player,"dsDust",1_000);
  require(PactHarbor.eligible(plainTower,0)&&Dawn.block(player,5,plainTower,ItemStack.f_41583_)==null,"ordinary B4 intentionally marked salvage remains enabled");
  for(String tag:new String[]{"forge11rank","forge11gem",PactNebula.STAMP}){
   var invested=plainTower.m_41777_();invested.m_41784_().m_128405_(tag,1);
   String dawn=Dawn.block(player,5,invested,ItemStack.f_41583_);
   boolean garden=PactHarbor.eligible(invested,0);
   System.out.println("GEAR STATIONS salvage cross-system marker "+tag+" Dawn="+dawn+" Harbor="+garden);
   if(dawn==null||garden)errors++;
   if(tag.equals("forge11rank"))require(PactHarbor.eligible(invested,1),"explicit rank filter remains usable for lower rarity ungemmed weapon");
   else require(!PactHarbor.eligible(invested,5),"socket or awakening protected at every rank limit");
  }
  require(errors==0,"gear station/cross-system preservation failures: "+errors+"/7");
  System.out.println("GEAR STATIONS FORGE PASS");
 }
}
