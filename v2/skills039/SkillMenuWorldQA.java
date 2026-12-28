package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Run only in the disposable live career test after physical casts. Uses real server packets. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class SkillMenuWorldQA {
 static final Path GO=Path.of("skills039-world.go"),OUT=Path.of("skills039-world");
 static int stage;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void shot(String n)throws Exception{Files.createDirectories(OUT);try(var x=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){x.m_85066_(OUT.resolve(n+".png"));}}
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}stage=99;}
 static boolean enabled(){return Boolean.getBoolean("isekai.skills039.worldqa")&&Files.exists(GO);}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!enabled()||stage==99)return;
  var mc=Minecraft.m_91087_();
  try{
   if(stage==0&&mc.f_91074_!=null&&mc.f_91073_!=null&&mc.f_91080_==null){
    PactAtlas.open(mc,1);stage=1;
   }else if(stage==2&&mc.f_91080_ instanceof PactAtlas a){
    int i=0;while(i<a.shownRows.size()&&!a.shownRows.get(i).cmd().equals("khue jobskill 1"))i++;
    need(i<a.shownRows.size()&&i<a.capacity,"real skill visible");
    int x,y;
    if(a.deck()){var q=a.deckBox(i);x=q[0]+q[2]/2;y=q[1]+q[3]-5;}
    else{x=a.left+6+(i%a.cols)*a.cw+20;y=a.top+a.gridTop()+(i/a.cols)*PactAtlas.ROW_STEP+8;}
    need(a.hit(x,y)==i,"real skill hit");a.m_6375_(x,y,0);
    need(a.jobChoice()&&PactAtlas.skillId(a.choice)==1,"real detail route");stage=3;
   }else if(stage==4&&mc.f_91080_ instanceof PactAtlas a){
    a.back();need(!a.jobChoice(),"return to real skill menu");
    Files.writeString(OUT.resolve("PASS.txt"),"Actual connected Forge client, real server skill metadata, click detail and return PASS");
    stage=99;
   }
  }catch(Throwable t){fail(t);}
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  if(!enabled()||stage==99||!(e.getScreen() instanceof PactAtlas a))return;
  try{
   if(stage==1&&a.jobMeta.size()==5&&a.skillInfo.size()>=5&&!Royal.free()){
    need(a.jobMeta.values().stream().allMatch(m->m.rank()==10&&!m.canUpgrade()),"real max-rank metadata");
    need(a.shownRows.stream().filter(r->r.cmd().startsWith("khue jobskill ")).count()==5,"real five skills");
    shot("world-overview");stage=2;
   }else if(stage==3){shot("world-detail");stage=4;}
  }catch(Throwable t){fail(t);}
 }
}
