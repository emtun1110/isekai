package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Test-only actual GUI render of old chest family using read-only synthetic
 * server response rows derived from the actual Luck tables. No opens or grants. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class LegacyCrate0328ClientQA {
 static final boolean ENABLED=Boolean.getBoolean("isekai.legacycrateqa");
 static final Path IN=Path.of("qa-legacy-crate-step.txt"),OUT=Path.of("legacy-crate-smoke");
 static int which=-1,saved=-1,stable;static SmartDesk screen;
 static void fail(Throwable ex){ex.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
  if(!ENABLED||event.phase!=TickEvent.Phase.END||!Files.isRegularFile(IN))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null)return;
  try{
   int t=Integer.parseInt(Files.readString(IN).trim());if(t<0||t>2||t==saved)return;
   if(t!=which){
    var atlas=new PactAtlas(Component.m_237113_("Sổ Dị Giới"));atlas.tab=0;atlas.filter();
    if(atlas.shownRows.stream().noneMatch(e->e.cmd().equals(PactLegacyCrates.ENTRY)))throw new AssertionError("N menu crate route absent");
    SmartDesk.reset();SmartDesk.awaiting="vbboxes";SmartDesk.topic="Rương Vạn Bảo";
    for(int i=0;i<Luck.loot.length;i++)SmartDesk.reply.add(new SmartDesk.Row(Luck.loot[i]+" • "+Luck.crates[0][i]+" / "+Luck.crates[1][i]+" / "+Luck.crates[2][i]+" %","",0));
    for(int i=0;i<3;i++)SmartDesk.reply.add(new SmartDesk.Row(Luck.name[5+i]+" "+i,"vbopen"+i,0));
    SmartDesk.reply.add(new SmartDesk.Row("Kho quà","vbbag",0));
    screen=new SmartDesk(2);mc.m_91152_(screen);which=t;stable=0;
    if(!PactMayaViews.localClick(screen,"~crate"+t))throw new AssertionError("Local tab refused");
   }
   ++stable;
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void shot(ScreenEvent.Render.Post e){
  if(!ENABLED||screen==null||e.getScreen()!=screen||stable<8||which==saved)return;
  try{
   Files.createDirectories(OUT);Path png=OUT.resolve("legacy-"+which+".png");
   try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("no screenshot");
   saved=which;Files.writeString(OUT.resolve("legacy-"+which+".ok"),"Actual N route presence, legacy UI and representative icons; synthetic server snapshot; no payment");
  }catch(Throwable ex){fail(ex);}
 }
}
