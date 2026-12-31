package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;
import net.minecraft.client.gui.components.toasts.*;
import java.nio.file.*;
import static com.rpgleveling.client.ClientLevelData.*;
class Royal{
 static Minecraft mc(){return Minecraft.m_91087_();}
 static Properties cfg=new Properties();
 static Path path=Path.of("config","isekai-hud32.properties");
 static{for(Path input:new Path[]{path,path.resolveSibling("isekai-hud32.properties.bak")}){
 try(var r=Files.newInputStream(input)){var c=new Properties();c.load(r);cfg=c;break;}catch(Exception ignored){}}}
 static int get(String key,int def){
  // Missing optional preferences are the normal case, not an exceptional one.
  if(key==null)return def;String raw=cfg.getProperty(key);if(raw==null)return def;
  try{int n=Integer.parseInt(raw);return key.equals("slot")&&(n<0||n>2)?def:n;}catch(NumberFormatException x){return def;}
 }
 static int val(String k,int d){int n=get(get("slot",0)+"."+k,d);
 if(k.equals("theme")&&(n<0||n>=6))return d;
 if(k.equals("alpha")||k.startsWith("own"))return n==0&&d==0?0:Math.max(20,Math.min(100,n));
 return n;}
 static void put(String k,int v){cfg.setProperty(get("slot",0)+"."+k,""+v);}
 static boolean fail;
 static boolean toast(){return mc().m_91300_().m_94926_(TutorialToast.class,Toast.f_94894_)!=null;}
 static boolean right(int i){return i==0||i==1||i==5||i==8;}
 static int ask=-100;
 static java.lang.ref.WeakReference<Object> ref=new java.lang.ref.WeakReference<>(null);
 static void sync(){
 var p=mc().f_91074_;if(ref.get()!=p){ask=-100;ref=new java.lang.ref.WeakReference<>(p);}
 if((PactWire.profile.length==0||profileStale()||val("off1",0)==0||TradePanel32.watch&&wire().length==0)&&p.f_19797_>5&&p.f_19797_-ask>=(val("off1",0)==0?40:100)){ask=p.f_19797_;PactWire.requestAtlas(0,PactWire.next());}}

 static boolean on(){return !fail&&val("theme",0)!=5;}
 static String[] themes={"ISEKAI","Sakura","Abyss","Frost","Minimal","Classic"};
 static String[] parts={"Nhân vật","Hành trình","Kỹ năng","Mục tiêu","Tổ đội","Hiệu ứng","Thông báo","Boss","Độ bền"};
 static int[] widths={182,182,182,152,138,182,178,200,182},heights={54,30,42,31,66,41,27,27,31};
 static final int[] editorIcons={8,3,1,6,2,16,21,5,16};
 static final String[] editorText={"Máu, Mana, MP nghề và XP","Mục tiêu và chỉ đường","Phím tắt và hồi chiêu","Máu, giáp và khoảng cách","Thành viên ở gần","Trạng thái và thời gian","Đồ và phần thưởng","Thanh máu trùm","Vũ khí và giáp"};
 static int W=0xfff4f7ff,D=0xffb0c6df,M=0xff76e0cd,R=0xffff7982;
 private static final int[] ACCENTS={0xffffd38b,0xffffadd0,0xffc8adff,0xff88e4ff,0xffeeeeee,0xffffd38b},BASES={0x0a172c,0x301c32,0x17112d,0x0a273c,0x101416,0x101830};
 int A=ACCENTS[Math.floorMod(val("theme",0),6)];
 int base=BASES[Math.floorMod(val("theme",0),6)];
 GuiGraphics g; Font font=mc().f_91062_;int w,h;
 Royal(GuiGraphics gg){g=gg;if(g!=null){w=g.m_280182_();h=g.m_280206_();}}
 void push(float x,float y,float z){var p=g.m_280168_();p.m_85836_();p.m_252880_(x,y,0);p.m_85841_(z,z,1);}
 void pop(){g.m_280168_().m_85849_();}
 void box(int x,int y,int a,int b,int c){if(a>0&&b>0)g.m_280509_(x,y,x+a,y+b,c);}
 void card(int x,int y,int a,int b,int c){
  box(x+1,y+2,a,b,0x46020813);
  box(x,y+1,a,b-2,c);box(x+1,y,a-2,1,0xff39536d);box(x+1,y+b-1,a-2,1,0xff213750);
  box(x+1,y,15,1,A);
 }
 void t(String s,int x,int y,int c,int max){
  if(g==null||s==null||s.isEmpty()||max<1)return;
  if(font.m_92895_(s)>max){
   int room=max-font.m_92895_("…");if(room<0)return;
   int end=0,used=0;
   while(end<s.length()){
    int next=s.offsetByCodePoints(end,1);used+=font.m_92895_(s.substring(end,next));
    if(used>room)break;end=next;
   }
   s=s.substring(0,end).stripTrailing()+"…";
  }
  g.m_280056_(font,s,x,y,c,true);
 }
 void bar(int x,int y,int a,int b,double n,double total,int c){box(x,y,a,b,0xff273d56);int l=(int)(a*Math.max(0,Math.min(1,n/Math.max(1,total))));box(x,y,l,b,c);box(x,y,l,1,0x50ffffff);}
 static String at(String[] f,int i){return f.length>i?f[i]:"";}
 // Client thread only. The wire replaces snapshots atomically.
 private static String header;
 private static String[] fields;
 private static String profession;
 static String field(int i){
  String next=at(PactWire.profile,0);
  if(next!=header){
   fields=next.split(" • ");header=next;
   String name=at(fields,1).replaceAll(" Lv.*","");
   profession=name.isBlank()?"—":name;
  }
  return at(fields,i);
 }
 static String job(){field(1);return profession;}
 static int num(String s){
  // Preserve the old ASCII-digit-only parse (including ignored signs and overflow -> 0).
  if(s==null)return 0;int v=0;
  for(int i=0;i<s.length();i++){int d=s.charAt(i)-'0';if(d<0||d>9)continue;if(v>(Integer.MAX_VALUE-d)/10)return 0;v=v*10+d;}
  return v;
 }
 private static final String[] EMPTY=new String[0];
 static boolean profileStale(){return PactWire.profile.length>0&&System.nanoTime()-PactWire.updated>11000000000L;}
 static boolean stale(){return PactWire.lines.length>=16&&System.nanoTime()-PactWire.received>=7000000000L;}
 static String[] wire(){return stale()?EMPTY:PactWire.lines;}
 static PactEnergyWire.Pair mpEnergy(){
  String[] f=wire();return PactEnergyWire.mp(f,f.length>=16,PactWire.profile,PactWire.profile.length>0&&!profileStale());
 }
 static PactEnergyWire.Pair characterEnergy(){
  var me=mc().f_91074_;
  if(me!=null&&net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")){
   var attr=me.m_21204_().m_22146_(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());
   // Iron's SyncManaPacket updates ClientMagicData, not the local entity MagicData.
   if(attr!=null&&Double.isFinite(attr.m_22135_())&&attr.m_22135_()>0)
    return new PactEnergyWire.Pair(Math.max(0,io.redspace.ironsspellbooks.player.ClientMagicData.getPlayerMana()),
       (int)Math.min(Integer.MAX_VALUE,attr.m_22135_()));
  }
  return PactEnergyWire.mana(PactWire.profile,PactWire.profile.length>0&&!profileStale());
 }
 static String mp(){return mpEnergy().display();}
 static String mana(){return characterEnergy().display();}
 static boolean free(){return job().equals("Tự do")||job().equals("—");}
 void face(int x,int y,int z){net.minecraft.client.gui.components.PlayerFaceRenderer.m_280354_(g,mc().f_91074_.m_108560_(),x,y,z);}
 static boolean draw(RenderGuiEvent.Post e){
 if(!on())return false;var m=mc();if(!ClientHud.visible(m)||m.f_91080_!=null)return true;
 try{var u=new Royal(e.getGuiGraphics());u.hud(false);}catch(RuntimeException|LinkageError x){fail=true;x.printStackTrace();return false;}return true;}
 float ratio(int i){return Math.min(Math.min((w-4f)/widths[i],(h-4f)/heights[i]),Math.max(.45f,Math.min(1.7f,val("s"+i,i==2?90:100)/100f))*Math.min(1f,w/440f));}
 static boolean learned(){var w=PactWire.lines;if(w.length<16||free())return false;for(int j=0;j<5;j++)if(Pact.num(w[4+2*j])>=0&&!w[3+2*j].isBlank()&&!w[3+2*j].equals("—"))return true;return false;}
 void sizeRows(){
 widths[8]=Rows35.gw();heights[8]=Rows35.gh();heights[1]=Rows35.jh();}
 int[] bounds(int i){
 float z=ratio(i);int a=Math.round(widths[i]*z),b=Math.round(heights[i]*z);
 int[] xs={990,990,500,500,10,990,500,500,990},ys={20,260,805,170,550,427,680,25,400};
 int x=Math.round((w-a)*val("x"+i,xs[i])/1000f),y=Math.round((h-b)*val("y"+i,ys[i])/1000f);
 if(i==2&&val("y2",-1)<0){
 y=h-b-30;
 if(mc().f_91080_ instanceof Studio32 st&&!st.top&&!st.preview&&!MenuFrame.compact(w,h))y=Math.min(y,MenuFrame.toolbar(w,h,false).y()-b-3);
 }
 if(right(i)&&val("y"+i,-1)<0){
 y=4;
 boolean editing=mc().f_91080_ instanceof Studio32 st&&!st.preview;
 for(int row:new int[]{0,8,1,5}){
 if(row==i)break;
 if(!editing&&val("off"+row,0)>0&&(row!=1||Rows35.hidden()))continue;
 y+=Math.round(heights[row]*ratio(row))+3;
 }}
 if((w<520||MenuFrame.compact(w,h))&&i==7&&val("y7",-1)<0)y=4;
 // In short viewports use a single left lane outside the fixed status column.
 if((w<520||MenuFrame.compact(w,h))&&i==4&&val("y4",-1)<0)y=Math.round(heights[7]*ratio(7))+Math.round(heights[3]*ratio(3))+12;
 if((w<520||MenuFrame.compact(w,h))&&i==3&&val("y3",-1)<0)y=Math.round(heights[7]*ratio(7))+9;
 if((w<520||MenuFrame.compact(w,h))&&i==2&&val("x2",-1)<0)x=Math.min(x,w-9-Math.round(widths[0]*ratio(0))-a);
 if(i==6&&val("y6",-1)<0&&val("off2",0)==0){int[] skills=bounds(2);if(x<skills[0]+skills[2]&&x+a>skills[0]&&y+b+3>skills[1]&&y<skills[1]+skills[3])y=skills[1]-b-3;}
 if((i==7||i==3)&&val("x"+i,-1)<0)x=Math.min(x,w-9-Math.round(widths[0]*ratio(0))-a);
 if(val("avoid",1)>0&&x<w/2+14&&x+a>w/2-14&&y<h/2+12&&y+b>h/2-12)y=h/2-b-13;
 if(i==6&&val("x6",-1)<0){for(int j:new int[]{0,8,1,5}){int[] r=bounds(j);if(r[0]>=a+3&&x+a+3>r[0]&&x<r[0]+r[2]&&y+b>r[1]&&y<r[1]+r[3])x=r[0]-a-3;}}
 return new int[]{Math.max(0,Math.min(w-a,x)),Math.max(0,Math.min(h-b,y)),a,b};}
 void hud(boolean edit){sizeRows();
 var p=mc().f_91074_;var f=wire();var q=HudLink.current;boolean boss=PactBattleHud.bossActive(q);boolean combat=boss||!at(f,14).isBlank()||p.f_20916_>0||mc().f_91076_ instanceof LivingEntity;
 if(!edit&&mc().f_91080_==null){sync();TradePanel32.sample();Trim33.hotbar(this);Nav36.marker(this);Beacon43.draw(this);}
 for(int i=0;i<parts.length;i++){
 if(!edit&&(i==1?Rows35.hidden():val("off"+i,0)>0))continue;
 var b=bounds(i);int a=widths[i],l=heights[i],bg=base|(val("own"+i,val("alpha",88))*255/100<<24);
 push(b[0],b[1],ratio(i));try{
 if(edit){
  boolean selected=mc().f_91080_ instanceof Studio32 editor&&editor.sel==i;
  boolean hidden=val("off"+i,0)>0,locked=val("lock"+i,0)>0;
  int tint=hidden?R:selected?M:locked?A:0xff92bce5;
  box(0,0,a,l,selected?0xf2143545:0xe60c1c30);
  box(0,0,2,l,tint);box(2,0,a-2,1,selected?M:0xff334b63);
  box(5,3,13,12,selected?0xff215866:0xff1d344d);
  Trim33.icon(this,editorIcons[i],8,5,tint);
  String hint=hidden?"Ẩn":locked?"Khóa":val("s"+i,i==2?90:100)+"%";
  int tw=font.m_92895_(hint);
  t(parts[i],22,5,selected?M:W,a-32-tw);
  t(hint,a-tw-6,5,tint,tw);
  if(l>=27)t(editorText[i],7,16,D,a-12);
  if(l>=39){
   if(i==2){for(int j=0;j<5;j++)box(7+j*34,31,31,3,j==0?A:M);}
   else if(i==0){box(7,30,53,3,R);box(63,30,53,3,0xff77befe);box(119,30,56,3,M);}
   else box(7,30,a-14,1,0xff34465a);
  }
  if(l>=50)t(b[0]+", "+b[1]+"  ·  "+b[2]+"×"+b[3],7,39,D,a-13);
  continue;}
 switch(i){
 case 0->Profile34.draw(this);
 case 8->Rows35.wear(this,bg);
 case 1->Rows35.journey(this,bg);
  case 2->{
 if(stale()&&learned()){Trim33.glass(this,0,0,a,l,bg);t("Dữ liệu cũ • Đang đồng bộ",6,8,A,a-12);break;}
 if(f.length<16)break;
 String weapon=PactOverlay.weaponStatus(f[13]);if(!weapon.isEmpty()){
  int tint=weapon.endsWith("✓")?M:A;
  Trim33.glass(this,63,27,56,14,bg);push(66,29,.8f);SkillGlyph.weapon(this,SkillGlyph.heldFamily(),0,0,tint);pop();
  String key=PactKeys.keys[3]==null?"G":PactKeys.keys[3].m_90863_().getString();
  t(key+weapon.substring(1),79,30,tint,38);
 }
 if(free())break;int n=0,count=0;
 for(int j=0;j<5;j++)if(Pact.num(f[4+2*j])>=0&&!f[3+2*j].isBlank()&&!f[3+2*j].equals("—"))count++;
 int available=num(at(mp().split("/"),0));
 for(int j=0;j<5;j++){
 String name=f[3+j*2];int cd=Pact.num(f[4+j*2]);if(cd<0||name.isBlank()||name.equals("—"))continue;
 int x=18*(5-count)+36*n++;if(n==1){box(x-1,0,count*36+1,25,bg);Trim33.rim(g,x-1,0,count*36+1,25,Trim33.edge);}int active=PactWire.activeSkillSeconds[j];
 var info=Badge.detail(j,name);int cost=info.length>=5?num(info[2]):-1;
 int icon=info.length>=5?Math.min(4,num(info[0])):j;
 Badge.render(this,x,icon,j,cost,available,active,cd,info.length>=5?num(info[3]):0,bg);
 }}
 case 3->{if(mc().f_91076_ instanceof LivingEntity e){Trim33.glass(this,0,0,a,l,bg);Trim33.icon(this,6,4,3,A);t(e.m_7755_().getString(),16,4,e.m_21233_()>p.m_21233_()*2?R:A,100);t((int)p.m_20270_(e)+" m",120,4,W,30);var precise=PactBossHudClient.target(e);if(precise!=null){bar(5,16,142,10,precise.hp(),precise.max(),0xffae3655);PactBossHudClient.stats(g,font,precise,9,17,135,W,A);}else if(PactBossHudClient.knownTarget(e)){t("HP đang đồng bộ",9,17,W,135);}else{bar(5,16,142,10,e.m_21223_(),e.m_21233_(),0xffae3655);if(e.m_21230_()>0)t("Giáp "+e.m_21230_(),96,17,A,49);t("HP  "+(int)Math.ceil(e.m_21223_())+" / "+(int)e.m_21233_(),9,17,W,e.m_21230_()>0?84:135);}}}
 case 4->{if(f.length>=18){
 for(int j=16;j+1<f.length&&j<24;j+=2){int y=(j-16)/2*17;int hp=Pact.num(f[j+1]);String name=f[j];String distance="";
 for(var v:mc().f_91073_.m_6907_())if(v!=p&&name.contains(v.m_7755_().getString())){distance=(int)p.m_20270_(v)+"m";break;}
 Trim33.glass(this,0,y,a,15,bg);bar(3,y+11,132,2,hp,100,M);Badge.party(this,name,y);t(name,4,y+3,W,73);t(hp<0?"+ "+(-hp)+"s":hp+"% "+distance,78,y+3,hp<0?R:M,58);}break;}
 if(q==null||q.group()==null)break;int y=0;for(var r:q.group().rows()){if(r.name().equals(p.m_7755_().getString()))continue;Trim33.glass(this,0,y,a,15,bg);bar(3,y+13,132,2,r.percent(),100,M);var other=mc().f_91073_.m_6907_().stream().filter(v->v.m_7755_().getString().equals(r.name())).findFirst();t((r.ready()?"+ ":"")+r.name(),4,y+3,W,70);t(r.percent()+"% "+(other.isPresent()?(int)p.m_20270_(other.get())+"m":""),76,y+3,M,60);if((y+=17)>=66)break;}}
 case 5->{int y=0;
 for(var fx:p.m_21220_()){Trim33.glass(this,0,y,a,13,bg);int s=(int)Math.ceil(fx.m_19557_()/20.0);int tint=fx.m_19544_().m_19486_()?M:R;
 box(1,y+1,2,11,tint);t(fx.m_19544_().m_19482_().getString()+(fx.m_19564_()>0?" "+(fx.m_19564_()+1):""),6,y+3,tint,125);
 String time=fx.m_19557_()<0?"∞":s/60+":"+(s%60<10?"0":"")+s%60;t(time,Math.max(134,176-font.m_92895_(time)),y+3,s>=0&&s<=5?A:W,43);if((y+=14)>28)break;}}
 case 6->{String s=System.nanoTime()<PactWire.rewardUntil?PactWire.reward:"";String pulse=PactWire.skillPulse.notice(System.nanoTime());if(!pulse.isEmpty())s=pulse;else if(!TradePanel32.alert().isEmpty())s=TradePanel32.alert();if(!s.isBlank()){Trim33.glass(this,0,0,a,18,bg);Trim33.icon(this,21,5,4,A);t(s,18,5,M,a-22);}}
 case 7->{var precise=PactBossHudClient.current();if(precise!=null){Trim33.glass(this,0,0,a,l,bg);Trim33.icon(this,5,5,3,M);t(precise.title(at(f,14)),18,4,A,176);bar(5,15,190,10,precise.hp(),precise.max(),0xffba3a57);PactBossHudClient.stats(g,font,precise,9,16,182,W,A);}else if(at(f,14).isBlank()&&!at(PactWire.profile,4).isBlank()&&num(at(PactWire.profile,5))>0&&!at(PactWire.profile,5).startsWith("-")){Trim33.glass(this,0,0,a,l,bg);Trim33.icon(this,5,5,3,M);t(at(PactWire.profile,4),18,4,A,176);bar(5,16,190,7,num(at(PactWire.profile,5)),100,0xffba3a57);}else if(!at(f,14).isBlank()){Trim33.glass(this,0,0,a,l,bg);Trim33.icon(this,5,5,3,M);t(f[14],18,4,A,176);bar(5,16,190,7,num(at(f,15)),100,0xffba3a57);}else if(boss){Trim33.glass(this,0,0,a,l,bg);Trim33.icon(this,5,5,3,M);t(q.boss()+"  •  P"+q.phase(),18,4,A,176);bar(5,16,190,7,q.hp(),q.max(),0xffba3a57);}}
 }
 }finally{pop();}}
 }
}
