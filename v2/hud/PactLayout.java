package vn.isekai;
import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
final class PactLayout {
 static final String[] names={"Thanh chiêu","Nhiệm vụ","Boss","Đội"};
 static final String[] modes={"Gọn","Cổ điển","Hiệu ứng"};
 static final Path path=Path.of("config","isekai-hud65.properties");
 static final Properties prefs=new Properties();
 static final int COMPACT_H=13;
 static final int[][] bounds=new int[4][4];
 static int mode,size,alpha,hidden;
 static {
  if(Files.exists(path))try(var in=Files.newInputStream(path)){prefs.load(in);}catch(IOException|IllegalArgumentException e){prefs.clear();}
  mode=get("mode",1,2);size=get("size",1,2);alpha=get("alpha",2,3);hidden=get("hidden",0,15);
 }
 static int get(String key,int d,int max){
  try{return Math.min(max,Math.max(0,Integer.parseInt(prefs.getProperty(key))));}catch(NumberFormatException e){return d;}
 }
 static void save(){
  prefs.setProperty("mode",""+mode);prefs.setProperty("size",""+size);prefs.setProperty("alpha",""+alpha);prefs.setProperty("hidden",""+hidden);
  try{Files.createDirectories(path.getParent());try(var out=Files.newOutputStream(path)){prefs.store(out,"Isekai HUD");}}
  catch(IOException e){System.err.println("Isekai HUD: "+e);}
 }
 static int clamp(int x,int max){return Math.max(0,Math.min(max,x));}
 static void move(int i,int x,int y,int sw,int sh){
  int[] b=bounds[i];
  prefs.setProperty("rx"+i,""+Math.round(10000.0*clamp(x,sw-b[2])/Math.max(1,sw-b[2])));
  prefs.setProperty("ry"+i,""+Math.round(10000.0*clamp(y,sh-b[3])/Math.max(1,sh-b[3])));
 }
 static void position(int i,int x,int y,int w,int h,int sw,int sh){
  int[] b=bounds[i];b[2]=w;b[3]=h;
  int rx=get("rx"+i,-1,10000),ry=get("ry"+i,-1,10000);
  b[0]=clamp(rx<0?get("x"+i,x,sw):Math.round(rx*(sw-w)/10000f),sw-w);
  b[1]=clamp(ry<0?get("y"+i,y,sh):Math.round(ry*(sh-h)/10000f),sh-h);
 }
 static void arrange(int w,int h,int members){
  int width=Math.min(230+size*60,(w-10)/5*5),x=(w-width)/2,y=h-90;
  int compact=Math.min(188+size*20,w-12);
  position(0,(w-compact)/2,h-67,compact,COMPACT_H,w,h);
  position(1,x,h-79,width,12,w,h);position(2,x,4,width,16,w,h);
  boolean small=22+members*17>y-13;
  int rows=small?(members+1)/2:members,height=rows*(small?15:17);
  position(3,3,y-13-height,small?w-6:Math.min(152,w/2-6),height,w,h);
 }
 static boolean shown(int i){return (hidden&(1<<i))==0;}
}
