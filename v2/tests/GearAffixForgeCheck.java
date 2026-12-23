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
   for(int f=1;f<=24;f++)for(int g=1;g<=12;g++){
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
   check(!PactGearCombat.cast(p)&&Pact.n(p,"mana")==manaBefore&&PactGearCombat.ready(p)==0,"no target no payment");
   check(TowerKit.ITEMS.length==25&&TowerKit.POOLS.length==8&&PactOrbit.pools[0].length==18,"expanded rewards preserve eight-group cycle");
   for(int tier=1;tier<=12;tier++)for(int f=16;f<=24;f++)check(!Bazaar.item(f,tier).m_41619_(),"VQMM variant "+f+"/"+tier);
   p.m_8061_(EquipmentSlot.MAINHAND,ItemStack.f_41583_);
   check(PactGearAffixes.total(p,PactGearCatalog.Stat.ATTACK)==0,"unequip");
   var armor=new ItemStack(Economy.item("minecraft:iron_chestplate"));
   armor.m_41784_().m_128405_("ikRelic",1);armor.m_41784_().m_128405_("ikTier",8);
   PactGearAffixes.ensure(armor);check(PactGearAffixes.grade(armor)==8,"armor old rarity");
   var oldArmor=p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_);
   p.m_8061_(EquipmentSlot.CHEST,armor);PactGearAffixes.applyAttributes(p);
   check(p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_)>oldArmor,"real armor modifier");
   p.m_8061_(EquipmentSlot.CHEST,ItemStack.f_41583_);PactGearAffixes.applyAttributes(p);
   check(Math.abs(p.m_21133_(net.minecraft.world.entity.ai.attributes.Attributes.f_22284_)-oldArmor)<1e-6,"armor modifier removed");
   check(PactGearAffixes.coloredName("Rainbow",12).getString().equals("Rainbow"),"rainbow name");
   // Actual cast fixtures. All nine original unique weapons and shield, opening and max.
   var w=e.getServer().m_129783_();double x=w.m_220360_().m_123341_()+.5,z=w.m_220360_().m_123343_()+.5;
   int casts=0;
   for(int f:new int[]{1,2,3,4,5,6,7,8,9,14,16,17,18,19,20,21,22,23,24})for(int rarity:new int[]{1,12}){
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
    PactGearAffixes.ensure(weapon);actor.m_8061_(EquipmentSlot.MAINHAND,weapon);Pact.set(actor,"mana",200);
    var mob=new net.minecraft.world.entity.monster.Zombie(w);mob.m_7678_(x,309,z+2.5,180,0);
    var ally=new net.minecraft.world.entity.monster.Zombie(w);ally.m_7678_(x,309,z+1.2,180,0);ally.m_19880_().add("ally6");
    var other=new net.minecraft.world.entity.monster.Zombie(w);other.m_7678_(x+.5,309,z+1.2,180,0);other.m_19880_().add("ik_room_999");
    check(w.m_7967_(mob)&&w.m_7967_(ally)&&w.m_7967_(other),"fixture spawn");
    mob.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(5000);mob.m_21153_(5000);
    float before=mob.m_21223_(),a=ally.m_21223_(),b=other.m_21223_();
    try{
     System.out.println("GEAR CAST fixture "+f+"/"+rarity);
     int family=PactGearAffixes.family(weapon);
     check(PactGearCombat.cast(actor),"cast "+f+"/"+rarity);
     check(Pact.n(actor,"mana")==200-PactGearCatalog.mana(family,rarity),"cast charge once");
     check(PactGearCombat.ready(actor)>0,"cooldown set");
     check(f==14?PactGearCombat.shielded(actor):mob.m_21223_()<before,"hit or ward "+f);
     check(ally.m_21223_()==a&&other.m_21223_()==b,"no friendly/other-room hits");
     if((f==2||f==22)&&rarity==1&&mob.m_6084_()){
      var chain=PactGearCombat.CHAINS.get(actor);check(chain!=null,"sequence queued");float after=mob.m_21223_();
      PactGearCombat.CHAINS.put(actor,new PactGearCombat.Chain(chain.target(),chain.item(),chain.family(),chain.grade(),chain.remaining(),chain.per(),0L,chain.level(),chain.room(),chain.phase()));
      mob.f_19802_=0;PactGearCombat.tick(actor);
      check(mob.m_21223_()<after||!mob.m_6084_(),"second strike lands after interval");
     }
     int mana=Pact.n(actor,"mana");actor.m_8061_(EquipmentSlot.MAINHAND,TowerKit.make(stage,3,rarity));
     check(!PactGearCombat.cast(actor)&&Pact.n(actor,"mana")==mana,"swap cannot bypass cooldown");PactGearCombat.tick(actor);check(!PactGearCombat.CHAINS.containsKey(actor),"swap cancels chain");
     casts++;
    }finally{mob.m_146870_();ally.m_146870_();other.m_146870_();}
   }
   check(casts==38,"coverage");
   System.out.println("GEAR AFFIX FORGE PASS 288 RARITY ITEMS 40 ARMOR ITEMS 38 REAL CASTS");
  }catch(Throwable t){System.out.println("GEAR AFFIX FORGE FAIL"); t.printStackTrace();}
 }
}
