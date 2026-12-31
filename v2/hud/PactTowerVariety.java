package vn.isekai;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import vn.isekai.TowerProfiles.Profile;

/** Narrow tower-only runtime hooks. Each profile augments one original encounter slot. */
final class PactTowerVariety {
 static final String MARK="ik_b2_profile";
 private static final DustParticleOptions SAFE=dust(0x7cf1c5,0.95f);
 private static final Map<Isekai.Room,java.lang.ref.WeakReference<LivingEntity>> masks=new WeakHashMap<>();
 private static final Map<Isekai.Room,MobCast> casts=new WeakHashMap<>();
 static final class MobCast {
   int wave, next, resolve, round;
   double a,b;
   Profile profile;
   boolean elite;
   LivingEntity source;
 }
 private static boolean tower(ServerLevel level){return Isekai.dim(level).equals("isekai:tower");}
 static Profile profile(Isekai.Room room, boolean boss, boolean elite, int slot){
   if(boss){String nativeBoss=PactMutants.bossSpecies(room.plan.depth);if(nativeBoss!=null)return TowerProfiles.nativeBoss(nativeBoss);}
   // A wave owns exactly one announced ability/mask. A common slot must
   // never advertise a cast while the real elite has priority.
   if(!boss&&!elite&&room.spire.elite>0)return null;
   var chosen=TowerProfiles.pick(room.plan.depth,room.phase,boss,elite,slot);
   // All real elite slots have a telegraphed ability, even early floors.
   if(chosen==null&&elite&&!boss&&slot==0)
     chosen=TowerProfiles.pick(room.plan.depth.max(java.math.BigInteger.valueOf(15)),1,false,true,0);
   return chosen;
 }
 private static List<LivingEntity> foes(ServerLevel level,Isekai.Room room){
   var box=new AABB(room.x-52,74,-52,room.x+52,92,52);
   return level.m_6443_(LivingEntity.class,box,e->e.m_6084_()&&e.m_19880_().contains("ik_room_"+room.id)
     &&e.m_19880_().contains("ik_foe"));
 }
 static void labelFoes(ServerLevel level,Isekai.Room room){
   if(!tower(level))return;
   for(var foe:foes(level,room)){
     PactTowerStats.reconcile(foe);
     PactWild.label(foe,room.plan.depth.toString(),0,net.minecraft.ChatFormatting.AQUA);
   }
 }
 static int summon(ServerLevel level,Isekai.Room room,String command,boolean boss,int slot){
   if(!PactTowerStats.reach(level,room))return 0;
   int result=summonProfile(level,room,command,boss,slot);
   if(result>0)labelFoes(level,room);
   return result;
 }
 private static int summonProfile(ServerLevel level,Isekai.Room room,String command,boolean boss,int slot){
   if(PactTerrain.hi(room)<8){
     command=command.replace(" ~-8 ~ ~2 "," ~-5 ~ ~0 ").replace(" ~8 ~ ~2 "," ~5 ~ ~0 ")
       .replace(" ~0 ~ ~-7 "," ~0 ~ ~-6 ");
   }
   boolean sky=PactSky.nativeMob(room,slot);
   boolean elite=!boss&&slot==0&&room.spire.elite>0;
   Profile p=tower(level)&&(!room.plan.bossWave(room.phase)||boss)?profile(room,boss,elite,slot):null;
   boolean tactics=!boss&&tower(level)&&TowerCombatRoles.enabled(room.plan.depth);
   var role=TowerCombatRoles.pick(room.plan.depth,room.phase,slot,elite);
   List<LivingEntity> before=boss?List.of():foes(level,room);
   int result=tower(level)?PactMutants.summon(level,room,command,boss,elite,slot):0;
   if(result<=0&&tactics&&!elite&&!(sky&&slot<=1)){
     String tactical=TowerCombatRoles.command(command,role);
     if(!tactical.equals(command))result=Isekai.at(level,room,tactical);
   }
   if(result<=0&&sky)result=PactSky.spawn(level,room,command,slot);
   if(result<=0)result=Expedition.summon(level,room,command,boss,slot);
   if(result<=0)return result;
   LivingEntity actor=room.chief;
   if(!boss){
     var spawned=foes(level,room).stream().filter(e->!before.contains(e)).toList();
     if(spawned.size()!=1)return result;
     actor=spawned.get(0);
   }
   if(actor==null||!actor.m_6084_()||!actor.m_19880_().contains("ik_foe")
     ||!actor.m_19880_().contains("ik_room_"+room.id)
     ||boss!=actor.m_19880_().contains("ik_chief"))return result;
   double nativeSpeed=PactTowerStats.nativeSpeed(actor);
   if(tactics&&sky&&slot<=1&&!elite)role=TowerCombatRoles.nativeRole(actor,role);
   if(tactics&&!PactMutants.towerActor(actor))TowerCombatRoles.apply(actor,role);
   if(!boss&&tower(level))PactTowerStats.apply(level,room,actor,elite,nativeSpeed);
   boolean mutantBoss=boss&&PactMutants.towerActor(actor);
   if(p==null&&!mutantBoss)return result;
   if(p==null)p=TowerProfiles.nativeBoss(PactMutants.id(actor).m_135815_());
   String name=(tactics?role.label+" • ":"")+p.name();
   if(boss||elite)name+=" • "+actor.m_7755_().getString();
   if(PactMutants.towerActor(actor))name=(boss?"Thủ lĩnh đột biến":"Tinh anh đột biến")+" • "+PactMutants.name(actor)+" • "+p.name();
   actor.m_6593_(Component.m_237113_(name));
   actor.m_19880_().add(MARK);
   if(!boss){
     masks.put(room,new java.lang.ref.WeakReference<>(actor));
     String tag="ik_mask_"+room.id;
     String item="{id:\"minecraft:knowledge_book\",Count:1b,tag:{CustomModelData:"+TowerProfiles.model(p)+"}}";
     String mask="@e[type=minecraft:item_display,tag="+tag+",limit=1]";
     Isekai.at(level,room,"kill "+mask);
     if(Isekai.at(level,room,"summon item_display ~ ~2 ~ {Tags:[\"ik_guard\",\""+tag+"\"],item:"+item+",billboard:\"vertical\",brightness:{sky:15,block:14},transformation:{translation:[0f,.38f,0f],scale:[1.15f,1.15f,1.15f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}")>0
        &&Isekai.at(level,room,"ride "+mask+" mount "+Isekai.id(actor))<=0)Isekai.at(level,room,"kill "+mask);
   }
   if(!boss&&room.plan.n>=200){
     String[] crests={"packed_ice","purple_stained_glass","magma_block","dripstone_block","glowstone","polished_blackstone","oxidized_copper","amethyst_block"};
     Isekai.at(level,room,"particle minecraft:block "+crests[p.hit().ordinal()]+" "+actor.m_20185_()+" "+(actor.m_20186_()+1)+" "+actor.m_20189_()+" .35 .5 .35 .04 16");
   }
   return result;
 }
 static String forecast(java.math.BigInteger floor){
   if(floor.signum()<=0||floor.mod(java.math.BigInteger.valueOf(5)).signum()!=0)return "";
   String nativeBoss=PactMutants.bossSpecies(floor);
   if(nativeBoss!=null)return PactMutants.bossName(nativeBoss)+" • "+TowerProfiles.nativeBoss(nativeBoss).move().cue;
   var profile=TowerProfiles.pick(floor,1,true,false,0);
   return profile==null?Rift.title(new Stage(floor,false,false)):profile.name()+" • "+profile.move().cue;
 }
 static boolean participant(ServerLevel level,Isekai.Room room,ServerPlayer p){
   return p.m_284548_()==level&&p.m_6084_()&&!p.m_5833_()&&!PactRescue.fallen(p)&&Isekai.val(p,"inside")==1
     &&room.party.contains(Isekai.id(p))
     &&PactTerrain.inside(room,x(room,p),p.m_20186_(),z(p));
 }
 static List<ServerPlayer> participants(ServerLevel l,Isekai.Room r,List<ServerPlayer> players){
   return players.stream().filter(p->participant(l,r,p)).limit(5).toList();
 }
 private static double aim(Isekai.Room r,double n){
   return Math.min(PactTerrain.hi(r)-1,Math.max(PactTerrain.lo(r)+1,n));
 }
 private static double x(Isekai.Room r,Entity p){return p.m_20185_()-r.x-.5;}
 private static double z(Entity p){return p.m_20189_()-.5;}
 private static boolean marked(Isekai.Room room, LivingEntity e){
   return e!=null&&e.m_6084_()&&e.m_19880_().contains("ik_room_"+room.id)&&e.m_19880_().contains("ik_foe")
     &&e.m_19880_().contains(MARK);
 }
 private static Profile boss(Isekai.Room room){
   return room!=null&&marked(room,room.chief)&&room.plan.bossWave(room.phase)?profile(room,true,false,0):null;
 }

 // This hook wraps only Isekai's existing once-per-second tower call, not Forge global combat.
 static void tick(ServerLevel level,Isekai.Room room,List<ServerPlayer> players){
   labelFoes(level,room);
   var owner=masks.get(room);
   if(owner!=null&&!marked(room,owner.get())){
     masks.remove(room);
     Isekai.at(level,room,"kill @e[type=minecraft:item_display,tag=ik_mask_"+room.id+"]");
   }
   if(PactSky.quiet(room)){casts.remove(room);return;}
   if(!tower(level)){Combat.tick(level,room,players);return;}
   // Combat samples a player position before announcing an area. Never aim at a veiled player.
   // Leave already announced coordinates untouched.
   if(room.chief!=null && room.plan.bossWave(room.phase))
     players=players.stream().filter(p->!PactShadowVeil.active(p)).toList();
   if(boss(room)!=null){bossCadence(level,room,participants(level,room,players));casts.remove(room);return;}
   bossCadence(level,room,players);
   if(room.phase<1||room.plan.bossWave(room.phase)||room.dead>=room.expected){casts.remove(room);return;}
   Profile eliteProfile=room.spire.elite>0?profile(room,false,true,0):null;
   boolean elite=eliteProfile!=null;
   Profile profile=elite?eliteProfile:profile(room,false,false,1);
   if(profile==null){casts.remove(room);return;}
   List<ServerPlayer> live=participants(level,room,players);
   var rift=Rift.runs.get(room);
   if(live.isEmpty()||room.eclipse.timer>0||rift!=null&&rift.trigger>0&&rift.trigger>=rift.round){casts.remove(room);return;}
   var state=casts.computeIfAbsent(room,k->new MobCast());
   if(state.wave!=room.phase){
     state.wave=room.phase;state.profile=profile;state.elite=elite;
     state.next=room.seconds+(elite?4:5);state.round=0;state.resolve=0;
     state.source=foes(level,room).stream().filter(e->marked(room,e)&&elite==e.m_19880_().contains("ik_elite")).findFirst().orElse(null);
   }
   if(!marked(room,state.source)||!PactTerrain.inside(room,x(room,state.source),state.source.m_20186_(),z(state.source))){
     state.resolve=0;return;
   }
   if(state.resolve==0&&room.seconds>=state.next){
     var target=live.get(state.round%live.size());
     state.a=aim(room,x(room,target));state.b=aim(room,z(target));
     state.round++;
     state.resolve=room.seconds+(elite?3:2);
     for(var p:live)sound(p,.9);
   }
   if(state.resolve==0)return;
   int left=state.resolve-room.seconds;
   draw(live,room,state.profile,state.a,state.b,state.round,1,left==0);
   if(left>0){
     for(var p:live)warning(p,room,state.profile,state.a,state.b,state.round,1,left);
     return;
   }
   boolean missed=false;
   for(var p:live){
     if(!TowerProfiles.danger(state.profile,x(room,p),z(p),state.a,state.b,state.round,1))continue;
     missed=true;
     switch(state.profile.hit()){
       case SLOW -> Isekai.fx(p,"slowness",2,0);
       case WEAK -> Isekai.fx(p,"weakness",2,0);
       case STRIKE -> Isekai.cmd(p,"damage @s "+(state.elite?3:2)+" minecraft:magic");
       case STAGGER -> {Isekai.fx(p,"slowness",1,0);Combat.fighter(p).chain=0;}
       case GLOW -> Isekai.fx(p,"glowing",3,0);
       case BREAK -> {Isekai.fx(p,"mining_fatigue",2,0);Combat.fighter(p).chain=0;}
       case HASTE,FORTIFY -> {} // dodge interrupts this cast, otherwise the source alone gets a brief buff
     }
   }
   if(missed&&TowerCombatRoles.enabled(room.plan.depth)){
     var role=TowerCombatRoles.of(state.source);
     // Hộ vệ links one nearby real ally only; killing interrupt caster
     // prevents the shield. Other roles retain their telegraphed attack.
     if(role==TowerCombatRoles.Role.PROTECTOR)foes(level,room).stream()
       .filter(a->a!=state.source&&a.m_20280_(state.source)<=36).min(java.util.Comparator.comparingDouble(a->a.m_20280_(state.source)))
       .ifPresent(a->Isekai.at(level,room,"effect give "+Isekai.id(a)+" resistance 3 0 true"));
     // A summoned fang is a real short-lived attack, never an extra foe,
     // loot source or objective counter. It appears only at the announced
     // location, with the victim guard in PactMutants.
     if(role==TowerCombatRoles.Role.SUMMONER)Isekai.at(level,room,
       "summon minecraft:evoker_fangs ~"+state.a+" ~ ~"+state.b+" {Tags:[\"ik_guard\",\"ik_role_fang\",\"ik_room_"+room.id+"\"],Warmup:6}");
   }
   if(missed&&(state.profile.hit()==TowerProfiles.Hit.HASTE||state.profile.hit()==TowerProfiles.Hit.FORTIFY))
     Isekai.at(level,room,"effect give @e[tag="+MARK+",tag=ik_foe,tag=ik_room_"+room.id+",distance=..74,limit=1] "
       +(state.profile.hit()==TowerProfiles.Hit.HASTE?"speed":"resistance")+" 3 0 true");
   state.resolve=0;
   state.next=room.seconds+TowerProfiles.mobCooldown(elite,live.size(),room.plan.depth);
 }

 // Rebalance only the rest between already-resolved boss attacks. Do not
 // shorten warnings, substitute moves, or modify Eclipse/rift cancellation.
 private static void bossCadence(ServerLevel level,Isekai.Room room,List<ServerPlayer> players){
   var before=Combat.casts.get(room);
   // Do not begin a new scripted profile cast while a native mutant's
   // authoritative Titan warning is active. Already announced attacks
   // resolve normally; native AI remains enabled and bounded separately.
   if(room.chief!=null&&PactMutants.towerActor(room.chief)&&before!=null&&before.left==0){
     var life=Titan.alive.get(room.chief);
     if(life!=null&&life.cast>=0)before.next=Math.max(before.next,before.age+Math.max(2,life.left+2));
   }
   boolean resolving=before!=null&&before.left==1&&room.chief!=null&&room.plan.bossWave(room.phase);
   Combat.tick(level,room,players);
   if(!resolving||before!=Combat.casts.get(room)||before.left!=0)return;
   var rift=Rift.runs.get(room);
   if(room.eclipse.timer>0||rift!=null&&rift.trigger>0&&rift.trigger>=rift.round)return;
   int delay=before.next-before.age;
   if(delay>4)before.next=before.age+TowerProfiles.bossDelay(delay,room.plan.depth);
 }
 // The baseline still owns phase changes, dodge credits, ward/riposte and reward handling.
 static int next(Isekai.Room room,Combat.Cast cast){
   Profile p=boss(room);
   if(p==null)return Boss13.next(room,cast);
   return switch(p.hit()){
     case STRIKE -> 3;
     case STAGGER -> (cast.cycle&1)==0?1:8;
     case SLOW -> 7;
     case WEAK -> 4;
     case BREAK -> 9;
     case GLOW -> 10;
     default -> 6;
   };
 }
 static void success(ServerPlayer p,Isekai.Room room,Combat.Fighter fighter,Combat.Cast cast){
   Boss13.success(p,room,fighter,cast);
   Profile profile=boss(room);
   if(profile!=null&&profile.move()==TowerProfiles.Move.ISLANDS)cast.window=Math.max(cast.window,3);
 }
 static String readout(String text,int[] data,Isekai.Room room){
   if(boss(room)!=null){
     // The old numeric widget only knows legacy Myth.FORM/HINT. Suppress that duplicate
     // for a profile, leaving every other HUD field and the new action-bar cue intact.
     data[0]=0;data[1]=0;
   }
   return Readout.append(text,data);
 }
 static boolean safe(int form,double x,double z,double a,double b,Isekai.Room room,Combat.Cast cast){
   Profile p=boss(room);
   return p==null?PactBossFxPlan.mythSafe(form,x,z,a,b):!TowerProfiles.danger(p,x,z,a,b,cast.cycle,cast.phase);
 }
 static String title(String fallback,Isekai.Room room){
   Profile p=boss(room);
   return p==null?fallback:p.name();
 }
 static String hint(String fallback,Isekai.Room room){
   Profile p=boss(room);
   return p==null?fallback:p.move().cue;
 }
 static void show(ServerLevel level,Isekai.Room room,List<ServerPlayer> players,Combat.Cast cast,String command){
   Profile p=boss(room);
   if(p==null){
     if(!tower(level)||room.chief==null){Boss13.show(level,room,players,cast,command);return;}
     PactSignals.myth(level,room,cast);
     if(cast.left==1)for(var user:players)sound(user,1.8);
     return;
   }
   PactSignals.profile(level,room,p,cast.a,cast.b,cast.cycle,cast.phase,cast.left);
   if(cast.left==1)for(var user:players)sound(user,1.8);
 }
 private static void warning(ServerPlayer p,Isekai.Room r,Profile profile,double a,double b,int round,int phase,int left){
   boolean danger=TowerProfiles.danger(profile,x(r,p),z(p),a,b,round,phase);
   Isekai.bar(p,(danger?"§cNguy hiểm  ":"§aAn toàn  ")+profile.name()+" · "+left+"s · "+profile.move().cue);
 }
 private static void sound(ServerPlayer p,double pitch){
   Isekai.cmd(p,"playsound minecraft:block.note_block.bell hostile @s ~ ~ ~ 0.6 "+pitch);
 }
 private static DustParticleOptions dust(int rgb,float radius){
   return new DustParticleOptions(new Vector3f(((rgb>>>16)&255)/255f,((rgb>>>8)&255)/255f,(rgb&255)/255f),radius);
 }
 private static void draw(List<ServerPlayer> players,Isekai.Room room,Profile profile,double a,double b,int round,int phase,boolean hit){
   if(players.isEmpty())return;
   var danger=dust(profile.color(),hit?1.8f:1.25f);
   if(profile.move()==TowerProfiles.Move.ISLANDS&&!hit){
     // Mirrored rune pillars: visible above ground fog, still pure particles (no entities).
     double spread=round%3==1?5.8:4.4, offset=(round&1)==0?-.7:.7;
     for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
       emit(players,SAFE,room.x+.5+sx*spread+offset,80.8,.5+sz*spread,4);
       emit(players,danger,room.x+.5+sx*2,81.1,.5+sz*8.5,3);
     }
   }
   // At most 81 markers and 5 recipients. Sample the same geometry used for the actual hit.
   for(int ix=-4;ix<=4;ix++)for(int iz=-4;iz<=4;iz++){
     double stride=(PactTerrain.hi(room)-.32)/4;
     double x=ix*stride,z=iz*stride;
     boolean red=TowerProfiles.danger(profile,x,z,a,b,round,phase);
     if(!red&&(hit||TowerProfiles.danger(profile,x+.85,z,a,b,round,phase)==red
       &&TowerProfiles.danger(profile,x-.85,z,a,b,round,phase)==red
       &&TowerProfiles.danger(profile,x,z+.85,a,b,round,phase)==red
       &&TowerProfiles.danger(profile,x,z-.85,a,b,round,phase)==red))continue;
     emit(players,red?danger:SAFE,x+room.x+.5,hit?80.55:80.12,z+.5,hit?2:1);
   }
 }
 private static void emit(List<ServerPlayer> players,DustParticleOptions dust,double x,double y,double z,int count){
   var packet=new ClientboundLevelParticlesPacket(dust,false,x,y,z,.14f,.08f,.14f,0,count);
   for(var user:players)if(user.f_8906_!=null)user.f_8906_.m_9829_(packet);
 }
 private PactTowerVariety(){}
}
