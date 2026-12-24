package vn.isekai;

import java.util.*;
import java.math.BigInteger;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactConversionMath.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class ConversionForgeCheck {
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 static ServerPlayer player(MinecraftServer s,ServerLevel l,String name){
  var p=new ServerPlayer(s,l,new GameProfile(UUID.randomUUID(),name)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean b){}
   @Override public void m_9213_(net.minecraft.world.entity.Entity e){}
  };
  p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(s,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
   @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
  },p);
  p.m_150109_().f_35977_=8;Isekai.book(p).save("coin",BigInteger.valueOf(1000));return p;
 }
 static String key(String id){return id.contains(":")?id:"minecraft:"+id;}
 static ItemStack item(String id,int n){return new ItemStack(Economy.item(key(id)),n);}
 static int count(ServerPlayer p,String id){
  int n=0;for(var x:p.m_150109_().f_35974_)if(!x.m_41619_()&&x.m_41720_()==Economy.item(key(id)))n+=x.m_41613_();return n;
 }
 static void consume(ServerPlayer p,String id,int n){
  for(var x:p.m_150109_().f_35974_)if(!x.m_41619_()&&x.m_41720_()==Economy.item(key(id))){
   int take=Math.min(n,x.m_41613_());x.m_41774_(take);n-=take;if(n==0)return;
  }throw new AssertionError("recipe inventory "+id);
 }
 static void give(ServerPlayer p,ItemStack x,int n){
  while(n>0){int q=Math.min(n,x.m_41741_());var y=x.m_41777_();y.m_41764_(q);int slot=Realm.slot(p);
   check(slot>=0,"free slot");Realm.deliver(p,slot,y);n-=q;}
 }
 @SuppressWarnings({"rawtypes","unchecked"})
 static ItemStack craft(MinecraftServer server,ServerLevel l,String key,Map<Integer,String> slots){
  var r=(net.minecraft.world.item.crafting.Recipe)server.m_129894_().m_44043_(ResourceLocation.m_135820_(key(key))).orElseThrow();
  var menu=new AbstractContainerMenu(null,0){
   @Override public ItemStack m_7648_(Player p,int i){return ItemStack.f_41583_;}
   @Override public boolean m_6875_(Player p){return true;}
  };
  var grid=new TransientCraftingContainer(menu,3,3);slots.forEach((i,id)->grid.m_6836_(i,item(id,1)));
  check(r.m_5818_(grid,l),"actual recipe matches "+key);
  var out=(ItemStack)r.m_5874_(grid,server.m_206579_());check(!out.m_41619_(),"actual recipe output "+key);return out;
 }
 static int buy(ServerPlayer p,String key,int repeats,int expectedQty){
  var g=Arrays.stream(Catalog.ALL).filter(q->q.key().equals(key(key))).findFirst().orElseThrow();
  var before=Isekai.book(p).coin();int cost=0;
  for(int i=0;i<repeats;i++){int c=Shop14.price(p,g);Shop14.trade(p,g,1,false,c);cost+=c;}
  check(count(p,key)==expectedQty&&Isekai.book(p).coin().equals(before.subtract(BigInteger.valueOf(cost))),"actual "+key+" purchase");
  return cost;
 }
 static int sell(ServerPlayer p,ItemStack product,int nonce){
  int rows=0;check(PactAppraisal.action(p,"appraisal open "+nonce)==1,"open");
  var f=PactAppraisalShop.frame(p);
  for(int i=0;i<36;i++){
   var stack=p.m_150109_().m_8020_(i);
   if(!stack.m_41619_()&&stack.m_41720_()==product.m_41720_()&&PactAppraisal.price(stack,stack.m_41613_())>0){
    check(PactAppraisal.action(p,"appraisal pick "+f.session()+" "+f.revision()+" "+i+" "+(rows++==0?0:1))==1,"selection");
    f=PactAppraisalShop.frame(p);
   }
  }
  check(rows>0,"normal crafted goods still have positive value");
  int coins=f.coins();var before=Isekai.book(p).coin();
  String sale="appraisal sell "+f.session()+" "+f.revision()+" "+f.quote();
  check(PactAppraisal.action(p,sale)==1&&PactAppraisal.action(p,sale)==0,"one actual sale, no replay");
  check(Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(coins))),"exact authoritative resale");
  PactAppraisalShop.close(p);return coins;
 }
 static void net(String label,int cost,int resale,int remain){
  check(resale+remain<cost,"conversion leaves arbitrage: "+label+" "+cost+" -> "+resale+" + "+remain);
  System.out.println("CONVERSION TRANSACTION PASS "+label+" cost="+cost+" resale="+resale+" leftover="+remain);
 }
 static void transactions(MinecraftServer s,ServerLevel l){
  var p=player(s,l,"ConvStick");
  var planks=craft(s,l,"oak_planks",Map.of(0,"oak_log"));
  var sticks=craft(s,l,"stick",Map.of(0,"oak_planks",3,"oak_planks"));
  check(planks.m_41613_()==4&&sticks.m_41613_()==4,"real logs/sticks output");
  for(int k=0;k<3;k++){
   int cost=buy(p,"oak_log",1,16);consume(p,"oak_log",16);give(p,planks,64);consume(p,"oak_planks",64);give(p,sticks,128);
   int resale=sell(p,sticks,7310+k);check(count(p,"stick")==0,"all stick stacks sold");net("sticks"+k,cost,resale,0);
  }
  p=player(s,l,"ConvBowl");int cost=buy(p,"oak_log",1,16);
  var bowls=craft(s,l,"bowl",Map.of(0,"oak_planks",2,"oak_planks",4,"oak_planks"));check(bowls.m_41613_()==4,"real bowls output");
  consume(p,"oak_log",16);give(p,planks,64);consume(p,"oak_planks",63);give(p,bowls,84);
  net("bowls",cost,sell(p,bowls,7315),PactAppraisal.price(item("oak_planks",1),1));
  p=player(s,l,"ConvSlab");cost=buy(p,"cobblestone",3,96);
  var slabs=craft(s,l,"cobblestone_slab",Map.of(0,"cobblestone",1,"cobblestone",2,"cobblestone"));check(slabs.m_41613_()==6,"real slab output");
  consume(p,"cobblestone",96);give(p,slabs,192);net("slabs",cost,sell(p,slabs,7316),0);
  p=player(s,l,"ConvAndesite");cost=buy(p,"cobblestone",1,32)+buy(p,"diorite",1,32);
  var a=craft(s,l,"andesite",Map.of(0,"cobblestone",1,"diorite"));
  var b=craft(s,l,"andesite_slab",Map.of(0,"andesite",1,"andesite",2,"andesite"));
  check(a.m_41613_()==2&&b.m_41613_()==6,"native andesite");
  consume(p,"cobblestone",32);consume(p,"diorite",32);give(p,a,64);consume(p,"andesite",63);give(p,b,126);
  net("andesite",cost,sell(p,b,7317),PactAppraisal.price(item("andesite",1),1));

  p=player(s,l,"ConvLegacy");int id=-1;for(int i=0;i<PactStore.goods.length;i++)if(PactStore.goods[i].key().equals("cherry_log"))id=i;
  check(id>=0,"legacy cherry catalog");
  cost=PactStore.total(id,1);check(PactStore.buy(p,id,1)==1,"actual legacy purchase");
  var src=s.m_129893_().m_81329_(p).m_81324_();s.m_129892_().m_230957_(src,"function i2:mailbox");
  check(count(p,"cherry_log")==16&&PactStatus.personal(p,"qshop"+id)==0,"legacy exact mailbox");
  var cherry=craft(s,l,"cherry_planks",Map.of(0,"cherry_log"));sticks=craft(s,l,"stick",Map.of(0,"cherry_planks",3,"cherry_planks"));
  consume(p,"cherry_log",16);give(p,cherry,64);consume(p,"cherry_planks",64);give(p,sticks,128);
  net("legacy sticks",cost,sell(p,sticks,7318),0);

  p=player(s,l,"ConvRope");
  var straw=Arrays.stream(Catalog.ALL).filter(q->q.key().equals("farmersdelight:straw")).findFirst().orElseThrow();
  var rope=Arrays.stream(Catalog.ALL).filter(q->q.key().equals("farmersdelight:rope")).findFirst().orElseThrow();
  var flow=Shop14.flow(p,straw);int day=Cycle.day();
  // Synthetic market begins neutral so previous regression runs cannot alter
  // the initial state; actual sales below establish the legitimate floor.
  Shop14.update(flow,straw,day,-Shop14.volume(flow,day));
  give(p,item(straw.key(),1),straw.count()*15);
  // Actual lawful prior sales drive volume down to the normal 85% floor.
  Shop14.trade(p,straw,10,true,PactConversionCap.catalogSell(straw));
  Shop14.trade(p,straw,5,true,PactConversionCap.catalogSell(straw));
  check(count(p,straw.key())==0&&Shop14.price(p,straw)==13,"actual low-volume straw market");
  cost=buy(p,straw.key(),1,8);
  var crafted=craft(s,l,"farmersdelight:rope",Map.of(0,straw.key(),3,straw.key()));
  check(crafted.m_41613_()==4,"actual rope recipe");
  consume(p,straw.key(),8);give(p,crafted,16);
  check(rope.sell()*2>cost,"original legacy payout profitable");
  var before=Isekai.book(p).coin();
  Shop14.trade(p,rope,1,true,rope.sell());
  check(count(p,rope.key())==16&&Isekai.book(p).coin().equals(before),"stale legacy quote rejected");
  int safe=PactConversionCap.catalogSell(rope);
  Shop14.trade(p,rope,1,true,safe);Shop14.trade(p,rope,1,true,safe);
  check(count(p,rope.key())==0&&Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(safe*2))),"actual legacy rope sale");
  Shop14.trade(p,rope,1,true,safe);
  check(Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(safe*2))),"legacy empty replay cannot credit");
  net("legacy rope",cost,safe*2,0);
 }
 static void graph(MinecraftServer s){
  var prices=PactConversionCap.potentials(s);var recipes=PactConversionCap.recipeGraph(s);var merchants=PactConversionCap.merchantCosts();
  check(recipes.size()>=2220&&prices.size()>1000,"full registered graph coverage "+recipes.size()+"/"+prices.size());
  check(PactConversionCap.potentials(s)==prices,"warm quote cache stable identity");
  int checked=0,valued=0,ordinaryChanged=0,ordinaryUnchanged=0;var zeros=new TreeSet<String>();
  for(var e:merchants.entrySet())check(prices.get(e.getKey()).compareTo(e.getValue())<=0,"purchase potential bounded "+e.getKey());
  for(var r:recipes){
   Cost total=ZERO;boolean known=true;
   for(var alternatives:r.ingredients()){
    Cost best=null;
    for(var option:alternatives){
     var input=prices.get(option.item());if(input==null)continue;
     Cost returned=option.remainder()==null?ZERO:prices.get(option.remainder());
     check(returned!=null&&input.compareTo(returned.times(option.count()))>=0,"returned container potential "+option);
     best=minimum(best,input.minusFloor(returned.times(option.count())));
    }
    if(best==null){known=false;break;}total=total.plus(best);
   }
   if(known){
    var result=prices.get(r.output());check(result!=null&&result.times(r.quantity()).compareTo(total)<=0,"conversion potential "+r);
    checked++;
   }
  }
  for(var entry:prices.entrySet()){
   if(entry.getValue().equals(ZERO))zeros.add(entry.getKey());
   var item=new ItemStack(Economy.item(entry.getKey()));
   if(item.m_41619_())continue;
   int n=Math.min(64,item.m_41741_());item.m_41764_(n);
   check((long)PactAppraisal.price(item,n)*100<= (long)capCents(entry.getValue())*n,"authoritative valuation ceiling "+entry.getKey());
   valued++;
   if(PactGearAffixes.family(item)==0){
    int old=PactAppraisal.freshUnitCeiling(entry.getKey())*n/100;
    int value=PactAppraisal.price(item,n);
    if(value<old)ordinaryChanged++;else ordinaryUnchanged++;
   }
  }
  System.out.println("CONVERSION PRICE DISTRIBUTION ordinary changed="+ordinaryChanged+" unchanged="+ordinaryUnchanged+" zero-potential="+zeros.size()+" "+zeros);
  for(String id:List.of("coal","iron_ingot","gold_ingot","diamond","emerald","netherite_ingot","oak_log","cherry_log","cobblestone","stick","bowl","cobblestone_slab","andesite_slab")){
   var x=item(id,64);int count=x.m_41741_();
   System.out.println("CONVERSION PRICE SAMPLE "+id+" x"+count+" previous="+(PactAppraisal.freshUnitCeiling("minecraft:"+id)*count/100)+" current="+PactAppraisal.price(x,count));
  }
  // Report other fixed ordinary resale routes for the integration review.
  int fixed=0;
  for(var row:Catalog.ALL){
   var c=prices.get(row.key());
   if(c!=null&&Cost.of(PactConversionCap.catalogSell(row),row.count()).compareTo(c)>0){fixed++;System.out.println("FIXED LEGACY SELL CANDIDATE "+row.key()+" paid="+row.sell()+"/"+row.count()+" cost="+c);}
  }
  for(var row:Economy.FARM){
   String key=PactAppraisal.id(new ItemStack(Economy.item(row.key())));var c=prices.get(key);int sale=row.price()*3/2; sale+=sale*20/100;
   if(c!=null&&Cost.of(sale,row.qty()).compareTo(c)>0){fixed++;System.out.println("FIXED FARM SELL CANDIDATE "+key+" paid="+sale+"/"+row.qty()+" cost="+c);}
  }
  check(fixed==0,"all fixed resale routes bounded");
  System.out.println("CONVERSION GRAPH PASS recipes="+recipes.size()+" feasible="+checked+" priced="+valued+" fixedAlternateCandidates="+fixed);
  var sword=craft(s,s.m_129783_(),"wooden_sword",Map.of(0,"oak_planks",3,"oak_planks",6,"stick"));
  check(prices.containsKey("minecraft:wooden_sword"),"default Damage:0 native recipe result participates");
  var cheap=player(s,s.m_129783_(),"ConvFreeGear");
  int logCost=buy(cheap,"oak_log",1,16);
  check(logCost>0,"actual ordinary gear source purchase");
  var planks=craft(s,s.m_129783_(),"oak_planks",Map.of(0,"oak_log"));
  var sticks=craft(s,s.m_129783_(),"stick",Map.of(0,"oak_planks",3,"oak_planks"));
  consume(cheap,"oak_log",16);give(cheap,planks,64);consume(cheap,"oak_planks",8);give(cheap,sticks,16);
  // 16 swords consume 32 planks and 16 sticks, leaving 24 planks.
  consume(cheap,"oak_planks",32);consume(cheap,"stick",16);
  var forSale=sword.m_41777_();
  cheap.m_150109_().m_6836_(8,forSale);
  int beforeFree=PactAppraisal.price(forSale,1);
  check(PactAwake.act(cheap,1,0)==1&&PactAwake.value(forSale,"V")>=1,"actual free appraisal");
  PactAwake.put(forSale,"V",5);
  int afterFree=PactAppraisal.price(forSale,1);
  check(afterFree*100<=capCents(prices.get("minecraft:wooden_sword")),"worst free appraisal cannot bypass cap");
  // With any auto-roll, the ordinary appraised swords and leftover planks
  // are bounded by source cost, even if an individual price floors to zero.
  int value=afterFree*16+PactAppraisal.price(item("oak_planks",24),24);
  check(value<logCost,"actual cheap craft/free-appraisal acquisition bound");
  System.out.println("CONVERSION FREE GEAR PASS logCost="+logCost+" prior="+beforeFree+" V5="+afterFree+" resaleBound="+value);
  PactAwake.put(sword,"A",1);PactAwake.put(sword,"V",5);
  int plain=PactAppraisal.price(sword,1);
  int baseRaw=PactAppraisalMath.unitCents(PactAppraisal.id(sword)+"#"+PactGearAffixes.seed(sword),18,0,PactGearAffixes.saleValue(sword)+5,0,100,1000000,false);
  int ordinaryCeiling=Math.min(baseRaw,capCents(prices.get("minecraft:wooden_sword")));
  check(plain==ordinaryCeiling/100,"exact capped ordinary baseline");
  check(plain*100<=capCents(prices.get("minecraft:wooden_sword")),"free auto-affix does not bypass acquisition price");
  var sharp=net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.m_135820_("minecraft:sharpness"));
  check(sharp!=null,"real enchantment registry");
  sword.m_41663_(sharp,5);
  int enchanted=PactAppraisal.price(sword,1);
  int enchantedRaw=PactAppraisalMath.unitCents(PactAppraisal.id(sword)+"#"+PactGearAffixes.seed(sword),18,0,PactGearAffixes.saleValue(sword)+5,5,100,1000000,false);
  check(enchanted>plain&&enchanted==(ordinaryCeiling+enchantedRaw-baseRaw)/100,"ordinary enchantment investment preserved");
  for(int i=0;i<10;i++)check(PactAwake.upgrade(sword,true,0),"real ordinary forging upgrade");
  int forged=PactAppraisal.price(sword,1);
  int forgedRaw=PactAppraisalMath.unitCents(PactAppraisal.id(sword)+"#"+PactGearAffixes.seed(sword),18,0,PactGearAffixes.saleValue(sword)+35,5,100,1000000,false);
  check(forged>enchanted&&forged==(ordinaryCeiling+forgedRaw-baseRaw)/100,"ordinary forging investment preserved");
  System.out.println("CONVERSION GEAR PASS plain="+plain+" enchanted="+enchanted+" forged="+forged);
  var b5=TowerKit.make(new Stage(BigInteger.ONE,false,false),1,5);
  check(PactAppraisal.rank(b5)==5&&PactAppraisal.price(b5,1)>0,"B5 authenticated rarity valuation retained");
  var rare=TowerKit.make(new Stage(BigInteger.ONE,false,false),1,12);
  check(PactAppraisal.rank(rare)==12&&PactAppraisal.price(rare,1)>=17000&&PactAppraisal.price(rare,1)<=19000,"B12 authenticated rarity valuation increased");
  var coal=item("coal",16);check(PactAppraisal.price(coal,16)==22,"previous coal quote retained");
 }
 @SubscribeEvent public static void verify(ServerStartedEvent e){
  var server=e.getServer();var prior=Star.srv;Star.srv=server;
  try{
   // On a genuinely fresh ServerStartedEvent the first datapack tick may not
   // yet have initialized mailbox objectives. Run the original load hook in
   // this isolated fixture before exercising a real player purchase.
   var score=server.m_129896_();int cherry=-1;for(int i=0;i<PactStore.goods.length;i++)if(PactStore.goods[i].key().equals("cherry_log"))cherry=i;
   if(cherry>=0&&(score.m_83477_("i2qshop"+cherry)==null||score.m_83477_("i2pending")==null||score.m_83477_("i2dirty")==null))server.m_129892_().m_230957_(server.m_129893_(),"function i2:load");
   graph(server);transactions(server,server.m_129783_());System.out.println("CONVERSION ECONOMY FORGE PASS");}
  catch(Throwable t){t.printStackTrace();System.out.println("CONVERSION ECONOMY FORGE FAIL");}
  finally{Star.srv=prior;}
 }
}
