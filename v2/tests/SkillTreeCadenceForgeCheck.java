package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeCadenceForgeCheck {
 static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var server=e.getServer();var level=server.m_129783_();
   var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"TreeCadence"));
   var other=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"TreeOther"));
   var target=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","zombie")).m_20615_(level);
   p.m_6853_(true);p.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft","iron_sword"))));
   p.m_21051_(Attributes.f_22283_).m_22100_(1.6);
   var field=LivingEntity.class.getDeclaredField("f_20922_");field.setAccessible(true);
   int[] ranks=new int[PactTreeBalance.COUNT];
   for(int i=63;i<69;i++)ranks[i]=1;
   for(int i=236;i<243;i++)ranks[i]=1;
   var save=new CompoundTag();save.m_128405_("highest",600);save.m_128405_("revision",1);
   save.m_128359_("ranks",PactTreeTxn.encode(new PactTreeBalance.State(600,ranks,1)));
   Isekai.data(p).m_128365_("skill_tree_400_v1",save);
   check(p.m_20096_()&&PactTreeCadence.swingTarget(p,target),"grounded natural PvE only");
   var damage=p.m_269291_().m_269075_(p);
   for(int i=0;i<18;i++){
    field.setInt(p,30);
    MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p,target));
    var hurt=new LivingHurtEvent(target,damage,5f);PactTreeCadence.recover(hurt);
    check(hurt.getAmount()==5f,"fully charged swings gain no instant extra");
    PactTreeCadence.accept(new LivingDamageEvent(target,damage,5f));
   }
   field.setInt(p,11);
   check(p.m_36403_(.5f)>.90f&&p.m_36403_(.5f)<1,"real near-ready sword charge");
   MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p,target));
   var first=new LivingHurtEvent(target,damage,5f);PactTreeCadence.recover(first);
   check(first.getAmount()>5&&first.getAmount()<5.75,"earned PvE cadence restores missing component");
   var replay=new LivingHurtEvent(target,damage,5f);PactTreeCadence.recover(replay);
   check(replay.getAmount()==5,"one hit per accepted swing marker");
   MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p,other));
   var pvp=new LivingHurtEvent(other,damage,5f);PactTreeCadence.recover(pvp);
   check(pvp.getAmount()==5,"no player damage adaptation");
   System.out.println("SKILL TREE CADENCE FORGE PASS");
  }catch(Throwable fail){fail.printStackTrace();System.out.println("SKILL TREE CADENCE FORGE FAIL");}
 }
}
