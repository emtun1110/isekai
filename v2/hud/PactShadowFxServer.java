package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import static vn.isekai.PactShadowFxPlan.*;

/** Only sends cosmetic start/stop packets, never handles combat. */
final class PactShadowFxServer {
 private PactShadowFxServer(){}
 static String audioId(int kind){
  return switch(kind){
   case REVEAL,BLINK,MARK,CHARGE -> "isekai:gear_arcane";
   case DASH,STAB -> "isekai:gear_thrust";
   case COMBO -> "isekai:gear_dual";
   case IMPACT -> "isekai:gear_heavy";
   default -> "";
  };
 }
 static void play(ServerPlayer p,int kind,Vec3 origin,Vec3 target,int targetId,int duration,int variation){
  if(p.f_8906_==null||PactWire.channel==null||duration<=0)return;
  if((PactShadowVeil.active(p)||p.m_20145_())&&kind!=VANISH)return;
  var d=p.m_20154_();
  String data=String.format(Locale.ROOT,"~h%d|%d|%d|%d|%.3f|%.3f|%.3f|%.3f|%.3f|%.3f|%.5f|%.5f|%d",
   p.m_19879_(),kind,targetId,Math.min(300,duration),origin.f_82479_,origin.f_82480_,origin.f_82481_,
   target.f_82479_-origin.f_82479_,target.f_82480_-origin.f_82480_,target.f_82481_-origin.f_82481_,d.f_82479_,d.f_82481_,variation);
  send(p,data,kind==VANISH&&p.m_20145_());
  String sound=audioId(kind);
  // Caster-only feedback remains at the original lifecycle point.
  if(!sound.isEmpty())Isekai.cmd(p,String.format(Locale.ROOT,"playsound %s master @s ~ ~ ~ %.2f %.2f",sound,kind==IMPACT?.50:.31,kind==CHARGE?.65:.9+.06*variation));
 }
 static void stop(ServerPlayer p,int kind){if(PactWire.channel!=null&&p.f_8906_!=null)send(p,"~h"+p.m_19879_()+"|"+(-kind),false);}
 private static void send(ServerPlayer p,String data,boolean selfOnly){
  var packet=new PactWire.Book(data);
  var room=PactEncounter.room(p);
  for(var q:p.m_284548_().m_6907_())if(q.f_8906_!=null&&p.m_20280_(q)<=4096&&PactEncounter.room(q)==room&&(q==p||!selfOnly&&Pact.n(q,"fps")==0))
   PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),packet);
 }
}
