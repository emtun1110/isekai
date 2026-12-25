package vn.isekai;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai.Room;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactRescue {
 static final int WINDOW=1200,HOLD=60;
 static final Map<UUID,Down> down=new LinkedHashMap<>();
 static final class Down {
  final Room room;
  final double x,y,z;
  int left=WINDOW,held,cool,offline,grace=600,need=HOLD;
  UUID helper;
  Down(Room r,double x,double y,double z){room=r;this.x=x;this.y=y;this.z=z;}
  Down(Room r,ServerPlayer p){
   cool=Math.max(0,PactEncounter.stats(r,p).ready-p.m_20194_().m_129921_());
   room=r;x=p.m_20185_();y=p.m_20186_();z=p.m_20189_();
  }
  boolean advance(UUID next){
   if(left<=0)return false;
   if(cool>0){cool--;next=null;}
   held=next==null?0:next.equals(helper)?held+1:1;
   helper=next;
   left--;
   return held>=need;
  }
 }
 static boolean enabled(Room r){return r!=null&&!r.solo&&!r.training&&r.plan.bossWave(r.phase);}
 static boolean fallen(ServerPlayer p){return down.containsKey(Isekai.id(p));}
 static boolean intercept(Isekai game,LivingDamageEvent e){
  if(!(e.getEntity() instanceof ServerPlayer p))return false;
  if(fallen(p)){e.setCanceled(true);return true;}
  if(e.getAmount()<p.m_21223_()||Isekai.val(p,"inside")!=1||game.retreat.contains(Isekai.id(p)))return false;
  Room r=game.fighting(p);
  if(!enabled(r)||!r.party.contains(Isekai.id(p))||!"isekai:tower".equals(Isekai.dim(p.m_284548_())))return false;
  e.setCanceled(true);
  PactEncounter.stats(r,p).taken+=p.m_21223_();
  PactEncounter.stats(r,p).falls++;
  down.put(Isekai.id(p),new Down(r,p));
  p.m_21153_(1);
  p.m_143403_(GameType.SPECTATOR);
  for(UUID id:r.party){
   var q=p.m_20194_().m_6846_().m_11259_(id);
   if(q!=null)Isekai.say(q,"§c"+Pact.name(p)+" đã gục • 60s • Đến gần cột sáng trong 4 ô và giữ Shift 3 giây.");
  }
  return true;
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void block(LivingAttackEvent e){
  if(e.getEntity() instanceof ServerPlayer p&&fallen(p)||
     e.getSource().m_7639_() instanceof ServerPlayer q&&fallen(q))e.setCanceled(true);
 }
 static void release(ServerPlayer p){
  if(down.remove(Isekai.id(p))==null)return;
  p.m_9213_(p);
  p.m_143403_(GameType.ADVENTURE);
  p.f_19789_=0;
  p.m_21153_(Math.max(1,p.m_21233_()*.35f));
  Isekai.fx(p,"resistance",4,4);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p)release(p);
 }
 @SubscribeEvent public static void stop(ServerStoppedEvent e){down.clear();PactReturn.away.clear();PactAscent.runs.clear();}
 static boolean canHelp(ServerPlayer q,ServerPlayer p,Down d){
  return q!=null&&q!=p&&q.m_6084_()&&!fallen(q)&&q.m_284548_()==p.m_284548_()
    &&q.f_8941_.m_9290_()==GameType.ADVENTURE&&q.m_6144_()&&q.m_20275_(d.x,d.y,d.z)<=16;
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||down.isEmpty())return;
  var online=e.getServer().m_6846_();
  Set<UUID> busy=new HashSet<>();
  for(var id:new ArrayList<>(down.keySet())){
   Down d=down.get(id);
   if(d==null)continue;
   ServerPlayer p=online.m_11259_(id);
   if(p==null){down.remove(id);continue;}
   if(!d.room.party.contains(id)||Isekai.val(p,"inside")!=1||!"isekai:tower".equals(Isekai.dim(p.m_284548_()))){
    release(p);continue;
   }
   boolean watching=d.left<=0;
   double x=watching?d.room.x+.5:d.x,y=watching?86:d.y,z=watching?10.5:d.z;
   if(p.m_8954_()!=p)p.m_9213_(p);
   if(p.m_20275_(x,y,z)>.04)p.m_8999_(p.m_284548_(),x,y,z,p.m_146908_(),p.m_146909_());
   if(watching){
    if(e.getServer().m_129921_()%20==0)Isekai.bar(p,"§7Đang quan sát • Chờ kết quả của đội");
    continue;
   }
   UUID helper=null;
   for(UUID other:d.room.party){
    if(d.cool>0||busy.contains(other)||!canHelp(online.m_11259_(other),p,d))continue;
    helper=other;
    if(other.equals(d.helper))break;
   }
   if(helper!=null)busy.add(helper);
   var rescuer=helper==null?null:online.m_11259_(helper);
   d.need=PactTreeAid.rescueThreshold(rescuer,rescuer!=null&&support(rescuer)?40:HOLD);
   boolean revived=d.advance(helper);
   if(d.left==300||d.left==200||d.left==100)for(var uid:d.room.party){
    var q=online.m_11259_(uid);
    if(q!=null)Isekai.say(q,"§c✚ "+Pact.name(p)+" • còn "+d.left/20+"s");
   }
   if(revived){
    PactEncounter.stats(d.room,p).ready=e.getServer().m_129921_()+400;
    PactEncounter.stats(d.room,online.m_11259_(helper)).rescues++;
    PactAscent.runs.get(d.room).hits.add(helper);
    release(p);
    Isekai.title(p,"§aĐã hồi sinh");
    Isekai.bar(online.m_11259_(helper),"§aĐã cứu "+Pact.name(p));
   }else if(d.left==0){
    Isekai.title(p,"§7Quan sát đồng đội");
   }else if(d.left%5==0){
    String text="§e"+Pact.name(p)+" • "+((d.left+19)/20)+"s • "+(d.cool>0?"Hồi cứu "+((d.cool+19)/20)+"s":(rescuer==null?"Giữ Shift":Pact.name(rescuer))+" ["+"■".repeat(d.held*10/d.need)+"·".repeat(10-d.held*10/d.need)+"] "+d.held*100/d.need+"%");
    Isekai.cmd(p,"particle minecraft:end_rod ~ ~1.2 ~ 0.15 1 0.15 0.015 22 force");
    Isekai.bar(p,text);
    for(UUID other:d.room.party){
     var q=online.m_11259_(other);
     if(q!=null&&!fallen(q)&&q.m_20275_(d.x,d.y,d.z)<=16)Isekai.bar(q,text);
    }
   }
  }
 }
 static boolean support(ServerPlayer p){
  int job=Pact.job(p);
  return job>=12&&job<=14||job<0&&Pact.n(p,"base")==5||PactAwake.branch(p)==3;
 }
 static boolean step(ServerLevel l,Room r,List<ServerPlayer> team,Isekai game){
  if(r.phase>0&&r.seconds>Titan.limit(r)){
   PactEncounter.finish(r,team,false);
   return false;
  }
  if(r.phase>0&&r.plan.bossWave(r.phase))PactEncounter.trackPhase(r,team);
  if(r.phase>0&&r.plan.bossWave(r.phase)&&r.expected>0&&r.dead>=r.expected&&r.seconds<=Titan.limit(r)&&team.stream().anyMatch(p->!fallen(p)))PactEncounter.finish(r,team,true);
  if(r.training)PactChallenge.pulse(r,team);
  if(!r.training&&r.phase==r.plan.waves&&r.expected>0&&r.dead>=r.expected&&team.stream().anyMatch(p->!fallen(p)))PactVictory.teamBonus(r,team);
  // The original win path also grants XP and coins before the ledger commit.
  // Apply the same participation gate to ordinary final waves and solo bosses.
  if(!enabled(r)&&!r.training&&r.phase==r.plan.waves&&r.expected>0&&r.dead>=r.expected){
   var state=PactAscent.runs.get(r);
   // Settle ordinary floors before removing idle players, including the last online one.
   if(!r.plan.boss&&state!=null&&!team.isEmpty()){
    state.victory=true;
    PactEncounter.mailVictory(team.get(0),r);
   }
   for(var p:new ArrayList<>(team))if(state==null||!state.contributed(Isekai.id(p))){
    Isekai.say(p,"§7Chưa tham chiến hoặc thực hiện mục tiêu • Không nhận thưởng.");
    game.leave(p);
    team.remove(p);
   }
   if(team.isEmpty()){
    PactAscent.runs.remove(r);
    Isekai.clean(l,r);
    game.rooms.remove(r.id);
    return true;
   }
  }
  if(!enabled(r))return PactAscent.camp(l,r,team);
  boolean wipe=team.stream().allMatch(PactRescue::fallen);
  boolean won=r.expected>0&&r.dead>=r.expected;
  if(wipe&&!won&&r.party.stream().anyMatch(id->PactReturn.fighter(r,id))){r.seconds--;return true;}
  if(wipe||won){
   if(wipe)PactEncounter.finish(r,team,false);
   // No online recipient means the normal reward commit will never run.
   if(won&&!wipe){
    var run=PactAscent.runs.get(r);
    if(run!=null&&team.stream().noneMatch(p->run.contributed(Isekai.id(p)))){
     r.finishers=PactVictory.finishers(0,r);r.bonus=PactVictory.bonus(false,r);
     PactEncounter.mailVictory(team.get(0),r);
    }
   }
   var state=PactAscent.runs.get(r);
   for(var p:new ArrayList<>(team)){
    if(wipe||state==null||!state.contributed(Isekai.id(p))){
     Isekai.say(p,wipe?"§cCả đội đã gục • Vào lại từ đầu đợt hiện tại; boss và quái hồi đủ máu.":"§7Chưa tham chiến hoặc hỗ trợ trong tầng • Không nhận thưởng.");
     game.leave(p);
     team.remove(p);
    }else release(p);
   }
   if(team.isEmpty()){
    PactAscent.runs.remove(r);
    Isekai.clean(l,r);
    game.rooms.remove(r.id);
    return true;
   }
  }else if(r.seconds<=Titan.limit(r)){
   team.removeIf(PactRescue::fallen);
  }
  return PactAscent.camp(l,r,team);
 }
}
