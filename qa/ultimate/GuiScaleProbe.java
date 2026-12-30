package vn.isekai;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Uses the actual release screen and click route with deterministic fixture data. No live player touched. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class GuiScaleProbe{
 static final Path OUT=Path.of("skill-native-evidence");
 static int stage,ticks,frames;
 static long last,gc;
 static final long[] samples=new long[360];
 static long gcMs(){return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionTime())).sum();}
 static boolean benchmark()throws Exception{
  if(++frames<90)return false;
  if(frames==90){gc=gcMs();last=System.nanoTime();return false;}
  long now=System.nanoTime();samples[frames-91]=now-last;last=now;
  if(frames<450)return false;
  java.util.Arrays.sort(samples);
  double sum=0,slow=0;for(int i=0;i<360;i++){sum+=samples[i];if(i>=356)slow+=samples[i];}
  Files.createDirectories(OUT);
  var r=Runtime.getRuntime();
  Files.writeString(OUT.resolve("metrics.txt"),"FPS="+360e9/sum+" low1="+4e9/slow+" p95ms="+samples[341]/1e6+" p99ms="+samples[356]/1e6+" gcMs="+(gcMs()-gc)+" heapMiB="+(r.totalMemory()-r.freeMemory())/1048576);
  return true;
 }
 static boolean active(){return Boolean.getBoolean("isekai.ultimate.gui.qa");}
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void shot(String n)throws Exception{Files.createDirectories(OUT);try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(OUT.resolve(n+".png"));}}
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}stage=99;}
 static final String[] PROFILE={"Hạng F • Kiếm sĩ Lv10 • HP 20/20 • MP 100/100 • XP 0 • SP 5","","","","","","",""};
 static void showFixtureProfile(){PactWire.profile=PROFILE;PactWire.updated=System.nanoTime();}
 static void fixture(PactAtlas a){
  showFixtureProfile();
  a.live.clear();a.jobMeta.clear();a.skillInfo.clear();a.query="";
  int[] ranks={1,0,0,0,0};
  for(int i=0;i<5;i++){
   var s=PactCareerFxPlan.skill(24,i);int r=ranks[i];String action=i==0?"Nâng · 5 SP":"Cần Lv"+s.level(r);
   int id=i+1;
   a.live.add(PactIndex.entry(1,"khue jobskill "+id,s.name()+" • Bậc "+r+"/10"));
   a.jobMeta.put(id,new PactAtlas.JobMeta(24,r,action));
   var q=new PactSkillQuote.Offer(100+id,new PactSkillQuote.Snapshot(24,0,id,r,10,10,s.level(r),s.cost(r),5));
   a.skillInfo.put(id,new PactSkillInfo.Detail(s.name(),List.of("Kiếm sĩ Hội • Chủ động • Bậc "+r+"/10",s.effect().label,
     "Mana: "+s.stats(Math.max(1,r)).mana(),"Hồi chiêu gốc: "+s.stats(Math.max(1,r)).cooldown()+" giây",
     "Bậc "+(r+1)+": Cấp "+s.level(r)+" • "+s.cost(r)+" SP (còn 5)",q.wire())));
  }
  for(int i=1;i<4;i++)a.live.add(PactIndex.entry(1,"khue bo "+i,"Bộ chiêu "+i));
  a.live.add(PactIndex.entry(1,"khue evo 24 0","Tiến hóa • Kiếm sĩ Hội"));
  a.page=0;a.filter();
 }
 static void clickSkill(PactAtlas a,int n){
  int i=2+n;int x,y;a.page=0;
  if(a.deck()){int[] q=a.deckBox(i);x=q[0]+q[2]/2;y=q[1]+q[3]-5;}
  else{a.page=PactAtlas.pageFor(i,a.firstCount,a.capacity);int pos=i-a.startIndex();x=a.left+6+(pos%a.cols)*a.cw+20;y=a.top+a.gridTop()+(pos/a.cols)*PactAtlas.ROW_STEP+8;}
  need(a.hit(x,y)==i,"hit skill "+n);
  a.m_6375_(x,y,0);need(a.jobChoice()&&PactAtlas.skillId(a.choice)==n+1,"click detail "+n);
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(!active()||e.phase!=TickEvent.Phase.END||stage==99)return;
  var mc=Minecraft.m_91087_();
  try{
   if(stage==0&&mc.f_91080_ instanceof TitleScreen&&++ticks>50){
    PactAtlas.open(mc,1);var a=(PactAtlas)mc.f_91080_;fixture(a);stage=1;
   }else if(mc.f_91080_ instanceof PactAtlas a){
    showFixtureProfile();
    if(stage==2){clickSkill(a,0);
     if(!Boolean.getBoolean("isekai.baseline")){     var selected=a.choice;
     a.m_6375_(a.left+8+(a.width-16)/3-1,a.top+a.height-20,0);
     need(a.choice==selected,"unpainted gutter changed screen");
     PactWire.lines=new String[16];PactWire.received=System.nanoTime()-8000000000L;
     need(Royal.wire().length==0&&PactWire.lines.length==16,"expired frame offered as live");
     PactWire.lines=new String[0];PactWire.received=0;
     int seq=PactWire.next();PactWire.book=null;
     PactWire.receive((seq-1)+":1\nold");
     need(PactWire.book==null,"late book accepted");
     PactWire.receive(seq+":1\ncurrent");
     need("1\ncurrent".equals(PactWire.book),"fresh reply lost");PactWire.book=null;
     long stamp=PactWire.updated;PactWire.receive("!broken");
     need(stamp==PactWire.updated,"bad profile extended lifetime");PactAtlas.open(mc,1);
     need(mc.f_91080_==a&&a.choice==selected,"duplicate open lost detail");}
     need(a.jobMeta.get(1).canUpgrade()&&a.selectedSkillQuote!=null&&a.selectedSkillQuote.data().remaining()==0,"ready exact SP fixture");stage=3;}
    else if(stage==4){if(Boolean.getBoolean("isekai.baseline"))a.back();else{a.m_7933_(256,0,0);a.m_7933_(256,0,0);need(a.jobChoice(),"premature ESC close");a.m_7920_(256,0,0);
    need(a.tab==1&&mc.f_91080_==a,"held ESC escaped two levels");}need(!a.jobChoice(),"back");clickSkill(a,1);need(!a.jobMeta.get(2).canUpgrade(),"locked fixture");stage=5;}
    else if(stage==6){a.back();fixture(a);a.jobMeta.put(1,new PactAtlas.JobMeta(24,10,"MAX"));clickSkill(a,0);need(!a.jobMeta.get(1).canUpgrade(),"MAX");stage=7;}
    else if(stage==8){
     if(!Boolean.getBoolean("isekai.baseline")){
      a.back();int x=a.left-a.rail,y=a.top,w=a.width+a.rail+a.detail,h=a.height;
      for(int dest:new int[]{0,8,16,3,2,20,30,41,18}){
       a.navigate(dest);a.geometry(a.screenW,a.screenH);need(a.left-a.rail==x&&a.top==y&&a.width+a.rail+a.detail==w&&a.height==h,"unified geometry "+dest);
      }
      need(w<=a.screenW&&h<=a.screenH&&x>=0&&y>=0,"viewport bounds "+w+"x"+h);
     }
     var collection=new PactCollectionScreen(a);mc.m_91152_(collection);
     collection.waiting=123;
     var rows=new ArrayList<PactCollectionPage.Row>();
     for(int i=0;i<8;i++)rows.add(new PactCollectionPage.Row(i%3,"Model "+i,"Fixture • personal record"));
     PactCollectionScreen.receive(PactCollectionPage.page(122,0,0,0,rows).wire());
     need(collection.data==null,"stale collection page");
     PactCollectionScreen.receive(PactCollectionPage.page(123,0,0,0,rows).wire());
     need(collection.data!=null&&collection.data.rows().size()==8,"valid collection response");stage=9;}
   }
  }catch(Throwable t){fail(t);}
 }
 // PactWire clears profile when there is no connected player (title-screen QA).
 // Inject only the synthetic, canonical fixture immediately before the actual render.
 @SubscribeEvent public static void before(ScreenEvent.Render.Pre e){
  if(active()&&stage>0&&stage<99&&e.getScreen() instanceof PactAtlas)showFixtureProfile();
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  if(!active()||stage==99)return;
  try{
   if(stage==9&&e.getScreen() instanceof PactCollectionScreen c){
    for(var hit:c.hits)need(hit.x()>=0&&hit.y()>=0&&hit.x()+hit.w()<=c.f_96543_&&hit.y()+hit.h()<=c.f_96544_,"collection hit outside viewport");
    need(c.hits.size()==13,"all category, filter and footer buttons");
    for(int i=0;i<c.hits.size();i++)for(int j=i+1;j<c.hits.size();j++){
     var a=c.hits.get(i);var b=c.hits.get(j);
     need(!(a.x()<b.x()+b.w()&&b.x()<a.x()+a.w()&&a.y()<b.y()+b.h()&&b.y()<a.y()+a.h()),"overlapping collection hits");
    }
    for(int i=0;i<8;i++)c.m_6050_(0,0,-1);
    need(c.scroll==Math.max(0,8-c.visible()),"last page row reachable");
    c.scroll=0;shot("collection");
    double scale=Minecraft.m_91087_().m_91268_().m_85449_();
    int requested=Integer.parseInt(System.getProperty("isekai.ultimate.gui.size"));
    need(scale>=1&&(requested==0||scale<=requested),"actual GUI scale");
    Files.writeString(OUT.resolve("PASS.txt"),"REAL FORGE GUI requested="+requested+" effective="+scale+" viewport="+c.f_96543_+"x"+c.f_96544_+" scales: skill quote/locked/MAX, tab geometry, collection stale/hitbox PASS");stage=99;return;
   }
   if(!(e.getScreen() instanceof PactAtlas a))return;
   if(stage==1){if(!benchmark())return;need(a.shownRows.size()>=10,"five skills and loadouts");shot("overview");need(!Royal.free(),"fixture profession must not be cleared");need(a.capacity>0&&a.firstCount>0,"actual menu capacity");stage=2;}
   else if(stage==3){shot("ready-detail");stage=4;}
   else if(stage==5){shot("locked-detail");stage=6;}
   else if(stage==7){shot("max-detail");stage=8;}
  }catch(Throwable t){fail(t);}
 }
}
