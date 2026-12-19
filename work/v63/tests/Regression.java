package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.Pact.*;
import static vn.isekai.Star.*;

final class Regression {
 static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
 static void run(ServerPlayer p, ServerPlayer q){
  UUID a=id(p),b=id(q),c=UUID.randomUUID();
  var voters=Set.of(a,b);
  check(PactRules.winner(voters,Map.of(a,b,b,a))==null,"tie");
  check(PactRules.winner(voters,Map.of(c,a))==null,"departed voter");
  check(PactRules.winner(voters,Map.of(a,b,c,a)).equals(b),"winner");
  for(int kind:new int[]{1,6,7}){
   var g=new Game(p,kind);g.match=new PactMatch(g);
   PactPark.play.put(kind,g);g.wolf=a;g.ids.add(a);g.ids.add(b);
   games.put(a,g);games.put(b,g);
   if(kind==6){g.drop(a);g.drop(b);g.settled();}else g.leave(a);
   check(g.match.closed&&!PactPark.play.containsKey(kind)&&g.ids.isEmpty()&&games.isEmpty(),"cleanup "+kind);
  }
  check(!PactRules.canBuy(1,4,0,4)&&!PactRules.canBuy(3,0,4,4)&&!PactRules.canBuy(2,2,2,12)&&PactRules.canBuy(5,4,4,12),"cap");
  var r=new Run(0,8,0);r.turret=4;
  int stars=get(p,"star");
  check(!PactField.purchase(p,r,1)&&get(p,"star")==stars,"no charge");
  PactField.clear(r);
  set(p,"mission",10);set(p,"ticket",55);set(p,"due",now()+120);set(p,"progress",4);
  d(p).m_128359_("tinvite","old");set(p,"tuntil",now()-1);
  cleanup(p);check(n(p,"progress")==4&&!d(p).m_128441_("tinvite"),"expiration");
  clearQuest(p);check(n(p,"mission")==0&&n(p,"ticket")==0&&n(p,"progress")==0,"cancel");
  set(p,"s0.0",2);set(p,"s0.key0",1);set(p,"s1.key0",6);
  p.m_21008_(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:amethyst_shard"))));
  action(p,"tay");
  check(n(p,"s0.key0")==0&&n(p,"s1.key0")==6,"reset current preset");
  System.out.println("REGRESSION PASS");
 }
}
