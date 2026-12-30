package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class GearAffixForgeCheck{
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var stage=new Stage(BigInteger.valueOf(500),false,false);
   for(int f=1;f<=32;f++)for(int g=1;g<=12;g++){
    var item=TowerKit.make(stage,f,g);
    check(!item.m_41619_(),"existing item missing");
    PactAwake.put(item,"L",7);PactAwake.put(item,"G",2);PactAwake.put(item,"Q",3);
    var previous=item.m_41783_().m_6426_();
    check(PactGearAffixes.grade(item)==g&&PactGearAffixes.family(item)>0,"classification");
    check(PactGearAffixes.ensure(item),"first migration");
    long seed=PactGearAffixes.seed(item);var lines=PactGearAffixes.lines(item);
    check(lines.size()>0,"affixes missing");
    check(!PactGearAffixes.ensure(item)&&PactGearAffixes.seed(item)==seed,"reroll");
    check(PactGearAffixes.lines(item.m_41777_()).equals(lines),"copy");
    var loaded=ItemStack.m_41712_(item.m_41739_(new net.minecraft.nbt.CompoundTag()));
    check(PactGearAffixes.seed(loaded)==seed&&PactGearAffixes.lines(loaded).equals(lines)&&!PactGearAffixes.ensure(loaded),"NBT roundtrip");
    loaded.m_41784_().m_128356_(PactGearAffixes.SEED,seed+1);check(PactGearAffixes.lines(loaded).equals(lines),"stored values do not re-roll from a changed seed");
    check(item.m_41783_().m_128451_("vtGrade")==previous.m_128451_("vtGrade"),"rarity lost");
    check(PactAwake.tier(item)==7&&PactAwake.value(item,"G")==2&&PactAwake.value(item,"Q")==3,"legacy upgrade/gem lost");
    PactAwake.put(item,"L",12);
    check(PactGearAffixes.seed(item)==seed&&PactGearAffixes.lines(item).equals(lines),"upgrade rerolled");
    check(PactGearAffixes.saleValue(item)>0,"appraisal");
   }
   int armors=0;for(String part:new String[]{"helmet","chestplate","leggings","boots"})for(int tier=1;tier<=10;tier++){
    var gear=new ItemStack(Economy.item("minecraft:diamond_"+part));gear.m_41784_().m_128405_("ikRelic",1);gear.m_41784_().m_128405_("ikTier",tier);
    check(PactGearAffixes.grade(gear)==tier&&PactGearAffixes.ensure(gear)&&!PactGearAffixes.lines(gear).isEmpty(),"armor grade "+tier+"/"+part);armors++;
   }
   check(armors==40,"armor coverage");
   check(Rarity.item(stage,10).contains("ikGearNew313:1")&&!Rarity.item(stage,4).contains("ikGearNew313"),"real newly generated high relic marker");
   var legacyArmor=new ItemStack(Economy.item("minecraft:diamond_helmet"));legacyArmor.m_41784_().m_128405_("ikRelic",1);legacyArmor.m_41784_().m_128405_("ikTier",10);
   PactGearAffixes.ensure(legacyArmor);check(PactGearAffixes.family(legacyArmor)==13,"legacy unassessed armor keeps identity");
   for(String part:new String[]{"helmet","chestplate","leggings","boots"}){
    boolean named=false,standard=false;
    for(int tries=0;tries<80;tries++){
     var gear=new ItemStack(Economy.item("minecraft:diamond_"+part));gear.m_41784_().m_128405_("ikRelic",1);gear.m_41784_().m_128405_("ikTier",10);gear.m_41784_().m_128405_("ikGearNew313",1);
     PactGearAffixes.ensure(gear);int family=PactGearAffixes.family(gear);
     named|=family>=43;standard|=family>=13&&family<=16;
     var loaded=ItemStack.m_41712_(gear.m_41739_(new net.minecraft.nbt.CompoundTag()));
     check(PactGearAffixes.family(loaded)==family&&PactGearAffixes.lines(loaded).equals(PactGearAffixes.lines(gear)),"named relic saved variant");
    }
    check(named&&standard,"new high-grade armor variant "+part);
   }
   var p=new ServerPlayer(e.getServer(),e.getServer().m_129783_(),new GameProfile(UUID.randomUUID(),"GearCheck")){
    @Override public void m_213846_(net.minecraft.network.chat.Component message){}
   };
   var item=TowerKit.make(stage,1,7);PactGearAffixes.ensure(item);
   p.m_8061_(EquipmentSlot.MAINHAND,item);
   check(PactGearAffixes.total(p,PactGearCatalog.Stat.ATTACK)>0,"equipped stat");
   var target=new net.minecraft.world.entity.monster.Zombie(p.m_284548_());
   var dmg=new net.minecraftforge.event.entity.living.LivingHurtEvent(target,p.m_269291_().m_269075_(p),10);
   PactGearAffixes.damage(dmg);check(dmg.getAmount()>10,"normal PvE gear damage");
   Pact.set(p,"mana",100);int manaBefore=Pact.n(p,"mana");
   check(PactGearCombat.cast(p)&&Pact.n(p,"mana")==manaBefore&&PactGearCombat.ready(p)>0,"directional G miss starts cooldown but never pays mana");
   check(TowerKit.ITEMS.length==33&&TowerKit.POOLS.length==8&&PactOrbit.pools[0].length==26&&PactOrbit.oldPools[0].length==18,"expanded rewards preserve eight-group cycle");
   for(int tier=1;tier<=12;tier++)for(int f=16;f<=32;f++)check(!Bazaar.item(f,tier).m_41619_(),"VQMM variant "+f+"/"+tier);
   p.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
   check(PactGearAffixes.total(p,PactGearCatalog.Stat.ATTACK)==0,"unequip");
   var armor=new ItemStack(Economy.item("minecraft:iron_chestplate"));
   armor.m_41784_().m_128405_("ikRelic",1);armor.m_41784_().m_128405_("ikTier",8);
   armor.m_41784_().m_128356_(PactGearAffixes.SEED,235L);PactGearAffixes.ensure(armor);check(PactGearAffixes.grade(armor)==8,"armor old rarity");
   var oldArmor=p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_);
   p.m_8061_(EquipmentSlot.CHEST,armor);PactGearAffixes.applyAttributes(p);
   check(p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_)>oldArmor,"real armor modifier");
   p.m_8061_(EquipmentSlot.CHEST,ItemStack.f_41583_);PactGearAffixes.applyAttributes(p);
   check(Math.abs(p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_)-oldArmor)<1e-6,"armor modifier removed");
   check(PactGearAffixes.coloredName("Rainbow",12).getString().equals("Rainbow"),"rainbow name");
   // Real bow source: fixed affixes remove random critical variance from this fixture.
   var bowActor=new ServerPlayer(e.getServer(),e.getServer().m_129783_(),new GameProfile(UUID.randomUUID(),"BowSignature")){
    @Override public void m_213846_(net.minecraft.network.chat.Component m){}
    @Override public void m_5661_(net.minecraft.network.chat.Component m,boolean overlay){}
   };
   bowActor.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(e.getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
    @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
   },bowActor);
   var bowTarget=new net.minecraft.world.entity.monster.Zombie(bowActor.m_284548_());
   bowActor.m_7678_(0,309,0,0,0);
   float[] rangedDamage=new float[2];
   for(int index=0;index<2;index++){
    var bow=TowerKit.make(stage,7,index==0?1:7);PactGearAffixes.ensure(bow);
    bow.m_41784_().m_128385_(PactGearAffixes.LINES,new int[]{PactGearCatalog.Stat.RANGED.ordinal(),5});
    bowActor.m_8061_(EquipmentSlot.MAINHAND,bow);
    var arrow=new net.minecraft.world.entity.projectile.Arrow(bowActor.m_284548_(),bowActor);
    PactSaga.markNativeArrow(arrow,bowActor,bow);
    PactSaga.launched(new net.minecraftforge.event.entity.EntityJoinLevelEvent(arrow,bowActor.m_284548_()));
    var visual=PactGearVisualFx.mark(arrow);
    check(index==0?visual==null:visual!=null&&visual.family()==7&&visual.grade()==7,"real arrow visual identity same saved launch weapon");

    bowTarget.m_7678_(0,309,10,0,0);
    var shot=new net.minecraftforge.event.entity.living.LivingHurtEvent(bowTarget,bowActor.m_269291_().m_269418_(arrow,bowActor),10);
    PactGearAffixes.damage(shot);rangedDamage[index]=shot.getAmount();
    if(index==1){
     check(PactGearAffixes.family(bow)==7&&PactGearCatalog.hasG(7,7),"Cung Sao Băng grade7");
     var boots=new ItemStack(Economy.item("minecraft:diamond_boots"));
     boots.m_41784_().m_128405_("ikRelic",1);boots.m_41784_().m_128405_("ikTier",7);
     PactGearAffixes.ensure(boots);boots.m_41784_().m_128385_(PactGearAffixes.LINES,new int[]{PactGearCatalog.Stat.MOVE.ordinal(),1});
     bowActor.m_8061_(EquipmentSlot.FEET,boots);
     check(PactGearAffixes.supportResonance(bowActor,7,7)==3,"optional support resonance boots");
     var partnered=new net.minecraftforge.event.entity.living.LivingHurtEvent(bowTarget,bowActor.m_269291_().m_269418_(arrow,bowActor),10);
     PactGearAffixes.damage(partnered);check(partnered.getAmount()>rangedDamage[1],"support resonance raises actual arrow damage");
     bowActor.m_8061_(EquipmentSlot.FEET,ItemStack.f_41583_);
     check(PactGearAffixes.supportResonance(bowActor,7,7)==0,"no gear set required");

     bowTarget.m_7678_(0,309,3,0,0);
     var near=new net.minecraftforge.event.entity.living.LivingHurtEvent(bowTarget,bowActor.m_269291_().m_269418_(arrow,bowActor),10);
     PactGearAffixes.damage(near);check(rangedDamage[1]>near.getAmount(),"Tinh Nhãn real ranged distance proc");
    }
    PactSaga.shots.remove(arrow);
   }
   check(rangedDamage[1]>rangedDamage[0]*1.2f,"high rarity bow actual damage");

   // Shield passives work from either hand without a G cast or a mana charge.
   var shield=TowerKit.make(stage,14,12);PactGearAffixes.ensure(shield);
   shield.m_41784_().m_128385_(PactGearAffixes.LINES,new int[]{PactGearCatalog.Stat.STABILITY.ordinal(),1});
   bowActor.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
   bowActor.m_8061_(EquipmentSlot.OFFHAND,shield);Pact.set(bowActor,"mana",100);
   check(PactGearCombat.selected(bowActor).m_41619_()&&!PactGearCombat.cast(bowActor)&&Pact.n(bowActor,"mana")==100&&PactGearCombat.ready(bowActor)==0,"offhand shield no active");
   var threat=new net.minecraft.world.entity.monster.Zombie(bowActor.m_284548_());
   var protectedHit=new net.minecraftforge.event.entity.living.LivingHurtEvent(bowActor,bowActor.m_269291_().m_269333_(threat),10);
   PactGearAffixes.damage(protectedHit);check(protectedHit.getAmount()<10,"shield real passive guard");
   bowActor.m_8061_(EquipmentSlot.MAINHAND,shield.m_41777_());
   check(PactGearAffixes.shieldGrade(bowActor)==12&&PactGearCombat.selected(bowActor).m_41619_()&&!PactGearCombat.cast(bowActor),"main shield passive only");
   var dualShieldHit=new net.minecraftforge.event.entity.living.LivingHurtEvent(bowActor,bowActor.m_269291_().m_269333_(threat),10);
   PactGearAffixes.damage(dualShieldHit);check(Math.abs(dualShieldHit.getAmount()-protectedHit.getAmount())<.001,"dual shield no stacking");
   bowActor.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
   bowActor.m_8061_(EquipmentSlot.OFFHAND,TowerKit.make(stage,7,7));
   check(PactGearCombat.selected(bowActor).m_41619_()&&!PactGearCombat.cast(bowActor)&&Pact.n(bowActor,"mana")==100,"offhand bow cannot cast G");

   // Actual casts and rejected passive/low-grade attempts, original unique weapons plus shield.
   var w=e.getServer().m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
   int casts=0,rejected=0,staff=0;
   for(int f:new int[]{1,2,3,4,5,6,7,8,9,14,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32})for(int rarity:new int[]{1,7,12}){
    var actor=new ServerPlayer(e.getServer(),w,new GameProfile(UUID.randomUUID(),"GearCast")){
     @Override public void m_213846_(net.minecraft.network.chat.Component m){}
     @Override public void m_5661_(net.minecraft.network.chat.Component m,boolean overlay){}
     @Override protected void m_142540_(net.minecraft.world.effect.MobEffectInstance e,net.minecraft.world.entity.Entity source){}
     @Override protected void m_141973_(net.minecraft.world.effect.MobEffectInstance e,boolean reapply,net.minecraft.world.entity.Entity source){}
     @Override protected void m_7285_(net.minecraft.world.effect.MobEffectInstance e){}
    };
    actor.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(e.getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
     @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
    },actor);
    actor.m_7678_(x,309,z,0,0);var weapon=TowerKit.make(stage,f,rarity);
    PactGearAffixes.ensure(weapon);actor.m_8061_(EquipmentSlot.MAINHAND,weapon);Pact.set(actor,"mana",0);StaffMagicForgeCheck.mana(actor,0);actor.m_8061_(EquipmentSlot.OFFHAND,shield.m_41777_());
    var mob=new net.minecraft.world.entity.monster.Zombie(w);mob.m_7678_(x,309,z+2.5,180,0);
    var ally=new net.minecraft.world.entity.monster.Zombie(w);ally.m_7678_(x,309,z+1.2,180,0);ally.m_19880_().add("ally6");
    var other=new net.minecraft.world.entity.monster.Zombie(w);other.m_7678_(x+.5,309,z+1.2,180,0);other.m_19880_().add("ik_room_999");
    check(w.m_7967_(mob)&&w.m_7967_(ally)&&w.m_7967_(other),"fixture spawn");
    mob.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);mob.m_21153_(5000);
    float before=mob.m_21223_(),a=ally.m_21223_(),b=other.m_21223_();
    var secondary=new net.minecraft.world.entity.monster.Zombie(w);
    boolean chargedFixture=(f==7||f==16)&&rarity==12;
    if(chargedFixture){secondary.m_7678_(x+1.8,309,z+2.5,180,0);check(w.m_7967_(secondary),"charged fixture secondary spawn");}
    try{
     System.out.println("GEAR CAST fixture "+f+"/"+rarity);
     int family=PactGearAffixes.family(weapon);
     boolean active=PactGearCatalog.hasG(family,rarity);
     boolean tooltip=PactGearAffixes.details(weapon).stream().anyMatch(s->s.startsWith("G •"));
     check(tooltip==active,"tooltip matches active profile");check(PactGearCatalog.mana(family,rarity)==0&&(!active||PactGearAffixes.details(weapon).stream().anyMatch(s->s.startsWith("G •")&&(s.contains("không dùng mana")||s.contains("không tốn Mana/MP")))),"active G tooltip explicitly displays zero energy");
     if(!active){
      check(!PactGearCombat.cast(actor)&&Pact.n(actor,"mana")==0&&PactGearCombat.ready(actor)==0&&mob.m_21223_()==before,"passive/low-tier stays passive "+f+"/"+rarity);
      rejected++;continue;
     }
     if(PactStaffSpell.available(family,rarity)){check(!PactStaffMagic.ultimate(actor,family,rarity)&&!PactGearCombat.cast(actor)&&mob.m_21223_()==before,"staff G legacy direct input blocked without valid ground selection");staff++;continue;}
     float secondaryBefore=secondary.m_21223_();
     if(chargedFixture){
      PactAwake.put(weapon,"L",10);
      check(PactGearAffixes.combo(actor,mob,weapon)==1,"first real combo state");
      var c=PactGearAffixes.COMBOS.get(actor);
      PactGearAffixes.COMBOS.put(actor,new PactGearAffixes.Combo(c.target(),c.family(),c.grade(),c.seed(),3,c.tick()));
      check(PactGearAffixes.charge(actor,mob,weapon)==3,"charged same item");
      var swapped=weapon.m_41777_();swapped.m_41784_().m_128356_(PactGearAffixes.SEED,c.seed()+1);
      check(PactGearAffixes.charge(actor,mob,swapped)==0,"cannot borrow other weapon charge");
     }
     check(PactGearCombat.cast(actor),"cast "+f+"/"+rarity);
     if(chargedFixture){
      check(!PactGearAffixes.COMBOS.containsKey(actor),"charge consumed by G");
      check(secondary.m_21223_()<secondaryBefore||!secondary.m_6084_(),"charged G hits secondary hostiles");
     }
     if(f==7&&rarity==12){
      var saved=Isekai.data(actor).m_6426_();
      var reloaded=new ServerPlayer(e.getServer(),w,new GameProfile(UUID.randomUUID(),"ReloadGear"));
      Isekai.data(reloaded).m_128365_("pact6",saved.m_128469_("pact6"));
      reloaded.m_8061_(EquipmentSlot.MAINHAND,weapon.m_41777_());
      check(PactGearCombat.ready(reloaded)>0&&!PactGearCombat.cast(reloaded),"persistent cooldown after player data reconstruction");
     }
     check(Pact.n(actor,"mana")==0&&PactCharacterMana.current(actor)==0,"G zero Mana and MP, no debit");
     check(PactGearCombat.ready(actor)>0,"cooldown set");
     check(mob.m_21223_()<before,"active hit "+f);
     check(ally.m_21223_()==a&&other.m_21223_()==b,"no friendly/other-room hits");
     if((f==2||f==20||f==22)&&rarity==7&&mob.m_6084_()){
      var chain=PactGearCombat.CHAINS.get(actor);check(chain!=null,"sequence queued");float after=mob.m_21223_();
      PactGearCombat.CHAINS.put(actor,new PactGearCombat.Chain(chain.target(),chain.item(),chain.family(),chain.grade(),chain.remaining(),chain.hits(),chain.power(),0L,chain.level(),chain.room(),chain.phase()));
      mob.f_19802_=0;PactGearCombat.tick(actor);
      check(mob.m_21223_()<after||!mob.m_6084_(),"second strike lands after interval");
     }
     int mana=Pact.n(actor,"mana");actor.m_8061_(EquipmentSlot.MAINHAND,TowerKit.make(stage,f==1?2:1,rarity));
     PactGearCombat.tick(actor);check(PactGearCombat.ready(actor)==0&&Pact.n(actor,"mana")==mana,"new weapon has independent G readiness");check(!PactGearCombat.CHAINS.containsKey(actor),"swap cancels chain");actor.m_8061_(EquipmentSlot.MAINHAND,weapon);check(PactGearCombat.ready(actor)>0&&!PactGearCombat.cast(actor),"returning old weapon preserves cooldown");
     casts++;
    }finally{mob.m_146870_();ally.m_146870_();other.m_146870_();if(chargedFixture)secondary.m_146870_();}
   }
   check(casts==44&&staff==8&&rejected==29,"coverage "+casts+"/"+rejected);
   GearPreservationForgeCheck.run(e.getServer());
   GearStationsForgeCheck.run(e.getServer());
   GearCraftingForgeCheck.run(e.getServer());
   GearCuttingForgeCheck.run(e.getServer());
   GearFusionForgeCheck.run(e.getServer());
   GearAffixForgeCheckSpecial.run(e.getServer());
   System.out.println("GEAR AFFIX FORGE PASS 384 RARITY ITEMS 40 ARMOR ITEMS "+casts+" REAL CASTS "+rejected+" PASSIVE REJECTIONS BOW SHIELD");
  }catch(Throwable t){System.out.println("GEAR AFFIX FORGE FAIL"); t.printStackTrace();}
 }
}
