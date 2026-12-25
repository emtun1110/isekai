package vn.isekai;

import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.storage.LevelResource;
import vn.isekai.Isekai.Room;

/** A clean-stop journal is separate from completed-wave checkpoints and earned mail. */
final class PactDurableRoom {
 static final String NAME="isekai-tower0330-live.dat";
 static boolean restoring;
 static Path pending;
 static Path path(MinecraftServer s){return s.m_129843_(LevelResource.f_78182_).resolve("data").resolve(NAME);}
 static void put(CompoundTag t,String k,Object v){
  if(v instanceof Integer i)t.m_128405_(k,i);else if(v instanceof Long l)t.m_128356_(k,l);
  else if(v instanceof Boolean b)t.m_128379_(k,b);else if(v instanceof Double d)t.m_128347_(k,d);
  else if(v instanceof Float f)t.m_128350_(k,f);else if(v instanceof String st)t.m_128359_(k,st);
  else if(v instanceof UUID u)t.m_128362_(k,u);else if(v instanceof int[] a)t.m_128385_(k,a);
  else if(v instanceof CompoundTag c)t.m_128365_(k,c.m_6426_());else throw new IllegalArgumentException("unsupported snapshot scalar "+k);
 }
 static Object get(CompoundTag t,String k,Class<?> type){
  if(type==int.class||type==Integer.class)return t.m_128451_(k);
  if(type==long.class||type==Long.class)return t.m_128454_(k);
  if(type==boolean.class||type==Boolean.class)return t.m_128471_(k);
  if(type==double.class||type==Double.class)return t.m_128459_(k);
  if(type==float.class||type==Float.class)return t.m_128457_(k);
  if(type==String.class)return t.m_128461_(k);if(type==UUID.class)return t.m_128342_(k);
  if(type==int[].class)return t.m_128465_(k);if(type==CompoundTag.class)return t.m_128469_(k).m_6426_();
  throw new IllegalArgumentException("unsupported snapshot "+k);
 }
 // Only compile-time selected, known game-state classes. No class name from NBT is loaded.
 static CompoundTag scalars(Object o){
  var t=new CompoundTag();try{
   for(var f:o.getClass().getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())&&(f.getType().isPrimitive()||f.getType()==String.class)){
    f.setAccessible(true);put(t,f.getName(),f.get(o));
   }
  }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}return t;
 }
 static void scalars(Object o,CompoundTag t){
  try{for(var f:o.getClass().getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())&&(f.getType().isPrimitive()||f.getType()==String.class)&&t.m_128441_(f.getName())){
   f.setAccessible(true);Object v=get(t,f.getName(),f.getType());
   if(Modifier.isFinal(f.getModifiers())){if(!Objects.equals(f.get(o),v))throw new IllegalArgumentException("snapshot incompatible "+f.getName());}
   else f.set(o,v);
  }}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
 }
 static ListTag ids(Collection<UUID> s){var l=new ListTag();for(var u:s){var t=new CompoundTag();t.m_128362_("id",u);l.add(t);}return l;}
 static void ids(CompoundTag t,String k,Collection<UUID> s){s.clear();for(var v:t.m_128437_(k,10))s.add(((CompoundTag)v).m_128342_("id"));}
 static void map(CompoundTag t,String k,Map<UUID,?> m){var l=new ListTag();m.forEach((u,v)->{var row=new CompoundTag();row.m_128362_("id",u);put(row,"v",v);l.add(row);});t.m_128365_(k,l);}
 @SuppressWarnings("unchecked") static <T> void map(CompoundTag t,String k,Map<UUID,T> m,Class<T> type){m.clear();for(var v:t.m_128437_(k,10)){var row=(CompoundTag)v;m.put(row.m_128342_("id"),(T)get(row,"v",type));}}
 static void set(CompoundTag t,String k,Collection<UUID> s){t.m_128365_(k,ids(s));}
 static CompoundTag capture(MinecraftServer server,Room r,ServerLevel l){
  var lease=PactRoomSession.leases.get(r);var a=PactAscent.runs.get(r);
  if(lease==null||a==null||r.phase<1||r.training)return null;
  var t=new CompoundTag();t.m_128405_("id",r.id);t.m_128359_("depth",r.plan.depth.toString());t.m_128379_("red",r.plan.red);t.m_128379_("risk",r.plan.risk);
  t.m_128359_("token",lease.token());t.m_128365_("room",scalars(r));t.m_128365_("spire",scalars(r.spire));t.m_128365_("eclipse",scalars(r.eclipse));set(t,"attuned",r.eclipse.attuned);t.m_128379_("bond",r.bond.used);
  var party=new LinkedHashSet<UUID>();var seats=new ListTag();
  for(var id:r.party){
   // Never resume a settled seat: paid is set only in PactEncounter.commit
   // after Room.rewarded, mailedRecipients only after accepted/already mail.
   if(PactRoomSession.game().retreat.contains(id)||r.rewarded.contains(id)||a.paid.contains(id)||a.mailedRecipients.contains(id))continue;
   var old=PactReturn.away.get(id);var p=server.m_6846_().m_11259_(id);
   if(old!=null&&(old.room()!=r||old.seconds()==0))continue;
   if(old==null&&(p==null||!p.m_6084_()||Isekai.val(p,"inside")!=1))continue;
   var d=old==null?PactRescue.down.get(id):old.down();
   var row=new CompoundTag();row.m_128362_("id",id);row.m_128405_("seconds",old==null?300:old.seconds());row.m_128350_("hp",old==null?p.m_21223_():old.hp());
   row.m_128359_("name",old==null?Pact.name(p):old.name());row.m_128405_("phase",old==null?PactEncounter.saved(p,r):old.phase());
   row.m_128359_("next",old==null?Isekai.book(p).next().toString():old.next());row.m_128350_("ratio",old==null?p.m_21223_()/Math.max(1f,p.m_21233_()):old.ratio());row.m_128405_("bag",old==null?Isekai.data(p).m_128451_(TowerKit.BAG):old.bag());
   if(d!=null){var down=scalars(d);if(old==null){down.m_128405_("offline",0);down.m_128405_("held",0);}row.m_128365_("down",down);row.m_128379_("fallen",true);}
   seats.add(row);party.add(id);
  }
  if(party.isEmpty())return null;
  t.m_128365_("seats",seats);set(t,"party",party);set(t,"ready",r.ready);set(t,"rewarded",r.rewarded);map(t,"roomSeats",r.seats);
  var atlas=new ListTag();r.spire.runs.forEach((u,v)->{if(party.contains(u)){var x=scalars(v);x.m_128362_("id",u);atlas.add(x);}});t.m_128365_("atlas",atlas);
  t.m_128365_("run",scalars(a));for(var key:List.of("votes","paid","hits","earlier","mailTargets","mailedRecipients","mailBlocked","activeCheckpoints"))set(t,key,runSet(a,key));
  map(t,"pendingVictory",a.pendingVictory);var stats=new ListTag();a.stats.forEach((u,v)->{var x=scalars(v);x.m_128405_("ready",Math.max(0,v.ready-server.m_129921_()));x.m_128362_("id",u);stats.add(x);});t.m_128365_("stats",stats);
  t.m_128365_("sky",a.sky.snapshot());t.m_128365_("frontier",PactFrontier.snapshot(r));t.m_128365_("layout",PactTerrain.plans.get(r).snapshot());
  t.m_128405_("blessing",a.blessing.number);map(t,"blessActive",a.blessing.active);set(t,"blessDealt",a.blessing.dealt);
  var cast=Combat.casts.get(r);if(cast!=null){var c=scalars(cast);map(c,"dodges",cast.dodges);set(c,"wayDone",cast.wayDone);set(c,"success",cast.success);map(c,"ticks",cast.ticks);map(c,"guilds",cast.guilds);map(c,"route",cast.route);t.m_128365_("combat",c);}
  var raid=Routes.raids.get(r);if(raid!=null){var x=scalars(raid);set(x,"start",raid.start);set(x,"paid",raid.paid);set(x,"linked",raid.linked);map(x,"stats",raid.stats);t.m_128365_("raid",x);}
  var chiefLife=r.chief==null?null:Titan.alive.get(r.chief);
  // Some native bosses keep their death animation alive after virtual HP reaches
  // zero. If the native death event has not counted the slot, persist just its
  // exact defeat tags, never a resurrectable zero-HP boss.
  boolean defeatedChief=chiefLife!=null&&chiefLife.hp==0;
  if(defeatedChief&&!r.chief.getPersistentData().m_128471_(PactRoomSession.COUNTED)){
   var tags=new ListTag();for(var tag:r.chief.m_19880_()){var row=new CompoundTag();row.m_128359_("tag",tag);tags.add(row);}t.m_128365_("pendingChief",tags);
  }
  var actors=new ListTag();for(var ent:l.m_8583_())if(!(ent instanceof net.minecraft.world.entity.player.Player)&&lease.token().equals(ent.getPersistentData().m_128461_(PactRoomSession.ATTEMPT))&&!ent.m_213877_()&&!ent.getPersistentData().m_128471_(PactRoomSession.COUNTED)&&!(ent==r.chief&&defeatedChief)){
   var n=new CompoundTag();if(ent.m_20223_(n))actors.add(n);
  }
  t.m_128365_("actors",actors);
  if(r.chief!=null&&r.chief.m_6084_()&&!defeatedChief){
   var life=Titan.alive.get(r.chief);if(life==null)throw new IllegalStateException("live boss lacks Titan authority");
   t.m_128362_("chief",Isekai.id(r.chief));var x=scalars(life);set(x,"members",life.members);map(x,"open",life.open);x.m_128365_("run",scalars(life.run));map(x,"streak",life.run.streak);t.m_128365_("life",x);
  }
  return t;
 }
 @SuppressWarnings("unchecked") static Set<UUID> runSet(PactAscent.Run a,String k){try{var f=PactAscent.Run.class.getDeclaredField(k);f.setAccessible(true);return (Set<UUID>)f.get(a);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
 static void write(MinecraftServer s,boolean sealed){
  try{var root=new CompoundTag();root.m_128405_("version",1);root.m_128379_("sealed",sealed);var list=new ListTag();var level=Isekai.tower(s);
   if(level!=null)for(var r:PactRoomSession.game().rooms.values())try{var row=capture(s,r,level);if(row!=null)list.add(row);}catch(RuntimeException x){com.mojang.logging.LogUtils.getLogger().error("Tower room "+r.id+" snapshot failed; retain completed-wave fallback independently",x);}
   root.m_128365_("rooms",list);Path file=path(s).resolveSibling(NAME+(sealed?".pending":".checkpoint"));Files.createDirectories(file.getParent());
   Path tmp=file.resolveSibling(file.getFileName()+".tmp");NbtIo.m_128944_(root,tmp.toFile());
   try(var f=new FileOutputStream(tmp.toFile(),true)){f.getFD().sync();}
   Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   if(sealed)pending=file;
  }catch(Exception e){com.mojang.logging.LogUtils.getLogger().error("Tower durable snapshot failed; completed-wave checkpoints and mail are unchanged",e);}
 }
 static void seal(){
  if(pending==null)return;
  try{Files.move(pending,pending.resolveSibling(NAME),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
  catch(IOException e){com.mojang.logging.LogUtils.getLogger().error("Tower clean-stop journal seal failed",e);}
  finally{pending=null;}
 }
 static void restore(MinecraftServer s){
  Path file=path(s);if(!Files.isRegularFile(file))return;
  // Consume the clean-stop snapshot once; a later crash cannot replay stale victory/defeat.
  Path used=file.resolveSibling(NAME+".consumed");
  try{
   var root=NbtIo.m_128937_(file.toFile());if(root.m_128451_("version")!=1||!root.m_128471_("sealed"))throw new IOException("bad tower journal version");
   Files.move(file,used,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   var level=Isekai.tower(s);if(level==null)throw new IOException("missing tower dimension");
   restoring=true;
   for(var raw:root.m_128437_("rooms",10))try{restoreRoom(s,level,(CompoundTag)raw);}catch(Exception e){com.mojang.logging.LogUtils.getLogger().error("Tower room snapshot rejected; completed-wave fallback",e);}
  }catch(Exception e){
   com.mojang.logging.LogUtils.getLogger().error("Tower journal restore failed; completed-wave fallback and earned receipts remain authoritative",e);
   // Keep unreadable source bytes for administrators instead of overwriting
   // them with the next empty clean-stop snapshot.
   if(Files.isRegularFile(file))try{Files.move(file,file.resolveSibling(NAME+".invalid."+System.currentTimeMillis()),StandardCopyOption.ATOMIC_MOVE);}
   catch(IOException quarantine){com.mojang.logging.LogUtils.getLogger().error("Unable to quarantine invalid tower journal",quarantine);}
  }finally{restoring=false;}
 }
 static void restoreRoom(MinecraftServer server,ServerLevel l,CompoundTag t){
  int id=t.m_128451_("id");if(id<1||id>8||PactRoomSession.game().rooms.containsKey(id))throw new IllegalArgumentException("room id");
  var depth=new BigInteger(t.m_128461_("depth"));if(depth.signum()<=0||depth.bitLength()>4096)throw new IllegalArgumentException("depth");
  var r=new Room(id,new Stage(depth,t.m_128471_("red"),t.m_128471_("risk")),false);
  scalars(r,t.m_128469_("room"));if(r.phase<1||r.phase>r.plan.waves||r.dead<0||r.expected<0||r.dead>r.expected+100)throw new IllegalArgumentException("wave");
  ids(t,"party",r.party);if(r.party.isEmpty()||r.party.size()>5)throw new IllegalArgumentException("roster");
  ids(t,"ready",r.ready);ids(t,"rewarded",r.rewarded);map(t,"roomSeats",r.seats,Integer.class);
  scalars(r.spire,t.m_128469_("spire"));scalars(r.eclipse,t.m_128469_("eclipse"));ids(t,"attuned",r.eclipse.attuned);r.bond.used=t.m_128471_("bond");
  for(var raw:t.m_128437_("atlas",10)){var x=(CompoundTag)raw;var v=new Atlas.Run(x.m_128451_("map"));scalars(v,x);r.spire.runs.put(x.m_128342_("id"),v);}
  var at=t.m_128469_("run");var a=new PactAscent.Run(at.m_128461_("ticket"));scalars(a,at);
  for(var key:List.of("votes","paid","hits","earlier","mailTargets","mailedRecipients","mailBlocked","activeCheckpoints"))ids(t,key,runSet(a,key));
  map(t,"pendingVictory",a.pendingVictory,CompoundTag.class);for(var raw:t.m_128437_("stats",10)){var x=(CompoundTag)raw;var st=new PactEncounter.Stats();scalars(st,x);st.ready=server.m_129921_()+Math.max(0,st.ready);a.stats.put(x.m_128342_("id"),st);}
  a.sky.restoreSnapshot(t.m_128469_("sky"));PactFrontier.restoreSnapshot(r,t.m_128469_("frontier"));
  var layout=TowerLayout.restoreSnapshot(t.m_128469_("layout"));PactTerrain.plans.put(r,layout);
  a.blessing.number=t.m_128451_("blessing");map(t,"blessActive",a.blessing.active,Integer.class);ids(t,"blessDealt",a.blessing.dealt);
  if(t.m_128441_("combat")){var x=t.m_128469_("combat");var c=new Combat.Cast();scalars(c,x);map(x,"dodges",c.dodges,Integer.class);ids(x,"wayDone",c.wayDone);ids(x,"success",c.success);map(x,"ticks",c.ticks,Integer.class);map(x,"guilds",c.guilds,String.class);map(x,"route",c.route,Integer.class);Combat.casts.put(r,c);}
  var g=PactRoomSession.game();g.rooms.put(id,r);PactAscent.runs.put(r,a);
  try{
   String token=t.m_128461_("token");UUID.fromString(token);PactRoomSession.hold(l,r,layout.lo,layout.hi,token);
   for(var chunk:PactRoomSession.leases.get(r).chunks())l.m_6325_(chunk.f_45578_,chunk.f_45579_);
   for(var raw:t.m_128437_("actors",10)){var x=(CompoundTag)raw;var ent=EntityType.m_20645_(x,l,z->z);
    if(ent==null||!token.equals(ent.getPersistentData().m_128461_(PactRoomSession.ATTEMPT))||!ent.m_19880_().contains("ik_room_"+id)||!l.m_8860_(ent))throw new IllegalArgumentException("invalid actor snapshot");
   }
   if(t.m_128403_("chief")){
    var found=l.m_8791_(t.m_128342_("chief"));if(!(found instanceof LivingEntity boss))throw new IllegalArgumentException("missing chief");
    var x=t.m_128469_("life");var members=new HashSet<UUID>();ids(x,"members",members);var life=new Titan.Life(r.plan,x.m_128451_("participants"),members);scalars(life,x);
    scalars(life.run,x.m_128469_("run"));map(x,"streak",life.run.streak,int[].class);map(x,"open",life.open,Long.class);
    if(life.hp<=0||life.hp>life.max||life.phase<1||life.phase>life.phases)throw new IllegalArgumentException("boss state");
    r.chief=boss;Titan.alive.put(boss,life);boss.m_21153_(Titan.proxy(boss,life));
   }
   if(t.m_128441_("raid")){
    var rt=t.m_128469_("raid");var raid=new Routes.Raid(r);
    // A season may advance while the server is shut down. Preserve the earned
    // attempt's season, not the new wall-clock season.
    try{var f=Routes.Raid.class.getDeclaredField("season");f.setAccessible(true);f.setInt(raid,rt.m_128451_("season"));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    scalars(raid,rt);ids(rt,"start",raid.start);ids(rt,"paid",raid.paid);ids(rt,"linked",raid.linked);map(rt,"stats",raid.stats,int[].class);Routes.raids.put(r,raid);if(r.chief!=null)Routes.active.put(r.chief,raid);
   }
   if(t.m_128441_("pendingChief")){
    var tags=new HashSet<String>();for(var raw:t.m_128437_("pendingChief",10))tags.add(((CompoundTag)raw).m_128461_("tag"));
    if(r.chief!=null||r.dead>=r.expected||!tags.contains("ik_foe")||!tags.contains("ik_chief")||!tags.contains("ik_room_"+id))throw new IllegalArgumentException("invalid deferred boss defeat");
    r.dead++;r.spire.defeated(r,tags);
   }
   for(var raw:t.m_128437_("seats",10)){var x=(CompoundTag)raw;UUID u=x.m_128342_("id");if(!r.party.contains(u)||PactReturn.away.containsKey(u))throw new IllegalArgumentException("duplicate participant");
    var d=x.m_128469_("down");PactRescue.Down down=x.m_128471_("fallen")?new PactRescue.Down(r,d.m_128459_("x"),d.m_128459_("y"),d.m_128459_("z")):null;if(down!=null)scalars(down,d);
    PactReturn.away.put(u,new PactReturn.Seat(r,PactReturn.now()+Math.min(300,Math.max(1,x.m_128451_("seconds")))*1_000_000_000L,down,x.m_128457_("hp"),x.m_128461_("name"),x.m_128451_("phase"),x.m_128461_("next"),x.m_128457_("ratio"),x.m_128451_("bag")));
   }
   if(!r.party.stream().allMatch(u->PactReturn.waiting(r,u)))throw new IllegalArgumentException("missing participant");
  }catch(RuntimeException e){PactReturn.away.entrySet().removeIf(x->x.getValue().room()==r);PactRoomSession.retire(r);PactAscent.runs.remove(r);g.rooms.remove(id);throw e;}
 }
}
