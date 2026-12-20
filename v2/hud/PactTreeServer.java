package vn.isekai;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactTreeTxn.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactTreeServer {
 private static final String KEY="skill_tree_400_v1";
 private static final long VIEW_SPACING=120_000_000L,MUTATION_SPACING=80_000_000L;
 private static final class Peer{
  final Session session=new Session();
  long nextView,nextMutation;
  boolean viewed,changed;
 }
 private static final Map<ServerPlayer,Peer> peers=new WeakHashMap<>();
 static PactTreeBalance.State stored(ServerPlayer p){
  var tree=Isekai.data(p).m_128469_(KEY);
  return decode(tree.m_128461_("ranks"),tree.m_128451_("highest"),tree.m_128451_("revision"));
 }
 static PactTreeBalance.State allocation(ServerPlayer p){
  var saved=Isekai.data(p).m_128469_(KEY);
  return saved.m_128451_("revision")<=0?null:decode(saved.m_128461_("ranks"),saved.m_128451_("highest"),saved.m_128451_("revision"));
 }
 private static void save(ServerPlayer p,PactTreeBalance.State s){
  var tree=new CompoundTag();
  tree.m_128405_("highest",s.highest());
  tree.m_128405_("revision",s.revision());
  tree.m_128359_("ranks",encode(s));
  Isekai.data(p).m_128365_(KEY,tree);
 }
 private static PactTreeBalance.State observe(ServerPlayer p){
  var ledger=stored(p);var journey=Isekai.book(p);
  int current=level(Pact.lv(p),journey.read("asc").signum()>0,journey.read("ascN"));
  var state=ledger.observe(current);
  if(state!=ledger)save(p,state);
  return state;
 }
 static String handle(ServerPlayer p,int op,int node,int revision,int quote,int serial){
  return handleAt(p,op,node,revision,quote,serial,System.nanoTime());
 }
 static String handleAt(ServerPlayer p,int op,int node,int revision,int quote,int serial,long now){
  if(p==null||serial<=0||op<VIEW||op>CANCEL||revision<0||quote<0||node<0||node>=PactTreeBalance.COUNT)return null;
  if(op==VIEW&&(node!=0||quote!=0))return null;
  var peer=peers.computeIfAbsent(p,k->new Peer());
  if(op==VIEW){
   if(peer.viewed&&now-peer.nextView<0)return null;
   peer.viewed=true;peer.nextView=now+VIEW_SPACING;
  }else {
   if(peer.changed&&now-peer.nextMutation<0)return null;
   peer.changed=true;peer.nextMutation=now+MUTATION_SPACING;
  }
  var state=observe(p);
  var wallet=Isekai.book(p);
  boolean safe=op==VIEW||op==CANCEL||Star.free(p)&&Pact.idle(p)&&!PactRescue.fallen(p)&&PactEncounter.room(p)==null;
  var result=peer.session.request(state,op,node,revision,quote,now,wallet::spend,safe);
  if(result.state()!=state)save(p,result.state());
  return format(serial,result.state(),p,result.quote(),result.refund(),result.status());
 }
 private static String format(int serial,PactTreeBalance.State s,ServerPlayer p,int quote,int refund,String status){
  String xu=Isekai.book(p).coin().toString();
  if(xu.length()>256)xu="9".repeat(256); // cap display only; actual debit uses the original BigInteger wallet
  return serial+"|"+s.revision()+"|"+s.highest()+"|"+s.available()+"|"+xu+"|"+
    quote+"|"+refund+"|"+status+"\n"+encode(s)+"\n"+effects();
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)observe(p);}
 @SubscribeEvent
 public static void departed(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)peers.remove(p);}
 @SubscribeEvent
 public static void cloneTree(PlayerEvent.Clone e){
  if(e.getOriginal() instanceof ServerPlayer old&&e.getEntity() instanceof ServerPlayer fresh){
   var original=Isekai.data(old).m_128469_(KEY);
   if(original.m_128451_("highest")>0)Isekai.data(fresh).m_128365_(KEY,original.m_6426_());
   peers.remove(old);
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent e){
  if(e.getEntity() instanceof ServerPlayer p){observe(p);peers.remove(p);}
 }
 @SubscribeEvent
 public static void tick(TickEvent.PlayerTickEvent e){
  if(e.phase==TickEvent.Phase.END&&e.player instanceof ServerPlayer p&&p.m_9236_().m_46467_()%20==0)observe(p);
 }
}
