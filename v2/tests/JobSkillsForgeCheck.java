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
   check(PactSkillInfo.decode(PactJobCombat.detail(p,0)).name().equals("Ẩn trong kẽ tối"),"rank card uses the canonical job");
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
   int beforeCast=Star.now();Pact.cast(p,0);
   check(PactJobCombat.expiry(p,0)>=beforeCast+12&&PactJobCombat.expiry(p,0)<=Star.now()+12,"stealth authoritative cooldown matches 12 seconds");
   check(PactJobCombat.detail(p,0).contains("Hồi chiêu: 12 giây"),"tooltip reads the same cooldown");
   Pact.set(p,"hud",1);check(Integer.parseInt(PactWire.snapshot(p).split("\\n")[10])>=11,"bound hotbar reports the same deadline");
   check(Pact.n(p,"mana")==92&&PactJobCombat.cooldown(p,0)>0&&p.m_21124_(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","invisibility")))!=null,"learned shadow cast debits mana and starts cooldown");
   Pact.cast(p,0);check(Pact.n(p,"mana")==92,"cooldown does not debit mana");
   Pact.set(p,"career1.cd0",Star.now()-1);Pact.cast(p,0);check(Pact.n(p,"mana")==84,"same skill works again after expiry");
   check(PactJobCombat.buy(p,26,1,1).startsWith("Đã nâng"),"stealth rank two");
   var next=PactJobCombat.detail(p,0);
   check(next.contains("Mana: 8 → 7")&&next.contains("Hồi chiêu: 12 → 11 giây"),"rank two card predicts actual rank three changes");
   check(PactJobCombat.buy(p,26,1,2).startsWith("Đã nâng"),"stealth rank three");
   Pact.set(p,"career1.cd0",Star.now()-1);int rankThreeCast=Star.now();Pact.cast(p,0);
   check(Pact.n(p,"mana")==77&&PactJobCombat.expiry(p,0)>=rankThreeCast+11&&PactJobCombat.expiry(p,0)<=Star.now()+11,"rank three cast applies actual lower mana and cooldown");
   check(PactJobCombat.detail(p,0).contains("Hồi chiêu: 11 giây")&&!PactJobCombat.detail(p,0).contains("12 →"),"maximum rank displays actual values");
   check(Pact.n(p,Pact.preset(p)+5)==2,"legacy rank untouched");
   Pact.set(p,"fight",Star.now()+5);check(!PactJobCombat.bind(p,26,1,2),"no rebinding in combat");
   Isekai.set(p,"job",7);check(PactJobCombat.kit(p).id()==30&&PactJobCombat.rank(p,0)==0,"new profession does not inherit another profession spell");
   check(PactJobCombat.buy(p,30,2,0).startsWith("Đã học"),"knight opens defensive action");
   Pact.cast(p,1);
   level.setLevel(50);
   check(PactJobCombat.buy(p,30,4,0).startsWith("Đã học")&&PactJobCombat.buy(p,30,4,1).startsWith("Đã nâng"),"knight team shield bought to rank two");
   int beforeWard=Pact.n(p,"mana");Pact.cast(p,3);
   check(Pact.n(p,"mana")==beforeWard-21,"longer team ward pays its actual extra mana");
   check(p.m_21124_(net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","resistance")))!=null,"knight has a different defensive effect");
   Isekai.set(p,"job",3);check(PactJobCombat.rank(p,0)==3,"previous occupation allocation retained independently");
   System.out.println("JOB SKILLS FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("JOB SKILLS FORGE FAIL");}finally{Star.srv=previous;}
 }
 static void check(boolean yes,String reason){if(!yes)throw new AssertionError(reason);}
}
