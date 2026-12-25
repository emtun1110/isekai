package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import vn.isekai.Isekai.Room;

final class PactReturn {
 record Seat(Room room,long until,PactRescue.Down down,float hp,String name,int phase,String next,float ratio,int bag){
  Seat(Room room,long until,PactRescue.Down down,float hp,String name,int phase){this(room,until,down,hp,name,phase,"",1,0);}
  Seat(Room room,long until,PactRescue.Down down,float hp){this(room,until,down,hp,"?",1);}
  int seconds(){return Math.max(0,(int)((until-now()+999999999L)/1000000000L));}
  void age(){
   if(down==null)return;
   int ticks=(300-seconds())*20;
   int diff=Math.max(0,ticks-down.offline);
   int grace=Math.min(diff,down.grace);down.grace-=grace;
   down.left=Math.max(0,down.left-diff+grace);
   down.cool=Math.max(0,down.cool-diff);
   down.offline=ticks;
  }
 }
 static int phase(Room r,UUID id){Seat s=away.get(id);return s!=null&&s.room==r?s.phase:1;}
 static void checkpoint(Room r,UUID id,int phase){
  var s=away.get(id);
  if(s!=null&&s.room==r&&phase>s.phase)
   away.put(id,new Seat(r,s.until,s.down,s.hp,s.name,phase,s.next,s.ratio,s.bag));
 }
 static boolean fighter(Room r,UUID id){
  var s=away.get(id);return s!=null&&s.room==r&&s.down==null&&now()<s.until;
 }
 static final Map<UUID,Seat> away=new HashMap<>();
 static long now(){return System.nanoTime();}
 static void logout(Room r,UUID id,PlayerEvent.PlayerLoggedOutEvent e){
  if(!r.party.contains(id))return;
  // A genuine lethal hit marks retreat before the one-second return sweep.
  // Do not turn that defeated seat into a resumable encounter if the player
  // disconnects during the interval; normal live/disconnected fighters and
  // downed teammates still retain the original grace rules.
  if(PactRoomSession.game().retreat.contains(id)){
   away.computeIfPresent(id,(key,seat)->seat.room==r?null:seat);
   r.drop(id);return;
  }
  if(r.training||r.phase==0||!(e.getEntity() instanceof ServerPlayer p)||!p.m_6084_()||Isekai.val(p,"inside")!=1){
   r.drop(id);return;
  }
  PactCheckpoint.migrate(p,r);
  PactCheckpoint.clock(p,r,true);
  for(var other:PactRescue.down.values())if(id.equals(other.helper)){other.helper=null;other.held=0;}
  var d=PactRescue.down.remove(id);
  if(d!=null){d.helper=null;d.held=0;d.offline=0;}
  away.put(id,new Seat(r,now()+300_000_000_000L,d,p.m_21223_(),Pact.name(p),PactEncounter.saved(p,r),Isekai.book(p).next().toString(),p.m_21223_()/Math.max(1f,p.m_21233_()),Isekai.data(p).m_128451_(TowerKit.BAG)));
 }
 static void drop(Room r,UUID id){
  Seat s=away.get(id);
  if(s==null||s.room!=r)r.drop(id);
 }
 static Collection<Room> active(Collection<Room> rooms){
  PactAscent.runs.keySet().removeIf(r->!rooms.contains(r));
  if(away.isEmpty())return rooms;
  away.entrySet().removeIf(entry->{
   Seat s=entry.getValue();
   s.age();
   if(!rooms.contains(s.room))return true;
   if(now()-s.until>=0){s.room.drop(entry.getKey());return true;}
   return false;
  });
  return rooms.stream().filter(r->r.party.isEmpty()||!r.party.stream().allMatch(id->waiting(r,id))).toList();
 }
 static boolean eligible(Room r,UUID id){
  var s=away.get(id);
  return s!=null&&s.room==r&&now()-s.until<0;
 }
 static boolean waiting(Room r,UUID id){Seat s=away.get(id);return s!=null&&s.room==r;}
 static boolean resume(Isekai game,ServerPlayer p){
  UUID id=Isekai.id(p);
  Seat s=away.remove(id);
  if(s==null||game.rooms.get(s.room.id)!=s.room||!s.room.party.contains(id))return false;
  var level=Isekai.tower(p.m_20194_());
  if(now()-s.until>=0||!p.m_6084_()||level==null){
   s.room.drop(id);return false;
  }
  s.age();
  game.retreat.remove(id);
  Isekai.set(p,"inside",1);
  if(p.m_284548_()!=level||!PactTerrain.inside(s.room,p.m_20185_()-s.room.x-.5,p.m_20186_(),p.m_20189_()-.5))
   p.m_8999_(level,s.room.x+.5,80,.5,p.m_146908_(),0);
  if(s.down!=null)PactRescue.down.put(id,s.down);
  // A pillar can rise at the disconnected player's old position.
  if(s.down==null&&PactTerrain.plans.containsKey(s.room)&&
     p.m_284548_().m_186434_(p,p.m_20191_()).iterator().hasNext())
   p.m_8999_(p.m_284548_(),s.room.x+.5,80,.5,p.m_146908_(),0);
  p.m_21153_(Math.min(s.hp,p.m_21233_()));
  p.m_143403_(s.down==null?net.minecraft.world.level.GameType.ADVENTURE:net.minecraft.world.level.GameType.SPECTATOR);
  return true;
 }
 static void login(Isekai game,PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer q){PactCheckpoint.claim(q);PactFrontier.migrate(q);PactHeritage.games.put(q,game);PactHeritage.compensate(q);PactAlbum.sync(q);}
  if(e.getEntity() instanceof ServerPlayer p&&resume(game,p))Isekai.say(p,"§bĐã trở lại phòng • giữ trạng thái trước khi mất mạng.");
 }
}
