package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static vn.isekai.ConversionForgeCheck.*;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import static vn.isekai.PactConversionMath.*;

/** Native cutting-board and authoritative merchant/modern appraisal regression. */
@Mod.EventBusSubscriber(modid="isekai")
public final class CuttingEconomyForgeCheck {
 static Map<String,Integer> cut(ServerPlayer p,ServerLevel level,String input,int qty,BlockPos pos){
  var old=level.m_8055_(pos);
  var region=new AABB(pos).m_82400_(4.0);
  var original=level.m_6443_(ItemEntity.class,region,e->true);
  var seen=new HashSet<>(original);
  var result=new TreeMap<String,Integer>();
  var tool=item("farmersdelight:iron_knife",1);
  check(!tool.m_41619_(),"native knife available");
  try{
   level.m_7731_(pos,Island.block("farmersdelight:cutting_board"),3);
   check(level.m_7702_(pos) instanceof CuttingBoardBlockEntity,"native cutting board entity");
   var board=(CuttingBoardBlockEntity)level.m_7702_(pos);
   for(int i=0;i<qty;i++){
    consume(p,input,1);
    check(board.addItem(item(input,1)).m_41619_(),"native board places one source");
    check(board.processStoredItemUsingTool(tool,p)&&board.isEmpty(),"native board consumes placed source");
    for(var e:level.m_6443_(ItemEntity.class,region,e->!seen.contains(e))){
     var out=e.m_32055_();
     check(out.m_41783_()==null,"native ordinary output has no authored NBT");
     result.merge(PactAppraisal.id(out),out.m_41613_(),Integer::sum);
     e.m_146870_();seen.add(e);
    }
   }
   check(tool.m_41773_()==qty,"native tool durability consumed");
   check(count(p,input)==0,"all purchased input cut");
   for(var out:result.entrySet())give(p,item(out.getKey(),1),out.getValue());
  }finally{
   for(var e:level.m_6443_(ItemEntity.class,region,e->!original.contains(e)))e.m_146870_();
   level.m_7731_(pos,old,3);
  }
  return result;
 }
 static void transaction(MinecraftServer s,ServerLevel l,String input,int qty,Map<String,Integer> expected,BlockPos pos,int nonce){
  var p=player(s,l,"CuttingEconomic"+nonce);
  if(Isekai.dim(l).equals(Retreat.LAND))p.m_7678_(0,286,40,0,0);
  int paid=buy(p,input,1,qty);
  var outputs=cut(p,l,input,qty,pos);
  check(outputs.equals(expected),"native multi-output exact "+outputs);
  // Use one authoritative modern quotation for every stack, including multiple output species.
  check(PactAppraisal.action(p,"appraisal open "+nonce)==1,"open native output resale");
  int rows=0;
  var f=PactAppraisalShop.frame(p);
  for(int i=0;i<36;i++){
   var stack=p.m_150109_().m_8020_(i);
   if(!stack.m_41619_()&&outputs.containsKey(PactAppraisal.id(stack))&&PactAppraisal.price(stack,stack.m_41613_())>0){
    check(f.views().get(i).sale(),"native output not protected: "+f.views().get(i).reason());
    check(PactAppraisal.action(p,"appraisal pick "+f.session()+" "+f.revision()+" "+i+" "+(rows++==0?0:1))==1,"native selection");
    f=PactAppraisalShop.frame(p);
   }
  }
  int resale=f.coins();
  if(rows>0){
   BigInteger before=Isekai.book(p).coin();
   String sale="appraisal sell "+f.session()+" "+f.revision()+" "+f.quote();
   check(PactAppraisal.action(p,sale)==1&&PactAppraisal.action(p,sale)==0,"native output resale once only");
   check(Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(resale))),"native resale exact wallet");
  }
  PactAppraisalShop.close(p);
  int remainder=0;for(var x:p.m_150109_().f_35974_)if(!x.m_41619_())remainder+=PactAppraisal.price(x,x.m_41613_());
  System.out.println("CUTTING ECONOMY ACTUAL "+input+" cost="+paid+" resale="+resale+" remainder="+remainder+" outputs="+outputs);
  check(resale+remainder<paid,"native cutting overvaluation");
 }
 record QuoteChange(String key,int count,int before,int after){}
 static void quoteDistribution(MinecraftServer s,Map<String,Cost> old){
  var p=player(s,s.m_129783_(),"CuttingQuoteAudit");var changes=new ArrayList<QuoteChange>();var categories=new TreeMap<String,Integer>();
  int checked=0,unchanged=0;
  var registry=net.minecraftforge.registries.ForgeRegistries.ITEMS;
  for(var id:new TreeSet<>(registry.getKeys())){
   var stack=new net.minecraft.world.item.ItemStack(registry.getValue(id));
   if(stack.m_41619_()||PactGearAffixes.family(stack)>0||PactAppraisal.rank(stack)>0)continue;
   // Compare ordinary actual sale-eligible stock, not authored special NBT,
   // protected containers/quest objects, or paid/rare equipment.
   var tag=stack.m_41783_();if(tag!=null&&!tag.m_128431_().isEmpty()&&!(tag.m_128431_().size()==1&&tag.m_128431_().contains("Damage")&&tag.m_128451_("Damage")==0))continue;
   int qty=Math.min(64,stack.m_41741_());stack.m_41764_(qty);
   if(!PactAppraisal.reason(p,1,stack).isEmpty())continue;
   String key=id.toString();
   int before=(int)((long)Math.min(PactAppraisal.freshUnitCeiling(key),capCents(old.get(key)))*qty/100);
   int after=PactAppraisal.price(stack,qty);
   check(after<=before,"native cutting cannot increase existing ordinary appraisal quote "+key);
   checked++;
   if(after==before){unchanged++;continue;}
   changes.add(new QuoteChange(key,qty,before,after));
   categories.merge(id.m_135827_()+"/"+(stack.m_41720_() instanceof net.minecraft.world.item.BlockItem?"block":"item"),1,Integer::sum);
  }
  changes.sort(Comparator.<QuoteChange>comparingInt(x->x.before-x.after).reversed().thenComparing(QuoteChange::key));
  System.out.println("CUTTING ORDINARY QUOTES PASS checked="+checked+" changed="+changes.size()+" unchanged="+unchanged+" categories="+categories);
  for(var ch:changes.stream().limit(20).toList())System.out.println("CUTTING ORDINARY QUOTE CHANGE "+ch);
  // Preserve the full precise old graph invariant, even after native
  // bundles introduce new reachable input paths.
 }
 static void oldGraphInvariants(MinecraftServer s,Map<String,Cost> prices,List<Recipe> graph){
  for(var entry:PactConversionCap.merchantCosts().entrySet())
   check(prices.get(entry.getKey()).compareTo(entry.getValue())<=0,"old merchant potential bound "+entry.getKey());
  int known=0;
  for(var r:graph){
   Cost total=ZERO;boolean complete=true;
   for(var alternatives:r.ingredients()){
    Cost best=null;
    for(var op:alternatives){
     Cost in=prices.get(op.item());if(in==null)continue;
     Cost rem=op.remainder()==null?ZERO:prices.get(op.remainder());
     check(rem!=null&&in.compareTo(rem.times(op.count()))>=0,"old returned container bound");
     best=minimum(best,in.minusFloor(rem.times(op.count())));
    }
    if(best==null){complete=false;break;}total=total.plus(best);
   }
   if(complete){check(prices.get(r.output())!=null&&prices.get(r.output()).times(r.quantity()).compareTo(total)<=0,"old ordinary recipe remains bounded "+r);known++;}
  }
  for(var row:Catalog.ALL){var c=prices.get(row.key());if(c!=null)check(Cost.of(PactConversionCap.catalogSell(row),row.count()).compareTo(c)<=0,"legacy resale remains bounded "+row.key());}
  for(var row:Economy.FARM){
   var key=PactAppraisal.id(new net.minecraft.world.item.ItemStack(Economy.item(row.key())));var c=prices.get(key);
   int value=row.price()*3/2;value+=value*20/100;
   if(c!=null)check(Cost.of(value,row.qty()).compareTo(c)<=0,"legacy farm sale remains bounded "+key);
  }
  System.out.println("CUTTING PRIOR GRAPH PASS recipes="+graph.size()+" reachable="+known+" legacy fixed prices bounded");
 }
 static void graph(MinecraftServer s){
  var prices=PactConversionCap.potentials(s);var graph=PactConversionCap.recipeGraph(s);
  int total=0,proven=0,selfReturn=0,unreachable=0;
  for(var generic:s.m_129894_().m_44051_())if(generic instanceof CuttingBoardRecipe recipe){
   total++;
   var outputs=new TreeMap<String,Integer>();
   for(var x:recipe.getResults())outputs.merge(PactAppraisal.id(x),x.m_41613_(),Integer::sum);
   var inputs=new TreeSet<String>();
   for(var slot:recipe.m_7527_())for(var x:slot.m_43908_())inputs.add(PactAppraisal.id(x));
   if(inputs.stream().anyMatch(outputs::containsKey)){selfReturn++;continue;}
   Cost cheapest=null;
   for(String in:inputs)cheapest=minimum(cheapest,prices.get(in));
   if(cheapest==null){unreachable++;continue;}
   Cost value=ZERO;
   for(var out:outputs.entrySet()){
    var c=prices.get(out.getKey());check(c!=null,"reachable cut result has potential "+recipe.m_6423_()+" "+out);
    value=value.plus(c.times(out.getValue()));
   }
   check(value.compareTo(cheapest)<=0,"sum of all native cut results bounded "+recipe.m_6423_());
   proven++;
  }
  check(total>=72&&proven>=15&&selfReturn==1&&total==proven+selfReturn+unreachable,"native recipe coverage "+total+"/"+proven+"/"+selfReturn+"/"+unreachable);
  // Compare actual original 0.3.15 ordinary 64-count quotes for common
  // raw goods. Cooking/cutting must not flatten unrelated stock values.
  var original=Map.of("coal",90,"iron_ingot",263,"gold_ingot",372,"diamond",1809,"emerald",620,"netherite_ingot",19584,"oak_log",16,"cherry_log",16,"cobblestone",10);
  var old=solve(PactConversionCap.merchantCosts(),graph);
  quoteDistribution(s,old);oldGraphInvariants(s,prices,graph);
  var zeros=new TreeSet<String>();prices.forEach((k,v)->{if(v.equals(ZERO))zeros.add(k);});
  int changed=0;for(var entry:old.entrySet())if(!entry.getValue().equals(prices.get(entry.getKey())))changed++;
  System.out.println("CUTTING POTENTIAL DIAGNOSTIC previous="+old.size()+" current="+prices.size()+" changed_existing="+changed+" zero="+zeros.size()+" "+zeros);
  for(var x:original.entrySet())System.out.println("CUTTING RAW GUARD "+x.getKey()+" quote="+PactAppraisal.price(item(x.getKey(),64),64)+" expected="+x.getValue()+" previousCost="+old.get("minecraft:"+x.getKey())+" currentCost="+prices.get("minecraft:"+x.getKey()));
  for(var x:original.entrySet())check(PactAppraisal.price(item(x.getKey(),64),64)==x.getValue(),"unchanged raw value "+x.getKey());
  check(zeros.isEmpty(),"no zero acquisition potential in shipped recipe graph");
  System.out.println("CUTTING GRAPH FORGE PASS native="+total+" reachable="+proven+" selfReturn="+selfReturn+" unreachable="+unreachable+" graph="+graph.size());
 }
 static void legacyCut(MinecraftServer s){
  var level=s.m_129783_();var p=player(s,level,"CuttingLegacy");
  int cost=buy(p,"farmersdelight:wheat_dough",1,8);
  var output=cut(p,level,"farmersdelight:wheat_dough",8,new BlockPos(9,301,9));
  check(output.equals(Map.of("farmersdelight:raw_pasta",8)),"native dough cut output");
  var row=Arrays.stream(Catalog.ALL).filter(x->x.key().equals("farmersdelight:raw_pasta")).findFirst().orElseThrow();
  int resale=PactConversionCap.catalogSell(row);
  check(resale>0&&resale<cost,"legacy cut resale positive and below cost");
  var before=Isekai.book(p).coin();
  Shop14.trade(p,row,1,true,resale);
  check(count(p,row.key())==0&&Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(resale))),"actual legacy cut settlement");
  Shop14.trade(p,row,1,true,resale);
  check(Isekai.book(p).coin().equals(before.add(BigInteger.valueOf(resale))),"legacy replay denied");
  System.out.println("CUTTING LEGACY FORGE PASS");
 }
 static void run(MinecraftServer s){
  ServerLevel maya=null;
  for(var l:s.m_129785_())if(Isekai.dim(l).equals(Retreat.LAND))maya=l;
  check(maya!=null,"market dimension available");
  transaction(s,maya,"pumpkin_pie",12,Map.of("farmersdelight:pumpkin_pie_slice",48),new BlockPos(0,286,40),9301);
  var level=s.m_129783_();
  transaction(s,level,"cooked_chicken",12,Map.of("farmersdelight:cooked_chicken_cuts",24,"minecraft:bone_meal",12),new BlockPos(7,301,7),9302);
  legacyCut(s);graph(s);
 }
 static void lockZero(MinecraftServer s){
  var p=player(s,s.m_129783_(),"ZeroValueLock");
  var weapon=item("wooden_sword",1);
  p.m_150109_().m_6836_(1,weapon);
  check(PactAppraisal.price(weapon,1)==0&&PactAppraisal.reason(p,1,weapon).isEmpty(),"ordinary no-value eligible gear fixture");
  check(PactAppraisal.action(p,"appraisal open 9303")==1,"open lock fixture");
  var f=PactAppraisalShop.frame(p);
  check(f.views().get(1).reason().equals("Chưa đủ giá trị 1 xu"),"sale-only reason");
  check(PactAppraisal.action(p,"appraisal lock "+f.session()+" "+f.revision()+" 1")==1&&Pact.locked(weapon),"no-value eligible gear lock");
  f=PactAppraisalShop.frame(p);
  check(f.views().get(1).reason().equals("Món đã khóa"),"actual lock status");
  check(PactAppraisal.action(p,"appraisal lock "+f.session()+" "+f.revision()+" 1")==1&&!Pact.locked(weapon),"unlock no-value item");
  PactAppraisalShop.close(p);
  p.m_150109_().f_35977_=1;
  check(PactAppraisal.action(p,"appraisal open 9304")==1,"open while holding low value item");
  f=PactAppraisalShop.frame(p);
  check(PactAppraisal.action(p,"appraisal lock "+f.session()+" "+f.revision()+" 1")==0&&!Pact.locked(weapon),"current hand remains protected");
  PactAppraisalShop.close(p);
  p.m_150109_().f_35977_=8;weapon.m_41784_().m_128405_("quest",1);
  check(PactAppraisal.action(p,"appraisal open 9305")==1,"open while quest gear exists");
  f=PactAppraisalShop.frame(p);
  check(PactAppraisal.action(p,"appraisal lock "+f.session()+" "+f.revision()+" 1")==0&&!Pact.locked(weapon),"special quest data remains protected");
  PactAppraisalShop.close(p);
 }
 @SubscribeEvent public static void verify(ServerStartedEvent e){
  var s=e.getServer();var prior=Star.srv;Star.srv=s;
  try{run(s);System.out.println("CUTTING ECONOMY FORGE PASS");}
  catch(Throwable t){t.printStackTrace();System.out.println("CUTTING ECONOMY FORGE FAIL");}
  finally{Star.srv=prior;}
  try{lockZero(s);System.out.println("APPRAISAL ZERO VALUE LOCK FORGE PASS");}
  catch(Throwable t){t.printStackTrace();System.out.println("APPRAISAL ZERO VALUE LOCK FORGE FAIL");}
 }
}
