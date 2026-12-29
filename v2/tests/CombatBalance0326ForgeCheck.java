package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.core.BlockPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.rpgleveling.player.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class CombatBalance0326ForgeCheck {
 static final ArrayList<ServerPlayer> players=new ArrayList<>();
 static ServerLevel level; static Zombie mob; static ChunkPos held; static int ticks,x,z; static boolean done;
 static final TicketType<Long> TICKET=TicketType.m_9462_("qa_combat_balance_0326",Long::compare);
 static void check(boolean yes,String text){if(!yes)throw new AssertionError(text);}
 static PlayerLevelData data(ServerPlayer p){return p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).resolve().orElseThrow();}
 static BigInteger asc(ServerPlayer p){var b=Isekai.book(p);return Ascension.total(b.read("ascN")).add(b.read("ascXP"));}
 @SubscribeEvent public static void beginCombatBalance0326(ServerStartedEvent e){
  try{
   var s=e.getServer();level=s.m_129783_();var pos=level.m_220360_();x=((pos.m_123341_()>>4)<<4)+5;z=((pos.m_123343_()>>4)<<4)+5;
   held=new ChunkPos(x>>4,z>>4);level.m_7726_().m_8387_(TICKET,held,2,326L);level.m_6325_(x>>4,z>>4);
   for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){level.m_7731_(new BlockPos(x+i,308,z+j),Island.block("stone"),3);level.m_7731_(new BlockPos(x+i,313,z+j),Island.block("stone"),3);}
   for(int i=0;i<4;i++){
    var p=GearCooldownForgeCheck.player(s,new UUID(3262026,490+i));p.m_143403_(GameType.SURVIVAL);
    data(p).setLevel(500);var b=Isekai.book(p);b.save("rpg500",BigInteger.ONE);b.save("asc",BigInteger.ONE);b.save("ascN",BigInteger.valueOf(12));b.save("ascXP",BigInteger.ZERO);
    p.m_7678_(x+.5+i,309,z+.5,0,0);players.add(p);
   }
   System.out.println("COMBAT BALANCE 0326 FORGE START");
  }catch(Throwable t){t.printStackTrace();System.out.println("COMBAT BALANCE 0326 FORGE FAIL "+t);finish();}
 }
 static void finish(){done=true;if(mob!=null)mob.m_146870_();if(held!=null)level.m_7726_().m_8438_(TICKET,held,2,326L);}
 @SubscribeEvent public static void tickCombatBalance0326(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||done||level==null)return;
  try{
   ticks++;
   if(ticks==40){
    mob=new Zombie(level);mob.m_7678_(x+.5,309,z+.5,0,0);mob.m_21530_();mob.m_21557_(true);
    var tag=mob.getPersistentData();tag.m_128405_("rpgleveling_level",500);tag.m_128405_(PactWild.STAR,0);tag.m_128379_(PactWild.LEVEL_FINAL,true);
    check(level.m_7967_(mob)&&PactWild.managed(mob),"native managed zombie");
   }
   if(ticks==80||ticks==120){
    var p=players.get(ticks==80?0:1);float before=mob.m_21223_();
    level.m_6907_().addAll(players);
    try{check(mob.m_6469_(p.m_269291_().m_269075_(p),15)&&mob.m_6084_()&&mob.m_21223_()<before,"native nonlethal attack");}finally{level.m_6907_().removeAll(players);}
   }
   if(ticks==140){
    var a=players.get(0);a.m_21153_(a.m_21233_()-8);level.m_6907_().addAll(players);
    try{PactJobCombat.wildHeal(players.get(2),a,6);}finally{level.m_6907_().removeAll(players);}
   }
   if(ticks!=180)return;
   check(PactWild.Contributions.load(mob).size()==3,"exact attackers and healer");
   double[] xp=new double[4];BigInteger[] asc=new BigInteger[4];
   for(int i=0;i<4;i++){xp[i]=data(players.get(i)).getXp();asc[i]=asc(players.get(i));}
   level.m_6907_().addAll(players);
   try{
    var killer=players.get(0);
    var weights=new HashMap<UUID,Double>(PactWild.Contributions.load(mob));
    weights.merge(killer.m_20148_(),(double)mob.m_21223_(),Double::sum);
    var nominal=PactMobXp.shares(PactWild.xpBoostPool(mob,0,PactWild.reward(
      com.rpgleveling.config.PlayerConfig.XP_KILL_BASE.get(),com.rpgleveling.config.PlayerConfig.XP_PER_MOB_LEVEL.get(),
      500,0,PactWild.xpSpecies(mob,0),1)),weights,killer.m_20148_());
    var expected=players.stream().map(p->PactMobXp.award(nominal.getOrDefault(p.m_20148_(),0),500,PactTowerXp.playerLevel(p),PactMobXp.participation(weights,p.m_20148_()))).toList();
    check(mob.m_6469_(killer.m_269291_().m_269075_(killer),mob.m_21233_()*12)&&!mob.m_6084_()&&mob.getPersistentData().m_128471_(PactWild.PAID),"actual native kill, managed payout");
    var shares=new ArrayList<Integer>();var ascShares=new ArrayList<Integer>();
    for(int i=0;i<4;i++){shares.add((int)(data(players.get(i)).getXp()-xp[i]));ascShares.add(asc(players.get(i)).subtract(asc[i]).intValueExact());}
    check(shares.stream().mapToInt(Integer::intValue).sum()==0&&ascShares.equals(expected),"one difficulty-scaled post-cap XP pool XP="+shares+" Asc="+ascShares+" expected="+expected);
    check(ascShares.get(1)>0&&ascShares.get(2)>0,"meaningful attack/healer proportional contribution");
    check(shares.get(3)==0&&ascShares.get(3)==0,"no nearby idle payout");
    PactWild.ascensionKill(killer,75,new net.minecraftforge.event.entity.living.LivingDeathEvent(mob,killer.m_269291_().m_269075_(killer)));
    for(int i=0;i<4;i++)check(asc(players.get(i)).subtract(asc[i]).intValueExact()==ascShares.get(i),"same death Ascension retry idempotent");
    System.out.println("COMBAT BALANCE 0326 FORGE PASS XP="+shares+" Ascension="+ascShares);
   }finally{level.m_6907_().removeAll(players);finish();}
  }catch(Throwable t){t.printStackTrace();System.out.println("COMBAT BALANCE 0326 FORGE FAIL "+t);finish();}
 }
}
