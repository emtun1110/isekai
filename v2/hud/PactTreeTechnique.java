package vn.isekai;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.PactTreeBalance.Stat.*;

final class PactTreeTechnique {
 private record Peer(int revision,long last,PactTreeTechniqueMath.Gauge gauge){}
 private static final Map<ServerPlayer,Peer> peers=new WeakHashMap<>();
 private final PactTreeBalance.State state;
 private final PactTreeTechniqueMath.Gauge gauge;
 private PactTreeTechnique(PactTreeBalance.State s,PactTreeTechniqueMath.Gauge g){state=s;gauge=g;}
 private static boolean safe(ServerPlayer p){
  if(PactTreeEffects.overworldPve(p)&&Pact.team(p,false).isEmpty())return true;
  peers.remove(p);return false;
 }
 static boolean eligible(ServerPlayer p,int branch,boolean fin,List<? extends Mob> targets){
  return !fin&&(branch==0||branch==3||branch==4||branch==7)&&safe(p)&&
   !targets.isEmpty()&&targets.stream().allMatch(m->m.m_6084_()&&PactTreeEffects.ordinary(m));
 }
 private static PactTreeTechnique current(ServerPlayer p){
  var s=PactTreeServer.allocation(p);
  if(s==null)return null;
  if(s.basis(MANA_CAP,route->true)+s.basis(MANA_COST,route->true)+s.basis(REGEN_MANA,route->true)+s.basis(EFFECT_DURATION,route->true)<=0)return null;
  var old=peers.get(p);long tick=p.m_284548_().m_46467_();
  var g=old!=null&&old.revision==s.revision()&&tick-old.last>=0&&tick-old.last<=60?old.gauge:new PactTreeTechniqueMath.Gauge();
  peers.put(p,new Peer(s.revision(),tick,g));return new PactTreeTechnique(s,g);
 }
 static void pulse(ServerPlayer p,int gained,boolean full){
  if(!safe(p)||Isekai.data(p).m_128469_("skill_tree_400_v1").m_128451_("revision")<=0)return;
  var old=peers.get(p);
  // During idle play don't calculate a ledger if there are no visible candidate mobs.
  if(old==null&&Pact.targets(p,11).stream().noneMatch(PactTreeEffects::ordinary))return;
  var t=current(p);if(t!=null)t.gauge.restore(gained,full,t.state.basis(MANA_CAP,route->true),t.state.basis(REGEN_MANA,route->true));
 }
 static PactTreeTechnique prepare(ServerPlayer p,int b,boolean fin,List<? extends Mob> targets){
  return eligible(p,b,fin,targets)?current(p):null;
 }
 PactTreeTechniqueMath.Payment plan(int base){return gauge.plan(base);}
 void pay(PactTreeTechniqueMath.Payment p){gauge.apply(p);}
 void landed(int base){gauge.landed(base,state.basis(MANA_COST,route->true));}
 static void debuff(PactTreeTechnique t,ServerPlayer caster,Mob mob,String key,int sec,int amplifier){
  if(t==null||!safe(caster)||!PactTreeEffects.ordinary(mob)){Pact.debuff(mob,key,sec,amplifier);return;}
  var effect=ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft",key));
  if(effect==null)return;
  int slot=key.equals("poison")?1:0;
  // Only the two already-present enemy debuffs at the call sites below are extended.
  var span=t.gauge.duration(slot,sec*20,t.state.basis(EFFECT_DURATION,route->true));
  if(mob.m_7292_(new MobEffectInstance(effect,sec*20+span.extra(),amplifier)))t.gauge.apply(span);
 }
}
