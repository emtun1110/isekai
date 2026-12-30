package vn.isekai;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Real Forge screens, actual server profile packet, physical apostrophe key by driver. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class Tower0330MenuClientQA {
 static final Path STEP=Path.of("tower0330-menu-client.txt"),OUT=Path.of("tower0330-menu-shots");
 static String step="";
 static PactAtlas atlas;
 static int stage,ticks,auditStart,auditIndex,auditRefresh,chatSpam;
 static boolean rendered,ready;static int fx,fy,fw,fh,initialWidth,initialHeight;
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void fail(Throwable ex){ex.printStackTrace();try{Files.createDirectories(OUT);Files.writeString(OUT.resolve("FAILED.txt"),ex.toString());}catch(Exception ignored){}stage=99;}
 static void picture(String name)throws Exception{
  Files.createDirectories(OUT);var path=OUT.resolve(name+".png");
  try(var im=Screenshot.m_92279_(Minecraft.m_91087_().m_91385_())){im.m_85066_(path);}
  need(Files.size(path)>1024,"actual screenshot "+name);
 }
 static void mark(String name)throws Exception{Files.createDirectories(OUT);Files.writeString(OUT.resolve(name+".ok"),"PASS");}
 static void clickRow(PactAtlas a,String cmd){
  var entry=a.shownRows.stream().filter(row->row.cmd().equals(cmd)).findFirst().orElseThrow();
  int ix=a.shownRows.indexOf(entry);a.page=ix/a.capacity;int pos=ix%a.capacity;
  need(a.m_6375_(a.left+8+pos%a.cols*a.cw,a.top+a.gridTop()+2+pos/a.cols*PactAtlas.ROW_STEP,0),"actual screen cell "+cmd);
 }
 static void deskClick(PactAtlas a,int x,int y){
  var d=new Desk(a,null,0,0);
  need(a.m_6375_((a.screenW-540*d.z)/2+x*d.z,(a.screenH-300*d.z)/2+y*d.z,0),"actual desk click");
 }
 static void railClick(PactAtlas a,int index){
  need(a.rail>0,"shared navigation rail");
  for(int i=0;i<15&&(index<a.railOffset||index>=a.railOffset+PactAtlas.railCount(a.height));i++)
   a.m_6050_(a.left-12,a.top+35,index<a.railOffset?1:-1);
  int row=index-a.railOffset;
  int rowY=PactAtlas.railRowStart(a.height,row),rowH=PactAtlas.railRowHeight(a.height,row);
  need(PactAtlas.railRowAt(a.height,rowY+rowH/2)==row,"render and hit use same row");
  need(a.m_6375_(a.left-a.rail/2,a.top+rowY+rowH/2,0),"native rail click");
  need(a.tab==PactAtlas.shortcuts[index],"correct navigation destination");
 }
 static void railLayoutCheck(PactAtlas a){
  var font=Minecraft.m_91087_().f_91062_;int samples=0;
  for(int h=220;h<=600;h++)for(int index=0;index<PactAtlas.railCount(h);index++){
   int y=PactAtlas.railRowStart(h,index),end=PactAtlas.railRowStart(h,index+1),rowH=PactAtlas.railRowHeight(h,index);
   need(y>=23&&end<=h-5&&rowH>=16&&end-y-rowH>=4,"legible row and separated backgrounds");
   for(int pixel=y;pixel<end;pixel++)need(PactAtlas.railRowAt(h,pixel)==(pixel<y+rowH?index:-1),"gaps do not activate routes");
   need(PactAtlas.railRowAt(h,22)<0&&PactAtlas.railRowAt(h,h-5)<0,"header/footer not routes");
   for(int width=86;width<=235;width+=5){
    String full=PactIndex.tabs[PactAtlas.shortcuts[index]];
    var label=PactAtlas.railLabel(font,full,width-28);
    need(label.scale()>=.80f&&label.scale()<=1.16f&&font.m_92895_(label.text())*label.scale()<=width-28+.01f,"sidebar label fits at readable scale");
    need(label.text().equals(full)||label.text().endsWith("…"),"full or clearly shortened label");
    if(font.m_92895_(full)*.80f<=width-28+.01f)need(label.text().equals(full),"do not truncate readable title");
   }
   samples++;
  }
  System.out.println("SIDEBAR LAYOUT NATIVE PASS rows="+samples+" routes="+PactAtlas.shortcuts.length);
 }
 @SubscribeEvent public static void chat(net.minecraftforge.client.event.ClientChatReceivedEvent e){
  if(!Boolean.getBoolean("isekai.tower0330.client")||stage!=40)return;
  var msg=e.getMessage().getString();
  if(msg.contains("/khue")||msg.startsWith("✦"))chatSpam++;
 }
 static void guideClick(Guide32 g,int x,int y,int expected){
  float z=g.scale();double px=(g.f_96543_-Guide32.CW*z)/2+x*z,py=(g.f_96544_-Guide32.CH*z)/2+y*z;
  need(g.hit(px,py)==expected,"encyclopedia hit "+expected+" at "+x+","+y);
  need(g.m_6375_(px,py,0),"actual encyclopedia click");
 }
 static void guideTab(Guide32 g,int index){guideClick(g,10+65*index+28,Guide32.CATEGORY_Y+11,20+index);}
 static void guideRow(Guide32 g,String key){
  var r=g.shown.stream().filter(v->v.source().equals(key)).findFirst().orElseThrow();
  int i=g.shown.indexOf(r);g.page=i/g.count();int j=i%g.count();
  int x=g.mode==10?10+130*(j%4)+50:g.detailMode()?Guide32.DETAIL_X+50:10+260*(j%2)+50;
  int y=g.mode==10?Guide32.LIST_Y+101*(j/4)+45:Guide32.LIST_Y+(g.detailMode()?j:j/2)*Guide32.ROW_H+12;
  guideClick(g,x,y,j);
 }
 static void guideBack(Guide32 g){guideClick(g,514,17,32);}
 static void sameFrame(PactAtlas a){
  need(a.left-a.rail==fx&&a.top==fy&&a.width+a.rail+a.detail==fw&&a.height==fh,"same compact frame");
 }
 static void clickFooter(PactAtlas a,boolean yes){
  need(a.m_6375_(a.left+(yes?a.width*3/4:a.width/4),a.top+a.height-20,0),"actual footer click");
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("isekai.tower0330.client")||!Files.isRegularFile(STEP)||stage==99)return;
  var mc=Minecraft.m_91087_();if(mc.f_91074_==null||mc.f_91073_==null||HudLink.current==null)return;
  try{
   var next=Files.readString(STEP).strip();
   if(!ready&&mc.f_91080_==null){ready=true;System.out.println("TOWER0330 CLIENT READY");}
   if(!next.equals(step)){step=next;ticks=0;rendered=false;stage=0;if(atlas!=null&&(step.equals("small")||step.equals("tiny")))atlas.towerOffset=0;}
   if(++ticks>1500)throw new AssertionError("timeout "+step+" "+stage);
   if(step.equals("wide")){
    if(stage==0&&rendered){
     initialWidth=atlas.screenW;initialHeight=atlas.screenH;fx=atlas.left-atlas.rail;fy=atlas.top;fw=atlas.width+atlas.rail+atlas.detail;fh=atlas.height;railLayoutCheck(atlas);
     need(atlas.shownRows.stream().noneMatch(v->v.cmd().equals(PactMenuHub.ENTRY)),"no old Alt+V route");
     for(String action:new String[]{"nhanh","hai","ba","bon","nam","vao"})need(atlas.shownRows.stream().anyMatch(v->v.cmd().equals("@tower: "+action)),"dedicated tower action "+action);
     clickRow(atlas,"@tower: nhanh");need(atlas.choice!=null&&atlas.pending.equals("hoi nhanh"),"real solo command");clickFooter(atlas,false);
     clickRow(atlas,"@tower: hai");need(atlas.choice!=null&&atlas.pending.equals("hoi hai"),"real party command");clickFooter(atlas,true);
     need(mc.f_91080_==atlas&&atlas.choice==null,"queue stays unified Tower");stage=20;rendered=false;
    // The first queue packet can arrive before the real 350ms confirm debounce expires.
    }else if(stage==20&&rendered&&System.nanoTime()-atlas.lastSubmit>=350_000_000L){
     need(HudLink.current.group().waiting()>0,"server accepted queue");
     clickRow(atlas,"@tower: huy");clickFooter(atlas,true);
     need(atlas.choice==null&&atlas.pending.isEmpty(),"queue cancel confirmation sent");
     stage=21;rendered=false;
    }
    else if(stage==21&&rendered){need(HudLink.current.group().waiting()==0,"server cancelled queue");atlas.navigate(0);stage=10;rendered=false;}
    else if(stage==10&&rendered){sameFrame(atlas);railClick(atlas,1);need(atlas.tab==8&&mc.f_91080_==atlas,"character opens same atlas");stage=11;rendered=false;}
    else if(stage==11&&rendered){sameFrame(atlas);
     var mp=Royal.mpEnergy();var mana=Royal.characterEnergy();var font=mc.f_91062_;
     need(mp.known()&&mana.known()&&PactEnergyWire.named(PactWire.profile,"Mana").known(),"native client received two explicit resources");
     need(font.m_92895_("Mana")<=PactAurora.ENERGY_CELL&&font.m_92895_("MP nghề")<=PactAurora.ENERGY_CELL&&135+PactAurora.ENERGY_CELL<=182,"two distinct compact HUD labels fit");
     System.out.println("ENERGY HUD CLIENT PASS MP="+mp.display()+" Mana="+mana.display());
     atlas.back();need(atlas.tab==0,"character back returns home");
     auditStart=ticks;auditIndex=0;auditRefresh=0;chatSpam=0;railClick(atlas,0);stage=40;rendered=false;
    }else if(stage==40&&rendered&&ticks-auditStart>=12){
     sameFrame(atlas);need(chatSpam==0,"menu view must not emit command/help chat");
     if(atlas.tab==16){
      need(atlas.gearGroups()&&atlas.gearGroup==0,"equipped group is available");
      var savedProfile=PactWire.profile;
      int actualEquipped=0,actualEmpty=0;
      for(int slot=0;slot<6;slot++){
       var stack=mc.f_91074_.m_6844_(net.minecraft.world.entity.EquipmentSlot.values()[slot]);
       // Even the oldest possible stale profile must not describe a now-empty slot as equipped.
       var stale=new PactGearDetail.Detail(slot,"Old item",java.util.List.of("Old stat"));
       var text=PactAtlas.equipmentText(slot,stack,stale);
       if(stack.m_41619_()){
        need(text.title().equals(PactGearDetail.SLOTS[slot]+" • Trống")&&text.state().equals(PactGearDetail.SLOTS[slot]+" • Chưa trang bị")&&!text.hint().contains("chỉ số"),"empty slot tooltip, no stale detail "+slot);actualEmpty++;
       }else{
        need(text.title().equals(PactGearDetail.SLOTS[slot]+" • "+stack.m_41786_().getString())&&text.state().equals(PactGearDetail.SLOTS[slot]+" • Đang trang bị")&&text.hint().contains("chỉ số"),"real equipped item tooltip and detail "+slot);actualEquipped++;
       }
      }
      need(actualEquipped>0&&actualEmpty>0,"native fixture includes empty and equipped slots");
      if(auditRefresh==0)System.out.println("EQUIPMENT TOOLTIP NATIVE PASS equipped="+actualEquipped+" empty="+actualEmpty);
      try{
       PactWire.profile=new String[0];atlas.filter();
       need(atlas.shownRows.stream().mapToInt(PactAtlas::equipmentSlot).filter(i->i>=0).distinct().count()==6,"all six equipment slots shown before profile sync");
       for(int slot=0;slot<6;slot++){
        final int expectedSlot=slot;
        var equipped=atlas.shownRows.stream().filter(row->PactAtlas.equipmentSlot(row)==expectedSlot).findFirst().orElseThrow();
        clickRow(atlas,equipped.cmd());need(atlas.gearSlot==slot,"native equipment detail click without profile "+slot);atlas.closeGear();
       }
      }finally{PactWire.profile=savedProfile;atlas.filter();}
      need(atlas.shownRows.stream().mapToInt(PactAtlas::equipmentSlot).filter(i->i>=0).distinct().count()==6,"all six equipment slots retained after profile sync");
      for(int group=1;group<=2;group++){
       int x=atlas.left+6+(atlas.width-12)*(2*group+1)/6;
       need(atlas.m_6375_(x,atlas.top+48,0)&&atlas.gearGroup==group,"native equipment group click");
       int expected=group;need(atlas.shownRows.stream().allMatch(row->PactAtlas.gearSection(row)==expected),"equipment group isolation");
       if(group==1)need(!atlas.shownRows.isEmpty(),"equipment actions preserved");
      }
      need(atlas.m_6375_(atlas.left+8,atlas.top+48,0)&&atlas.gearGroup==0,"return to equipped group");
     }
     if(auditRefresh++<2){atlas.refresh();auditStart=ticks;rendered=false;}
     else if(++auditIndex<PactAtlas.shortcuts.length){railClick(atlas,auditIndex);auditRefresh=0;auditStart=ticks;rendered=false;}
     else{railClick(atlas,0);stage=41;rendered=false;}
    }else if(stage==41&&rendered){
     deskClick(atlas,164,271);need(mc.f_91080_ instanceof Studio32,"open editor via dashboard");
     stage=42;rendered=false;
    }else if(stage==42&&rendered&&mc.f_91080_ instanceof Studio32 editor){
     var before=Studio32.copy();
     float beforeZ=new Desk(atlas,null,0,0).z;
     var rect=editor.ui().bounds(0);
     int x=rect[0]+rect[2]/2,y=rect[1]+rect[3]/2;
     editor.m_6050_(x,y,1);
     boolean safe=before.equals(Royal.cfg);
     float z=new Desk(atlas,null,0,0).z;
     System.out.println("STUDIO REVIEW scrollSafe="+safe+" zoom="+z);
     System.out.println("STUDIO REVIEW viewport "+atlas.screenW+" x "+atlas.screenH);
     sameFrame(atlas);
     need(safe&&Math.abs(z-beforeZ)<.0001f&&z<=2f&&(atlas.screenW<640||atlas.screenH<360||z>=1.12f),"Unexpected resize from plain wheel or shrunken home");
     if(atlas.screenW>=1104&&atlas.screenH>=618)need(Math.abs(z-2f)<.0001f,"large Scale 1 dashboard occupies intended footprint");
     if(MenuFrame.compact(editor.ui().w,editor.ui().h)){
      var ui=editor.ui();
      for(int i=0;i<9;i++){
       var r=ui.bounds(i);
       need(r[1]+r[3]<=ui.h-24,"compact toolbar overlaps "+i);
       for(int j=0;j<i;j++){
        var q=ui.bounds(j);
        need(q[0]+q[2]<=r[0]||q[1]+q[3]<=r[1]||r[0]+r[2]<=q[0]||r[1]+r[3]<=q[1],"overlap "+i+" and "+j);
       }
      }
      var more=MenuFrame.quickCell(ui.w,ui.h,false,5);
      editor.m_6375_(more.x()+1,more.y()+1,0);need(editor.expanded,"more controls");
      editor.action(20);need(!editor.expanded,"collapse");
     }
     var bar=MenuFrame.toolbar(editor.ui().w,editor.ui().h,false);
     for(int k:new int[]{17,8,18,17,18,11,17,11}){
      var c=bar.cell(k);if(MenuFrame.compact(editor.ui().w,editor.ui().h))for(int j=0;j<8;j++)if(MenuFrame.quick[j]==k)c=MenuFrame.quickCell(editor.ui().w,editor.ui().h,false,j);if(k==11&&editor.preview)editor.m_6375_(9,editor.ui().h-14,0);else editor.m_6375_(c.x()+2,c.y()+2,0);
      if(k==17&&!editor.preview&&Royal.val("lock0",0)==0)need(Royal.val("s0",100)==105,"explicit resize");
      else need(Royal.val("s0",100)==100,"undo, lock and preview protect scale");
     }
     var tree=new PactTreeScreen(atlas);
     tree.geometry(640,360);tree.view.zoomAt(tree.centerX(),tree.centerY(),2);
     tree.view.pan(12,10);tree.offset=3;tree.modalOffset=4;
     var origin=tree.view.screen(0,0);tree.m_6050_(tree.centerX(),tree.centerY(),1);
     tree.geometry(320,240);tree.geometry(640,360);
     var now=tree.view.screen(0,0);
     need(Math.abs(tree.view.scale()/tree.view.fit()-2)<.001&&tree.offset==3&&tree.modalOffset==4&&Math.hypot(origin.x()-now.x(),origin.y()-now.y())<.001,"tree zoom and scroll on resize");
     System.out.println("STUDIO REVIEW zoom, lock, undo, tree resize PASS");
     editor.action(14);stage=43;rendered=false;
    }else if(stage==43&&rendered&&mc.f_91080_ instanceof Studio32 editor){
     editor.detail.action(2,0);stage=44;rendered=false;
    }else if(stage==44&&rendered&&mc.f_91080_ instanceof Studio32 editor){
     editor.detail.action(19,0);editor.action(12);
     need(mc.f_91080_==atlas,"restore previous screen");stage=45;rendered=false;
    }else if(stage==45&&rendered){deskClick(atlas,460,251);need(mc.f_91080_ instanceof Guide32,"real encyclopedia open");stage=12;rendered=false;}
    else if(stage==12&&rendered&&mc.f_91080_ instanceof Guide32 guide){
     need(guide.mode==10&&guide.shown.size()==8,"eight visual category cards");
     guideRow(guide,"category:5");need(guide.mode==3&&guide.shown.size()==160,"160 actual profession skills");
     String first=guide.shown.get(0).source();guideRow(guide,first);
     need(guide.mode==8&&guide.shown.size()==11&&guide.previewRow.source().equals(first),"10 ranks and actual skill preview");stage=13;rendered=false;
    }else if(stage==13&&rendered&&mc.f_91080_ instanceof Guide32 guide){
     guideBack(guide);need(guide.mode==3&&guide.shown.size()==160,"skill detail back preserved");
     guideTab(guide,2);guideRow(guide,"towerMob:0");
     need(guide.mode==8&&guide.previewRow.icon()!=null&&guide.previewRow.icon().m_41783_().m_128451_("CustomModelData")==731000,"actual tower mob mask");stage=30;rendered=false;
    }else if(stage==30&&rendered&&mc.f_91080_ instanceof Guide32 guide){
     guideBack(guide);guideTab(guide,3);guideRow(guide,"boss:105");
     need(guide.mode==8&&guide.previewRow.source().equals("boss:105")&&guide.shown.size()>=3,"actual boss forecast detail");stage=31;rendered=false;
    }else if(stage==31&&rendered&&mc.f_91080_ instanceof Guide32 guide){
     guideBack(guide);guideTab(guide,1);guideRow(guide,"gear:1");
     need(guide.mode==8&&guide.previewRow.icon()!=null&&PactGearIdentity.tower(guide.previewRow.icon())==5&&PactGearAffixes.family(guide.previewRow.icon())==1,"actual gear grade V model");stage=32;rendered=false;
    }else if(stage==32&&rendered&&mc.f_91080_ instanceof Guide32 guide){
     guideBack(guide);guideTab(guide,4);need(guide.shown.size()==32,"32 actual careers");
     guideTab(guide,6);need(guide.shown.size()==30,"30 weapon power profiles");
     guideBack(guide);need(mc.f_91080_==atlas,"encyclopedia returns atlas");
     atlas.pick(PactIndex.entry(0,PactMenuHub.ENTRY,"Mây Đào"));need(mc.f_91080_==atlas&&atlas.tab==41,"Mây Đào main page never opens old menu");stage=15;rendered=false;
    }else if(stage==15&&rendered){sameFrame(atlas);need(atlas.shownRows.stream().anyMatch(v->v.cmd().equals("@mayaDetails")),"advanced transactions retained");clickRow(atlas,"@20");need(atlas.tab==20&&mc.f_91080_==atlas,"Mây Đào to native Tower");stage=14;rendered=false;
    }else if(stage==14&&rendered){sameFrame(atlas);clickRow(atlas,PactTowerView.PREVIEW);need(atlas.towerPreview,"preview stays Atlas");stage=1;rendered=false;}
    else if(stage==1&&rendered){mark("wide");stage=2;}
   }else if(step.equals("small")||step.equals("tiny")){
    if(stage==0&&rendered){atlas.scrollTower(999);stage=1;rendered=false;}
    else if(stage==1&&rendered){mark(step);stage=2;}
   }else if(step.equals("cancel")){
    if(stage==0&&rendered){
     clickFooter(atlas,false);need(!atlas.towerPreview,"back from preview");clickRow(atlas,PactTowerView.RISK);
     need(atlas.choice!=null&&atlas.choice.cmd().equals(PactTowerView.RISK)&&atlas.pending.equals("hoi thu"),"explicit risk choice");
     rendered=false;stage=1;
    }else if(stage==1&&rendered){clickFooter(atlas,false);need(atlas.choice==null&&mc.f_91080_==atlas,"cancel remains menu");stage=2;rendered=false;}
    else if(stage==2&&rendered){mark("cancel");stage=3;}
   }else if(step.equals("solo")){
    var f=HudLink.current;
    if(stage==0&&mc.f_91080_==null&&!f.floor().isBlank()){PactAtlas.open(mc,20);stage=1;rendered=false;}
    else if(stage==1&&rendered){clickRow(atlas,"@tower: ve");clickFooter(atlas,true);need(mc.f_91080_==null,"actual exit closes");stage=2;rendered=false;}
    else if(stage==2&&f.floor().isBlank()&&mc.f_91080_==null){PactAtlas.open(mc,20);stage=3;rendered=false;}
    else if(stage==3&&rendered){clickRow(atlas,"@tower: nhanh");need(atlas.pending.equals("hoi nhanh"),"normal solo explicit");clickFooter(atlas,true);need(mc.f_91080_==null,"normal solo confirmation closes");stage=4;rendered=false;}
    else if(stage==4&&!f.floor().isBlank()){need(f.floor().equals("505"),"normal solo same uncompleted floor");picture("normal-solo-active");mark("solo");stage=5;}
   }else if(step.equals("enter")){
    if(stage==0&&rendered){clickRow(atlas,PactTowerView.RISK);need(atlas.choice!=null,"risk choice");stage=1;rendered=false;}
    else if(stage==1&&rendered){
     need(CelestialFxSettings.write(CelestialFxSettings.get().preset(3)),"disable cosmetic settings in disposable client");
     clickFooter(atlas,true);need(mc.f_91080_==null,"confirmed native enter closes menu");stage=2;rendered=false;
    }
   }
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void rendered(ScreenEvent.Render.Post e){
  if(!Boolean.getBoolean("isekai.tower0330.client")||stage==99||rendered||!Files.isRegularFile(STEP))return;
  try{
   if(step.equals("wide")){
    if(stage==20&&e.getScreen()==atlas&&HudLink.current.group().waiting()>0&&atlas.shownRows.stream().anyMatch(v->v.cmd().equals("@tower: huy"))){picture("tower-queue-live");rendered=true;return;}
    if(stage==21&&e.getScreen()==atlas&&HudLink.current.group().waiting()==0){picture("tower-queue-cancelled");rendered=true;return;}
    if(stage==40&&e.getScreen()==atlas){sameFrame(atlas);if(auditRefresh==0)picture("shared-page-"+atlas.tab);rendered=true;return;}
    if(stage>=42&&stage<=44&&e.getScreen() instanceof Studio32){picture("studio-"+stage);rendered=true;return;}
    if((stage==41||stage==45)&&e.getScreen()==atlas){need(Desk.home(atlas),"back to dashboard");rendered=true;return;}
    if((stage==10||stage==11)&&e.getScreen()==atlas){need(Desk.home(atlas),"new dashboard layout");
     if(stage==11){var s=Desk.stats();need(s.row("HP 1/1").equals(s.hp())&&s.row("MP 1/1").equals(s.mp())&&s.row("Mana 1/1").equals(s.manaLabel())&&s.row("XP 0").equals(s.xp()),"character detail uses live snapshot");
      need(s.row("Hạng SSS").equals("Hạng SSS")&&s.row("SP 6").equals("SP 6"),"other profile values untouched");
      need(s.xp().equals("XP "+(int)com.rpgleveling.client.ClientLevelData.xp+" / "+(int)com.rpgleveling.client.ClientLevelData.xpNeeded),"RPG XP from live client");
      var separate=new Desk.Status("HP 19/20","XP 123 / 400",new PactEnergyWire.Pair(125,180),new PactEnergyWire.Pair(41,100));
      need(separate.row("Mana 0/1").equals("Mana 125/180")&&separate.row("MP 0/1").equals("MP nghề 41/100"),"resources never conflated");
      var stale=new Desk.Status("HP 19/20","XP 123 / 400",PactEnergyWire.UNKNOWN,PactEnergyWire.UNKNOWN);need(stale.row("MP 1/1").equals("MP nghề —")&&stale.row("Mana 1/1").equals("Mana —"),"stale resources not represented as current");
      System.out.println("DASHBOARD LIVE STATS PASS "+s.hp()+" "+s.manaLabel()+" "+s.mp()+" "+s.xp());}
     picture(stage==10?"unified-home":"unified-character");rendered=true;return;}
    if((stage==12||stage==13||stage==30||stage==31||stage==32)&&e.getScreen() instanceof Guide32){
     picture(switch(stage){case 12->"encyclopedia-home";case 13->"encyclopedia-skill-detail";case 30->"encyclopedia-mob-detail";case 31->"encyclopedia-boss-detail";default->"encyclopedia-gear-detail";});rendered=true;return;
    }
    if(stage==15&&e.getScreen()==atlas&&atlas.tab==41){picture("unified-may-dao");rendered=true;return;}
    if(stage==14&&e.getScreen()==atlas&&atlas.tab==20){picture("tower-unified");rendered=true;return;}
   }
   if(step.equals("solo")&&(stage==1||stage==3)&&e.getScreen() instanceof PactAtlas a&&a.tab==20){
    String expected=stage==1?"@tower: ve":"@tower: nhanh";
    if(a.shownRows.stream().anyMatch(v->v.cmd().equals(expected))){atlas=a;picture(stage==1?"tower-exit":"tower-normal-solo");rendered=true;}return;
   }
   if(!(e.getScreen() instanceof PactAtlas a)||a.tab!=20)return;
   var v=PactTowerView.profile(PactWire.profile);
   if(v==null||!v.floor().equals("505")||!v.riskAvailable())return;
   if(!v.schedule().contains("Boss")||!v.reward().contains("mảnh rèn"))throw new AssertionError("actual profile missing boss/reward");
   if(step.equals("wide")&&stage==0){atlas=a;picture("tower-landing");rendered=true;}
   else if(step.equals("wide")&&stage==1&&a.towerPreview){picture("tower-preview");rendered=true;}
   else if((step.equals("small")||step.equals("tiny"))&&a==atlas&&a.towerPreview&&stage<=1){
    int w=e.getGuiGraphics().m_280182_(),h=e.getGuiGraphics().m_280206_();
    int max=step.equals("small")?500:340;if(w>max||h>max)return;
    System.out.println("TOWER0330 VIEWPORT "+step+" "+w+"x"+h);picture(step+(stage==0?"-preview":"-schedule"));rendered=true;
   }else if(step.equals("cancel")&&stage<=2){
    if(a!=atlas||a.screenW!=initialWidth||a.screenH!=initialHeight)return;
    if(stage==1)picture("risk-confirmation");else if(stage==2)picture("risk-cancelled");
    rendered=true;
   }else if(step.equals("enter")&&stage<=1){rendered=true;}
  }catch(Throwable ex){fail(ex);}
 }
 @SubscribeEvent public static void hud(RenderGuiEvent.Post e){
  if(!step.equals("enter")||stage!=2||!Boolean.getBoolean("isekai.tower0330.client"))return;
  try{
   var f=HudLink.current;var rows=PactWire.lines;
   if(f==null||f.floor().isBlank()||f.phase()==0||rows.length<16||rows[14].isBlank())return;
   need(f.floor().equals("505"),"actual entered wrong tower "+f.floor());
   need(!rows[14].isBlank()&&rows[14].contains("Đợt")&&rows[14].contains("Thanh trừng"),"actual first-wave objective HUD remains while cosmetics off");
   need("isekai:tower".equals(((net.minecraft.world.level.Level)(Object)Minecraft.m_91087_().f_91073_).m_46472_().m_135782_().toString()),"actual tower environment not menu or overworld");
   picture("risk-active-hud");mark("enter");stage=3;
  }catch(Throwable ex){fail(ex);}
 }
}
