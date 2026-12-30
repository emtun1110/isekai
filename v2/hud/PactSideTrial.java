package vn.isekai;

import java.math.BigInteger;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import vn.isekai.Isekai.Room;

/** Optional puzzles inside the existing generated Mật thất, with no new reward or wave gate. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactSideTrial {
 static final String ACTOR="ik_side_escort51",RECORD="towerSide51";
 static final String[] COLORS={"Đỏ","Lam","Vàng"},GLASS={"red_stained_glass","blue_stained_glass","yellow_stained_glass"},
  FLOOR={"red_concrete","blue_concrete","yellow_concrete"};
 static final Map<UUID,Long> lastClick=new HashMap<>();
 static final Map<Room,Motion> motions=new WeakHashMap<>();
 static final class Motion {UUID actor;int blocked;}
 static String block(ServerLevel l,BlockPos pos){
  var id=ForgeRegistries.BLOCKS.getKey(l.m_8055_(pos).m_60734_());
  return id==null||!id.m_135827_().equals("minecraft")?"":id.m_135815_();
 }
 static BlockPos at(Room r,PactFrontier.MapRoll m,int x,int y,int z){return new BlockPos(r.x+m.x+x,y,m.z+z);}
 static BlockPos center(Room r,PactFrontier.MapRoll m){return at(r,m,0,79,0);}
 static boolean loaded(ServerLevel l,BlockPos pos){return l.m_46749_(pos)&&l.m_6857_().m_61937_(pos);}
 static boolean geometry(ServerLevel l,Room r,PactFrontier.MapRoll m){
  if(m==null||m.side==null||!PactRoomSession.tower(l)||r.training||r.phase<=0||r.plan.bossWave(r.phase)||!PactRoomSession.leases.containsKey(r))return false;
  int lo=PactTerrain.lo(r),hi=PactTerrain.hi(r);
  if(m.x-2<lo||m.x+2>hi||m.z-2<lo||m.z+2>hi)return false;
  if(!loaded(l,center(r,m))||!block(l,center(r,m)).equals("amethyst_block"))return false;
  // Compact maps contain only a single amethyst tile. Never place objects
  // over an ordinary lane or structures belonging to the main route.
  for(int x:new int[]{-2,2})for(int z:new int[]{-2,2}){
   var p=at(r,m,x,81,z);
   if(!loaded(l,p)||!block(l,p).equals("tinted_glass"))return false;
  }
  return true;
 }
 static boolean near(ServerPlayer p,ServerLevel l,Room r,PactFrontier.MapRoll m){
  return p!=null&&p.m_284548_()==l&&!p.m_5833_()&&!p.m_7500_()&&PactAscent.inRoom(p,r)&&
   Math.abs(p.m_20185_()-r.x-m.x-.5)<=2.35&&Math.abs(p.m_20189_()-m.z-.5)<=2.35&&p.m_20186_()>=79.9&&p.m_20186_()<83.8;
 }
 static List<ServerPlayer> near(ServerLevel l,Room r,PactFrontier.MapRoll m){
  var out=new ArrayList<ServerPlayer>();for(var id:r.party){
   var p=l.m_7654_().m_6846_().m_11259_(id);if(near(p,l,r,m))out.add(p);
  }return out;
 }
 static BlockPos control(Room r,PactFrontier.MapRoll m,int slot){
  int s=m.side.sign;
  return m.side.kind==PactSidePlan.Kind.BELLS?at(r,m,slot-1,80,s):
    at(r,m,slot==0?-1:1,80,slot==2?s:-s);
 }
 static BlockPos waypoint(Room r,PactFrontier.MapRoll m,int step){
  // Initial shelter and three physical safe marks, all inside the existing wall.
  int s=m.side.sign;return at(r,m,step<2?-1:1,80,step==0||step==3?-s:s);
 }
 static BlockState state(String id){var b=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft",id));return b==null?null:b.m_49966_();}
 static boolean replace(ServerLevel l,BlockPos pos,String old,String desired){
  if(!loaded(l,pos))return false;String before=block(l,pos);
  if(before.equals(desired))return true;
  var next=state(desired);
  return next!=null&&before.equals(old)&&l.m_7702_(pos)==null&&l.m_7731_(pos,next,2)&&block(l,pos).equals(desired);
 }
 static boolean install(ServerLevel l,Room r,PactFrontier.MapRoll m){
  if(!geometry(l,r,m))return false;var s=m.side;
  if(s.kind==PactSidePlan.Kind.ESCORT)return true;
  String desired=s.kind==PactSidePlan.Kind.BELLS?"bell":"white_stained_glass";
  // Preflight all controls; never overwrite unfamiliar blocks or block data.
  for(int i=0;i<3;i++){
   var p=control(r,m,i);if(!loaded(l,p))return false;String old=block(l,p);
   if(!old.equals(desired)&&(!l.m_8055_(p).m_60795_()||l.m_7702_(p)!=null||!Retreat.safe(l,p.m_123341_(),80,p.m_123343_())))return false;
  }
  if(s.kind==PactSidePlan.Kind.BELLS){
   // Four colored wall symbols in reading order, same solid glass wall.
   for(int i=0;i<s.pattern.length;i++){
    var p=at(r,m,(i%2==0?-1:1),83-2*(i/2),2*s.sign);
    if(!replace(l,p,"tinted_glass",GLASS[s.pattern[i]]))return false;
   }
   for(int i=0;i<3;i++){
    var pos=control(r,m,i);
    if(!replace(l,pos.m_7495_(),PactSummit.floors[m.biome],FLOOR[i]))return false;
    if(!block(l,pos).equals("bell")){
     Isekai.at(l,r,"setblock "+pos.m_123341_()+" 80 "+pos.m_123343_()+" minecraft:bell[attachment=floor,facing=north] keep");
     if(!block(l,pos).equals("bell"))return false;
    }
   }
  }else for(int i=0;i<3;i++)if(!replace(l,control(r,m,i),"air",desired))return false;
  return true;
 }
 static String hint(PactSidePlan s){
  if(s.done)return s.kind.title+" • Đã hoàn thành";
  return switch(s.kind){
   case BELLS->s.kind.title+" • Tay trống • "+String.join(" → ",Arrays.stream(s.pattern).mapToObj(i->COLORS[i]).toList())+" • "+s.progress+"/4";
   case MIRRORS->s.kind.title+" • Tay trống • Xoay gương để nối đường sáng từ 1 sang 2, rồi 3, cuối cùng về phía Tây • "+s.matched()+"/3";
   case ESCORT->s.kind.title+" • Đi bộ cạnh sứ giả đến điểm xanh, chờ vệt đỏ tắt • "+s.progress+"/3";
  };
 }
 static BigInteger best(String raw){
  try{if(raw.length()>1234||!raw.matches("[0-9]+"))return BigInteger.ZERO;var n=new BigInteger(raw);return n.bitLength()<=4096?n:BigInteger.ZERO;}
  catch(NumberFormatException e){return BigInteger.ZERO;}
 }
 static String key(Room r,PactSidePlan.Kind k){return k.name()+(r.solo?"Solo":"Team");}
 static void finish(ServerPlayer ref,Room r,PactSidePlan s){
  var root=Realm.child(Pact.world(ref),RECORD);
  String key=key(r,s.kind);
  for(var id:s.helpers)if(r.party.contains(id)){
   var row=Realm.child(root,id.toString());var depth=r.plan.depth;
   if(depth.compareTo(best(row.m_128461_(key)))>0)row.m_128359_(key,depth.toString());
  }
  for(var p:near(ref.m_284548_(),r,PactFrontier.map(r))){
   Isekai.say(p,"§a"+s.kind.title+" • Hoàn thành thử thách phụ. Không thay đổi thưởng tầng.");
   Isekai.cmd(p,"playsound minecraft:block.note_block.chime master @s ~ ~ ~ .8 1.4");
  }
 }
 static String personal(ServerPlayer p){
  var row=Pact.db(p).root.m_128469_(RECORD).m_128469_(Isekai.id(p).toString());
  var out=new ArrayList<String>();
  for(var k:PactSidePlan.Kind.values()){
   var solo=best(row.m_128461_(k.name()+"Solo"));var team=best(row.m_128461_(k.name()+"Team"));
   if(solo.signum()>0||team.signum()>0)out.add(k.title+": "+(solo.signum()>0?"Đơn T"+Journey.fmt(solo):"Đơn —")+"/"+(team.signum()>0?"Đội T"+Journey.fmt(team):"Đội —"));
  }
  return out.isEmpty()?"Mật thất • Chưa có chiến tích":String.join(" • ",out);
 }
 static boolean click(ServerPlayer p,Room r,PactFrontier.MapRoll m,BlockPos selected){
  var l=p.m_284548_();if(!geometry(l,r,m)||!near(p,l,r,m)||p.m_20275_(selected.m_123341_()+.5,selected.m_123342_()+.5,selected.m_123343_()+.5)>16)return false;
  var s=m.side;
  if(selected.equals(center(r,m))){Isekai.say(p,"§b"+hint(s));return true;}
  if(s.kind==PactSidePlan.Kind.ESCORT)return false;
  int slot=-1;for(int i=0;i<3;i++)if(selected.equals(control(r,m,i)))slot=i;
  if(slot<0||!install(l,r,m))return false;
  if(s.done){Isekai.bar(p,"§a"+hint(s));return true;}
  long t=l.m_46467_(),prior=lastClick.getOrDefault(Isekai.id(p),Long.MIN_VALUE/2);
  if(t-prior<4)return true;
  lastClick.put(Isekai.id(p),t);
  if(!s.use(slot,Isekai.id(p)))return true;
  if(s.kind==PactSidePlan.Kind.BELLS){
   for(var q:near(l,r,m)){
    PactSignals.particle(q,PactSignals.dust(new int[]{0xff4747,0x55aaff,0xffdc50}[slot],1.25f),selected.m_123341_()+.5,81.4,selected.m_123343_()+.5,5);
    Isekai.cmd(q,"playsound minecraft:block.note_block.bell master @s ~ ~ ~ .7 "+(.7+.25*slot));
    Isekai.bar(q,"§e"+COLORS[slot]+" • "+s.progress+"/4");
   }
  }else Isekai.bar(p,"§b"+hint(s));
  if(s.done)finish(p,r,s);return true;
 }
 @SubscribeEvent(priority=EventPriority.HIGH)
 public static void interact(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||e.getHand()!=InteractionHand.MAIN_HAND||!(e.getEntity() instanceof ServerPlayer p))return;
  if(!PactRoomSession.tower(p.m_284548_()))return;
  var r=PactEncounter.room(p);if(r==null)return;var m=PactFrontier.maps.get(r);
  if(click(p,r,m,e.getPos())){e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);}
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void noTrade(PlayerInteractEvent.EntityInteract e){
  if(e.getEntity() instanceof ServerPlayer&&e.getTarget().m_19880_().contains(ACTOR)&&
     e.getTarget().m_9236_() instanceof ServerLevel l&&PactRoomSession.tower(l))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void noTradeSpecific(PlayerInteractEvent.EntityInteractSpecific e){
  if(e.getEntity() instanceof ServerPlayer&&e.getTarget().m_19880_().contains(ACTOR)&&
     e.getTarget().m_9236_() instanceof ServerLevel l&&PactRoomSession.tower(l))e.setCanceled(true);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void noDuplicate(net.minecraftforge.event.entity.EntityJoinLevelEvent e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l)||!PactRoomSession.tower(l)||!e.getEntity().m_19880_().contains(ACTOR))return;
  var ent=e.getEntity();
  for(var lease:PactRoomSession.leases.values()){
   Room r=lease.room();if(lease.level()!=l||!ent.m_19880_().contains("ik_room_"+r.id)||!lease.token().equals(ent.getPersistentData().m_128461_(PactRoomSession.ATTEMPT)))continue;
   var map=PactFrontier.maps.get(r);if(map!=null&&map.side!=null&&map.side.done){e.setCanceled(true);return;}
   var state=motions.computeIfAbsent(r,k->new Motion());
   if(state.actor!=null&&!state.actor.equals(Isekai.id(ent))&&l.m_8791_(state.actor) instanceof Mob prior&&prior.m_6084_()&&prior.getPersistentData().m_128451_(PactRoomSession.WAVE)==r.phase)e.setCanceled(true);
   else state.actor=Isekai.id(ent);
   return;
  }
 }
 static boolean safe(ServerLevel l,double x,double z){
  for(double dx:new double[]{-.29,.29})for(double dz:new double[]{-.29,.29}){
   int a=(int)Math.floor(x+dx),b=(int)Math.floor(z+dz);
   if(!loaded(l,new BlockPos(a,80,b))||!Retreat.safe(l,a,80,b))return false;
  }return true;
 }
 static Mob actor(ServerLevel l,Room r,PactFrontier.MapRoll m,boolean spawn){
  var lease=PactRoomSession.leases.get(r);if(lease==null)return null;
  var move=motions.computeIfAbsent(r,k->new Motion());
  Mob found=null;
  if(move.actor!=null&&l.m_8791_(move.actor) instanceof Mob cached&&cached.m_6084_()&&cached.m_19880_().contains(ACTOR)&&
      lease.token().equals(cached.getPersistentData().m_128461_(PactRoomSession.ATTEMPT))){
   if(cached.getPersistentData().m_128451_(PactRoomSession.WAVE)==r.phase)found=cached;
   else cached.m_146870_();
  }
  // Scan loaded entities only on first entry/recovery. An out-of-room copy
  // from the exact old wave is discarded, and unloaded copies are rejected
  // by the room + actor join guards if their chunk appears later.
  if(found==null){
   var matches=new ArrayList<Mob>();
   for(var ent:l.m_8583_())if(ent instanceof Mob e&&e.m_6084_()&&e.m_19880_().contains(ACTOR)&&e.m_19880_().contains("ik_room_"+r.id)&&lease.token().equals(e.getPersistentData().m_128461_(PactRoomSession.ATTEMPT)))matches.add(e);
   for(var e:matches){
    if(e.getPersistentData().m_128451_(PactRoomSession.WAVE)!=r.phase||found!=null)e.m_146870_();
    else found=e;
   }
   move.actor=found==null?null:Isekai.id(found);
  }
  if(found!=null&&(Math.abs(found.m_20185_()-r.x-m.x-.5)>1.7||Math.abs(found.m_20189_()-m.z-.5)>1.7||Math.abs(found.m_20186_()-80)>.1)){
   var last=waypoint(r,m,m.side.progress);
   double x=last.m_123341_()+.5,z=last.m_123343_()+.5;
   if(!safe(l,x,z))return null;
   found.m_6034_(x,80,z);
  }
  if(found!=null||!spawn)return found;
  var start=waypoint(r,m,m.side.progress);
  double x=start.m_123341_()+.5,z=start.m_123343_()+.5;if(!safe(l,x,z))return null;
  Isekai.at(l,r,"summon minecraft:villager "+x+" 80 "+z+" {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Silent:1b,NoGravity:1b,Tags:[\"ik_guard\",\"ik_room_"+r.id+"\",\""+ACTOR+"\"],CustomNameVisible:1b,CustomName:'{\"text\":\"Sứ giả Mật thất\"}'}");
  return actor(l,r,m,false);
 }
 static void escort(ServerLevel l,Room r,PactFrontier.MapRoll m,List<ServerPlayer> players,long tick){
  var s=m.side;if(s.done){var old=actor(l,r,m,false);if(old!=null)old.m_146870_();return;}
  var npc=actor(l,r,m,true);if(npc==null)return;
  var next=waypoint(r,m,s.progress+1);var last=waypoint(r,m,s.progress);
  double tx=next.m_123341_()+.5,tz=next.m_123343_()+.5,px=npc.m_20185_(),pz=npc.m_20189_();
  var mover=motions.computeIfAbsent(r,x->new Motion());
  var guide=players.stream().filter(p->p.m_20275_(px,80,pz)<=9).min(Comparator.comparingDouble(p->p.m_20275_(tx,80,tz))).orElse(null);
  if(guide==null||guide.m_20275_(tx,80,tz)>4.3)return;
  // Alternate an explicitly telegraphed red/green passage, no new damage.
  boolean danger=Math.floorMod(tick/40,3)==s.progress;
  if(tick%20==0)for(var p:players){
   PactSignals.particle(p,danger?PactSignals.DANGER_DUST:PactSignals.SAFE_DUST,tx,80.15,tz,6);
   Isekai.bar(p,danger?"§cLối đang cảnh báo • chờ màu xanh":"§aHộ tống tới ô xanh • "+s.progress+"/3");
  }
  if(danger)return;
  double d=Math.hypot(tx-px,tz-pz),dist=Math.min(.24,d);
  double nx=d<.001?tx:px+(tx-px)*dist/d,nz=d<.001?tz:pz+(tz-pz)*dist/d;
  if(!safe(l,nx,nz)){
   // Never advance from an obstructed or unverified location. A stalled
   // actor returns only to its last confirmed safe shelter; players never teleport.
   if(++mover.blocked>=10){double x=last.m_123341_()+.5,z=last.m_123343_()+.5;
    if(safe(l,x,z))npc.m_6034_(x,80,z);mover.blocked=0;}
   return;
  }
  mover.blocked=0;npc.m_6034_(nx,80,nz);
  if(d>.01){float yaw=(float)Math.toDegrees(Math.atan2(px-tx,tz-pz));npc.m_146922_(yaw);npc.m_5616_(yaw);npc.m_5618_(yaw);}
  if(Math.hypot(tx-npc.m_20185_(),tz-npc.m_20189_())<.04&&s.arrive(s.progress,Isekai.id(guide))&&s.done){finish(guide,r,s);npc.m_146870_();}
 }
 static void beams(ServerLevel l,Room r,PactFrontier.MapRoll m,List<ServerPlayer> players){
  var s=m.side;
  for(int i=0;i<3;i++){var a=control(r,m,i);int direction=s.turns[i];
   for(int j=0;j<=4;j++)for(var p:players)
    PactSignals.particle(p,s.turns[i]==s.pattern[i]?PactSignals.SAFE_DUST:PactSignals.GOLD,
      a.m_123341_()+.5+PactSidePlan.DX[direction]*j*.43,81.2,a.m_123343_()+.5+PactSidePlan.DZ[direction]*j*.43,1);
  }
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;long tick=e.getServer().m_129921_();if(tick%4!=0)return;
  if(PactFrontier.maps.isEmpty())return;
  var l=Isekai.tower(e.getServer());if(l==null)return;
  if(tick%1200==0)lastClick.entrySet().removeIf(x->l.m_46467_()-x.getValue()>1200);
  for(var r:PactRoomSession.game().rooms.values()){
   var m=PactFrontier.maps.get(r);if(m==null||m.side==null||m.side.done)continue;
   var players=near(l,r,m);if(players.isEmpty()||!geometry(l,r,m))continue;
   if(m.side.kind==PactSidePlan.Kind.ESCORT)escort(l,r,m,players,tick);
   else if(tick%20==0&&install(l,r,m)&&m.side.kind==PactSidePlan.Kind.MIRRORS)beams(l,r,m,players);
  }
 }
 @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){lastClick.clear();motions.clear();}
 static CompoundTag snapshot(PactSidePlan s){
  var t=new CompoundTag();var st=s.state();t.m_128359_("kind",s.kind.name());t.m_128405_("progress",st.progress());t.m_128379_("done",st.done());
  t.m_128385_("turns",st.rotations());PactDurableRoom.set(t,"helpers",st.helpers());return t;
 }
 static void restore(PactSidePlan s,CompoundTag t){
  if(!s.kind.name().equals(t.m_128461_("kind")))throw new IllegalArgumentException("side kind");
  var ids=new ArrayList<UUID>();PactDurableRoom.ids(t,"helpers",ids);
  s.restore(new PactSidePlan.State(t.m_128451_("progress"),t.m_128471_("done"),t.m_128465_("turns"),ids));
 }
}
