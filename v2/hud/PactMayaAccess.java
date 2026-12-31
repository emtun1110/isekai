package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactMayaPermissions.*;

/** Server authority over personal plots. Never expands original public-land permissions. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactMayaAccess {
 static final String KEY="mayaAccess51";
 static final Set<String> STORAGE=Set.of("chest","trapped_chest","barrel");
 static final Map<ServerPlayer,Pending> pending=new WeakHashMap<>();
 static final Map<ServerPlayer,Session> sessions=new WeakHashMap<>();
 record Pending(int plot,UUID owner,BlockPos source,int expires){}
 record Session(int plot,UUID owner,BlockPos source,AbstractContainerMenu menu){}
 // Invalidate ownership even when a replacement has exactly the same block state.
 static void forgetDecoration(net.minecraftforge.event.level.BlockEvent event){
  if(!(event.getLevel() instanceof ServerLevel l)||!maya(l))return;
  var pos=event.getPos();int id=personal(pos);if(id<7)return;
  for(int i=0;i<7;i++)if(PactIsles.decorPos(id,i).equals(pos)){
   var db=l.m_7654_().m_129783_().m_8895_().m_164861_(t->new Pact(t.m_128469_("pact")),()->new Pact(new CompoundTag()),"isekai_pact6");
   var owner=owner(db.root,id);if(owner==null)return;
   var b=new PactBloom(db.root,owner.toString());
   String key="decor53_"+id+"_"+i;
   if(b.g(key)!=0){b.put(key,0);db.m_77762_();}
   return;
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void decorBroken(net.minecraftforge.event.level.BlockEvent.BreakEvent e){forgetDecoration(e);}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void decorPlaced(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e){forgetDecoration(e);}
 static boolean maya(ServerLevel l){return "isekai:maydao".equals(Isekai.dim(l));}
 static int personal(BlockPos pos){int id=PactIsles.location(pos);return id>=7&&id<12?id:-1;}
 static UUID owner(CompoundTag root,int id){
  if(id<7||id>=12)return null;
  var garden=root.m_128469_("garden003");
  if(Realm.get(garden,"port"+id)!=9)return null;
  UUID found=null;
  for(String k:garden.m_128431_()){
   if(!garden.m_128425_(k,10)||Realm.get(garden.m_128469_(k),"plot8")!=id-6)continue;
   try{UUID u=UUID.fromString(k);if(found!=null&&!found.equals(u))return null;found=u;}
   catch(IllegalArgumentException ignored){}
  }return found;
 }
 static int flags(CompoundTag root,UUID owner,UUID guest){
  if(owner==null||guest==null)return -1;
  if(root.m_128441_(KEY)&&!root.m_128425_(KEY,10))return -1;
  var a=root.m_128469_(KEY);String o=owner.toString(),g=guest.toString();
  if(a.m_128441_(o)&&!a.m_128425_(o,10))return -1;
  var row=a.m_128469_(o);
  return row.m_128441_(g)?row.m_128425_(g,3)?row.m_128451_(g):-1:0;
 }
 static boolean visit(ServerPlayer p,int id){
  var root=Pact.db(p).root;UUID owner=owner(root,id);
  return owner!=null&&PactMayaPermissions.visit(owner.equals(Isekai.id(p)),flags(root,owner,Isekai.id(p)));
 }
 static boolean yard(int id,BlockPos pos){return buildYard(pos.m_123341_()-PactIsles.x(id),pos.m_123342_()-285,pos.m_123343_()-PactIsles.Z);}
 static boolean dataBlock(ServerLevel l,BlockPos pos){return l.m_7702_(pos)!=null||l.m_8055_(pos).m_60734_() instanceof net.minecraft.world.level.block.EntityBlock;}
 static boolean storageType(ServerLevel l,BlockPos pos,int id){
  int dx=pos.m_123341_()-PactIsles.x(id),dz=pos.m_123343_()-PactIsles.Z;
  // Never allow a double chest straddling another authority boundary.
  if(Math.abs(dx)>13||Math.abs(dz)>13)return false;
  var name=ForgeRegistries.BLOCKS.getKey(l.m_8055_(pos).m_60734_());
  return name!=null&&name.m_135827_().equals("minecraft")&&STORAGE.contains(name.m_135815_());
 }
 static boolean storageBlock(ServerLevel l,BlockPos pos,int id){return l.m_7702_(pos)!=null&&storageType(l,pos,id);}
 static boolean mayStore(ServerLevel l,ServerPlayer p,BlockPos pos,UUID expected){
  if(p==null||p.m_284548_()!=l||!maya(l)||!p.m_6084_()||p.m_5833_()||p.m_20275_(pos.m_123341_()+.5,pos.m_123342_()+.5,pos.m_123343_()+.5)>64)return false;
  int id=personal(pos);var root=Pact.db(p).root;UUID owner=owner(root,id);
  if(owner==null||PactIsles.current(p)!=id||expected!=null&&!expected.equals(owner))return false;
  if(owner.equals(Isekai.id(p)))return true;
  return storageBlock(l,pos,id)&&PactMayaPermissions.store(false,flags(root,owner,Isekai.id(p)));
 }
 static boolean mayBuild(ServerLevel l,Entity actor,BlockPos pos,boolean placing){
  if(!(actor instanceof ServerPlayer p)||p.m_284548_()!=l||!maya(l)||!p.m_6084_()||p.m_5833_())return false;
  int id=personal(pos);var root=Pact.db(p).root;UUID owner=owner(root,id);
  if(owner==null||!yard(id,pos)||!PactMayaPermissions.build(owner.equals(Isekai.id(p)),flags(root,owner,Isekai.id(p))))return false;
  // A block entity cannot be broken through BUILD (which would bypass STORE).
  // Owner and explicit STORE holders may install a supported storage block in
  // the new yard; existing storage is never destroyed by this permission.
  return !dataBlock(l,pos)||placing&&storageType(l,pos,id)&&PactMayaPermissions.store(owner.equals(Isekai.id(p)),flags(root,owner,Isekai.id(p)));
 }
 static String sail(ServerPlayer p,PactBloom b,int id){
  if(!visit(p,id)||PactIsles.state(b,id)!=9)return "Nhà chưa mở cho bạn";
  return PactIsles.sail(p,b,PactIsles.x(id),PactIsles.Z+10);
 }
 static String update(ServerPlayer p,UUID guest,int expected,int bit){
  UUID me=Isekai.id(p);if(guest==null||me.equals(guest)||!PactEstate.active(p))return "Không có quyền";
  var root=Pact.db(p).root;int id=6+Realm.get(root.m_128469_("garden003").m_128469_(me.toString()),"plot8");
  if(!me.equals(owner(root,id)))return "Cần nhà riêng đã xây";
  int current=flags(root,me,guest),next=toggle(expected,current,bit);if(next<0)return "Quyền đã đổi • xem lại";
  var all=root.m_128469_(KEY).m_6426_();var row=all.m_128469_(me.toString()).m_6426_();
  if(next!=0&&!row.m_128441_(guest.toString())&&row.m_128431_().size()>=32)return "Danh sách khách đã đầy";
  if(next==0)row.m_128473_(guest.toString());else row.m_128405_(guest.toString(),next);
  all.m_128365_(me.toString(),row);Pact.world(p).m_128365_(KEY,all);
  // Server-thread ordered revocation: close the exact open storage menu
  // immediately, before subsequent inventory click packets can be processed.
  var target=p.m_20194_().m_6846_().m_11259_(guest);
  if(target!=null){
   validate(target);
   if((next&DENY_VISIT)!=0&&PactIsles.current(target)==id)returnGuest(target);
  }
  return "Đã đổi quyền khách";
 }
 static void returnGuest(ServerPlayer p){
  var b=new PactBloom(Pact.db(p).root,Isekai.id(p).toString());
  String result=PactIsles.home(p,b);
  Isekai.say(p,"§eChủ nhà đã thu quyền thăm • "+result);
 }
 static void validate(ServerPlayer p){
  var session=sessions.get(p);
  if(session!=null){
   if(p.f_36096_!=session.menu()){sessions.remove(p);}
   else if(!mayStore(p.m_284548_(),p,session.source(),session.owner())||PactIsles.current(p)!=session.plot()){
    sessions.remove(p);p.m_6915_();Isekai.say(p,"§eQuyền dùng kho đã bị thu • đóng kho.");
   }
  }
  var ticket=pending.get(p);
  if(ticket!=null&&(!mayStore(p.m_284548_(),p,ticket.source(),ticket.owner())||p.m_20194_().m_129921_()>ticket.expires()))pending.remove(p);
 }
 @SubscribeEvent(priority=EventPriority.HIGH)
 public static void interact(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!maya(p.m_284548_()))return;
  int id=personal(e.getPos());if(id<0||!PactEstate.protectedAt(p.m_284548_(),e.getPos()))return;
  var l=p.m_284548_();var root=Pact.db(p).root;UUID owner=owner(root,id),me=Isekai.id(p);if(me.equals(owner))return;
  if(owner==null){e.setCanceled(true);return;}
  if(storageBlock(l,e.getPos(),id)&&mayStore(l,p,e.getPos(),owner)){
   pending.put(p,new Pending(id,owner,e.getPos().m_7949_(),p.m_20194_().m_129921_()+20));return;
  }
  // Guests without BUILD cannot use doors, machines or place blocks; even
  // BUILD is only for the reserved yard, not the generated house or farm.
  if(build(false,flags(root,owner,me))&&!dataBlock(l,e.getPos())){
   if(yard(id,e.getPos()))return;
   // First placement on the protected ground is allowed only with an actual
   // block item aimed at the reserved yard, not a tool modifying the ground.
   if(e.getFace()!=null&&e.getItemStack().m_41720_() instanceof net.minecraft.world.item.BlockItem&&yard(id,e.getPos().m_121945_(e.getFace())))return;
  }
  e.setCanceled(true);
 }
 static boolean privateGuest(ServerPlayer p,Entity target){
  if(!maya(p.m_284548_())||target.m_9236_()!=p.m_284548_())return false;
  int id=personal(target.m_20183_());if(id<7||!PactEstate.protectedAt(p.m_284548_(),target.m_20183_()))return false;
  return !Isekai.id(p).equals(owner(Pact.db(p).root,id));
 }
 @SubscribeEvent(priority=EventPriority.HIGH) public static void entity(PlayerInteractEvent.EntityInteract e){
  if(e.getEntity() instanceof ServerPlayer p&&privateGuest(p,e.getTarget()))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGH) public static void entitySpecific(PlayerInteractEvent.EntityInteractSpecific e){
  if(e.getEntity() instanceof ServerPlayer p&&privateGuest(p,e.getTarget()))e.setCanceled(true);
 }
 @SubscribeEvent public static void opened(PlayerContainerEvent.Open e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  var ticket=pending.remove(p);int id=PactIsles.current(p);
  if(id<7||!maya(p.m_284548_())){if(ticket!=null)p.m_6915_();return;}
  var owner=owner(Pact.db(p).root,id);
  if(Isekai.id(p).equals(owner))return;
  // A guest cannot bypass block hooks by a mod opening an unknown inventory,
  // or by an asynchronous open after the permission was revoked.
  if(ticket==null||ticket.plot()!=id||!mayStore(p.m_284548_(),p,ticket.source(),ticket.owner())){p.m_6915_();return;}
  sessions.put(p,new Session(ticket.plot(),ticket.owner(),ticket.source(),e.getContainer()));
 }
 @SubscribeEvent public static void closed(PlayerContainerEvent.Close e){
  if(e.getEntity() instanceof ServerPlayer p)sessions.remove(p);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.START)return;
  // Retry after combat, a blocked landing, walking in or reconnecting.
  if(e.getServer().m_129921_()%100==0)for(var p:e.getServer().m_6846_().m_11314_()){
   if(!maya(p.m_284548_()))continue;
   int id=PactIsles.current(p);
   if(id<7||id>11)continue;
   var root=Pact.db(p).root;var host=owner(root,id);
   if(host!=null&&!host.equals(Isekai.id(p))&&(flags(root,host,Isekai.id(p))&DENY_VISIT)!=0){
    validate(p);PactIsles.home(p,new PactBloom(root,Isekai.id(p).toString()));
   }
  }
  if(sessions.isEmpty()&&pending.isEmpty())return;
  var copy=new HashSet<ServerPlayer>(sessions.keySet());copy.addAll(pending.keySet());
  for(var p:copy)if(p!=null&&p.m_20194_()==e.getServer())validate(p);
 }
 @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){sessions.clear();pending.clear();}
 static String name(ServerPlayer p,UUID u){
  var q=p.m_20194_().m_6846_().m_11259_(u);return q==null?"Khách "+u.toString().substring(0,8):PactMayaWork.safeName(q.m_36316_().getName());
 }
 static void render(PactHarbor h){
  var p=h.p;var root=Pact.db(p).root;UUID me=Isekai.id(p);
  int id=6+h.g("plot8");if(!me.equals(owner(root,id))){h.info("Quyền khách","Cần nhà riêng đã xây");h.row("Quay lại","Nhà vườn",()->{h.tab=4;return "";});return;}
  h.info("Thăm • Xây • Dùng kho","Mặc định chỉ thăm. Giúp việc riêng tại bảng việc.");
  h.info("Sân xây tự do","X "+(PactIsles.x(id)-5)+".."+(PactIsles.x(id)-3)+" • Z "+(PactIsles.Z+10)+".."+(PactIsles.Z+12)+" • Y 286–291");
  var ids=new LinkedHashSet<UUID>();var row=root.m_128469_(KEY).m_128469_(me.toString());
  for(String k:row.m_128431_())try{ids.add(UUID.fromString(k));}catch(IllegalArgumentException ignored){}
  for(var q:p.m_20194_().m_6846_().m_11314_())if(q!=p&&ids.size()<32)ids.add(Isekai.id(q));
  ids.remove(me);
  for(var guest:ids){int bits=flags(root,me,guest);String who=name(p,guest);
   if(!valid(bits)){h.info(who,"Dữ liệu quyền lỗi • báo quản trị");continue;}
   h.row(who+" • Thăm",PactMayaPermissions.visit(false,bits)?"Cho phép • bấm để thu":"Đã thu • bấm mở",()->update(p,guest,bits,DENY_VISIT));
   if(!PactMayaPermissions.visit(false,bits))continue;
   h.row(who+" • Xây",PactMayaPermissions.build(false,bits)?"Cho phép • bấm để thu":"Chưa cấp • bấm để mở",()->update(p,guest,bits,BUILD));
   h.row(who+" • Kho",PactMayaPermissions.store(false,bits)?"Cho phép • bấm để thu":"Chưa cấp • bấm để mở",()->update(p,guest,bits,STORE));
  }
  h.row("Quay lại","Nhà vườn",()->{h.tab=4;return "";});
 }
}
