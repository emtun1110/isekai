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
     join(elite,l);
     require(elite.m_7755_().getString().startsWith("[Lv.10] ★★★★★ "),"five star name");
     require(elite.m_21233_()>after,"Champion and level bonuses coexist");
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
     System.out.println("MOB LEVEL FORGE PASS");
   }catch(Throwable t){System.out.println("MOB LEVEL FORGE FAIL");t.printStackTrace();}
 }
}
