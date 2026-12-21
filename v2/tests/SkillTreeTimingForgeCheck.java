package vn.isekai;

import java.util.*;
import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeTimingForgeCheck {
 static void test(boolean value,String failure){if(!value)throw new AssertionError(failure);}
 static ServerPlayer fake(MinecraftServer server,ServerLevel level,String name){
  return new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_5661_(Component line,boolean overlay){} // no socket, keep actual cast code
  };
 }
 static void tree(ServerPlayer p,int revision){
  int[] ranks=new int[PactTreeBalance.COUNT];
  for(int i=17;i<=23;i++)ranks[i]=1;ranks[24]=5;
  for(int i=117;i<159;i++)ranks[i]=1;
  for(int i=301;i<350;i++)ranks[i]=1;
  var nbt=new CompoundTag();nbt.m_128405_("highest",510);nbt.m_128405_("revision",revision);
  nbt.m_128359_("ranks",PactTreeTxn.encode(new PactTreeBalance.State(510,ranks,revision)));
  Isekai.data(p).m_128365_("skill_tree_400_v1",nbt);
  p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(100);
  Pact.set(p,"hud",1);
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  var srv=e.getServer();var level=srv.m_129783_();
  var p=fake(srv,level,"TreeTiming");
  var mob=(Mob)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft","zombie")).m_20615_(level);
  var oldServer=Star.srv;Star.srv=srv;int oldTick=Star.tick;boolean oldBusy=Pact.busy;
  try{
   double x=p.m_20185_(),y=p.m_20186_()+12,z=p.m_20189_();p.m_6034_(x,y,z);
   mob.m_6034_(x+2,y,z);
   test(level.m_7967_(mob),"live ordinary target added");
   test(Pact.targets(p,5).equals(List.of(mob)),"actual LOS target queried");
   Pact.busy=true;
   tree(p,1);Pact.set(p,"base",1);PactJobCombat.buy(p,0,1,0);Pact.set(p,"mana",100);
   // Fake clocks check precise early-admission and frame serializer logic without a wall-time race.
   int normal=Star.now()+3;
   Pact.set(p,"career1.cd0",normal);
   PactTreeCooldown.castDone(p,0,normal,true);
   long window=normal*1000L-1;
   test(!PactTreeCooldown.candidate(p,0,normal,normal*1000L-500),"never opens more than the configured window early");
   test(PactTreeCooldown.candidate(p,0,normal,window),"purchased recovery reaches exact legacy deadline earlier");
   test(PactTreeCooldown.hudCooldown(p,0,normal,1,window)==0,"HUD logic reports ready only with valid visible target");
   mob.m_19880_().add("tower");
   test(PactTreeCooldown.hudCooldown(p,0,normal,1,window)==1,"HUD keeps normal cooldown for disallowed target");
   mob.m_19880_().clear();
   tree(p,2);test(!PactTreeCooldown.candidate(p,0,normal,window),"reset revision invalidates earlier window");
   Pact.set(p,"career1.cd0",0);
   // Start a real cast, then wait for the earned early window without making the server depend on external time.
   float before=mob.m_21223_();Pact.cast(p,0);
   int first=Pact.n(p,"career1.cd0"), mana=Pact.n(p,"mana");
   test(first>Star.now()&&mana==92&&mob.m_21223_()<before,"ordinary cast granted exact original debit and hit");
   long target=first*1000L-30;
   while(System.currentTimeMillis()<target) Thread.sleep(Math.min(10,Math.max(1,target-System.currentTimeMillis())));
   mob.m_21153_(mob.m_21233_());mob.f_19802_=0;
   test(Star.now()<first&&PactTreeCooldown.candidate(p,0,first),"first cooldown actually still present");
   test(PactWire.snapshot(p).split("\n")[4].equals("0"),"real HUD frame serializes early readiness");
   Pact.cast(p,0);
   test(Pact.n(p,"mana")==84&&mob.m_21223_()<mob.m_21233_(),"actual early cast consumed mana and caused real damage");
   System.out.println("SKILL TREE RECOVERY HUD FORGE PASS");

   tree(p,3);Pact.set(p,"base",2);Pact.set(p,"job",4);PactJobCombat.buy(p,9,5,0);Pact.set(p,"mana",100);
   mob.m_21051_(Attributes.f_22276_).m_22100_(200);mob.m_21153_(200);
   for(int i=0;i<8;i++){
    PactFlow.charge(p);PactTreeCharge.begin(p,3,PactJobCombat.targets(p,PactJobCombat.kit(p).skills().get(4)));
    PactTreeCharge.landed(p,true,true);
   }
   // Insert another target by replacing the originally selected target's eligibility after charge.
   PactFlow.charge(p);PactTreeCharge.begin(p,3,PactJobCombat.targets(p,PactJobCombat.kit(p).skills().get(4)));
   Star.tick+=19;
   mob.m_19880_().add("tower");
   PactTreeCharge.pulse();
   test(PactFlow.charging.containsKey(Star.id(p))&&Pact.n(p,"mana")==100,"substitution couldn't consume early charge");
   mob.m_19880_().clear();
   // New eligible charge: age 18 still blocked, age 19 triggers exactly one original ultimate.
   mob.m_21153_(mob.m_21233_());mob.f_19802_=0;
   PactFlow.charge(p);PactTreeCharge.begin(p,3,PactJobCombat.targets(p,PactJobCombat.kit(p).skills().get(4)));
   Star.tick+=18;
   PactTreeCharge.pulse();
   test(PactFlow.charging.containsKey(Star.id(p))&&Pact.n(p,"mana")==100,"fully earned tempo never releases before tick 19");
   Star.tick++;PactTreeCharge.pulse();
   test(!PactFlow.charging.containsKey(Star.id(p))&&Pact.n(p,"mana")==58&&mob.m_21223_()<mob.m_21233_(),"exact normal ultimate path released one tick early, charged once and landed");
   PactTreeCharge.pulse();test(Pact.n(p,"mana")==58,"replayed tick does not double debit");

   // A subsequent default cast, without a full token, still releases at stock tick 20.
   Pact.set(p,"mana",100);Pact.set(p,"career1.cd4",0);mob.m_21153_(200);mob.f_19802_=0;
   PactFlow.charge(p);PactTreeCharge.begin(p,3,PactJobCombat.targets(p,PactJobCombat.kit(p).skills().get(4)));

   // The old update resolves connected players by UUID. Register only in its lookup map
   // for this simulated player, never in the broadcast/socket or login lists.
   var players=srv.m_6846_();
   var uuidField=Arrays.stream(net.minecraft.server.players.PlayerList.class.getDeclaredFields())
      .filter(f->f.getGenericType().getTypeName().contains("java.util.UUID, net.minecraft.server.level.ServerPlayer")).findFirst().orElseThrow();
   uuidField.setAccessible(true);
   @SuppressWarnings("unchecked") var byId=(Map<UUID,ServerPlayer>)uuidField.get(players);
   byId.put(Star.id(p),p);
   try{
    test(Star.find(Star.id(p))==p,"baseline stock update finds fixture");
    Star.tick+=19;PactTreeCharge.pulse();PactFlow.update();
    test(PactFlow.charging.containsKey(Star.id(p))&&Pact.n(p,"mana")==100,"no speed without full earned quantum");
    Star.tick++;PactTreeCharge.pulse();PactFlow.update();
    test(!PactFlow.charging.containsKey(Star.id(p))&&Pact.n(p,"mana")==58,"stock tick 20 still releases");
   }finally{byId.remove(Star.id(p),p);}

   System.out.println("SKILL TREE CAST SPEED FORGE PASS");
  }catch(Throwable err){err.printStackTrace();System.out.println("SKILL TREE TIMING FORGE FAIL");}
  finally{PactFlow.charging.remove(Star.id(p));Star.tick=oldTick;Pact.busy=oldBusy;Star.srv=oldServer;if(mob!=null)mob.m_146870_();}
 }
}
