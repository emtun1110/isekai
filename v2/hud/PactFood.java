package vn.isekai;
import java.nio.file.*;
import java.util.*;

final class PactFood {
 static final Path path=Path.of("config","isekai-food.properties");
 record Settings(int x,int y,int size,boolean enabled){
  int width(){return Math.round(124*size/100f);}
  int height(){return Math.round(20*size/100f);}
  int left(int width,boolean right){return 7+Math.round((width-width()-14)*(x<0?(right?1:0):x/1000f));}
  int top(int min,int max){return min+Math.round(Math.max(0,max-min-height())*y/1000f);}
 }
 static final Settings defaults=new Settings(-1,1000,100,true);
 static Settings live=load();
 static Settings load(){
  var props=new Properties();
  if(Files.exists(path))try(var in=Files.newInputStream(path)){
   props.load(in);
   return new Settings(Plan.clamp(Integer.parseInt(props.getProperty("x")),-1,1000),
    Plan.clamp(Integer.parseInt(props.getProperty("y")),0,1000),
    Plan.clamp(Integer.parseInt(props.getProperty("size")),70,150),!"false".equals(props.getProperty("enabled")));
  }catch(Exception ignored){}
  return defaults;
 }
 static boolean save(Settings v){
  try{
   Files.createDirectories(path.getParent());
   Path tmp=path.resolveSibling("isekai-food.properties.tmp");
   Files.writeString(tmp,"x="+v.x+"\ny="+v.y+"\nsize="+v.size+"\nenabled="+v.enabled+"\n");
   Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);
   live=v;return true;
  }catch(java.io.IOException e){return false;}
 }
 static final class Draft {
  Settings value=live;
  final ArrayDeque<Settings> history=new ArrayDeque<>();
  boolean selected,dragging,moved;
  int dx,dy;
  void remember(){if(history.size()>=32)history.removeFirst();history.add(value);}
  void drag(int w,int h,int x,int y){
   if(!dragging)return;
   int rx=Math.max(1,w-value.width()-14),ry=Math.max(1,h-65-27-value.height());
   var next=new Settings(Plan.clamp(Math.round((x-dx-7)*1000f/rx),0,1000),
    Plan.clamp(Math.round((y-dy-27)*1000f/ry),0,1000),value.size,value.enabled);
   if(!moved){remember();moved=true;}
   value=next;
  }
 }
 static void draw(net.minecraft.client.gui.GuiGraphics g,net.minecraft.client.gui.Font font,Settings v,int x,int y,int food,int armor){
  var pose=g.m_280168_();pose.m_85836_();
  try{
   pose.m_85837_(x,y,0);pose.m_85841_(v.size/100f,v.size/100f,1);
   PactBattleHud.plate(g,font,0,0,food,armor);
  }finally{pose.m_85849_();}
 }
}
