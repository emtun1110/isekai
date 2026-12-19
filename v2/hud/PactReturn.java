package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import vn.isekai.Isekai.Room;

final class PactReturn {
 record Seat(Room room,long until,PactRescue.Down down,float hp){}
 static final Map<UUID,Seat> away=new HashMap<>();
 static long now(){return System.nanoTime();}
 static void logout(Room r,UUID id,PlayerEvent.PlayerLoggedOutEvent e){
  if(!r.party.contains(id))return;
  if(r.training||r.solo||r.phase==0||!(e.getEntity() instanceof ServerPlayer p)||!p.m_6084_()||Isekai.val(p,"inside")!=1){
   r.drop(id);return;
  }
  var d=PactRescue.down.remove(id);
  if(d!=null){d.helper=null;d.held=0;}
  away.put(id,new Seat(r,now()+300_000_000_000L,d,p.m_21223_()));
 }
 static void drop(Room r,UUID id){
  Seat s=away.get(id);
  if(s==null||s.room!=r)r.drop(id);
 }
 static Collection<Room> active(Collection<Room> rooms){
  if(away.isEmpty())return rooms;
  away.entrySet().removeIf(entry->{
   Seat s=entry.getValue();
   if(!rooms.contains(s.room))return true;
   if(now()-s.until>=0){s.room.drop(entry.getKey());return true;}
   return false;
  });
  return rooms.stream().filter(r->r.party.isEmpty()||!r.party.stream().allMatch(id->waiting(r,id))).toList();
 }
 static boolean waiting(Room r,UUID id){Seat s=away.get(id);return s!=null&&s.room==r;}
 static boolean resume(Isekai game,ServerPlayer p){
  UUID id=Isekai.id(p);
  Seat s=away.remove(id);
  if(s==null||game.rooms.get(s.room.id)!=s.room||!s.room.party.contains(id))return false;
  if(now()-s.until>=0||Isekai.val(p,"inside")!=1||p.m_284548_()!=Isekai.tower(p.m_20194_())){
   s.room.drop(id);return false;
  }
  game.retreat.remove(id);
  if(s.down!=null)PactRescue.down.put(id,s.down);
  p.m_21153_(Math.min(s.hp,p.m_21233_()));
  p.m_143403_(s.down==null?net.minecraft.world.level.GameType.ADVENTURE:net.minecraft.world.level.GameType.SPECTATOR);
  return true;
 }
 static void login(Isekai game,PlayerEvent.PlayerLoggedInEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&resume(game,p))Isekai.say(p,"§bĐã trở lại phòng • giữ trạng thái trước khi mất mạng.");
 }
}
