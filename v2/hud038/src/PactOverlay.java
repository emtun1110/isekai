package vn.isekai;
import net.minecraft.client.Minecraft;
import static vn.isekai.PactLayout.*;
import net.minecraft.client.gui.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactOverlay {
 static final int bg=0xe31b1b36,gold=0xffffd387,ice=0xff79e2da,paper=0xfff1f4fa;
 static int lastW,lastH,lastN,lastSize,lastLegacySize;
 static boolean lastPrecise;
 static final java.util.Map<String,String> clipped=new java.util.HashMap<>();
 static Font previousFont;
 final GuiGraphics g;final Font font;
 final boolean themed;
 int mouseX=-1,mouseY=-1;String hint="";
 void tooltip(){
 if(hint.isBlank())return;
 int max=Math.min(250,g.m_280182_()-16);
 var rows=font.m_92923_(net.minecraft.network.chat.Component.m_237113_(hint),max);
 int count=Math.min(rows.size(),6),h=count*11+8,w=Math.min(max,font.m_92895_(hint))+10;
 int x=Math.max(2,Math.min(mouseX+8,g.m_280182_()-w-3)),y=mouseY+14+h<g.m_280206_()?mouseY+14:Math.max(1,mouseY-h-6);
 var pose=g.m_280168_();pose.m_85836_();try{pose.m_85837_(0,0,380);
 g.m_280509_(x,y,x+w,y+h,0xfc071628);Trim33.rim(g,x,y,w,h,ice);
 for(int j=0;j<count;j++)g.m_280649_(font,rows.get(j),x+5,y+5+11*j,paper,false);
 }finally{pose.m_85849_();}}
 
 PactOverlay(GuiGraphics g,Font f){this.g=g;font=f;
 var sc=Minecraft.m_91087_().f_91080_;
 themed=sc!=null&&(sc instanceof PactAtlas a?!Trim33.keep(a)&&!Desk.home(a):sc.getClass().getName().startsWith("vn.isekai.")&&!(sc instanceof Studio32));}
 void rect(int x,int y,int w,int h,int c){if(themed)c=Trim33.tone(c);if(c==bg)c=(c&0xffffff)|((112+alpha*48)<<24);if(w>0)g.m_280509_(x,y,x+w,y+h,c);
 if(themed&&w>85&&h>=18&&h<=52&&(c==Trim33.slate||c==Trim33.hover)){g.m_280509_(x,y,x+1,y+h,Trim33.edge);g.m_280509_(x+1,y,x+w,y+1,c==Trim33.hover?ice:0xff344861);
 if(c==Trim33.hover){g.m_280509_(x,y,x+2,y+h,ice);g.m_280509_(x+w-4,y+h-1,x+w,y+h,gold);}}}
 void label(String s,int x,int y,int w,int color){
  if(w<=0||s==null||s.isEmpty())return;
  if(previousFont!=font||clipped.size()>600){clipped.clear();previousFont=font;}
  String key=w+"|"+s;
  String cached=clipped.get(key);
  if(cached==null){
   cached=s;
   if(font.m_92895_(s)>w){
    int l=0,r=s.length();
    while(l<r){int mid=(l+r+1)/2;if(font.m_92895_(s.substring(0,mid)+"…")>w)r=mid-1;else l=mid;}
    if(l>0&&Character.isHighSurrogate(s.charAt(l-1)))l--;
    cached=w<font.m_92895_("…")?"":s.substring(0,l).stripTrailing()+"…";
   }
   clipped.put(key,cached);
  }
  if(!cached.equals(s)&&mouseX>=x&&mouseX<x+w&&mouseY>=y-1&&mouseY<y+10)hint=s;
  s=cached;
  g.m_280056_(font,s,x,y,themed?Trim33.tone(color):color,true);
 }
 void bar(int x,int y,int w,int percent,int c){rect(x,y,w,3,0xff344256);rect(x,y,w*Math.max(0,Math.min(100,percent))/100,3,c);}
 // The weapon status is the first segment of the existing notice frame.
 // Keep the packet format unchanged; the rest is still a separate quest notice.
 static final java.util.regex.Pattern WEAPON_STATUS=java.util.regex.Pattern.compile("G (?:✓|[0-9]{1,19}s)");
 static String weaponStatus(String notice){
  if(!notice.startsWith("G "))return "";
  int separator=notice.indexOf(" • ");
  String first=separator<0?notice:notice.substring(0,separator);
  return WEAPON_STATUS.matcher(first).matches()?first:"";
 }
 String weaponLabel(String status,String key){
  // The server's G token is protocol data, not the user's current key.
  // Limit long bindings rather than allowing them to widen the entire HUD.
  if(font.m_92895_(key)>30){
   int end=0;
   while(end<key.length()&&font.m_92895_(key.substring(0,end+1)+"…")<=30)end++;
   key=key.substring(0,end)+"…";
  }
  return key+status.substring(1);
 }
 void weaponBar(String status,int center,int y,int screenW){
  var mapping=PactKeys.keys[3];
  status=weaponLabel(status,mapping==null?"G":mapping.m_90863_().getString());
  int width=Math.min(screenW-12,font.m_92895_(status)+23+size);
  int x=Math.max(0,Math.min(screenW-width,center-width/2));
  int right=Math.max(compactX+compactW,x+width);compactX=Math.min(compactX,x);compactW=right-compactX;
  rect(x,y,width,WEAPON_H,bg);
  rect(x,y,width,1,mode==0?0xff61798c:0xffbf945a);
  var u=new Royal(g);u.push(x+3,y+1,.75f);SkillGlyph.weapon(u,SkillGlyph.heldFamily(),0,0,status.endsWith("✓")?ice:gold);u.pop();
  label(status,x+15,y+2,width-17,status.endsWith("✓")?ice:gold);
 }
 boolean layoutVisible;
 int compactX,compactW;
 void previewCompact(int screenW){
  int[] b=safeBounds[0];String[] f=PactWire.lines;
  if(f.length<16)f="27/29|102/102|Sát thủ|Chiêu 1|0|Chiêu 2|12|Chiêu 3|0|Chiêu 4|20|Tuyệt kỹ|30|G ✓||0".split("[|]",-1);
  String status=weaponStatus(f[13]);if(status.isEmpty())status="G ✓";
  int center=compactBar(f,b[0],b[1],b[2],screenW);
  weaponBar(status,center,b[1]+COMPACT_H+WEAPON_GAP,screenW);
 }

 int compactBar(String[] frame,int x,int y,int limit,int screenW){
  String[] labels=new String[6];
  labels[0]="MP "+PactEnergyWire.parse(frame[1]).display();
  int[] widths=new int[6],colors=new int[6],slots=new int[6];
  colors[0]=ice;
  int count=1;
  for(int i=0;i<5;i++){
   int t=Integer.parseInt(frame[4+2*i]);
   if(t<0||frame[3+2*i].isBlank()||frame[3+2*i].equals("—"))continue;
   int active=PactWire.activeSkillSeconds[i];
   String state=active>0?active+"s":t==0?"✓":t+"s",key=PactKeys.binding(i);
   // A long custom binding cannot consume the space needed for its cooldown.
   if(font.m_92895_(key)>12){
    int end=0;
    while(end<key.length()&&font.m_92895_(key.substring(0,end+1))<=12)end++;
    key=end==0?"#"+(i+1):key.substring(0,end);
   }
   slots[count]=i;labels[count]=key+" "+state;
   colors[count++]=active>0?PactSkillActiveHud.COLOR:t==0?ice:gold;
  }
  // Use the actual rendered font widths, not a fixed nominal HUD width.
  // Prefer the familiar cell spacing, then trim padding (not the MP text).
  int width=1,padding=6+size*2,maxWidth=screenW-12;
  for(int i=0;i<count;i++){widths[i]=font.m_92895_(labels[i])+padding+(i==0?0:10);width+=widths[i];}
  while(width>maxWidth&&padding>3){
   padding--;for(int i=0;i<count;i++)widths[i]--;width-=count;
  }
  // At very high MP or unusually long cooldowns remove optional key/state
  // spaces before truncating anything; the full numeric MP remains reserved.
  if(width>maxWidth)for(int i=1;i<count&&width>maxWidth;i++){
   int sep=labels[i].lastIndexOf(' ');if(sep<0)continue;
   labels[i]=labels[i].substring(0,sep)+labels[i].substring(sep+1);
   int next=font.m_92895_(labels[i])+padding+10;width+=next-widths[i];widths[i]=next;
  }
  // Pathological custom font/binding values may exceed even the screen.
  // Keep MP whole where physically possible; shrink skill cells first.
  for(int i=count-1;i>0&&width>maxWidth;i--){
   int floor=Math.min(widths[i],Math.max(12,font.m_92895_("…")+3));
   int reduce=Math.min(width-maxWidth,widths[i]-floor);widths[i]-=reduce;width-=reduce;
  }
  if(width>maxWidth){widths[0]-=width-maxWidth;width=maxWidth;}
  int center=Math.max(width/2,Math.min(screenW-(width+1)/2,x+limit/2));
  int left=center-width/2,offset=Math.max(1,padding/2-1);
  compactX=left;compactW=width;
  rect(left,y,width,PactLayout.COMPACT_H,bg);
  rect(left,y,width,1,mode==0?0xff61798c:0xffbf945a);
  for(int i=0;i<count;i++){
   if(i>0&&mode>0)rect(left,y+3,1,7,mode==2&&colors[i]==ice?ice:0xff566981);
   boolean glyph=i>0&&widths[i]>=font.m_92895_(labels[i])+11;
   if(glyph){var u=new Royal(g);u.push(left+offset,y+2,.67f);SkillGlyph.draw(u,frame[3+2*slots[i]],slots[i],0,0,colors[i]);u.pop();}
   label(labels[i],left+offset+(glyph?10:0),y+3,Math.max(1,widths[i]-offset-1-(glyph?10:0)),colors[i]);
   left+=widths[i];
  }
  return center;
 }
 void draw(String[] f){
  layoutVisible=false;
  int w=g.m_280182_(),h=g.m_280206_();
  if(w<240||h<170)return;
  layoutVisible=true;
  var precise=PactBossHudClient.current();boolean hasPrecise=precise!=null;
  int members=(f.length-16)/2;
  int legacySize=HudPrefs.size;
  if(w!=lastW||h!=lastH||members!=lastN||size!=lastSize||legacySize!=lastLegacySize||lastPrecise!=hasPrecise||(hasPrecise&&bossDisplayHeight<26)){
   arrange(w,h,members,legacySize,hasPrecise);lastPrecise=hasPrecise;lastW=w;lastH=h;lastN=members;lastSize=size;lastLegacySize=legacySize;
  }
  int x=safeBounds[0][0],y=safeBounds[0][1];
  String weapon=weaponStatus(f[13]);
  if(shown(0)){
   int center=compactBar(f,x,y,safeBounds[0][2],w);
   if(!weapon.isEmpty())weaponBar(weapon,center,y+COMPACT_H+WEAPON_GAP,w);
  }
  x=safeBounds[1][0];y=safeBounds[1][1]+12;
  String[] info=PactWire.profile;
  String notice=weapon.isEmpty()?f[13]:f[13].length()==weapon.length()?"":f[13].substring(weapon.length()+3);
  if(info.length>7&&!info[4].isEmpty()&&f[14].isEmpty()&&mode>0)notice=info[7];
  if(System.nanoTime()<PactWire.rewardUntil)notice=PactWire.reward;
  if(PactWire.reveal!=0&&System.nanoTime()-PactWire.reveal<4200000000L&&System.nanoTime()-PactWire.reveal>1500000000L)notice=PactWire.prize;
  if(shown(1)&&!notice.isEmpty()){int width=safeBounds[1][2];rect(x,y-12,width,12,bg);label(notice,x+3,y-10,width-6,gold);}
  int[] boss=safeBounds[2];x=boss[0];y=boss[1];int widthBoss=boss[2],heightBoss=boss[3];
  String fallback=!hasPrecise&&f[14].isEmpty()?PactAurora.fallback():"";
  if(shown(2)&&!fallback.isEmpty()){rect(x,y,widthBoss,heightBoss,bg);bossText(fallback,"",x,y,widthBoss,heightBoss,gold);}
  if(shown(2)&&!hasPrecise&&fallback.isEmpty()&&info.length>5&&!info[4].isEmpty()&&f[14].isEmpty()){
   rect(x,y,widthBoss,heightBoss,bg);bossText(info[4],"",x,y,widthBoss,heightBoss,gold);
   if(!info[5].equals("-1"))bar(x,y+heightBoss-4,widthBoss,Integer.parseInt(info[5]),0xffda5367);
  }
  if(shown(2)&&(!f[14].isEmpty()||hasPrecise)){rect(x,y,widthBoss,heightBoss,bg);boolean urgent=f[14].startsWith("⚠");
   int accent=urgent?(System.nanoTime()/250000000L%2==0?0xffff524d:gold):0xffda5367;
   if(hasPrecise){fitBossLabel(precise.title(f[14]),x+4,y+2,widthBoss-8,urgent?accent:paper);PactBossHudClient.stats(g,font,precise,x+4,y+12,widthBoss-8,paper,gold);rect(x,y+heightBoss-4,widthBoss,4,0xff273d56);rect(x,y+heightBoss-4,(int)(widthBoss*precise.ratio()),4,accent);}else{bossText(f[14],f[15]+"%",x,y,widthBoss,heightBoss,urgent?accent:paper);bar(x,y+heightBoss-4,widthBoss,Integer.parseInt(f[15]),accent);}
   if(f[14].startsWith("P")||urgent){
    int start=urgent?3:1,slash=f[14].indexOf('/'),end=f[14].indexOf(' ');
    if(urgent)end=f[14].indexOf(' ',start);
    if(slash>start&&end>slash+1&&end<=9){
     int phase=0,total=0;
     for(int i=start;i<end;i++){
      int digit=f[14].charAt(i)-48;
      if(i==slash)continue;
      if(digit<0||digit>9){total=0;break;}
      if(i<slash)phase=10*phase+digit;else total=10*total+digit;
     }
     if(total>=phase&&phase>0&&total<=10){
      int segment=widthBoss/total;
      for(int i=0;i<total;i++)rect(x+i*segment,y,segment-1,1,i<phase?gold:0xff52627a);
     }
    }
   }}
  if(!shown(3))return;
  int columns=partyCols,area=safeBounds[3][2],height=columns>1?15:17;
  int width=Math.min(152,(area-(columns-1)*3)/columns);
  int top=safeBounds[3][1];
  boolean tower=f[14].startsWith("⚠ P")||f[14].startsWith("P")&&f[14].contains("/");
  for(int i=16;i+1<f.length;i+=2){
   int slot=(i-16)/2;
   int left=safeBounds[3][0]+(columns==1?0:(area-width)*(slot%columns)/(columns-1));
   int row=top+slot/columns*height;
   int t=Integer.parseInt(f[i+1]);rect(left,row,width,height-1,bg);
   label(f[i],left+3,row+1,width-33,paper);label(t<0?-t+"s":t+"%",left+width-27,row+1,27,t<0?0xffff655e:ice);
   bar(left+2,row+height-5,width-4,t<0?-t*100/(tower?60:15):t,t<0?0xffff655e:ice);
  }
 }
 // At a narrow center lane retain the complete status, split into two
 // balanced rows at word boundaries. Keep glyph proportions for long labels.
 static String[] bossLines(String text,int firstWidth,int secondWidth,java.util.function.ToIntFunction<String> measure){
  if(measure.applyAsInt(text)<=firstWidth)return new String[]{text,""};
  int best=-1;double score=Double.POSITIVE_INFINITY;
  for(int at=0;at<text.length();){
   at=text.offsetByCodePoints(at,1);if(at>=text.length())break;
   if(!Character.isWhitespace(text.codePointBefore(at))&&!Character.isWhitespace(text.codePointAt(at)))continue;
   String a=text.substring(0,at).stripTrailing(),b=text.substring(at).stripLeading();if(a.isEmpty()||b.isEmpty())continue;
   double value=Math.max(measure.applyAsInt(a)/(double)Math.max(1,firstWidth),measure.applyAsInt(b)/(double)Math.max(1,secondWidth));
   if(value<score){score=value;best=at;}
  }
  if(best<0)return new String[]{text,""};
  return new String[]{text.substring(0,best).stripTrailing(),text.substring(best).stripLeading()};
 }
 void fitBossLabel(String text,int x,int y,int width,int color){
  if(text.isEmpty()||width<1)return;
  label(text,x,y,width,color);
 }
 void bossText(String text,String percent,int x,int y,int width,int height,int color){
  int reserve=percent.isEmpty()?8:35;
  if(height<=16){fitBossLabel(text,x+4,y+2,width-reserve,color);}
  else{
   String[] rows=bossLines(text,width-8,width-reserve,font::m_92895_);
   fitBossLabel(rows[0],x+4,y+2,width-8,color);fitBossLabel(rows[1],x+4,y+12,width-reserve,color);
  }
  if(!percent.isEmpty())fitBossLabel(percent,x+width-30,y+(height<=16?2:12),27,ice);
 }
 void skillNotice(String text){
  int w=g.m_280182_(),h=g.m_280206_();
  if(text.isEmpty()||w<132||h<100)return;
  int box=Math.min(w-24,font.m_92895_(text)+16),x=(w-box)/2,y=layoutVisible?safeBounds[4][1]:Math.max(0,h-NATIVE_CLEARANCE-TOAST_H);
  rect(x,y,box,14,0xd81b1b36);label(text,x+8,y+3,box-16,gold);
 }
 @SubscribeEvent public static void render(RenderGuiEvent.Post e){
  if(Royal.on())return;
  var mc=Minecraft.m_91087_();
  if(!ClientHud.visible(mc))return;
  var overlay=new PactOverlay(e.getGuiGraphics(),mc.f_91062_);
  long now=System.nanoTime();var f=PactWire.lines;
  if(now-PactWire.received<=7000000000L&&f.length>=16){
   overlay.draw(f);
  }
  overlay.skillNotice(PactWire.skillPulse.notice(now));
 }
}
