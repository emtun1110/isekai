package vn.isekai;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeBalance.Stat.*;
/** Native server-authoritative reply versus real conditional gameplay math. */
@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeSummaryForgeCheck {
 static void ck(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static double row(PactTreeReply r,PactTreeBalance.Stat stat){return PactTreeSummary.rows(r).stream().filter(x->x.stat()==stat).findFirst().orElseThrow().percent();}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  var server=event.getServer();var world=server.m_129783_();var player=GearFreeCastForgeCheck.player(server,new GearFreeCastForgeCheck.Wire(),"TreeSummaryProbe");
  var old=Star.srv;net.minecraft.world.entity.Mob mob=null;
  try{
   Star.srv=server;double x=world.m_220360_().m_123341_()+.5,z=world.m_220360_().m_123343_()+.5;
   player.m_7678_(x,309,z,0,0);
   int[] ranks=new int[PactTreeBalance.COUNT];for(int id=1;id<ranks.length;id++)ranks[id]=1;
   var state=new PactTreeBalance.State(4000,ranks,1);
   var tree=new CompoundTag();tree.m_128405_("highest",4000);tree.m_128405_("revision",1);tree.m_128359_("ranks",PactTreeTxn.encode(state));Isekai.data(player).m_128365_("skill_tree_400_v1",tree);
   var reply=PactTreeReply.parse(PactTreeServer.handleAt(player,PactTreeTxn.VIEW,0,0,0,1,System.nanoTime()),1);
   ck(reply!=null&&PactTreeSummary.rows(reply).size()==28,"actual server reply and all UI rows");
   double hp=row(reply,MAX_HEALTH),damage=row(reply,DAMAGE);ck(hp>0&&damage>0,"nontrivial tree bonuses");
   mob=GearFreeCastForgeCheck.target(world,x,309,z+3);
   float before=player.m_21233_();player.m_21153_(before-2);float current=player.m_21223_();
   PactTreeRemaining.hostileHit(new LivingHurtEvent(player,player.m_269291_().m_269333_(mob),1f));
   ck(Math.abs(player.m_21233_()-before*(1+hp/100))<.002&&player.m_21223_()==current,"displayed HP equals actual temporary max-HP gain without healing");
   var hit=new LivingHurtEvent(mob,player.m_269291_().m_269075_(player),100f);PactTreeEffects.scale(hit);
   ck(Math.abs(hit.getAmount()-100*(1+damage/100))<.002,"displayed damage equals eligible real melee modifier");
   System.out.println("SKILL TREE SUMMARY NATIVE FORGE PASS HP "+hp+"% damage "+damage+"%");
  }catch(Throwable ex){System.out.println("SKILL TREE SUMMARY NATIVE FORGE FAIL");ex.printStackTrace();}
  finally{if(mob!=null)mob.m_146870_();Star.srv=old;}
 }
}
