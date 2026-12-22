package vn.isekai;
import java.math.BigInteger;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Isekai.Room;
import static vn.isekai.Pact.*;

// Only a server-created, owner-bound solo practice room may replay the old record.
final class PactHeritage {
 static final Map<Stage,UUID> owners=Collections.synchronizedMap(new WeakHashMap<>());
 static final ThreadLocal<Boolean> building=new ThreadLocal<>();
 static final Map<ServerPlayer,Isekai> games=new WeakHashMap<>();
 static boolean active(Stage s){return building.get()!=null||owners.containsKey(s);}
 static BigInteger admission(Stage s,ServerPlayer p){
  return Isekai.id(p).equals(owners.get(s))?BigInteger.valueOf(5):s.depth;
 }
 static BigInteger old(ServerPlayer p){
  String v=d(p).m_128461_("legacy/best");
  return v.matches("[0-9]+")?new BigInteger(v):BigInteger.ZERO;
 }
 static int bonus(BigInteger best){
  if(best.compareTo(Stage.END)<=0)return 0;
  return best.subtract(Stage.END).add(BigInteger.valueOf(49)).divide(BigInteger.valueOf(50)).min(BigInteger.TEN).intValue()*5;
 }
 static void compensate(ServerPlayer p){
  var t=d(p);
  if(t.m_128441_("legacy/paid"))return;
  int amount=bonus(old(p));
  if(amount==0||n(p,"shards010")>Integer.MAX_VALUE-amount)return;
  inc(p,"shards010",amount);
  t.m_128405_("legacy/paid",amount);
  Isekai.say(p,"§bQuà Di sản • +"+amount+" mảnh Tinh Vân");
 }
 static Stage stage(BigInteger depth,UUID id){
  building.set(true);
  try{
   var s=new Stage(depth,false,false);
   owners.put(s,id);
   return s;
  }finally{building.remove();}
 }
 static String enter(ServerPlayer p){
  var game=games.get(p);
  var depth=old(p);
  if(depth.compareTo(Stage.END)<=0)return "Cần kỷ lục Vô Tận cũ trên tầng 500.";
  if(game==null||!idle(p)||!Star.free(p)||Star.deals.containsKey(Isekai.id(p))||!game.eligible(p)||PactReturn.away.containsKey(Isekai.id(p)))return "Hãy về thế giới chính, rời hàng chờ và kết thúc giao dịch trước.";
  int slot=1;
  while(slot<=8&&game.rooms.containsKey(slot))slot++;
  if(slot>8)return "Đã hết phòng tháp.";
  var room=new Room(slot,stage(depth,Isekai.id(p)),true);
  room.solo=true;
  if(!game.arenas.prepare(Isekai.tower(p.m_20194_()),room))return "Không dựng được phòng Di sản.";
  game.rooms.put(slot,room);
  try{game.join(p,room);}
  finally{if(room.party.isEmpty())game.rooms.remove(slot,room);}
  return room.party.contains(Isekai.id(p))?"Di sản • T"+depth+" • Luyện tập, giữ nguyên tiến trình chính.":"Không thể vào phòng Di sản.";
 }
}
