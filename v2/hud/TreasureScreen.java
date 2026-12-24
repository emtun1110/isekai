package vn.isekai;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.mojang.math.Axis;

/** Right-click -> explicit confirm -> mandatory reveal -> explicit claim.
 * The reveal is presentation only; real items come from the server reply. */
final class TreasureScreen extends Screen {
 final UUID id;int phase,grade,sealedGrade=-1;
 String title,detail,notice="";
 List<ItemStack> items;
 long revealAt,expires;boolean waiting;int soundMask;
 Button action;int x,y,w,h;TreasureLayout layout;
 TreasureScreen(TreasureNet.Reply r){super(Component.m_237113_("Rương Báu Dị Giới"));id=r.id();apply(r);}
 static void receive(TreasureNet.Reply r){
  var mc=Minecraft.m_91087_();
  if(mc.f_91080_ instanceof TreasureScreen s&&s.id.equals(r.id())){
   if(r.phase()==TreasureNet.CLAIMED){mc.m_91152_(null);return;}
   if(r.phase()==TreasureNet.ERROR){s.notice=r.detail();s.waiting=false;return;}
   s.apply(r);return;
  }
  if(r.phase()==TreasureNet.PREVIEW||r.phase()==TreasureNet.REVEAL)mc.m_91152_(new TreasureScreen(r));
 }
 void apply(TreasureNet.Reply r){
  if(r.phase()==TreasureNet.PREVIEW)sealedGrade=r.grade();
  else if(sealedGrade<0){
   var held=heldChest();var tag=held.m_41783_();
   // A resumed reveal retains the original chest type; if missing, show a
   // neutral mystery seal rather than guessing or leaking the reward rarity.
   sealedGrade=tag==null?0:Math.max(0,Math.min(12,tag.m_128451_("ikTreasureGrade")));
  }
  boolean newReveal=phase!=TreasureNet.REVEAL||revealAt==0;
  phase=r.phase();grade=r.grade();title=r.title();detail=r.detail();items=r.items();
  waiting=false;notice="";
  if(phase==TreasureNet.REVEAL){if(newReveal){revealAt=System.nanoTime();soundMask=0;}}
  else{revealAt=0;soundMask=0;}
 }
 boolean revealed(){return phase==TreasureNet.REVEAL&&System.nanoTime()-revealAt>=TreasureNet.REVEAL_NANOS;}
 int displayGrade(){return TreasureLayout.visibleGrade(sealedGrade,grade,revealed());}
 boolean canAct(){return !waiting&&(phase==TreasureNet.PREVIEW||revealed()&&items.size()==1);}
 @Override protected void m_7856_(){
  layout=TreasureLayout.make(f_96543_,f_96544_);x=layout.x();y=layout.y();w=layout.w();h=layout.h();
  var b=layout.button();action=new GoldButton(b.x(),b.y(),b.w(),b.h(),Component.m_237113_(phase==TreasureNet.PREVIEW?"Xác nhận mở":"Nhận"),ignored->request());
  m_142416_(action);
 }
 void request(){
  if(!canAct()||PactWire.channel==null||Minecraft.m_91087_().m_91403_()==null)return;
  waiting=true;expires=System.nanoTime()+7_000_000_000L;notice="Đang xử lý…";
  PactWire.channel.sendToServer(new TreasureNet.Request(id,phase==TreasureNet.PREVIEW?0:1));
 }
 void tickSound(){
  if(phase!=TreasureNet.REVEAL||revealAt==0)return;
  double t=(System.nanoTime()-revealAt)/(double)TreasureNet.REVEAL_NANOS;
  int stage=t>=1.08?4:t>=1?3:t>=.70?2:t>=.43?1:t>=0?0:-1;
  if(stage<0||(soundMask&(1<<stage))!=0)return;
  // Drop any missed cues on slow frames rather than playing a pile at once.
  soundMask|=(1<<(stage+1))-1;
  if(!CelestialFxSettings.enable(CelestialFxPreferences.Layer.AUDIO))return;
  var mc=Minecraft.m_91087_();var player=mc.f_91074_;var world=mc.f_91073_;
  if(player==null||world==null)return;
  var cue=TreasureLayout.soundCue(stage,sealedGrade,grade);
  var event=net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("minecraft",cue.id()));
  if(event!=null)world.m_7785_(player.m_20185_(),player.m_20186_(),player.m_20189_(),event,net.minecraft.sounds.SoundSource.PLAYERS,cue.volume(),cue.pitch(),false);
 }
 @Override public void m_86600_(){
  tickSound();
  if(waiting&&System.nanoTime()>expires){waiting=false;notice="Chưa nhận phản hồi. Thử lại.";}
  if(action!=null){
   action.m_93666_(Component.m_237113_(phase==TreasureNet.PREVIEW?"Xác nhận mở":"Nhận"));
   action.f_93623_=canAct();
   action.f_93624_=phase==TreasureNet.PREVIEW||revealed();
  }
 }
 @Override public boolean m_6913_(){return phase==TreasureNet.PREVIEW&&!waiting;}
 @Override public void m_7379_(){if(m_6913_())Minecraft.m_91087_().m_91152_(null);}
 @Override public boolean m_7043_(){return false;}
 static int color(int grade){return grade>=1&&grade<=12?0xff000000|PactGearCatalog.palette(grade).name():0xffb38dfb;}
 static int alpha(int color,int opacity){return (Math.max(0,Math.min(255,opacity))<<24)|(color&0xffffff);}
 void center(PactOverlay p,String s,int cx,int yy,int width,int c){int tw=Math.min(width,p.font.m_92895_(s));p.label(s,cx-tw/2,yy,width,c);}
 final class GoldButton extends Button{
  GoldButton(int x,int y,int w,int h,Component title,OnPress press){super(x,y,w,h,title,press,f_252438_);}
  @Override protected void m_87963_(GuiGraphics g,int mx,int my,float delta){
   var p=new PactOverlay(g,f_96547_);int xx=m_252754_(),yy=m_252907_(),ww=m_5711_(),hh=m_93694_(),cc=color(displayGrade());
   boolean hot=f_93622_||m_198029_();
   p.rect(xx-1,yy+2,ww+2,hh,0xd0000000);p.rect(xx,yy,ww,hh,f_93623_?cc:0xff435065);
   p.rect(xx+1,yy+1,ww-2,hh-2,f_93623_?(hot?0xff59452f:0xff302a28):0xff202737);
   p.rect(xx+3,yy+2,ww-6,1,alpha(cc,hot?230:100));p.rect(xx+3,yy+hh-3,ww-6,1,alpha(cc,90));
   center(p,m_6035_().getString(),xx+ww/2,yy+(hh-8)/2,ww-8,f_93623_?0xffffebc4:0xff8f9bb0);
  }
 }
 void frame(PactOverlay p,int cc){
  p.rect(0,0,f_96543_,f_96544_,0xe9000613);
  p.rect(x-3,y-3,w+6,h+6,0x805f421e);p.rect(x-1,y-1,w+2,h+2,alpha(cc,235));p.rect(x,y,w,h,0xff090f20);
  for(int i=0;i<12;i++){
   int yy=y+2+i*(h-4)/12,hh=Math.max(1,(h-4)/12+1);
   int v=8+(int)(10*Math.sin((i+1)*Math.PI/13));p.rect(x+2,yy,w-4,Math.min(hh,y+h-2-yy),0xff000000|((v+3)<<16)|((v+10)<<8)|(v+29));
  }
  p.rect(x+5,y+31,w-10,1,alpha(cc,80));p.rect(x+5,y+h-33,w-10,1,alpha(cc,80));
  for(int k=0;k<4;k++){
   int dx=k%2==0?x+4:x+w-25,dy=k<2?y+4:y+h-5;
   p.rect(dx,dy,21,1,cc);p.rect(k%2==0?dx:dx+20,k<2?dy:dy-12,1,13,cc);
   diamond(p,k%2==0?dx+2:dx+18,k<2?dy+2:dy-2,2,cc);
  }
  for(int i=0;i<18;i++){int xx=x+12+Math.floorMod(i*47,w-24),yy=y+38+Math.floorMod(i*31,Math.max(1,h-80));p.rect(xx,yy,1,1,alpha(cc,35+i%4*10));}
 }
 static void diamond(PactOverlay p,int cx,int cy,int r,int c){for(int dy=-r;dy<=r;dy++){int half=r-Math.abs(dy);p.rect(cx-half,cy+dy,half*2+1,1,c);}}
 void halo(PactOverlay p,int cx,int cy,int radius,int cc,double spin,boolean rich){
  int dots=rich?64:24;
  for(int i=0;i<dots;i++){
   double a=i*Math.PI*2/dots+spin;
   int xx=cx+(int)(Math.cos(a)*radius),yy=cy+(int)(Math.sin(a)*radius*.62);
   p.rect(xx,yy,i%8==0?2:1,i%8==0?2:1,alpha(cc,i%8==0?200:85));
   if(rich&&i%8==0)diamond(p,xx,yy,2,alpha(cc,170));
  }
  p.rect(cx-radius/2,cy+radius/2, radius,1,alpha(cc,120));
 }
 ItemStack heldChest(){
  var player=Minecraft.m_91087_().f_91074_;
  if(player==null)return ItemStack.f_41583_;
  for(var item:java.util.List.of(player.m_21205_(),player.m_21206_()))if(id.equals(TreasureToken.id(item,player.m_20148_())))return item;
  return ItemStack.f_41583_;
 }
 // Display-only fallback preserves the actual 3D hollow chest on reconnect/hand swap.
 // Never sends, grants or changes a physical token.
 ItemStack visualChest(){
  var held=heldChest();if(!held.m_41619_())return held.m_41777_();
  var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(TreasureToken.KEY);
  if(!(item instanceof TreasureToken))return ItemStack.f_41583_;
  var visible=new ItemStack(item);
  visible.m_41784_().m_128405_("CustomModelData",displayGrade()+1);
  return visible;
 }
 String tierName(){int g=displayGrade();return g>=1&&g<=12?TreasureConfig.ROMAN.get(g-1)+" • "+PactGearCatalog.rarity(g):"RƯƠNG BÍ ẨN";}
 void item(PactOverlay p,ItemStack item,int cx,int cy,int size,float radians){
  if(item.m_41619_())return;
  var pose=p.g.m_280168_();pose.m_85836_();
  try{pose.m_85837_(cx,cy,0);pose.m_85841_(size/16f,size/16f,1);
   if(radians!=0){
    // Vanilla renderItem adds +150 local Z. Pivot at that plane so Y
    // rotation doesn't translate the preview outside its card.
    pose.m_85837_(0,0,TreasureLayout.GUI_ITEM_Z);
    pose.m_252781_(Axis.f_252436_.m_252961_(radians));
    pose.m_85837_(0,0,-TreasureLayout.GUI_ITEM_Z);
   }
   p.g.m_280480_(item,-8,-8);
  }finally{pose.m_85849_();}
 }
 void stars(PactOverlay p,int cx,int cy,int cc,double progress,boolean rich){
  int count=rich?36:9;double time=(System.nanoTime()-revealAt)*1e-9;
  for(int i=0;i<count;i++){
   double a=i*2*Math.PI/count+time*.65;
   int radius=(int)(16+Math.min(w,h)*.27*progress+(i%3)*4);
   int xx=cx+(int)(Math.cos(a)*radius),yy=cy+(int)(Math.sin(a)*radius*.62);
   if(xx>x+5&&xx<x+w-5&&yy>y+24&&yy<y+h-38)p.rect(xx,yy,i%5==0?3:1,i%5==0?3:1,alpha(cc,70+(int)(160*progress)));
  }
 }
 void chest(PactOverlay p,int cx,int cy,int cc,double t){
  // Pixel-art in-world-inspired chest silhouette with hinged lid and metallic accents.
  int width=Math.min(72,w/3),height=width*2/3,left=cx-width/2,top=cy-height/2;
  p.rect(left-2,top+height/3,width+4,height*2/3+4,0xff090d1c);
  p.rect(left,top+height/3,width,height*2/3,0xff2a2441);
  p.rect(left+3,top+height/3+3,width-6,height*2/3-6,alpha(cc,88));
  p.rect(left,top+height/3,width,2,cc);p.rect(left,top+height-3,width,3,cc);
  int lidTop=top-(int)(t*height*.48),lidHeight=Math.max(5,height/3-(int)(t*height*.16));
  p.rect(left-2,lidTop,width+4,lidHeight,alpha(cc,200));
  p.rect(left+2,lidTop+2,width-4,Math.max(1,lidHeight-4),0xff2b314a);
  p.rect(cx-6,top+height/3-1,12,9,cc);p.rect(cx-2,top+height/3+2,4,3,0xff171323);
 }
 static double dustRand(int i,int salt){
  int n=i*0x45d9f3b+salt*0x119de1f3;n=(n^(n>>>16))*0x45d9f3b;n^=n>>>16;
  return (n&0xffff)/65535.0;
 }
 void cavityLight(PactOverlay p,int cx,TreasureLayout.RevealMotion motion,int cc,double t){
  double light=motion.beamStrength();if(light<=0)return;
  int mouth=motion.mouthY(),tall=Math.max(18,Math.min(mouth-y-35,motion.chestSize()*2/3));
  int wide=Math.max(16,motion.chestSize()*2/3),g=displayGrade();
  var pose=p.g.m_280168_();pose.m_85836_();pose.m_85837_(0,0,180);
  p.g.m_280588_(x+6,y+34,x+w-6,y+h-47);
  try{
   // Soft, expanding light shafts and vapor, anchored inside the mouth.
   effectTexture(p,PLUME[g],cx,mouth-tall/2,wide,tall,light*.96,x+6,y+34,x+w-6,y+h-47);
   // Wisps drift apart as they rise, expand, cool and dissipate.
   int clouds=g>=9?4:g>=5?3:2;
   for(int j=0;j<clouds;j++){
    double age=(t*1.85+j*.27)%1;
    double opacity=Math.sin(Math.PI*age)*light*.24;
    int rr=(int)(wide*(.22+.43*age));
    int drift=(int)((dustRand(j,(int)id.getLeastSignificantBits())-.5)*wide*age);
    effectTexture(p,SMOKE,cx+drift,mouth-(int)(tall*age),rr*2,rr,opacity,x+6,y+34,x+w-6,y+h-47);
   }
   int count=g>=9?27:g>=5?19:12;
   int salt=(int)id.getLeastSignificantBits();
   for(int i=0;i<count;i++){
    double age=(t*2.8+dustRand(i,salt))%1;
    double velocity=(dustRand(i,salt+13)*2-1)*(.30+.85*age);
    int xx=cx+(int)(velocity*wide*.44*age),yy=mouth-(int)(tall*age*(.6+.4*dustRand(i,salt+23)));
    int opacity=(int)(Math.sin(Math.PI*age)*light*215);
    // Hot tip and a short motion trail: the particles have mass and direction.
    p.rect(xx,yy+1,1,2+i%2,alpha(cc,opacity/3));
    p.rect(xx,yy,1,i%7==0?2:1,alpha(0xfffff0d1,opacity));
   }
  }finally{p.g.m_280618_();pose.m_85849_();}
 }
 void ambientDust(PactOverlay p,int cx,int cy,int radius,int cc,double seconds,int count){
  int salt=(int)id.getMostSignificantBits();
  for(int i=0;i<count;i++){
   double a=dustRand(i,salt)*Math.PI*2+seconds*(.09+.13*dustRand(i,salt+4));
   double r=radius*(.30+.85*dustRand(i,salt+9));
   int xx=cx+(int)(Math.cos(a)*r),yy=cy+(int)(Math.sin(a)*r*.58);
   p.rect(xx,yy,i%11==0?2:1,1,alpha(cc,50+((i*17)%95)));
  }
 }
 // The orb is a neutral magical seal, not a dummy/near-miss item. Its color
 // comes from the already-known chest only. Neither reward type nor grade is
 // drawn early; the authoritative item appears exactly when revealed() turns true.
 void mysteryOrb(PactOverlay p,int cx,TreasureLayout.RevealMotion m,int cc,double t){
  int r=m.orbSize()/2;if(r<=0)return;int cy=m.orbY();
  double fracture=TreasureLayout.smooth((t-.91)/.09),lift=TreasureLayout.smooth((t-.70)/.30);
  var pose=p.g.m_280168_();pose.m_85836_();pose.m_85837_(0,0,220);
  try{
   // Round cloudy light shell, which condenses and fragments into natural sparks.
   int size=Math.max(8,2*r+(int)(r*.6*fracture));
   effectTexture(p,ORB,cx,cy,size,size,(1-fracture)*.98,x+6,y+34,x+w-6,y+h-47);
   int salt=(int)id.getLeastSignificantBits();
   for(int i=0;i<12;i++){
    double a=dustRand(i,salt)*Math.PI*2+t*(.4+.8*dustRand(i,salt+44));
    int distance=(int)(r*(.55+1.55*fracture+dustRand(i,salt+12)*.4));
    int xx=cx+(int)(Math.cos(a)*distance),yy=cy+(int)(Math.sin(a)*distance);
    int opacity=(int)(180*(1-fracture)*lift);
    p.rect(xx,yy,1,1,alpha(0xffffead1,opacity));
    if(fracture>0)p.rect(xx,yy+1,1,2,alpha(cc,opacity/2));
   }
  }finally{pose.m_85849_();}
 }
 // Grade-specific nova texture, scoped to the art panel and restored shader
 // state. Large high-tier rays and rings stay behind the reward, never the HUD.
 static final net.minecraft.resources.ResourceLocation[] NOVA=new net.minecraft.resources.ResourceLocation[13],PLUME=new net.minecraft.resources.ResourceLocation[13];
 static final net.minecraft.resources.ResourceLocation ORB=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/orb.png"),
  SMOKE=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/smoke.png"),
  SEAM=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/seam.png"),
  VIGNETTE=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/vignette.png"),
  SHOCK=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/shockwave.png");
 static final net.minecraft.resources.ResourceLocation[] SHARDS=new net.minecraft.resources.ResourceLocation[3];
 static{
  for(int i=0;i<3;i++)SHARDS[i]=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/shard_"+i+".png");
  for(int i=0;i<=12;i++){
   PLUME[i]=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/plume_"+i+".png");
   if(i>0)NOVA[i]=new net.minecraft.resources.ResourceLocation("isekai","textures/gui/treasure/nova_"+i+".png");
  }
 }
 double burstSeconds(){return Math.max(0,(System.nanoTime()-revealAt-TreasureNet.REVEAL_NANOS)*1e-9);}
 void effectTexture(PactOverlay p,net.minecraft.resources.ResourceLocation texture,int mid,int iy,int dw,int dh,double opacity,int x1,int y1,int x2,int y2){
  if(texture==null||opacity<=0||dw<1||dh<1||x2<=x1||y2<=y1)return;
  p.g.m_280588_(x1,y1,x2,y2);
  try{
   com.mojang.blaze3d.systems.RenderSystem.enableBlend();
   com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
   p.g.m_280246_(1f,1f,1f,(float)TreasureLayout.clamp01(opacity));
   p.g.m_280411_(texture,mid-dw/2,iy-dh/2,dw,dh,0f,0f,256,256,256,256);
  }finally{p.g.m_280246_(1f,1f,1f,1f);com.mojang.blaze3d.systems.RenderSystem.disableBlend();p.g.m_280618_();}
 }
 void nova(PactOverlay p,int mid,int iy,int dw,int dh,double opacity,int x1,int y1,int x2,int y2){
  if(grade>=1&&grade<=12)effectTexture(p,NOVA[grade],mid,iy,dw,dh,opacity,x1,y1,x2,y2);
 }
 void novaBackdrop(PactOverlay p,int mid,int iy){
  var f=TreasureLayout.burst(grade);double elapsed=burstSeconds(),intensity=TreasureLayout.burstFade(f,elapsed);
  if(intensity<=0)return;
  double expand=.36+.66*TreasureLayout.smooth(elapsed/.35);
  int dw=(int)((w-12)*f.span()*expand),dh=(int)((h-68)*f.span()*expand);
  nova(p,mid,iy,dw,dh,intensity*f.opacity(),x+5,y+33,x+w-5,y+h-34);
  if(grade>=9){
   // Second counter-spread wave gives IX–XII a broad celestial silhouette.
   int dw2=(int)(dw*.66),dh2=(int)(dh*.92);
   nova(p,mid,iy,dw2,dh2,intensity*f.opacity()*.48,x+5,y+33,x+w-5,y+h-34);
   double wave=TreasureLayout.smooth(elapsed/.55),waveFade=TreasureLayout.celebration(elapsed)*(.40+.035*grade);
   effectTexture(p,SHOCK,mid,iy,Math.max(10,(int)((w-10)*wave)),Math.max(10,(int)((h-68)*wave)),waveFade,x+5,y+33,x+w-5,y+h-34);
   if(grade==12&&elapsed>.11){
    double delayed=elapsed-.11,second=TreasureLayout.smooth(delayed/.70);
    effectTexture(p,SHOCK,mid,iy,Math.max(10,(int)((w-10)*second)),Math.max(10,(int)((h-68)*second)),TreasureLayout.celebration(delayed)*.48,x+5,y+33,x+w-5,y+h-34);
   }
   // Faceted fragments fly outward with gravity and apparent tumbling.
   int count=TreasureLayout.shards(grade),salt=(int)id.getMostSignificantBits();
   double age=TreasureLayout.clamp01(elapsed/f.duration());
   for(int j=0;j<count;j++){
    double a=dustRand(j,salt)*Math.PI*2,vel=.50+.50*dustRand(j,salt+12);
    double dist=TreasureLayout.smooth(age)*w*.46*vel;
    int xx=mid+(int)(Math.cos(a)*dist),yy=iy+(int)(Math.sin(a)*dist*.50+age*age*13);
    int sz=3+grade/3+j%3;int flip=Math.max(1,(int)(sz*(.35+.65*Math.abs(Math.cos(age*9+j)))));
    effectTexture(p,SHARDS[j%3],xx,yy,flip,sz,intensity*.82,x+5,y+33,x+w-5,y+h-34);
   }
  }
 }
 // Four signatures plus continuous tier-by-tier intensity, ring/ray count and
 // duration. No rapidly alternating flash, no gameplay change, no new delay.
 void rewardCelebration(PactOverlay p,int mid,int iy,int size,int cc,TreasureLayout.Box box){
  double seconds=burstSeconds();var f=TreasureLayout.burst(grade);
  double intensity=TreasureLayout.burstFade(f,seconds);
  if(intensity<=0)return;
  int kind=TreasureLayout.signature(grade),count=f.particles();
  int direction=(id.getMostSignificantBits()&1L)==0?1:-1;
  double expand=.38+.72*TreasureLayout.smooth(seconds/.38);
  int dw=(int)((box.w()-10)*expand*f.span()),dh=(int)((box.h()-36)*expand*f.span());
  nova(p,mid,iy,dw,dh,intensity*f.opacity()*.86,box.x()+5,box.y()+17,box.x()+box.w()-5,box.y()+box.h()-20);
  int rad=(int)(Math.min(box.w()/2-5,Math.max(size/2,dh/2))*(.4+.65*TreasureLayout.smooth(seconds/.62)));
  p.g.m_280588_(box.x()+5,box.y()+17,box.x()+box.w()-5,box.y()+box.h()-20);
  try{
   int salt=(int)(id.getLeastSignificantBits()^id.getMostSignificantBits());
   for(int i=0;i<count;i++){
    // Ballistic dust: random but repeatable angle/velocity, easing with
    // drag and a little gravity. Irregular motion rather than perfect rings.
    double a=dustRand(i,salt)*Math.PI*2,vel=.34+.84*dustRand(i,salt+11);
    double progress=TreasureLayout.smooth(seconds/f.duration()),dist=rad*vel*(.30+.85*progress);
    int xx=mid+(int)(Math.cos(a)*dist),yy=iy+(int)(Math.sin(a)*dist*.75+progress*progress*8);
    int c=grade==12?(i%3==0?0xffe6caff:0xffcbe7ff):cc;
    int opacity=(int)(220*intensity*f.opacity());
    int tail=grade>=9?3+i%4:1+i%2;
    for(int j=tail;j>0;j--){
     int tx=xx-(int)(Math.cos(a)*j),ty=yy-(int)(Math.sin(a)*j*.8);
     p.rect(tx,ty,1,1,alpha(c,opacity*(tail-j+1)/(tail+1)));
    }
    p.rect(xx,yy,i%9==0&&grade>=9?2:1,1,alpha(0xfffff4df,opacity));
   }
  }finally{p.g.m_280618_();}
 }
 @Override public void m_88315_(GuiGraphics graphics,int mx,int my,float delta){
  var p=new PactOverlay(graphics,f_96547_);int shown=displayGrade(),cc=color(shown),cx=x+w/2,cy=y+h/2-8;
  boolean rich=CelestialFxSettings.get().mode()<2&&CelestialFxSettings.get().motion()>0;
  int radius=Math.min(63,Math.max(19,(h-66)/2));
  double seconds=System.nanoTime()*1e-9;
  frame(p,cc);center(p,"RƯƠNG BÁU DỊ GIỚI",cx,y+9,w-20,cc);
  center(p,tierName(),cx,y+21,w-20,0xffc9d5ed);
  if(phase==TreasureNet.PREVIEW){
   var token=visualChest();
   if(grade==0){
    String[] odds=detail.split(" • ");
    int columns=w>=290?4:3,rows=(odds.length+columns-1)/columns,cell=(w-22)/columns;
    int oddsTop=y+h-39-rows*10;
    int previewRoom=Math.max(12,oddsTop-y-34);
    int mid=y+33+previewRoom/2,sz=Math.min(78,previewRoom);
    if(sz>=16){halo(p,cx,mid,Math.max(9,sz/2),cc,rich?seconds*.25:0,rich);if(!token.m_41619_())item(p,token,cx,mid,sz,0);else chest(p,cx,mid,cc,0);}
    for(int i=0;i<odds.length;i++)center(p,odds[i],x+11+(i%columns)*cell+cell/2,oddsTop+(i/columns)*10,cell-2,0xffc1d0e4);
   }else{
    halo(p,cx,cy,radius,cc,rich?seconds*.25:0,rich);
    if(!token.m_41619_())item(p,token,cx,cy-1,Math.min(98,Math.max(35,h-100)),rich?(float)(Math.sin(seconds*1.1)*.2):0);
    else chest(p,cx,cy,cc,0);
    center(p,detail,cx,y+h-49,w-24,0xffb8c8df);
   }
  }else if(!revealed()){
   double t=Math.max(0,Math.min(1,(System.nanoTime()-revealAt)/(double)TreasureNet.REVEAL_NANOS));
   double charge=TreasureLayout.smooth(t/.43),opening=TreasureLayout.clamp01((t-.43)/.57);
   var motion=layout.revealMotion(t);
   int fxColor=shown==12?0xffe0d3fb:cc;
   int ri=Math.max(13,(int)(radius*(1.05-.22*charge+.26*opening)));
   graphics.m_280588_(x+6,y+34,x+w-6,y+h-47);
   try{
    if(rich)effectTexture(p,VIGNETTE,cx,y+(h-13)/2,w-12,Math.max(16,h-78),TreasureLayout.sceneFocus(t)*.88,x+6,y+34,x+w-6,y+h-47);
    if(rich)ambientDust(p,cx,motion.chestCenter(),ri,fxColor,seconds,18);
    else halo(p,cx,motion.chestCenter(),ri,fxColor,0,false);
    if(rich){
     // Dust converges toward the locked chest, then drifts outward.
     int count=shown>=9?42:shown>=5?30:18;
     for(int i=0;i<count;i++){
      double a=dustRand(i,(int)id.getMostSignificantBits())*2*Math.PI+t*.4;
      double distance=radius*(.65+.65*dustRand(i,37))*(1.15-.64*charge+.95*opening);
      int px=cx+(int)(Math.cos(a)*distance),py=motion.chestCenter()+(int)(Math.sin(a)*distance*.62);
      p.rect(px,py,i%13==0?2:1,1,alpha(fxColor,65+(int)(105*charge)));
     }
    }else stars(p,cx,motion.chestCenter(),cc,t,false);
    var model=visualChest();
    if(!model.m_41619_()){
     model.m_41784_().m_128405_("CustomModelData",shown+(motion.openStage()==2?101:motion.openStage()==1?51:1));
     int zoom=rich?Math.max(16,Math.min(Math.min(w-24,h-88),(int)Math.round(motion.chestSize()*TreasureLayout.cameraZoom(t)))):motion.chestSize();
     item(p,model,cx,motion.chestCenter()+(rich?(int)Math.round(TreasureLayout.hingeKick(t)):0),zoom,rich?(float)TreasureLayout.cameraYaw(t):0);
    }else chest(p,cx,motion.chestCenter(),cc,opening);
    if(rich){
     double seam=TreasureLayout.seamGlow(t);
     if(seam>0){
      var pose=graphics.m_280168_();pose.m_85836_();pose.m_85837_(0,0,180);
      try{effectTexture(p,SEAM,cx,motion.mouthY(),Math.max(12,motion.chestSize()*2/3),Math.max(5,motion.chestSize()/7),seam*.90,x+6,y+34,x+w-6,y+h-47);}
      finally{pose.m_85849_();}
     }
     cavityLight(p,cx,motion,fxColor,t);
     if(motion.beamStrength()>0){
      var pose=graphics.m_280168_();pose.m_85836_();pose.m_85837_(0,0,178);
      try{effectTexture(p,SEAM,cx,motion.mouthY()+Math.max(2,motion.chestSize()/5),Math.max(12,motion.chestSize()/2),Math.max(4,motion.chestSize()/9),motion.beamStrength()*.35,x+6,y+34,x+w-6,y+h-47);}
      finally{pose.m_85849_();}
     }
     mysteryOrb(p,cx,motion,fxColor,t);
    }
   }finally{graphics.m_280618_();}
   center(p,t<.32?"Tụ hội tinh tú…":t<.62?"Phong ấn đang vỡ…":t<.91?"Tinh cầu bí ẩn trỗi dậy…":"Khai mở vận mệnh…",cx,y+h-44,w-14,cc);
   p.bar(x+36,y+h-23,w-72,(int)(t*100),cc);
  }else{
   ItemStack hover=ItemStack.f_41583_;
   for(int i=0;i<items.size();i++){
    var b=layout.card();int left=b.x(),top=b.y(),cw=b.w(),bottom=top+b.h(),mid=left+cw/2;
    boolean active=true;boolean pointed=b.contains(mx,my);
    int iy=(top+bottom-8)/2;
    if(rich)novaBackdrop(p,mid,iy);
    p.rect(left-1,top+2,cw+2,b.h(),0xb0000000);
    p.rect(left,top,cw,b.h(),active?cc:pointed?alpha(cc,200):0xff4c526e);
    int panel=rich&&grade>=5&&TreasureLayout.burstFade(TreasureLayout.burst(grade),burstSeconds())>0?0xce101b31:0xff101b31;
    p.rect(left+1,top+1,cw-2,b.h()-2,panel);
    p.rect(left+3,top+3,cw-6,1,alpha(cc,120));p.rect(left+3,bottom-4,cw-6,1,alpha(cc,80));
    center(p,"TRANG BỊ NHẬN ĐƯỢC",mid,top+7,cw-10,active?cc:0xff9db2cf);
    int size=Math.max(16,Math.min(Math.min(cw-22,b.h()-34),90));
    if(rich)ambientDust(p,mid,iy,Math.max(10,size/2),cc,seconds,10+grade);
    else halo(p,mid,iy,Math.max(10,size/2),cc,0,false);
    if(rich)rewardCelebration(p,mid,iy,size,cc,b);
    double settle=rich?TreasureLayout.rewardSettle(burstSeconds()):1;
    int shownSize=Math.max(12,Math.min(Math.min(cw-22,b.h()-34),(int)Math.round(size*settle)));
    float angle=rich?(float)(Math.sin((System.nanoTime()-revealAt)*7e-10)*.12):0;
    item(p,items.get(i),mid,iy,shownSize,angle);
    center(p,items.get(i).m_41786_().getString(),mid,bottom-17,cw-10,cc);
    diamond(p,mid,bottom-7,2,active?cc:0xff667895);
    if(pointed)hover=items.get(i);
   }
   if(w>=280)p.label("Shift: chỉ số",x+w-79,y+12,73,0xff9eb2cc);
   if(!hover.m_41619_()&&!waiting&&Screen.m_96638_())graphics.m_280153_(f_96547_,hover,mx,my);
  }
  if(!notice.isEmpty())center(p,notice,cx,y+h-37,w-20,0xffffd387);
  super.m_88315_(graphics,mx,my,delta);
 }
}
