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

/** Optional test-only, actual N menu and network path. One explicit test-world chest confirmation; never packaged. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class ColdAtlas0328ClientQA {
 static final Path IN=Path.of("qa-cold-atlas-step.txt"),OUT=Path.of("cold-atlas-smoke");
 static int stage,ticks;
 static PactAtlas atlas;
 static SmartDesk desk;
 static boolean renderAtlas,renderDesk;
 static int legacyTab;
 static String token="";
 static void click(String action){var z=desk.zones.stream().filter(h->h.cmd().equals(action)).findFirst().orElseThrow(()->new AssertionError("missing zone "+action));require(desk.m_6375_(z.x()+z.w()/2.0,z.y()+z.h()/2.0,0),"actual screen click "+action);}
 static int count(){return SmartDesk.reply.stream().filter(r->r.id().equals("vbopen2")).map(r->PactLegacyCrates.count(r.label())).filter(x->!x.isEmpty()).mapToInt(Integer::parseInt).findFirst().orElse(-1);}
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
  if(!Boolean.getBoolean("isekai.orbitqa")||event.phase!=TickEvent.Phase.END||!Files.isRegularFile(IN)||stage>=12)return;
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
     var e=row(PactLegacyCrates.ENTRY);
     int idx=atlas.shownRows.indexOf(e);atlas.page=idx/atlas.capacity;int pos=idx%atlas.capacity;
     require(atlas.m_6375_(atlas.left+8+pos%atlas.cols*atlas.cw,atlas.top+atlas.gridTop()+2+pos/atlas.cols*PactAtlas.ROW_STEP,0),"real Atlas chest cell click");
     require(mc.f_91080_ instanceof SmartDesk,"legacy actual journal did not open");
     desk=(SmartDesk)mc.f_91080_;
     require("vbboxes".equals(SmartDesk.awaiting),"legacy actual request");
     stage=2;
    }
    case 2->{
     if(!renderDesk)return;
     if(legacyTab<2){legacyTab++;renderDesk=false;click("~crate"+legacyTab);return;}
     require(count()==2,"QA server seeded precisely two star rương");
     // Click open (once). It may only create a quote, not spend a chest.
     click("vbopen2");
     require(mc.f_91080_ instanceof SmartDesk,"quote is within server-backed Atlas shell");
     desk=(SmartDesk)mc.f_91080_;renderDesk=false;stage=3;
    }
    case 3->{
     if(!renderDesk)return;
     require(!token.isEmpty(),"server quote token");
     click(token);
     require(mc.f_91080_ instanceof SmartDesk,"reward screen");
     desk=(SmartDesk)mc.f_91080_;renderDesk=false;stage=4;
    }
    case 4->{
     if(!renderDesk)return;
     click("vbboxes");desk=(SmartDesk)mc.f_91080_;renderDesk=false;stage=5;
    }
    case 5->{
     if(!renderDesk)return;
     require(count()==1,"one and only one chest consumed");
     click("~atlasBack");
     require(mc.f_91080_==atlas,"return to same VQMM atlas");
     stage=6;
    }
    case 6->{
     if(mc.f_91080_!=atlas)return;
     require(atlas.tab==29&&row(PactLegacyCrates.ENTRY)!=null,"VQMM return retained old crate");
     atlas.pick(row("hoi vbbag"));if(mc.f_91080_==atlas)atlas.submit();
     require(mc.f_91080_ instanceof SmartDesk,"actual Vạn Bảo warehouse route");desk=(SmartDesk)mc.f_91080_;renderDesk=false;stage=7;
    }
    case 7->{
     if(!renderDesk)return;
     click("~atlasRail20");
     require(mc.f_91080_==atlas&&atlas.tab==20,"direct rail navigation returns same Atlas on Tower");
     stage=8;
    }
    case 8->{
     require(PactMenuHub.journal(atlas,"scmap"),"actual server floor preview");
     desk=(SmartDesk)mc.f_91080_;renderDesk=false;stage=9;
    }
    case 9->{
     if(!renderDesk)return;
     click("~atlasRail0");require(mc.f_91080_==atlas&&atlas.tab==0,"rail returns actual root");stage=10;
    }
    default->{}
   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void rendered(ScreenEvent.Render.Post event){
  if(!Boolean.getBoolean("isekai.orbitqa")||!Files.isRegularFile(IN)||stage>=12)return;
  try{
   if(stage==1&&event.getScreen()==atlas&&atlas.clock36()>0&&PactWire.profile.length>=25&&atlas.profileSeen==PactWire.profile&&!renderAtlas){
    require(PactAtlas.profileActor(PactWire.profile)>0,"actual server portrait id");
    require(PactOrbitCatalog.rows(0,0).size()==Luck.weights[0].length,"authoritative catalog");
    picture("catalog-arrived");renderAtlas=true;
   }
   if((stage==2||stage==5)&&event.getScreen()==desk&&!renderDesk){
    var crates=SmartDesk.reply.stream().filter(r->r.id().isEmpty()).map(r->PactMayaData.crate(r.label())).filter(Objects::nonNull).toList();
    var options=SmartDesk.reply.stream().filter(r->!r.id().isEmpty()).map(SmartDesk.Row::id).toList();
    if(crates.size()<Luck.loot.length||!options.containsAll(List.of("vbopen0","vbopen1","vbopen2","vbbag")))return;
    require(crates.size()==Luck.loot.length,"actual server sent all legacy loot");
    for(int i=0;i<crates.size();i++)for(int j=0;j<3;j++)require(crates.get(i).rate(j)==Luck.crates[j][i],"actual legacy table");
    require(desk.zones.stream().map(SmartDesk.Hot::cmd).toList().containsAll(List.of("~crate0","~crate1","~crate2")),"enhanced real legacy tabs rendered");
    require(desk.zones.stream().anyMatch(z->z.cmd().equals("~atlasRail29")),"modern VQMM navigation rail present on real desk");
    picture(stage==5?"legacy-after-confirm":"legacy-arrived-"+legacyTab);renderDesk=true;
   }
   if(stage==3&&event.getScreen()==desk&&!renderDesk){
    var q=PactMayaData.chestQuote(SmartDesk.awaiting,SmartDesk.reply.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList());
    if(q==null)return;
    token=q.confirm();
    require(desk.zones.stream().anyMatch(z->z.cmd().equals(token)),"actual exact server token button");
    require(desk.zones.stream().anyMatch(z->z.cmd().equals("~atlasRail29")),"modern rail remains on quote");
    picture("legacy-chest-quote");renderDesk=true;
   }
   if(stage==4&&event.getScreen()==desk&&!renderDesk){
    var q=PactMayaData.chestResult(SmartDesk.awaiting,SmartDesk.reply.stream().map(r->new PactMayaData.Action(r.label(),r.id())).toList());
    if(q==null)return;
    require(desk.zones.stream().anyMatch(z->z.cmd().equals("vbboxes")),"actual reward return button");
    picture("legacy-chest-reward");renderDesk=true;
   }
   if(stage==7&&event.getScreen()==desk&&!renderDesk){
    if(!SmartDesk.awaiting.equals("vbbag")||SmartDesk.reply.stream().noneMatch(r->r.id().equals("vbboxes")))return;
    require(desk.zones.stream().anyMatch(z->z.cmd().equals("~atlasRail20")),"warehouse rail");
    picture("legacy-warehouse");renderDesk=true;
   }
   if(stage==9&&event.getScreen()==desk&&!renderDesk){
    if(!SmartDesk.awaiting.equals("scmap")||SmartDesk.reply.isEmpty())return;
    require(desk.zones.stream().anyMatch(z->z.cmd().equals("~atlasRail0")),"floor rail");
    picture("floor-preview");renderDesk=true;
   }
   if(stage==10&&event.getScreen()==atlas){
    picture("return");Files.writeString(OUT.resolve("PASS.ok"),"Actual N→VQMM before summary→server profile→catalog→real chest quotes→explicit real click→reward once→return");
    stage=12;
   }
  }catch(Throwable ex){fail(ex);}
 }
}
