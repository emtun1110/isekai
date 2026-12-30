package vn.isekai;
import java.util.*;
import static java.lang.Math.*;
final class PulseBoard {
 static final int DEAD=1,BOSS=2,CRIT=4,HEAL=8,SKILL=16,ARROW=32;
 static final long MS=1000000L;
 record Hit(int id,double x,double y,double z,double height,double loss,int flags,int tint,long time) {
  boolean heal(){return (flags&HEAL)!=0;}
  boolean dead(){return (flags&DEAD)!=0;}
 }
 static final class Label{
  Hit hit;long born;double amount;int flags;String text;int serial;
  Label(Hit h,int serial){this.serial=serial;born=h.time;update(h);}
  void update(Hit h){hit=h;flags|=h.flags;amount+=h.loss;text=(h.heal()?"+":"")+format(amount);}
  int rgb(){
   if((flags&HEAL)!=0)return 0x76ffd2;
   if((flags&DEAD)!=0)return 0xffdc79;
   if((flags&CRIT)!=0)return 0xffad59;
   if((flags&SKILL)!=0)return 0xa6edff;
   if((flags&ARROW)!=0)return 0xe1cdff;
   return 0xfffae5;
  }
  long duration(){return (hit.dead()?900:700)*MS;}
 }
 static String format(double value){
  if(value<.05)return "<0.1";
  double unit=value>=1e9?1e9:value>=1e6?1e6:value>=1000?1e3:1;
  long tenths=round(value/unit*10);
  if(tenths>=10000&&unit<1e9){unit*=1000;tenths=round(value/unit*10);}
  return (tenths/10)+(tenths%10==0?"":"."+tenths%10)+(unit==1?"":unit==1e3?"K":unit==1e6?"M":"B");
 }
 static Hit parse(String data,long now){
  if(data==null||data.length()>200)return null;
  try{
   String[] s=data.split(",",-1);boolean old=s[0].equals("!6");
   if(!old&&(!s[0].equals("!7")||s.length!=9)||old&&s.length!=8)return null;
   int i=1,id=old?-1:Integer.parseInt(s[i++]);
   double x=Double.parseDouble(s[i++]),y=Double.parseDouble(s[i++]),z=Double.parseDouble(s[i++]),h=old?1:Double.parseDouble(s[i++]),loss=Double.parseDouble(s[i++]);
   int flags=Integer.parseInt(s[i++]),color=Integer.parseInt(s[i++]);
   if(old){int boss=Integer.parseInt(s[i]);if(boss<0||boss>1||flags<0||flags>1)return null;flags|=SKILL|boss*BOSS;y-=.56;}
   if(!Double.isFinite(x+y+z+h+loss)||abs(x)>30000000||abs(z)>30000000||abs(y)>4096||h<0||h>128||loss<=0||loss>1e19||flags<0||flags>63||color<0||color>0xffffff)return null;
   return new Hit(id,x,y,z,h,loss,flags,color,now);
  }catch(NumberFormatException ex){return null;}
 }
 final ArrayList<Label> labels=new ArrayList<>(12);
 final ArrayDeque<Hit> bursts=new ArrayDeque<>(12);
 long last;int chain,kills,serial;double total;String combo="";
 void clear(){labels.clear();bursts.clear();chain=kills=0;total=0;combo="";last=0;}
 void expire(long now){
  for(int i=labels.size()-1;i>=0;i--){var l=labels.get(i);if(now-l.hit.time>=l.duration()||now<l.born)labels.remove(i);}
  while(!bursts.isEmpty()&&(now-bursts.getLast().time>800*MS||now<bursts.getLast().time))bursts.removeLast();
  if(chain>0&&(now<last||now-last>=2200*MS)){chain=kills=0;total=0;combo="";}
 }
 static int priority(int flags){return (flags&DEAD)!=0?2:(flags&CRIT)!=0?1:0;}
 void insert(Label label){
  int n=0;
  while(n<labels.size()&&priority(labels.get(n).flags)>priority(label.flags))n++;
  if(n>=12)return;
  if(labels.size()>=12)labels.remove(11);
  labels.add(n,label);
 }
 void accept(Hit h,boolean onlyCrit){
  if(h==null)return;expire(h.time);
  if(!h.heal()){chain++;last=h.time;total+=h.loss;if(h.dead())kills++;
   combo=chain+" HIT    "+format(total)+(kills>0?"   / "+kills+" hạ":"");}
  if(bursts.size()==12)bursts.removeLast();
  bursts.addFirst(h);
  if(onlyCrit&&(h.flags&CRIT)==0)return;
  int count=0,oldest=-1;
  for(int i=0;i<labels.size();i++){
   Label l=labels.get(i);Hit p=l.hit;
   boolean same=h.id==p.id&&(h.id!=-1||abs(h.x-p.x)+abs(h.y-p.y)+abs(h.z-p.z)<.45);
   if(!same||h.heal()!=p.heal())continue;
   count++;if(oldest<0||labels.get(oldest).born>l.born)oldest=i;
   if(h.time-l.born<=250*MS&&!p.dead()&&((p.flags^h.flags)&CRIT)==0){
    l.update(h);labels.remove(i);insert(l);return;
   }
  }
  if(count>=3)labels.remove(oldest);
  insert(new Label(h,serial++));
 }
 final int[] x=new int[12],y=new int[12],w=new int[12],h=new int[12];int placed;
 boolean place(int sx,int sy,int width,int height,int sw,int sh,int dir){
  if(placed==12)return false;
  for(int trial=0;trial<12;trial++){
   int left=sx-width/2+dir*((trial%3==0)?0:(trial%3==1?1:-1))*(width/2+4);
   int top=sy-(trial/3)*(height+2);
   if(left<3||left+width>sw-3||top<4||top+height>sh-25)continue;
   if(abs(left+width/2-sw/2)<width/2+24&&abs(top+height/2-sh/2)<height/2+21)continue;
   boolean clear=true;
   for(int i=0;i<placed;i++)if(left<x[i]+w[i]+2&&left+width+2>x[i]&&top<y[i]+h[i]+2&&top+height+2>y[i]){clear=false;break;}
   if(clear){x[placed]=left;y[placed]=top;w[placed]=width;h[placed]=height;placed++;return true;}
  }
  return false;
 }
}
