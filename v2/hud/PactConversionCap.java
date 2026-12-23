package vn.isekai;

import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import static vn.isekai.PactConversionMath.*;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

/** Server-authoritative ordinary-item resale cap.
 * Rebuild once after recipes/tags are loaded; no recipe scans during appraisal
 * or inventory polling. The daily rotation's existing fresh-item guard is
 * intentionally unchanged (it never calls this graph).
 */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactConversionCap {
 private record Snapshot(MinecraftServer server,Map<String,Cost> costs,int recipes){}
 private static volatile Snapshot snapshot;
 private static String itemKey(String name){
  var stack=new ItemStack(Economy.item(name));
  return stack.m_41619_()?null:PactAppraisal.id(stack);
 }
 private static void seed(Map<String,Cost> prices,String id,long price,int count){
  var k=itemKey(id);if(k==null||price<0||count<=0)return;
  prices.merge(k,Cost.of(price,count),PactConversionMath::minimum);
 }
 // Conservative minimum paid purchase by the supported coin merchants. We
 // keep the original daily discount guard exactly: no change to its schedule,
 // roster, or old safe discounts. Gated goods still count, because advanced
 // characters can buy them for other characters.
 static Map<String,Cost> merchantCosts(){
  var prices=new HashMap<String,Cost>();
  for(var g:Catalog.ALL){
   int floor=Math.max(1,g.price()*(g.id()<36?80:85)/100);
   if(g.gate()==0&&g.id()!=5&&g.group()!=3&&g.group()!=18){
    int guard=PactAppraisalMath.dailyResaleGuard(g.sell(),PactAppraisal.freshUnitCeiling(g.key()),g.count());
    var candidate=new PactDailyMarket.Item(g.id(),g.group(),floor,guard);
    int discount=PactDailyMarket.highestSafeDiscount(candidate);
    if(discount>0)floor=PactDailyMarket.discounted(floor,discount);
   }
   if(g.id()==5){
    // The portal package contains paid primary and bonus goods. Apportion
    // the single payment over all pieces, not each item's entire lot price.
    int bundled=g.count()+2+9;
    seed(prices,g.key(),floor,bundled);
    seed(prices,"dimdungeons:block_gilded_portal",floor,bundled);
    seed(prices,"minecraft:stone_bricks",floor,bundled);
   }else seed(prices,g.key(),floor,g.count());
  }
  for(int id=0;id<PactStore.goods.length;id++){
   var g=PactStore.goods[id];if(g.ticket())continue;
   int bestLots=1,bestPrice=PactStore.total(id,1);
   for(int lots=2;lots<=Math.min(64,g.cap()>0?g.cap():64);lots++){
    int price=PactStore.total(id,lots);
    if((long)price*bestLots<(long)bestPrice*lots){bestLots=lots;bestPrice=price;}
   }
   seed(prices,g.key(),bestPrice,g.qty()*bestLots);
  }
  for(int id=0;id<Economy.STORE.length;id++){
   var g=Economy.STORE[id];int floor=g.price()*80/100;
   if(id==5){
    int bundled=g.qty()+2+9;
    seed(prices,g.key(),floor,bundled);
    seed(prices,"dimdungeons:block_gilded_portal",floor,bundled);
    seed(prices,"minecraft:stone_bricks",floor,bundled);
   }else seed(prices,g.key(),floor,g.qty());
  }
  // Eating a purchased stew/honey, or emptying a purchased bucket yields
  // its ordinary container even without a crafting recipe.
  for(String id:new ArrayList<>(prices.keySet())){
   var stack=new ItemStack(Economy.item(id));
   var remainder=stack.getCraftingRemainingItem();
   if(!remainder.m_41619_()&&remainder.m_41613_()>0&&remainder.m_41613_()<=64&&remainder.m_41783_()==null)
    prices.merge(PactAppraisal.id(remainder),prices.get(id).divided(remainder.m_41613_()),PactConversionMath::minimum);
  }
  return Map.copyOf(prices);
 }
 // Vanilla damageable item constructors can attach a default Damage:0
 // tag even for an ordinary, unmodified output. Include exactly this benign
 // shape; authored enchantments, rarity, custom attributes and other NBT are
 // excluded rather than treating them as ordinary interchangeable goods.
 private static boolean plain(ItemStack stack){
  var tag=stack.m_41783_();
  return tag==null||tag.m_128431_().isEmpty()||
    (stack.m_41776_()>0&&tag.m_128431_().size()==1&&tag.m_128431_().contains("Damage")&&tag.m_128451_("Damage")==0);
 }
 /** Supported fixed-output registered recipes. Fuel is conservatively free.
  * Special/dynamic/NBT-result recipes and custom machine recipe types are
  * not treated as universal ordinary-item transformations. */
 static List<PactConversionMath.Recipe> recipeGraph(MinecraftServer server){
  var graph=new ArrayList<PactConversionMath.Recipe>();
  var recipes=new ArrayList<>(server.m_129894_().m_44051_());
  recipes.sort(Comparator.comparing(r->r.m_6423_().toString()));
  for(var recipe:recipes){
   boolean crafting=recipe instanceof CraftingRecipe;
   if(!(crafting||recipe instanceof AbstractCookingRecipe||recipe instanceof StonecutterRecipe)||recipe.m_5598_()||recipe.m_7527_().isEmpty())continue;
   var result=recipe.m_8043_(server.m_206579_());
   if(result.m_41619_()||result.m_41613_()<1||result.m_41613_()>64||!plain(result))continue;
   var ingredients=new ArrayList<List<Option>>();boolean known=true;
   for(var ingredient:recipe.m_7527_()){
    if(ingredient.m_43947_())continue;
    var options=new LinkedHashSet<Option>();
    for(var stack:ingredient.m_43908_()){
     if(stack.m_41619_())continue;
     // Supported native crafting consumes one item per occupied ingredient
     // slot. Treating a custom ingredient as one is conservative.
     var remaining=crafting?stack.getCraftingRemainingItem():ItemStack.f_41583_;
     if(!remaining.m_41619_()&&(!plain(remaining)||remaining.m_41613_()<1||remaining.m_41613_()>64))continue;
     options.add(remaining.m_41619_()?new Option(PactAppraisal.id(stack),null):new Option(PactAppraisal.id(stack),PactAppraisal.id(remaining),remaining.m_41613_()));
    }
    if(options.isEmpty()){known=false;break;}
    ingredients.add(List.copyOf(options));
   }
   if(known&&!ingredients.isEmpty())graph.add(new PactConversionMath.Recipe(PactAppraisal.id(result),result.m_41613_(),ingredients));
  }
  return List.copyOf(graph);
 }
 /** The bundled native cutting board consumes one unit of an ingredient.
  * Its API exposes all possible outputs (not just Recipe#getResultItem).
  * Respect multi-output economics without flattening reversible recipes.
  * Self-return tool uses and nonordinary/authored NBT outputs are excluded. */
 static List<Bundle> cutGraph(MinecraftServer server){
  var graph=new ArrayList<Bundle>();
  var recipes=new ArrayList<>(server.m_129894_().m_44051_());
  recipes.sort(Comparator.comparing(r->r.m_6423_().toString()));
  for(var raw:recipes)if(raw instanceof CuttingBoardRecipe recipe){
   var ingredients=new ArrayList<List<Option>>();boolean known=true;
   for(var ingredient:recipe.m_7527_()){
    if(ingredient.m_43947_())continue;
    var options=new LinkedHashSet<Option>();
    for(var stack:ingredient.m_43908_())if(!stack.m_41619_())options.add(new Option(PactAppraisal.id(stack),null));
    if(options.isEmpty()){known=false;break;}
    ingredients.add(List.copyOf(options));
   }
   if(!known||ingredients.isEmpty())continue;
   var outputs=new TreeMap<String,Integer>();
   for(var stack:recipe.getResults()){
    if(stack.m_41619_()||stack.m_41613_()<1||stack.m_41613_()>64||!plain(stack)){known=false;break;}
    outputs.merge(PactAppraisal.id(stack),stack.m_41613_(),Integer::sum);
   }
   if(known)bundle(outputs,ingredients).ifPresent(graph::add);
  }
  return List.copyOf(graph);
 }
 private static Snapshot build(MinecraftServer server){
  var graph=recipeGraph(server);var cuts=cutGraph(server);var costs=solve(merchantCosts(),graph,cuts);
  System.out.println("[ISEKAI] Định giá chế tạo: "+graph.size()+" công thức, "+cuts.size()+" công thức cắt, "+costs.size()+" vật phẩm có giá vốn");
  return new Snapshot(server,costs,graph.size()+cuts.size());
 }
 @SubscribeEvent public static void started(ServerStartedEvent e){potentials(e.getServer());}
 @SubscribeEvent public static void synced(OnDatapackSyncEvent e){
  // Null player is the global sync after /reload; individual login is not
  // a recipe reload and must never trigger a scan.
  MinecraftServer server=ServerLifecycleHooks.getCurrentServer();
  if(e.getPlayer()==null&&server!=null)snapshot=build(server);
 }
 @SubscribeEvent public static void stopping(ServerStoppingEvent e){
  var cached=snapshot;if(cached!=null&&cached.server==e.getServer())snapshot=null;
 }
 static Map<String,Cost> potentials(MinecraftServer server){
  if(server==null)return Map.of();
  var cached=snapshot;
  // Some server-start QA subscribers run before this subscriber; initialize
  // exactly once for that server. This path is otherwise never hot.
  if(cached==null||cached.server!=server){
   synchronized(PactConversionCap.class){
    cached=snapshot;if(cached==null||cached.server!=server)snapshot=cached=build(server);
   }
  }
  return cached.costs;
 }
 // Same fixed old-shop quote and settlement; only a proven acquisition
 // ceiling reduces normal resale, with no mutation to Catalog/daily offers.
 static int catalogSell(Catalog.Goods goods){
  int normal=goods.sell();
  if(normal<=0)return normal;
  int unit=cap(goods.key(),Integer.MAX_VALUE);
  return (int)Math.min(normal,(long)unit*goods.count()/100);
 }
 static int cap(String key,int existing){
  var cost=potentials(ServerLifecycleHooks.getCurrentServer()).get(key);
  return Math.min(existing,capCents(cost));
 }
}
