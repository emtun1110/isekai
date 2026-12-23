package vn.isekai;
import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class JobSkillsForgeCheck {
 @SubscribeEvent public static void run(ServerStartedEvent event){
  var previous=Star.srv;
  try{
   var server=event.getServer();Star.srv=server;
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"CareerProbe")){
    @Override public void m_5661_(net.minecraft.network.chat.Component line,boolean overlay){}
   };
   var level=p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new);
   level.setLevel(29);Isekai.set(p,"job",3);Isekai.set(p,"floor",15);
   Pact.set(p,"base",1);Pact.set(p,"job",1);Pact.set(p,Pact.preset(p)+5,2);
   check(PactJobCombat.kit(p).id()==26&&PactJobCombat.skillRole(p).equals("Ảnh sát"),"the displayed Journey profession overrides the legacy Pact job");
   check(PactSkillInfo.decode(PactJobCombat.detail(p,0)).name().equals("Ẩn Thân"),"rank card uses the canonical job");
   Pact.set(p,"mana",100);int total=PactJobCombat.spare(p);
   check(PactJobCombat.buy(p,26,1,0).startsWith("Đã học"),"buy selected job");
   check(PactJobCombat.spare(p)==total-1,"spent actual SP once");
   check(!PactJobCombat.buy(p,26,1,0).startsWith("Đã")&&PactJobCombat.spare(p)==total-1,"duplicate quote");
   check(!PactJobCombat.buy(p,12,1,0).startsWith("Đã")&&!PactJobCombat.buy(p,26,5,0).startsWith("Đã"),"foreign and level gates");
   check(PactJobCombat.bind(p,26,1,4)&&PactJobCombat.bound(p,3)==1&&PactJobCombat.bound(p,0)==4,"learned skill swaps instead of duplicating");
   check(!PactJobCombat.bind(p,26,5,2)&&!PactJobCombat.bind(p,25,1,2),"ultimate and foreign skill not bindable");
   Isekai.set(p,"floor",60);
   check(PactJobCombat.kit(p).id()==26&&PactJobCombat.rank(p,0)==1,"profession title advance did not clear rank");
   Isekai.set(p,"floor",15);
   var movement=p.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22279_);double baseSpeed=movement.m_22135_();
   Pact.cast(p,0);
   check(Pact.n(p,"mana")==80&&PactShadowVeil.active(p)&&PactJobCombat.cooldown(p,0)==0,"veil debits only once and does not recharge while hidden");
   check(Math.abs(movement.m_22135_()/baseSpeed-1.15)<1e-6,"veil temporary speed boost");
   var attack=new net.minecraftforge.event.entity.living.LivingAttackEvent(p,p.m_269291_().m_269075_(p),5);
   PactShadowVeil.outgoing(attack);check(attack.isCanceled(),"veil incoming damage immunity");
   check(PactJobCombat.detail(p,0).contains("Thời gian ẩn: 4 → 5 giây")&&PactJobCombat.detail(p,0).contains("Hồi chiêu gốc: 20 → 19 giây"),"next rank preview");
   Pact.cast(p,0);
   check(!PactShadowVeil.active(p)&&Pact.n(p,"mana")==80&&PactJobCombat.cooldown(p,0)==20,"manual reveal charges no mana and starts cooldown");
   check(Math.abs(movement.m_22135_()-baseSpeed)<1e-6,"veil removes temporary modifier");
   Pact.cast(p,0);check(Pact.n(p,"mana")==80,"cooldown does not debit mana");
   Pact.set(p,"hud",1);check(Integer.parseInt(PactWire.snapshot(p).split("\n")[10])>=15,"bound hotbar reports the same deadline");
   check(!PactJobCombat.buy(p,26,1,2).startsWith("Đã nâng"),"stale quote rejected");
   level.setLevel(60);
   check(PactJobCombat.buy(p,26,1,1).startsWith("Đã nâng")&&PactJobCombat.buy(p,26,1,2).startsWith("Đã nâng"),"ten-rank pilot opens actual SP tiers");
   check(PactJobCombat.detail(p,0).contains("Hồi chiêu gốc: 18 → 17 giây"),"rank three previews rank four");
   check(PactJobCombat.manaCap(p)==105,"max mana grows with character level");
   check(Pact.n(p,Pact.preset(p)+5)==2,"legacy rank untouched");
   Pact.set(p,"fight",Star.now()+5);check(!PactJobCombat.bind(p,26,1,2),"no rebinding in combat");
   Isekai.set(p,"job",7);check(PactJobCombat.kit(p).id()==30&&PactJobCombat.rank(p,0)==0,"new profession does not inherit another profession spell");
   String oldPrefix=PactJobCombat.prefix(p,PactJobCombat.kit(p));
   Pact.set(p,oldPrefix+"r0",3); // untouched .3.2 legacy non-shadow save: rank 3 cost 4.
   check(PactJobCombat.spare(p)==56&&PactJobCombat.active(p,0),"legacy rank and actual four SP preserved");
   check(PactJobCombat.buy(p,30,1,3).startsWith("Đã nâng")&&PactJobCombat.spare(p)==41,"new rank adds only 15 SP");
   check(PactJobCombat.buy(p,30,2,0).startsWith("Đã học"),"knight opens defensive action");
   Pact.cast(p,1);
   level.setLevel(150);
   check(PactJobCombat.buy(p,30,4,0).startsWith("Đã học")&&PactJobCombat.buy(p,30,4,1).startsWith("Đã nâng"),"knight team shield bought to rank two");
   Pact.set(p,"mana",100);int beforeWard=Pact.n(p,"mana");Pact.cast(p,3);
   check(Pact.n(p,"mana")==beforeWard-PactJobCombat.kit(p).skills().get(3).stats(2).mana(),"longer team ward pays its actual extra mana");
   check(p.m_21124_(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","resistance")))!=null,"knight has a different defensive effect");
   Isekai.set(p,"job",3);check(PactJobCombat.rank(p,0)==3,"previous occupation allocation retained independently");
   PartyJobForgeCheck.run(server);
   Upgrade222Evolution.run(server);
   ShadowMarkForgeCheck.run(server);
   CareerCombatForgeCheck.run(server);
   System.out.println("JOB SKILLS FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("JOB SKILLS FORGE FAIL");}finally{Star.srv=previous;}
 }
 static void check(boolean yes,String reason){if(!yes)throw new AssertionError(reason);}
}
