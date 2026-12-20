package vn.isekai;
import java.util.*;

// Load the shipped PactMayDao against a recording desk on an isolated classpath.
class SmartDesk {
 int x=33,y=22,w,kind,mouseX,mouseY;
 record Hot(int x,int y,int w,int h,String cmd){
  boolean inside(double a,double b){return a>=x&&a<x+w&&b>=y&&b<y+h;}
 }
 final ArrayList<Hot> zones=new ArrayList<>(),text=new ArrayList<>();
 final Set<Integer> palette=new HashSet<>();
 void box(int a,int b,int width,int height,int color){palette.add(color);}
 void button(String id,String label,int a,int b,int width,int height,int tint,int icon,boolean center){
  zones.add(new Hot(a,b,width,height,id));
 }
 void label(String s,int a,int b,int width,int color){
  if(width<=0||a<x||a+width>x+w)throw new AssertionError(s);
  for(var h:text)if(a<h.x+h.w&&h.x<a+width&&Math.abs(b-h.y)<9)throw new AssertionError(s+" overlaps "+h);
  text.add(new Hot(a,b,width,9,s));
 }
}
class Style {
 static int icon(String id){return 1;}
 static void glyph(SmartDesk d,int icon,int x,int y,int c,int scale){}
}
class Squad {record View(int waiting){public boolean replay(){return false;}}}
class HudLink {
 record Frame(String floor,Squad.View group){public int job(){return 1;}}
 static Frame current=new Frame("",new Squad.View(0));
}
class Lantern {
 static class State {int tab;String confirm="",hint="",focus="scmap";}
 static final State s=new State();
 static State state(SmartDesk d){return s;}
 static boolean hot(SmartDesk d,int x,int y,int w,int h){return new SmartDesk.Hot(x,y,w,h,"").inside(d.mouseX,d.mouseY);}
}
public class JourneyCheck {
 public static void main(String[] args){
  String[] ids={"~solo","!team","scmap","~8","nv","qua"};
  if(Arrays.stream(ids).mapToInt(PactMayDao::mainIcon).distinct().count()!=6)throw new AssertionError("Reused main icon");
  if(Arrays.stream(PactMayDao.shopIcons).distinct().count()!=15)throw new AssertionError("Reused shop icon");
  for(int width:new int[]{228,308,344,345,396})for(int hovered=-1;hovered<6;hovered++){
   var d=new SmartDesk();d.w=width;
   int col=(width-24)/2;
   if(hovered>=0){d.mouseX=d.x+12+hovered%2*(col+6);d.mouseY=d.y+75+hovered/2*35;}
   PactMayDao.header(d,"old",d.x+29,d.y+8,width-218,0);
   PactMayDao.status(d,"Tầng 1",0);
   for(int i=0;i<6;i++)PactMayDao.tile(d,Lantern.s,i,ids[i],"title"+i,"sub"+i,0,ids[i]);
   PactMayDao.homeLabel(d,"old",d.x+15,d.y+187,width-86,0);
   if(!d.palette.contains(0xffbb905b)||!d.palette.contains(0xff15162e))throw new AssertionError("Missing Atlas gold/navy theme");
   if(d.zones.size()!=6||d.text.size()!=1+(width>=345?2:1 )+12+2||d.text.stream().anyMatch(h->h.cmd().equals("old")))throw new AssertionError(d.text);
   for(int i=0;i<6;i++)if(!ids[i].equals(d.zones.get(i).cmd())||d.zones.get(i).inside(d.mouseX,d.mouseY)!=(i==hovered))throw new AssertionError(ids[i]);
  }
  System.out.println("JOURNEY376 PASS");
 }
}
