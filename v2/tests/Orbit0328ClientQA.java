package vn.isekai;
import java.nio.file.*;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Test-only actual screen rendering using synthetic, non-paying server snapshots.
 * No commands, RNG, grants or inventory modifications. Never ship this class. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class Orbit0328ClientQA {
 static final Path STEP=Path.of("qa-orbit-step.txt"),OUT=Path.of("orbit-smoke");
 static final boolean ENABLED=Boolean.getBoolean("isekai.orbitqa");
 static int stable;static String requested="",saved="";
 static PactAtlas screen;
 static void fail(Throwable ex){ex.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(!ENABLED||e.phase!=TickEvent.Phase.END||!Files.isRegularFile(STEP))return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null)return;
  try{
   String cmd=Files.readString(STEP).trim();
   if(cmd.isEmpty())return;
   String[] f=cmd.split(" ");
   if(f.length!=2||!f[0].matches("0|1|4|5|6|7|8|9")||!f[1].matches("catalog|spin|reveal"))throw new AssertionError(cmd);
   int t=Integer.parseInt(f[0]),now=1700000000;
   for(int i=0;t>=6&&t<=8&&PactOrbit.event(now)!=t&&i<500;i++)now+=900;
   String profile=now+","+(now+3)+",1,"+t+",0,0,0,";
   if(f[1].equals("catalog"))profile=now+",0,0,"+t+",0,0,0,";
   if(f[1].equals("reveal"))profile=now+","+(now-1)+",0,"+t+","+(now+3)+",5,1,Quà kiểm thử";
   String[] snapshot=new String[25];Arrays.fill(snapshot,"");snapshot[24]=profile;
   if(!cmd.equals(requested)){
    requested=cmd;stable=0;
    screen=new PactAtlas(Component.m_237113_("VQMM kiểm thử"));mc.m_91152_(screen);screen.tab=29;screen.refreshAt=Long.MAX_VALUE;
    screen.wheel=t;screen.oddsView=f[1].equals("catalog")?(t<2?t:t+1):-1;
   }
   // Deliberate bad/no portrait snapshot; never fabricate a player entity ID.
   if(f[1].equals("catalog")&&t==0){
    switch(stable%7){
     case 0->snapshot=new String[0];
     case 1->snapshot=new String[]{"","","",""};
     case 2->snapshot[13]="not-an-entity";
     case 3->snapshot[13]="2147483648";
     case 4->{snapshot[13]=null;snapshot[1]=null;snapshot[7]=null;}
     case 5->snapshot[13]="-100";
     default->snapshot[13]="";
    }
   }
   PactWire.profile=snapshot;PactWire.updated=System.nanoTime()-900000000L;
   if(screen==null||saved.equals(requested))return;
   if(f[1].equals("catalog")){
    for(var row:PactOrbitCatalog.rows(t,screen.orbitGradePage))if(PactOrbitCatalog.icon(row).m_41619_())throw new AssertionError("missing icon "+row);
   }else{
    if(!screen.orbitActive())throw new AssertionError("server snapshot not active");
    screen.m_7933_(32,0,0);
    if(!screen.orbitActive())throw new AssertionError("space skipped animation");
   }
   ++stable;
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void shot(ScreenEvent.Render.Post e){
  if(!ENABLED||screen==null||e.getScreen()!=screen||stable<9||saved.equals(requested))return;
  try{
   Files.createDirectories(OUT);
   Path png=OUT.resolve(requested.replace(' ','-')+".png");
   try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(png);}
   if(!Files.isRegularFile(png)||Files.size(png)<1024)throw new AssertionError("no screenshot");
   saved=requested;Files.writeString(OUT.resolve(requested.replace(' ','-')+".ok"),"Actual MC screen render, synthetic snapshot, no payment");
  }catch(Throwable ex){fail(ex);}
 }
}
