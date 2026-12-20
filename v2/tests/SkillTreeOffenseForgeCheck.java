package vn.isekai;
import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeOffenseForgeCheck {
 static void verify(boolean test,String msg){if(!test)throw new AssertionError(msg);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   var server=event.getServer();var level=server.m_129783_();
   var player=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"SkillTreeCritProbe"));
   var opposing=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"SkillTreeOther"));
   var zombie=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","zombie")).m_20615_(level);
   verify(zombie!=null,"ordinary PvE entity fixture");
   var sword=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft","iron_sword"));
   player.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(sword));
   var charge=LivingEntity.class.getDeclaredField("f_20922_");
   charge.setAccessible(true);
   charge.setInt(player,60);
   verify(player.m_36403_(.5f)>.9f,"test models a charged swing");
   int[] ranks=new int[PactTreeBalance.COUNT];
   ranks[1]=ranks[45]=ranks[51]=ranks[57]=ranks[69]=1;
   var tree=new CompoundTag();
   tree.m_128405_("highest",510);tree.m_128405_("revision",1);
   tree.m_128359_("ranks",PactTreeTxn.encode(new PactTreeBalance.State(510,ranks,1)));
   Isekai.data(player).m_128365_("skill_tree_400_v1",tree);
   MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(player,zombie));
   var natural=new CriticalHitEvent(player,zombie,1.5f,true);
   MinecraftForge.EVENT_BUS.post(natural);
   verify(natural.getDamageModifier()>1.5f&&natural.getDamageModifier()<1.502f,"natural Forge crit is modified exactly once");
   var replay=new CriticalHitEvent(player,zombie,1.5f,true);
   MinecraftForge.EVENT_BUS.post(replay);verify(replay.getDamageModifier()==1.5f,"replay cannot grant twice");
   MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(player,zombie));
   var wrong=new CriticalHitEvent(player,opposing,1.5f,true);
   MinecraftForge.EVENT_BUS.post(wrong);verify(wrong.getDamageModifier()==1.5f,"target swap/PvP can't inherit a PvE swing");
   zombie.m_19880_().add("awake5");
   var previous=Star.wild;
   try{
    Star.wild=zombie;
    var worldBoss=new LivingHurtEvent(zombie,player.m_269291_().m_269075_(player),3);
    PactTreeOffense.damage(worldBoss);
    verify(worldBoss.getAmount()>3f,"exact Star.wild can receive boss-only contribution");
    Star.wild=null;
    var nonTarget=new LivingHurtEvent(zombie,player.m_269291_().m_269075_(player),3);
    PactTreeOffense.damage(nonTarget);verify(nonTarget.getAmount()==3f,"other tagged mobs are excluded");
   }finally{Star.wild=previous;}
   System.out.println("SKILL TREE OFFENSE FORGE PASS");
  }catch(Throwable e){e.printStackTrace();System.out.println("SKILL TREE OFFENSE FORGE FAIL");}
 }
}
