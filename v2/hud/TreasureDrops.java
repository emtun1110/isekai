package vn.isekai;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class TreasureDrops {
 static final String NATURAL="ikTreasureNatural0323",ROLLED="ikTreasureRolled0323";
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void spawn(MobSpawnEvent.FinalizeSpawn e){
  if(e.getSpawnType()!=MobSpawnType.NATURAL||!(e.getEntity() instanceof Enemy)||PactWild.protectedMob(e.getEntity()))return;
  if(e.getEntity().m_9236_() instanceof ServerLevel l&&l==l.m_7654_().m_129783_())e.getEntity().getPersistentData().m_128379_(NATURAL,true);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void death(LivingDeathEvent e){
  var mob=e.getEntity();var d=mob.getPersistentData();
  if(!(mob.m_9236_() instanceof ServerLevel l)||l!=l.m_7654_().m_129783_()||!(mob instanceof Enemy)||PactWild.protectedMob(mob)||d.m_128471_(ROLLED))return;
  if(!(e.getSource().m_7639_() instanceof ServerPlayer p)||p.f_8906_==null||p instanceof net.minecraftforge.common.util.FakePlayer||!PactWildEvents.eligible(p)||p.m_284548_()!=l||p.m_20280_(mob)>4096)return;
  boolean event=mob.m_19880_().contains(PactWildEvents.BOSS)&&PactWild.managed(mob);
  if(!event&&!d.m_128471_(NATURAL))return;
  d.m_128379_(ROLLED,true);
  if(event&&d.m_128403_(PactWorldDirector.EVENT))return; // new roaming leader is awarded once by the contribution path
  if(event)PactTreasure.earnedDrop(p,mob,"event:boss:"+mob.m_20148_(),"boss");
  else if(TreasureSourceRules.monster(true,ThreadLocalRandom.current().nextInt(TreasureSourceRules.MONSTER_ROLL_BOUND)))
   PactTreasure.earnedDrop(p,mob,"monster:"+mob.m_20148_(),"monster");
 }
 @SubscribeEvent public static void pickup(net.minecraftforge.event.entity.player.EntityItemPickupEvent event){
  var x=event.getItem().m_32055_();
  if(TreasureToken.is(x)&&TreasureToken.id(x,event.getEntity().m_20148_())==null)event.setCanceled(true);
 }
 private TreasureDrops(){}
}
