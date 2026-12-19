package vn.isekai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactOverlay {
 static final int bg=0xd0101c2b,gold=0xffffd387,ice=0xff79e2da,paper=0xfff1f4fa;
 final GuiGraphics g;final Font font;
 PactOverlay(GuiGraphics g,Font f){this.g=g;font=f;}
 void rect(int x,int y,int w,int h,int c){if(w>0)g.m_280509_(x,y,x+w,y+h,c);}
 void label(String s,int x,int y,int w,int color){
  if(font.m_92895_(s)>w){while(!s.isEmpty()&&font.m_92895_(s+"…")>w)s=s.substring(0,s.length()-1);s+="…";}
  g.m_280056_(font,s,x,y,color,true);
 }
 void bar(int x,int y,int w,int percent,int c){rect(x,y,w,3,0xff344256);rect(x,y,w*Math.max(0,Math.min(100,percent))/100,3,c);}
 void draw(String[] f){
  int w=g.m_280182_(),h=g.m_280206_(),cell=Math.min(58,(w-10)/5),x=(w-5*cell)/2,y=h-90;
  if(w<240||h<170)return;
  rect(x,y,cell*5,39,bg);
  label("♥ "+f[0],x+3,y+2,cell*2-6,0xffff9189);
  label("✦ "+f[1],x+cell*2,y+2,cell-1,ice);
  label(f[2],x+cell*3,y+2,cell*2-2,gold);
  String[] hp=f[0].split("/");bar(x,y+12,cell*2,Integer.parseInt(hp[0])*100/Math.max(1,Integer.parseInt(hp[1])),0xffec646a);
  bar(x+cell*2+1,y+12,cell*3-1,Integer.parseInt(f[1]),0xff3eabea);
  for(int i=0;i<5;i++){
   int a=x+cell*i,t=Integer.parseInt(f[4+2*i]);
   rect(a+1,y+16,cell-2,22,t==0?0xff19504e:0xff223348);
   label(PactKeys.binding(i)+" "+(t<0?"·":t==0?"✓":t+"s"),a+4,y+18,cell-5,t==0?ice:gold);
   label(f[3+2*i],a+4,y+28,cell-5,paper);
  }
  if(!f[13].isEmpty()){rect(x,y-12,cell*5,12,bg);label(f[13],x+3,y-10,cell*5-6,gold);}
  if(!f[14].isEmpty()){rect(x,4,cell*5,16,bg);label(f[14],x+4,6,cell*5-6,paper);bar(x,16,cell*5,Integer.parseInt(f[15]),0xffda5367);}
  int members=(f.length-16)/2;
  boolean compact=22+members*17>y-13;
  int width=Math.min(152,w/2-6),height=compact?15:17;
  int rows=compact?(members+1)/2:members;
  int top=y-13-rows*height;
  for(int i=16;i+1<f.length;i+=2){
   int slot=(i-16)/2;
   int left=compact&&slot%2==1?w-width-3:3;
   int row=top+(compact?slot/2:slot)*height;
   int t=Integer.parseInt(f[i+1]);rect(left,row,width,height-1,bg);
   label(f[i],left+3,row+1,width-33,paper);label(t<0?-t+"s":t+"%",left+width-27,row+1,27,t<0?0xffff655e:ice);
   bar(left+2,row+height-5,width-4,t<0?-t*100/15:t,t<0?0xffff655e:ice);
  }
 }
 @SubscribeEvent public static void render(RenderGuiEvent.Post e){
  if(System.nanoTime()-PactWire.received>7000000000L)return;
  var f=PactWire.lines;var mc=Minecraft.m_91087_();
  if(f.length>=16&&ClientHud.visible(mc))new PactOverlay(e.getGuiGraphics(),mc.f_91062_).draw(f);
 }
}
