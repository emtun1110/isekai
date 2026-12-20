package vn.isekai;

import com.mojang.authlib.GameProfile;
import com.rpgleveling.player.PlayerLevelProvider;
import java.math.BigInteger;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeTxn.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class SkillTreeForgeCheck{
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static String[] parts(String text){return text.split("\\n",3)[0].split("\\|",-1);}
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   var server=event.getServer();var id=UUID.randomUUID();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(id,"SkillTreeForge"));
   var capability=((net.minecraftforge.common.capabilities.ICapabilityProvider)(Object)p).getCapability(PlayerLevelProvider.PLAYER_LEVEL);
   var rp=capability.orElse(null);
   check(rp!=null,"Missing Rpgleveling");
   rp.setLevel(24);
   var book=Isekai.book(p);
   book.save("coin",BigInteger.valueOf(12_345));book.save("starlight",BigInteger.valueOf(2345));
   Isekai.data(p).m_128359_("legacy_tree_fixture","kept");
   PactTreeServer.loggedIn(new PlayerEvent.PlayerLoggedInEvent(p));
   long at=1_000_000_000L;
   var existing=parts(PactTreeServer.handleAt(p,VIEW,0,0,0,1,at));
   check(existing[1].equals("0")&&existing[2].equals("24")&&existing[3].equals("23"),"existing level 24 gets 23 once, login before opening");
   var reopened=parts(PactTreeServer.handleAt(p,VIEW,0,0,0,2,at+=200_000_000));
   check(reopened[3].equals("23")&&Isekai.data(p).m_128461_("legacy_tree_fixture").equals("kept"),"reopening never grants extra nor replaces other Journey data");
   rp.setLevel(500);
   book.save("asc",BigInteger.ONE);book.save("ascN",BigInteger.TEN);
   var initial=parts(PactTreeServer.handleAt(p,VIEW,0,0,0,3,at+=200_000_000));
   check(initial[2].equals("510")&&initial[3].equals("509"),"true RPG plus migrated Ascension");
   var upgrade=parts(PactTreeServer.handleAt(p,BUY,1,0,0,4,at+=200_000_000));
   check(upgrade[1].equals("1")&&PactTreeServer.stored(p).rank(1)==1,"real NBT allocation persists");
   var fresh=new ServerPlayer(server,server.m_129783_(),new GameProfile(id,"SkillTreeForge"));
   PactTreeServer.cloneTree(new PlayerEvent.Clone(fresh,p,true));
   check(PactTreeServer.stored(fresh).highest()==510&&PactTreeServer.stored(fresh).rank(1)==1,"death copy");
   var q=parts(PactTreeServer.handleAt(p,PREVIEW,0,1,0,5,at+=200_000_000));
   check(q[6].equals("1")&&book.coin().intValueExact()==12345,"preview quote is free");
   int token=Integer.parseInt(q[5]);check(token>0,"opaque quote");
   var success=parts(PactTreeServer.handleAt(p,CONFIRM,0,1,token,6,at+=200_000_000));
   check(success[1].equals("2")&&book.coin().intValueExact()==2345&&PactTreeServer.stored(p).rank(1)==0,"true Journey wallet charges exactly 10000 once");
   PactTreeServer.handleAt(p,CONFIRM,0,1,token,7,at+=200_000_000);
   check(book.coin().intValueExact()==2345&&book.stars().intValueExact()==2345&&book.read("ascN").intValueExact()==10,"repeat cannot debit; leaves Tinh Tú and Ascension unchanged");
   System.out.println("SKILL TREE AUTHORITY FORGE PASS");
  }catch(Throwable e){e.printStackTrace();System.out.println("SKILL TREE AUTHORITY FORGE FAIL");}
 }
}
