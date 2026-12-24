package vn.isekai;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class AppraisalForgeCheck {
 private static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
 private static PactAppraisal.Quote quote(ServerPlayer p)throws Exception{
  var f=PactAppraisal.class.getDeclaredField("quotes");f.setAccessible(true);
  return (PactAppraisal.Quote)((Map<?,?>)f.get(null)).get(p);
 }
 @SubscribeEvent public static void verify(ServerStartedEvent event){
  try{
   var server=event.getServer();
   var p=new ServerPlayer(server,server.m_129783_(),new GameProfile(UUID.randomUUID(),"AppraisalProbe"));
   var inv=p.m_150109_();
   var iron=new ItemStack(Economy.item("minecraft:iron_ingot"),12);
   var sword=new ItemStack(Economy.item("minecraft:iron_sword"));
   PactAwake.put(sword,"G",2);PactAwake.put(sword,"Q",3);
   inv.m_6836_(1,iron);inv.m_6836_(2,sword);
   var cash=Isekai.book(p).coin();
   check(PactAppraisal.action(p,"appraisal quote 1:6 2:1")==1,"batch quote");
   var first=quote(p);check(first.coins()==PactAppraisal.price(iron,6)+PactAppraisal.price(sword,1),"server batch total");
   check(PactAppraisal.action(p,"appraisal accept "+first.token()+" 0")==1,"confirmed");
   check(iron.m_41613_()==6&&inv.m_8020_(2).m_41619_(),"partial and full slot accounting");
   check(Pact.n(p,PactAwake.key(2,3))==1,"exact socket restored");
   check(Isekai.book(p).coin().equals(cash.add(java.math.BigInteger.valueOf(first.coins()))),"money credited exactly");
   check(PactAppraisal.action(p,"appraisal accept "+first.token()+" 0")==0&&Pact.n(p,PactAwake.key(2,3))==1,"replay denied");
   check(PactAppraisal.action(p,"appraisal quote 1:3")==1,"partial quote");
   var stale=quote(p);
   iron.m_41774_(1);
   check(PactAppraisal.action(p,"appraisal accept "+stale.token()+" 0")==0&&iron.m_41613_()==5,"stale inventory revoked without mutation");
   Dawn.put(iron,"Lock",1);
   check(PactAppraisal.action(p,"appraisal quote 1:1")==0,"locked excluded");
   var quest=new ItemStack(Economy.item("minecraft:iron_ingot"),8);
   quest.m_41784_().m_128405_("questItem",1);
   inv.m_6836_(3,quest);check(PactAppraisal.action(p,"appraisal quote 3:4")==0,"quest excluded");
   inv.m_6836_(0,new ItemStack(Economy.item("minecraft:iron_ingot"),8));
   check(PactAppraisal.action(p,"appraisal quote 0:2")==0,"main-hand excluded");
   var relic=new ItemStack(Economy.item(TowerKit.key(1,5).toString()));
   relic.m_41784_().m_128405_("vtGear",1);relic.m_41784_().m_128405_("vtGrade",5);
   inv.m_6836_(4,relic);
   check(PactAppraisal.action(p,"appraisal quote 4:1")==1,"B5 rare quote");
   var legendary=quote(p);
   check(legendary.divine()&&PactAppraisal.action(p,"appraisal accept "+legendary.token()+" 0")==1,
     "B5 first click only opens second confirmation");
   var warning=quote(p);
   check(warning.warned()&&warning.token()!=legendary.token()&&!relic.m_41619_(),"new token and item retained");
   check(PactAppraisal.action(p,"appraisal accept "+legendary.token()+" 0")==0&&!relic.m_41619_(),"B5 replay not second click");
   check(PactAppraisal.action(p,"appraisal accept "+warning.token()+" 0")==1&&relic.m_41619_(),"fresh confirmation completes B5 sale");
   var armor=new ItemStack(Economy.item("minecraft:iron_chestplate"));
   inv.m_6836_(5,armor);check(PactAppraisal.rank(armor)==0,"regular armor does not get rarity premium");
   int plain=PactAppraisal.price(armor,1);
   armor.m_41784_().m_128405_("ikRelic",1);armor.m_41784_().m_128405_("ikTier",7);
   check(PactAppraisal.rank(armor)==7&&PactAppraisal.price(armor,1)>plain,"only genuine armor gets rarity premium");
   check(PactAppraisal.action(p,"appraisal quote 5:1")==1&&quote(p).divine(),"relic armor B7 confirmation");
   int tested=0;
   int[] priorCaps={0,56,85,138,217,362,582,945,1527,2425,3780,5000,8000};
   for(int rank=1;rank<=12;rank++){
    int listed=rank<=10?Bazaar.PRICE[rank-1]:0;
    int cap=PactAppraisalMath.rarityCap(rank,listed,true),marketCap=PactAppraisalMath.rarityCap(rank,listed,false);
    int min=Integer.MAX_VALUE,max=0,minPaid=Integer.MAX_VALUE,maxPaid=0;
    for(int family=1;family<TowerKit.ITEMS.length;family++){
     if(!TowerKit.valid(family,rank))continue;
     var rare=TowerKit.make(new Stage(java.math.BigInteger.valueOf(188),false,false),family,rank);
     check(!rare.m_41619_()&&PactAppraisal.rank(rare)==rank&&PactAppraisal.earned(rare),"earned genuine tower gear");
     int value=PactAppraisal.price(rare,1);
     check(value*100<=cap,"earned rarity ceiling");
     var bought=Bazaar.item(family,rank);
     check(!bought.m_41619_()&&PactAppraisal.rank(bought)==rank&&!PactAppraisal.earned(bought),"real paid Bazaar origin");
     int paid=PactAppraisal.price(bought,1);
     check(paid*100<=marketCap,"actual black-market buyback cap");
     if(rank<=10)check(paid<(listed*45+50)/100,"no discounted repurchase arbitrage");
     if(rank>=6){
      check(value>priorCaps[rank]&&paid>priorCaps[rank],"all high-rank fresh native items gain value "+rank+"/"+family);
      if(rank<=10)check(value>paid,"earned high-tier reward above purchase buyback");
      var unknown=rare.m_41777_();unknown.m_41784_().m_128359_("vtFloor","");
      check(!PactAppraisal.earned(unknown)&&PactAppraisal.price(unknown,1)*100<=marketCap,"unknown provenance stays capped");
      var oldOrigin=rare.m_41777_();oldOrigin.m_41784_().m_128359_("vtFloor","Tinh lộ");
      check(!PactAppraisal.earned(oldOrigin)&&PactAppraisal.price(oldOrigin,1)*100<=marketCap,"constellation stock stays capped");
     }
     min=Math.min(min,value);max=Math.max(max,value);minPaid=Math.min(minPaid,paid);maxPaid=Math.max(maxPaid,paid);tested++;
    }
    check(min<=max,"each grade has native equipment");
    if(rank>=6)System.out.println("APPRAISAL NATIVE "+rank+" earned "+min+".."+max+" buyback "+minPaid+".."+maxPaid+" xu");
   }
   // Real earned armor entries carry provenance from the native relic maker.
   for(int rank=6;rank<=10;rank++){
    for(String part:new String[]{"helmet","chestplate","leggings","boots"}){
     var earnedArmor=new ItemStack(Economy.item("minecraft:diamond_"+part));
     earnedArmor.m_41784_().m_128405_("ikRelic",1);earnedArmor.m_41784_().m_128405_("ikTier",rank);
     earnedArmor.m_41784_().m_128359_("ikOrigin","188");
     check(PactAppraisal.earned(earnedArmor)&&PactAppraisal.rank(earnedArmor)==rank,"authentic relic origin");
     int full=PactAppraisal.price(earnedArmor,1);check(full>priorCaps[rank]&&full*100<=PactAppraisalMath.rarityCap(rank,Bazaar.PRICE[rank-1],true),"earned armor payout");
     earnedArmor.m_41721_(earnedArmor.m_41776_()*3/4);
     check(PactAppraisal.price(earnedArmor,1)<full,"used armor condition still reduces price");
    }
   }
   check(tested>=380,"full family-grade coverage");
   System.out.println("APPRAISAL NATIVE RARITY PASS "+tested+" gear plus 20 armor cases");
   var ordinary=TowerKit.make(new Stage(java.math.BigInteger.ONE,false,false),1,3);inv.m_6836_(6,ordinary);
   check(PactAppraisal.action(p,"appraisal quote 6:1")==1,"gear exchange quote");var offer=quote(p);
   check(offer.resource()>0,"available resource payment");{check(offer.resourceKey().equals("minecraft:iron_ingot"),"type-specific exchange");
    check(PactAppraisal.action(p,"appraisal accept "+offer.token()+" 1")==1,"exchange");
    check(PactAppraisal.id(inv.m_8020_(6)).equals(offer.resourceKey())&&inv.m_8020_(6).m_41613_()==offer.resource(),"resource delivered");}
   System.out.println("APPRAISAL FORGE TRANSACTION PASS");
  }catch(Throwable ex){ex.printStackTrace();System.out.println("APPRAISAL FORGE TRANSACTION FAIL");}
 }
}
