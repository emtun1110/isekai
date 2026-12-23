package vn.isekai;

import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.server.level.*;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.PacketDistributor;
import vn.isekai.Isekai.Room;

/** One fixed timbre, colour and register per boss. Client particles remain optional. */
final class PactSignals {
 static final String[] SOUND={"amethyst_block.chime","note_block.bell","note_block.flute","note_block.chime","note_block.harp","note_block.xylophone","note_block.didgeridoo","note_block.bit","note_block.guitar","note_block.pling"};
 static final String[] FX={"end_rod","soul_fire_flame","flame","reverse_portal","electric_spark","snowflake","wax_on","enchanted_hit","glow","cloud"};
 record Voice(String sound,String fx,int pitch){}
 static Voice voice(int f){
  int id=Math.floorMod((f-5)/5,500);
  return new Voice(SOUND[id%10],FX[id/10%10],65+id/100*20);
 }
 // One compact event per room participant; geometry is generated on the client.
 static void visual(ServerLevel level,Room room,int phase,int turn,int type,int move,int step,double ax,double az,int span,int color){
  if(room.chief==null||PactWire.channel==null)return;
  double bx=room.chief.m_20185_()-room.x-.5,bz=room.chief.m_20189_()-.5;
  int floor=Math.max(5,room.plan.n),lo=PactTerrain.lo(room),hi=PactTerrain.hi(room);
  for(var uid:room.party){
   var p=level.m_7654_().m_6846_().m_11259_(uid);
   if(p==null||p.f_8906_==null||!PactAscent.inRoom(p,room))continue;
   var s=new PactBossFxPlan.Scene(room.chief.m_19879_(),floor,Math.max(1,phase),Math.max(0,turn),type,move,step,room.x,lo,hi,ax,az,bx,bz,Math.max(1,Math.min(120,span)),color,Pact.n(p,"fps")!=0);
   if(PactBossFxPlan.decode(PactBossFxPlan.encode(s))==null)continue;
   PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book("~B"+PactBossFxPlan.encode(s)));
  }
 }
 static int tint(int floor,int phase,int signature){
  return COLORS[Math.floorMod(signature+phase/5+(floor-1)/500,COLORS.length)];
 }
 static void cue(ServerLevel l,Room r,Titan.Life life,int step){
  int f=Math.max(5,r.plan.n);
  if(r.chief==null||life.cast<0)return;
  Voice v=voice(f);
  visual(l,r,life.phase,life.turn,0,life.cast,step,life.centerX-r.x,life.centerZ,
   step==2?22:Math.max(20,life.left*20+2),tint(f,life.phase,life.signature));
  for(var id:r.party){
   var p=l.m_7654_().m_6846_().m_11259_(id);
   if(p==null||!PactAscent.inRoom(p,r))continue;
   Isekai.cmd(p,"playsound minecraft:block."+v.sound()+" hostile @s ~ ~ ~ 0.55 "+((v.pitch()+step*13)/100.0));
   if(step==1)Isekai.bar(p,"§e⚠ "+Titan.MOVE[life.cast]+" • 1s");
  }
 }
 static void special(ServerLevel l,Room r,Titan.Life life,int stage){
  if(r.chief==null)return;
  visual(l,r,life.phase,life.turn,0,Math.floorMod(life.signature,10),stage,
   r.chief.m_20185_()-r.x-.5,r.chief.m_20189_()-.5,stage==3?38:24,tint(r.plan.n,life.phase,life.signature));
 }
 static void cancelTitan(LivingEntity boss){
  if(!(boss.m_9236_() instanceof ServerLevel l))return;
  for(Room r:PactAscent.runs.keySet())if(r.chief==boss){
   var life=Titan.alive.get(boss);
   if(life!=null)visual(l,r,life.phase,life.turn,0,0,6,0,0,1,tint(r.plan.n,life.phase,life.signature));
   break;
  }
 }
 static void ritual(ServerLevel l,Room r,Titan.Life life,int mode,int turn,int left,boolean hit){
  visual(l,r,life.phase,turn,1,mode,hit?2:left==1?1:0,0,0,hit?22:Math.min(102,left*20+2),tint(r.plan.n,life.phase,life.signature+mode));
 }
 static void profile(ServerLevel l,Room r,TowerProfiles.Profile p,double ax,double az,int round,int phase,int left){
  visual(l,r,phase,round,2,p.move().ordinal(),left==0?2:left==1?1:0,ax,az,left==0?22:Math.min(82,left*20+2),p.color());
 }
 static void myth(ServerLevel l,Room r,Combat.Cast cast){
  visual(l,r,cast.phase,cast.cycle,3,cast.form,cast.left==0?2:cast.left==1?1:0,cast.a,cast.b,cast.left==0?22:Math.min(82,cast.left*20+2),tint(r.plan.n,cast.phase,cast.form+Boss13.family(r.plan.depth)));
 }
 @FunctionalInterface interface SafeArea{boolean safe(double x,double z);}
 record Mark(double x,double z,boolean safe){}
 static final DustParticleOptions SAFE_DUST=new DustParticleOptions(new Vector3f(.19f,1,.66f),1.3f),
  DANGER_DUST=new DustParticleOptions(new Vector3f(1,.16f,.22f),1.5f);
 static final int[] COLORS={0xFFD66B,0x69B9FF,0xEA66FF,0xFF7857,0x85F8D8,0xD6EAFF,0xAA8DFF,0xF2F8AA,0xFF84BC,0x88FFEE};
 static DustParticleOptions dust(int rgb,float size){
  return new DustParticleOptions(new Vector3f((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f),size);
 }
 static void particle(ServerPlayer p,DustParticleOptions dust,double x,double y,double z,int count){
  if(p.f_8906_==null)return;
  p.f_8906_.m_9829_(new ClientboundLevelParticlesPacket(dust,false,x,y,z,.08f,.06f,.08f,0,count));
 }
 // Draw the caster's own sigil in three meaningful stages rather than repeating
 // the same cloud. At most 20 paired particles per recipient, no persistent entities.
 static void signature(Room r,List<ServerPlayer> players,int step){
  if(r.chief==null||players.isEmpty())return;
  int code=Math.max(0,r.plan.n/5-1),chapter=Math.min(4,code/100);
  int n=r.plan.n%500==0?20:12;
  var tint=dust(COLORS[code%COLORS.length],step==2?1.65f:1.1f);
  var highlight=dust(COLORS[(code+3)%COLORS.length],.75f);
  for(int j=0;j<n;j++){
   double a=2*Math.PI*j/n+code%10*.19,rad=(step==0?1.25:step==1?2.0:3.4)+.28*Math.cos((chapter+3)*a);
   double x=Math.cos(a)*rad,z=Math.sin(a)*rad,y=step==0?.7+2.3*j/n:step==1?1.25+.55*Math.sin(a*2):.35+.65*Math.abs(Math.sin(a*3));
   if(chapter==1&&j%2!=0){x*=1.18;z*=1.18;}
   for(var p:players){
    particle(p,tint,r.chief.m_20185_()+x,r.chief.m_20186_()+y,r.chief.m_20189_()+z,1);
    if(j%2==0)particle(p,highlight,r.chief.m_20185_()+x*.7,r.chief.m_20186_()+y+.25,r.chief.m_20189_()+z*.7,1);
   }
  }
 }
 static List<Mark> geometry(Room r,double px,double pz,SafeArea area){
  var marks=new ArrayList<Mark>();
  // Exact danger predicate, sampled around the actual player and center. Use
  // the nearest boundary first, bounded strictly even on 100x100 arenas.
  int cx=(int)Math.round(px),cz=(int)Math.round(pz);
  var seen=new HashSet<Long>();
  for(int origin=0;origin<2;origin++){
   int bx=origin==0?cx:0,bz=origin==0?cz:0;
   for(int x=bx-10;x<=bx+10;x++)for(int z=bz-10;z<=bz+10;z++){
    if(x<PactTerrain.lo(r)||x>PactTerrain.hi(r)||z<PactTerrain.lo(r)||z>PactTerrain.hi(r))continue;
    long key=((long)x<<32)|(z&0xffffffffL);if(!seen.add(key))continue;
    boolean safe=area.safe(x,z);
    if(area.safe(x-1,z)==safe&&area.safe(x+1,z)==safe&&area.safe(x,z-1)==safe&&area.safe(x,z+1)==safe)continue;
    marks.add(new Mark(x,z,safe));
   }
  }
  marks.sort(Comparator.comparingDouble(m->Math.hypot(m.x-px,m.z-pz)));
  return List.copyOf(marks.subList(0,Math.min(36,marks.size())));
 }
 static void drawGeometry(Room r,List<ServerPlayer> players,SafeArea area){
  for(var p:players)if(p.f_8906_!=null&&PactAscent.inRoom(p,r))
   for(var m:geometry(r,p.m_20185_()-r.x-.5,p.m_20189_()-.5,area))
    particle(p,m.safe?SAFE_DUST:DANGER_DUST,r.x+.5+m.x,80.35,.5+m.z,1);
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
