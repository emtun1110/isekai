package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Overworld durable event windows, bounded progress, and known homes. */
final class PactWorldEventData extends SavedData {
 static final int MAX_ACTIVE=2,MAX_PLAYERS=64,MAX_COOLDOWNS=128,MAX_HOMES=4096;
 record Event(UUID id,BlockPos pos,String biome,PactWorldRules.Kind kind,long due,long expires,int difficulty,boolean active){}
 private final LinkedHashMap<UUID,Event> events=new LinkedHashMap<>();
 private final Map<BlockPos,Long> cooldown=new HashMap<>();
 private final Map<UUID,Map<UUID,Integer>> progress=new HashMap<>();
 private final Map<UUID,BlockPos> homes=new HashMap<>();
 private boolean overflowHomes;
 PactWorldEventData(CompoundTag nbt){
  for(var tag:nbt.m_128437_("events",10)){
   if(events.size()>=MAX_ACTIVE)break;if(!(tag instanceof CompoundTag n)||!n.m_128403_("id"))continue;
   try{
    var id=n.m_128342_("id");var kind=PactWorldRules.Kind.valueOf(n.m_128461_("kind"));
    var pos=BlockPos.m_122022_(n.m_128454_("pos"));String biome=n.m_128461_("biome");long due=n.m_128454_("due"),end=n.m_128454_("expires");int difficulty=n.m_128451_("difficulty");
    if(!validBiome(biome)||due<0||end-due!=4800||difficulty<1||difficulty>5||events.containsKey(id))continue;
    events.put(id,new Event(id,pos,biome,kind,due,end,difficulty,n.m_128471_("active")));
    var by=new HashMap<UUID,Integer>();
    for(var row:n.m_128437_("progress",10)){
     if(by.size()>=MAX_PLAYERS)break;if(row instanceof CompoundTag p&&p.m_128403_("player")){
      int mask=p.m_128451_("mask");if(mask>0&&mask<=7)by.putIfAbsent(p.m_128342_("player"),mask);
     }
    }
    progress.put(id,by);
   }catch(IllegalArgumentException ignored){}
  }
  for(var tag:nbt.m_128437_("cooldowns",10)){
   if(cooldown.size()>=MAX_COOLDOWNS)break;if(tag instanceof CompoundTag n&&n.m_128454_("until")>0)cooldown.put(BlockPos.m_122022_(n.m_128454_("pos")),n.m_128454_("until"));
  }
  for(var tag:nbt.m_128437_("homes",10)){
   if(homes.size()>=MAX_HOMES){overflowHomes=true;break;}
   if(tag instanceof CompoundTag n&&n.m_128403_("player"))homes.put(n.m_128342_("player"),BlockPos.m_122022_(n.m_128454_("pos")));
  }
  overflowHomes|=nbt.m_128471_("overflowHomes");
 }
 static PactWorldEventData get(ServerLevel l){return l.m_8895_().m_164861_(PactWorldEventData::new,()->new PactWorldEventData(new CompoundTag()),"isekai_world_events_0334");}
 private static boolean validBiome(String b){return b!=null&&b.matches("[a-z0-9_.-]+:[a-z0-9_./-]{1,96}");}
 static boolean close(BlockPos a,BlockPos b,int range){
  return Math.hypot((double)a.m_123341_()-b.m_123341_(),(double)a.m_123343_()-b.m_123343_())<=range;
 }
 List<Event> events(){return List.copyOf(events.values());}
 Event event(UUID id){return events.get(id);}
 Event schedule(BlockPos p,String biome,PactWorldRules.Kind kind,long now,int difficulty){
  expire(now);
  if(p==null||!validBiome(biome)||kind==null||now<0||now>Long.MAX_VALUE-12000||difficulty<1||difficulty>5||events.size()>=MAX_ACTIVE||cooldown.size()>=MAX_COOLDOWNS||cooldown.keySet().stream().anyMatch(q->close(q,p,260)))return null;
  var e=new Event(UUID.randomUUID(),p.m_7949_(),biome,kind,now+400,now+5200,difficulty,false);
  events.put(e.id(),e);cooldown.put(e.pos(),now+12000);m_77762_();return e;
 }
 boolean activate(UUID id,long now){
  var e=events.get(id);if(e==null||e.active()||now<e.due()||now>=e.expires())return false;
  events.put(id,new Event(e.id(),e.pos(),e.biome(),e.kind(),e.due(),e.expires(),e.difficulty(),true));m_77762_();return true;
 }
 void remove(UUID id){if(events.remove(id)!=null){progress.remove(id);m_77762_();}}
 int expire(long now){
  var ids=events.values().stream().filter(e->now>=e.expires()).map(Event::id).toList();
  ids.forEach(this::remove);if(cooldown.values().removeIf(t->now>=t))m_77762_();return ids.size();
 }
 int progress(UUID id,UUID p,int node){
  var e=events.get(id);if(e==null||!e.active()||p==null||node<0||node>2)return 0;
  var by=progress.computeIfAbsent(id,k->new HashMap<>());
  if(!by.containsKey(p)&&by.size()>=MAX_PLAYERS)return 0;
  int old=by.getOrDefault(p,0),next=old|(1<<node);if(next!=old){by.put(p,next);m_77762_();}return next;
 }
 int progress(UUID id,UUID p){var by=progress.get(id);return by==null?0:by.getOrDefault(p,0);}
 void home(UUID p,BlockPos pos){
  if(p==null)return;if(pos==null){if(homes.remove(p)!=null)m_77762_();return;}
  if(!homes.containsKey(p)&&homes.size()>=MAX_HOMES){overflowHomes=true;m_77762_();return;}
  if(!pos.equals(homes.put(p,pos.m_7949_())))m_77762_();
 }
 boolean nearHome(BlockPos p,int r){return overflowHomes||homes.values().stream().anyMatch(q->close(p,q,r));}
 @Override public CompoundTag m_7176_(CompoundTag root){
  var rows=new ListTag();
  for(var e:events.values()){
   var n=new CompoundTag();n.m_128362_("id",e.id());n.m_128356_("pos",e.pos().m_121878_());n.m_128359_("biome",e.biome());n.m_128359_("kind",e.kind().name());
   n.m_128356_("due",e.due());n.m_128356_("expires",e.expires());n.m_128405_("difficulty",e.difficulty());n.m_128379_("active",e.active());
   var people=new ListTag();for(var p:progress.getOrDefault(e.id(),Map.of()).entrySet()){
    var t=new CompoundTag();t.m_128362_("player",p.getKey());t.m_128405_("mask",p.getValue());people.add(t);
   }
   n.m_128365_("progress",people);rows.add(n);
  }
  root.m_128365_("events",rows);
  var cool=new ListTag();for(var e:cooldown.entrySet()){
   var n=new CompoundTag();n.m_128356_("pos",e.getKey().m_121878_());n.m_128356_("until",e.getValue());cool.add(n);}
  root.m_128365_("cooldowns",cool);
  var houses=new ListTag();for(var e:homes.entrySet()){
   var n=new CompoundTag();n.m_128362_("player",e.getKey());n.m_128356_("pos",e.getValue().m_121878_());houses.add(n);}
  root.m_128365_("homes",houses);root.m_128379_("overflowHomes",overflowHomes);
  return root;
 }
}
