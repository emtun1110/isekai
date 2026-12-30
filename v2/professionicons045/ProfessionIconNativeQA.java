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

/** Test-only actual Forge renderer: 32 actual skill-menu fixtures, every icon,
 * both canonical-name/ID rendering and actual HUD badge entrypoint. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class ProfessionIconNativeQA {
 static final Path OUT=Path.of("profession-icon-evidence");
 static int stage,ticks,kit,menuCount;
 static boolean active(){return Boolean.getBoolean("isekai.professionicons045.qa");}
 static void need(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void shot(String n)throws Exception{
  Files.createDirectories(OUT);
  try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(OUT.resolve(n+".png"));}
  need(Files.size(OUT.resolve(n+".png"))>1024,"actual render "+n);
 }
 static void fail(Throwable t){t.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),t.toString());}catch(Exception ignored){}stage=99;}
 static PactJobSkills.Kit kit(int k){return k<6?PactJobSkills.kit(k+1,-1):k<24?PactJobSkills.kit((k-6)/3+1,k-6):PactJobSkills.journey(k-23);}
 static String role(int k){return k==26?"Ảnh Bộ":kit(k).name();}
 static void profile(int k){
  PactWire.profile=new String[]{"Hạng S • "+role(k)+" Lv150 • HP 20/20 • MP 100/100 • XP 0 • SP 5","","","","","","",""};
  PactWire.updated=System.nanoTime();
 }
 static void fixture(PactAtlas a,int k){
  profile(k);a.live.clear();a.jobMeta.clear();a.skillInfo.clear();a.query="";
  int[] ranks={1,2,3,4,10};
  for(int i=0;i<5;i++){
   var s=PactCareerFxPlan.skill(k,i);int r=ranks[i],id=i+1;
   String action=i==4?"MAX":"Nâng · "+s.cost(r)+" SP";
   a.live.add(PactIndex.entry(1,"khue jobskill "+id,s.name()+" • Bậc "+r+"/10"));
   a.jobMeta.put(id,new PactAtlas.JobMeta(k,r,action));
   a.skillInfo.put(id,new PactSkillInfo.Detail(s.name(),List.of(role(k)+" • Bậc "+r+"/10",s.effect().label,
         "Mana: "+s.stats(r).mana(),"Hồi chiêu gốc: "+s.stats(r).cooldown()+" giây")));
  }
  a.page=0;a.filter();
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(!active()||e.phase!=TickEvent.Phase.END||stage==99)return;
  var mc=Minecraft.m_91087_();
  try{
   if(stage==0&&mc.f_91080_ instanceof TitleScreen&&++ticks>50){PactAtlas.open(mc,1);fixture((PactAtlas)mc.f_91080_,0);stage=1;}
   else if(mc.f_91080_ instanceof PactAtlas a){
    if(stage==2){if(++kit<32){fixture(a,kit);stage=1;}else{stage=3;profile(26);}}
   }
  }catch(Throwable t){fail(t);}
 }
 @SubscribeEvent public static void before(ScreenEvent.Render.Pre e){
  if(active()&&stage>0&&stage<99&&e.getScreen() instanceof PactAtlas)profile(Math.min(31,kit));
 }
 static void sheet(Royal u,int first){
  int w=u.g.m_280182_(),h=u.g.m_280206_();
  need(w>=640&&h>=400,"atlas resolution");
  u.box(0,0,w,h,0xff0b192e);u.t("ISEKAI • 160 BIỂU TƯỢNG NGHỀ • "+(first+1)+"–"+(first+16),10,9,Royal.W,w-20);
  int left=120,col=(w-left-8)/5,row=(h-30)/16;
  for(int k=first;k<first+16;k++){
   int y=26+(k-first)*row;
   u.box(6,y,w-12,row-1,(k%2==0)?0xff172c44:0xff11243a);
   u.t(role(k),10,y+7,Royal.W,left-14);
   for(int s=0;s<5;s++){
    var skill=PactCareerFxPlan.skill(k,s);int x=left+s*col;
    need(SkillGlyphRaster.resolve(role(k),skill.name())==k*5+s,"exact canonical renderer route");
    u.push(x+2,y+3,1.5f);
    if((k+s)%2==0)SkillGlyph.draw(u,k,s,0,0,Badge.colors[s]);
    else SkillGlyph.draw(u,skill.name()+" • Bậc 3/10",s,0,0,Badge.colors[s]);
    u.pop();u.t(skill.name(),x+22,y+7,Royal.W,col-25);
   }
  }
 }
 static void badgeSheet(Royal u){
  int w=u.g.m_280182_(),h=u.g.m_280206_();
  u.box(0,0,w,h,0xff0b192e);
  u.t("HUD NGHỀ • CÙNG BIỂU TƯỢNG TRÊN BẢNG KỸ NĂNG",12,12,Royal.W,w-24);
  int[] kits={0,9,13,26,29,31};
  for(int n=0;n<kits.length;n++){
   int k=kits[n];profile(k);
   var wire=new String[16];Arrays.fill(wire,"");wire[1]="100/100";
   for(int i=0;i<5;i++){wire[3+2*i]=PactCareerFxPlan.skill(k,i).name();wire[4+2*i]="0";}
   PactWire.lines=wire;PactWire.received=System.nanoTime();
   int y=28+n*55;u.t(role(k),12,y+15,Royal.W,104);
   u.push(120,y,2f);
   for(int i=0;i<5;i++)Badge.render(u,i*35,i,i,20,i==2?5:100,i==3?4:0,i==1?8:0,12,0xff0b192e);
   u.pop();
  }
 }
 static void weaponSheet(Royal u){
  int w=u.g.m_280182_(),h=u.g.m_280206_();
  u.box(0,0,w,h,0xff0b192e);u.t("G • BIỂU TƯỢNG VŨ KHÍ ĐANG HỖ TRỢ",10,9,Royal.W,w-20);
  int count=0,col=(w-16)/3,row=39;
  for(int f=1;f<64;f++){
   var family=PactGearCatalog.family(f);
   if(family==null||family.active()==null)continue;
   int x=8+(count%3)*col,y=28+(count/3)*row;
   u.box(x,y,col-3,row-3,0xff172c44);
   u.push(x+6,y+6,2f);SkillGlyph.weapon(u,f,0,0,Royal.M);u.pop();
   u.t(family.name(),x+36,y+7,Royal.W,col-43);
   u.t(family.active().name(),x+36,y+19,Royal.M,col-43);count++;
  }
  need(count==17||count==30,"actual active weapon icon coverage "+count);
 }
 static void cleanLayer(ScreenEvent.Render.Post e,int mode)throws Exception{
  // Native text in the menu is depth tested. Flush it, then render the
  // diagnostic sheet in a foreground layer, so no residual labels bleed through.
  var g=e.getGuiGraphics();g.m_280262_();var pose=g.m_280168_();pose.m_85836_();
  try{
   pose.m_252880_(0,0,300);var u=new Royal(g);
   if(mode<=4)sheet(u,mode==3?0:16);else if(mode==5)badgeSheet(u);else weaponSheet(u);
   g.m_280262_();shot(mode==3?"atlas-00-15":mode==4?"atlas-16-31":mode==5?"hud-badges":"weapon-g-icons");
  }finally{pose.m_85849_();}
 }
 @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
  if(!active()||stage==99||!(e.getScreen() instanceof PactAtlas a))return;
  try{
   if(stage==1){
    int mask=0;
    for(var row:a.shownRows){int id=PactAtlas.skillId(row);if(id>0&&id<=5){
      var meta=a.jobMeta.get(id);need(meta!=null&&meta.kit()==kit,"real menu canonical metadata");
      need(SkillGlyphRaster.resolve(role(kit),row.label())==kit*5+id-1,"real menu label and HUD agree");mask|=1<<(id-1);
    }}
    need(mask==31,"all five real skill cards "+kit+" mask="+mask);
    shot(String.format(Locale.ROOT,"menu-%02d",kit));menuCount++;stage=2;
   }else if(stage>=3&&stage<=6){
    cleanLayer(e,stage);stage++;
   }else if(stage==7){
    need(menuCount==32,"all 32 actual skill pages");
    Files.writeString(OUT.resolve("PASS.txt"),"PROFESSION ICON NATIVE PASS menus="+menuCount+" icons="+(menuCount*5)+" atlas=2 HUD=6 G=active");
    stage=99;
   }
  }catch(Throwable t){fail(t);}
 }
}
