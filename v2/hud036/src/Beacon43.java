package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Ping39.*;
import org.joml.Vector4f;
import net.minecraftforge.client.event.RenderLevelStageEvent;
class Beacon43 {
 static float x,y;static double angle;static boolean ready,edge;
 static int meters;
 static void project(RenderLevelStageEvent e){
 ready=false;if(!live()||mc().f_91074_==null)return;
 var cam=e.getCamera().m_90583_();var p=mc().f_91074_;
 double a=ping.x()+.5,b=ping.y()+1,c=ping.z()+.5;
 if(watched!=null&&!subject.isEmpty()){
 var pos=watched.m_20318_(e.getPartialTick());
 a=pos.f_82479_;b=pos.f_82480_+watched.m_20206_()+.18;c=pos.f_82481_;
 }
 var v=new Vector4f((float)(a-cam.f_82479_),(float)(b-cam.f_82480_),(float)(c-cam.f_82481_),1);
 v.mul(e.getPoseStack().m_85850_().m_252922_()).mul(e.getProjectionMatrix());
 if(!v.isFinite())return;
 meters=(int)Math.round(Math.sqrt(Math.pow(ping.x()+.5-p.m_20185_(),2)+Math.pow(ping.z()+.5-p.m_20189_(),2)+Math.pow(ping.y()-p.m_20186_(),2)));
 float w=Math.max(v.w,.001f);x=(1+v.x/w)/2;y=(1-v.y/w)/2;
 edge=v.w<=0||x<0||x>1||y<0||y>1;
 angle=Math.atan2(v.w<=0?Math.max(.06,Math.abs(v.y)): -v.y,v.x*mc().m_91268_().m_85445_()/Math.max(1,mc().m_91268_().m_85446_()));
 ready=true;
 }
 static int clamp(int n,int l,int r){return Math.max(l,Math.min(r,n));}
 static void draw(Royal u){
 if(!ready||!live())return;
 int k=Signal40.type(ping.name()),color=Signal40.colors[k],dark=0xf20a1528;
 String sender=k==0?ping.name():ping.name().substring(3);
 if(sender.equals(mc().f_91074_.m_36316_().getName()))sender="Bạn";
 String title=subject.isEmpty()?Signal40.labels[k]:subject;
 String dist=meters+" m",sub=subject.isEmpty()?sender:Signal40.labels[k];
 String stat=subject.isEmpty()?(int)Math.ceil((end-System.nanoTime())/1e9)+"s":info;
 if(edge){
 int px=(int)(u.w*.5+Math.cos(angle)*u.w*.36),py=(int)(u.h*.5+Math.sin(angle)*u.h*.31);
 if(py<u.h*.45)px=clamp(px,115,Math.max(115,u.w-222));
 int width=32+u.font.m_92895_(dist);
 u.push(px-width/2,py-9,1);u.box(0,0,width,18,dark);u.box(0,17,width,1,color);
 var pose=u.g.m_280168_();pose.m_85836_();pose.m_85837_(10,9,0);pose.m_252781_(new org.joml.Quaternionf().rotateZ((float)(angle+Math.PI/2)));
 for(int j=0;j<9;j++)u.box(-j/2,j-5,j/2*2+1,1,color);pose.m_85849_();
 u.t(dist,22,5,W,width-23);u.pop();return;}
 int tx=Math.round(x*u.w),ty=Math.round(y*u.h);
 int width=clamp(40+Math.max(u.font.m_92895_(title)+u.font.m_92895_(dist),u.font.m_92895_(sub)+u.font.m_92895_(stat)),105,161);
 float scale=Math.min(1.06f,Math.min(u.w/430f,u.h/250f));
 int bw=Math.round(width*scale),bh=Math.round(29*scale);
 int l=clamp(tx-bw/2,4,u.w-bw-4),t=ty-bh-18;
 if(t<5)t=ty+22;
 if(t<u.h/2+13&&t+bh>u.h/2-13&&l<u.w/2+16&&l+bw>u.w/2-16)t=u.h/2-bh-17;
 if(t<102&&l<95)l=98;
 if(t<155&&l+bw>u.w-188)l=Math.max(4,u.w-191-bw);
 int ax=clamp(tx,l+9,l+bw-9),ay=t<ty?t+bh:t,sign=ty>ay?1:-1;
 int dy=ty-ay,dx=tx-ax,len=Math.max(1,Math.max(Math.abs(dx),Math.abs(dy)));
 for(int i=0;i<len-6;i++){int xx=ax+i*dx/len,yy=ay+i*dy/len;if(Math.abs(xx-u.w/2)>7||Math.abs(yy-u.h/2)>7)u.box(xx,yy,1,1,color);}
 int tip=ty-sign*5;if(Math.abs(tx-u.w/2)<9&&Math.abs(tip-u.h/2)<9)tip=u.h/2-11;
 for(int i=0;i<5;i++){u.box(tx-i-1,tip-i*sign,i*2+3,1,0xff081121);u.box(tx-i,tip-i*sign,i*2+1,1,color);}
 u.push(l,t,scale);
 u.box(2,2,width,29,0x66000000);u.box(0,0,width,29,dark);u.box(0,0,width,1,color);
 u.box(0,0,2,29,color);u.box(2,1,22,27,0x38000000|(color&0xffffff));
 if(k>0){var ico=Wheel40.icons[k];for(int j=0;j<ico.length;j++)for(int i=0;i<14;i++)if(ico[j].charAt(i)=='#')u.box(6+i,8+j,1,1,color);}
 else u.t("P",10,10,color,10);
 u.t(title,28,5,W,width-36-u.font.m_92895_(dist));right(u,dist,width-5,5,color);
 u.t(sub,28,16,color,width-36-u.font.m_92895_(stat));right(u,stat,width-5,16,W);
 double f=(end-System.nanoTime())/1e10;
 if(watched instanceof net.minecraft.world.entity.LivingEntity mob&&!subject.isEmpty())f=mob.m_21223_()/Math.max(1,mob.m_21233_());
 u.bar(2,27,width-2,2,f,1,color);u.pop();
 }
}
