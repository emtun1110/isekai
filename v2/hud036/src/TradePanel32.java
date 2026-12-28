package vn.isekai;
import java.util.*;
import static vn.isekai.Royal.*;
import static vn.isekai.PactIndex.*;
class TradePanel32{
 static boolean watch;static int last=-1,seconds;static long until;static String notice="";
 static String[] prev;static Deque<String> history=new ArrayDeque<>();static java.lang.ref.WeakReference<Object> player=new java.lang.ref.WeakReference<>(null);
 static void sample(){
 if(mc().f_91074_!=player.get()){player=new java.lang.ref.WeakReference<>(mc().f_91074_);history.clear();watch=false;last=-1;until=0;prev=null;}
 if(PactWire.profile==prev||PactWire.profile.length<3)return;
 prev=PactWire.profile;var fields=prev[2].split(" • ");if(fields.length<2)return;
 int bid=num(fields[0]),time=num(fields[1]);boolean changed=last!=bid||time>0&&seconds<=0||time<=0&&seconds>0;
 if(changed&&(time>0||seconds>0)){
 String row=time==0?"Phiên kết thúc • "+bid:bid+" Tinh sa • "+time+"s";
 history.addFirst(row);if(history.size()>10)history.removeLast();
 if(watch&&last>=0){notice="Đấu giá • "+row;until=System.currentTimeMillis()+5000;}}
 last=bid;seconds=time;}
 static String alert(){return until>System.currentTimeMillis()?notice:"";}
 static int priceOf(Entry e){int id=PactAtlasIcons.shopId(e);return id<0?-1:PactStore.goods[id].price();}
 static boolean shop(int tab){return tab>=30&&tab<=35||tab==39||tab==40||tab==42;}
 static String[] modes={"Mặc định","Giá tăng","Giá giảm","Đủ xu","Đã ghim"};
 static int wallet(){return num(at(at(PactWire.profile,1).split(" • "),2));}
 static void fill(PactAtlas a,String k){
 var list=a.shownRows;
 if(a.tab==22&&k.isBlank()){
 sample();list.add(0,entry(22,"@watch32",watch?"Tắt theo dõi giá":"Theo dõi giá trong phiên"));
 list.add(1,entry(22,"@order32",a.reverse32?"Giá cao trước":"Mới nhất trước"));
 var values=new ArrayList<>(history);
 if(a.reverse32)values.sort(Comparator.comparingInt((String s)->num(s.split(" ")[0])).reversed());
 for(int i=0;i<values.size();i++)list.add(entry(22,"@infoQuote"+i,"Đã thấy • "+values.get(i)));return;}
 if(!shop(a.tab))return;
 int sort=a.sort32;var pins=PactAtlas.pins();
 if(a.tab==30&&sort>0&&k.isEmpty())for(var row:all)if(priceOf(row)>=0&&!list.contains(row))list.add(row);
 if(!k.isEmpty())list.removeIf(e->priceOf(e)<0);
 if(sort>=1&&sort<=4){
 list.removeIf(e->priceOf(e)<0||sort==3&&priceOf(e)>wallet()||sort==4&&!pins.contains(e.cmd()));
 list.sort(Comparator.comparingInt(e->priceOf(e)*(sort==2?-1:1)));}
 list.add(0,entry(a.tab,"@sort32","Lọc • "+modes[sort]+"  ›"));
 if(list.size()==1)list.add(entry(a.tab,"@infoEmpty32","Không có mặt hàng phù hợp"));}
 static boolean action(PactAtlas a,String cmd){
 switch(cmd){case "@sort32"->a.sort32=(a.sort32+1)%modes.length;case "@watch32"->watch=!watch;case "@order32"->a.reverse32=!a.reverse32;default->{return false;}}
 a.page=0;a.cursor=-1;a.filter();return true;}
 static int max(int id){int cap=PactStore.goods[id].cap();int n=cap==0?64:cap;String s=PactStore.quotaText(PactWire.profile,id);if(s.startsWith("Còn "))n=num(s.split("/")[0]);while(n>0&&PactStore.total(id,n)>wallet())n--;return n;}
 static boolean buttons(PactAtlas a,PactOverlay p,int mx,int my){
 if(a.choice==null||!a.pending.isEmpty()||a.height<201)return false;int id=PactAtlasIcons.shopId(a.choice);if(id<0)return false;
 int y=a.top+122,w=(a.width-24)/5;int[] options={1,5,10,20,max(id)};
 for(int i=0;i<5;i++){
 int x=a.left+12+i*w;boolean hot=mx>=x&&mx<x+w-3&&my>=y&&my<y+18;
 boolean ok=options[i]>0&&options[i]<=options[4];
 if(p==null){if(hot){if(ok){a.value=""+options[i];a.error="";}return true;}}
 else{p.rect(x,y,w-3,18,hot&&ok?0xff3b6480:0xff1c344d);p.label((i==4?"Max ":"× ")+options[i],x+4,y+5,w-7,ok?M:D);}}
 if(p!=null){int q=num(a.value);if(q>0&&q<=64){int total=PactStore.total(id,q);p.label("Nhận "+q*PactStore.goods[id].qty()+" • Còn "+(wallet()-total)+" xu",a.left+12,y+23,a.width-24,total<=wallet()?W:R);}}
 return false;}
}
