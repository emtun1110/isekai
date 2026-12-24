package vn.isekai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.champions.common.capability.ChampionCapability;
import top.theillusivec4.champions.common.rank.RankManager;
import top.theillusivec4.champions.common.util.ChampionBuilder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import java.util.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class MobLevelForgeCheck {
 static void require(boolean ok,String detail){if(!ok)throw new AssertionError(detail);}
 static void join(Zombie z,ServerLevel l){MinecraftForge.EVENT_BUS.post(new EntityJoinLevelEvent(z,l));}
 @SubscribeEvent public static void check(ServerStartedEvent e){
   try {
     var l=e.getServer().m_129783_();
     var z=new Zombie(l);
     z.getPersistentData().m_128405_("rpgleveling_level",10);
     z.getPersistentData().m_128405_("ikWildStars",0);
     z.m_6593_(Component.m_237113_("Tên thử"));
     float hp=z.m_21233_();
     double damage=z.m_21133_(Attributes.f_22281_);
     z.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
     ChampionCapability.getCapability(z).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
     join(z,l);
     require(z.m_7755_().getString().equals("[Lv.10] Tên thử"),"missing or incorrect level label: "+z.m_7755_().getString());
     require(z.m_21233_()>hp&&z.m_21133_(Attributes.f_22281_)>damage,"level 10 failed to scale");
     float after=z.m_21233_(); double attack=z.m_21133_(Attributes.f_22281_);
     z.m_21153_(after/2);
     join(z,l);
     require(z.m_21233_()==after&&z.m_21133_(Attributes.f_22281_)==attack&&z.m_21223_()==after/2,"join duplicated or healed");
     require(z.m_7755_().getString().equals("[Lv.10] Tên thử"),"duplicate prefix");
     var first=new Zombie(l);
     first.getPersistentData().m_128405_("rpgleveling_level",1);
     first.getPersistentData().m_128405_("ikWildStars",0);
     join(first,l);
     require(first.m_21233_()==hp&&first.m_21133_(Attributes.f_22281_)==damage,"level 1 altered");
     require(first.m_7755_().getString().startsWith("[Lv.1] "),"level 1 unlabeled");
     var elite=new Zombie(l);
     elite.getPersistentData().m_128405_("rpgleveling_level",10);
     elite.getPersistentData().m_128405_("ikWildStars",5);
     var preset=new net.minecraft.nbt.CompoundTag();
     preset.m_128405_("tier",5);
     var affixes=new net.minecraft.nbt.CompoundTag();
     affixes.m_128405_("count",0);preset.m_128365_("affixes",affixes);
     elite.getPersistentData().m_128365_("ChampionsData",preset);
     elite.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
     // Actual legacy saved capability and permanent Champions growth.
     var oldChampion=ChampionCapability.getCapability(elite).resolve().orElseThrow();
     var rank=RankManager.getRank(5);
     oldChampion.getServer().setRank(rank);
     ChampionBuilder.applyGrowth(oldChampion,rank.getGrowthFactor());
     elite.m_21153_(elite.m_21233_()/2);
     var movement=elite.m_21051_(Attributes.f_22279_);
     var hasty=UUID.fromString("28c606d8-9fdf-40b4-9a02-dca3ec1adb5a");
     movement.m_22125_(new AttributeModifier(hasty,"Hasty affix",.02,AttributeModifier.Operation.ADDITION));
     join(elite,l);
     require(elite.m_7755_().getString().startsWith("[Lv.10] ★★★★★ "),"five star name");
     require(elite.m_21233_()>after,"independent star growth");
     require(Math.abs(elite.m_21223_()-elite.m_21233_()/2)<.01,"legacy health fraction");
     require(oldChampion.getServer().getRank().orElseThrow().getTier()==0&&oldChampion.getServer().getAffixes().isEmpty()&&
       !elite.getPersistentData().m_128441_("ChampionsData")&&movement.m_22111_(hasty)==null,"star Champion cleanup");
     for(var a:net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValues()){
       var attr=elite.m_21051_(a);
       if(attr!=null)require(attr.m_22122_().stream().noneMatch(m->m.m_22214_().startsWith("champions:")),"legacy Champion modifiers remain");
     }
     // Explicit predetermined Champion on ordinary mob: star-0 only, effective
     // health/damage higher than an equivalent non-Champion, then persist once.
     var ordinary=new Zombie(l);
     ordinary.getPersistentData().m_128405_("rpgleveling_level",10);
     ordinary.getPersistentData().m_128405_(PactWild.STAR,0);
     ordinary.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
     ordinary.getPersistentData().m_128365_("ChampionsData",preset);
     join(ordinary,l);
     var ordinaryChampion=ChampionCapability.getCapability(ordinary).resolve().orElseThrow();
     require(ordinaryChampion.getServer().getRank().orElseThrow().getTier()==5,"ordinary cannot be Champion");
     require(ordinary.m_21233_()>after&&ordinary.m_21133_(Attributes.f_22281_)>attack,"ordinary Champion stats");
     float ordinaryHp=ordinary.m_21233_();double ordinaryAttack=ordinary.m_21133_(Attributes.f_22281_);
     join(ordinary,l);
     require(ordinary.m_21233_()==ordinaryHp&&ordinary.m_21133_(Attributes.f_22281_)==ordinaryAttack,"ordinary duplicate growth");
     // Use Forge ServerPlayer capabilities and actual proximity, not only a
     // pure numeric model; one to five players, closest veteran wins.
     var candidate=new Zombie(l);
     candidate.m_7678_(0,120,0,0,0);
     var players=new ArrayList<net.minecraft.server.level.ServerPlayer>();
     for(int n=0;n<5;n++){
       var p=Upgrade222Evolution.probe(e.getServer());
       p.m_7678_(100+n*10,120,0,0,0);
       p.getCapability(com.rpgleveling.player.PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow().setLevel(n==0?500:1);
       players.add(p);
       require(PactWild.reference(candidate,players)==500,"closest veteran diluted among "+(n+1));
     }
     candidate.getPersistentData().m_128405_("rpgleveling_level",1);
     candidate.getPersistentData().m_128405_(PactWild.STAR,0);
     require(PactWild.resolvePending(candidate,0,500)&&candidate.getPersistentData().m_128451_("rpgleveling_level")>=450,"loaded level 1 migration");
     PactWild.scale(l,candidate);
     require(candidate.m_21233_()>after&&candidate.m_21133_(Attributes.f_22281_)>attack&&
       candidate.m_21133_(Attributes.f_22284_)>z.m_21133_(Attributes.f_22284_),"high level actual attrs");
     require(!PactWild.resolvePending(candidate,0,1),"assigned level rerolled");
     float highHp=0;double highArmor=0;
     for(int star=0;star<=5;star++){
       var high=new Zombie(l);
       high.getPersistentData().m_128405_("rpgleveling_level",500);
       high.getPersistentData().m_128405_(PactWild.STAR,star);
       high.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
       if(star==0)ChampionCapability.getCapability(high).ifPresent(c->c.getServer().setRank(RankManager.getEmptyRank()));
       join(high,l);
       require(high.m_21233_()>highHp&&high.m_21133_(Attributes.f_22284_)>highArmor,"advanced stars flattened at "+star);
       highHp=high.m_21233_();highArmor=high.m_21133_(Attributes.f_22284_);
     }
     for(int star=1;star<=5;star++){
       var individual=new Zombie(l);
       individual.getPersistentData().m_128405_("rpgleveling_level",50);
       individual.getPersistentData().m_128405_(PactWild.STAR,star);
       individual.getPersistentData().m_128379_(PactWild.LEVEL_FINAL,true);
       join(individual,l);
       var cap=ChampionCapability.getCapability(individual).resolve().orElseThrow();
       require(cap.getServer().getRank().orElseThrow().getTier()==0,"star "+star+" acquired Champion");
       require(individual.m_21233_()>after,"star "+star+" has independent stats");
     }
     // Reload the same entity's data, preserving both the attribute modifiers and health.
     var save=elite.m_20240_(new net.minecraft.nbt.CompoundTag());
     var loaded=new Zombie(l);
     loaded.m_20258_(save);
     float eliteHp=loaded.m_21233_();
     double eliteDamage=loaded.m_21133_(Attributes.f_22281_);
     join(loaded,l);
     require(loaded.m_21233_()==eliteHp&&loaded.m_21133_(Attributes.f_22281_)==eliteDamage,"reloaded scaling duplicated");
     var protectedMob=new Zombie(l);
     protectedMob.getPersistentData().m_128405_("rpgleveling_level",10);
     protectedMob.getPersistentData().m_128405_("ikWildStars",5);
     protectedMob.m_19880_().add("ik_npc");
     join(protectedMob,l);
     require(protectedMob.m_21233_()==hp&&protectedMob.m_7770_()==null,"protected mob altered");
     var tower=Isekai.tower(e.getServer());
     require(tower!=null,"tower missing");
     for(int floor:new int[]{2,5,36,80,1001,2500}){
       var room=new Isekai.Room(7,new Stage(java.math.BigInteger.valueOf(floor),false,false),false);
       Isekai.at(tower,room,"forceload add ~-25 ~-25 ~25 ~25");
       try{
         require(new ArenaCache().prepare(tower,room),"arena preparation");
         var foe=new Zombie(tower);
         foe.m_19880_().add("ik_foe");
         foe.getPersistentData().m_128379_("rpgleveling_no_scale",true);
         foe.m_19880_().add("ik_room_"+room.id);
         foe.m_6593_(Component.m_237113_("Quái thử"));
         foe.m_7678_(room.x+.5,80,.5,0,0);
         float max=foe.m_21233_();
         require(tower.m_7967_(foe),"spawn tower test");
         try{
           // Tick uses the same room with empty participants to verify loaded foes.
           PactTowerVariety.tick(tower,room,java.util.List.of());
           require(foe.m_7755_().getString().equals("[Lv."+floor+"] Quái thử"),"tower level "+floor+": "+foe.m_7755_().getString());
           require(foe.m_21233_()==max,"tower HP changed");
           PactTowerVariety.tick(tower,room,java.util.List.of());
           require(foe.m_7755_().getString().equals("[Lv."+floor+"] Quái thử"),"tower prefix duplicated");
         }finally{foe.m_146870_();}
       }finally{Isekai.clean(tower,room);Isekai.at(tower,room,"forceload remove ~-25 ~-25 ~25 ~25");}
     }
     WildRangedForgeCheck.verify(e.getServer());
     WildRangedForgeCheckExpanded.verify(e.getServer());
     System.out.println("MOB LEVEL FORGE PASS");
   }catch(Throwable t){System.out.println("MOB LEVEL FORGE FAIL");t.printStackTrace();}
 }
}
