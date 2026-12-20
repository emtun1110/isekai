package vn.isekai;

import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import static vn.isekai.PactNpcRoutine.*;

@Mod.EventBusSubscriber(modid="isekai")
public final class NpcForgeCheck {
 static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
 static CompoundTag tag(Entity e){return e.m_20240_(new CompoundTag());}
 @SubscribeEvent public static void started(ServerStartedEvent event){
  var server=event.getServer();
  try{
   ServerLevel l=null;
   for(var level:server.m_129785_())if(Isekai.dim(level).equals(PactNpcActors.DIM))l=level;
   if(l==null)throw new AssertionError("Mây Đào dimension missing");
   var p=new ServerPlayer(server,l,new GameProfile(UUID.randomUUID(),"CheckMayaNpc"));
   final int id=3,x=CloudCast.POS[id][0],z=CloudCast.POS[id][1];
   for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++){
    l.m_6325_((x+dx)>>4,(z+dz)>>4);
    for(int y=285;y<=288;y++)l.m_7731_(new BlockPos(x+dx,y,z+dz),Island.block(y==285?"stone":"air"),2);
   }
   var home=new Point(x+.5,z+.5);
   p.m_7678_(x+3.5,286,z+.5,0,0);
   String at="execute positioned "+home.x()+" 286 "+home.z()+" ";
   var area=new AABB(x-4,284,z-4,x+5,291,z+5);
   var original=l.m_6443_(Entity.class,area,e->true);
   if(original.stream().noneMatch(e->e.m_19880_().contains("md_id3")))
    check(Isekai.cmd(p,at+"run summon "+CloudCast.hit(id))>0,"Legacy interaction fixture");
   if(original.stream().noneMatch(e->e.m_19880_().contains("md_vis3")))
    check(Isekai.cmd(p,at+"run summon "+CloudCast.model(id))>0,"Legacy model fixture");
   if(original.stream().noneMatch(e->e.m_19880_().contains("md_name3")))
    check(Isekai.cmd(p,at+"run summon "+CloudCast.plate(id))>0,"Legacy label fixture");
   var es=l.m_6443_(Entity.class,area,e->true);
   var hits=es.stream().filter(e->e.m_19880_().contains("md_id3")&&e.m_19880_().contains("md_cast")).toList();
   var hit=hits.get(0);
   var model=es.stream().filter(e->e.m_19880_().contains("md_vis3")).findFirst().orElseThrow();
   var label=es.stream().filter(e->e.m_19880_().contains("md_name3")).findFirst().orElseThrow();
   var hitUuid=hit.m_20148_();var modelUuid=model.m_20148_();var labelUuid=label.m_20148_();
   var originalModel=tag(model).m_128469_("item");
   check(tag(model).m_128461_("billboard").equals("vertical"),"legacy save starts billboarded");
   long now=100;
   PactNpcActors.legacyTick(p,id,now,home);
   check(tag(model).m_128461_("billboard").equals("fixed"),"retrofit fixes camera-facing visual");
   check(hits.stream().allMatch(e->e.m_7755_().getString().equals("Sora · Bưu tá"))&&model.m_7755_().getString().equals("Sora · Bưu tá"),"both Jade ray targets expose Sora's real name (hit="+hit.m_7755_().getString()+", model="+model.m_7755_().getString()+", hit custom="+hit.m_7770_()+", model custom="+model.m_7770_()+")");
   check(tag(model).m_128469_("item").m_128461_("id").equals(originalModel.m_128461_("id")),"keeps the original knowledge book backing model");
   check(PactNpcActors.pos(hit).distance(PactNpcActors.pos(model))<.001&&PactNpcActors.pos(hit).distance(PactNpcActors.pos(label))<.001,"three parts stay aligned");
   check(Math.abs(wrap(hit.m_146908_()-PactNpcActors.modelYaw(model.m_146908_())))<.1,"visual model front stays aligned with world yaw");
   var previous=PactNpcActors.pos(hit);
   var prevYaw=hit.m_146908_();
   p.m_7678_(x-3,286,z+.5,0,0);
   PactNpcActors.legacyTick(p,id,now,home); // second nearby player in same tick must not turn or walk this actor
   check(PactNpcActors.pos(hit).distance(previous)<.001&&hit.m_146908_()==prevYaw,"no duplicate step/face on same world tick");
   for(long tick=104;tick<=112;tick+=4){
    var before=PactNpcActors.pos(hit);
    PactNpcActors.legacyTick(p,id,tick,home);
    check(PactNpcActors.pos(hit).distance(before)<=.161,"smooth bounded movement");
   }
   var conversation=PactNpcActors.pos(hit);
   PactNpcActors.motion(hit).greet(PactNpcActors.pos(p),112);
   for(long tick=116;tick<112+GREETING_TICKS;tick+=4)PactNpcActors.legacyTick(p,id,tick,home);
   check(PactNpcActors.pos(hit).distance(conversation)<.001,"only explicit greeting stops the routine");
   check(Math.abs(wrap(hit.m_146908_()-toward(conversation,PactNpcActors.pos(p))))<1,"explicit greeting faces visitor");
   for(long tick=112+GREETING_TICKS;tick<=224;tick+=4)PactNpcActors.legacyTick(p,id,tick,home);
   check(PactNpcActors.pos(hit).distance(conversation)>.05,"work resumes after the greeting");
   check(l.m_8791_(hitUuid)==hit&&l.m_8791_(modelUuid)==model&&l.m_8791_(labelUuid)==label,"Same legacy entity UUIDs survive the routine");
   System.out.println("MAY DAO NPC FORGE PASS");
  }catch(Throwable e){e.printStackTrace();System.out.println("MAY DAO NPC FORGE FAIL");}
 }
}
