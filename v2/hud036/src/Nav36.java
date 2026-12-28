package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Rows35.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.Tags;
import java.util.*;
import org.joml.Vector4f;
import net.minecraftforge.client.event.RenderLevelStageEvent;
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="isekai",value=net.minecraftforge.api.distmarker.Dist.CLIENT)
public class Nav36 {
 static String[] priorities={"Nhiệm vụ chính","Nhiệm vụ phụ","Gần nhất"};
 static int priority(){return Math.floorMod(val("jour.priority",0),3);}
 static String[] arrows={"↑","↗","→","↘","↓","↙","←","↖"};
 static Nav36 current;
 String name,hint="Đang tìm mục tiêu…";int done,goal,rank;double x,y,z,d=Double.MAX_VALUE;boolean flat;
 Nav36(String s,int a,int b,int r){name=s;done=a;goal=b;rank=r;}
 void aim(double a,double b,double c,boolean horizontal){
 var p=mc().f_91074_;double dx=a-p.m_20185_(),dy=horizontal?0:b-p.m_20186_(),dz=c-p.m_20189_(),dist=Math.sqrt(dx*dx+dy*dy+dz*dz);
 if(dist<d){x=a;y=b;z=c;d=dist;flat=horizontal;}}
 void choose(){
 if(done>=goal)return;

 if(current==null||rank<current.rank||rank==current.rank&&d<current.d)current=this;
 }
 static final HashMap<Integer,BlockPos> spots=new HashMap<>(),next=new HashMap<>();
 static boolean oreTask;static int last=-1,cursor;static BlockPos center;
 static java.lang.ref.WeakReference<Object> world=new java.lang.ref.WeakReference<>(null);
 static void offer(int kind,BlockPos b){
 BlockPos was=next.get(kind);if(was==null||center.m_123331_(b)<center.m_123331_(was))next.put(kind,b.m_7949_());}
 static void scan(){
 var w=mc().f_91073_;var p=mc().f_91074_;
 BlockPos.MutableBlockPos b=new BlockPos.MutableBlockPos();
 for(int i=0;i<625;i++){
 if(cursor==0){center=p.m_20183_();next.clear();}
 int n=cursor++;b.m_122178_(center.m_123341_()+n%25-12,center.m_123342_()+(n/625+6)%13-6,center.m_123343_()+n/25%25-12);
 if(w.m_46805_(b)){
 var s=w.m_8055_(b);Block block=s.m_60734_();
 if(block==Blocks.f_49990_){if(w.m_8055_(b.m_7494_()).m_60795_())offer(0,b);}
 else if(!s.m_60795_()){
 if(s.m_204336_(Tags.Blocks.ORES)){
 var key=ForgeRegistries.BLOCKS.getKey(block);
 if(key!=null){String t=key.m_135815_();offer(8,b);int ix=0;for(String f:ores){if(t.contains(f))offer(oreIds[ix],b);ix++;}}}
 else if(block instanceof CropBlock c&&c.m_52307_(s)){
 offer(2,b);String t=String.valueOf(ForgeRegistries.BLOCKS.getKey(block));
 offer(t.endsWith("wheat")?30:t.endsWith("carrots")?31:t.endsWith("potatoes")?48:t.endsWith("beetroots")?49:2,b);}
 else if(s.m_204336_(net.minecraft.tags.BlockTags.f_13106_))offer(7,b);
 }}
 if(cursor>=8125){spots.clear();spots.putAll(next);cursor=0;}
 }}
 static final String[] ores={"coal","iron","gold","redstone","copper","lapis"};
 static final int[] oreIds={5,6,33,34,52,53};
 static void find(Nav36 a,int k){
 if(k==32||k==50||k==51)k=0;
 BlockPos b=spots.get(k);
 if(b!=null&&!mc().f_91073_.m_8055_(b).m_60795_())a.aim(b.m_123341_()+.5,b.m_123342_(),b.m_123343_()+.5,false);
 if(k==4||k>=15&&k<=19||k==60||k==3){
 for(Entity e:mc().f_91073_.m_104735_()){
 if(!e.m_6084_()||e.m_19880_().contains("ally6"))continue;
 String id=e.m_6095_().m_20675_();
 if(switch(k){
 case 3->e instanceof net.minecraft.world.entity.animal.Animal;
 case 4->id.endsWith(".villager");
 case 15->e instanceof Monster;
 case 16->id.endsWith(".zombie")||id.endsWith(".husk");
 case 17->id.endsWith(".skeleton")||id.endsWith(".stray");
 case 18->id.endsWith(".spider")||id.endsWith(".cave_spider");
 case 19->id.endsWith(".creeper");
 case 60->id.endsWith(".drowned");default->false;})
 a.aim(e.m_20185_(),e.m_20186_(),e.m_20189_(),false);
 }}
 if(k==45)a.hint="Đến Nether";
 if(k==46||k==47)a.hint="Đến Mây Đào";
 if(k==27)a.hint="Xuống dưới Y −20";
 if(k==28)a.hint="Lên Y 150 ngoài trời";
 }
 static void update(){
 var p=mc().f_91074_;if(p==null||mc().f_91073_==null){current=null;return;}
 if(world.get()!=mc().f_91073_){world=new java.lang.ref.WeakReference<>(mc().f_91073_);last=-1;cursor=0;spots.clear();current=null;}
 if(last==p.f_19797_)return;last=p.f_19797_;
 if(current!=null&&yes("jour.auto",1)&&oreTask)scan();
 current=null;oreTask=false;int main=0;
 for(String row:PactWire.profile){
 int at=row.indexOf("|nav6:");if(at<0)continue;
 try{int[] v=Arrays.stream(row.substring(at+6).split(",")).mapToInt(Integer::parseInt).toArray();
 if(v.length!=14)continue;
 int m=v[0];
 if(m>=0&&m<30){
 Nav36 a=new Nav36(PactField.title(m),v[1],Pact.goals[m%10]*(1+m/10),main);
 oreTask=v[2]==5;if(yes("jour.auto",1))switch(v[2]){
 case 1,2->a.aim(v[3]+.5,v[4],v[5]+.5,v[2]==1);
 case 3->a.hint="Mây Đào • /khue san 9";
 case 4->a.hint="Trở về thế giới chính";
 case 5->find(a,v[6]==0?8:new int[]{52,6,33}[m/10]);
 default->a.hint=PactField.desc(m);}
 a.choose();}
 }catch(NumberFormatException ignored){}break;}
 }
 static Nav36 get(){update();return current;}
 static Nav36 target(){
 update();if(Trail32.active()){var b=Trail32.pin;Nav36 a=new Nav36("Điểm ghim",0,1,0);a.aim(b.m_123341_()+.5,b.m_123342_(),b.m_123343_()+.5,false);return a;}
 return yes("jour.auto",1)?current:null;}
 static String direction(){
 return direction(target(),false);}
 static String direction(Nav36 a,boolean ping){if(a==null)return "";
 boolean h=ping||yes("jour.dir",1),r=ping||yes("jour.dist",1),c=yes("jour.xyz",0);
 if(!h&&!r&&!c)return "";if(a.d==Double.MAX_VALUE)return a.hint;
 var p=mc().f_91074_;double dx=a.x-p.m_20185_(),dz=a.z-p.m_20189_(),dy=a.flat?0:a.y-p.m_20186_();
 int i=Math.floorMod((int)Math.round((Math.atan2(dz,dx)-Math.toRadians(p.m_146908_()+90))*4/Math.PI),8);
 int dist=(int)Math.round(Math.sqrt(dx*dx+dz*dz+dy*dy));
 StringJoiner parts=new StringJoiner("  ");
 if(h)parts.add(dist<3?"Đã đến":Math.hypot(dx,dz)<1?(dy>0?"Phía trên":"Phía dưới"):arrows[i]+" "+new String[]{"Trước","Trước phải","Phải","Sau phải","Sau","Sau trái","Trái","Trước trái"}[i]);
 if(r)parts.add(dist+"m");
 if(c)parts.add((int)Math.floor(a.x)+" "+(a.flat?"":(int)Math.floor(a.y)+" ")+(int)Math.floor(a.z));
 else if(!a.flat&&Math.abs(dy)>3&&h)parts.add("Y "+(int)Math.floor(a.y));
 return parts.toString();}
 static float sx,sy;static boolean visible;
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void project(RenderLevelStageEvent e){
 if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
 Beacon43.project(e);
 visible=false;if(!yes("jour.marker",1)||val("off1",0)!=0||mc().f_91074_==null)return;
 var a=target();if(a==null||a.d==Double.MAX_VALUE||a.d<3)return;
 var eye=e.getCamera().m_90583_();
 var v=new Vector4f((float)(a.x-eye.f_82479_),(float)((a.flat?mc().f_91074_.m_20186_():a.y)+1.6-eye.f_82480_),(float)(a.z-eye.f_82481_),1);
 v.mul(e.getPoseStack().m_85850_().m_252922_()).mul(e.getProjectionMatrix());
 if(v.w<=0)return;sx=(1+v.x/v.w)/2;sy=(1-v.y/v.w)/2;visible=sx>.04&&sx<.96&&sy>.06&&sy<.94;}
 static void marker(Royal u){
 if(!visible||!Trail32.active()&&hidden()||!yes("jour.marker",1)||val("off1",0)!=0)return;
 int x=Math.round(sx*u.w),y=Math.round(sy*u.h);
 if(Math.abs(x-u.w/2)<10&&Math.abs(y-u.h/2)<10)y=u.h/2-14;
 for(int j=-5;j<=5;j++){int w=5-Math.abs(j);u.box(x-w,y+j,2*w+1,1,0xdd0b192e);if(w>0){u.box(x-w+1,y+j,1,1,u.A);u.box(x+w-1,y+j,1,1,u.A);}}
 u.box(x-1,y-1,3,3,M);}
 static final java.util.regex.Pattern pathText=java.util.regex.Pattern.compile("✦ .+ • X -?[0-9]+ Z -?[0-9]+ • [0-9]+ ô");
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void message(net.minecraftforge.client.event.ClientChatReceivedEvent.System e){
 if(e.isOverlay()&&pathText.matcher(e.getMessage().getString()).matches())e.setCanceled(true);}
 static boolean xaero=true;
 @net.minecraftforge.eventbus.api.SubscribeEvent public static void tick(net.minecraftforge.event.TickEvent.ClientTickEvent e){
 if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END)return;
 Wheel40.update();Ping39.tick();if(!xaero)return;try{Map37.sync();}catch(LinkageError|RuntimeException err){xaero=false;System.err.println("ISEKAI Xaero: "+err);}}
}
