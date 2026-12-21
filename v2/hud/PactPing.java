package vn.isekai;

import java.util.function.BooleanSupplier;

final class PactPing {
 static final long LIFE=10_000_000_000L;
 private static final long SECOND=1_000_000_000L;
 static final long WINDOW=30*SECOND;
 private static final long NOTICE=3*SECOND;

 record Mark(String world,int x,int y,int z,String name){
  String encode(){return world+"|"+x+"|"+y+"|"+z+"|"+name.replace("|","").replace("\n","").replace("\r","");}
  static Mark decode(String data){
   if(data==null||data.length()>240)return null;
   var a=data.split("\\|",-1);
   if(a.length!=5||a[0].length()>160||!a[0].matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||
      a[4].isBlank()||a[4].length()>32||a[4].chars().anyMatch(Character::isISOControl))return null;
   try{
    int x=Integer.parseInt(a[1]),y=Integer.parseInt(a[2]),z=Integer.parseInt(a[3]);
    if(x< -30_000_000||x>30_000_000||z< -30_000_000||z>30_000_000||y< -2048||y>2048)return null;
    return new Mark(a[0],x,y,z,a[4]);
   }catch(NumberFormatException ignored){return null;}
  }
 }
 static boolean sameWorld(String a,String b){return a!=null&&a.equals(b);}
 static final class Gate {
  private boolean started,notified;
  private long start,lastBurst,lastNotice;
  private int count,burst;
  boolean expired(long now){return !started||now-start>=WINDOW;}
  // 0 = sent, -1 = drop quietly, positive = seconds remaining to display.
  int press(long now){return press(now,()->true);}
  int press(long now,BooleanSupplier hit){
   boolean reset=expired(now);
   if(!reset&&count>=5){
    if(notified&&now-lastNotice<NOTICE)return -1;
    notified=true;lastNotice=now;
    return (int)((WINDOW-(now-start)+SECOND-1)/SECOND);
   }
   if(!reset&&burst==3&&now-lastBurst<SECOND)return -1;
   if(!hit.getAsBoolean())return -1;
   if(reset){
    started=true;start=now;count=0;burst=0;notified=false;
   }else if(burst>0&&now-lastBurst>=SECOND)burst=0;
   count++;burst++;lastBurst=now;
   return 0;
  }
 }
 static final class Rates {
  private final java.util.Map<java.util.UUID,Gate> players=new java.util.HashMap<>();
  private long lastCleanup;
  private boolean cleaned;
  int press(java.util.UUID id,long now){return press(id,now,()->true);}
  int press(java.util.UUID id,long now,BooleanSupplier hit){
   if(!cleaned||now-lastCleanup>=WINDOW){
    cleaned=true;lastCleanup=now;
    players.values().removeIf(gate->gate.expired(now));
   }
   return players.computeIfAbsent(id,key->new Gate()).press(now,hit);
  }
 }
 interface Display {
  boolean show(Mark marker);
  void hide();
 }
 static final class Client {
  private Mark mark;
  private long born;
  private boolean shown,dirty;
  void receive(Mark next,long now){
   if(next==null)return;
   mark=next;born=now;dirty=true;
  }
  void tick(String world,long now,Display screen){
   if(mark==null)return;
   if(!sameWorld(mark.world(),world)||now-born>=LIFE){clear(screen);return;}
   if(dirty){if(shown)screen.hide();shown=false;dirty=false;}
   if(!shown)shown=screen.show(mark);
  }
  void clear(Display screen){
   if(shown)screen.hide();
   mark=null;shown=false;dirty=false;
  }
  Mark accent(String world,long now,double x,double y,double z){
   if(mark==null||!sameWorld(mark.world(),world)||now-born>=LIFE)return null;
   double dx=mark.x()+.5-x,dy=mark.y()+.5-y,dz=mark.z()+.5-z;
   return dx*dx+dy*dy+dz*dz<=10_000.0?mark:null;
  }
  boolean active(){return mark!=null;}
 }
}
