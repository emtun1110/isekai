package vn.isekai;
import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
final class PactLayout {
 static final String[] names={"Thanh chiêu","Nhiệm vụ","Boss","Đội"};
 static final String[] modes={"Gọn","Cổ điển","Hiệu ứng"};
 static final Path path=Path.of("config","isekai-hud65.properties");
 static final Properties prefs=new Properties();
 static final int COMPACT_H=13,WEAPON_H=12,WEAPON_GAP=1;
 // Vanilla item name and actionbar occupy more than just the hotbar/XP band.
 // Reserve it even with no G so swapping weapons cannot move the Mana strip.
 static final int NATIVE_CLEARANCE=72,COMPACT_FOOTPRINT=COMPACT_H+WEAPON_GAP+WEAPON_H,TOAST_H=14;
 static final int[][] safeBounds=new int[5][4]; // render-only; index 4 is the skill toast
 static int partyCols=1,bossGuard,bossDisplayWidth,bossDisplayHeight;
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
 static void arrange(int w,int h,int members){arrange(w,h,members,1);}
 static void arrange(int w,int h,int members,int legacySize){arrange(w,h,members,legacySize,false);}
 static void arrange(int w,int h,int members,int legacySize,boolean preciseBoss){
  int width=Math.min(230+size*60,(w-10)/5*5),x=(w-width)/2,y=h-90;
  int compact=Math.min(188+size*20,w-12);
  position(0,(w-compact)/2,h-67,compact,COMPACT_H,w,h);
  position(1,x,h-79,width,12,w,h);position(2,x,4,width,16,w,h);
  // The retained legacy stat panel is 182px + 8px inset at SmartPanel.scale.
  // Reserve both sides so flipping the card or the default left minimap
  // cannot place the modern boss percentage on top of Cấp/Hạng/XP.
  float natural=Math.min(1f,Math.min(w/610f,h/340f));
  float scale=Math.min(natural*(legacySize==0?.83f:legacySize==2?1.19f:1f),Math.min(w/496f,h/289f));
  int mapGuard=Math.min(90,70+Math.max(0,w-240)/20);
  bossGuard=Math.min((w-50)/2,Math.max(mapGuard,(int)Math.ceil(190*scale)+4));
  bossDisplayWidth=Math.min(width,(w-2*bossGuard)/5*5);
  bossDisplayHeight=preciseBoss||bossDisplayWidth<200?26:16;
  partyCols=partyColumns(h,members,bossDisplayHeight);
  int rows=(members+partyCols-1)/partyCols,height=rows*(partyCols>1?15:17);
  position(3,3,y-13-height,partyCols>1?w-6:Math.min(152,w/2-6),height,w,h);
  project(w,h);
 }
 static int partyColumns(int h,int members,int bossHeight){
  int available=h-NATIVE_CLEARANCE-COMPACT_FOOTPRINT-12-bossHeight-TOAST_H;
  if(members*17<=available||members<=1)return 1;
  for(int cols=2;cols<members;cols++)if(((members+cols-1)/cols)*15<=available)return cols;
  return members;
 }
 // The adaptive skill strip and toast may be wider than their nominal boxes.
 // Treat them conservatively as full-width in collision planning.
 static boolean overlap(int i,int[] a,int j,int[] b){
  if(a[3]<=0||b[3]<=0||a[1]>=b[1]+b[3]||b[1]>=a[1]+a[3])return false;
  return i==0||j==0||i==4||j==4||a[0]<b[0]+b[2]&&b[0]<a[0]+a[2];
 }
 static void project(int w,int h){
  int limit=Math.max(0,h-NATIVE_CLEARANCE);
  for(int i=0;i<4;i++)System.arraycopy(bounds[i],0,safeBounds[i],0,4);
  safeBounds[0][3]=COMPACT_FOOTPRINT;
  int[] boss=safeBounds[2];boss[2]=bossDisplayWidth;boss[3]=bossDisplayHeight;
  boss[0]=Math.max(bossGuard,Math.min(w-bossGuard-boss[2],boss[0]));
  // The optional native target tooltip normally occupies the center's first
  // ~35px. Keep the default boss card immediately below it, not behind it.
  boss[1]=Math.max(38,boss[1]);
  int[] toast=safeBounds[4];toast[0]=12;toast[1]=h-95;toast[2]=Math.max(0,w-24);toast[3]=TOAST_H;
  int[] order={0,2,1,3,4};
  boolean failed=false;
  for(int k=0;k<order.length;k++){
   int i=order[k];int[] a=safeBounds[i];int maxY=Math.max(0,limit-a[3]);
   int desired=clamp(a[1],maxY),best=-1,distance=Integer.MAX_VALUE;
   // Nearest feasible y must be the desired coordinate or an obstacle
   // boundary; avoid scanning every pixel on every drag-preview frame.
   int[] candidates=new int[3+2*k];candidates[0]=desired;candidates[1]=0;candidates[2]=maxY;
   for(int n=0;n<k;n++){int[] b=safeBounds[order[n]];candidates[3+2*n]=clamp(b[1]-a[3],maxY);candidates[4+2*n]=clamp(b[1]+b[3],maxY);}
   for(int yy:candidates){
    int delta=Math.abs(yy-desired);if(delta>distance||delta==distance&&yy>=best)continue;
    a[1]=yy;boolean clear=true;
    for(int n=0;n<k;n++)if(overlap(i,a,order[n],safeBounds[order[n]])){clear=false;break;}
    if(clear){best=yy;distance=delta;}
   }
   if(best<0){failed=true;break;}a[1]=best;
  }
  // At the smallest GUI, a custom position can fragment free space. Fall
  // back to a deterministic stack rather than hide a panel or rewrite prefs.
  if(failed){
   int y=limit;for(int i:new int[]{0,1,4,3,2}){y-=safeBounds[i][3];safeBounds[i][1]=Math.max(0,y);}
  }
 }
 static boolean shown(int i){return (hidden&(1<<i))==0;}
}
