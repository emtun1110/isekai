package vn.isekai;

/** Narrow, authenticated UI request schema; never carries an executable string. */
final class PactUiInput {
 static final int OPEN=0,ABANDON=1,PICK=2,LOCK=3,SELL=4,CONFIRM=5,CANCEL=6,CLOSE=7,REFRESH=8,ATLAS=9,SKILL=10;
 static final int SHOP_BURST=12,MAX_TAB=44;
 record Request(int kind,int a,int b,int c,int d){
  boolean valid(){return switch(kind){
   case OPEN,ABANDON->a>0&&b==0&&c==0&&d==0;
   case PICK,LOCK->a>0&&b>0&&c>=0&&c<36&&(d==0||d==1);
   case SELL,CONFIRM->a>0&&b>0&&c>0&&d==0;
   case CANCEL,CLOSE,REFRESH->a>0&&b>0&&c==0&&d==0;
   case ATLAS->a>=0&&a<=MAX_TAB&&b>0&&c==0&&d==0;
   case SKILL->a>=1&&a<=5&&b>0&&c==0&&d==0;
   default->false;
  };}
  // The existing authority is invoked only with this fixed grammar after
  // validation. No user-supplied text, chat dispatch or command parser tunnel.
  String command(){if(!valid())return "";return switch(kind){
   case OPEN->"appraisal open "+a;case ABANDON->"appraisal abandon "+a;
   case PICK->"appraisal pick "+a+" "+b+" "+c+" "+d;
   case LOCK->"appraisal lock "+a+" "+b+" "+c+" "+d;
   case SELL->"appraisal sell "+a+" "+b+" "+c;case CONFIRM->"appraisal confirm "+a+" "+b+" "+c;
   case CANCEL->"appraisal cancel "+a+" "+b;case CLOSE->"appraisal close "+a+" "+b;case REFRESH->"appraisal refresh "+a+" "+b;
   case ATLAS->"atlas "+(a<=12?a:0)+" "+b+" "+a;
   case SKILL->"phim "+a;default->"";
  };}
 }
 static Request parseAppraisal(String cmd,int desiredLock){
  if(cmd==null||cmd.length()>96)return null;var f=cmd.split(" ",-1);
  if(f.length<3||!f[0].equals("appraisal"))return null;
  try{
   for(int i=2;i<f.length;i++)if(!f[i].matches("[0-9]{1,10}"))return null;
   int a=Integer.parseInt(f[2]),b=f.length>3?Integer.parseInt(f[3]):0,c=f.length>4?Integer.parseInt(f[4]):0,d=f.length>5?Integer.parseInt(f[5]):0;
   var r=switch(f[1]){
    case "open"->f.length==3?new Request(OPEN,a,0,0,0):null;
    case "abandon"->f.length==3?new Request(ABANDON,a,0,0,0):null;
    case "pick"->f.length==6?new Request(PICK,a,b,c,d):null;
    case "lock"->f.length==5?new Request(LOCK,a,b,c,desiredLock):null;
    case "sell"->f.length==5?new Request(SELL,a,b,c,0):null;
    case "confirm"->f.length==5?new Request(CONFIRM,a,b,c,0):null;
    case "cancel"->f.length==4?new Request(CANCEL,a,b,0,0):null;
    case "close"->f.length==4?new Request(CLOSE,a,b,0,0):null;
    case "refresh"->f.length==4?new Request(REFRESH,a,b,0,0):null;
    default->null;
   };return r!=null&&r.valid()?r:null;
  }catch(NumberFormatException e){return null;}
 }
 private static final class Bucket {
  final int burst,perSecond;double tokens;long last=Long.MIN_VALUE;
  Bucket(int burst,int perSecond){this.burst=burst;this.perSecond=perSecond;tokens=burst;}
  boolean take(long now){
   if(last==Long.MIN_VALUE)last=now;
   else if(now>last){tokens=Math.min(burst,tokens+((double)now-last)*perSecond/1_000_000_000d);last=now;}
   if(tokens<1)return false;tokens--;return true;
  }
 }
 // Each authenticated connection owns independent bounded groups. Closing or
 // abandoning is independent of selection/refresh and career traffic.
 static final class Rates {
  private final Bucket shop=new Bucket(SHOP_BURST,10),close=new Bucket(8,8),atlas=new Bucket(8,8),skill=new Bucket(6,4);
  private int openSerial,atlasSerial,skillSerial;
  private static boolean newer(int next,int last){if(last==0)return true;long delta=((long)next-last+Integer.MAX_VALUE)%Integer.MAX_VALUE;return delta>0&&delta<=Integer.MAX_VALUE/2;}
  synchronized boolean allow(Request r,long now){
   if(r==null||!r.valid())return false;
   switch(r.kind){
    case OPEN:if(!newer(r.a,openSerial)||!shop.take(now))return false;openSerial=r.a;return true;
    case ATLAS:if(!newer(r.b,atlasSerial)||!atlas.take(now))return false;atlasSerial=r.b;return true;
    case SKILL:if(!newer(r.b,skillSerial)||!skill.take(now))return false;skillSerial=r.b;return true;
    case ABANDON,CLOSE,CANCEL:return close.take(now);
    default:return shop.take(now);
   }
  }
 }
}
