package vn.isekai;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;

/** Real unchanged server legacy confirmation path, no test-only RNG overrides. */
public final class LegacyCrate0328ForgeCheck {
 static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 public static void verify(MinecraftServer server){
  for(int t=0;t<3;t++){
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"CrateProbe"+t)){
    @Override public void m_213846_(net.minecraft.network.chat.Component c){}
   };
   var bag=Shop14.bag(p);String key=Luck.key[5+t];Realm.put(bag,key,2);
   var before=bag.m_6426_();
   check(Shop14.route(p,"vbboxes"),"legacy read view route");
   check(bag.equals(before),"view must not debit");
   check(Shop14.route(p,"vbopen"+t),"legacy open prompt");
   var q=Shop14.quotes.get(p);check(q!=null&&Realm.get(bag,key)==2,"prompt must not debit");
   Shop14.route(p,q.code());
   check(Realm.get(bag,key)==1,"actual open must debit exactly once");
   var after=bag.m_6426_();var coins=Isekai.book(p).coin();
   Shop14.route(p,q.code());
   check(after.equals(bag)&&coins.equals(Isekai.book(p).coin()),"replay changed reward");
   Shop14.route(p,"vbopen"+t);q=Shop14.quotes.get(p);
   check(q!=null,"second prompt");
   Shop14.quotes.put(p,new Shop14.Quote(q.code(),System.nanoTime()-1,q.day(),q.commit()));
   Shop14.route(p,q.code());
   check(after.equals(bag)&&coins.equals(Isekai.book(p).coin()),"expired receipt changed reward");
  }
  System.out.println("LEGACY CRATE SERVER PASS 3 kinds, view/prompt safe, one open, replay/expiry blocked");
 }
}
