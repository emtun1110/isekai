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
  String sound=switch(PactCareerCatalog.theme(kit)){
   case STEEL,BLADE,SWORD,TWIN -> "item.trident.throw";
   case BLOOD,ECLIPSE,PACT -> "entity.zombie.attack_iron_door";
   case GUARD,PALADIN,BARRIER -> "item.shield.block";
   case FIRE -> "entity.blaze.shoot";
   case FROST -> "block.glass.break";
   case SPACE,SHADOW,VEIL -> "entity.enderman.teleport";
   case ARROW,SNIPER,HUNT,MARKSMAN -> "entity.arrow.shoot";
   case VENOM,CURSE,NECRO -> "entity.witch.throw";
   case MUSIC -> "block.note_block.chime";
   case SPIRIT,SUMMON -> "entity.evoker.prepare_summon";
   case HOLY,LIGHT,SAINT -> "block.amethyst_block.chime";
   case ARCANE,PRISM,ELEMENT -> "block.beacon.activate";
  };
  Isekai.cmd(p,String.format(Locale.ROOT,"playsound minecraft:%s master @s ~ ~ ~ %.2f %.2f",sound,slot==4?.9:.55,slot==4?.72:1+.08*slot));
  var packet=new PactWire.Book(body.toString());var room=PactEncounter.room(p);
  for(var q:p.m_284548_().m_6907_())if(q.f_8906_!=null&&p.m_20280_(q)<=2304&&PactEncounter.room(q)==room&&(q==p||!selfOnly&&Pact.n(q,"fps")==0))
   PactWire.channel.send(PacketDistributor.PLAYER.with(()->q),packet);
 }
}
