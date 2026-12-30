package vn.isekai;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;

@Mod.EventBusSubscriber(modid="isekai")
public class Upgrade222 {
 static void gift(net.minecraft.server.MinecraftServer server)throws Exception{
  var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"Gift115")){
   @Override public void m_213846_(net.minecraft.network.chat.Component message){}
  };
  var other=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"Other115"));
  var disp=server.m_129892_().m_82094_();
  if(disp.execute("giftcode",server.m_129893_().m_81329_(p))!=1)throw new AssertionError("command");
  // Reload is an admin command, primarily used by the dedicated-server console.
  if(disp.execute("giftreload",server.m_129893_())!=1)throw new AssertionError("console giftreload");
  try{disp.execute("giftreload",server.m_129893_().m_81329_(p).m_81325_(0));throw new AssertionError("unauthorized giftreload");}
  catch(com.mojang.brigadier.exceptions.CommandSyntaxException expected){}
  System.out.println("GIFT RELOAD CONSOLE FORGE PASS");
  var f=java.nio.file.Files.createTempFile("gift115",".txt");
  try{
   String config="\uFEFFOld=20xu\nLegacy=5000xu,5vethuong,2vecaocap\nLIMIT=1xu,1vethuong|luot=1|han=01/01/2028 00:00\nBAD=9xu|han=31/02/2027 12:00\nDUP=1xu\ndup=1xu\nZERO=1xu|luot=0\n";
   java.nio.file.Files.writeString(f,config);
   PactGift.init(f);
   if(!java.nio.file.Files.readString(f).equals(config))throw new AssertionError("overwrite");
   var end=java.time.Instant.parse("2027-12-31T17:00:00Z");
   var now=end.minusSeconds(1);
   var book=Isekai.book(p);var bag=Shop14.bag(p);
   book.save("coin",new java.math.BigInteger("456789000000"));
   Realm.child(Isekai.data(p),"giftcode1").m_128379_("OLD",true);
   if(!PactGift.redeem(p,"old",f,now).contains("đã dùng"))throw new AssertionError("history");
   for(String k:new String[]{"BAD","DUP","ZERO"}){
    try{PactGift.redeem(p,k,f,now);throw new AssertionError(k);}
    catch(IllegalArgumentException|java.time.DateTimeException expected){}
   }
   if(!PactGift.redeem(p,"legacy",f,now).startsWith("Đã nhận")||
      !PactGift.redeem(p,"LEGACY",f,now).contains("đã dùng")||
      !book.coin().toString().equals("456789005000")||Realm.get(bag,Luck.key[0])!=5||Realm.get(bag,Luck.key[1])!=2)throw new AssertionError("legacy");
   if(!PactGift.redeem(p,"LIMIT",f,end).contains("hết hạn"))throw new AssertionError("expiry");
   bag.m_128405_("ticket",1000000);
   if(!PactGift.redeem(p,"LIMIT",f,now).contains("không đủ"))throw new AssertionError("full");
   bag.m_128405_("ticket",5);
   if(!PactGift.redeem(p,"LIMIT",f,now).startsWith("Đã nhận")||
      !PactGift.redeem(other,"limit",f,now).contains("hết lượt")||
      !book.coin().toString().equals("456789005001"))throw new AssertionError("quota");
   var counts=Realm.child(Pact.world(p),"giftUses115");
   counts.m_128405_("LIMIT",0);
   PactGift.ledger=null;
   if(!PactGift.redeem(other,"limit",f,now).contains("hết lượt")||Realm.get(counts,"LIMIT")!=1)throw new AssertionError("world rollback");
   if(PactGift.resume(p,"LIMIT",f,PactGift.ledger)!=null)throw new AssertionError("already saved");
   PactGift.ledger=null;
   var restored=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.fromString(Pact.uuid(p)),"Gift115"));
   if(!PactGift.redeem(restored,"limit",f,now).contains("đã dùng")||
      !Realm.child(Isekai.data(restored),"giftcode1").m_128441_("LIMIT"))throw new AssertionError("UUID recovery");
   var first=PactGift.config(f);
   if(first!=PactGift.config(f))throw new AssertionError("cache");
   java.nio.file.Files.writeString(f,"FEST=10xu|luot=50|dadung=49\nBAD=1000001vethuong\nBAD2=1000001vecaocap\nBAD3=1xu|dadung=2|dadung=2\n");
   var next=PactGift.config(f);
   if(first==next||next.errors().size()!=3||next.errors().get("BAD")!=2||next.errors().get("BAD2")!=3)throw new AssertionError("line numbers");
   if(!PactGift.redeem(other,"fest",f,now).startsWith("Đã nhận")||Realm.get(counts,"FEST")!=50||
      !PactGift.redeem(p,"fest",f,now).contains("hết lượt"))throw new AssertionError("legacy floor");
   java.nio.file.Files.writeString(f,"FEST=10xu|luot=50|dadung=1\n");
   if(!PactGift.redeem(p,"fest",f,now).contains("hết lượt"))throw new AssertionError("floor reduced");
   PactGift.ledger=null;
   java.nio.file.Files.writeString(f.resolveSibling(f.getFileName()+".log"),"partial",java.nio.file.StandardOpenOption.APPEND);
   try{PactGift.redeem(p,"fest",f,now);throw new AssertionError("broken journal");}catch(java.io.IOException expected){}
   java.nio.file.Files.writeString(f,"TEST=1xu\n");
   var stamp=java.nio.file.Files.getLastModifiedTime(f);
   if(PactGift.lookup(f,"TEST").amounts()[0]!=1)throw new AssertionError("initial value");
   java.nio.file.Files.writeString(f,"TEST=2xu\n");
   java.nio.file.Files.setLastModifiedTime(f,stamp);
   PactGift.loaded-=6000000000L;
   if(PactGift.lookup(f,"TEST").amounts()[0]!=2)throw new AssertionError("stale cache");
   var receipt=f.resolveSibling(f.getFileName()+".log");
   String id=Pact.uuid(other);
   for(String invalid:new String[]{"X "+id+" 2147483648","X "+"-".repeat(36)+" 1","X "+id+" 1 D","X "+id+" 1 P 0 0 0"}){
    java.nio.file.Files.writeString(receipt,invalid+"\n");
    try{new PactGift.Ledger(receipt);throw new AssertionError("invalid receipt");}catch(java.io.IOException expected){}
   }
   java.nio.file.Files.writeString(receipt,"PREV "+id+" 3\nRECOVER "+id+" 9 P 17 1 2\n");
   var journal=PactGift.journal(receipt);
   if(!PactGift.redeem(other,"PREV",f,now).contains("đã dùng"))throw new AssertionError("legacy receipt");
   var wallet=Isekai.book(other);
   var before=wallet.coin();
   var tickets=Shop14.bag(other);
   tickets.m_128405_("gold",1000000);
   if(!PactGift.resume(other,"RECOVER",f,journal).contains("không đủ")||!wallet.coin().equals(before))throw new AssertionError("full recovery");
   tickets.m_128405_("gold",0);
   if(!PactGift.resume(other,"RECOVER",f,journal).startsWith("Đã nhận")||
      !wallet.coin().equals(before.add(java.math.BigInteger.valueOf(17)))||Realm.get(tickets,"gold")!=2||
      Realm.get(counts,"RECOVER")!=9)throw new AssertionError("recovery");
   PactGift.ledger=null;
   if(PactGift.resume(other,"RECOVER",f,PactGift.journal(receipt))!=null||
      new PactGift.Ledger(receipt).get(id,"RECOVER")!=null||
      !wallet.coin().equals(before.add(java.math.BigInteger.valueOf(17))))throw new AssertionError("double recovery");
   System.out.println("GIFTCODE117 PASS");
  }finally{
   java.nio.file.Files.deleteIfExists(f);
   java.nio.file.Files.deleteIfExists(f.resolveSibling(f.getFileName()+".log"));
   PactGift.ledger=null;
  }

 }
 // Logical kill schedule only. Wall-clock tick performance is measured separately.
 static void routes(){
  for(int size=1;size<=5;size++)for(boolean spread:new boolean[]{false,true}){
   PactWild.farms.clear();
   long earned=0,baseline=0;
   for(int tick=0;tick<36000;tick+=100)for(int group=0;group<(spread?size:1);group++){
    var weights=new java.util.TreeMap<UUID,Double>();
    for(int i=0;i<size;i++)if(!spread||i==group)weights.put(new UUID(11,i),1d/(i+1));
    var key=new PactWild.Source(weights.firstKey(),tick%200==0?"zombie":"skeleton",group*10,0);
    int kills=PactWild.repeat(key,tick);
    int pool=PactWild.reward(6,2.5,10,0,1,PactWild.penalty(kills));
    var shares=PactWild.split(pool,weights);
    if(shares.values().stream().anyMatch(n->n<=0)||shares.values().stream().mapToInt(n->n).sum()!=pool)
     throw new AssertionError("route split");
    earned+=pool;
    baseline+=31;
   }
   if(earned>baseline*1.1||earned<=0)throw new AssertionError("route payout");
   System.out.println("PHASE3 XP MODEL size="+size+" spread="+spread+" ticks=36000 poolPerHour="+2*earned+" reference="+2*baseline);
  }
  PactWild.farms.clear();
 }
 static void eventSite(net.minecraft.server.level.ServerLevel level,ServerPlayer actor){
   var spawn=level.m_220360_();
   int x=((spawn.m_123341_()+400)&~15)+6,z=(spawn.m_123343_()&~15)+8;
   var pos=new net.minecraft.core.BlockPos(x,176,z);
   level.m_6325_(x>>4,z>>4);
   actor.m_7678_(x-18,173,z,0,0);
   if(!PactWildEvents.eligible(actor))throw new AssertionError("event audience ineligible");
   var server=level.m_7654_();
   server.m_129892_().m_230957_(server.m_129893_(),"fillbiome "+(x-6)+" 168 "+(z-8)+" "+(x+9)+" 184 "+(z+7)+" minecraft:plains");
   for(int i=0;i<=4;i+=2){
    var p=pos.m_7918_(i,0,0);
    level.m_7731_(p.m_7495_(),Island.block("grass_block"),3);
    for(int y=0;y<=3;y++)level.m_7731_(p.m_7918_(0,y,0),Island.block("air"),3);
   }
   var site=PactWildEvents.site(level,actor.m_20183_());
   if(!pos.equals(site))throw new AssertionError("event slope "+pos+" found "+site+" allowed="+PactWildEvents.allowed(level,pos)+" biome="+PactWildEvents.biome(level,pos));
   var notice=new PactWildEvents.Notice(pos,level.m_46467_(),"minecraft:plains");
   var plots=Realm.of(level.m_7654_()).plots();
   var key=Realm.tile(pos.m_7918_(-16,0,16));
   if(plots.m_128441_(key))throw new AssertionError("occupied QA plot");
   var party=java.util.List.of(actor);
   try{
    plots.m_128359_(key,"QA");
    if(PactWildEvents.allowed(level,pos)||!PactWildEvents.start(level,notice,notice.due(),party).isEmpty())
      throw new AssertionError("spawn near new claim");
   }finally{plots.m_128473_(key);}
   if(!PactWildEvents.start(level,notice,notice.due(),java.util.List.of()).isEmpty())throw new AssertionError("empty audience");
   var added=PactWildEvents.start(level,notice,notice.due(),party);
   try{
    if(added.size()!=3||!added.get(0).m_19880_().contains(PactWildEvents.BOSS)||
        added.stream().anyMatch(m->!PactWild.managed(m)||m.getPersistentData().m_128454_(PactWild.EXTRA)!=notice.due()+4800))
      throw new AssertionError("event additions "+added);
    System.out.println("PHASE3 SLOPE CLAIM RECHECK AND THREE EVENT MOBS PASS");
   }finally{for(var m:added)m.m_146870_();}
 }
 // Resolve the optional mod only in the dedicated integration test.
 static void champions(net.minecraft.server.level.ServerLevel level) throws Exception {
   String root="top.theillusivec4.champions.";
   var capability=Class.forName(root+"common.capability.ChampionCapability")
       .getMethod("getCapability",net.minecraft.world.entity.LivingEntity.class);
   var builder=Class.forName(root+"common.util.ChampionBuilder")
       .getMethod("applyGrowth",Class.forName(root+"api.IChampion"),float.class);
   var rank=Class.forName(root+"common.rank.RankManager").getMethod("getRank",int.class).invoke(null,5);
   int growth=(int)rank.getClass().getMethod("getGrowthFactor").invoke(rank);
   var zombie=new net.minecraft.world.entity.monster.Zombie(level);
   var attack=net.minecraft.world.entity.ai.attributes.Attributes.f_22281_;
   var cap=(net.minecraftforge.common.util.LazyOptional<?>)capability.invoke(null,zombie);
   var champion=cap.resolve().orElseThrow();
   double hp=zombie.m_21233_(), damage=zombie.m_21133_(attack);
   builder.invoke(null,champion,(float)growth);
   double finalHp=zombie.m_21233_(), finalDamage=zombie.m_21133_(attack);
   System.out.println("PHASE3 zombie tier=5 growth="+growth+" hp="+hp+"->"+finalHp+" dmg="+damage+"->"+finalDamage);
   if(growth!=16 || hp!=20 || damage!=3 || finalHp!=40 || finalDamage!=4.5)
       throw new AssertionError("Champions datapack values");
   // Force the same rank on each join, disabling random affixes for this comparison.
   var handler=Class.forName(root+"common.ChampionEventsHandler").getConstructor().newInstance();
   var join=handler.getClass().getMethod("onLivingJoinWorld",net.minecraftforge.event.entity.EntityJoinLevelEvent.class);
   for(String label:new String[]{"","ik_foe","ik_chief"}){
     var mob=new net.minecraft.world.entity.monster.Zombie(level);
     mob.getPersistentData().m_128405_("ikWildStars",0);
     mob.getPersistentData().m_128405_("rpgleveling_level",10);
     if(!label.isEmpty())mob.m_19880_().add(label);
     var preset=new net.minecraft.nbt.CompoundTag();
     preset.m_128405_("tier",5);
     var affixes=new net.minecraft.nbt.CompoundTag();
     affixes.m_128405_("count",0);
     preset.m_128365_("affixes",affixes);
     mob.getPersistentData().m_128365_("ChampionsData",preset);
     join.invoke(handler,new net.minecraftforge.event.entity.EntityJoinLevelEvent(mob,level));
     if(mob.m_21233_()!=(label.isEmpty()?finalHp:hp) || mob.m_21133_(attack)!=(label.isEmpty()?finalDamage:damage))
         throw new AssertionError("Champions join "+label+" hp="+mob.m_21233_()+" attack="+mob.m_21133_(attack));
   }
   for(int tier=1;tier<=5;tier++){
     var prize=PactWild.prize(tier);
     if(prize.m_41619_())throw new AssertionError("Missing prize");
     if(tier>=3&&prize.m_41784_().m_128469_("BlockEntityTag").m_128437_("Items",10).size()!=(tier==5?4:tier-2))
       throw new AssertionError("Invalid reward container");
   }
   int[] distribution=new int[6];
   for(int i=0;i<100000;i++)distribution[PactWild.rank(i)]++;
   if(!java.util.Arrays.equals(distribution,new int[]{95000,3000,1250,500,200,50})||
      PactWild.xp(100,100,3,1000,1)!=230||PactWild.median(new int[]{500,1,40},1,10,110)!=10)
       throw new AssertionError("Wild balance");
   for(int n=1;n<=5;n++){
     var weights=new java.util.HashMap<UUID,Double>();
     for(int i=1;i<=n;i++)weights.put(new UUID(0,i),(double)i);
     for(int pool=0;pool<=230;pool++)
       if(PactWild.split(pool,weights).values().stream().mapToInt(x->x).sum()!=pool)
         throw new AssertionError("Duplicated XP");
   }
   var actor=Upgrade222Evolution.probe(level.m_7654_());
   var low=new UUID(0,1);
   var high=new UUID(0,2);
   if(PactWild.reward(6,2.5,10,0,1,1)!=31||PactWild.split(5,java.util.Map.of(low,.001,high,100d)).get(low)!=1)
    throw new AssertionError("wild XP minimum or level");
   var credit=new PactWild.Contributions();
   var third=new UUID(0,3);
   credit.hit(low,10);
   credit.heal(high,low,6);
   credit.heal(third,high,6);
   credit.heal(low,low,6);
   credit.heal(third,low,Double.NaN);
   if(!credit.equals(java.util.Map.of(low,10d,high,3d)))throw new AssertionError("indirect healing");
   credit.hit(high,1);
   credit.heal(third,high,4);
   if(credit.get(third)!=2d||PactWild.xp(1e10,100,5,0,1)!=Integer.MAX_VALUE||
      PactWild.xp(-1,0,0,0,1)!=0)throw new AssertionError("XP limits");
   System.out.println("DIRECT SUPPORT AND XP LIMITS PASS");
   var source=new PactWild.Source(low,"zombie",0,0);
   for(int i=1;i<=26;i++){
    PactWild.repeat(new PactWild.Source(low,"spider",0,0),i);
    if(PactWild.repeat(source,i)!=i)throw new AssertionError("alternating farm");
   }
   if(PactWild.repeat(source,1226)!=1)throw new AssertionError("farm expiry");
   PactWild.farms.clear();
   var victim=new net.minecraft.world.entity.monster.Zombie(level);
   var spawn=level.m_220360_();
   actor.m_7678_(spawn.m_123341_(),300,spawn.m_123343_(),0,0);
   victim.m_7678_(spawn.m_123341_(),300,spawn.m_123343_(),0,0);
   PactWild.prepare(level,victim);
   if(!PactWild.managed(victim)||victim.getPersistentData().m_128451_(PactWild.STAR)!=0)
      throw new AssertionError("Wild spawn safety");
   var data=actor.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();
   double initial=data.getXp();
   int initialLevel=data.getLevel(),mobLevel=victim.getPersistentData().m_128451_("rpgleveling_level");
   int expected=PactMobXp.award(PactWild.xpBoostPool(victim,0,PactWild.reward(
       com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),
       mobLevel,0,PactWild.xpSpecies(victim,0),1)),mobLevel,PactTowerXp.playerLevel(actor),1);
   var kill=new net.minecraftforge.event.entity.living.LivingDeathEvent(victim,actor.m_269291_().m_269075_(actor));
   for(int pass=0;pass<2;pass++){
    com.rpgleveling.event.CommonEvents.onLivingDeath(kill);
    PactWild.death(kill);
   }
   double earned=data.getXp()-initial;
   for(int lv=initialLevel;lv<data.getLevel();lv++)earned+=com.rpgleveling.player.PlayerLevelData.xpForNextLevel(lv);
   if(Math.round(earned)!=expected)
      throw new AssertionError("Wild XP credited incorrectly "+data.getXp());
   System.out.println("PHASE3 WILD XP ONCE 1155 SPLITS AND 100000 RANKS PASS");
   routes();
   eventSite(level,actor);
   System.out.println("PHASE3 CHAMPIONS PASS");
 }


 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   String restartCheck=System.getenv("ISEKAI_TEST_RESTART");
   if("1".equals(System.getenv("ISEKAI_CHAMPIONS_QA"))) champions(server.m_129783_());
   if(restartCheck!=null){
    var test=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.fromString("00000000-0000-4000-8000-000000000021"),"Restart021"));
    var id=Isekai.id(test);
    var room=new Isekai.Room(87,new Stage(java.math.BigInteger.valueOf(1000),false,false),false);
    var run=new PactAscent.Run();PactAscent.runs.put(room,run);room.party.add(id);
    room.phase=room.plan.waves;room.seconds=120;
    var big=new Titan.Life(new Stage(java.math.BigInteger.valueOf(2500),false,false),5);
    var disk64=Realm.child(Pact.world(test),"phase1-qa");
    if(restartCheck.equals("read")){
     if(disk64.m_128441_("bossMax")||disk64.m_128441_("bossHP")||
        PactCheckpoint.resumeHp(disk64,big)!=5500000000L)throw new AssertionError("64-bit retry");
     System.out.println("PHASE1 64 BIT DISK PASS");
     var t=PactCheckpoint.read(test,id,room);
     PactCheckpoint.restore(test,room,run,room.phase-1);
     PactEncounter.restoreTimer(room,t,18);
     if(!run.contributed(id)||PactEncounter.saved(test,room)!=1||t.m_128451_("elapsed")!=90||
        PactFrontier.map(room).due!=0||PactEncounter.stats(room,test).rescues!=2||PactEncounter.stats(room,test).given!=37.5)
      throw new AssertionError("disk checkpoint");
     System.out.println("RESTART021 DISK PASS");
     return;
    }
    big.take(123);
    PactCheckpoint.snapshot(disk64,room,big,1);
    run.hits.add(id);
    var m=PactFrontier.map(room);m.bossPhase=18;m.due=123;
    PactEncounter.stats(room,test).rescues=2;PactEncounter.stats(room,test).given=37.5;
    PactCheckpoint.save(test,id,room,room.phase-1,18);
    room.seconds=213;PactCheckpoint.clock(test,room,true);
    PactAscent.runs.remove(room);
   }
   gift(server);
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"Check222")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){System.out.println("Test chat: "+message.getString());}
    @Override public void m_5661_(net.minecraft.network.chat.Component message,boolean overlay){System.out.println("Test bar: "+message.getString());}
   };
   {
    var root=new net.minecraft.nbt.CompoundTag();
    var a=new PactBloom(root,"a");var b=new PactBloom(root,"b");
    a.advance();
    if(!a.use(p,9,0)||a.use(p,10,0)||a.harvest(0)||a.use(p,11,0))throw new AssertionError("plant lock");
    for(int k=0;k<90;k++)b.advance();
    if(!a.harvest(0)||a.harvest(0)||b.g("m0")!=0)throw new AssertionError("harvest once");
    a.add("m0",20);a.xp(99999);
    if(b.level()!=100||!a.trade(0,5,a.price(0))||a.trade(0,1,a.price(0)+1)||a.trade(0,-5,1))throw new AssertionError("price");
    for(int e=0;e<6;e++){
     Realm.put(a.w,"event",e);Realm.put(a.w,"end",500+e);
     if(e==4){if(a.claim(e,504))throw new AssertionError("fog");a.put("trail",504);}
     if(!a.claim(e,500+e)||a.claim(e,500+e)||a.claim(e,499+e))throw new AssertionError("claim "+e);
    }
    if(!a.use(p,37,0)||!a.use(p,38,0)||a.use(p,38,0))throw new AssertionError("pet");
    for(int k=0;k<180;k++)a.advance();
    int receipt=a.g("trip");
    if(a.use(p,38,0)||!a.use(p,38,receipt)||a.use(p,38,receipt)||a.g("trip")!=0)throw new AssertionError("return");
    var saved=new PactBloom(root.m_6426_(),"a");
    if(saved.g("jade")!=a.g("jade")||saved.level()!=100)throw new AssertionError("persist");
    if(CloudMap.XZ.length<10||VillageHours.DAY.length<10)throw new AssertionError("locations");
    System.out.println("BLOOM003 PASS");
   }
   {
    net.minecraft.server.level.ServerLevel land=null;
    for(var l:server.m_129785_())if(Isekai.dim(l).equals("isekai:maydao"))land=l;
    if(land==null)throw new AssertionError("dimension");
    approach(land);
    var model=new PactVale();
    var root=new net.minecraft.nbt.CompoundTag();
    var b=new PactBloom(root,"a");
    b.xp(3000);b.put("pet1",4);b.put("pet4",3);b.put("gene1",2);b.put("rare",1);
    b.put("runPet0",2);
    if(PactEstate.estate(b,51,1,0))throw new AssertionError("away parent");
    b.put("parent",2);
    if(PactEstate.estate(b,52,4,2)||b.g("rare")!=1)throw new AssertionError("away breeding");
    b.put("runPet0",0);
    if(!PactEstate.estate(b,51,1,0)||PactEstate.estate(b,52,1,2)||!PactEstate.estate(b,52,4,2)||b.g("trait")!=2||PactEstate.estate(b,53,4,180))throw new AssertionError("inherit");
    for(int k=0;k<180;k++)b.advance();
    if(!PactEstate.estate(b,53,4,180)||b.g("baby")==0||b.g("rare")!=0)throw new AssertionError("hatch");
    var marker=PactVale.at(0,15,0);
    land.m_7731_(marker,Island.block("diamond_block"),2);
    if(PactVale.vacant(land,PactVale.section(marker)))throw new AssertionError("overwrite");
    land.m_7731_(marker,Island.block("air"),2);
    Realm.put(b.w,"vale",1);
    for(int step=1;step<=32;step++){
     PactEstate.step(land,b);
     if(PactEstate.status(b)!=step+1){
      int n=step-1;
      if(n<16){
       int x=(n%4-2)*16,z=(n/4-8)*16;
       for(int dx=0;dx<16;dx++)for(int dz=0;dz<16;dz++)for(int y=273;y<=305;y++){
        var cell=new net.minecraft.core.BlockPos(x+dx,y,z+dz);
        var state=land.m_8055_(cell);
        boolean inBorder=land.m_6857_().m_61937_(cell);
        if(!inBorder||!state.m_60795_())throw new AssertionError("preflight "+step+" at "+cell+" state="+state+" inBorder="+inBorder);
       }
      }
      throw new AssertionError("preflight "+step+" status="+PactEstate.status(b));
     }
    }
    int total=0;
    try(var out=new java.io.PrintWriter("vale004.tsv")){
     for(int k=0;k<16;k++){

      for(var entry:model.sections.get(k).entrySet()){
       var q=entry.getKey();var state=land.m_8055_(q);
       if(state.m_60795_())throw new AssertionError("missing "+q);
       out.println(q.m_123341_()+" "+(q.m_123342_()-285)+" "+(q.m_123343_()+96)+" "+state.m_60734_());
       total++;
      }
     }
    }
    if(!Retreat.safe(land,0,286,-86)||total<5000)throw new AssertionError("arrival "+total);
    for(var a:PactEstate.DEST)if(!Retreat.safe(land,a[0],286,a[1]-96))throw new AssertionError("site "+a[0]+","+a[1]);
    b.put("due0",b.time()+90);PactEstate.crops(land,b,0);
    var bed=PactVale.at(-10,1,4);
    if(land.m_8055_(bed)!=Island.block("grass"))throw new AssertionError("seedling");
    b.put("due0",b.time()+10);PactEstate.crops(land,b,0);
    if(land.m_8055_(bed)!=Island.block("fern"))throw new AssertionError("growth");
    b.put("due0",b.time());PactEstate.crops(land,b,0);
    if(land.m_8055_(bed)!=Island.block("poppy"))throw new AssertionError("fruit");
    if(!b.harvest(0))throw new AssertionError("harvest");
    for(int i=0;i<5;i++)PactEstate.crops(land,b,i);
    if(!land.m_8055_(bed).m_60795_())throw new AssertionError("clear");
    var animal=PactEstate.create(land,"fox","test",7,7);
    if(animal==null)throw new AssertionError("pet");
    animal.m_146870_();
    var keys=new java.util.HashSet<String>();PactEstate.animate(land,keys,20);
    if(PactEstate.actors.size()!=10)throw new AssertionError("residents "+PactEstate.actors.size());
    PactEstate.pulse(java.util.List.of(),40);
    if(!PactEstate.actors.isEmpty())throw new AssertionError("cleanup");
    System.out.println("VALE004 PASS "+total);
    {
     var economy=new net.minecraft.nbt.CompoundTag();
     var first=new PactBloom(economy,"one");var second=new PactBloom(economy,"two");
     if(PactHarbor.assign(first)!=1||PactHarbor.assign(first)!=1||PactHarbor.assign(second)!=2)throw new AssertionError("land ownership");
     for(int i=3;i<=6;i++)if(PactHarbor.assign(new PactBloom(economy,"owner"+i))!=i%6)throw new AssertionError("home limit");
     Realm.put(first.w,"lot81",1);Realm.put(first.w,"price81",30);second.put("jade",90);
     if(PactHarbor.buy(second,1,29)||PactHarbor.buy(first,1,30)||!PactHarbor.buy(second,1,30)||PactHarbor.buy(second,1,30)||second.g("jade")!=60||first.shared("sale81")!=30||second.g("batch")!=5)throw new AssertionError("one lot");
     first.put("staff0",1);first.put("staff1",1);first.put("interest",200);first.put("bank",1250);
     first.put("work8",100);PactHarbor.passive(first,50000);PactHarbor.passive(first,50000);
     if(first.g("jade")!=41||first.g("m3")!=8||first.g("m0")!=8)throw new AssertionError("offline double income");
     var worker=new PactBloom(economy,"worker");worker.put("staff0",1);PactHarbor.passive(worker,100);PactHarbor.passive(worker,5500);worker.put("staff1",1);worker.put("clock111",5500);PactHarbor.passive(worker,10900);
     if(worker.g("m0")!=3||worker.g("m3")!=1)throw new AssertionError("partial hours");
     try{PactSafe.save(java.nio.file.Files.createTempDirectory("ledger11"),economy);}catch(Exception bad){throw new AssertionError(bad);}
     var sim012=new PactHarbor(null,new PactBloom(new net.minecraft.nbt.CompoundTag(),"life012"));
     sim012.kitchen();
     if(!sim012.lines.get(4).contains("ẩn"))throw new AssertionError("recipe gate");
     for(int npc=0;npc<10;npc++){
      String key012=PactHarbor.REQUEST[npc];int qty012=PactHarbor.AMOUNT[npc];
      sim012.put("bond"+npc,3);sim012.put(key012,qty012);sim012.put("meal",9);
      sim012.deliver(npc,key012,qty012);sim012.deliver(npc,"meal",2);
      if(sim012.g("tasks11")!=npc+1||sim012.g("meal")!=9)throw new AssertionError("duplicate errand");
     }
     sim012.lines.clear();sim012.actions.clear();sim012.put("m3",6);sim012.town();
     for(int step012=0;step012<7;step012++)sim012.actions.get(0).get();
     if(sim012.w("hall0")!=1||sim012.g("m3")!=0)throw new AssertionError("hall");
     sim012.actions.clear();sim012.put("meal",0);sim012.put("batch",5);sim012.put("m0",3);sim012.kitchen();
     sim012.actions.get(4).get();sim012.actions.get(4).get();
     if(sim012.g("meal")!=8||sim012.g("batch")!=0)throw new AssertionError("feast");
     System.out.println("LIFE011 PASS");
     for(int i=0;i<32;i++){
      if(!PactHarbor.grow(first,0,i,100,true)||PactHarbor.grow(first,0,i,100,true)||PactHarbor.harvest(first,0,101,0)!=-1||PactHarbor.harvest(first,0,600,0)!=5||PactHarbor.harvest(first,0,600,0)!=-1)throw new AssertionError("crop "+i);
      first.put("seed0",0);
     }
     if(PactHarbor.count(first,"crop8",32)!=32||PactHarbor.CROPS.length!=32||PactHarbor.FISH.length!=56)throw new AssertionError("catalog");
     var variants=new java.util.HashSet<Integer>();
     for(int day=0;day<28;day++)for(int hr=0;hr<4;hr++)for(int luck=0;luck<6;luck++)for(int roll=0;roll<7;roll++)variants.add(PactHarbor.catchId(PactHarbor.season(day),hr,false,luck,roll));
     if(variants.size()!=56||PactHarbor.reel(-1)||!PactHarbor.reel(1)||PactHarbor.reel(4))throw new AssertionError("catch");
     int tiles=0;
     for(int port=0;port<12;port++){
      var site=new PactIsles(port);
      for(var e:site.cells.entrySet()){
       if(Island.block(e.getValue()).m_60795_())throw new AssertionError("block "+e);
       if(e.getKey().m_123342_()==285)tiles++;
      }
      if(port==1||port==3||port==7){
       Realm.put(first.w,"port"+port,1);Realm.put(first.w,"building8",port+1);
       for(int k=1;k<=8;k++){
        PactIsles.step(land,first);if(PactIsles.state(first,port)!=k+1)throw new AssertionError("port "+port+" stage "+k);
       }
       if(!Retreat.safe(land,PactIsles.x(port),286,PactIsles.Z+10))throw new AssertionError("pier "+port);
      }
     }
     if(!PactIsles.improve(land,7,0)||!PactIsles.improve(land,7,1)||PactIsles.improve(land,7,0)||!PactIsles.decorate(land,7,1))throw new AssertionError("home upgrades");
     for(int fixture=3;fixture<=6;fixture++)if(!PactIsles.decorate(land,7,fixture)||!PactIsles.decorate(land,7,fixture))throw new AssertionError("furniture "+fixture);
     System.out.println("HARBOR008 PASS "+tiles+" tiles, 3 world builds, 12 plans");
    }
   }
   var sb=server.m_129896_();
   server.m_129892_().m_230957_(server.m_129893_(),"function i2:load");
   {
    p.m_19880_().add("i21");
    for(String key:new String[]{"i2floor","i2coin","i2plus","i2"})sb.m_83471_("Check222",sb.m_83477_(key)).m_83402_(0);
    var floor=sb.m_83471_("Check222",sb.m_83477_("i2floor"));floor.m_83402_(28);
    if(PactFeature.run(p,15).startsWith("Đã"))throw new AssertionError("retired feature");
    sb.m_83471_("Check222",sb.m_83477_("i2")).m_83402_(15);
    server.m_129892_().m_230957_(server.m_129893_().m_81329_(p).m_81324_(),"function i2:request");
    if(floor.m_83400_()!=28||PactStatus.personal(p,"coin")!=0)throw new AssertionError("legacy trigger");
    String denied=PactFeature.run(p,2);
    if(!denied.startsWith("Chưa đủ")||PactStatus.personal(p,"plus")!=0)throw new AssertionError("denied "+denied);
    sb.m_83471_("Check222",sb.m_83477_("i2coin")).m_83402_(6);
    if(!PactFeature.run(p,2).startsWith("Đã")||PactStatus.personal(p,"plus")!=1||PactStatus.personal(p,"coin")!=0)throw new AssertionError("menu cost");
    floor.m_83402_(0);sb.m_83471_("Check222",sb.m_83477_("i2plus")).m_83402_(0);
    p.m_19880_().remove("i21");
    System.out.println("FEATURE007 PASS");
   }
   sb.m_83471_("Check222",sb.m_83477_("i2coin")).m_83402_(337);
   var names=new java.util.HashSet<String>();
   for(int fl=5;fl<=500;fl+=5){
    var st=new Stage(java.math.BigInteger.valueOf(fl),false,false);
    if(!names.add(Rift.title(st).split(" • ")[0]))throw new AssertionError("boss name");
    if(Titan.total(st,1)!=Titan.solo(st))throw new AssertionError("HP "+fl);
   }
   System.out.println("BOSS310 PASS");
   int profileHp=Math.round(p.m_21223_()),profileXp=p.f_36078_;
   Isekai.set(p,"job",2);Isekai.set(p,"floor",10);
   var manaData=io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
   manaData.setMana(100);Pact.set(p,"mana",43);
   String[] playerProfile=PactStatus.summary(p).split("\n",-1);
   if(!playerProfile[0].startsWith("!Hạng E • Pháp sư Lv")||!playerProfile[15].equals("E")||
      !playerProfile[0].contains("HP "+profileHp+"/")||!playerProfile[0].contains("MP 43/")||!playerProfile[0].contains("Mana 100/")||!playerProfile[0].contains("XP "+profileXp+" •"))
    throw new AssertionError("Profile must show active journey profession and canonical rank: "+playerProfile[0]);
   Pact.set(p,"base",4);
   if(!PactStatus.summary(p).startsWith("!Hạng E • Pháp sư Lv"))throw new AssertionError("Pact branch overrides journey job");
   Isekai.set(p,"job",0);Isekai.set(p,"floor",30);
   if(!PactStatus.summary(p).startsWith("!Hạng D • Cung thủ Lv"))throw new AssertionError("Existing Pact job lost");
   Isekai.book(p).save("floor",java.math.BigInteger.valueOf(39));
   if(!PactStatus.summary(p).split("\n",-1)[2].contains("Tầng 39"))throw new AssertionError("Must show actual Journey tower progress");
   manaData.setMana(0);
   if(!PactStatus.summary(p).split("\n",-1)[0].contains("Mana 0/")||!PactStatus.summary(p).split("\n",-1)[0].contains("MP 43/"))throw new AssertionError("Real depleted Mana stays zero without touching profession MP");
   Pact.set(p,"base",0);Isekai.book(p).save("floor",java.math.BigInteger.ZERO);
   if(!PactStatus.summary(p).startsWith("!Hạng F • Tự do Lv"))throw new AssertionError("Missing default");
   System.out.println("PROFILE IDENTITY PASS");
   for(int f=1;f<=1001;f++){
    Stage s=new Stage(java.math.BigInteger.valueOf(f),false,false);
    int tier=f>1000?13:f==1000?17:f>500?8+(f-501)/100:f==500?7:f>400?6:f>300?5:f>200?4:f>100?3:f>50?2:f>25?1:0;
    if(s.waves!=new int[]{3,5,7,10,15,20,25,30,30,32,34,36,38,40,40,40,40,40}[tier])throw new AssertionError(f);
    if(!s.boss)continue;
    Titan.Life life=new Titan.Life(s,2);
    if(life.phases!=3+tier)throw new AssertionError(f);
    for(int phase=1;phase<=life.phases;phase++){
     if(life.phase!=phase||life.hp!=life.ceiling())throw new AssertionError(f);
     PactAscent.skill(life);
     if(life.cast<0||life.cast>9)throw new AssertionError(f);
     life.take(Integer.MAX_VALUE);
     if(phase<life.phases&&life.take(200)!=0)throw new AssertionError("lock");
     life.lock=0;
    }
    if(life.hp!=0)throw new AssertionError("last");
   }
   var room320=new Isekai.Room(90,new Stage(java.math.BigInteger.valueOf(500),false,false),false);
   room320.phase=29;
   room320.party.add(Isekai.id(p));
   PactAscent.runs.computeIfAbsent(room320,k->new PactAscent.Run()).hits.add(Isekai.id(p));
   java.util.List<ServerPlayer> team320=java.util.List.of(p);
   for(int t=3;t>=1;t--){
    if(!PactAscent.camp(server.m_129783_(),room320,team320)||PactAscent.runs.get(room320).rest!=t)
     throw new AssertionError("transition countdown "+t);
   }
   if(PactAscent.restBonus(p,room320)!=0||PactAscent.camp(server.m_129783_(),room320,team320))throw new AssertionError("gift outside tower");
   room320.phase=0;room320.seconds=30;
   PactAscent.camp(server.m_129783_(),room320,team320);
   if(room320.phase!=29||PactAscent.runs.get(room320).rest!=0||
      PactAscent.camp(server.m_129783_(),room320,team320))throw new AssertionError("resume without replaying transition");
   room320.phase=30;
   PactAscent.camp(server.m_129783_(),room320,team320);
   room320.rewarded.add(Isekai.id(p));PactEncounter.commit(p,room320);
   if(PactAscent.saved(p,room320)!=0)throw new AssertionError("win");
   if(PactAscent.budget(p,2)!=2||PactAscent.budget(p,4)!=1||PactAscent.budget(p,1)!=0)throw new AssertionError("leech");
   PactAscent.history.get(p).clear();
   PactAscent.history.get(p).add(new PactAscent.Heal(p.m_9236_().m_46467_()-20,3));
   if(PactAscent.budget(p,5)!=3)throw new AssertionError("window");
   System.out.println("ASCENT320 PASS");
   var tower=Isekai.tower(server);
   var game=(Isekai)net.minecraftforge.fml.ModList.get().getModContainerById("isekai").orElseThrow().getMod();
   class Ally extends ServerPlayer {
    net.minecraft.world.level.GameType mode;
    Ally(int i){super(server,tower,new GameProfile(UUID.randomUUID(),"Ally"+i));}
    @Override public void m_213846_(net.minecraft.network.chat.Component message){}
    @Override public void m_5661_(net.minecraft.network.chat.Component message,boolean overlay){}
    @Override public boolean m_143403_(net.minecraft.world.level.GameType value){mode=value;return true;}
    @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
   }
   {
    class Explorer extends Ally {boolean shift;Explorer(){super(297);}@Override public boolean m_6144_(){return shift;}}
    var explorer=new Explorer();
    Upgrade222Sky.run(tower,explorer,new Ally(298),value->explorer.shift=value,Ally::new);
    Upgrade222Pantheon.run(game,tower,new Ally(296),Ally::new);
    var visitor=new Ally(299);
    if(!PactFeature.run(visitor,920).contains("vào phòng tháp"))throw new AssertionError("tower no room feedback");
    var room=new Isekai.Room(199,new Stage(java.math.BigInteger.valueOf(38),false,false),false);
    var run=new PactAscent.Run();
    room.party.add(Isekai.id(visitor));room.phase=0;PactAscent.runs.put(room,run);
    if(!PactFeature.run(visitor,920).startsWith("T38 • Đợt")||!run.votes.isEmpty())throw new AssertionError("tower read-only checkpoint");
    if(!PactFeature.run(visitor,917).contains("1/1 phiếu")||run.votes.size()!=1)throw new AssertionError("tower vote");
    if(!PactFeature.run(visitor,917).contains("0/1 phiếu")||!run.votes.isEmpty())throw new AssertionError("tower vote undo");
    PactAscent.runs.remove(room);
    int oldWeekly=Pact.n(visitor,"weekly34");
    if(PactFeature.run(visitor,919).isBlank()||Pact.n(visitor,"weekly34")!=oldWeekly)throw new AssertionError("tower weekly read-only");
    if(!PactFeature.run(visitor,933).contains("nhận phiếu"))throw new AssertionError("tower merchant no ticket");
    Pact.set(visitor,"trader010",1);
    if(!PactFeature.run(visitor,933).contains("Ngọc")||Pact.n(visitor,"trader010")!=0)throw new AssertionError("tower merchant charge once");
    if(!PactFeature.run(visitor,933).contains("nhận phiếu"))throw new AssertionError("tower merchant duplicate charge");
    System.out.println("TOWER MENU FORGE PASS");
   }
   var restPlayer=new Ally(39);
   var restRoom=new Isekai.Room(91,new Stage(java.math.BigInteger.valueOf(6),false,false),false);
   restRoom.party.add(Isekai.id(restPlayer));
   restRoom.spire.runs.put(Isekai.id(restPlayer),new Atlas.Run(0));
   restRoom.phase=1;
   Isekai.set(restPlayer,"inside",1);
   restPlayer.m_21153_(restPlayer.m_21233_());
   var restRun=PactAscent.runs.computeIfAbsent(restRoom,k->new PactAscent.Run());
   restRun.rest=8;
   restRun.blessing.begin(1);
   if(PactAscent.grantRest(restRoom,restRun,restPlayer,n->0)!=PactRest.STRONG||
      PactAscent.grantRest(restRoom,restRun,restPlayer,n->n-1)!=0||
      PactAscent.restBonus(restPlayer,restRoom)!=PactRest.STRONG||
      PactAscent.restBonus(restPlayer,room320)!=0)throw new AssertionError("rest scope");
   if(PactRest.outgoing(PactAscent.restBonus(restPlayer,restRoom),10)!=13||
      PactRest.incoming(PactRest.GUARD,10)!=8)throw new AssertionError("rest damage");
   Isekai.set(restPlayer,"inside",0);
   if(PactAscent.restBonus(restPlayer,restRoom)!=0)throw new AssertionError("left tower");
   PactAscent.forgetRest(restPlayer);
   Isekai.set(restPlayer,"inside",1);
   if(PactAscent.restBonus(restPlayer,restRoom)!=0||
      PactAscent.grantRest(restRoom,restRun,restPlayer,n->0)!=0)throw new AssertionError("reenter");
   restRoom.phase=2;
   restRun.blessing.begin(2);
   if(PactAscent.grantRest(restRoom,restRun,restPlayer,n->n-1)!=PactRest.GUARD||
      PactAscent.restBonus(restPlayer,restRoom)!=PactRest.GUARD)throw new AssertionError("replace rest bonus");
   System.out.println("REST FLOOR PASS");
   var fallen=new Ally(1);
   var ally=new Ally(2);
   var watcher=new Ally(3);
   var room321=new Isekai.Room(87,new Stage(java.math.BigInteger.valueOf(5),false,false),false);
   room321.phase=room321.plan.waves;
   room321.expected=1;
   room321.solo=true;
   if(PactRescue.enabled(room321))throw new AssertionError("solo");
   room321.solo=false;
   game.rooms.put(room321.id,room321);
   var members=new java.util.ArrayList<ServerPlayer>(java.util.List.of(fallen,ally,watcher));
   for(var member:members){
    room321.party.add(Isekai.id(member));
    room321.spire.runs.put(Isekai.id(member),new Atlas.Run(0));
   }
   Isekai.set(fallen,"inside",1);
   var blow=new net.minecraftforge.event.entity.living.LivingDamageEvent(fallen,fallen.m_269291_().m_269333_(ally),10000);
   game.hurt(blow);
   if(!blow.isCanceled()||!PactRescue.fallen(fallen)||fallen.mode!=net.minecraft.world.level.GameType.SPECTATOR)throw new AssertionError("down");
   var rescue=PactRescue.down.get(Isekai.id(fallen));
   for(int k=0;k<59;k++)if(rescue.advance(Isekai.id(ally)))throw new AssertionError("too soon");
   rescue.advance(null);
   for(int k=0;k<60;k++)if(rescue.advance(Isekai.id(ally))!=(k==59))throw new AssertionError("hold");
   PactRescue.release(fallen);
   if(fallen.mode!=net.minecraft.world.level.GameType.ADVENTURE||Math.abs(fallen.m_21223_()-fallen.m_21233_()*.35f)>.01)throw new AssertionError("revive");
   game.hurt(new net.minecraftforge.event.entity.living.LivingDamageEvent(fallen,fallen.m_269291_().m_269333_(ally),10000));
   rescue=PactRescue.down.get(Isekai.id(fallen));
   for(int k=0;k<1200;k++)rescue.advance(null);
   if(rescue.left!=0||rescue.advance(Isekai.id(ally)))throw new AssertionError("timeout");
   var active=new java.util.ArrayList<>(members);
   PactRescue.step(tower,room321,active,game);
   if(active.contains(fallen)||!room321.party.contains(Isekai.id(fallen)))throw new AssertionError("watch");
   var state=PactAscent.runs.get(room321);
   state.hits.add(Isekai.id(fallen));state.hits.add(Isekai.id(ally));
   room321.dead=1;
   PactRescue.step(tower,room321,members,game);
   if(!members.equals(java.util.List.of(fallen,ally))||PactRescue.fallen(fallen))throw new AssertionError("finishers");
   room321.dead=0;
   for(var member:members){
    Isekai.set(member,"inside",0);
    PactRescue.down.put(Isekai.id(member),new PactRescue.Down(room321,member));
    Pact.set(member,"round320",2);Pact.d(member).m_128359_("floor320",PactAscent.key(room321));
   }
   if(!PactRescue.step(tower,room321,members,game)||game.rooms.containsKey(room321.id)||!PactRescue.down.isEmpty()||PactAscent.saved(fallen,room321)!=2)throw new AssertionError("wipe");
   System.out.println("RESCUE321 PASS");
   var pair=java.util.List.<ServerPlayer>of(new Ally(4),new Ally(5));
   var testRoom=new Isekai.Room(86,new Stage(java.math.BigInteger.valueOf(105),false,false),false);
   testRoom.phase=testRoom.plan.waves;testRoom.expected=1;
   testRoom.chief=new Ally(6);
   game.rooms.put(testRoom.id,testRoom);
   var trial=PactAscent.runs.computeIfAbsent(testRoom,k->new PactAscent.Run());
   for(var member:pair){
    Isekai.set(member,"inside",1);testRoom.party.add(Isekai.id(member));trial.hits.add(Isekai.id(member));
   }
   var alpha330=pair.get(0);var beta330=pair.get(1);var uid=Isekai.id(alpha330);
   var testLife=new Titan.Life(testRoom.plan,2);Titan.alive.put(testRoom.chief,testLife);
   var cooldown=new PactRescue.Down(testRoom,alpha330);cooldown.cool=400;
   for(int k=0;k<400;k++)if(cooldown.advance(Isekai.id(beta330))||cooldown.held>0)throw new AssertionError("cooldown");
   PactRescue.down.put(uid,cooldown);
   PactReturn.logout(testRoom,uid,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(alpha330));
   PactReturn.drop(testRoom,uid);
   if(!testRoom.party.contains(uid)||!PactReturn.waiting(testRoom,uid))throw new AssertionError("seat");
   testLife.phase=3;PactEncounter.track(testRoom,java.util.List.of(beta330));
   game.retreat.add(uid);
   if(!PactReturn.resume(game,alpha330)||game.retreat.contains(uid)||PactRescue.down.get(uid)!=cooldown||PactReturn.resume(game,alpha330))throw new AssertionError("resume");
   PactEncounter.track(testRoom,pair);
   for(var m:pair)if(PactEncounter.saved(m,testRoom)!=1||testLife.phase!=3)throw new AssertionError("live phase vs new round");
   var resumed=new Titan.Life(testRoom.plan,2);
   PactEncounter.apply(resumed,Math.min(PactEncounter.saved(alpha330,testRoom),PactEncounter.saved(beta330,testRoom)),testRoom);
   if(resumed.phase!=1||resumed.hp!=resumed.max)throw new AssertionError("fresh boss full health");
   PactEncounter.finish(testRoom,pair,true);PactEncounter.finish(testRoom,pair,true);
   for(var m:pair){testRoom.rewarded.add(Isekai.id(m));PactEncounter.commit(m,testRoom);PactEncounter.commit(m,testRoom);}
   for(var m:pair)if(Pact.n(m,"trophy33_2")!=1||PactEncounter.saved(m,testRoom)!=1)throw new AssertionError("double");
   PactRescue.down.remove(uid);Titan.alive.remove(testRoom.chief);PactAscent.runs.remove(testRoom);game.rooms.remove(testRoom.id);
   var expiry=new Isekai.Room(85,testRoom.plan,false);
   expiry.party.add(uid);
   PactReturn.away.put(uid,new PactReturn.Seat(expiry,PactReturn.now()+300_000_000_000L,null,10));
   if(!PactReturn.active(java.util.List.of(expiry)).isEmpty())throw new AssertionError("pause");
   PactReturn.away.put(uid,new PactReturn.Seat(expiry,PactReturn.now()-1,null,10));
   if(PactReturn.active(java.util.List.of(expiry)).isEmpty()||!expiry.party.isEmpty())throw new AssertionError("expiry");
   System.out.println("RETURN330 PASS");
   {
    var x=new Ally(7);var y=new Ally(8);
    var rr=new Isekai.Room(82,new Stage(java.math.BigInteger.valueOf(105),false,false),false);
    rr.phase=rr.plan.waves;rr.expected=1;rr.dead=0;
    rr.seconds=Titan.limit(rr)-5;
    var st=new PactAscent.Run();st.prior=50;
    var xid=Isekai.id(x);var yid=Isekai.id(y);
    rr.party.add(xid);rr.party.add(yid);st.hits.addAll(rr.party);PactAscent.runs.put(rr,st);
    Pact.set(x,"round320",rr.phase-1);Pact.d(x).m_128359_("floor320",PactAscent.key(rr));
    Pact.set(x,"phase330",3);Pact.d(x).m_128359_("boss330",PactAscent.key(rr));
    PactCheckpoint.migrate(x,rr);
    if(PactEncounter.saved(x,rr)!=1||PactAscent.saved(x,rr)!=rr.phase-1)throw new AssertionError("legacy");
    rr.solo=true;
    if(PactEncounter.saved(x,rr)!=1||PactAscent.saved(x,rr)!=0)throw new AssertionError("solo");
    rr.solo=false;
    var old=new Isekai.Room(83,new Stage(java.math.BigInteger.valueOf(55),false,false),false);
    old.phase=2;PactAscent.runs.put(old,new PactAscent.Run());PactAscent.save(x,old);
    if(PactAscent.saved(x,old)!=2||PactEncounter.saved(x,rr)!=1)throw new AssertionError("floor");
    rr.chief=new Ally(9);
    var boss=new Titan.Life(rr.plan,2);boss.phase=5;Titan.alive.put(rr.chief,boss);
    var team=new java.util.ArrayList<ServerPlayer>();team.add(x);
    Isekai.set(y,"inside",1);
    Isekai.book(y).save("floor",java.math.BigInteger.valueOf(104));
    PactReturn.logout(rr,yid,new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(y));
    PactEncounter.track(rr,team);
    if(PactEncounter.saved(y,rr)!=1||!PactReturn.fighter(rr,yid))throw new AssertionError("offline phase");
    rr.dead=1;
    if(PactRescue.step(tower,rr,team,game)||rr.seconds!=Titan.limit(rr)-5||PactAscent.elapsed(rr)!=Titan.limit(rr)+45||
       PactEncounter.saved(x,rr)!=1||PactAwake.mask(x)!=0)throw new AssertionError("premature win");
    Pact.world(x).m_128359_("g"+yid,"audit113");
    rr.rewarded.add(xid);PactEncounter.commit(x,rr);PactEncounter.commit(x,rr);
    var book342=Isekai.book(y);
    y.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
     @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
    },y);
    var level342=y.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(AssertionError::new);
    int oldLevel342=level342.getLevel();double oldXp342=level342.getXp();
    book342.save("floor",java.math.BigInteger.valueOf(104));
    var before342=book342.coin();
    PactCheckpoint.claim(y);
    var after342=book342.coin();
    int newLevel342=level342.getLevel();double newXp342=level342.getXp();
    if(newLevel342==oldLevel342&&newXp342==oldXp342)throw new AssertionError("missing XP");
    if(!book342.depth().equals(rr.plan.depth)||after342.compareTo(before342)<=0)throw new AssertionError("offline progress");
    PactCheckpoint.claim(y);
    PactCheckpoint.mail(x,yid,rr,st.ticket);
    PactCheckpoint.claim(y);
    if(!book342.coin().equals(after342)||!book342.depth().equals(rr.plan.depth))throw new AssertionError("duplicate credit");
    if(newLevel342!=level342.getLevel()||newXp342!=level342.getXp())throw new AssertionError("duplicate XP");
    if(Pact.group(y,true).m_128451_("stars010")!=1)throw new AssertionError("offline guild");
    Pact.world(y).m_128473_("g"+yid);
    if(PactFrontier.award(y,new Stage(java.math.BigInteger.valueOf(5),false,false),false,2))throw new AssertionError("lower floor");
    if(Pact.n(y,"shards010")!=1)throw new AssertionError("offline shard");
    if(PactReturn.eligible(rr,xid))throw new AssertionError("online mail");
    PactReturn.away.put(yid,new PactReturn.Seat(rr,PactReturn.now()-1,null,1));
    if(PactReturn.eligible(rr,yid))throw new AssertionError("expired mail");
    System.out.println("MAIL342 PASS");
    if(Pact.n(x,"trophy33_2")!=1||Pact.n(y,"trophy33_2")!=1||PactAscent.saved(y,rr)!=0||PactAscent.saved(x,old)!=2)throw new AssertionError("mail");
    var yd=new PactRescue.Down(rr,y);yd.cool=400;
    var seat=new PactReturn.Seat(rr,PactReturn.now()+260_000_000_000L,yd,1);
    seat.age();seat.age();
    if(yd.left!=1000||yd.cool!=0)throw new AssertionError("grace");
    yd.offline=0;new PactReturn.Seat(rr,PactReturn.now()+290_000_000_000L,yd,1).age();if(yd.left!=800)throw new AssertionError("repeated grace");
    yd.left=0;PactReturn.away.put(yid,seat);
    if(PactReturn.fighter(rr,yid))throw new AssertionError("observer");
    rr.seconds=Titan.limit(rr)+1;
    var late=new PactAscent.Run();late.hits.add(xid);PactAscent.runs.put(rr,late);
    if(PactRescue.step(tower,rr,team,game)||late.victory)throw new AssertionError("timeout");
    rr.seconds=60;rr.dead=0;
    PactRescue.down.put(xid,new PactRescue.Down(rr,x));game.rooms.put(rr.id,rr);
    if(!PactRescue.step(tower,rr,team,game)||game.rooms.containsKey(rr.id))throw new AssertionError("frozen wipe");
    PactReturn.away.remove(yid);Titan.alive.remove(rr.chief);PactAscent.runs.remove(old);
    if(PactEncounter.checkpoint(3,3)!=2||PactEncounter.checkpoint(4,4)!=3||PactEncounter.checkpoint(9,9)!=7||PactEncounter.checkpoint(10,10)!=9)throw new AssertionError("anchor");
    var fast=new PactRescue.Down(rr,y);fast.need=40;
    for(int i=1;i<=40;i++)if(fast.advance(xid)!=(i==40))throw new AssertionError("support");
    var practice=new Isekai.Room(81,rr.plan,true);practice.seconds=180;
    var run=new PactAscent.Run();run.hits.add(xid);
    Pact.set(x,"weekly34",1);PactChallenge.start(practice,java.util.List.of(x),run);
    PactChallenge.win(x,practice,run);PactChallenge.win(x,practice,run);
    if(run.week==0||Pact.n(x,PactAwake.key(run.week%3+1,2))!=1)throw new AssertionError("week");
    System.out.println("CHECKPOINT340 PASS");
    var prev=java.math.BigInteger.valueOf(712);
    book342.save("floor",prev);book342.save("best",prev);
    Pact.d(y).m_128359_("frontierBest","712");
    Pact.d(y).m_128473_("skyEpoch");
    PactFrontier.migrate(y);
    if(!book342.next().equals(java.math.BigInteger.valueOf(501))||!Pact.d(y).m_128461_("legacy/best").equals("712"))throw new AssertionError("sky migration "+book342.next()+" "+Pact.d(y).m_128461_("legacy/best"));
    var first=new Stage(java.math.BigInteger.valueOf(501),false,false);
    book342.advance(first.depth);PactFrontier.migrate(y);
    if(!book342.best().equals(first.depth)||!PactFrontier.award(y,first,true,0)||PactFrontier.award(y,first,false,0)||Pact.n(y,"shards010")!=4)throw new AssertionError("sky repeat");
    PactHeritage.compensate(y);PactHeritage.compensate(y);
    if(Pact.n(y,"shards010")!=29)throw new AssertionError("one-time compensation");
    var legacy=PactHeritage.stage(prev,yid);
    if(legacy.waves!=30||PactAscent.phases(legacy)!=10||!PactHeritage.admission(legacy,y).equals(java.math.BigInteger.valueOf(5))||!PactHeritage.admission(legacy,x).equals(prev))throw new AssertionError("heritage isolation");
    var skyRoom=new Isekai.Room(71,first,false);
    skyRoom.party.add(yid);
    var skyRun=new PactAscent.Run();PactAscent.runs.put(skyRoom,skyRun);
    skyRun.hits.add(yid);skyRun.blessing.begin(5);skyRun.blessing.active.put(yid,3);
    PactCheckpoint.save(y,yid,skyRoom,5,1);
    var recovered=new PactAscent.Run();PactAscent.runs.put(skyRoom,recovered);
    recovered.blessing.begin(5);PactCheckpoint.restore(y,skyRoom,recovered,5);
    if(!recovered.contributed(yid)||recovered.blessing.current(yid)!=3)throw new AssertionError("checkpoint restore");
    skyRoom.solo=true;
    if(PactAscent.saved(y,skyRoom)!=0)throw new AssertionError("solo isolation");
    skyRoom.solo=false;
    PactCheckpoint.write(y,yid,skyRoom).m_128405_("minute",PactCheckpoint.minute()-4320);
    if(PactAscent.saved(y,skyRoom)!=0||Pact.n(y,"shards010")!=29)throw new AssertionError("checkpoint expiration");
    PactAscent.runs.remove(skyRoom);
    for(int floor:new int[]{499,500,501,768,1100}){
     var val=java.math.BigInteger.valueOf(floor);
     book342.save("floor",val);book342.save("best",val);
     Pact.d(y).m_128473_("skyEpoch");Pact.d(y).m_128473_("legacy/paid");
     Pact.d(y).m_128359_("frontierBest",val.toString());
     PactFrontier.migrate(y);PactFrontier.migrate(y);
     if(!PactHeritage.old(y).equals(val)||book342.next().intValue()!=Math.min(floor,500)+1)throw new AssertionError("boundary "+floor);
    }
    Pact.d(y).m_128405_("skyEpoch",1);
    Pact.d(y).m_128359_("frontierBest","1075");
    Pact.d(y).m_128359_("skySoloBest","1075");
    PactFrontier.migrate(y);
    if(!"1075".equals(Pact.d(y).m_128461_("endless/paid"))||!"1000".equals(Pact.d(y).m_128461_("skySoloBest")))throw new AssertionError("ledger split");
    System.out.println("SKY MIGRATION PASS");
    Upgrade222Nebula.run(server);
   }
   var testItem=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond_sword")));
   for(int i=0;i<20;i++)if(!PactAwake.upgrade(testItem,true,0))throw new AssertionError("upgrade");
   if(PactAwake.upgrade(testItem,false,0)||PactAwake.tier(testItem)!=20)throw new AssertionError("cap");
   PactAwake.put(testItem,"L",17);
   if(PactAwake.upgrade(testItem,true,99)||PactAwake.tier(testItem)!=17||PactAwake.value(testItem,"F")!=1)throw new AssertionError("insurance");
   if(PactAwake.upgrade(testItem,false,99)||PactAwake.tier(testItem)!=16||PactAwake.value(testItem,"F")!=2)throw new AssertionError("pity");
   if(!PactAwake.pages(alpha330).contains("Tinh Chủ"))throw new AssertionError("pages");
   var sword=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond_sword")));
   p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,sword);
   if(!PactAwake.gear(sword))throw new AssertionError("sword");
   Pact.set(p,PactAwake.key(1,1),3);PactAwake.put(sword,"O",1);
   if(PactAwake.act(p,7,1)!=1||PactAwake.act(p,5,1)!=1||PactAwake.value(sword,"Q")!=2||PactAwake.act(p,6,0)!=1||Pact.n(p,PactAwake.key(1,2))!=1)throw new AssertionError("socket");
   PactStatus.watch(p,36);
   if(!PactStatus.summary(p).split("\n",-1)[21].contains("BH"))throw new AssertionError("offer");
   if(PactKit.compare(p).split("[|]").length!=3)throw new AssertionError("kit");
   var inv=p.m_150109_();
   var boots=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:diamond_boots")));
   inv.m_6836_(36,boots);PactKit.save(p,1);PactKit.save(p,2);
   inv.m_6836_(36,net.minecraft.world.item.ItemStack.f_41583_);inv.m_6836_(22,boots);
   Dawn.put(boots,"Lock",1);PactKit.sort(p);
   if(PactKit.locate(p,1,36)!=22||PactKit.locate(p,2,36)!=22||!PactKit.compare(p).startsWith("1/4"))throw new AssertionError("gear");
   Pact.gear6(p,1,false);
   if(inv.m_8020_(36)!=boots||!inv.m_8020_(22).m_41619_())throw new AssertionError("swap");
   inv.m_6836_(36,net.minecraft.world.item.ItemStack.f_41583_);inv.m_6836_(22,boots);PactKit.save(p,1);
   if(PactKit.locate(p,1,36)!=-1||PactKit.locate(p,2,36)!=22)throw new AssertionError("empty slot");
   int token=PactAwake.token(p);PactKit.hands(p,1,true);
   if(token==PactAwake.token(p))throw new AssertionError("stale quote");
   System.out.println("AWAKE330 PASS");
   for(int groupSize=1;groupSize<=5;groupSize++){
    var model=new Titan.Life(testRoom.plan,groupSize);
    int time=0,falls=0,hp=100;
    while(model.hp>0&&time<5000){
     time++;
     if(model.lock>0){model.lock--;continue;}
     model.take(Math.max(1,model.base/90)*groupSize);
     if(time%6==0&&(hp-=Math.round(12*PactAwake.incoming(groupSize)))<=0){hp=100;falls++;}
    }
    if(model.hp>0)throw new AssertionError("boss");
    System.out.println("BALANCE330 n="+groupSize+" hp="+model.max+" seconds="+time+" downs="+falls);
   }
   var source330=java.nio.file.Path.of("trial222").toAbsolutePath();
   if(java.nio.file.Files.exists(source330.resolve("level.dat"))){
    var folder=java.nio.file.Files.createTempDirectory("snapshot").resolve("check330");
    java.nio.file.Files.createDirectories(folder);
    java.nio.file.Files.copy(source330.resolve("level.dat"),folder.resolve("level.dat"));
    for(int k=0;k<6;k++){Thread.sleep(5);if(!Keeper.save(folder))throw new AssertionError("backup");}
    try(var snapshots=java.nio.file.Files.list(java.nio.file.Path.of("Backups/Live/check330"))){
     if(snapshots.count()!=5)throw new AssertionError("retention");
    }
    if(!Keeper.save(source330))throw new AssertionError("world zip");
    System.out.println("BACKUP330 PASS");
   }
   String data=PactStatus.summary(p);
   if(!data.contains("337 Tinh sa"))throw new AssertionError(data);
   for(int i=1;i<=17;i++)Pact.panel(p,i,true);
   if(PactIndex.valid("rut kho",0)||PactIndex.raid(99,9))throw new AssertionError("range");
   if(PactMarket.valid(1,10,2,5,60)||PactMarket.valid(1,10,1,10,60)||PactMarket.valid(1,10,1,5,0)||!PactMarket.valid(1,10,1,5,10))throw new AssertionError("price");
   for(int type=0;type<2;type++){
    for(int roll=0;roll<100;roll++)if(Luck.draw(type,999,roll)!=Luck.pick(Luck.weights[type],roll))throw new AssertionError("guarantee");
    var bag=new net.minecraft.nbt.CompoundTag();
    if(Luck.spin(bag,type,0)!=-1)throw new AssertionError("empty");
    Shop14.add(bag,Luck.key[type],1);
    if(Luck.spin(bag,type,0)!=0||Luck.spin(bag,type,0)!=-1||Realm.get(bag,"total")!=1)throw new AssertionError("ticket");
   }
   for(var odds:Luck.crates)if(java.util.Arrays.stream(odds).sum()!=100)throw new AssertionError("crate");
   PactStatus.watch(p,29);
   if(!PactStatus.summary(p).contains("Vé thường"))throw new AssertionError("wallet");
   PactStatus.watch(p,16);
   PactStatus.summary(p);
   System.out.println("LUCK300 PASS");
   var level=Isekai.tower(server);
   {
    var b=new net.minecraft.nbt.CompoundTag();
    for(int i=1;i<=15;i++)PactFrontier.record(b,new PactFrontier.Score("p"+i,"P"+i,java.math.BigInteger.valueOf(i)));
    PactFrontier.record(b,new PactFrontier.Score("p15","P15",java.math.BigInteger.ONE));
    if(PactFrontier.top(b).size()!=10||PactFrontier.top(b).get(0).depth().intValue()!=15||
      PactFrontier.board(true).equals(PactFrontier.board(false)))throw new AssertionError("ranking");
    for(int i:new int[]{500,501,999,1000,1001,2500,2501,2510,2511,2521,2531}){
     var st=new Stage(java.math.BigInteger.valueOf(i),false,false);
     if(PactFrontier.cycle(st)!=(i<=2500?-1:(i-2501)/10%3))throw new AssertionError("infinite threshold");
    }
    if(PactSaga.next(1,6,true,2)!=2||PactSaga.next(2,7,true,2)!=1||PactSaga.next(1,40,true,1)!=1||
       PactSaga.next(2,42,true,3)!=3||PactSaga.next(2,5,false,3)!=1)throw new AssertionError("combos");
    if(PactFrontier.event(11)!=1||PactFrontier.event(12)!=2||PactFrontier.event(26)!=3||PactFrontier.event(38)!=0)throw new AssertionError("rooms");
    var frontierRoom=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(501),false,true),false);
    new ArenaCache().prepare(level,frontierRoom);
    var roll=PactFrontier.map(frontierRoom);
    if(!roll.built||PactFrontier.map(frontierRoom)!=roll||PactFrontier.danger(frontierRoom.plan)!=3)throw new AssertionError("map");
    if(roll.kind>0&&Isekai.at(level,frontierRoom,"execute if block ~"+roll.x+" 79 ~"+roll.z+" "+PactFrontier.SIGNS[roll.kind])==0)throw new AssertionError("room marker");
    if(!"khue tinh33 42 12345".equals(PactIndex.resolve("khue tinh33 42 #","12345")))throw new AssertionError("offer input");
    PactSaga.progress(p,30);
    PactSaga.progress(p,1);
    if(Pact.n(p,"shards010")!=18||Pact.n(p,"chapter010")!=3||Pact.n(p,"aura010")!=1)throw new AssertionError("season repeat");
    if(PactSaga.cost(p,19)!=0||PactSaga.cost(p,18)!=1||Pact.n(p,"shards010")!=0)throw new AssertionError("wallet");
    System.out.println("FRONTIER010 PASS");
    var repeat012=new PactFrontier.MapRoll(frontierRoom);
    if(roll.kind!=repeat012.kind||roll.biome!=repeat012.biome||roll.x!=repeat012.x||roll.z!=repeat012.z)throw new AssertionError("room reroll");
    frontierRoom.seconds=10;
    PactFrontier.step(level,frontierRoom,java.util.List.of(p,alpha330));
    if(roll.size!=0)throw new AssertionError("premature party");
    frontierRoom.seconds=30;
    PactFrontier.step(level,frontierRoom,java.util.List.of(p));
    if(roll.size!=1)throw new AssertionError("solo start");
    var main012=p.m_21205_();
    var off012=p.m_21206_();
    int job012=Pact.n(p,"job");
    var bow012=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:bow")));
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,bow012);
    var zombie012=new net.minecraft.world.entity.monster.Zombie(level);
    var hit012=new net.minecraftforge.event.entity.living.LivingHurtEvent(zombie012,p.m_269291_().m_269075_(p),10);
    if(PactSaga.weapon(p,hit012)!=null)throw new AssertionError("bow melee");
    var arrow012=new net.minecraft.world.entity.projectile.Arrow(level,p);
    PactSaga.launched(new net.minecraftforge.event.entity.EntityJoinLevelEvent(arrow012,level));
    if(PactSaga.shots.containsKey(arrow012))throw new AssertionError("unrelated arrow misattributed");
    PactSaga.markNativeArrow(arrow012,p,bow012);
    var shot012=new net.minecraftforge.event.entity.living.LivingHurtEvent(zombie012,p.m_269291_().m_269418_(arrow012,p),10);
    int quote012=PactAwake.token(p);
    Pact.set(p,"job",1);
    var armor012=boots.m_41777_();
    armor012.m_41784_().m_128405_("set6",1);
    int base012=PactSaga.setCount(p);
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,armor012);
    p.m_21008_(net.minecraft.world.InteractionHand.OFF_HAND,armor012.m_41777_());
    if(PactSaga.setCount(p)>base012||PactAwake.act(p,34,quote012)!=0)throw new AssertionError("held armor or stale quote");
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,sword);
    if(PactSaga.weapon(p,shot012)==null||PactSaga.weapon(p,shot012).m_41720_()!=bow012.m_41720_())throw new AssertionError("arrow snapshot");
    if(PactSaga.weapon(p,hit012)!=sword)throw new AssertionError("sword detection");
    p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,main012);
    p.m_21008_(net.minecraft.world.InteractionHand.OFF_HAND,off012);
    Pact.set(p,"job",job012);
    PactSaga.offers.put(p,10000);PactSaga.serial=99999;
    if(PactSaga.allocate()!=10001)throw new AssertionError("market collision");
    PactSaga.offers.remove(p);
    var old113=PactSaga.weapon(p,shot012);
    PactSaga.shots.remove(arrow012);
    PactSaga.launched(new net.minecraftforge.event.entity.EntityJoinLevelEvent(arrow012,level,true));
    var new113=PactSaga.weapon(p,shot012);
    if(new113==null||!net.minecraft.world.item.ItemStack.m_41728_(old113,new113))throw new AssertionError("reloaded shot");
    var garden113=new PactBloom(new net.minecraft.nbt.CompoundTag(),"stale");
    var farm113=new PactHarbor(p,garden113);
    farm113.clock=PactHarbor.now();garden113.put("jade",10);garden113.put("sprinkler",1);
    PactHarbor.grow(garden113,0,7,farm113.clock-481,true);
    farm113.farm();PactHarbor.harvest(garden113,0,farm113.clock,900);
    farm113.actions.get(3).get();
    if(garden113.g("jade")!=10||garden113.g("fert0")!=0)throw new AssertionError("stale crop");
    System.out.println("STABILITY113 PASS");
    System.out.println("BALANCE012 PASS");
   }
   var cache=new ArenaCache();
   for(int floor:new int[]{5,15,55,105,500,525}){
    var stage=new Stage(java.math.BigInteger.valueOf(floor),false,false);
    var room=new Isekai.Room(7,stage,true);
    if(!cache.prepare(level,room))throw new AssertionError("build "+floor);
    String wall=PactSummit.walls[PactSummit.theme(stage)];
    if(Isekai.at(level,room,"execute if block ~15 80 ~ "+wall)==0||
       Isekai.at(level,room,"execute if block ~14 80 ~ air")==0||
       Isekai.at(level,room,"execute if block ~14 79 ~ air")!=0)throw new AssertionError("ring "+floor);
    if(!cache.prepare(level,room))throw new AssertionError("repeat");
    System.out.println("SUMMIT300 "+floor+" "+Rift.title(stage)+" "+wall);
   }
   System.out.println("CACHE300 "+cache.hits);
   if(cache.hits<1)throw new AssertionError("cache");
   if(Boolean.getBoolean("testAuction230")){
    var board=server.m_129896_();
    board.m_83471_("#world",board.m_83477_("i2auction")).m_83402_(60);
    board.m_83471_("#world",board.m_83477_("i2lot")).m_83402_(123);
    board.m_83471_("#world",board.m_83477_("i2bid")).m_83402_(0);
    board.m_83471_("Check222",board.m_83477_("i2held")).m_83402_(0);
    if(PactMarket.bid(p,123,5)!=1||PactStatus.personal(p,"coin")!=332)throw new AssertionError("hold");
    if(PactMarket.bid(p,123,5)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("duplicate");
    if(PactMarket.bid(p,122,10)!=0||PactStatus.personal(p,"coin")!=332)throw new AssertionError("lot");
    if(PactMarket.bid(p,123,10)!=1||PactStatus.personal(p,"coin")!=327)throw new AssertionError("increment");
    System.out.println("AUCTION230 PASS");
   }
   // Two disconnected scoreboard accounts can bid before the same server
   // tick settles escrow. Real settlement must refund the outbid account and
   // issue exactly one winning mail without touching unrelated ownership.
   {
    var board=server.m_129896_();
    var a=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"AuditBidA")){@Override public void m_213846_(net.minecraft.network.chat.Component c){}};
    var b=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"AuditBidB")){@Override public void m_213846_(net.minecraft.network.chat.Component c){}};
    String[] keys={"auction","lot","bid","close"};int[] prior=new int[keys.length];for(int i=0;i<keys.length;i++)prior[i]=board.m_83471_("#world",board.m_83477_("i2"+keys[i])).m_83400_();
    java.util.function.BiConsumer<String,Integer> world=(key,value)->board.m_83471_("#world",board.m_83477_("i2"+key)).m_83402_(value);
    for(var name:new String[]{"AuditBidA","AuditBidB"})for(var key:new String[]{"coin","held","mail","bid","lot"})board.m_83471_(name,board.m_83477_("i2"+key)).m_83402_(key.equals("coin")?100:0);
    world.accept("auction",60);world.accept("lot",124);world.accept("bid",0);world.accept("close",0);
    if(PactMarket.bid(a,124,5)!=1||PactMarket.bid(b,124,10)!=1||PactMarket.bid(a,124,15)!=1)throw new AssertionError("same-tick escrow bids");
    var settle=TowerDeath.class.getDeclaredMethod("settle",net.minecraft.server.ServerScoreboard.class);settle.setAccessible(true);settle.invoke(null,board);
    if(PactStatus.personal(a,"coin")!=85||PactStatus.personal(a,"held")!=15||PactStatus.personal(b,"coin")!=100||PactStatus.personal(b,"held")!=0)throw new AssertionError("offline outbid refund");
    world.accept("auction",0);world.accept("close",1);settle.invoke(null,board);settle.invoke(null,board);
    if(PactStatus.personal(a,"coin")!=85||PactStatus.personal(a,"held")!=0||PactStatus.personal(a,"mail")!=1||PactStatus.personal(b,"mail")!=0||PactStatus.personal(b,"coin")!=100)throw new AssertionError("offline auction reward replay");
    for(int i=0;i<keys.length;i++)world.accept(keys[i],prior[i]);
    System.out.println("AUCTION OFFLINE ESCROW FORGE PASS");
   }
   var buyer=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"Forge300")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){}
    @Override public void m_5661_(net.minecraft.network.chat.Component message,boolean overlay){System.out.println("Test bar: "+message.getString());}
   };
   var scores=server.m_129896_();
   scores.m_83471_("Forge300",scores.m_83477_("i2coin")).m_83402_(14);
   for(String key:new String[]{"i2pending","i2qforge0"})scores.m_83471_("Forge300",scores.m_83477_(key)).m_83402_(0);
   var source=server.m_129893_().m_81329_(buyer).m_81324_();
   if(scores.m_83477_("i2qforge0")==null){
    server.m_129892_().m_230957_(source,"function i2:try/201");
    if(PactStatus.personal(buyer,"coin")!=14||PactStatus.personal(buyer,"pending")!=0)throw new AssertionError("missing queue");
    server.m_129892_().m_230957_(source,"function i2:load");
   }
   for(int id:new int[]{248,201,201})server.m_129892_().m_230957_(source,"function i2:try/"+id);
   if(PactStatus.personal(buyer,"coin")!=0||PactStatus.personal(buyer,"pending")!=1||
      PactStatus.personal(buyer,"qforge0")!=1||!PactMarket.mailbox(buyer).contains("Ban Mai"))throw new AssertionError("purchase "+PactStatus.summary(buyer)+" "+PactMarket.mailbox(buyer));
   System.out.println("FORGE300 PASS");
   Realm.credit(p,8000);
   var wallet=Isekai.book(p).coin();
   if(PactStore.buy(p,0,0)!=0||PactStore.buy(p,0,65)!=0||PactStore.buy(p,0,5)!=1||
      !Isekai.book(p).coin().equals(wallet.subtract(java.math.BigInteger.valueOf(86)))||PactStatus.personal(p,"qshop0")<5)throw new AssertionError("basket");
   var bagShop=Shop14.bag(p);int dayShop=Cycle.day();
   Realm.put(bagShop,"atlasDay3",dayShop-1);Realm.put(bagShop,"atlasUsed3",2);
   int mail3=PactStatus.personal(p,"qshop3");
   var beforeApple=Isekai.book(p).coin();
   if(PactStore.buy(p,3,2)!=1||PactStatus.personal(p,"qshop3")!=mail3+2)throw new AssertionError("Capped item delivery");
   var afterApple=Isekai.book(p).coin();
   if(!afterApple.equals(beforeApple.subtract(java.math.BigInteger.valueOf(240)))||
      PactStore.buy(p,3,1)!=0||!Isekai.book(p).coin().equals(afterApple)||PactStatus.personal(p,"qshop3")!=mail3+2)
     throw new AssertionError("Cap failed to reject without debit");
   if(PactStore.buy(p,7,1)!=1||PactStore.remaining(Shop14.bag(p),7,dayShop)!=0)
     throw new AssertionError("Per-product cap");
   Realm.put(Shop14.bag(p),"atlasDay3",dayShop-1);
   if(PactStore.buy(p,3,1)!=1||PactStore.remaining(Shop14.bag(p),3,dayShop)!=1)throw new AssertionError("Next day allowance");
   int salmon=PactStatus.personal(p,"qshop24");
   if(PactStore.buy(p,24,1)!=1||PactStatus.personal(p,"qshop24")!=salmon+1||!PactMarket.mailbox(p).contains("Cá hồi nướng"))
     throw new AssertionError("New catalog mail");
   if(!PactStatus.summary(p).contains("shopq:3=1,7=0"))throw new AssertionError("Quota sync");
   System.out.println("ATLAS SHOP TRADE PASS");
   atlasShop90(server);
   int before=Realm.get(Shop14.bag(p),"total");
   int tm=Star.now();
   if(PactStore.spin(p,2,10)!=1||PactStore.spin(p,2,1)!=0)throw new AssertionError("spin lock");
   PactOrbit.tick(p,tm+3);
   if(Realm.get(Shop14.bag(p),"total")!=before)throw new AssertionError("early");
   PactOrbit.tick(p,tm+8);
   if(PactStore.buy(p,21,5)!=1||PactStore.spin(p,1,5)!=1)throw new AssertionError("spin");
   PactOrbit.tick(p,tm+10);PactOrbit.tick(p,tm+11);
   if(Realm.get(Shop14.bag(p),"total")!=before+15)throw new AssertionError("duplicate");
   {
    var u36=new Ally(39);var b36=Shop14.bag(u36);
    int start36=1700000000;start36-= (start36+25200)%21600;
    start36+=PactOrbit.offset(PactOrbit.slot(start36));
    int e=PactOrbit.event(start36),slot=PactOrbit.slot(start36);
    Shop14.add(b36,"gold",40+PactOrbit.tickets(e));
    if(PactOrbit.start(u36,e,1,slot-1,start36)!=0||PactOrbit.start(u36,e,1,slot,start36+14400)!=0||Realm.get(b36,"gold")!=40+PactOrbit.tickets(e))throw new AssertionError("expiry");
    for(int t=4;t<=9;t++){
     if(java.util.Arrays.stream(PactOrbit.odds(t)).sum()!=10000)throw new AssertionError("odds");
     int[] counts=new int[PactOrbit.odds(t).length];for(int r=0;r<10000;r++)counts[PactOrbit.draw(t,r)]++;if(!java.util.Arrays.equals(counts,PactOrbit.odds(t)))throw new AssertionError("distribution");
     if(t==9&&(!java.util.Arrays.equals(counts,new int[]{6000,3480,300,150,50,15,5})||!"0.05%".equals(PactOrbit.percent(5))))throw new AssertionError("sky odds");
     for(int id36:PactOrbit.pools[t-4])if(Bazaar.item(id36,counts.length-1+PactOrbit.floor(t)).m_41619_())throw new AssertionError("invalid gear");
    }
    for(int mode:new int[]{4,5,e}){
     int time=start36+14399,q36=mode==e?1:10;
     if(PactOrbit.start(u36,mode,q36,slot,time)!=1)throw new AssertionError("start gear");
     PactOrbit.tick(u36,time+5);
    }
    if(Realm.get(b36,"total")!=21||Realm.get(b36,"gold")!=1||PactOrbit.start(u36,4,5,slot,start36)!=0)throw new AssertionError("gear cost");
    var sender36=new Ally(40);Shop14.add(Shop14.bag(sender36),"gold",2);
    if(PactOrbit.start(sender36,4,1,-1,start36)!=1)throw new AssertionError("reserve");
    var restored36=new Ally(41);
    Isekai.data(restored36).m_128365_("vanbao14",Shop14.bag(sender36).m_6426_());
    for(int j=0;j<36;j++)Realm.deliver(restored36,j,Bazaar.item(1,1));
    PactOrbit.tick(restored36,start36+100);
    if(Realm.get(Shop14.bag(restored36),"stash")!=1||PactOrbit.collect(restored36)!=0)throw new AssertionError("stash full");
    Realm.deliver(restored36,2,net.minecraft.world.item.ItemStack.f_41583_);
    if(PactOrbit.collect(restored36)!=1||PactOrbit.collect(restored36)!=0||Realm.slot(restored36)!=-1)throw new AssertionError("stash duplicate");
    System.out.println("ORBIT360 PASS");
    int[] prices={300,500,0,0,1000,1000,1500,2000,2500,30000};
    for(int t:new int[]{0,1,4,5,6,7,8,9})for(int q:new int[]{1,5,10})
     if(PactOrbit.price(t,q)!=prices[t]*q)throw new AssertionError("quote "+t);
    var high=new Ally(42);var highBag=Shop14.bag(high);
    Shop14.add(highBag,"gold",599);
    if(PactOrbit.start(high,9,10,-1,start36)!=0||Realm.get(highBag,"gold")!=599)throw new AssertionError("short");
    Realm.credit(high,300000);var cash=Isekai.book(high).coin();
    if(PactOrbit.start(high,19,10,-1,start36)!=1||!Isekai.book(high).coin().equals(cash.subtract(java.math.BigInteger.valueOf(300000)))||Realm.get(highBag,"gold")!=599)throw new AssertionError("cash price");
    for(int j=0;j<36;j++)Realm.deliver(high,j,Bazaar.item(1,1));
    for(int j=0;j<10;j++)Realm.put(highBag,"orbitR"+j,9999);
    PactOrbit.tick(high,start36+6);
    if(Realm.get(highBag,"stash")!=10||Realm.get(highBag,"gold")!=600)throw new AssertionError("B12 stored");
    for(int j=1;j<=10;j++)if((Realm.get(highBag,"drop36"+j)-1000)%16!=12)throw new AssertionError("B12");
    Realm.deliver(high,0,net.minecraft.world.item.ItemStack.f_41583_);
    if(PactOrbit.collect(high)!=1||PactOrbit.collect(high)!=0)throw new AssertionError("B12 collect");
    if(PactOrbit.start(high,9,10,-1,start36+7)!=1||Realm.get(highBag,"gold")!=0)throw new AssertionError("gold price");
    if(TowerKit.tier(high.m_150109_().m_8020_(0),0,7)!=12)throw new AssertionError("B12 stats");
    for(int id=1;id<=13;id++)for(int tier=11;tier<=12;tier++)if(TowerKit.tier(Bazaar.item(id,tier),0,7)!=tier)throw new AssertionError("extended tier");
    var oldWheel=new Ally(49);var oldBag=Shop14.bag(oldWheel);Realm.put(oldBag,"stash",1);Realm.put(oldBag,"drop361",140);
    if(PactOrbit.collect(oldWheel)!=1||TowerKit.tier(oldWheel.m_150109_().m_8020_(0),0,7)!=10)throw new AssertionError("legacy stash");
    System.out.println("PRICE370 PASS");
   {
    var owner372=new Ally(101);
    var inv372=owner372.m_150109_();
    int initialDust=Isekai.val(owner372,"dsDust"),initialTickets=Constellation.tickets(owner372);
    for(int tier:new int[]{12,11,1,2,3,4,5,6,7,8,9,10}){
     var stack=Bazaar.item(1,tier);
     inv372.m_6836_(0,stack);
     Artisan.menu(owner372,"zalbumadd",false);
     Artisan.collect(owner372,stack);
     if(stack.m_41619_()||Isekai.val(owner372,"dsDust")!=initialDust+Integer.bitCount(PactAlbum.mask(owner372))*2)
      throw new AssertionError("album duplicate "+tier);
    }
    if(PactAlbum.mask(owner372)!=4095||Isekai.val(owner372,"albumStars372")!=3||
     Constellation.tickets(owner372)!=initialTickets+2)throw new AssertionError("album completion");
    var recovered=new Ally(102);
    Isekai.set(recovered,"v7catalog",3071);
    Isekai.set(recovered,"dsDust",71);
    PactAlbum.sync(recovered);PactAlbum.sync(recovered);
    if(Constellation.tickets(recovered)!=2||Isekai.val(recovered,"dsDust")!=71||
       Isekai.val(recovered,"albumStars372")!=2)throw new AssertionError("repair");
    var veteran=new Ally(103);
    Isekai.set(veteran,"v7medals",12);Isekai.set(veteran,"v7catalog",1023);
    Artisan.collect(veteran,Bazaar.item(1,11));
    if(Constellation.tickets(veteran)!=0||PactAlbum.mask(veteran)!=2047)throw new AssertionError("classic rewards");
    for(int tier=11;tier<=12;tier++){
     for(int id=1;id<=13;id++){
      var item=Bazaar.item(id,tier);
      if(!Economy.gear(item)||!Realm.stock(item)||Dawn.stats(item).isEmpty())throw new AssertionError("trade");
      Temper.write(item,5,0);
      if(Economy.plus(item)!=5||Dawn.tier(item)!=tier)throw new AssertionError("upgrade");
     }
     var item=Bazaar.item(1,tier);inv372.m_6836_(0,item);
     int dust=Isekai.val(owner372,"dsDust");
     Dawn.craft(owner372,5,false,null);Dawn.craft(owner372,5,true,Dawn.holds.remove(owner372));
     if(!item.m_41619_()||Isekai.val(owner372,"dsDust")!=dust+2+2*tier)throw new AssertionError("salvage");
    }
    System.out.println("ALBUM372 PASS");
    long start372=System.nanoTime();
    for(int member=0;member<5;member++){
     var first=new Ally(120+member);var wallet372=Shop14.bag(first);
     Shop14.add(wallet372,"gold",600);
     if(PactOrbit.start(first,9,10,-1,1700000000)!=1)throw new AssertionError("reserve");
     var back=new Ally(120+member);
     Isekai.data(back).m_128365_("vanbao14",wallet372.m_6426_());
     for(int j=0;j<36;j++)Realm.deliver(back,j,Bazaar.item(1,1));
     PactOrbit.tick(back,1700000006);
     Realm.deliver(back,0,net.minecraft.world.item.ItemStack.f_41583_);
     if(PactOrbit.collect(back)!=1)throw new AssertionError("partial");
     var again=new Ally(120+member);
     Isekai.data(again).m_128365_("vanbao14",Shop14.bag(back).m_6426_());
     var state372=Shop14.bag(again);
     for(int j=0;j<20000;j++)PactOrbit.tick(again,1700000007+j);
     if(Realm.get(state372,"total")!=10||Realm.get(state372,"gold")!=1||
        PactOrbit.collect(again)!=9||PactOrbit.collect(again)!=0)throw new AssertionError("resume");
    }
    System.out.println("RESUME372 PASS • 100000 idle calls plus 50 draws in "+(System.nanoTime()-start372)/1000000+" ms");
   }
   }
   System.out.println("STORE310 PASS");
   DailyShop341Check.verify(p);
   {
    var user=new Ally(35);
    int day=Cycle.day();
    var manual=new Ally(48);
    manual.m_19880_().add("i2ready");
    var beforeClaim=Isekai.book(manual).coin();
    Pact.pulse(manual);
    PactAttendance.profile(manual);
    if(Pact.n(manual,"days35")!=0||!beforeClaim.equals(Isekai.book(manual).coin()))
     throw new AssertionError("opening or waiting must not claim attendance");
    if(Pact.action(manual,"diemdanh "+(day-1))!=0||Pact.n(manual,"days35")!=0)
     throw new AssertionError("stale day may not claim");
    if(Pact.action(manual,"diemdanh "+day)!=1||Pact.action(manual,"diemdanh "+day)!=0||
       Pact.n(manual,"days35")!=1||!Isekai.book(manual).coin().subtract(beforeClaim).equals(java.math.BigInteger.valueOf(150)))
     throw new AssertionError("attendance must claim once on explicit click");
    if(Pact.n(manual,"marked35")!=1||Pact.n(manual,"excused35")!=0||
       !PactAttendance.profile(manual).endsWith(",1,0"))
     throw new AssertionError("Only a confirmed claim stamps today's cell");
    System.out.println("ATTENDANCE MANUAL PASS");
    var bag=Shop14.bag(user);
    int sand=PactStatus.personal(user,"coin");
    var initial=Isekai.book(user).coin();
    for(int d=0;d<365;d++){
     if(!PactAttendance.claim(user,day+d)||PactAttendance.claim(user,day+d)||PactAttendance.claim(user,day+d-1))throw new AssertionError("daily duplicate");
     if(d==0){
      Luck.menu(user,"vbfree");
      if(Realm.get(bag,"ticket")!=3)throw new AssertionError("duplicate wheel");
     }
     if(d==29){
      if(!Isekai.book(user).coin().subtract(initial).equals(java.math.BigInteger.valueOf(7100))||
         Realm.get(bag,"ticket")!=32||Realm.get(bag,"gold")!=19||PactStatus.personal(user,"coin")!=sand+150)throw new AssertionError("30-day payout");
      if(!PactStatus.summary(user).split("\n",-1)[23].startsWith("30,30,30,2,1,1,1,1,0,"))throw new AssertionError("profile "+PactStatus.summary(user));
     }
     if(d==30&&PactAttendance.slot(Pact.n(user,"chain35"))!=1)throw new AssertionError("rollover");
     int expected=d>=364?5:d>=179?4:d>=89?3:d>=59?2:d>=29?1:0;
     if(!PactAttendance.title(user).equals(PactAttendance.titles[expected]))throw new AssertionError("title");
    }
    int pending=PactStatus.personal(user,"pending");
    for(int i=1;i<=3;i++){
     if(PactAttendance.open(user,i,i-1)!=1||PactAttendance.open(user,i,i-1)!=0||Pact.n(user,"chest35"+i)!=11)throw new AssertionError("chest replay");
    }
    if(PactStatus.personal(user,"pending")!=pending+6)throw new AssertionError("mailbox");
    var second=new Ally(36);
    var b35=Shop14.bag(second);
    Realm.put(b35,"free",day);Shop14.add(b35,"ticket",1);
    PactAttendance.claim(second,day);
    if(Realm.get(b35,"ticket")!=3)throw new AssertionError("migration");
    PactAttendance.claim(second,day+1);
    PactAttendance.claim(second,day+3);
    if(Pact.n(second,"chain35")!=4||Pact.n(second,"days35")!=3||Realm.get(b35,"gold")!=1||Pact.n(second,"pass35")!=0)throw new AssertionError("bridge");
    if(Pact.n(second,"marked35")!=11||Pact.n(second,"excused35")!=4)
     throw new AssertionError("Excused day must not masquerade as a click");
    PactAttendance.claim(second,day+5);
    if(Pact.n(second,"chain35")!=1||Pact.n(second,"best35")!=4||Pact.n(second,"days35")!=4)throw new AssertionError("break");
    if(Pact.n(second,"marked35")!=1||Pact.n(second,"excused35")!=0)
     throw new AssertionError("Chain restart clears old calendar markers");
    System.out.println("ATTEND350 PASS");
   }
   System.out.println("UPGRADE300 PASS "+data);
  }catch(Throwable t){System.out.println("UPGRADE300 FAIL "+t);t.printStackTrace();}
 }

 static void approach(net.minecraft.server.level.ServerLevel land){
  var b=new PactBloom(new net.minecraft.nbt.CompoundTag(),"pathCheck");
  var loaded=new net.minecraft.nbt.CompoundTag();
  var stamp=new net.minecraft.core.BlockPos(0,285,32);
  var rail=new net.minecraft.core.BlockPos(2,286,26);
  var light=new net.minecraft.core.BlockPos(2,287,26);
  var beside=new net.minecraft.core.BlockPos(3,286,25);
  var template=new net.minecraft.core.BlockPos(1,286,21);
  var first=new net.minecraft.core.BlockPos(-1,286,25);
  var second=new net.minecraft.core.BlockPos(0,286,25);
  var replacement=new net.minecraft.core.BlockPos(1,286,26);
  var fourth=new net.minecraft.core.BlockPos(0,286,27);
  var flower=Island.block("flowering_azalea");
  var azalea=Island.block("azalea");
  var fence=Island.block("cherry_fence");
  var frog=Island.block("pearlescent_froglight");
  var player=Island.block("diamond_block");
  var grass=Island.block("grass_block");
  var quartz=Island.block("smooth_quartz");
  var hedge=MoonBuild.state("flowering_azalea_leaves");
  var before=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
  var cells=java.util.Map.of(rail,fence,light,frog,beside,flower,template,hedge,
      first,flower,second,azalea,replacement,player,fourth,azalea);
  var authored=new Archipelago().blocks;
  if(!"flowering_azalea".equals(authored.get(new Archipelago.P(-1,1,25)))||
      !"azalea".equals(authored.get(new Archipelago.P(0,1,25)))||
      !"flowering_azalea".equals(authored.get(new Archipelago.P(1,1,26)))||
      !"azalea".equals(authored.get(new Archipelago.P(0,1,27))))throw new AssertionError("authored approach changed");
  for(var q:cells.keySet()){
   land.m_6325_(q.m_123341_()>>4,q.m_123343_()>>4);
   before.put(q,land.m_8055_(q));before.put(q.m_7495_(),land.m_8055_(q.m_7495_()));
  }
  land.m_6325_(0,2);before.put(stamp,land.m_8055_(stamp));
  try{
   for(var e:cells.entrySet())land.m_7731_(e.getKey().m_7495_(),e.getKey().equals(template)?grass:quartz,2);
   for(var e:cells.entrySet())land.m_7731_(e.getKey(),e.getValue(),2);
   land.m_7731_(stamp,Island.block("air"),2);
   if(PactIsles.tidyApproach(land,b,loaded))throw new AssertionError("unbuilt plaza");
   land.m_7731_(stamp,frog,2);
   if(PactIsles.tidyApproach(land,b,loaded))throw new AssertionError("partially generated grove");
   for(String k:new String[]{"c-1_1","c0_1"})Realm.put(loaded,k,1);
   if(!PactIsles.tidyApproach(land,b,loaded))throw new AssertionError("approach cleanup");
   for(var q:java.util.List.of(template,first,second,fourth))
    if(!land.m_8055_(q).m_60795_())throw new AssertionError("obstruction "+q);
   for(var q:java.util.List.of(rail,light,beside,replacement))
    if(land.m_8055_(q).m_60734_()!=cells.get(q).m_60734_())throw new AssertionError("outside cleanup "+q);
   land.m_7731_(second,azalea,2);
   if(!PactIsles.tidyApproach(land,b,loaded)||land.m_8055_(second).m_60734_()!=azalea.m_60734_())throw new AssertionError("cleanup repeated");
   System.out.println("MAY DAO APPROACH FORGE PASS");
  }finally{for(var e:before.entrySet())land.m_7731_(e.getKey(),e.getValue(),2);}
 }

 static void atlasShop90(net.minecraft.server.MinecraftServer server){
  var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"CheckShop90")){
   @Override public void m_213846_(net.minecraft.network.chat.Component message){}
   @Override public void m_5661_(net.minecraft.network.chat.Component message,boolean overlay){}
  };
  var board=server.m_129896_();
  for(int id=0;id<PactStore.goods.length;id++){
   var g=PactStore.goods[id];if(g.ticket())continue;
   var stack=new net.minecraft.world.item.ItemStack(Economy.item("minecraft:"+g.key()));
   if(stack.m_41619_()||g.qty()>stack.m_41741_()||board.m_83477_("i2qshop"+id)==null)
    throw new AssertionError("Invalid item, stack or mail objective: "+id+" "+g.key());
  }
  Realm.credit(p,5000);
  var wallet=Isekai.book(p).coin();
  var src=server.m_129893_().m_81329_(p).m_81324_();
  server.m_129892_().m_230957_(src,"function i2:post/shop24"); // pending before upgrade
  if(PactStore.buy(p,89,1)!=1||PactStore.buy(p,55,1)!=1||PactStore.buy(p,55,1)!=0||
    !Isekai.book(p).coin().equals(wallet.subtract(java.math.BigInteger.valueOf(PactStore.total(89,1)+PactStore.total(55,1))))||
    PactStatus.personal(p,"qshop24")!=1||PactStatus.personal(p,"qshop89")!=1||PactStatus.personal(p,"qshop55")!=1||
    PactStatus.personal(p,"pending")!=3||!PactMarket.mailbox(p).contains("Cần câu"))
   throw new AssertionError("High-ID purchase, capped purchase or wallet debit");
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  var inv=p.m_150109_();
  var stone=Economy.item("minecraft:stone");
  for(int i=0;i<36;i++)inv.m_6836_(i,new net.minecraft.world.item.ItemStack(stone,64));
  Runnable delivery=()->server.m_129892_().m_230957_(src,"function i2:mailbox");
  delivery.run();
  if(PactStatus.personal(p,"pending")!=3)throw new AssertionError("Full inventory discarded pending mail");
  int[] ids={24,55,89};
  for(int i=0;i<ids.length;i++){
   int id=ids[i];
   var good=PactStore.goods[id];
   inv.m_6836_(i,net.minecraft.world.item.ItemStack.f_41583_);
   delivery.run();
   var stack=inv.m_8020_(i);
   if(PactStatus.personal(p,"qshop"+id)!=0||PactStatus.personal(p,"pending")!=2-i||
     stack.m_41720_()!=Economy.item("minecraft:"+good.key())||stack.m_41613_()!=good.qty())
    throw new AssertionError("Mail delivered wrong item, quantity or queue: "+id);
  }
  inv.m_6836_(3,net.minecraft.world.item.ItemStack.f_41583_);
  delivery.run();
  if(!inv.m_8020_(3).m_41619_()||PactStatus.personal(p,"pending")!=0)
   throw new AssertionError("Mail delivered twice");
  System.out.println("ATLAS SHOP 90 FORGE MAIL PASS");
 }

}
