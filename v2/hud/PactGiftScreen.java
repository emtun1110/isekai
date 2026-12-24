package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
final class PactGiftScreen extends Screen {
 static final String ENTRY="@giftcode3";
 static int serial;
 final Screen parent;
 PactGiftUi.Layout layout;
 EditBox code;String draft="",notice="Nhập mã để nhận quà",state="Đang tải hộp thư...";
 int waiting;long expires;
 PactGiftScreen(Screen parent){super(Component.m_237113_("Giftcode • Quà tặng"));this.parent=parent;}
 static void open(Screen parent){Minecraft.m_91087_().m_91152_(new PactGiftScreen(parent));}
 @Override protected void m_7856_(){
  layout=PactGiftUi.layout(f_96543_,f_96544_);var b=layout;int x=b.x()+10,w=b.w()-20;
  code=new EditBox(f_96547_,x,b.inputY(),w,18,Component.m_237113_("Nhập mã giftcode"));
  code.m_94199_(48);code.m_94153_(v->v.matches("[A-Za-z0-9_-]{0,48}"));code.m_94144_(draft);code.m_94151_(v->draft=v);
  m_142416_(code);m_264313_(code);
  int half=(w-5)/2;
  m_142416_(Button.m_253074_(Component.m_237113_("Nhận quà"),a->request(1)).m_252987_(x,b.buttonsY(),half,20).m_253136_());
  m_142416_(Button.m_253074_(Component.m_237113_("Lấy quà từ thư"),a->request(2)).m_252987_(x+half+5,b.buttonsY(),w-half-5,20).m_253136_());
  m_142416_(Button.m_253074_(Component.m_237113_("‹ Quay lại"),a->m_7379_()).m_252987_(x,b.backY(),half,20).m_253136_());
  m_142416_(Button.m_253074_(Component.m_237113_("Làm mới"),a->request(0)).m_252987_(x+half+5,b.backY(),w-half-5,20).m_253136_());
  if(waiting==0)request(0);
 }
 void request(int op){
  if(waiting!=0)return;
  String value=op==1?draft.strip():"";
  var req=new PactGiftUi.Request(op,serial=serial==Integer.MAX_VALUE?1:serial+1,value);
  if(!req.valid()){notice="Nhập mã hợp lệ trước khi nhận.";return;}
  if(PactWire.channel==null||Minecraft.m_91087_().m_91403_()==null){notice="Chưa kết nối máy chủ.";return;}
  waiting=req.serial();expires=System.nanoTime()+7_000_000_000L;notice="Đang xử lý…";
  PactWire.channel.sendToServer(req);
 }
 static void receive(String text){
  if(!(Minecraft.m_91087_().f_91080_ instanceof PactGiftScreen s))return;
  String[] fields=text.split("\\|",3);if(fields.length!=3)return;
  try{if(Integer.parseInt(fields[0])!=s.waiting)return;}catch(NumberFormatException e){return;}
  s.waiting=0;s.notice=fields[1];s.state=fields[2];
  if(s.notice.startsWith("Đã nhận "))s.code.m_94144_("");
 }
 @Override public void m_86600_(){if(code!=null)code.m_94120_();if(waiting!=0&&System.nanoTime()>expires){waiting=0;notice="Chưa nhận phản hồi. Thử lại.";} }
 @Override public boolean m_7933_(int key,int scan,int mods){if(key==257||key==335){request(1);return true;}return super.m_7933_(key,scan,mods);}
 @Override public void m_7379_(){Minecraft.m_91087_().m_91152_(parent);}
 @Override public boolean m_7043_(){return false;}
 @Override public void m_88315_(GuiGraphics g,int mx,int my,float delta){
  var p=new PactOverlay(g,f_96547_);var b=layout;if(b==null)return;
  p.rect(0,0,f_96543_,f_96544_,0xb0000000);
  p.rect(b.x(),b.y(),b.w(),b.h(),0xffbb905b);p.rect(b.x()+1,b.y()+1,b.w()-2,b.h()-2,0xff171b32);
  p.label("✦ GIFT CODE • QUÀ TẶNG",b.x()+10,b.y()+9,b.w()-20,0xffffd387);
  p.label("Mã sự kiện • chỉ nhận một lần",b.x()+10,b.y()+22,b.w()-20,0xffa5b3ce);
  p.rect(b.x()+7,b.statusY()-2,b.w()-14,Math.max(1,b.backY()-b.statusY()-6),0xff232844);
  int y=b.statusY(),end=b.backY()-7;
  for(String line:PactTowerMenu.wrap(notice,b.w()-24,f_96547_::m_92895_)){
   if(y+9>end)break;p.label(line,b.x()+12,y,b.w()-24,notice.startsWith("Đã nhận")?0xff83e2b2:0xffffd387);y+=10;
  }
  y+=3;
  for(String line:PactTowerMenu.wrap(state,b.w()-24,f_96547_::m_92895_)){
   if(y+9>end)break;p.label(line,b.x()+12,y,b.w()-24,0xfff1f4fa);y+=10;
  }
  super.m_88315_(g,mx,my,delta);
 }
}
