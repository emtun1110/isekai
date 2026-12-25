package vn.isekai;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Optional test-only, actual N menu and network path. No reward mutation. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class ColdAtlas0328ClientQA {
 static final Path IN=Path.of("qa-cold-atlas-step.txt"),OUT=Path.of("cold-atlas-smoke");
 static int stage,ticks;
 static PactAtlas atlas;
 static SmartDesk desk;
 static boolean renderAtlas,renderDesk;
 static int legacyTab;
 static void require(boolean condition,String label){if(!condition)throw new AssertionError(label);}
 static PactIndex.Entry row(String cmd){
  return atlas.shownRows.stream().filter(e->e.cmd().equals(cmd)).findFirst().orElseThrow(()->new AssertionError("Missing "+cmd+" at tab "+atlas.tab));
 }
 static void fail(Throwable ex){ex.printStackTrace();stage=99;try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}}
 static void picture(String name)throws Exception{
  Files.createDirectories(OUT);
  var png=OUT.resolve(name+".png");
  try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(png);}
  require(Files.size(png)>1024,"screenshot "+name);
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(!Boolean.getBoolean("isekai.orbitqa")||event.phase!=TickEvent.Phase.END||!Files.isRegularFile(IN)||stage>=5)return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.m_91403_()==null)return;
  try{
   require(++ticks<=400,"cold atlas test timeout stage "+stage);
   switch(stage){
    case 0->{
     if(HudLink.current==null)return;
     PactWire.profile=new String[0];PactWire.updated=0;
     atlas=new PactAtlas(Component.m_237113_("Sổ Dị Giới"));mc.m_91152_(atlas);atlas.select(0);
     require(row(PactLegacyCrates.ENTRY)!=null,"old chest N home link");
     atlas.pick(row("@directory"));atlas.pick(row("@29"));
     require(atlas.tab==29&&PactWire.profile.length==0,"VQMM cold-open before packet");
     atlas.pick(row("@wheel0"));atlas.pick(row("@odds36"));
     require(atlas.wheel==0&&atlas.oddsView==0,"cold catalog path");
     stage=1;
    }
    case 1->{
     // No synthetic snapshot or local packet fabrication: wait for actual server.
     if(!renderAtlas)return;
     require(atlas.oddsView==0&&atlas.wheel==0,"cold catalog kept after server profile");
     atlas.back();atlas.back();
     atlas.pick(row(PactLegacyCrates.ENTRY));
     require(mc.f_91080_ instanceof SmartDesk,"legacy actual journal did not open");
     desk=(SmartDesk)mc.f_91080_;
     require("vbboxes".equals(SmartDesk.awaiting),"legacy actual request");
     stage=2;
    }
    case 2->{
     if(!renderDesk)return;
     if(legacyTab<2){legacyTab++;renderDesk=false;PactMenuHub.click(desk,"~crate"+legacyTab);return;}
     require(PactMenuHub.back(desk)&&mc.f_91080_==atlas,"return to same VQMM atlas");
     stage=3;
    }
    case 3->{
     if(mc.f_91080_!=atlas)return;
     require(atlas.tab==29&&row(PactLegacyCrates.ENTRY)!=null,"VQMM return retained old crate");
     stage=4;
    }
    default->{}
   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void rendered(ScreenEvent.Render.Post event){
  if(!Boolean.getBoolean("isekai.orbitqa")||!Files.isRegularFile(IN)||stage>=5)return;
  try{
   if(stage==1&&event.getScreen()==atlas&&atlas.clock36()>0&&PactWire.profile.length>=25&&atlas.profileSeen==PactWire.profile&&!renderAtlas){
    require(PactAtlas.profileActor(PactWire.profile)>0,"actual server portrait id");
    require(PactOrbitCatalog.rows(0,0).size()==Luck.weights[0].length,"authoritative catalog");
    picture("catalog-arrived");renderAtlas=true;
   }
   if(stage==2&&event.getScreen()==desk&&!renderDesk){
    var crates=SmartDesk.reply.stream().filter(r->r.id().isEmpty()).map(r->PactMayaData.crate(r.label())).filter(Objects::nonNull).toList();
    var options=SmartDesk.reply.stream().filter(r->!r.id().isEmpty()).map(SmartDesk.Row::id).toList();
    if(crates.size()<Luck.loot.length||!options.containsAll(List.of("vbopen0","vbopen1","vbopen2","vbbag")))return;
    require(crates.size()==Luck.loot.length,"actual server sent all legacy loot");
    for(int i=0;i<crates.size();i++)for(int j=0;j<3;j++)require(crates.get(i).rate(j)==Luck.crates[j][i],"actual legacy table");
    require(desk.zones.stream().map(SmartDesk.Hot::cmd).toList().containsAll(List.of("~crate0","~crate1","~crate2")),"enhanced real legacy tabs rendered");
    picture("legacy-arrived-"+legacyTab);renderDesk=true;
   }
   if(stage==4&&event.getScreen()==atlas){
    picture("return");Files.writeString(OUT.resolve("PASS.ok"),"Actual N→VQMM before summary→server profile→catalog→legacy server rows→return; no reward or debit");
    stage=5;
   }
  }catch(Throwable ex){fail(ex);}
 }
}
