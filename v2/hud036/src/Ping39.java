package vn.isekai;
import static vn.isekai.Royal.*;
import static vn.isekai.Rows35.*;
import java.lang.reflect.Field;
class Ping39{
 static Field fieldOf(Class<?> c,String n)throws Exception{var f=c.getDeclaredField(n);f.setAccessible(true);return f;}
 static Field mark,born,display,point;
 static PactPing.Mark ping;
 static long end;
 static String subject="",info="";
 static net.minecraft.world.entity.Entity watched;
 static int size(){return subject.isEmpty()?32:46;}
 static final int cyan=0xff65edf8;
 static void tick(){
 ping=null;subject=info="";
 if(!PactWire.mapPings.active()||mc().f_91073_==null)return;
 try{
 if(mark==null){born=fieldOf(PactPing.Client.class,"born");mark=fieldOf(PactPing.Client.class,"mark");}
 var m=(PactPing.Mark)mark.get(PactWire.mapPings);
 end=born.getLong(PactWire.mapPings)+PactPing.LIFE;
 if(m==null||System.nanoTime()>=end||!m.world().equals(mc().f_91073_.m_46472_().m_135782_().toString()))return;
 if(m==Smart42.received&&Smart42.tracked!=0){
 var e=mc().f_91073_.m_6815_(Smart42.tracked);
 if(e==null||!e.m_6084_()||e.m_20177_(mc().f_91074_)){
 if(watched!=null&&watched.m_19879_()==Smart42.tracked){watched=null;PactWire.mapPings.clear((PactPing.Display)display.get(null));return;}
 }else{
 watched=e;
 if(e instanceof net.minecraft.world.entity.item.ItemEntity it){var stack=it.m_32055_();subject=stack.m_41786_().getString();info="× "+stack.m_41613_();}
 else if(e instanceof net.minecraft.world.entity.LivingEntity mob){subject=mob.m_7755_().getString();info=(int)Math.ceil(mob.m_21223_())+"/"+(int)Math.ceil(mob.m_21233_())+" HP";}
 if(e.m_146903_()!=m.x()||e.m_146904_()!=m.y()||e.m_146907_()!=m.z()){
 m=new PactPing.Mark(m.world(),e.m_146903_(),e.m_146904_(),e.m_146907_(),m.name());
 mark.set(PactWire.mapPings,m);Smart42.received=m;}
 }
 }else watched=null;
 ping=m;int k=Signal40.type(m.name());String symbol=new String[]{"P","!","T","+","V"}[k];
 if(display==null){point=fieldOf(PactPingXaero.class,"point");display=fieldOf(PactKeys.Listen.class,"pingMap");}
 if(point.get(display.get(null)) instanceof xaero.common.minimap.waypoints.Waypoint w){
 w.setVisibility(Royal.on()?xaero.common.minimap.waypoints.WaypointVisibilityType.WORLD_MAP_GLOBAL:xaero.common.minimap.waypoints.WaypointVisibilityType.GLOBAL);
 if(!subject.isEmpty()){w.setX(m.x());w.setY(m.y());w.setZ(m.z());w.setName(Signal40.labels[k]+" · "+subject+" · "+m.name().substring(3));}
 else if(k>0&&w.getName().contains(m.name()))w.setName(w.getName().replace("Ping · "+m.name(),Signal40.labels[k]+" · "+m.name().substring(3)));
 if(w.getColor()!=new int[]{11,12,10,9,14}[k]||!symbol.equals(w.getSymbol())){
 w.setSymbol(symbol);w.setColor(new int[]{11,12,10,9,14}[k]);}}
 }catch(Exception|LinkageError ignored){}
 }
 static boolean live(){return ping!=null&&end>System.nanoTime()&&yes("jour.pings",1);}
 static String key(){var k=PactKeys.keys[11];return k==null?"":k.m_90863_().getString().toUpperCase(java.util.Locale.ROOT);}
 static void right(Royal u,String t,int edge,int y,int color){int width=u.font.m_92895_(t);u.t(t,edge-width,y,color,width+1);}
 static void route(Royal u,String d,int y,int tint){
 int at=d.indexOf("  ");String left=at<0?d:d.substring(0,at),right=at<0?"":d.substring(at+2);
 int split=right.indexOf("  ");
 if(split>0){left+="  "+right.substring(split+2);right=right.substring(0,split);}
 int width=u.font.m_92895_(right);
 routeLine(u,left,7,y,tint,165-width);
 right(u,right,175,y,W);
 }
 static void draw(Royal u,int y,int bg){
 var m=ping;if(m==null)return;
 int k=Signal40.type(m.name()),cyan=Signal40.colors[k];String sender=k==0?m.name():m.name().substring(3);
 var a=new Nav36(m.name(),0,1,0);a.aim(m.x()+.5,m.y(),m.z()+.5,false);
 double secs=Math.max(0,(end-System.nanoTime())/1e9);
 u.box(0,y,182,size(),bg);u.box(0,y,1,size(),cyan);u.box(1,y,181,1,0xff306483);
 u.box(5,y+4,12,11,0xff205369);u.t(new String[]{"P","!","T","+","V"}[k],8,y+6,cyan,9);
 String name=sender.equals(mc().f_91074_.m_36316_().getName())?"Bạn":sender;
 u.t(Signal40.labels[k]+"  •  "+name,21,y+6,cyan,127);
 right(u,(int)Math.ceil(secs)+"s",175,y+6,W);
 if(!subject.isEmpty()){
 u.box(4,y+16,174,13,0xff162e46);u.t(subject,8,y+19,W,162-u.font.m_92895_(info));right(u,info,174,y+19,cyan);}
 route(u,Nav36.direction(a,true),y+size()-13,cyan);
 u.bar(1,y+size()-2,181,2,secs,10,cyan);
 }
}
