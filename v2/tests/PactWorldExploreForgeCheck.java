package vn.isekai;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai")
public final class PactWorldExploreForgeCheck{
 static int ticks;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void run(net.minecraft.server.MinecraftServer s)throws Exception{
  var l=s.m_129783_();
  if(Boolean.getBoolean("isekai.worldRestartQA")){
   var data=PactWorldEventData.get(l);
   var saved=data.events().stream().filter(event->event.active()&&event.kind()==PactWorldRules.Kind.METEOR&&event.biome().equals("minecraft:forest")).findFirst().orElseThrow();
   need(data.progress(saved.id(),new UUID(334,1))==1,"native saved event and player progress after clean restart");
   data.remove(saved.id());
  }
  var spawn=l.m_220360_();int x=((spawn.m_123341_()+800)&~15)+2,z=(spawn.m_123343_()&~15)+2;
  for(int dx=-1;dx<=3;dx++)for(int dz=-1;dz<=1;dz++)l.m_6325_((x>>4)+dx,(z>>4)+dz);
  var cmd=s.m_129892_();var src=s.m_129893_();
  // Actual registered structure sets and actual binary template/chest placement;
  // test commands run exclusively in the disposable QA world.
  int ruin=cmd.m_230957_(src,"place structure isekai:world_ruins "+x+" 160 "+z);
  int dungeon=cmd.m_230957_(src,"place structure isekai:world_dungeon "+(x+32)+" -16 "+z);
  need(ruin>0&&dungeon>0,"real registered structures "+ruin+"/"+dungeon);
  int template=cmd.m_230957_(src,"place template isekai:world/world_ruins_0 "+x+" 190 "+z);
  need(template>0,"real template");
  var at=new BlockPos(x+5,191,z+9);
  var be=l.m_7702_(at);
  need(be instanceof RandomizableContainerBlockEntity,"treasure block entity "+be);
  var chest=(RandomizableContainerBlockEntity)be;
  need(chest.m_187482_().m_128461_("LootTable").equals("isekai:chests/world_ruins"),"native loot table");
  var p=PactWorldDirectorForgeCheck.player(s,l,"WorldExploreQA");p.m_7678_(at.m_123341_()+.5,191,at.m_123343_()-2,0,0);
  need(PactWorldRelic.discover(p,chest,at),"actual reward on discovery");
  need(PactWorldRelic.discover(p,chest,at),"replay");
  String source="world:ruin:"+at.m_123341_()+":"+at.m_123342_()+":"+at.m_123343_();
  need(PactTreasure.live(p).visible().stream().filter(r->r.source().equals(source)).count()==1,"one bound ruin chest");
  var w=PactWorldChill.state(p);String[] fish={"minecraft:cod","minecraft:salmon","minecraft:pufferfish","minecraft:tropical_fish"},ores={"minecraft:iron_ore","minecraft:coal_ore","minecraft:gold_ore","minecraft:copper_ore","minecraft:lapis_ore","minecraft:redstone_ore"};
  for(int i=0;i<w.goals[0];i++)PactWorldChill.record(p,0,fish[i%fish.length]);
  for(int i=0;i<w.goals[1];i++)PactWorldChill.record(p,1,ores[i%ores.length]);
  for(int i=0;i<w.goals[2];i++)PactWorldChill.record(p,2,"isekai:qa_biome_"+i);
  var state=PactWorldChill.state(p);
  need(state.all()&&state.paid==31,"all weekly paid "+state.paid);
  need(PactGift3.wallet(p).m_128469_("vanbao14").m_128451_("ticket")==3,"three regular tickets exactly");
  long receipts=PactTreasure.live(p).visible().stream().filter(r->r.source().startsWith("world:weekly:")).count();need(receipts==2,"two weekly chests");
  PactWorldChill.record(p,0,"minecraft:cod");
  need(PactTreasure.live(p).visible().stream().filter(r->r.source().startsWith("world:weekly:")).count()==2&&PactGift3.wallet(p).m_128469_("vanbao14").m_128451_("ticket")==3,"weekly replay no extra");
  String info=PactWorldExploreNet.snapshot(p);need(info.contains("Câu cá")&&info.contains("Đã nhận")&&info.contains("Di tích"),"actual server snapshot");
  System.out.println("WORLD EXPLORE FORGE PASS two structures, native loot, one discovery chest, four goals, tickets and repeat");
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.worldExploreQA"))return;
  if(++ticks==20){
   var s=e.getServer();var l=s.m_129783_();var spawn=l.m_220360_();int x=((spawn.m_123341_()+800)&~15)+2,z=(spawn.m_123343_()&~15)+2;
   s.m_129892_().m_230957_(s.m_129893_(),"forceload add "+(x-32)+" "+(z-32)+" "+(x+80)+" "+(z+48));
  }
  if(ticks!=240)return;
  try{run(e.getServer());}catch(Throwable t){System.out.println("WORLD EXPLORE FORGE FAIL");t.printStackTrace();}
 }
}
