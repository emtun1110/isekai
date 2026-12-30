package vn.isekai;
import java.util.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
final class PactBossHudServer {
 private record Sent(String body,long at){}
 private static final Map<Object,Sent> sent=new WeakHashMap<>();
 static PactBossHudData snapshot(ServerPlayer p){
  var room=PactEncounter.room(p);
  if(room==null||room.chief==null||room.chief.m_9236_()!=p.m_9236_())return null;
  var e=room.chief;var life=Titan.alive.get(e);
  if(life==null||life.max<=0)return null;
  return new PactBossHudData(e.m_19879_(),e.m_20148_(),e.m_9236_().m_46472_().m_135782_().toString(),Math.max(0,Math.min(life.max,life.hp)),life.max,Math.max(0,e.m_21230_()),Math.max(1,Math.min(life.phases,life.phase)),Math.max(1,life.phases));
 }
 static int percent(LivingEntity e){
  if(e==null)return 0;
  var life=Titan.alive.get(e);
  double n=life!=null&&life.max>0?life.hp/(double)life.max:e.m_21223_()/Math.max(1.0,e.m_21233_());
  return (int)Math.round(100*Math.max(0,Math.min(1,n)));
 }
 static void sync(ServerPlayer p){
  if(p.f_8906_==null||PactWire.channel==null)return;
  var data=snapshot(p);var last=sent.get(p.f_8906_);
  if(data==null&&last==null)return;
  if(data==null){sent.remove(p.f_8906_);PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book("~H0"));return;}
  String body=data.encode();long now=System.nanoTime();
  if(last!=null&&last.body.equals(body)&&now-last.at<4000000000L)return;
  sent.put(p.f_8906_,new Sent(body,now));
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book("~H"+body));
 }
}
