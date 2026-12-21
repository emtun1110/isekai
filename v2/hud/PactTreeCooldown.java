package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import static vn.isekai.PactTreeBalance.Stat.RECOVERY;

/** Authoritative, ephemeral fractional acceleration for eligible PvE spells, keyed to the vanilla expiry. */
final class PactTreeCooldown {
 private static final int SLOTS=16;
 private static final class Peer {
  final int revision;
  final int[] normal=new int[SLOTS];
  final long[] early=new long[SLOTS],remainder=new long[SLOTS];
  final boolean[] notified=new boolean[SLOTS];
  Peer(int revision){this.revision=revision;}
  void clear(int slot){normal[slot]=0;early[slot]=0;remainder[slot]=0;}
 }
 private static final Map<ServerPlayer,Peer> peers=new WeakHashMap<>();

 static int range(int b){return b>=9&&b<=11?22:b<3||b>=6&&b<=8?5:11;}
 static void castDone(ServerPlayer p,int slot,int normal,boolean landed){
  if(slot<0||slot>=SLOTS)return;
  var old=peers.get(p);
  if(!landed){if(old!=null)old.clear(slot);return;}
  var s=PactTreeServer.allocation(p);
  if(s==null||s.basis(RECOVERY,route->route==117)<=0){peers.remove(p);return;}
  var peer=old!=null&&old.revision==s.revision()?old:new Peer(s.revision());
  peers.put(p,peer);
  long remaining=normal*1000L-System.currentTimeMillis();
  if(remaining<=1000){peer.clear(slot);return;}
  long quantum=50_000, max=Math.min(remaining-1000,remaining/20)*1000;
  long actual=peer.remainder[slot]+Math.round(remaining*PactTreeTechniqueMath.rate(s.basis(RECOVERY,route->route==117))/10);
  long paid=Math.min(actual/quantum,max/quantum)*quantum;
  peer.remainder[slot]=Math.min(quantum-1,actual-paid);
  peer.normal[slot]=normal;
  peer.early[slot]=paid==0?0:normal*1000L-paid/1000;
  peer.notified[slot]=false;
 }
 static boolean candidate(ServerPlayer p,int slot,int normal){return candidate(p,slot,normal,System.currentTimeMillis());}
 static boolean candidate(ServerPlayer p,int slot,int normal,long wall){
  var v=peers.get(p);
  if(slot<0||slot>=SLOTS||v==null||v.normal[slot]!=normal||v.early[slot]<=0||wall<v.early[slot]||wall>=normal*1000L)return false;
  if(!PactTreeEffects.overworldPve(p))return false;
  var s=PactTreeServer.allocation(p);
  return s!=null&&s.revision()==v.revision;
 }
 static boolean exactTargets(ServerPlayer p,int slot,int branch,boolean fin,List<? extends Mob> mobs){
  return PactTreeTechnique.eligible(p,branch,fin,mobs);
 }
 static int hudCooldown(ServerPlayer p,int slot,int normal,int seconds){return hudCooldown(p,slot,normal,seconds,System.currentTimeMillis());}
 static int hudCooldown(ServerPlayer p,int slot,int normal,int seconds,long wall){
  if(seconds<=0||slot<0||slot>=15||!candidate(p,slot,normal,wall))return Math.max(0,seconds);
  var kit=PactJobCombat.kit(p);if(kit==null||slot>3)return seconds;
  int b=PactJobCombat.branch(p);
  return exactTargets(p,slot,b,false,PactJobCombat.targets(p,kit.skills().get(slot)))?0:seconds;
 }
 // The regular HUD is sampled each full second. Send one extra frame in a genuine early window.
 static void pulse(){
  long wall=System.currentTimeMillis();
  for(var entry:new ArrayList<>(peers.entrySet())){
   var p=entry.getKey();var state=entry.getValue();
   if(p==null||Pact.n(p,"hud")!=1||p.f_8906_==null)continue;
   if(!p.m_6084_()||!PactTreeEffects.overworldPve(p)){peers.remove(p);continue;}
   for(int i=0;i<15;i++)if(!state.notified[i]&&state.early[i]>0&&wall>=state.early[i]&&wall<state.normal[i]*1000L){
    state.notified[i]=true;PactWire.send(p);break;
   }
  }
 }
}
