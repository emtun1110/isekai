package vn.isekai;

import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai")
public final class PactWildEvents {
 record Notice(BlockPos pos,long due,String biome){}
 static final List<Notice> queue=new ArrayList<>();
 static final Map<BlockPos,Long> cooldown=new HashMap<>();
 static long last;
 static boolean busy;
 static final String BOSS="ikWildEcho";
 static String biome(ServerLevel l,BlockPos pos){
  return l.m_204166_(pos).m_203543_().map(key->key.m_135782_().toString()).orElse("");
 }
 static boolean allowed(ServerLevel l,BlockPos pos){
  if(!l.m_46805_(pos)||!l.m_6857_().m_61937_(pos)||pos.m_123342_()<40||pos.m_123342_()>180||
     PactWild.distance(l,pos.m_123341_(),pos.m_123343_())<300)return false;
  for(int dx=-16;dx<=16;dx+=16)for(int dz=-16;dz<=16;dz+=16)
   if(Protection.block(l,null,pos.m_7918_(dx,0,dz)))return false;
  var ground=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(l.m_8055_(pos.m_7495_()).m_60734_());
  return ground!=null&&(ground.toString().equals("minecraft:grass_block")||
          ground.toString().equals("minecraft:sand"))&&
         l.m_46859_(pos)&&l.m_46859_(pos.m_7494_())&&l.m_45527_(pos);
 }
 static BlockPos site(ServerLevel l,BlockPos center){
  for(int[] delta:new int[][]{{18,0},{0,18},{-18,0},{0,-18},{13,13},{-13,13},{13,-13},{-13,-13}}){
   var p=center.m_7918_(delta[0],0,delta[1]);
   if(!l.m_46805_(p))continue;
   for(int dy=8;dy>=-8;dy--){
    var surface=p.m_7918_(0,dy,0);
    if(!allowed(l,surface))continue;
    String b=biome(l,surface);
    if(b.equals("minecraft:plains")||b.equals("minecraft:desert"))return surface;
   }
  }
  return null;
 }
 static boolean close(BlockPos a,BlockPos b,int range){
  return Math.hypot((double)a.m_123341_()-b.m_123341_(),(double)a.m_123343_()-b.m_123343_())<=range;
 }
 static List<Mob> monsters(ServerLevel l,BlockPos pos,int r){
  return l.m_6443_(Mob.class,new net.minecraft.world.phys.AABB(pos).m_82400_(r),m->m instanceof Enemy&&m.m_6084_());
 }
 static void start(ServerLevel l,Notice n,long now){
  start(l,n,now,l.m_6907_());
 }
 static List<Mob> start(ServerLevel l,Notice n,long now,List<ServerPlayer> audience){
  var added=new ArrayList<Mob>(3);
  var pos=n.pos;
  if(!allowed(l,pos)||!biome(l,pos).equals(n.biome)||audience.stream().noneMatch(p->eligible(p)&&close(pos,p.m_20183_(),48)))return added;
  if(monsters(l,pos,256).stream().anyMatch(m->m.m_19880_().contains(BOSS)))return added;
  boolean sand=n.biome.equals("minecraft:desert");
  for(int i=0;i<3;i++){
   var at=pos.m_7918_(i*2,0,0);
   if(!allowed(l,at)||!biome(l,at).equals(n.biome)||monsters(l,at,64).size()>=12)break;
   String kind=sand?(i==0?"husk":"spider"):(i==0?"witch":"pillager");
   var type=ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("minecraft",kind));
   Mob mob=(Mob)type.m_20615_(l);
   if(mob==null)return added;
   mob.m_7678_(at.m_123341_()+.5,at.m_123342_(),at.m_123343_()+.5,0,0);
   if(!l.m_45786_(mob)){if(i==0)return added;continue;}
   PactWild.prepare(l,mob);
   if(!PactWild.managed(mob))return added;
   if(i==0)mob.m_19880_().add(BOSS);
   mob.getPersistentData().m_128356_(PactWild.EXTRA,now+4800);
   armEventGuard(l,mob);
   mob.m_6593_(Component.m_237113_(i==0?(sand?"Phân thân Dravon":"Phân thân Aelia"):sand?"Long thú sa mạc":"Lính canh thảo nguyên"));
   if(!l.m_7967_(mob))break;
   added.add(mob);
  }
  return added;
 }
 // The event creates mobs directly, not via vanilla FinalizeSpawn.
 // Arm only its Pillager guards, once, without rerolling RPG/Champions or
 // allowing repeat event equipment farming. Also repairs older saved guards.
 static final String ARMED="ikWildEventGuardArmedV1";
 static void armEventGuard(ServerLevel l,Mob mob){
  var data=mob.getPersistentData();
  if(!(mob instanceof Pillager)||l!=l.m_7654_().m_129783_()||!PactWild.managed(mob)||
    data.m_128454_(PactWild.EXTRA)<=l.m_46467_()||data.m_128471_(ARMED))return;
  if(mob.m_21205_().m_41619_()&&mob.m_21206_().m_41619_()){
   mob.m_8061_(EquipmentSlot.MAINHAND,new net.minecraft.world.item.ItemStack(Economy.item("minecraft:crossbow")));
   mob.m_21409_(EquipmentSlot.MAINHAND,0f);
  }
  data.m_128379_(ARMED,true);
 }
 @SubscribeEvent public static void restoreGuard(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
  if(event.getLevel() instanceof ServerLevel l&&event.getEntity() instanceof Pillager guard)armEventGuard(l,guard);
 }
 static boolean eligible(ServerPlayer p){
  return !p.m_5833_()&&p.m_6084_()&&!p.m_7500_()&&Isekai.val(p,"inside")==0&&!Retreat.here(p);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!PactWild.enabled())return;
  long nano=System.nanoTime();
  if(last!=0&&nano-last>65000000)busy=true;
  last=nano;
  var server=e.getServer();
  if(server.m_129921_()%100!=0)return;
  boolean skip=busy;busy=false;
  var l=server.m_129783_();long now=l.m_46467_();
  cooldown.values().removeIf(t->t<=now);
  PactWild.farms.values().removeIf(f->now-f.tick()>1200);
  queue.removeIf(n->{
   if(now<n.due)return false;
   if(!skip)start(l,n,now);
   return true;
  });
  if(skip||server.m_129921_()%1200!=0)return;
  for(var p:l.m_6907_()){
   if(!eligible(p))continue;
   var pos=site(l,p.m_20183_());
   if(pos==null||cooldown.keySet().stream().anyMatch(q->close(q,pos,260)))continue;
   String b=biome(l,pos);
   if(!b.equals("minecraft:plains")&&!b.equals("minecraft:desert"))continue;
   if(monsters(l,pos,64).size()>=12)continue;
   queue.add(new Notice(pos,now+400,b));cooldown.put(pos,now+12000);
   for(var q:l.m_6907_())if(close(q.m_20183_(),pos,64))
    q.m_213846_(Component.m_237113_("Vết nứt mở sau 20 giây • X "+pos.m_123341_()+" • Z "+pos.m_123343_()));
  }
 }
 @SubscribeEvent public static void expire(LivingEvent.LivingTickEvent e){
  if(!(e.getEntity() instanceof Mob m)||m.f_19797_%40!=0||!(m.m_9236_() instanceof ServerLevel l))return;
  var data=m.getPersistentData();
  long end=data.m_128454_(PactWild.EXTRA);
  if(end>0&&l.m_46467_()>=end&&m.m_5448_()==null)m.m_146870_();
 }
 @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){
  queue.clear();cooldown.clear();last=0;busy=false;
 }
}
