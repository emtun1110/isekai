package vn.isekai;

import java.time.Instant;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Weekly exploration, ore, fishing and collections. Uses existing durable earned chest ledger. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWorldChill {
 static final String KEY="ikWorldChill0334",PENDING="ikWorldChillPendingTickets";
 record Ore(ServerPlayer p,ServerLevel l,BlockPos pos,BlockState before){}
 static final List<Ore> ores=new ArrayList<>();
 static boolean eligible(ServerPlayer p){return !(p instanceof net.minecraftforge.common.util.FakePlayer)&&PactWildEvents.eligible(p)&&p.m_284548_()==p.m_20194_().m_129783_();}
 static long now(){return PactWorldWeekly.week(Instant.now());}
 static PactWorldWeekly state(ServerPlayer p){return new PactWorldWeekly(now(),PactGift3.wallet(p).m_128469_(KEY));}
 static void save(ServerPlayer p,PactWorldWeekly w){
  var root=PactGift3.wallet(p);root.m_128365_(KEY,w.tag());PactGift3.save(p,root);
 }
 static void collectTicket(ServerPlayer p,PactWorldWeekly w,int objective){
  if(!w.claim(objective))return;
  var root=PactGift3.wallet(p).m_6426_();var bag=PactGift.child(root,"vanbao14");
  int old=Math.max(0,bag.m_128451_("ticket"));int pending=Math.max(0,root.m_128451_(PENDING));
  if(old<1000000){bag.m_128405_("ticket",old+1);PactGift3.send(p,"§bKhám Phá tuần: +1 vé thường.");}
  else root.m_128405_(PENDING,Math.min(1000000,pending+1));
  root.m_128365_("vanbao14",bag);root.m_128365_(KEY,w.tag());PactGift3.save(p,root);
 }
 static void drain(ServerPlayer p){
  var root=PactGift3.wallet(p);int pending=root.m_128451_(PENDING);if(pending<=0)return;
  var bag=PactGift.child(root,"vanbao14");int old=Math.max(0,bag.m_128451_("ticket"));int n=Math.min(pending,Math.max(0,1000000-old));
  if(n<=0)return;bag.m_128405_("ticket",old+n);root.m_128365_("vanbao14",bag);root.m_128405_(PENDING,pending-n);PactGift3.save(p,root);
 }
 static void chest(ServerPlayer p,PactWorldWeekly w,int objective,String type){
  if((w.paid&(1<<objective))!=0||!(objective==4?w.all():w.complete(objective)))return;
  String key="world:weekly:"+w.week+":"+objective;
  // The durable source is idempotent even if the receipt was saved but this
  // weekly completion bit was not yet written. Existing pending path handles
  // temporarily full/invalid treasure configuration.
  try{
   PactTreasure.issue(p,key,type);w.claim(objective);save(p,w);
   PactGift3.send(p,"§6Khám Phá tuần: nhận rương thưởng.");
  }catch(java.io.IOException|IllegalArgumentException ex){
   PactTreasure.earned(p,key,type);
   if(PactGift3.wallet(p).m_128469_("ikTreasurePending0323").m_128441_(key)){w.claim(objective);save(p,w);}
  }
 }
 static void settle(ServerPlayer p,PactWorldWeekly w){
  for(int i:new int[]{0,1,3})if(w.complete(i)&&(w.paid&(1<<i))==0)collectTicket(p,w,i);
  chest(p,w,2,"grade_ii");chest(p,w,4,"weekly");drain(p);
 }
 static PactWorldWeekly live(ServerPlayer p){
  var old=PactGift3.wallet(p).m_128469_(KEY);long time=now(),previous=old.m_128454_("week");
  if(old.m_128441_("week")&&previous<time)settle(p,new PactWorldWeekly(previous,old));
  return state(p);
 }
 static void record(ServerPlayer p,int kind,String id){
  if(!eligible(p))return;var w=live(p);
  boolean changed=switch(kind){case 0->w.fish(id);case 1->w.ore(id);case 2->w.biome(id);default->false;};
  if(changed)save(p,w);settle(p,w);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void fish(ItemFishedEvent e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!eligible(p))return;
  for(var item:e.getDrops())if(!item.m_41619_()){
   var key=ForgeRegistries.ITEMS.getKey(item.m_41720_());if(key!=null){record(p,0,key.toString());return;}
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void mine(BlockEvent.BreakEvent e){
  if(e.isCanceled()||!(e.getPlayer() instanceof ServerPlayer p)||!eligible(p)||!PactOreProvenance.ore(e.getState())||ores.size()>=128)return;
  if(!PactOreProvenance.naturalBreak(e))return;
  // Defer until block actually changes, so canceled breaks cannot farm.
  ores.add(new Ore(p,p.m_284548_(),e.getPos().m_7949_(),e.getState()));
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  if(!ores.isEmpty()){
   var batch=new ArrayList<>(ores);ores.clear();
   Set<BlockPos> unique=new HashSet<>();
   for(var row:batch)if(eligible(row.p())&&row.l()==row.p().m_284548_()&&row.l().m_46805_(row.pos())&&unique.add(row.pos())&&!row.l().m_8055_(row.pos()).equals(row.before())){
    var key=ForgeRegistries.BLOCKS.getKey(row.before().m_60734_());if(key!=null)record(row.p(),1,key.toString());
   }
  }
  if(e.getServer().m_129921_()%100!=0)return;
  for(var p:e.getServer().m_129783_().m_6907_())if(eligible(p)){
   var key=PactWildEvents.biome(p.m_284548_(),p.m_20183_());record(p,2,key);
  }
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){ores.clear();}
}
