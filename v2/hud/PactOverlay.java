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
 static final int[] peak=new int[5];
 static final String[] buttons=new String[5];
 static String[] previous;
 static long refresh;
 static final int[] newIcon={1,6,17,4,14};
 static int lastW,lastH,lastN,lastSize;
 static final int[] dx={0,2,4,4,4,2,0,-2,-4,-4,-4,-2},dy={-4,-4,-2,0,2,4,4,4,2,0,-2,-4};
 static final java.util.Map<String,String> clipped=new java.util.HashMap<>();
 static Font previousFont;
 final GuiGraphics g;final Font font;
 PactOverlay(GuiGraphics g,Font f){this.g=g;font=f;}
 void rect(int x,int y,int w,int h,int c){if(c==bg)c=(c&0xffffff)|((112+alpha*48)<<24);if(w>0)g.m_280509_(x,y,x+w,y+h,c);}
 void label(String s,int x,int y,int w,int color){
  if(previousFont!=font||clipped.size()>600){clipped.clear();previousFont=font;}
  String key=w+"|"+s;
  String cached=clipped.get(key);
  if(cached==null){
   cached=s;
   if(font.m_92895_(s)>w){
    int l=0,r=s.length();
    while(l<r){int mid=(l+r+1)/2;if(font.m_92895_(s.substring(0,mid)+"…")>w)r=mid-1;else l=mid;}
    cached=s.substring(0,l)+"…";
   }
   clipped.put(key,cached);
  }
  s=cached;
  g.m_280056_(font,s,x,y,color,true);
 }
 void bar(int x,int y,int w,int percent,int c){rect(x,y,w,3,0xff344256);rect(x,y,w*Math.max(0,Math.min(100,percent))/100,3,c);}
 boolean customFood;
 void draw(String[] f){
  int w=g.m_280182_(),h=g.m_280206_();
  if(w<240||h<170)return;
  int members=(f.length-16)/2;
  if(w!=lastW||h!=lastH||members!=lastN||size!=lastSize){
   arrange(w,h,members);lastW=w;lastH=h;lastN=members;lastSize=size;
  }
  int x=bounds[0][0],y=bounds[0][1],cell=bounds[0][2]/5;
  if(shown(0)){
  long time=System.nanoTime();
  if(previous!=f||time-refresh>1000000000L){
   for(int i=0;i<5;i++){
    int t=Integer.parseInt(f[4+2*i]);
    peak[i]=t<=0?0:Math.max(t,peak[i]);
    buttons[i]=PactKeys.binding(i)+" "+(t<0?"·":t==0?"✓":t+"s");
   }
   previous=f;refresh=time;
  }
  rect(x,y,cell*5,39,bg);
  var stats=PactWire.profile;
  boolean full=stats.length>=18;
  int food=full?Integer.parseInt(stats[16]):0;
  rect(x,y,cell*5,1,0xffbf945a);
  label("♥ "+f[0],x+3,y+2,cell+10,0xffff9189);
  label("✦ "+f[1],x+cell+12,y+2,cell-8,ice);
  if(full){
   if(!customFood)label("Đói "+food,x+cell*2+5,y+2,cell-5,food<=6?0xffff7968:gold);
   label("Giáp "+stats[17],x+cell*3,y+2,cell-2,paper);
   label("Hạng "+stats[15],x+cell*4,y+2,cell-1,gold);
  }else label(f[2],x+cell*3,y+2,cell*2-2,gold);
  String[] hp=f[0].split("/");bar(x,y+12,cell+10,Integer.parseInt(hp[0])*100/Math.max(1,Integer.parseInt(hp[1])),0xffec646a);
  bar(x+cell+12,y+12,cell-9,Integer.parseInt(f[1]),0xff3eabea);
  if(full){
   if(!customFood)bar(x+cell*2+5,y+12,cell-7,food*5,0xffffb85b);
   bar(x+cell*3,y+12,cell-2,Integer.parseInt(stats[17])*5,0xffabbcec);
   rect(x+4*cell,y+13,cell-2,1,gold);
  }
  for(int i=0;i<5;i++){
   int a=x+cell*i,t=Integer.parseInt(f[4+2*i]);
   rect(a+1,y+16,cell-2,22,t==0?0xff19504e:0xff223348);
   if(mode>0)rect(a+1,y+16,cell-2,1,t==0?gold:0xff61798c);
   if(mode==2){
    int cx=a+cell-8,cy=y+22;
    for(int k=0;k<12;k++)rect(cx+dx[k],cy+dy[k],1,1,k<(t*12/Math.max(1,peak[i]))?0xff495569:t==0?ice:gold);
   }
   if(mode>0)PactSigil.draw(this,newIcon[i],a+3,y+19,t==0?ice:gold);
   label(buttons[i],a+(mode==0?4:12),y+18,cell-(mode==0?5:mode==2?24:14),t==0?ice:gold);
   label(f[3+2*i],a+4,y+28,cell-5,paper);
  }
  }
  x=bounds[1][0];y=bounds[1][1]+12;
  String[] info=PactWire.profile;
  String notice=f[13].isBlank()?f[2]:f[13];
  if(info.length>7&&!info[4].isEmpty()&&f[14].isEmpty()&&mode>0)notice=info[7];
  if(System.nanoTime()<PactWire.rewardUntil)notice=PactWire.reward;
  if(PactWire.reveal!=0&&System.nanoTime()-PactWire.reveal<4200000000L&&System.nanoTime()-PactWire.reveal>1500000000L)notice=PactWire.prize;
  if(shown(1)&&!notice.isEmpty()){rect(x,y-12,cell*5,12,bg);label(notice,x+3,y-10,cell*5-6,gold);}
  x=bounds[2][0];y=bounds[2][1];
  if(shown(2)&&info.length>5&&!info[4].isEmpty()&&f[14].isEmpty()){
   rect(x,y,cell*5,16,bg);label(info[4],x+4,y+2,cell*5-6,gold);
   if(!info[5].equals("-1"))bar(x,y+12,cell*5,Integer.parseInt(info[5]),0xffda5367);
  }
  if(shown(2)&&!f[14].isEmpty()){rect(x,y,cell*5,16,bg);boolean urgent=f[14].startsWith("⚠");
   int accent=urgent?(System.nanoTime()/250000000L%2==0?0xffff524d:gold):0xffda5367;
   label(f[14],x+4,y+2,cell*5-35,urgent?accent:paper);
   label(f[15]+"%",x+cell*5-30,y+2,29,ice);
   bar(x,y+12,cell*5,Integer.parseInt(f[15]),accent);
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
      int segment=cell*5/total;
      for(int i=0;i<total;i++)rect(x+i*segment,y,segment-1,1,i<phase?gold:0xff52627a);
     }
    }
   }}
  if(!shown(3))return;
  boolean compact=22+members*17>h-103;
  int width=Math.min(152,w/2-6),height=compact?15:17;

  int top=bounds[3][1];
  boolean tower=f[14].startsWith("⚠ P")||f[14].startsWith("P")&&f[14].contains("/");
  for(int i=16;i+1<f.length;i+=2){
   int slot=(i-16)/2;
   int left=compact&&slot%2==1?bounds[3][0]+bounds[3][2]-width:bounds[3][0];
   int row=top+(compact?slot/2:slot)*height;
   int t=Integer.parseInt(f[i+1]);rect(left,row,width,height-1,bg);
   label(f[i],left+3,row+1,width-33,paper);label(t<0?-t+"s":t+"%",left+width-27,row+1,27,t<0?0xffff655e:ice);
   bar(left+2,row+height-5,width-4,t<0?-t*100/(tower?60:15):t,t<0?0xffff655e:ice);
  }
 }
 void skillNotice(String text){
  int w=g.m_280182_(),h=g.m_280206_();
  if(text.isEmpty()||w<132||h<100)return;
  int box=Math.min(w-24,font.m_92895_(text)+16),x=(w-box)/2,y=h-66;
  rect(x,y,box,14,0xd81b1b36);label(text,x+8,y+3,box-16,gold);
 }
 @SubscribeEvent public static void render(RenderGuiEvent.Post e){
  var mc=Minecraft.m_91087_();
  if(!ClientHud.visible(mc))return;
  var overlay=new PactOverlay(e.getGuiGraphics(),mc.f_91062_);
  long now=System.nanoTime();var f=PactWire.lines;
  if(now-PactWire.received<=7000000000L&&f.length>=16){
   overlay.customFood=PactBattleHud.food(mc,e.getGuiGraphics());overlay.draw(f);
  }
  overlay.skillNotice(PactWire.skillPulse.notice(now));
 }
}
