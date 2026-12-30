package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Rows35.*;
class Detail35 {
 Studio32 s;boolean gear;int mx,my,hit;Royal u;
 Detail35(Studio32 parent,int row){s=parent;gear=row==8;}
 void button(int id,int x,int y,int w,String title,int c){
 boolean over=mx>=x&&mx<x+w&&my>=y&&my<y+19;if(over)hit=id;
 if(u.g!=null){u.box(x,y,w,19,over?0xff345575:0xff1a314d);u.box(x,y,2,19,over?u.A:c==M?M:0xff48627a);u.t(title,x+5,y+5,over?W:c,w-8);}}
 void opt(int id,int y,String text,String key,int def){boolean en=yes(key,def);button(id,205,y,193,text+"   "+(en?"Bật":"Tắt"),en?M:D);}
 int layout(Royal screen,int x,int y){
 u=screen;hit=-1;int id=gear?8:1;float z=Math.min(1f,Math.min((u.w-8)/408f,(u.h-8)/248f));float l=(u.w-408*z)/2,t=(u.h-248*z)/2;
 mx=(int)Math.floor((x-l)/z);my=(int)Math.floor((y-t)/z);
 if(u.g!=null){u.box(0,0,u.w,u.h,0xe5050e1f);u.push(l,t,z);u.box(0,0,408,248,0xff0b192e);Trim33.rim(u.g,0,0,408,248,Trim33.edge);}
 button(1,10,9,92,"Độ bền",gear?u.A:D);button(2,105,9,93,"Hành trình",gear?D:u.A);
 button(3,205,9,93,val("off"+id,0)==0?"Đang hiện":"Đang ẩn",val("off"+id,0)==0?M:R);
 button(4,301,9,97,"Nền "+val("own"+id,val("alpha",88))+"%",W);
 if(gear){
 if(u.g!=null)u.t("Chọn món     •     Đổi thứ tự",11,37,u.A,185);
 for(int i=0;i<6;i++){int row=slot(i),y0=52+i*22;boolean shown=yes("wear.show"+row,1);
 button(20+i,10,y0,134,names[row]+(shown?"   Bật":"   Tắt"),shown?M:D);
 button(30+i,147,y0,24,"↑",i==0?D:W);button(40+i,174,y0,24,"↓",i==5?D:W);}
 button(5,205,36,193,"Bố cục   "+(vertical()?"Dọc":"Ngang"),W);
 button(6,205,58,193,"Kiểu   "+styles[style()],W);
 opt(7,80,"Chỉ hiện món đã hao","wear.used",0);
 button(8,205,102,193,"Cảnh báo vàng   "+val("wear.yellow",20)+"%",u.A);
 button(9,205,124,193,"Cảnh báo đỏ   "+val("wear.red",10)+"%",R);
 if(u.g!=null){u.t("Trái tăng • Phải giảm 5%",209,151,D,185);u.t("Đỏ luôn thấp hơn vàng",209,166,D,185);}
 }else{
 if(u.g!=null){u.t("XEM TRƯỚC",11,38,u.A,182);u.push(11,51,1f);if(Nav36.get()==null){u.card(0,0,182,40,0xff152943);u.t("Chưa nhận nhiệm vụ",6,7,D,170);u.t("Ping hoạt động độc lập",6,22,M,170);}else journey(u,0xff152943);u.pop();
 }
 if(Nav36.get()!=null)button(16,10,103,188,pinned().isBlank()?"Ghim mục tiêu hiện tại":"Bỏ ghim   "+pinned(),M);
 if(u.g!=null)u.t("Chỉ hiện nhiệm vụ đã nhận",12,130,M,185);
 button(52,10,147,188,"Tự dẫn đường   "+(yes("jour.auto",1)?"Bật":"Tắt"),M);
 button(53,10,169,188,"Mốc trong thế giới   "+(yes("jour.marker",1)?"Bật":"Tắt"),M);
 button(57,10,191,188,"Ping độc lập   "+(yes("jour.pings",1)?"Bật":"Tắt"),Ping39.cyan);
 opt(55,169,"Tọa độ","jour.xyz",0);
 opt(56,191,"Mốc Xaero","jour.map",1);
  opt(10,36,"Tên nhiệm vụ","jour.task",1);opt(11,58,"Tiến độ","jour.progress",1);opt(12,80,"Khoảng cách","jour.dist",1);opt(13,102,"Hướng đi","jour.dir",1);opt(14,124,"Thu gọn","jour.small",0);
 button(15,205,146,193,"Giao chiến   "+new String[]{"Giữ nguyên","Thu gọn","Tự ẩn"}[Math.floorMod(battle(),3)],u.A);}
 if(gear&&u.g!=null){u.t("Bấm Xong rồi Lưu trong Chỉnh HUD để giữ thay đổi.",11,194,D,385);}
 button(17,10,218,119,"Đặt lại mục này",u.A);button(18,132,218,110,"Hoàn tác",D);button(19,245,218,153,"Xong",M);
 if(u.g!=null)u.pop();return hit;}
 void toggle(String key,int d){put(key,1-val(key,d));}
 void action(int k,int btn){
 if(k<0)return;if(k==19){s.detail=null;return;}if(k==18){s.action(8);return;}
 if(k==1||k==2){gear=k==1;s.sel=gear?8:1;return;}
 int id=gear?8:1,step=btn==1?-1:1;s.mark();
 if(k==57){toggle("jour.pings",1);return;}if(k==56){toggle("jour.map",1);return;}if(k>=51){if(k==51)put("jour.priority",Math.floorMod(Nav36.priority()+step,3));else toggle(new String[]{"jour.auto","jour.marker","jour.empty","jour.xyz"}[k-52],k<=53?1:0);return;}
 if(k>=30){int pos=k%10,next=pos+(k>=40?1:-1);if(next>=0&&next<6){int old=slot(pos);put("wear.slot"+pos,slot(next));put("wear.slot"+next,old);}return;}
 if(k>=20){toggle("wear.show"+slot(k-20),1);return;}
 switch(k){
 case 3->toggle("off"+id,0);
 case 4->put("own"+id,30+Math.floorMod(val("own"+id,val("alpha",88))/10-3+step,8)*10);
 case 5->toggle("wear.vertical",0);
 case 6->put("wear.style",Math.floorMod(style()+step,5));
 case 7->toggle("wear.used",0);
 case 8->put("wear.yellow",Math.max(val("wear.red",10)+5,Math.min(100,val("wear.yellow",20)+5*step)));
 case 9->put("wear.red",Math.max(0,Math.min(val("wear.yellow",20)-5,val("wear.red",10)+5*step)));
 case 10,11,12,13,14->toggle(new String[]{"jour.task","jour.progress","jour.dist","jour.dir","jour.small"}[k-10],k==14?0:1);
 case 15->put("jour.combat",Math.floorMod(battle()+step,3));
 case 16->{if(pinned().isBlank()){cfg.setProperty(pinKey(),title());put("jour.task",1);}else cfg.remove(pinKey());}
 case 17->{String pre=get("slot",0)+".";cfg.keySet().removeIf(o->o.toString().startsWith(pre+(gear?"wear.":"jour.")));for(String key:new String[]{"off","own","s","x","y"})cfg.remove(pre+key+id);}
 }}
}
