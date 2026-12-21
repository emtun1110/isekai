package vn.isekai;

import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillBindingForgeCheck {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 @SubscribeEvent public static void run(ServerStartedEvent e){
  try{
   var server=e.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"SkillBindProbe")){
    @Override public void m_5661_(net.minecraft.network.chat.Component line,boolean overlay){}
   };
   p.getCapability(PlayerLevelProvider.PLAYER_LEVEL).orElseThrow(IllegalStateException::new).setLevel(40);
   Pact.set(p,"base",1);
   String page=Pact.preset(p);
   Pact.set(p,page+0,1);Pact.set(p,page+1,1);Pact.set(p,page+4,1);Pact.set(p,page+5,1);
   Pact.set(p,"cd5",Star.now()+120);
   check(Pact.action(p,"ganphim 6 3")==1&&Pact.n(p,page+"key2")==6,"learned active skill can be assigned to another slot");
   check(Pact.action(p,"ganphim 6 2")==1&&Pact.n(p,page+"key1")==6&&Pact.n(p,page+"key2")==2,"old binding swaps instead of duplicating");
   check(Pact.n(p,"cd5")>Star.now(),"rebinding cannot reset cooldown");
   for(String invalid:new String[]{"ganphim 5 2","ganphim 15 2","ganphim 6 5","ganphim 7 2","ganphim 6 2 extra"})
    check(Pact.action(p,invalid)==0&&Pact.n(p,page+"key1")==6,"invalid assignment: "+invalid);
   Pact.set(p,"fight",Star.now()+10);
   check(Pact.action(p,"ganphim 1 2")==0&&Pact.n(p,page+"key1")==6,"cannot change slots in combat");
   Pact.set(p,"base",3);Pact.set(p,page+5,2);
   var detail=PactSkillInfo.decode(Pact.skillInfo(p,5));
   check(detail!=null&&detail.name().equals("Độc Châm")&&detail.lines().contains("Gây Độc II trong 3 giây."),"skill-specific native poison effect");
   check(detail.lines().contains("Mana gốc: 8")&&detail.lines().contains("Hồi chiêu gốc: 3 giây")&&detail.lines().contains("Lực gốc: 8 → 10 ở bậc sau"),"shared skill costs and rank scaling");
   check(detail.lines().contains("Ô đang gán: 2"),"server reports actual binding");
   var passive=PactSkillInfo.decode(Pact.skillInfo(p,4));
   check(passive.lines().contains("Không tốn mana, không có phím sử dụng."),"passive is not an active spell");
   System.out.println("SKILL DETAILS FORGE PASS");
   System.out.println("SKILL BINDING FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("SKILL BINDING FORGE FAIL");}
 }
}
