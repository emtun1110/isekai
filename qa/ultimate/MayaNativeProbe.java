package vn.isekai;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Disposable actual Forge world; controlled synthetic actors, not a walking benchmark. */
@Mod.EventBusSubscriber(modid="isekai")
public final class MayaNativeProbe {
 static final UUID OWNER=new UUID(55,1),HELPER=new UUID(55,2),VISITOR=new UUID(55,3);
 static final List<ServerPlayer> added=new ArrayList<>();
 static List<ServerPlayer> players;static Map<UUID,ServerPlayer> lookup;
 static void need(boolean v,String message){if(!v)throw new AssertionError(message);}
 @SuppressWarnings("unchecked") static void bind(MinecraftServer s)throws Exception{
  var f=PlayerList.class.getDeclaredField("f_11196_");f.setAccessible(true);
  var g=PlayerList.class.getDeclaredField("f_11197_");g.setAccessible(true);
  players=(List<ServerPlayer>)f.get(s.m_6846_());lookup=(Map<UUID,ServerPlayer>)g.get(s.m_6846_());
 }
 static ServerPlayer actor(MinecraftServer s,ServerLevel l,UUID id,String name){
  var p=new ServerPlayer(s,l,new GameProfile(id,name)){
   @Override public void m_213846_(Component c){}
   @Override public void m_5661_(Component c,boolean overlay){}
  };
  p.f_8906_=new ServerGamePacketListenerImpl(s,new Connection(PacketFlow.SERVERBOUND){
   @Override public void m_129512_(Packet<?> x){}
   @Override public void m_243124_(Packet<?> x,PacketSendListener c){}
  },p);
  p.m_143403_(GameType.SURVIVAL);players.add(p);lookup.put(id,p);added.add(p);return p;
 }
 static void at(ServerPlayer p,int site){
  var d=PactEstate.DEST[site];p.m_7678_(d[0]+.5,286,PactVale.Z+d[1]+.5,0,0);
 }
 static void write(MinecraftServer s,ServerLevel l)throws Exception{
  var owner=actor(s,l,OWNER,"MayaOwner");var helper=actor(s,l,HELPER,"MayaHelper");var visitor=actor(s,l,VISITOR,"MayaVisitor");
  // The fixture represents an already-built Tân làng. Only its isolated
  // world data is initialized; production creation rules remain unchanged.
  var b=new PactBloom(Pact.world(owner),OWNER.toString());Realm.put(b.w,"vale",33);
  b.put("jade",123);b.put("m0",7);int xp=b.shared("xp");
  at(owner,6);need(!PactMayaWork.start(owner,0,null).startsWith("Đã nhận"),"wrong site rejected");
  at(owner,4);at(helper,4);at(visitor,4);
  need(PactMayaWork.start(owner,0,null).startsWith("Đã nhận"),"real start");
  var plan=PactMayaWork.get(owner,OWNER);
  need(!PactMayaWork.step(visitor,OWNER,plan).startsWith("Đã góp"),"default guest denied");
  need(PactMayaWork.step(owner,OWNER,plan).startsWith("Đã góp"),"owner market step");
  plan=PactMayaWork.get(owner,OWNER);
  need(PactMayaWork.permission(owner,HELPER,true,plan).startsWith("Đã cấp"),"owner help permission");
  plan=PactMayaWork.get(owner,OWNER);
  at(helper,5);
  need(!PactMayaWork.step(helper,OWNER,plan).startsWith("Đã góp"),"tool required");
  helper.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","water_bucket"))));
  var held=helper.m_21205_().m_41777_();
  need(PactMayaWork.step(helper,OWNER,plan).startsWith("Đã góp")&&ItemStack.m_150942_(held,helper.m_21205_()),"helper waters no item loss");
  need(!PactMayaWork.step(owner,OWNER,plan).startsWith("Đã góp"),"stale click denied");
  plan=PactMayaWork.get(owner,OWNER);
  need(PactMayaWork.permission(owner,HELPER,false,plan).startsWith("Đã thu"),"revoke");
  at(helper,8);plan=PactMayaWork.get(owner,OWNER);
  need(!PactMayaWork.step(helper,OWNER,plan).startsWith("Đã góp"),"revoked actor denied");
  at(owner,8);need(PactMayaWork.step(owner,OWNER,plan).startsWith("Đã góp"),"workshop");
  at(owner,6);need(PactMayaWork.step(owner,OWNER,PactMayaWork.get(owner,OWNER)).startsWith("Hoàn thành"),"harbor");
  need(PactMayaWork.finished(owner,OWNER)&&b.g("jade")==123&&b.g("m0")==7&&b.shared("xp")==xp,"no economy or progression changes");
  // Owned personal plot, isolated support block. Existing block must be kept.
  int plot=1,id=7;b.put("plot8",plot);Realm.put(b.w,"port"+id,9);
  var pos=PactIsles.pos(id,4,1,9);
  l.m_6325_(pos.m_123341_()>>4,pos.m_123343_()>>4);
  l.m_7731_(pos.m_7495_(),Island.block("grass_block"),2);
  l.m_7731_(pos,Island.block("diamond_block"),2);
  owner.m_7678_(pos.m_123341_()+.5,286,pos.m_123343_()+2.5,0,0);
  need(PactMayaWork.decorate(owner,-1,2).startsWith("Vị trí có")&&l.m_8055_(pos).equals(Island.block("diamond_block")),"existing block preserved");
  l.m_7731_(pos,Island.block("air"),2);
  need(PactMayaWork.decorate(owner,-1,1).startsWith("Đã đổi")&&l.m_8055_(pos).equals(Island.block("flowering_azalea")),"visible decor");
  need(PactMayaWork.decorate(owner,1,2).startsWith("Đã đổi")&&l.m_8055_(pos).equals(Island.block("lantern")),"only own decor replaced");
  need(PactMayaWork.decor(owner,OWNER)==2,"decor state");
  visitor.m_7678_(pos.m_123341_()+.5,286,pos.m_123343_()+2.5,0,0);
  need(!PactMayaWork.decorate(visitor,2,-1).startsWith("Đã cất")&&l.m_8055_(pos).equals(Island.block("lantern")),"visitor cannot change owner decoration");
  // Built personal yard permissions are independent from HELP and default visit.
  var design=new PactIsles(id);
  need(design.cells.keySet().stream().noneMatch(q->PactMayaAccess.yard(id,q)),"reserved yard does not overwrite generated structures");
  var yard=PactIsles.pos(id,-4,1,11);
  l.m_6325_(yard.m_123341_()>>4,yard.m_123343_()>>4);
  l.m_7731_(yard.m_7495_(),Island.block("grass_block"),2);
  helper.m_7678_(yard.m_123341_()+1.5,286,yard.m_123343_()+.5,0,0);
  visitor.m_7678_(yard.m_123341_()+1.5,286,yard.m_123343_()+.5,0,0);
  need(PactMayaAccess.visit(visitor,id)&&!PactMayaAccess.mayBuild(l,visitor,yard,true),"default guest only visits");
  need(PactMayaAccess.update(owner,HELPER,0,PactMayaPermissions.BUILD).startsWith("Đã đổi")&&PactMayaAccess.mayBuild(l,helper,yard,true),"explicit bounded build");
  need(!PactMayaAccess.mayBuild(l,helper,pos,true),"legacy decor outside build permission");
  l.m_7731_(yard,Island.block("chest"),2);
  var entity=l.m_7702_(yard);
  need(entity instanceof net.minecraft.world.MenuProvider&&entity instanceof net.minecraft.world.Container,"actual storage block");
  var container=(net.minecraft.world.Container)entity;
  var valuable=new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","diamond")),7);
  container.m_6836_(0,valuable);
  need(!PactMayaAccess.mayStore(l,helper,yard,OWNER)&&!PactMayaAccess.mayBuild(l,helper,yard,false),"BUILD cannot extract storage");
  need(PactMayaAccess.update(owner,HELPER,1,PactMayaPermissions.STORE).startsWith("Đã đổi")&&PactMayaAccess.mayStore(l,helper,yard,OWNER),"explicit STORE");
  // Inject the click's exact real ticket in this synthetic actor fixture, then
  // actually open the Forge chest menu and revoke while it is open.
  PactMayaAccess.pending.put(helper,new PactMayaAccess.Pending(id,OWNER,yard,s.m_129921_()+20));
  helper.m_5893_((net.minecraft.world.MenuProvider)entity);
  need(helper.f_36096_!=helper.f_36095_&&PactMayaAccess.sessions.containsKey(helper),"real open container tracked");
  need(PactMayaAccess.update(owner,HELPER,3,PactMayaPermissions.STORE).startsWith("Đã đổi"),"revoke storage");
  need(helper.f_36096_==helper.f_36095_&&!PactMayaAccess.sessions.containsKey(helper)&&!PactMayaAccess.mayStore(l,helper,yard,OWNER),"revoke closes exact menu immediately");
  need(ItemStack.m_150942_(container.m_8020_(0),valuable),"actual chest contents preserved");
  need(!PactMayaAccess.update(owner,HELPER,3,PactMayaPermissions.STORE).startsWith("Đã đổi"),"stale permission quote");
  need(PactMayaAccess.update(owner,VISITOR,0,1).startsWith("Đã đổi"),"grant building");
  need(PactMayaAccess.update(owner,VISITOR,1,2).startsWith("Đã đổi"),"grant store");
  need(PactMayaAccess.update(owner,VISITOR,3,4).startsWith("Đã đổi"),"deny visit");
  need(!PactMayaAccess.visit(visitor,id)&&!PactMayaAccess.mayStore(l,visitor,yard,OWNER),"blocked visit");
  need(!PactMayaAccess.update(owner,VISITOR,4,2).startsWith("Đã đổi"),"cannot toggle hidden rights");
  need(PactMayaAccess.update(owner,VISITOR,4,4).startsWith("Đã đổi"),"visit only");
  need(PactMayaAccess.visit(visitor,id)&&!PactMayaAccess.mayBuild(l,visitor,yard,true)&&!PactMayaAccess.mayStore(l,visitor,yard,OWNER),"no dormant grants");
  // Existing authoritative ledger evidence, not a granted achievement.
  Pact.set(owner,"best34/Đơn/5/false/false",42);b.put("visit0",1);
  need(PactCollection.bosses(owner).get(java.math.BigInteger.valueOf(5))==42&&PactCollection.bosses(visitor).isEmpty(),"exact personal legacy boss evidence");
  need(PactCollection.careers(owner).size()==32&&PactCollection.cosmetic(owner).size()==58&&PactCollection.travel(owner).get(0).status()==2,"actual collection catalog");
  for(int slot=0;slot<3;slot++)need(!design.cells.containsKey(PactCollectionTrophy.pos(id,slot)),"trophy position never overwrites original template");
  var trophy=PactCollectionTrophy.pos(id,0);l.m_6325_(trophy.m_123341_()>>4,trophy.m_123343_()>>4);
  l.m_7731_(trophy.m_7495_(),Island.block("cherry_planks"),2);
  l.m_7731_(trophy,Island.block("diamond_block"),2);
  need(PactCollectionTrophy.apply(owner,id,0,0,true).startsWith("Có công trình")&&l.m_8055_(trophy).equals(Island.block("diamond_block")),"trophy preserves unknown existing block");
  l.m_7731_(trophy,Island.block("air"),2);
  need(PactCollectionTrophy.apply(owner,id,0,0,true).startsWith("Đã đặt")&&l.m_8055_(trophy).equals(Island.block("gold_block")),"physical trophy from proven record");
  need(!PactCollectionTrophy.apply(visitor,id,0,1,false).startsWith("Đã cất"),"visitor cannot remove trophy");
  need(PactCollectionTrophy.share(owner,id,0,0).startsWith("Đã đổi")&&PactCollectionTrophy.mask(PactCollectionTrophy.row(Pact.db(owner).root,OWNER),"public")==1,"explicit guest viewing");
  var table=PactIsles.decorPos(id,5);
  l.m_6325_(table.m_123341_()>>4,table.m_123343_()>>4);
  l.m_7731_(table,Island.block("bamboo_mosaic_slab"),2);
  need(PactCollectionTrophy.apply(owner,id,1,1,true).startsWith("Đã đặt"),"wall map installation");
  need(l.m_8055_(table).equals(Island.block("bamboo_mosaic_slab")),"tea table preserved");
  need(PactCollectionTrophy.apply(owner,id,1,3,false).startsWith("Đã cất"),"remove wall map only");
  for(int tier=0;tier<3;tier++){var temple=new PactIsles(id);temple.house(0,-6,tier);
   for(int part=0;part<3;part++)for(var q:PactMayaStyle.cells(id,part))need(!temple.cells.containsKey(q),"style disjoint in every house tier");
  }
  for(var q:PactMayaStyle.cells(id,0)){l.m_6325_(q.m_123341_()>>4,q.m_123343_()>>4);l.m_7731_(q.m_7495_(),Island.block("grass_block"),2);}
  var accents=PactMayaStyle.cells(id,0);
  l.m_7731_(accents.get(1),Island.block("diamond_block"),2);
  need(PactMayaStyle.apply(owner,id,0,-1,1).startsWith("Có công trình")&&l.m_8055_(accents.get(0)).m_60795_(),"multi-cell preflight prevents partial decor");
  l.m_7731_(accents.get(1),Island.block("air"),2);
  need(PactMayaStyle.apply(owner,id,0,-1,1).startsWith("Đã đổi")&&accents.stream().allMatch(q->l.m_8055_(q).equals(Island.block("prismarine_bricks"))),"physical facade variation");
  need(!PactMayaStyle.apply(visitor,id,0,1,2).startsWith("Đã đổi"),"guest cannot change owner style");
  var ui=new PactHarbor(owner,b);ui.tab=17;PactMayaWork.render(ui);
  need(ui.lines.stream().anyMatch(x->x.contains("Chiến tích"))&&ui.lines.stream().anyMatch(x->x.contains("Trang trí nhà riêng")),"actual server board rows");
  // Independent visitor's wind-route preserves the owner's existing plan.
  at(visitor,4);need(PactMayaWork.start(visitor,2,null).startsWith("Đã nhận"),"wind route begins");
  need(PactMayaWork.step(visitor,VISITOR,PactMayaWork.get(visitor,VISITOR)).startsWith("Đã góp"),"wind market");
  at(visitor,6);var wind=PactMayaWork.get(visitor,VISITOR);
  need(PactMayaWork.signalWind(visitor,VISITOR,wind).startsWith("Dải phao")&&wind.needsWind(),"native beacon clue");
  need(PactMayaWork.step(visitor,VISITOR,wind,(wind.wind()+1)%4).startsWith("Chưa đúng")&&wind.equals(PactMayaWork.get(visitor,VISITOR)),"wrong wind cannot advance");
  need(PactMayaWork.step(visitor,VISITOR,wind,wind.wind()).startsWith("Đã góp"),"correct wind");
  at(visitor,2);need(!PactMayaWork.step(visitor,VISITOR,PactMayaWork.get(visitor,VISITOR)).startsWith("Đã góp"),"site requires lantern");
  visitor.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","lantern"))));
  need(PactMayaWork.step(visitor,VISITOR,PactMayaWork.get(visitor,VISITOR)).startsWith("Đã góp")&&visitor.m_21205_().m_41613_()==1,"cave cue and lantern preserved");
  at(visitor,8);need(PactMayaWork.step(visitor,VISITOR,PactMayaWork.get(visitor,VISITOR)).startsWith("Hoàn thành"),"wind route complete");
  for(int task=3;task<8;task++){
   at(helper,4);at(visitor,4);
   need(PactMayaWork.start(helper,task,PactMayaWork.get(helper,HELPER)).startsWith("Đã nhận"),"start seasonal route "+task);
   need(PactMayaWork.permission(helper,VISITOR,true,PactMayaWork.get(helper,HELPER)).startsWith("Đã cấp"),"invite guest "+task);
   for(int k=0;k<4;k++){
    var active=PactMayaWork.get(helper,HELPER);
    var who=k%2==0?helper:visitor;
    at(who,active.site());
    var tool=PactMayaWork.requiredTool(active);
    if(!tool.isEmpty()){
     who.m_21008_(InteractionHand.MAIN_HAND,ItemStack.f_41583_);
     PactMayaWork.step(who,HELPER,active);
     need(PactMayaWork.get(helper,HELPER).equals(active),"no tool no contribution");
     who.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft",tool))));
    }
    var routeHeld=who.m_21205_().m_41777_();
    PactMayaWork.step(who,HELPER,active);
    PactMayaWork.step(who,HELPER,active);
    need(PactMayaWork.get(helper,HELPER).progress()==k+1&&ItemStack.m_150942_(routeHeld,who.m_21205_()),"one step, no double charge");
   }
  }
  System.out.println("NATIVE MAYA WORK WRITE PASS");
 }
 static void read(MinecraftServer s,ServerLevel l){
  var owner=actor(s,l,OWNER,"MayaOwner");var visitor=actor(s,l,VISITOR,"MayaVisitor");
  need(PactMayaWork.get(visitor,HELPER).contributors().equals(List.of(HELPER,VISITOR,HELPER,VISITOR)),"festival history after restart");
  need(PactMayaWork.get(visitor,VISITOR)!=null&&PactMayaWork.get(visitor,VISITOR).complete()&&PactMayaWork.get(visitor,VISITOR).task()==2,"wind route persists");
  var plan=PactMayaWork.get(owner,OWNER);
  need(plan!=null&&plan.complete()&&plan.contributors().equals(List.of(OWNER,HELPER,OWNER,OWNER))&&!plan.helpers().contains(HELPER),"real restart progress and revoke");
  need(PactMayaWork.decor(owner,OWNER)==2,"real restart decor receipt");
  need(PactMayaAccess.flags(Pact.db(owner).root,OWNER,HELPER)==PactMayaPermissions.BUILD&&PactMayaAccess.flags(Pact.db(owner).root,OWNER,VISITOR)==0,"real restart access flags");
  var yard=PactIsles.pos(7,-4,1,11);l.m_6325_(yard.m_123341_()>>4,yard.m_123343_()>>4);
  need(l.m_7702_(yard) instanceof net.minecraft.world.Container c&&c.m_8020_(0).m_41613_()==7,"real restart chest contents");
  var trophy=PactCollectionTrophy.pos(7,0);l.m_6325_(trophy.m_123341_()>>4,trophy.m_123343_()>>4);
  need(l.m_8055_(trophy).equals(Island.block("gold_block"))&&PactCollectionTrophy.mask(PactCollectionTrophy.row(Pact.db(owner).root,OWNER),"public")==1,"real restart exhibit and visibility");
  var accents=PactMayaStyle.cells(7,0);for(var q:accents)l.m_6325_(q.m_123341_()>>4,q.m_123343_()>>4);
  need(PactMayaStyle.prior(PactMayaStyle.record(Pact.db(owner).root,OWNER),0)==1&&accents.stream().allMatch(q->l.m_8055_(q).equals(Island.block("prismarine_bricks"))),"actual restart facade and record");
  var pos=PactIsles.pos(7,4,1,9);l.m_6325_(pos.m_123341_()>>4,pos.m_123343_()>>4);
  need(l.m_8055_(pos).equals(Island.block("lantern")),"real restart visible block");
  owner.m_7678_(pos.m_123341_()+.5,286,pos.m_123343_()+2.5,0,0);
  need(PactMayaWork.decorate(owner,2,-1).startsWith("Đã cất")&&l.m_8055_(pos).m_60795_(),"remove only recorded block");
  System.out.println("NATIVE MAYA WORK READ PASS");
 }
 @SubscribeEvent public static void run(ServerStartedEvent e){
  String phase=System.getProperty("isekai.ultimateMayaQA","");
  if(!Set.of("write","read").contains(phase))return;
  var s=e.getServer();
  try{
   bind(s);ServerLevel land=null;for(var l:s.m_129785_())if(Isekai.dim(l).equals("isekai:maydao"))land=l;
   need(land!=null,"Maya dimension");
   if(phase.equals("write"))write(s,land);else read(s,land);
  }catch(Throwable ex){System.out.println("NATIVE MAYA WORK FAIL");ex.printStackTrace();}
  finally{if(players!=null)players.removeAll(added);if(lookup!=null)for(var p:added)lookup.remove(p.m_20148_());}
 }
}
