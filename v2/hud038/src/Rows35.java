package vn.isekai;
import static vn.isekai.Royal.*;
import java.util.*;
import java.util.regex.*;
import net.minecraft.world.item.ItemStack;
class Rows35 {
 static final String[] names={"Tay chính","Tay phụ","Mũ","Áo","Quần","Giày"};
 static final String[] styles={"% + thanh","Số + thanh","Phần trăm","Số thực","Chỉ thanh"};
 static boolean yes(String k,int d){return val(k,d)!=0;}
 static int slot(int pos){return Math.floorMod(val("wear.slot"+pos,pos),6);}
 static ItemStack item(int id){return mc().f_91074_.m_6844_(Profile34.slots[id]);}
 static boolean eligible(int id){var v=item(id);return yes("wear.show"+id,1)&&v.m_41763_()&&(!yes("wear.used",0)||v.m_41773_()>0);}
 static int total(){int n=0;for(int i=0;i<6;i++)if(eligible(i))n++;return n;}
 static boolean vertical(){return yes("wear.vertical",0);}
 static int style(){return Math.floorMod(val("wear.style",0),5);}
 static boolean numeric(){return style()==1||style()==3;}
 static int columns(){return vertical()?1:numeric()?3:6;}
 static int gh(){return vertical()?122:numeric()?62:31;}
 static int gw(){return vertical()?108:182;}
 static void wear(Royal u,int bg){
 if(total()==0)return;
 int col=columns(),w=gw(),h=gh(),cell=(w-2)/col,j=0;boolean vert=vertical();
 Trim33.glass(u,0,0,w,h,bg);
 for(int k=0;k<6;k++){
 int id=slot(k);if(!eligible(id)){
  int sx=1+k%col*cell,sy=1+k/col*(vert?20:30);
  u.box(sx+cell/2-3,sy+(vert?9:13),6,1,0xff40546c);j++;continue;
 }var it=item(id);
 int max=it.m_41776_(),left=Math.max(0,max-it.m_41773_()),pc=(int)(100L*left/max);
 boolean low=pc<=val("wear.red",10);
 boolean critical=low&&pc<=5;int c=critical?0xffff4d64:low?0xffff8759:pc<=val("wear.yellow",20)?u.A:M;
 int x=1+j%col*cell,y=1+j/col*(vert?20:30);j++;
 if(pc<=val("wear.yellow",20)){u.box(x+1,y,cell-2,vert?19:28,critical?0x59ac163d:low?0x38dd5932:0x27ffbe45);u.box(x+2,y,cell-4,1,c);}
 if(x>1)u.box(x,y+2,1,26,0xff38536b);
 boolean big=vert||col==1;boolean slim=col>3||numeric()&&!vert;
 int ix=slim?x+(cell-16)/2:x+3;
 u.g.m_280480_(it,ix,y+(slim?0:vert?1:4));
 if(low)u.t(critical?"!!":"!",x+1,y+2,c,10);
 String value=numeric()?left+"/"+max:pc+"%";
 if(big&&!vert){u.t(it.m_41786_().getString(),x+24,y+3,W,149);if(style()!=4)u.t(value,x+24,y+14,c,150);}
 else if(style()!=4){float z=slim?.84f:1f;if(numeric()&&u.font.m_92895_(value)*z>cell-3)value=""+left;
 int room=(int)((slim?cell-3:cell-23)/z);u.push(slim?x+cell*.5f:x+21,slim?y+16:y+(vert?5:8),z);u.t(value,slim?-Math.min(room,u.font.m_92895_(value))/2:0,0,c,room);u.pop();}
 else if(big)u.t(names[id],x+22,y+4,W,cell-26);
 if(style()<2||style()==4)u.bar(x+3,y+(vert?17:25),cell-6,2,left,max,c);
 }}
 static final Pattern progress=Pattern.compile("([0-9]+)\\s*/\\s*([0-9]+)");
 static String pinKey(){return get("slot",0)+".jour.pin";}
 static String pinned(){String saved=cfg.getProperty(pinKey(),"");var n=Nav36.get();return n!=null&&saved.equals(n.name)?saved:"";}
 static String notice(){
 String s=at(wire(),13);if(s.startsWith("G "))s=s.contains(" • ")?s.substring(s.indexOf(" • ")+3):"";return s;}
 static String title(){var n=Nav36.get();if(n!=null)return n.name;var q=HudLink.current;String s=notice();Matcher m=progress.matcher(s);
 if(m.find())return s.substring(0,m.start()).trim().replaceAll("[•·]$","").trim();
 if(!s.isBlank())return s;
 if(q!=null&&q.goal()>0)return "Nhiệm vụ "+q.quest();
 return free()?"Chọn nghề":"Khám phá";}
 static String progressText(){var n=Nav36.get();if(n!=null)return n.done+"/"+n.goal;String s=notice();Matcher m=progress.matcher(s);if(m.find())return s.substring(m.start());
 var q=HudLink.current;if(q!=null&&q.goal()>0)return q.done()+"/"+q.goal();return free()?"Mở kỹ năng":field(0);}
 static boolean fight(){var p=mc().f_91074_;return p!=null&&(PactBattleHud.bossActive(HudLink.current)||!at(wire(),14).isBlank()||p.f_20916_>0||mc().f_91076_ instanceof net.minecraft.world.entity.monster.Enemy);}
 static int battle(){return val("jour.combat",val("auto",1)==1?2:0);}
 static boolean noJourney(){return val("off1",0)>0||Nav36.get()==null||battle()==2&&fight();}
 static boolean hidden(){return !Ping39.live()&&noJourney();}
 static boolean compact(){return yes("jour.small",0)||battle()==1&&fight();}
 static String nav(){return Nav36.direction();}
 static String objective(){
 String now=title(),pin=pinned();boolean fixed=!pin.isBlank();
 String a=yes("jour.task",1)?(fixed?"★ "+pin:now):"";
 String b=yes("jour.progress",1)&&(!fixed||pin.equals(now))?progressText():"";
 return a+(a.isBlank()||b.isBlank()?"":" • ")+b;}
 static boolean onlyPing(){return Ping39.live()&&noJourney();}
 static int mainH(){return onlyPing()?0:compact()?18:nav().isBlank()||objective().isBlank()?32:49;}
 static int jh(){int reserved=yes("jour.small",0)?18:49;return reserved+(Ping39.live()?Ping39.size()+3:0);}
 static void routeLine(Royal u,String d,int x,int y,int color,int width){
 int i=java.util.Arrays.asList(Nav36.arrows).indexOf(d.substring(0,1));
 if(i>=0){
 var pose=u.g.m_280168_();pose.m_85836_();
 try{pose.m_85837_(x+5,y+4,0);pose.m_252781_(new org.joml.Quaternionf().rotateZ((float)(i*Math.PI/4)));
 u.box(-1,-4,2,9,color);for(int j=1;j<=3;j++){u.box(-1-j,j-4,2,2,color);u.box(j-1,j-4,2,2,color);}
 }finally{pose.m_85849_();}
 x+=13;width-=13;d=d.substring(1).trim();}
 u.t(d,x,y,color,width);}
 static void journey(Royal u,int bg){
 if(Nav36.get()==null&&!Ping39.live())return;int h=mainH();if(h==0)return;
 String a=objective(),d=nav();
 Trim33.glass(u,0,0,182,h,bg);
 if(compact()){routeLine(u,d.isBlank()?a.isBlank()?"Hành trình":a:d,7,5,u.A,168);return;}
 Trim33.icon(u,3,6,4,u.A);u.t("Hành trình",20,5,u.A,71);
 String key=Ping39.key(),menu=PactKeys.menuBinding()+" Sổ";
 int bw=Math.min(43,u.font.m_92895_(menu));
 if(!key.isBlank())u.t(key+" Ping",95,5,Ping39.cyan,76-bw);
 u.t(menu,175-bw,5,D,bw);
 var n=Nav36.get();
 if(n!=null&&yes("jour.progress",1)&&(pinned().isBlank()||pinned().equals(n.name))){
 String count=n.done+"/"+n.goal;int w=u.font.m_92895_(count);
 u.box(170-w,16,w+10,12,0xff1b4051);
 u.t(yes("jour.task",1)?(pinned().isBlank()?"":"★ ")+n.name:"Tiến độ",7,18,W,160-w);
 Ping39.right(u,count,175,18,M);
 u.bar(7,29,168,2,n.done,n.goal,u.A);
 }else if(!a.isBlank())u.t(a,7,18,W,168);
 if(!d.isBlank()){int y=a.isBlank()?16:33;u.box(3,y,176,14,0xff152c47);Ping39.route(u,d,y+3,Trail32.active()?Ping39.cyan:M);}
 if(a.isBlank()&&d.isBlank())u.t("Mở Sổ để xem nhiệm vụ",7,18,D,168);}
}
