package vn.isekai;

import java.math.BigInteger;
import java.util.UUID;
import java.util.Arrays;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

// Inject only into the disposable 0.3.15 and candidate QA jars.
@Mod.EventBusSubscriber(modid="isekai")
public class Legacy033 {
 static net.minecraft.world.level.storage.PlayerDataStorage playerStore(net.minecraft.server.MinecraftServer server)throws ReflectiveOperationException{
  var f=net.minecraft.server.players.PlayerList.class.getDeclaredField("f_11204_");f.setAccessible(true);
  return (net.minecraft.world.level.storage.PlayerDataStorage)f.get(server.m_6846_());
 }
 static final java.time.LocalDate QA_DATE=java.time.LocalDate.of(2027,1,1);
 static ItemStack transformed(net.minecraft.server.MinecraftServer server,Stage stage,int grade){
  var source=TowerKit.make(stage,1,grade);PactGearAffixes.ensure(source);PactAwake.put(source,"L",7);PactAwake.put(source,"G",2);PactAwake.put(source,"Q",3);
  // Current 0.3.15 prevents new invalid Runic transformations. Carry an
  // existing legacy-invalid stack exactly as old saves may already contain it,
  // while using a real registered smithing recipe for the compatible B5.
  if(grade>5){var legacy=new ItemStack(Economy.item("simplyswords:runic_longsword"));legacy.m_41751_(source.m_41783_().m_6426_());return legacy;}
  var recipe=(net.minecraft.world.item.crafting.SmithingRecipe)server.m_129783_().m_7465_().m_44043_(new net.minecraft.resources.ResourceLocation("simplyswords:netherite_longsword")).orElseThrow();
  var inv=new net.minecraft.world.SimpleContainer(new ItemStack(Economy.item(grade<=5?"minecraft:netherite_upgrade_smithing_template":"simplyswords:runic_tablet")),source,new ItemStack(Economy.item(grade<=5?"minecraft:netherite_ingot":"minecraft:diamond")));
  if(!recipe.m_5818_(inv,server.m_129783_()))throw new AssertionError("old native transformation match");
  var out=recipe.m_5874_(inv,server.m_129783_().m_9598_());if(out.m_41619_()||!out.m_41783_().equals(source.m_41783_()))throw new AssertionError("old transformation NBT");
  return out;
 }
 static void legacyReceipt(net.minecraft.server.MinecraftServer server,CompoundTag world,boolean write,String mode)throws Exception{
  var q=new ServerPlayer(server,Isekai.tower(server),new com.mojang.authlib.GameProfile(new UUID(33,1076),"LegacyReceipt")){
   @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
  };
  // Supply a normal test packet listener; the RPG XP sync path sends to the player.
  q.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },q);
  var uid=Isekai.id(q);String ticket;
  if(write){
   Isekai.book(q).save("floor",BigInteger.valueOf(34));Isekai.book(q).save("best",BigInteger.valueOf(34));Isekai.book(q).save("coin",BigInteger.valueOf(100));Isekai.set(q,"inside",1);Isekai.book(q).select(0);
   var ref=new ServerPlayer(server,Isekai.tower(server),new com.mojang.authlib.GameProfile(new UUID(33,1077),"LegacyRef"));
   Isekai.set(ref,"inside",1);Isekai.book(ref).save("floor",BigInteger.valueOf(34));Isekai.book(ref).save("best",BigInteger.valueOf(34));
   var r=new Isekai.Room(77,new Stage(BigInteger.valueOf(35),true,false),false);r.party.add(uid);r.party.add(Isekai.id(ref));
   r.phase=r.plan.waves;r.expected=r.dead=1;r.finishers=2;r.seconds=60;var run=new PactAscent.Run();run.hits.addAll(r.party);run.victory=true;PactAscent.runs.put(r,run);
   r.spire.enter(r,q);PactReturn.logout(r,uid,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(q));if(!PactReturn.eligible(r,uid))throw new AssertionError("prior eligible offline seat");
   PactEncounter.mailVictory(ref,r);ticket=run.ticket;world.m_128359_("qaLegacyReceiptTicket",ticket);
   var receipt=world.m_128469_(PactCheckpoint.owner(uid));var context=receipt.m_128469_("victory315");
   if(!context.m_128441_("loot")||!ticket.equals(receipt.m_128461_("ticket"))||!run.mailed)throw new AssertionError("prior modern earned receipt missing");
   world.m_128365_("qaLegacyReceiptLoot",context.m_128469_("loot").m_6426_());
  }else{
   ticket=world.m_128461_("qaLegacyReceiptTicket");
   if(ticket.isBlank()||playerStore(server).m_78435_(q)==null)throw new AssertionError("missing actual old receipt player.dat");
   if(mode.equals("upgrade")&&!ticket.equals(world.m_128469_(PactCheckpoint.owner(uid)).m_128461_("ticket")))throw new AssertionError("old receipt missing after migration");
   PactCheckpoint.claim(q);BigInteger actual=Isekai.book(q).coin();PactCheckpoint.claim(q);
   if(!Isekai.book(q).depth().equals(BigInteger.valueOf(35))||actual.compareTo(BigInteger.valueOf(100))<=0||!actual.equals(Isekai.book(q).coin())||!world.m_128469_(PactCheckpoint.owner(uid)).m_128461_("ticket").isEmpty())throw new AssertionError("old receipt core payout once");
   if(mode.equals("restart")&&!actual.toString().equals(world.m_128461_("qaLegacyReceiptCoin")))throw new AssertionError("legacy receipt replay on restart");
   var oldLoot=world.m_128469_("qaLegacyReceiptLoot");
   if(!Parcel.list(oldLoot).equals(Parcel.list(Isekai.data(q)))||oldLoot.m_128451_(TowerKit.BAG)!=Isekai.data(q).m_128451_(TowerKit.BAG)||!Realm.child(Pact.d(q),"paidVictory315").m_128471_(ticket))throw new AssertionError("old modern receipt exact pre-rolled parcel/ledger changed");
   world.m_128359_("qaLegacyReceiptCoin",actual.toString());
  }
  world.m_128365_("qaLegacyReceiptPlayer",q.m_20240_(new CompoundTag()));playerStore(server).m_78433_(q);
  System.out.println("LEGACY0316 RECEIPT "+mode+" PASS");
 }
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new com.mojang.authlib.GameProfile(new UUID(33,1075),"Legacy033"));
   var world=Pact.world(p);
   boolean write="seed".equals(System.getenv("ISEKAI_LEGACY_QA"));
   var floor=BigInteger.valueOf(1075);
   var coins=new BigInteger("456789000000");
   var level=p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();
   if(write){
    if(world.m_128441_("qaLegacy033"))throw new AssertionError("expected fresh world");
    level.setLevel(85);
    level.addXp(17);
    Isekai.set(p,"job",2);
    Isekai.book(p).save("floor",floor);
    Isekai.book(p).save("best",floor);
    Isekai.book(p).save("coin",coins);
    Pact.d(p).m_128405_("skyEpoch",2);
    Pact.d(p).m_128359_("endless/paid","1075");
    Shop14.bag(p).m_128405_("ticket",7);
    Realm.child(Isekai.data(p),"giftcode1").m_128379_("QA033",true);
    long previousG=System.currentTimeMillis()+600_000L;
    Pact.d(p).m_128356_("gearReady37",previousG);
    world.m_128356_("qaLegacyGReady",previousG);
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:diamond"),3));
    // Persist real 0.3.14 gear NBT (including generated affixes, upgrade, gems)
    // in the same synthetic character as the tower and RPG state.
    for(int i=1;i<=5;i++){
     var gear=i==4?new ItemStack(Economy.item("minecraft:diamond_chestplate")):TowerKit.make(new Stage(floor,false,false),i==5?14:i,i==1?5:i==2?10:12);
     if(i==5){
      // Seed vanilla unbreaking + mending NBT as an already enchanted shield.
      var ench=new net.minecraft.nbt.ListTag();
      for(String id:new String[]{"minecraft:unbreaking","minecraft:mending"}){
       var one=new CompoundTag();one.m_128359_("id",id);one.m_128405_("lvl",id.endsWith("unbreaking")?3:1);ench.add(one);
      }
      gear.m_41784_().m_128365_("Enchantments",ench);
     }
     if(i==4){gear.m_41784_().m_128405_("ikRelic",1);gear.m_41784_().m_128405_("ikTier",8);}
     if(i==1||i==3||i==4||i==5)gear.m_41784_().m_128405_("Damage",i*7);
     if(i==2)gear.m_41784_().m_128379_("Unbreakable",true);
     if(i==3)Dawn.put(gear,"Lock",1);
     PactAwake.put(gear,"L",7);PactAwake.put(gear,"G",2);PactAwake.put(gear,"Q",3);
     if(!PactGearAffixes.ensure(gear)||PactGearAffixes.lines(gear).isEmpty())throw new AssertionError("old gear roll "+i);
     if(i==5)p.m_8061_(net.minecraft.world.entity.EquipmentSlot.OFFHAND,gear);else p.m_150109_().m_6836_(i,gear);
     world.m_128365_("qaLegacyGear"+i,gear.m_41739_(new CompoundTag()));
    }
    // An old unappraised relic without an affix seed is not newly generated loot.
    var oldHelmet=new ItemStack(Economy.item("minecraft:diamond_helmet"));
    oldHelmet.m_41784_().m_128405_("ikRelic",1);oldHelmet.m_41784_().m_128405_("ikTier",8);
    oldHelmet.m_41714_(net.minecraft.network.chat.Component.m_237113_("Old unassessed helmet"));
    p.m_150109_().m_6836_(6,oldHelmet);
    // 0.3.13 native model identities, named weapons and relics already exist
    // in real saves. The audit-fix release must retain their full stack NBT.
    var newBow=TowerKit.make(new Stage(floor,false,false),25,12);
    PactGearAffixes.ensure(newBow);
    if(PactGearAffixes.family(newBow)!=35)throw new AssertionError("old named bow identity");
    p.m_150109_().m_6836_(7,newBow);
    world.m_128365_("qaLegacyNamedBow",newBow.m_41739_(new CompoundTag()));
    ItemStack newArmor=ItemStack.f_41583_;
    for(int tries=0;tries<128;tries++){
     var candidate=new ItemStack(Economy.item("minecraft:diamond_helmet"));var tag=candidate.m_41784_();
     tag.m_128405_("ikRelic",1);tag.m_128405_("ikTier",8);tag.m_128405_("ikGearNew313",1);
     PactGearAffixes.ensure(candidate);
     if(PactGearAffixes.family(candidate)==43){newArmor=candidate;break;}
    }
    if(newArmor.m_41619_())throw new AssertionError("old named armor generation");
    p.m_150109_().m_6836_(8,newArmor);
    world.m_128365_("qaLegacyNamedArmor",newArmor.m_41739_(new CompoundTag()));

    var legacyDiamond=transformed(server,new Stage(floor,false,false),5);
    var legacyRunic=transformed(server,new Stage(floor,false,false),12);
    p.m_150109_().m_6836_(9,legacyDiamond);p.m_150109_().m_6836_(10,legacyRunic);
    world.m_128365_("qaLegacyTransformed9",legacyDiamond.m_41739_(new CompoundTag()));
    world.m_128365_("qaLegacyTransformed10",legacyRunic.m_41739_(new CompoundTag()));
    var agenda=new Agenda(Isekai.data(p),QA_DATE);
    for(int period=0;period<3;period++){
     var page=agenda.page[period];
     int chosen=-1;for(int n=0;n<page.count;n++){int type=page.at(n);if(Agenda.need(period,type)>1){chosen=type;break;}}
     if(chosen<0)throw new AssertionError("no partial task fixture");
     if(page.hit(chosen,1,"minecraft:plains"))throw new AssertionError("partial task unexpectedly completes");
     if(page.progress(chosen)!=1)throw new AssertionError("old partial task not credited");
     world.m_128365_("qaLegacyAgenda"+period,page.n.m_6426_());
    }
    Isekai.book(p).select(0);Isekai.book(p).record(new Stage(floor,false,false),60);Isekai.book(p).save("coin",coins);
    world.m_128405_("qaLegacyContract",Isekai.book(p).progress());
    String[] periods={"day010","kills010","season010","points010","chapter010","weeklyPaid34"};
    int[] values={PactSaga.day(),3,PactSaga.season(),9,1,PactChallenge.week()-1};
    for(int k=0;k<periods.length;k++){Pact.set(p,periods[k],values[k]);world.m_128405_("qaLegacyPeriod"+k,values[k]);}
    world.m_128365_("qaLegacy033",p.m_20240_(new CompoundTag()));
   }else{
    if(!world.m_128441_("qaLegacy033"))throw new AssertionError("missing marker");
    if(playerStore(server).m_78435_(p)==null)throw new AssertionError("missing actual old player.dat");
    PactFrontier.migrate(p);
   }
   if(!Isekai.book(p).depth().equals(floor)||!Isekai.book(p).best().equals(floor)
     ||!"1075".equals(Pact.d(p).m_128461_("endless/paid")))throw new AssertionError("floor "+Isekai.book(p).depth());
   if(level.getLevel()!=85||level.getXp()!=17||Isekai.val(p,"job")!=2||!Isekai.book(p).coin().equals(coins)
      ||Realm.get(Shop14.bag(p),"ticket")!=7||!Realm.child(Isekai.data(p),"giftcode1").m_128471_("QA033")
      ||p.m_21205_().m_41613_()!=3||p.m_21205_().m_41720_()!=Economy.item("minecraft:diamond"))
    throw new AssertionError("legacy character "+level.getLevel()+" xp="+level.getXp()+" item="+p.m_21205_());
   for(int i=1;i<=5;i++){
    var gear=i==5?p.m_21206_():p.m_150109_().m_8020_(i);
    var expected=ItemStack.m_41712_(world.m_128469_("qaLegacyGear"+i));
    if(gear.m_41619_()||gear.m_41720_()!=expected.m_41720_()||gear.m_41613_()!=expected.m_41613_())
     throw new AssertionError("old gear missing "+i);
    PactGearAffixes.ensure(gear);
    if(PactAwake.tier(gear)!=7||PactAwake.value(gear,"G")!=2||PactAwake.value(gear,"Q")!=3
      ||PactGearAffixes.grade(gear)!=(i==1?5:i==2?10:i==4?8:12)
      ||PactGearAffixes.seed(gear)!=PactGearAffixes.seed(expected)
      ||!Arrays.equals(gear.m_41783_().m_128465_("ikGearLines37"),expected.m_41783_().m_128465_("ikGearLines37"))
      ||!gear.m_41783_().m_128437_("Enchantments",10).equals(expected.m_41783_().m_128437_("Enchantments",10))
      ||Pact.locked(gear)!=Pact.locked(expected)
      ||gear.m_41773_()!=expected.m_41773_()||gear.m_41776_()!=expected.m_41776_()
      ||gear.m_41783_().m_128471_("Unbreakable")!=expected.m_41783_().m_128471_("Unbreakable")
      ||PactGearAffixes.lines(gear).isEmpty())
     throw new AssertionError("old gear affix/upgrade/gem/rarity/durability changed "+i);
   }
   var helmet=p.m_150109_().m_8020_(6);
   if(helmet.m_41619_()||!helmet.m_41786_().getString().equals("Old unassessed helmet")||PactGearAffixes.grade(helmet)!=8)
    throw new AssertionError("old unappraised relic missing");
   if(!write)PactGearAffixes.ensure(helmet);
   if(PactGearAffixes.family(helmet)!=13||helmet.m_41784_().m_128451_("ikGearArmor313")!=0
     ||!helmet.m_41786_().getString().equals("Old unassessed helmet"))
    throw new AssertionError("old unappraised relic changed named family");
   System.out.println("LEGACY033 UNASSESSED RELIC "+System.getenv("ISEKAI_LEGACY_QA")+" PASS");
   for(int slot=7;slot<=8;slot++){
    var named=p.m_150109_().m_8020_(slot);
    var expected=ItemStack.m_41712_(world.m_128469_(slot==7?"qaLegacyNamedBow":"qaLegacyNamedArmor"));
    PactGearAffixes.ensure(named);
    if(PactGearAffixes.family(named)!=(slot==7?35:43)||!ItemStack.m_41728_(named,expected))
     throw new AssertionError("old native model gear changed "+slot);
   }
   System.out.println("LEGACY033 NAMED GEAR "+System.getenv("ISEKAI_LEGACY_QA")+" PASS");

   for(int slot=9;slot<=10;slot++){
    var old=p.m_150109_().m_8020_(slot);var expected=ItemStack.m_41712_(world.m_128469_("qaLegacyTransformed"+slot));
    if(!ItemStack.m_41728_(old,expected))throw new AssertionError("legacy transformed raw NBT changed "+slot);
    if(!write&&slot==9&&(PactGearAffixes.grade(old)!=5||PactAppraisal.rank(old)!=5))throw new AssertionError("old material-compatible B5 identity not recovered");
    if(!write&&slot==10&&(PactAppraisal.reason(p,slot,old).isEmpty()||PactGearAffixes.grade(old)!=0||PactGearAffixes.ensure(old)))throw new AssertionError("old Runic must be protected before explicit recovery");
   }
   var agenda=new Agenda(Isekai.data(p),QA_DATE);
   for(int i=0;i<3;i++)if(!agenda.page[i].n.equals(world.m_128469_("qaLegacyAgenda"+i)))throw new AssertionError("persisted quest page changed "+i);
   if(Isekai.book(p).progress()!=world.m_128451_("qaLegacyContract")||Isekai.book(p).progress()<=0)throw new AssertionError("persisted contract changed");
   String[] periods={"day010","kills010","season010","points010","chapter010","weeklyPaid34"};
   for(int k=0;k<periods.length;k++)if(Pact.n(p,periods[k])!=world.m_128451_("qaLegacyPeriod"+k))throw new AssertionError("legacy raw period state "+periods[k]);
   System.out.println("LEGACY0316 TRANSFORMED GEAR AND QUESTS "+System.getenv("ISEKAI_LEGACY_QA")+" PASS");
   legacyReceipt(server,world,write,System.getenv("ISEKAI_LEGACY_QA"));

   if(Pact.d(p).m_128454_("gearReady37")<world.m_128454_("qaLegacyGReady"))
    throw new AssertionError("legacy G cooldown shortened");
   if(!write)world.m_128365_("qaLegacy033",p.m_20240_(new CompoundTag()));
   playerStore(server).m_78433_(p);
   System.out.println("LEGACY033 DURABILITY G "+System.getenv("ISEKAI_LEGACY_QA")+" PASS");
   System.out.println("LEGACY033 GEAR "+System.getenv("ISEKAI_LEGACY_QA")+" 5 ITEMS PASS");
   System.out.println("LEGACY033 "+System.getenv("ISEKAI_LEGACY_QA")+" FLOOR 1075 LEVEL 85 PASS");
  }catch(Throwable t){System.out.println("LEGACY033 FAIL "+t);t.printStackTrace();}
 }
}
