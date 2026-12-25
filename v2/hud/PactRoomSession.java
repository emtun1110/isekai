package vn.isekai;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import vn.isekai.Isekai.Room;

/** Arena chunks and encounters belong to one live attempt, never just its reusable slot number. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactRoomSession {
 static final String ATTEMPT="isekaiRoomAttempt0328",WAVE="isekaiRoomWave0328",COUNTED="isekaiRoomDeathCounted0330";
 static final TicketType<String> TICKET=TicketType.m_9462_("isekai_room0328",Comparator.<String>naturalOrder());
 record Lease(ServerLevel level,Room room,String token,List<ChunkPos> chunks) {}
 static final Map<Room,Lease> leases=new IdentityHashMap<>();
 static Isekai game(){return (Isekai)ModList.get().getModContainerById("isekai").orElseThrow().getMod();}
 static boolean tower(ServerLevel level){return "isekai:tower".equals(Isekai.dim(level));}
 static void hold(ServerLevel level,Room room,int lo,int hi){
  hold(level,room,lo,hi,UUID.randomUUID().toString());
 }
 static void hold(ServerLevel level,Room room,int lo,int hi,String token){
  if(!tower(level)||leases.containsKey(room))return;
  var chunks=new ArrayList<ChunkPos>();
  // Full chunks, not forced entity ticks. Bounds match the actual walls, not the
  // view distance; the widest 100-block arena needs at most 64 FULL tickets.
  for(int x=(room.x+lo-1)>>4;x<=(room.x+hi+1)>>4;x++)
   for(int z=(lo-1)>>4;z<=(hi+1)>>4;z++)chunks.add(new ChunkPos(x,z));
  if(chunks.size()>64)throw new IllegalArgumentException("tower lease outside bounded arena");
  for(var chunk:chunks)level.m_7726_().m_8387_(TICKET,chunk,0,token);
  leases.put(room,new Lease(level,room,token,List.copyOf(chunks)));
 }
 static void release(Room room){
  var lease=leases.remove(room);
  if(lease!=null)for(var chunk:lease.chunks())lease.level().m_7726_().m_8438_(TICKET,chunk,0,lease.token());
 }
 static void retire(Room room){
  var lease=leases.get(room);
  if(lease!=null){
   // The legacy spatial sweep cannot see an actor that wandered past its box.
   // Retire every loaded actor from exactly this attempt, without killing other
   // parties or touching overworld entities. Disk-loaded remnants are refused.
   var actors=new ArrayList<Entity>();
   for(var entity:lease.level().m_8583_())if(lease.token().equals(entity.getPersistentData().m_128461_(ATTEMPT)))actors.add(entity);
   for(var entity:actors){if(entity instanceof LivingEntity living)Titan.alive.remove(living);entity.m_146870_();}
  }
  release(room);
 }
 static boolean recover(ServerPlayer p,Room r,ServerLevel level){
  if(p.f_8906_==null||!p.m_6084_()||Isekai.val(p,"inside")!=1||!r.party.contains(Isekai.id(p)))return false;
  // Explicit leave removes party membership first; death sets retreat.
  if(game().retreat.contains(Isekai.id(p)))return false;
  if(r.phase<1)return false;
  p.m_8999_(level,r.x+.5,80,.5,p.m_146908_(),p.m_146909_());
  p.m_20256_(Vec3.f_82478_);p.f_19789_=0;
  Isekai.bar(p,"§eĐã trở về vùng an toàn • Giữ nguyên trận hiện tại.");
  return true;
 }
 // Other mods can reposition or change dimension; recover before legacy tick
 // drops the still-living participant. Never override real death or /khue ve.
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void check(TickEvent.ServerTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  if(event.getServer().m_129921_()%1200==0&&!leases.isEmpty())PactDurableRoom.write(event.getServer(),false);
  var game=game();if(game.rooms.isEmpty()&&leases.isEmpty())return;
  var level=Isekai.tower(event.getServer());if(level==null)return;
  for(var lease:new ArrayList<>(leases.values()))if(game.rooms.get(lease.room().id)!=lease.room())release(lease.room());
  for(var r:game.rooms.values())if(r.phase>0)for(var id:r.party){
   if(PactReturn.waiting(r,id))continue;
   var p=event.getServer().m_6846_().m_11259_(id);
   if(p!=null&&p.m_284548_()!=level)recover(p,r,level);
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void travel(EntityTravelToDimensionEvent event){
  if(!(event.getEntity() instanceof ServerPlayer p)||!tower(p.m_284548_())||!p.m_6084_()||Isekai.val(p,"inside")!=1)return;
  var game=game();var id=Isekai.id(p);
  if(game.retreat.contains(id))return;
  for(var r:game.rooms.values())if(r.phase>0&&r.party.contains(id)){event.setCanceled(true);return;}
 }
 // The legacy Isekai.death listener counts ordinary native deaths at NORMAL.
 // Titan.guard rejects false deaths at HIGHEST. Mark only genuine accepted
 // current-wave deaths, after the existing authoritative slot counter.
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void counted(net.minecraftforge.event.entity.living.LivingDeathEvent event){
  var mob=event.getEntity();if(!(mob.m_9236_() instanceof ServerLevel level)||!tower(level)||!mob.m_19880_().contains("ik_foe"))return;
  for(var lease:leases.values())if(mob.m_19880_().contains("ik_room_"+lease.room().id)
    &&lease.token().equals(mob.getPersistentData().m_128461_(ATTEMPT))
    &&mob.getPersistentData().m_128451_(WAVE)==lease.room().phase){
   mob.getPersistentData().m_128379_(COUNTED,true);return;
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void join(EntityJoinLevelEvent event){
  if(!(event.getLevel() instanceof ServerLevel level)||!tower(level))return;
  Entity mob=event.getEntity();
  if(!mob.m_19880_().contains("ik_foe")&&!mob.m_19880_().contains("ik_chief")&&!(mob.m_19880_().contains("ik_guard")&&mob.m_19880_().stream().anyMatch(k->k.startsWith("ik_room_"))))return;
  Room room=null;
  for(var r:game().rooms.values())if(mob.m_19880_().contains("ik_room_"+r.id)){room=r;break;}
  if(mob.getPersistentData().m_128471_(COUNTED)||event.loadedFromDisk()&&(PactDurableRoom.restoring||level.m_8791_(Isekai.id(mob))!=null)){event.setCanceled(true);return;}
  var lease=room==null?null:leases.get(room);
  var data=mob.getPersistentData();String token=data.m_128461_(ATTEMPT);
  // Legacy persisted room-id only entities, or entities from a previous live
  // attempt/wave, may arrive after cleanup or a fresh server boot. Never let
  // the old joinMob handler adopt them as chief of the new attempt.
  if(event.loadedFromDisk()||!token.isEmpty()){
   if(event.loadedFromDisk()&&mob.m_19880_().contains("ik_chief")&&(room==null||room.chief==null)){event.setCanceled(true);return;}
   if(lease==null||!lease.token().equals(token)||data.m_128451_(WAVE)!=room.phase){event.setCanceled(true);return;}
   if(mob.m_19880_().contains("ik_chief")&&room.chief!=null&&room.chief!=mob){
    if(!Isekai.id(room.chief).equals(Isekai.id(mob))||!(mob instanceof LivingEntity current)){event.setCanceled(true);return;}
    // An exact native UUID reload can safely recover the already-live Titan
    // state; do not recreate Life, record, or any reward context.
    var life=Titan.alive.remove(room.chief);
    if(life!=null){Titan.alive.put(current,life);current.m_21153_(Titan.proxy(current,life));}
    else{event.setCanceled(true);return;}
   }
  }
  if(lease!=null){
   if(mob.m_19880_().contains("ik_chief")&&room.chief!=null&&room.chief.m_6084_()&&room.chief!=mob&&!Isekai.id(room.chief).equals(Isekai.id(mob))){event.setCanceled(true);return;}
   data.m_128359_(ATTEMPT,lease.token());data.m_128405_(WAVE,room.phase);
  }
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void start(net.minecraftforge.event.server.ServerStartedEvent event){PactDurableRoom.restore(event.getServer());}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event){PactDurableRoom.seal();}
 @SubscribeEvent
 public static void stop(ServerStoppingEvent event){
  PactDurableRoom.write(event.getServer(),true);
  for(var room:new ArrayList<>(leases.keySet()))release(room);
 }
}
