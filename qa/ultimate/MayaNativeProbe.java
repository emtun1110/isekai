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
  var ui=new PactHarbor(owner,b);ui.tab=17;PactMayaWork.render(ui);
  need(ui.lines.stream().anyMatch(x->x.contains("Chiến tích"))&&ui.lines.stream().anyMatch(x->x.contains("Trang trí nhà riêng")),"actual server board rows");
  System.out.println("NATIVE MAYA WORK WRITE PASS");
 }
 static void read(MinecraftServer s,ServerLevel l){
  var owner=actor(s,l,OWNER,"MayaOwner");
  var plan=PactMayaWork.get(owner,OWNER);
  need(plan!=null&&plan.complete()&&plan.contributors().equals(List.of(OWNER,HELPER,OWNER,OWNER))&&!plan.helpers().contains(HELPER),"real restart progress and revoke");
  need(PactMayaWork.decor(owner,OWNER)==2,"real restart decor receipt");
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
