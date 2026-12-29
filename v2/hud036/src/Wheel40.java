package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Signal40.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="isekai",value=net.minecraftforge.api.distmarker.Dist.CLIENT)
public class Wheel40 extends net.minecraft.client.gui.screens.Screen {
 static long start;
 // A cancelled wheel must consume repeats until focus and key-up are both observed.
 static boolean awaitingRelease;
 static boolean focused(){return org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(mc().m_91268_().m_85439_(),org.lwjgl.glfw.GLFW.GLFW_FOCUSED)!=0;}
 static void press(){if(!awaitingRelease&&focused()&&start==0&&mc().f_91080_==null)start=System.nanoTime();}
 static void update(){
 if(awaitingRelease){
  start=0;
  var key=PactKeys.keys[11];
  while(key.m_90859_()){}
  if(focused()&&!down(key)&&!key.m_90857_())awaitingRelease=false;
  return;
 }
 if(start==0)return;
 if(mc().f_91074_==null||mc().f_91080_!=null||!focused()){start=0;return;}
 if(!PactKeys.keys[11].m_90857_()){start=0;PactWire.requestMapPing();return;}
 if(System.nanoTime()-start>=220000000L){start=0;mc().m_91152_(new Wheel40());}}
 Wheel40(){super(net.minecraft.network.chat.Component.m_237113_("Ping tổ đội"));}
 public boolean m_7043_(){return false;}
 // Screen captures mouse selection, but movement is sampled only for this screen.
 // Respect current key bindings and Forge's vanilla sprint eligibility checks.
 static boolean down(net.minecraft.client.KeyMapping mapping){
  var key=mapping.getKey();int code=key.m_84873_();long window=mc().m_91268_().m_85439_();
  if(key.m_84874_().startsWith("key.mouse."))return code>=0&&code<=7&&org.lwjgl.glfw.GLFW.glfwGetMouseButton(window,code)==1;
  return code>=32&&code<=348&&org.lwjgl.glfw.GLFW.glfwGetKey(window,code)==1;
 }
 static float axis(boolean positive,boolean negative){return positive==negative?0:positive?1:-1;}
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void movement(net.minecraftforge.client.event.MovementInputUpdateEvent event){
  if(!(mc().f_91080_ instanceof Wheel40)||!focused()||mc().f_91074_!=event.getEntity())return;
  var o=mc().f_91066_;var i=event.getInput();
  i.f_108568_=down(o.f_92085_);i.f_108569_=down(o.f_92087_);
  i.f_108570_=down(o.f_92086_);i.f_108571_=down(o.f_92088_);
  i.f_108567_=axis(i.f_108568_,i.f_108569_);i.f_108566_=axis(i.f_108570_,i.f_108571_);
  i.f_108572_=down(o.f_92089_);i.f_108573_=down(o.f_92090_);
  if(i.f_108573_||mc().f_91074_.m_108635_()){i.f_108567_*=.3f;i.f_108566_*=.3f;}
  // Forge keyDown is false in a GUI for IN_GAME mappings even when
  // setDown(true). Temporarily enable only vanilla sprint, preserving
  // native hunger, collision, crouch, and movement eligibility logic.
  var wheel=(Wheel40)mc().f_91080_;
  if(wheel.sprintContext==null)wheel.sprintContext=o.f_92091_.getKeyConflictContext();
  o.f_92091_.setKeyConflictContext(KeyConflictContext.UNIVERSAL);
  o.f_92091_.m_7249_(down(o.f_92091_));
 }
 private IKeyConflictContext sprintContext;
 public void m_7861_(){
  start=0;
  awaitingRelease=!focused()||down(PactKeys.keys[11]);
  var sprint=mc().f_91066_.f_92091_;
  sprint.m_7249_(false);
  if(sprintContext!=null){sprint.setKeyConflictContext(sprintContext);sprintContext=null;}
  super.m_7861_();
 }
 int selected;
 boolean sent,releasePending;
 // GLFW can deliver synthetic releases during focus transitions.
 // Let the input dispatch finish before committing the selected ping.
 void release(){
  if(!focused()){sent=true;mc().m_91152_(null);return;}
  releasePending=true;
 }
 void finish(){
 if(sent||mc().f_91080_!=this)return;sent=true;
 if(selected>0&&focused()&&mc().f_91074_!=null&&PactWire.channel!=null)PactWire.channel.sendToServer(new Signal40(selected));
 mc().m_91152_(null);}
 public boolean m_7920_(int k,int scan,int mods){if(PactKeys.keys[11].m_90832_(k,scan)){release();return true;}return false;}
 public boolean m_6348_(double x,double y,int b){if(PactKeys.keys[11].m_90830_(b)){release();return true;}return false;}
 public void m_86600_(){if(!focused()||mc().f_91074_==null)mc().m_91152_(null);else if(down(PactKeys.keys[11]))releasePending=false;
 else if(releasePending)finish();else releasePending=true;}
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
