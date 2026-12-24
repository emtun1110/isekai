package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Actual claimed/purchased artifacts and native weapon release, not simulated tag-only grants. */
@Mod.EventBusSubscriber(modid="isekai")
public final class GearAffixForgeCheckSpecial {
 static void req(boolean b,String message){if(!b)throw new AssertionError(message);}
 static ItemStack item(String key){return new ItemStack(Economy.item(key));}
 static ServerPlayer actor(MinecraftServer s,String name){
  UUID id=UUID.randomUUID();String unique=name.substring(0,Math.min(5,name.length()))+id.toString().replace("-","").substring(0,11);
  var p=new ServerPlayer(s,s.m_129783_(),new GameProfile(id,unique)){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   @Override public void m_9213_(Entity e){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
   @Override public void m_243124_(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener cb){}
  },p);
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
  var pos=s.m_129783_().m_220360_();p.m_7678_(pos.m_123341_()+.5,310,pos.m_123343_()+.5,0,0);
  p.m_150109_().f_35977_=0;return p;
 }
 static ItemStack findAndRemove(ServerPlayer p,String tag,int id){
  for(int i=0;i<36;i++){var x=p.m_150109_().m_8020_(i);if(x.m_41783_()!=null&&x.m_41783_().m_128451_(tag)==id){p.m_150109_().m_6836_(i,ItemStack.f_41583_);return x;}}
  throw new AssertionError("missing native award "+tag+" "+id);
 }
 static ItemStack preview(AbstractContainerMenu menu,ItemStack a,ItemStack b){
  menu.m_38853_(0).m_5852_(a);menu.m_38853_(1).m_5852_(b);
  if(menu instanceof AnvilMenu anvil)anvil.m_6640_();return menu.m_38853_(2).m_7993_();
 }
 static void station(ServerPlayer p,ItemStack original){
  var plain=new ItemStack(original.m_41720_());plain.m_41721_(Math.max(1,plain.m_41776_()/2));
  for(var menu:List.of(new AnvilMenu(0,p.m_150109_()),new GrindstoneMenu(0,p.m_150109_()))){
   req(!preview(menu,plain.m_41777_(),plain.m_41777_()).m_41619_(),"native ordinary repair control");
   var copy=original.m_41777_();
   req(preview(menu,plain.m_41777_(),original).m_41619_()&&ItemStack.m_41728_(copy,original),"native destructive secondary blocked, exact input kept");
   req(!preview(menu,plain.m_41777_(),plain.m_41777_()).m_41619_(),"prior ordinary preview restored");
  }
 }
 static TransientCraftingContainer input(){
  return new TransientCraftingContainer(new AbstractContainerMenu(null,0){
   public boolean m_6875_(net.minecraft.world.entity.player.Player p){return true;}
   public ItemStack m_7648_(net.minecraft.world.entity.player.Player p,int slot){return ItemStack.f_41583_;}
  },3,3);
 }
 static void items(MinecraftServer s){
  var p=actor(s,"QASpecialChapter");var l=s.m_129783_();int chapters=0,paid=0,paidPositive=0;ItemStack actualTransfer=ItemStack.f_41583_;
  var sharp=ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("minecraft:sharpness"));
  var repair=(RepairItemRecipe)l.m_7465_().m_44043_(new ResourceLocation("minecraft:repair_item")).orElseThrow();
  for(int floor=500;floor<=2500;floor+=100){
   Pact.set(p,"hunt020_"+floor,1);req(Pact.n(p,"blade020_"+floor)==0,"fresh unique receipt");
   PactPantheon.claim(p);var x=findAndRemove(p,"skyBlade020",floor);
   req(Pact.n(p,"blade020_"+floor)==1,"actual unique claim receipt");if(floor==500)actualTransfer=x;
   // Prior public build fails here; exact old native station path, not new helper ABI.
   station(p,x);
   req(PactGearIdentity.protectRepair(x),"all chapter identities protected");
   var original=x.m_41777_();var book=EnchantedBookItem.m_41161_(new EnchantmentInstance(sharp,3));
   var enriched=preview(new AnvilMenu(0,p.m_150109_()),x,book);
   req(!enriched.m_41619_()&&enriched.m_41783_().m_128451_("skyBlade020")==floor&&enriched.m_41783_().m_128451_("chapterSocket")==x.m_41783_().m_128451_("chapterSocket")&&enriched.m_41783_().m_128471_("Unbreakable")&&EnchantmentHelper.m_44831_(enriched).getOrDefault(sharp,0)==3,"legitimate book keeps full chapter identity");
   var inv=input();inv.m_6836_(0,x);inv.m_6836_(1,new ItemStack(x.m_41720_()));
   req(!repair.m_5818_(inv,l)&&repair.m_5874_(inv,l.m_9598_()).m_41619_(),"direct destructive repair blocked");
   var unlocked=x.m_41777_();unlocked.m_41784_().m_128405_("forge11scrap",1);
   req(!PactHarbor.eligible(unlocked,0)&&Dawn.block(p,5,x,ItemStack.f_41583_)!=null,"legacy and Harbor salvage denied");
   p.m_150109_().m_6836_(9,x);req(PactAppraisal.rank(x)==0&&PactAppraisal.price(x,1)==0&&!PactAppraisal.eligible(p,9,x),"chapter appraisal no invented rarity or sale");
   req(PactAppraisal.action(p,"appraisal quote 9:1")==0&&ItemStack.m_41728_(original,x),"old quote path denied without mutation");
   req(PactAppraisal.action(p,"appraisal open "+(50000+floor))==1&&!PactAppraisalShop.frame(p).views().get(9).sale()&&ItemStack.m_41728_(original,x),"modern chapter appraisal denies exact artifact and keeps raw NBT");
   PactAppraisalShop.close(p);p.m_150109_().m_6836_(9,ItemStack.f_41583_);
   req(PactPantheon.claim(p).startsWith("Không có kiếm"),"no auto regrant");chapters++;
  }
  var buyer=actor(s,"QASpecialPaid");Star.put(buyer,"star",2000);
  // The protective identity follows the item even after a different player holds it.
  var other=actor(s,"QASpecialTransfer");var transfer=actualTransfer;
  Dawn.put(transfer,"Lock",1);other.m_150109_().m_6836_(9,transfer);var heldCopy=transfer.m_41777_();
  req(Pact.n(other,"blade020_500")==0&&!PactAppraisal.eligible(other,9,transfer)&&PactGearIdentity.protectRepair(transfer)&&ItemStack.m_41728_(heldCopy,transfer),"transferred chapter identity still protected, original claim not granted");
  ItemStack chargedBow=null,paidShard=null,paidSword=null,paidAxe=null;
  for(int i=0;i<20;i++){
   int stars=Star.get(buyer,"star");Star.buy(buyer,i);var x=findAndRemove(buyer,"awakeGear",i+1);req(Star.get(buyer,"star")<stars,"actual paid native purchase");
   req(PactGearIdentity.protectRepair(x)&&PactGearIdentity.harborProtected(x,0),"paid artifact protection");if(i<11)station(buyer,x);
   if(i==0)paidSword=x.m_41777_();if(i==1)paidAxe=x.m_41777_();if(i==6)chargedBow=x.m_41777_();if(i==16)paidShard=x.m_41777_();
   buyer.m_150109_().m_6836_(9,x);int value=PactAppraisal.price(x,1);req(PactAppraisal.rank(x)==0,"paid ability no invented grade");
   if(value>0){
    var before=Isekai.book(buyer).coin();req(PactAppraisal.action(buyer,"appraisal quote 9:1")==1,"legacy actual quote");
    // legacy token deliberately accessed via exact quote record map, not a fabricated confirmation.
    try{
     var field=PactAppraisal.class.getDeclaredField("quotes");field.setAccessible(true);
     @SuppressWarnings("unchecked") var quotes=(Map<ServerPlayer,PactAppraisal.Quote>)field.get(null);var q=quotes.get(buyer);
     req(PactAppraisal.action(buyer,"appraisal accept "+q.token()+" 0")==1&&buyer.m_150109_().m_8020_(9)==x&&Isekai.book(buyer).coin().equals(before),"first confirmation warns without sale");
     q=quotes.get(buyer);req(q!=null&&q.warned()&&PactAppraisal.action(buyer,"appraisal accept "+q.token()+" 0")==1&&buyer.m_150109_().m_8020_(9).m_41619_()&&Isekai.book(buyer).coin().equals(before.add(BigInteger.valueOf(value))),"deliberate second confirmation exact unchanged price");
    }catch(ReflectiveOperationException failure){throw new AssertionError(failure);}
    paidPositive++;
   }
   buyer.m_150109_().m_6836_(9,ItemStack.f_41583_);paid++;
  }
  var dispenser=(CraftingRecipe)l.m_7465_().m_44043_(new ResourceLocation("minecraft:dispenser")).orElseThrow();
  var grid=input();for(int i:new int[]{0,1,2,3,5,6,8})grid.m_6836_(i,item("minecraft:cobblestone"));grid.m_6836_(7,item("minecraft:redstone"));
  grid.m_6836_(4,item("minecraft:bow"));req(dispenser.m_5818_(grid,l),"ordinary dispenser");grid.m_6836_(4,chargedBow);
  req(!dispenser.m_5818_(grid,l)&&dispenser.m_5874_(grid,l.m_9598_()).m_41619_(),"paid bow crafting sacrifice blocked");
  var transform=(SmithingRecipe)l.m_7465_().m_44043_(new ResourceLocation("minecraft:netherite_sword_smithing")).orElseThrow();
  var upgradeTemplate=item("minecraft:netherite_upgrade_smithing_template");var ingot=item("minecraft:netherite_ingot");
  var ordinaryTransform=new SimpleContainer(upgradeTemplate,item("minecraft:diamond_sword"),ingot);
  req(transform.m_5818_(ordinaryTransform,l)&&!transform.m_5874_(ordinaryTransform,l.m_9598_()).m_41619_(),"ordinary native smithing still allowed");
  for(var paidBase:List.of(paidSword,paidAxe)){
   String suffix=paidBase==paidSword?"sword":"axe";
   var nativeRecipe=(SmithingRecipe)l.m_7465_().m_44043_(new ResourceLocation("minecraft:netherite_"+suffix+"_smithing")).orElseThrow();
   Dawn.put(paidBase,"Lock",1);
   var specialTransform=new SimpleContainer(upgradeTemplate,paidBase,ingot);
   var upgraded=nativeRecipe.m_5874_(specialTransform,l.m_9598_());
   req(nativeRecipe.m_5818_(specialTransform,l)&&!upgraded.m_41619_()&&PactGearIdentity.paidArtifact(upgraded)&&Star.relic(upgraded)==Star.relic(paidBase)&&paidBase.m_41783_().equals(upgraded.m_41783_())&&Pact.locked(upgraded)&&PactAppraisal.rank(upgraded)==0&&PactAppraisal.requiresSpecialConfirmation(upgraded),"canonical preserving paid diamond to netherite smithing and legacy transformed variant");
   station(buyer,upgraded);
   var incompatible=item("minecraft:netherite_pickaxe");incompatible.m_41751_(paidBase.m_41783_().m_6426_());
   req(!PactGearIdentity.paidArtifact(incompatible),"incompatible forged native material not recognized");
  }
  var trim=(SmithingRecipe)l.m_7465_().m_44043_(new ResourceLocation("minecraft:sentry_armor_trim_smithing_template_smithing_trim")).orElseThrow();
  var template=item("minecraft:sentry_armor_trim_smithing_template");var armor=item("minecraft:diamond_chestplate");var plainTrim=new SimpleContainer(template,armor,item("minecraft:amethyst_shard"));
  req(trim.m_5818_(plainTrim,l)&&!trim.m_5874_(plainTrim,l.m_9598_()).m_41619_(),"ordinary trim");
  var specialTrim=new SimpleContainer(template,armor,paidShard);req(!trim.m_5818_(specialTrim,l)&&trim.m_5874_(specialTrim,l.m_9598_()).m_41619_(),"paid amethyst trim sacrifice blocked");
  Star.buy(buyer,16);Star.buy(buyer,16);var paidRepeat=findAndRemove(buyer,"awakeGear",17);
  req(paidRepeat.m_41613_()==2&&PactGearIdentity.protectRepair(paidRepeat)&&PactAppraisal.requiresSpecialConfirmation(paidRepeat),"stacked repeated paid artifact remains protected");
  for(int i=0;i<16;i++)Star.buy(buyer,14);
  var paidFeathers=findAndRemove(buyer,"awakeGear",15);var catalog=Catalog.ALL[109];int safe=PactConversionCap.catalogSell(catalog);
  req(safe>0&&paidFeathers.m_41613_()==catalog.count(),"real legacy catalog sale fixture");
  buyer.m_150109_().m_6836_(9,paidFeathers);var cash=Isekai.book(buyer).coin();var savedFeathers=paidFeathers.m_41777_();
  Shop14.trade(buyer,catalog,1,true,safe);
  req(Isekai.book(buyer).coin().equals(cash)&&ItemStack.m_41728_(savedFeathers,paidFeathers),"fixed-lot legacy shop refuses custom paid item");
  var ordinaryFeathers=new ItemStack(Economy.item("minecraft:feather"),catalog.count());
  buyer.m_150109_().m_6836_(10,ordinaryFeathers);Shop14.trade(buyer,catalog,1,true,safe);
  req(ordinaryFeathers.m_41619_()&&Isekai.book(buyer).coin().equals(cash.add(BigInteger.valueOf(safe)))&&ItemStack.m_41728_(savedFeathers,paidFeathers),"legacy shop ordinary sale still works without consuming paid stack");
  var spoof=item("minecraft:diamond_sword");spoof.m_41784_().m_128405_("skyBlade020",500);spoof.m_41784_().m_128405_("awakeGear",20);
  req(!PactGearIdentity.specialArtifact(spoof),"different item cannot manufacture artifact classification");
  System.out.println("SPECIAL ITEM FORGE PASS chapter="+chapters+" paid="+paid+" paid legacy confirmed sale="+paidPositive+" native station/repair/craft/trim/Harbor/appraisal");
 }
 static final class Capture {
  final ServerPlayer player;final List<AbstractArrow> arrows=new ArrayList<>();final List<FireworkRocketEntity> rockets=new ArrayList<>();
  Capture(ServerPlayer p){player=p;}
  @SubscribeEvent public void join(EntityJoinLevelEvent e){if(!e.isCanceled()&&e.getEntity() instanceof AbstractArrow a&&a.m_19749_()==player)arrows.add(a);if(!e.isCanceled()&&e.getEntity() instanceof FireworkRocketEntity r&&r.m_19749_()==player)rockets.add(r);}
 }
 static ItemStack gear(int f,int g){var x=TowerKit.make(new Stage(BigInteger.valueOf(500),false,false),f,g);PactGearAffixes.ensure(x);return x;}
 static void assertSource(AbstractArrow arrow,ItemStack actual){
  var mark=PactSaga.shots.get(arrow);req(mark!=null&&PactGearAffixes.family(mark.weapon())==PactGearAffixes.family(actual)&&PactGearAffixes.grade(mark.weapon())==PactGearAffixes.grade(actual)&&PactGearAffixes.seed(mark.weapon())==PactGearAffixes.seed(actual),"exact actual native projectile source");
  var visual=PactGearVisualFx.mark(arrow);if(PactGearVisualProfile.arrow(PactGearAffixes.family(actual),PactGearAffixes.grade(actual))!=null)req(visual!=null&&visual.family()==PactGearAffixes.family(actual)&&visual.grade()==PactGearAffixes.grade(actual),"native visual source family and grade");
 }
 static void launch(MinecraftServer s){
  var p=actor(s,"QASpecialArrows");var l=s.m_129783_();var capture=new Capture(p);MinecraftForge.EVENT_BUS.register(capture);
  try{
   for(int repeat=0;repeat<2;repeat++)for(String ammo:List.of("minecraft:arrow","minecraft:spectral_arrow","minecraft:tipped_arrow")){
    var cross=gear(32,12);var bow=gear(7,5);var cb=(CrossbowItem)cross.m_41720_();
    // Actual charged crossbow; no loose ammo in main bow shot.
    p.m_150109_().m_6836_(0,cross);p.m_150109_().m_6836_(1,item(ammo));
    if(repeat==1)cross.m_41663_(ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("minecraft:multishot")),1);
    cb.m_7203_(l,p,InteractionHand.MAIN_HAND);cb.m_5551_(cross,l,p,0);p.m_5810_();
    req(CrossbowItem.m_40932_(cross),"charged actual native stack");
    p.m_150109_().m_6836_(0,bow);p.m_8061_(EquipmentSlot.OFFHAND,cross);
    req(!bow.m_41720_().m_7203_(l,p,InteractionHand.MAIN_HAND).m_19089_().m_19077_(),"no-ammo main bow passes through");
    int start=capture.arrows.size();req(cb.m_7203_(l,p,InteractionHand.OFF_HAND).m_19089_().m_19077_(),"native offhand launch");
    req(capture.arrows.size()-start==(repeat==0?1:3),"native multishot/projectile count");
    for(int i=start;i<capture.arrows.size();i++){
     var arrow=capture.arrows.get(i);assertSource(arrow,cross);var saved=arrow.getPersistentData().m_128469_("isekaiShot113").m_6426_();
     PactSaga.shots.remove(arrow);PactSaga.launched(new EntityJoinLevelEvent(arrow,l,true));
     assertSource(arrow,cross);req(saved.equals(arrow.getPersistentData().m_128469_("isekaiShot113")),"immutable old schema reload");
    }
   }
   // Main-hand native crossbow with a competing offhand bow, and charged
   // near-broken multishot whose first shot consumes the final durability.
   for(boolean breaking:new boolean[]{false,true}){
    var cross=gear(32,breaking?5:12);var cb=(CrossbowItem)cross.m_41720_();
    if(breaking){cross.m_41663_(ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation("minecraft:multishot")),1);cross.m_41721_(cross.m_41776_()-1);}
    p.m_150109_().m_6836_(0,cross);p.m_8061_(EquipmentSlot.OFFHAND,gear(7,5));p.m_150109_().m_6836_(1,item("minecraft:arrow"));
    cb.m_7203_(l,p,InteractionHand.MAIN_HAND);cb.m_5551_(cross,l,p,0);p.m_5810_();
    var before=cross.m_41777_();int start=capture.arrows.size();cb.m_7203_(l,p,InteractionHand.MAIN_HAND);
    req(capture.arrows.size()-start==(breaking?3:1)&&(!breaking||cross.m_41619_()),"main native crossbow exact volley even at last durability");
    for(int i=start;i<capture.arrows.size();i++)assertSource(capture.arrows.get(i),before);
   }
   var rocketCross=gear(32,12);var launcher=(CrossbowItem)rocketCross.m_41720_();
   p.m_150109_().m_6836_(0,rocketCross);p.m_8061_(EquipmentSlot.OFFHAND,item("minecraft:firework_rocket"));p.m_150109_().m_6836_(1,ItemStack.f_41583_);
   launcher.m_7203_(l,p,InteractionHand.MAIN_HAND);launcher.m_5551_(rocketCross,l,p,0);p.m_5810_();req(CrossbowItem.m_40932_(rocketCross),"native held firework loaded");int arrowsBefore=capture.arrows.size();
   launcher.m_7203_(l,p,InteractionHand.MAIN_HAND);
   req(capture.rockets.size()==1&&capture.arrows.size()==arrowsBefore&&!capture.rockets.get(0).getPersistentData().m_128441_("isekaiShot113"),"native firework preserved, no unrelated arrow attribution: rockets="+capture.rockets.size()+" arrowsBefore="+arrowsBefore+" after="+capture.arrows.size());
   for(var hand:InteractionHand.values()){
    var bow=gear(7,5);p.m_150109_().m_6836_(0,hand==InteractionHand.MAIN_HAND?bow:item("minecraft:stone"));p.m_8061_(EquipmentSlot.OFFHAND,hand==InteractionHand.OFF_HAND?bow:ItemStack.f_41583_);
    p.m_150109_().m_6836_(1,item("minecraft:arrow"));int start=capture.arrows.size();
    bow.m_41720_().m_7203_(l,p,hand);bow.m_41720_().m_5551_(bow,l,p,0);p.m_5810_();req(capture.arrows.size()==start+1,"native bow shot");
    assertSource(capture.arrows.get(start),bow);
   }
   var unrelated=new Arrow(l,p);PactSaga.launched(new EntityJoinLevelEvent(unrelated,l));req(!PactSaga.shots.containsKey(unrelated)&&!unrelated.getPersistentData().m_128441_("isekaiShot113"),"unrelated player projectile no mark");
   var mobArrow=new Arrow(l,new Zombie(l));PactSaga.launched(new EntityJoinLevelEvent(mobArrow,l));req(!PactSaga.shots.containsKey(mobArrow),"mob projectile no mark");
   System.out.println("SPECIAL NATIVE PROJECTILE FORGE PASS arrows="+capture.arrows.size()+" exact main/offhand charged variants and immutable reload");
  }finally{MinecraftForge.EVENT_BUS.unregister(capture);for(var x:capture.arrows)x.m_146870_();for(var x:capture.rockets)x.m_146870_();}
 }
 static float contact(MinecraftServer s,boolean competingBow,ItemStack originalCross,ItemStack originalBow,ItemStack originalSword)throws Exception{
  var p=actor(s,"QADamage"+(competingBow?"Bow":"Sword"));
  var crit=p.m_21051_(ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib","crit_chance")));
  if(crit!=null){for(var mod:new ArrayList<>(crit.m_22122_()))crit.m_22120_(mod.m_22209_());crit.m_22100_(0);}
  var level=s.m_129783_();var cross=originalCross.m_41777_();var bow=originalBow.m_41777_();var sword=originalSword.m_41777_();
  var cb=(CrossbowItem)cross.m_41720_();p.m_150109_().m_6836_(0,cross);p.m_150109_().m_6836_(1,item("minecraft:arrow"));
  cb.m_7203_(level,p,InteractionHand.MAIN_HAND);cb.m_5551_(cross,level,p,0);p.m_5810_();
  req(CrossbowItem.m_40932_(cross),"charged native contact fixture");
  p.m_150109_().m_6836_(0,competingBow?bow:sword);p.m_8061_(EquipmentSlot.OFFHAND,cross);
  if(competingBow)req(!bow.m_41720_().m_7203_(level,p,InteractionHand.MAIN_HAND).m_19089_().m_19077_(),"no loose ammo main bow");
  var cap=new Capture(p);MinecraftForge.EVENT_BUS.register(cap);
  try{
   req(cb.m_7203_(level,p,InteractionHand.OFF_HAND).m_19089_().m_19077_()&&cap.arrows.size()==1,"actual offhand contact arrow");
   var a=cap.arrows.get(0);assertSource(a,cross);p.m_150109_().m_6836_(0,bow);
   var victim=new Zombie(level);victim.m_7678_(p.m_20185_()+3,p.m_20186_(),p.m_20189_(),0,0);
   victim.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(500);victim.m_21153_(500);
   a.m_20334_(3,0,0);a.m_36762_(false);float hp=victim.m_21223_();
   var hit=AbstractArrow.class.getDeclaredMethod("m_5790_",net.minecraft.world.phys.EntityHitResult.class);hit.setAccessible(true);hit.invoke(a,new net.minecraft.world.phys.EntityHitResult(victim));
   float delta=hp-victim.m_21223_();req(delta>0,"real native contact damage");return delta;
  }finally{MinecraftForge.EVENT_BUS.unregister(cap);for(var a:cap.arrows)a.m_146870_();}
 }
 static void damage(MinecraftServer s)throws Exception{
  var cross=gear(32,12);var bow=gear(7,5);var sword=gear(1,5);var control=new ArrayList<Float>();var competing=new ArrayList<Float>();
  for(int i=0;i<32;i++){control.add(contact(s,false,cross,bow,sword));competing.add(contact(s,true,cross,bow,sword));}
  double a=control.stream().mapToDouble(Float::doubleValue).average().orElseThrow(),b=competing.stream().mapToDouble(Float::doubleValue).average().orElseThrow();
  req(Math.abs(a-b)<=Math.max(a,b)*.15,"32+32 matched native contacts differ by more than random-crit tolerance: "+a+" / "+b);
  System.out.println("SPECIAL NATIVE DAMAGE FORGE PASS 32+32 matched native contacts control="+a+" competingBow="+b+" min/max="+Collections.min(control)+"/"+Collections.max(control)+" vs "+Collections.min(competing)+"/"+Collections.max(competing));
 }
 static void run(MinecraftServer s){items(s);launch(s);try{damage(s);}catch(Exception error){throw new AssertionError(error);}}
 @SubscribeEvent public static void start(ServerStartedEvent e){
  String mode=System.getenv("ISEKAI_SPECIAL_QA");
  if(mode==null)return;
  if(mode.equals("red")){
   int failures=0;
   try{items(e.getServer());}catch(AssertionError expected){System.out.println("SPECIAL QA EXPECTED BASELINE RED items: "+expected);failures++;}
   try{launch(e.getServer());}catch(AssertionError expected){System.out.println("SPECIAL QA EXPECTED BASELINE RED launch: "+expected);failures++;}
   System.out.println("SPECIAL QA "+(failures==2?"RED CONFIRMED":"RED NOT CONFIRMED")+" "+failures+"/2");return;
  }
  try{if(mode.equals("items"))items(e.getServer());else if(mode.equals("launch"))launch(e.getServer());else if(mode.equals("damage"))damage(e.getServer());else run(e.getServer());System.out.println("SPECIAL QA PASS "+mode);}
  catch(Throwable unexpected){unexpected.printStackTrace();System.out.println("SPECIAL QA FAIL "+mode);}
 }
}
