package vn.isekai;

import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.server.level.*;
import vn.isekai.Isekai.Room;

/** One fixed timbre, colour and register per boss. Client particles remain optional. */
final class PactSignals {
 static final String[] SOUND={"amethyst_block.chime","note_block.bell","note_block.flute","note_block.chime","note_block.harp","note_block.xylophone","note_block.didgeridoo","note_block.bit","note_block.guitar","note_block.pling"};
 static final String[] FX={"end_rod","soul_fire_flame","flame","reverse_portal","electric_spark","snowflake","wax_on","enchanted_hit","glow","cloud"};
 record Voice(String sound,String fx,int pitch){}
 static Voice voice(int f){
  int id=(f-5)/5;
  return new Voice(SOUND[id%10],FX[id/10%10],65+id/100*20);
 }
 static void cue(ServerLevel l,Room r,Titan.Life life,int step){
  int f=r.plan.n;
  if(f<5||f>2500||r.chief==null)return;
  Voice v=voice(f);
  String origin="execute at "+Isekai.id(r.chief)+" run ";
  String shape=switch(step){
   case 0->" ~ ~1 ~ .15 .7 .15 .015 12";
   case 1->" ~ ~2 ~ .85 .06 .85 .02 16";
   default->" ~ ~1 ~ 1.4 .25 1.4 .11 24";
  };
  Isekai.at(l,r,origin+"particle minecraft:"+v.fx()+shape);
  if(step==1){
   // Cosmetic signature around the caster. Pulse still draws the actual hit area.
   int code=f/5-1,chapter=code/100,points=f%500==0?24:10;
   for(int j=0;j<points;j++){
    double angle=2*Math.PI*j/points+code%10*.11;
    double radius=1.25+code/10%10*.08;
    double x=Math.cos(angle)*radius,z=Math.sin(angle)*radius,y=1;
    switch(chapter){
     case 0 -> {x+=Math.copySign(.6,x);y+=z*.6;z=0;}
     case 1 -> {if(j%4==0){x*=1.4;z*=1.4;}}
     case 2 -> {y=.2+2.8*j/points;x*=y/3;z*=y/3;}
     case 3 -> {if(j%2==0){x=0;z=radius*j/points;}}
     default -> {y+=z*.5*(j%2==0?1:-1);}
    }
    Isekai.at(l,r,origin+String.format(Locale.ROOT,"particle minecraft:%s ~%.2f ~%.2f ~%.2f 0 0 0 0 1 normal",v.fx(),x,y,z));
   }
  }
  for(var id:r.party){
   var p=l.m_7654_().m_6846_().m_11259_(id);
   if(p==null||!PactAscent.inRoom(p,r))continue;
   Isekai.cmd(p,"playsound minecraft:block."+v.sound()+" hostile @s ~ ~ ~ 0.55 "+((v.pitch()+step*13)/100.0));
   if(step==1)Isekai.bar(p,"§e⚠ "+Titan.MOVE[life.cast]+" • 1s");
  }
 }
 static final DustParticleOptions GOLD=new DustParticleOptions(new Vector3f(1,.8f,.28f),.85f),
  BLUE=new DustParticleOptions(new Vector3f(.15f,.85f,1),1.1f),
  PURPLE=new DustParticleOptions(new Vector3f(.86f,.35f,1),1.1f);
 static void wear(ServerPlayer p,int tick){
  int f=Pact.n(p,"chapterWear");
  if((f!=1000&&f!=2000&&f!=2500)||!p.m_6084_()||p.m_5833_()||p.m_20145_()||PactShadowVeil.active(p))return;
  var fx=f==1000?GOLD:f==2000?BLUE:PURPLE;
  double yaw=p.m_146908_()*Math.PI/180;
  for(int i=0;i<8;i++){
   double a=i*Math.PI/4+tick*.05;
   double u=(i%4+1)*.26;
   double side=f==1000?.44*Math.cos(a):Math.copySign(u,i<4?-1:1);
   double back=f==1000?.44*Math.sin(a):.3+u*(.4+.25*Math.sin(tick*.22));
   double y=f==1000?2.14:1+u*(.72+.23*Math.sin(tick*.22));
   p.m_284548_().m_8767_(fx,p.m_20185_()+side*Math.cos(yaw)+back*Math.sin(yaw),p.m_20186_()+y,
     p.m_20189_()+side*Math.sin(yaw)-back*Math.cos(yaw),1,0,0,0,0);
  }
 }
 static String echoes(Room r){return "@e[type=minecraft:item_display,tag=ik_echo_"+r.id+"]";}
 static void clear(ServerLevel l,Room r){Isekai.at(l,r,"kill "+echoes(r));}
 static void transition(ServerLevel l,Room r,List<ServerPlayer> players,int phase){
  int f=r.plan.n;
  if(f%500==0&&(phase-1)%5==0){
   for(var p:players)Isekai.title(p,"§6"+PactChapters.FORMS[f/500-1][(phase-1)/5]);
  }
  if(f==1500||f==2300||f==2500&&phase>=16&&phase<=20){
   clear(l,r);
   if(phase%5==1){
    for(int x:new int[]{-5,5})Isekai.at(l,r,"summon item_display ~"+x+" 82 ~ {Tags:[\"ik_guard\",\"ik_room_"+r.id+"\",\"ik_echo_"+r.id+"\"],billboard:\"vertical\",item:{id:\"minecraft:knowledge_book\",Count:1b,tag:{CustomModelData:"+PactPantheon.model(f,(phase-1)/5%3)+"}}}");
    for(var p:players)Isekai.bar(p,"§dPhân thân • Theo vương miện di chuyển");
   }
  }
  if((f==2000||f==2400||f==2500&&phase>=26&&phase<=30)&&phase%5==1&&phase>1){
   var team=players.stream().filter(p->PactAscent.inRoom(p,r)&&!PactShadowVeil.active(p)&&!p.m_5833_()).toList();
   var points=team.stream().map(p->p.m_20182_()).toList();
   for(int i=0;i<team.size();i++){
    var p=team.get(i);
    var q=points.get((i+1)%team.size());
    if(p.f_8906_==null)continue;
    if(team.size()>1&&PactTerrain.inside(r,q.f_82479_-r.x-.5,q.f_82480_,q.f_82481_-.5))
     p.m_8999_(l,q.f_82479_,q.f_82480_,q.f_82481_,p.m_146908_(),p.m_146909_());
    else if(team.size()==1)p.m_8999_(l,r.x+.5,80,4.5,180,0);
    Isekai.bar(p,"§bNghịch đảo • Vị trí mới");
   }
  }
 }
}
