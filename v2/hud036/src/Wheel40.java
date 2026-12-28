package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Signal40.*;
import net.minecraft.client.gui.GuiGraphics;
class Wheel40 extends net.minecraft.client.gui.screens.Screen {
 static long start;
 static boolean focused(){return org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(mc().m_91268_().m_85439_(),org.lwjgl.glfw.GLFW.GLFW_FOCUSED)!=0;}
 static void press(){if(start==0&&mc().f_91080_==null)start=System.nanoTime();}
 static void update(){
 if(start==0)return;
 if(mc().f_91074_==null||mc().f_91080_!=null||!focused()){start=0;return;}
 if(!PactKeys.keys[11].m_90857_()){start=0;PactWire.requestMapPing();return;}
 if(System.nanoTime()-start>=220000000L){start=0;mc().m_91152_(new Wheel40());}}
 Wheel40(){super(net.minecraft.network.chat.Component.m_237113_("Ping tổ đội"));}
 public boolean m_7043_(){return false;}
 int selected;
 boolean sent;
 void finish(){
 if(sent||mc().f_91080_!=this)return;sent=true;
 if(selected>0&&focused()&&mc().f_91074_!=null&&PactWire.channel!=null)PactWire.channel.sendToServer(new Signal40(selected));
 mc().m_91152_(null);}
 public boolean m_7920_(int k,int scan,int mods){if(PactKeys.keys[11].m_90832_(k,scan)){finish();return true;}return false;}
 public boolean m_6348_(double x,double y,int b){if(PactKeys.keys[11].m_90830_(b)){finish();return true;}return false;}
 public void m_86600_(){if(!focused()||mc().f_91074_==null)mc().m_91152_(null);}
 static final String[][] icons={{},{"......##......",".....####.....",".....####.....","....######....","....##..##....","...###..###...","...###..###...","..####..####..","..####..####..",".############.",".#####..#####.","######..######","##############"},
 {"......##......",".....####.....","....######....",".....####.....","......##......",".##........##.","###...##...###","###..####..###",".##..####..##.","......##......","....######....","...########...","...########..."},
 {".....####.....",".....####.....",".....####.....",".....####.....",".############.","##############","##############",".############.",".....####.....",".....####.....",".....####.....",".....####....."},
 {"......##......","....######....","..####..####..","####......####","..####..####..","##..######..##","####..##..####","##.##.##.##.##","##....##....##",".##...##...##.","..###.##.###..","....######....","......##......"}};
 static void center(Royal u,String text,int x,int y,int c){int w=u.font.m_92895_(text);u.t(text,x-w/2,y,c,w+2);}
 static int sector(int x,int y){return Math.abs(y)>=Math.abs(x)?(y<0?1:3):(x<0?4:2);}
 static int pixel(int x,int y,int sel){
 int q=x*x+y*y;if(q>114*114)return 0;
 if(q<29*29)return q>=27*27?0xffad9769:0xfa0c1b30;
 if(q<32*32)return 0;
 int i=sector(x,y);boolean hot=i==sel;
 if(Math.abs(Math.abs(x)-Math.abs(y))<3)return 0;
 if(q>=111*111||q<=34*34)return hot?colors[i]:0xffac976f;
 if(q>=108*108)return hot?0xfff9df9e:0xff1b3248;
 if(hot)return new int[]{0,0xf8652639,0xf51b534e,0xf5264571,0xf5664720}[i];
 return 0xf2102138;}
 public void m_88315_(GuiGraphics g,int mx,int my,float partial){
 var u=new Royal(g);float z=Math.min(1.08f,Math.min((u.h-62)/268f,(u.w-8)/280f));
 int x=(int)((mx-u.w/2)/z),y=(int)((my-(u.h/2-12))/z);
 selected=Math.hypot(x,y)<26?0:sector(x,y);
 u.box(0,0,u.w,u.h,0x58030c1b);u.push(u.w/2,u.h/2-12,z);
 for(int j=-114;j<=114;j++){int a=-115,c=0;for(int k=-114;k<=115;k++){int v=pixel(k,j,selected);if(v!=c){if(c!=0)u.box(a,j,k-a,1,c);a=k;c=v;}}}
 for(int i=1;i<=4;i++){
 int xx=i==2?72:i==4?-72:0,yy=i==1?-72:i==3?72:0;int col=colors[i];var shape=icons[i];
 for(int j=0;j<shape.length;j++)for(int k=0;k<14;k++)if(shape[j].charAt(k)=='#')u.box(xx-14+k*2,yy-23+j*2,2,2,col);
 center(u,labels[i],xx,yy+10,i==selected?0xffffffff:col);
 }
 center(u,"PING",0,-10,u.A);center(u,selected==0?"Hủy":"Thả "+Ping39.key(),0,4,colors[selected]);
 String hint="Rê chuột để chọn   •   Esc hủy";int w=u.font.m_92895_(hint);
 Trim33.glass(u,-w/2-8,120,w+16,18,0xf30a182a);center(u,hint,0,125,W);u.pop();}
}
