package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

/** One bounded packet per cast per nearby viewer. Cosmetic only. */
final class PactCareerVisualServer {
 private PactCareerVisualServer(){}
 private static boolean hidden(ServerPlayer p){
  return PactShadowVeil.active(p)||p.m_20145_()||p.m_21124_(net.minecraft.world.effect.MobEffects.f_19609_)!=null;
 }
 private static void append(StringBuilder body,Vec3 origin,Vec3 target){
  var d=new Vec3(target.f_82479_-origin.f_82479_,target.f_82480_-origin.f_82480_,target.f_82481_-origin.f_82481_);
  if(!Double.isFinite(d.m_82556_())||d.m_82556_()>1024)return;
  if(body.charAt(body.length()-1)!='|')body.append(';');
  body.append(String.format(Locale.ROOT,"%.3f,%.3f,%.3f",d.f_82479_,d.f_82480_,d.f_82481_));
 }
 static String audioId(PactCareerCatalog.Theme theme){
  return switch(theme){
   case STEEL,BLADE,SWORD -> "isekai:gear_blade";
   case TWIN -> "isekai:gear_dual";
   case BLOOD,PACT,SPACE,VEIL,VENOM,CURSE,NECRO,SPIRIT,SUMMON,ARCANE -> "isekai:gear_arcane";
   case ECLIPSE,SHADOW -> "isekai:gear_scythe";
   case LIGHT,ELEMENT -> "isekai:gear_storm";
   case HOLY,SAINT -> "isekai:gear_guard";
   case GUARD,PALADIN,BARRIER -> "isekai:gear_guard";
   case FIRE -> "isekai:gear_flame";
   case FROST,PRISM -> "isekai:gear_frost";
   case ARROW,HUNT -> "isekai:gear_bow";
   case SNIPER,MARKSMAN -> "isekai:gear_crossbow";
   case MUSIC -> "minecraft:block.note_block.chime";
  };
 }
 static void play(ServerPlayer p,int kit,int slot,Vec3 dir,int range,List<Mob> targets,int duration,List<ServerPlayer> allies){
  if(PactWire.channel==null||p.f_8906_==null||kit==26)return;
  Vec3 o=p.m_20182_();
  var body=new StringBuilder(String.format(Locale.ROOT,"~j%d|%d|%.3f|%.3f|%.3f|%.5f|%.5f|%d|%d|",kit,slot,
   o.f_82479_,o.f_82480_,o.f_82481_,dir.f_82479_,dir.f_82481_,range,PactCareerFxPlan.span(slot,duration)));
  var target=PactCareerCatalog.target(kit,slot);
  var effect=PactCareerFxPlan.skill(kit,slot).effect();
  boolean selfOnly=hidden(p)||effect==PactJobSkills.Effect.VEIL;
  // Same packet shape as before. For a team spell offsets now belong to its real
  // recipients; never include a hidden player's coordinates in a shared packet.
  if(target==PactCareerCatalog.Target.AID){
   for(var ally:allies.stream().limit(5).toList()){
    if(ally.m_284548_()!=p.m_284548_()||hidden(ally))continue;
    append(body,o,ally.m_20182_());
   }
  }else{
   for(var m:targets.stream().limit(6).toList()){
    // The original target list is server-selected; keep a killed target's last
    // point so the visible hit does not vanish on successful attacks.
    if(m.m_9236_()!=p.m_284548_()||m.m_20145_())continue;
    append(body,o,m.m_20182_());
   }
  }
  String sound=audioId(PactCareerCatalog.theme(kit));
  // Existing caster-only cue; retain vanilla MUSIC timbre at its original
  // level. Short original gear cues have stronger attack, so lower gain.
  boolean custom=sound.startsWith("isekai:");
  // Always send the caster's own confirmed scene once, independently of
  // viewer filters and the optional audio cue. Other viewers retain the
  // original same-dimension, distance, room, privacy and FPS predicates.
  var packet=new PactWire.Book(body.toString());var room=PactEncounter.room(p);
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),packet);
  if(Boolean.getBoolean("isekai.career0329.server"))System.out.println("CAREER0329 FX SENT "+body);
  if(!selfOnly)for(var q:p.m_284548_().m_6907_())if(q!=p&&q.f_8906_!=null&&p.m_20280_(q)<=2304&&PactEncounter.room(q)==room&&Pact.n(q,"fps")==0)
   PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),packet);
  Isekai.cmd(p,String.format(Locale.ROOT,"playsound %s master @s ~ ~ ~ %.2f %.2f",sound,
   custom?(slot==4?.64:.40):(slot==4?.9:.55),slot==4?.72:1+.08*slot));
 }
}
