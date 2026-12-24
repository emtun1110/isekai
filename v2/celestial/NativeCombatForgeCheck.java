package vn.isekai;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class NativeCombatForgeCheck {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static final String[] IDS={"minecraft:diamond_axe","simplyswords:magiblade","cataclysm:tidal_claws","aquaculture:diamond_fillet_knife","cataclysm:gauntlet_of_bulwark","cataclysm:the_annihilator","cataclysm:laser_gatling","simplyswords:frostfall","cataclysm:meat_shredder","simplyswords:livyatan","farmersdelight:skillet","minecraft:diamond_sword","cataclysm:astrape","irons_spellbooks:cinderous_soulcaller"};
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var server=e.getServer();var w=server.m_129783_();var p=new ServerPlayer(server,w,new GameProfile(UUID.randomUUID(),"CelestialNativeProbe"));
  var mob=new Zombie(w);p.m_7678_(0,309,0,0,0);mob.m_7678_(0,309,3,180,0);var groups=new HashSet<String>();
  try{
   for(String id:IDS){
    var item=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)));ck(!item.m_41619_(),id);String group=PactGearAffixes.extraGroup(item);ck(groups.add(group)&&CelestialCombatProfile.eligible(group),"exact "+id+" / "+group);
    PactGearAffixes.ensure(item);p.m_8061_(EquipmentSlot.MAINHAND,item);var before=item.m_41739_(new net.minecraft.nbt.CompoundTag());
    PactGearAffixes.EXTRA_COMBOS.remove(p);var event=new LivingHurtEvent(mob,p.m_269291_().m_269075_(p),10);PactGearAffixes.damage(event);
    var c=PactGearAffixes.EXTRA_COMBOS.get(p);ck(c!=null&&c.group().equals(group)&&c.count()==1,"native direct hook "+id);
    ck(Float.isFinite(event.getAmount())&&event.getAmount()>0,"finite damage "+id);ck(before.equals(item.m_41739_(new net.minecraft.nbt.CompoundTag())),"old stack unchanged "+id);
    var copy=item.m_41777_();copy.m_41784_().m_128405_("CustomModelData",1);ck(PactAppraisal.price(item,1)==PactAppraisal.price(copy,1),"cosmetic not priced "+id);
   }
   var invalid=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:diamond_axe")));invalid.m_41784_().m_128405_("vtGear",1);invalid.m_41784_().m_128405_("vtGrade",5);ck(PactGearAffixes.extraGroup(invalid).isEmpty(),"incompatible tower excluded");
   var chapter=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:netherite_sword")));chapter.m_41784_().m_128405_("skyBlade020",500);ck(PactGearAffixes.extraGroup(chapter).isEmpty(),"chapter award excluded");
   System.out.println("CELESTIAL NATIVE FORGE PASS: "+groups.size()+" families; direct damage hook, saved item data, equal cosmetic appraisal, protected items");
  }finally{PactGearAffixes.EXTRA_COMBOS.remove(p);PactGearAffixes.COMBOS.remove(p);mob.m_146870_();}
 }
}
