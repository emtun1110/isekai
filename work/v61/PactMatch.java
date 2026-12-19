package vn.isekai;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.server.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import static vn.isekai.Star.*;
import static vn.isekai.Pact.*;
import static vn.isekai.PactPark.*;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

@Mod.EventBusSubscriber(modid="isekai")
public class PactMatch {
 final Game game;
 final List<Mob> props=new ArrayList<>();
 final Set<BlockPos> holes=new HashSet<>();
 final Map<UUID,Integer> side=new HashMap<>();
 final int[] score={0,0};
 final int[] treasure={rand(24),rand(24)};
 final Set<UUID> alive=new HashSet<>();
 UUID hunt;
 boolean closed;
 PactMatch(Game g){game=g;}
 static boolean onCourt(ServerPlayer p,int k){
  return Retreat.here(p)&&occupied.contains(k)&&Math.abs(p.m_20185_()-cx(k))<16&&Math.abs(p.m_20189_()-16)<16&&Math.abs(p.m_20186_()-Y)<16;
 }
 void setup(){
  int i=0;int k=game.k;
  for(var u:game.ids){
   var q=find(u);side.put(u,i%2);alive.add(u);
   if(k==8)say(q,"Đội "+(1+i%2)+" • tìm 5 cổ vật");
   if(k==6)q.m_8999_(game.arena,game.x+.5+6*Math.cos(i*1.04),Y+1,16.5+6*Math.sin(i*1.04),0,0);
   if(k==3)q.m_8999_(game.arena,game.x-8.5,Y+2,7.5,270,0);
   if(k==0){
    var horse=spawn(game.arena,game.x+i-3,Y+1,16,"horse","Tuấn mã",30,q);
    if(horse instanceof Horse h){
     h.m_6710_(null);h.m_20331_(true);h.m_19880_().add("mount61");props.add(h);
     var tag=new CompoundTag();h.m_20240_(tag);tag.m_128379_("Tame",true);tag.m_128405_("Age",0);
     var saddle=new CompoundTag();saddle.m_128359_("id","minecraft:saddle");saddle.m_128344_("Count",(byte)1);tag.m_128365_("SaddleItem",saddle);
     h.m_20258_(tag);q.m_20329_(h);}
   }
   if(k==5)q.m_8999_(game.arena,game.x+i-3+.5,Y+1,25,180,0);
   if(k==1&&u.equals(game.wolf)){fx(q,"blindness",10);fx(q,"slowness",10);}
   i++;
  }
  if(k==5)for(int j=-1;j<=1;j++){
   var target=spawn(game.arena,game.x+j*5,Y+1,9,"slime","◎ "+(2+j)+" điểm",25,find(game.wolf));
   if(target!=null){target.m_21557_(true);target.m_6710_(null);target.m_19880_().add("bull61");props.add(target);}
  }
 }
 void close(){
  if(closed)return;closed=true;
  play.remove(game.k,game);
  for(var m:props)remove(m);
  for(var pos:holes)if(game.arena.m_46859_(pos))game.arena.m_7731_(pos,Island.block("cyan_stained_glass"),2);
  for(var u:alive){var p=find(u);if(p!=null&&game.k==6&&onCourt(p,6))p.m_8999_(game.arena,game.x+.5,Y+1,29,180,0);}
 }
 void step(){
  if(game.k==5)for(int i=0;i<props.size();i++){
   var m=props.get(i);m.m_6034_(game.x+.5+9*Math.sin((sec-game.start)*.44+i*2),Y+1,7+i*3);
  }
  if(game.k==7&&(sec-game.start)%30==15)game.msg("Đêm xuống • Sói chọn /khue can Ten trong 15 giây");
 }
 void player(ServerPlayer p){
  UUID u=id(p);int k=game.k,i=game.score(p),t=sec-game.start;
  if(k==3){
   var a=route[Math.min(23,i*6+5)];
   Isekai.bar(p,"Cờ "+(i+1)+"/4 • "+t+"s");
   if(p.m_20186_()<Y+1.2){var b=route[i*6];p.m_8999_(game.arena,game.x+b[0]+.5,Y+2+i*3,16.5+b[1],270,0);}
   else if(Math.abs(p.m_20185_()-game.x-a[0]-1)<1.5&&Math.abs(p.m_20189_()-17-a[1])<1.5&&p.m_20186_()>=Y+4+3*i){
    game.add(p,1);if(i==3){game.msg("Thời gian "+t+"s");game.end(u);}}
  }
  if(k==6){
   int x=p.m_146903_(),z=p.m_146907_();var b=new BlockPos(x,Y,z);
   if(p.m_20186_()<Y+.96||Math.abs(x-game.x)>10||Math.abs(z-16)>10){
    game.ids.remove(u);games.remove(u);game.msg(name(p)+" đã rơi");p.m_8999_(game.arena,game.x+.5,Y+1,29,180,0);return;}
   if(t>=2&&game.arena.m_8055_(b).m_60713_(Island.block("cyan_stained_glass").m_60734_())){
    holes.add(b);game.arena.m_7731_(b,Island.block("air"),2);}
  }
  if(k==8){
   int team=side.get(u);var a=route[treasure[team]];
   double dx=game.x+a[0]+.5-p.m_20185_(),dz=16.5+a[1]-p.m_20189_();
   int dist=(int)Math.hypot(dx,dz);
   Isekai.bar(p,"Đội "+(team+1)+" • "+score[0]+" - "+score[1]+" • "+(dist<4?"Nóng":dist<10?"Ấm":"Lạnh"));
   if(dist<5)PactArt.dot(p,"end_rod",new Vec3(game.x+.5+a[0],Y+2.3,16.5+a[1]));
   if(dist<=1){treasure[team]=(treasure[team]+6+rand(12))%24;game.add(p,1);if(++score[team]==5){game.msg("Đội "+(team+1)+" thắng");game.end(null);}}
  }
  if(k==9)Isekai.bar(p,"Đơn "+(i+1)+" • "+list("Bánh mì|Bánh quy|Bánh kem")[i%3]);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void target(LivingAttackEvent e){
  if(!e.getEntity().m_19880_().contains("bull61"))return;
  e.setCanceled(true);
  if(e.getSource().m_7639_() instanceof ServerPlayer p&&e.getSource().m_7640_() instanceof AbstractArrow arrow){
   Game g=games.get(id(p));if(g!=null&&g.match!=null&&g.k==5&&p.m_20189_()>20&&g.match.props.contains(e.getEntity())){
    g.add(p,1+g.match.props.indexOf(e.getEntity()));arrow.m_146870_();}
  }
 }
 @SubscribeEvent public static void horse(PlayerInteractEvent.EntityInteract e){if(e.getTarget().m_19880_().contains("mount61"))e.setCanceled(true);}
 @SubscribeEvent public static void inventory(net.minecraftforge.event.entity.player.PlayerContainerEvent.Open e){
  if(e.getEntity() instanceof ServerPlayer p&&p.m_20202_()!=null&&p.m_20202_().m_19880_().contains("mount61"))p.m_6915_();
 }
}
