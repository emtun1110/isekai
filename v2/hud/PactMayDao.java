package vn.isekai;

/** Paint only: the original SmartDesk still owns every click and server command. */
final class PactMayDao {
 static final int jade=0xff83e6c2, gold=0xffffd998, white=0xffe8f7f1, dim=0xffafc4ca;
 static final int ink=0xff111c28, line=0xff355260, soft=0xff16323a;
 static void header(SmartDesk d,String text,int x,int y,int w,int color){
  if(d.kind==0&&HudLink.current!=null&&x==d.x+29&&y==d.y+8){
   int tab=Lantern.state(d).tab;
   boolean market=tab>=8&&tab<=10;
   text=d.w>=340?(market?"CỬA HÀNG VẠN BẢO":"MÂY ĐÀO • BẢNG HÀNH TRÌNH"):(market?"VẠN BẢO":"MÂY ĐÀO");
   color=white;
  }
  d.label(text,x,y,w,color);
 }
 static void status(SmartDesk d,String message,int accent){
  int x=d.x+9,y=d.y+48,w=d.w-18;
  d.box(x,y,w,18,soft);
  d.box(x,y,2,18,accent);
  if(d.w>=345){
   d.label("TRẠNG THÁI",x+7,y+5,62,jade);
   d.label(message,x+76,y+5,w-82,white);
  }else d.label(message,x+7,y+5,w-14,white);
 }
 static String detail(String command,String original,int width){
  if(width<132)return original;
  return switch(command){
   case "~solo"->"Xem phần chuẩn bị trước khi vào";
   case "!team"->original.startsWith("Nhóm")?"Tìm nhóm 2–5 người":original;
   case "scmap"->"Xem quái, địa hình và thử thách";
   case "~8"->"Xem đồ, vé và rương trước khi mua";
   case "qua"->"Chừa ô trống để nhận thưởng";
   default->original;
  };
 }
 static void tile(SmartDesk d,Lantern.State state,int index,String cmd,String title,String sub,int tint,String hint){
  int w=(d.w-24)/2,x=d.x+9+index%2*(w+6),y=d.y+71+index/2*35;
  if(w<57){Style.tile(d,state,index,cmd,title,sub,tint,hint);return;}
  d.button(cmd,"",x,y,w,31,cmd.equals(state.focus)?jade:tint,-1,false);
  boolean hover=Lantern.hot(d,x,y,w,31),focus=cmd.equals(state.focus);
  if(hover)state.hint=hint;
  int accent=focus?jade:tint;
  d.box(x,y,w,31,focus||hover?accent:line);
  d.box(x+1,y+1,w-2,29,focus?0xff153b3d:hover?0xff223745:ink);
  d.box(x+1,y+5,2,21,accent);
  int icon=Style.icon(cmd);
  if(icon>=0)Style.glyph(d,icon,x+7,y+11,accent,1);
  d.label(title,x+21,y+5,w-32,white);
  d.label(detail(cmd,sub,w),x+21,y+18,w-27,focus?jade:dim);
  if(w>=95)d.label("›",x+w-10,y+5,8,focus?jade:dim);
 }
 static void homeLabel(SmartDesk d,String text,int x,int y,int w,int color){
  Lantern.State s=Lantern.state(d);
  HudLink.Frame f=HudLink.current;
  if(f==null||y!=d.y+187||x!=d.x+15||!s.confirm.isEmpty()){d.label(text,x,y,w,color);return;}
  if(s.tab==8){shop(d,s);return;}
  if(s.tab==9){catalogue(d,s);return;}
  if(s.tab!=0||!f.floor().isBlank()){d.label(text,x,y,w,color);return;}
  for(SmartDesk.Hot hot:d.zones){
   if(!hot.inside(d.mouseX,d.mouseY))continue;
   switch(hot.cmd()){
    case "~solo"->help(d,"VÀO SOLO","Chơi một mình. Chỉ vào tháp sau khi xác nhận.");
    case "!team"->help(d,"GHÉP ĐỘI",f.group().waiting()>0?"Xem hàng chờ. Vào phòng rồi bấm Sẵn sàng.":"Tìm nhóm 2–5 người. Vào phòng rồi bấm Sẵn sàng.");
    case "scmap"->help(d,"XEM TẦNG KẾ","Xem quái và địa hình trước; không vào trận.");
    case "~8"->help(d,"CỬA HÀNG","Xem món và giá. Chỉ trừ xu khi xác nhận mua.");
    case "nv"->help(d,"ỦY THÁC","Xem mốc leo tháp. Đủ mốc mới nhận thưởng.");
    case "qua"->help(d,"NHẬN ĐỒ THÁP","Chừa ô trống; nhận đồ ở thế giới chính khi sinh tồn.");
    default -> {d.label(text,x,y,w,color);return;}
   }
   return;
  }
  help(d,"XEM CHỨC NĂNG","Rê chuột lên một ô để xem nút đó làm gì.");
 }
 static final String[] SHOP_TITLE={"Danh mục mua","Vòng quay","Vé hằng ngày","Dùng thẻ","Mở rương","Kho quà","Chợ đen","Đăng giá ký gửi","Gian đặc biệt","Rèn đồ","Chợ & ví","Nông sản","Thế giới","Quản lý ký gửi","Quầy cũ"};
 static final String[] SHOP_ACTION={"Tìm món • mua theo lô","Xem vé và tỷ lệ","Nhận hoặc đổi vé","Trang bị • kỹ năng","Gỗ • bạc • sao","Xem đồ đang giữ","Ưu đãi theo phiên","Đăng món đang cầm","Nghề • thú • bang","Gia cố trang bị","Tiền và giao dịch","Bán nông sản","Sự kiện và điểm đến","Xem món đã đăng","Sáu quầy gốc"};
 static void shopLabelAt(SmartDesk d,String text,int x,int y,int w,int color){
  if(Lantern.state(d).tab==8){
   for(int i=0;i<Boutique.labels.length&&i<SHOP_TITLE.length;i++){
    if(!text.equals(Boutique.labels[i]))continue;
    shopLabel(d,SHOP_TITLE[i],x,y-4,w,white);
    shopLabel(d,SHOP_ACTION[i],x,y+6,w,dim);
    return;
   }
  }
  d.label(text,x,y,w,color);
 }
 static void shop(SmartDesk d,Lantern.State s){
  int selected=-1;
  for(var hot:d.zones)if(hot.inside(d.mouseX,d.mouseY)){
   for(int i=0;i<Boutique.cmd.length&&i<SHOP_TITLE.length;i++)if(Boutique.cmd[i].equals(hot.cmd()))selected=i;
  }
  if(selected<0){help(d,"VẠN BẢO","Rê chuột lên một ô để biết sẽ mở mục nào.");dailyButton(d);return;}
  String hint=switch(selected){
   case 0->"Xem số lượng mỗi lô và giá; chưa trừ xu.";
   case 7->"Đăng giá món đang cầm. Xem trước rồi mới xác nhận.";
   case 13->"Xem chợ và quản lý món đã đăng, không đăng món mới.";
   default->Boutique.tips[selected];
  };
  help(d,SHOP_TITLE[selected].toUpperCase(java.util.Locale.ROOT),hint);
  dailyButton(d);
 }
 static void dailyButton(SmartDesk d){
  int yButton=d.y+180;
  int wButton=Math.min(122,Math.max(80,d.w/3));
  int xButton=d.x+d.w-70-wButton;
  if(d.zones.stream().noneMatch(h->h.x()<xButton+wButton && h.x()+h.w()>xButton && h.y()<yButton+22 && h.y()+h.h()>yButton)){
   d.button("vbdaily","Ưu đãi hôm nay",xButton,yButton,wButton,22,gold,-1,true);
  }
 }
 static void row(SmartDesk d,String cmd,String label,int x,int y,int w,int h,int tint,int old,boolean state){
  if(!dailyIcon(d,cmd,label,x,y,w,h))Cards.row(d,cmd,label,x,y,w,h,tint,old,state);
 }
 static boolean dailyIcon(SmartDesk d,String cmd,String label,int x,int y,int w,int h){
  if(!cmd.matches("vbdailyi[0-9]{1,3}")||w<36||h<19)return false;
  int id=Integer.parseInt(cmd.substring(8));
  if(id>=Catalog.ALL.length)return false;
  var stack=Boutique.pictures.computeIfAbsent(id,
      n->new net.minecraft.world.item.ItemStack(Economy.item(Catalog.ALL[n].key()),1));
  if(stack.m_41619_())return false;
  d.button(cmd,"",x,y,w,h,jade,-1,false);
  boolean hot=Lantern.hot(d,x,y,w,h);
  d.box(x,y,w,h,hot?soft:ink);
  d.box(x,y+2,2,h-4,jade);
  int split=label.lastIndexOf(" • ");
  d.label(split<0?label:label.substring(0,split),x+30,y+2,w-34,white);
  if(split>=0)d.label(label.substring(split+3),x+30,y+12,w-34,gold);
  d.gui.m_280480_(stack,x+7,y+3);return true;
 }
 static void shopLabel(SmartDesk d,String text,int x,int y,int w,int color){
  final float scale=.94f;
  var font=d.surface.font();
  String label=java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFC);
  int limit=(int)(w/scale);
  if(font.m_92895_(label)>limit){
   int n=label.length();
   while(n>0&&font.m_92895_(label.substring(0,n)+"…")>limit)n=label.offsetByCodePoints(n,-1);
   label=label.substring(0,n).stripTrailing()+"…";
  }
  var pose=d.gui.m_280168_();
  pose.m_85836_();
  try{
   pose.m_85837_(x,y,0);
   pose.m_85841_(scale,scale,1);
   d.gui.m_280056_(font,label,0,0,color,false);
  }finally{pose.m_85849_();}
 }
 static void catalogue(SmartDesk d,Lantern.State s){
  var view=Boutique.view(d);
  help(d,view.sell?"THU MUA • GIÁ BÁN":"DANH MỤC • GIÁ MỖI LÔ",s.hint);
 }
 static void help(SmartDesk d,String head,String desc){
  int x=d.x+9,y=d.y+180,w=d.w-74;
  if(Lantern.state(d).tab==8)w-=Math.min(122,Math.max(80,d.w/3))+6;
  d.box(x,y,w,23,ink);
  d.box(x,y+2,2,19,jade);
  d.label(head,x+7,y+2,w-14,jade);
  d.label(desc,x+7,y+12,w-14,white);
 }
}
