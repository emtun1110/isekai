package vn.isekai;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class PactGearClient{
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
  var item=e.getItemStack();int grade=PactGearAffixes.grade(item);
  var out=e.getToolTip();if(out.isEmpty())return;
  // Only render official gear's legacy lore in the new notation; do not edit saved display NBT.
  boolean legacy=grade>0||PactGearIdentity.invalidTower(item)||Relics.tier(item)>0;
  var tag=item.m_41783_();int workshop=tag==null?0:tag.m_128451_("ik300");
  if(legacy||workshop>0){
   String nativeKey=workshop>0?PactGearIdentity.key(item):"";
   for(int i=1;i<out.size();i++){var old=out.get(i);String plain=old.getString(),shown=legacy?PactGearDetail.legacyLore(plain,PactKeys.menuBinding()):plain;
    if(workshop>0)shown=PactGearDetail.workshopLore(shown,workshop,nativeKey);
    if(!plain.equals(shown))out.set(i,Component.m_237113_(shown).m_6270_(old.m_7383_()));
   }
  }
  if(grade==0){
   if(PactGearIdentity.invalidTower(item))out.add(1,Component.m_237113_("§c"+PactGearIdentity.recoveryNotice(item)));
   else {int n=1;for(String s:PactGearAffixes.details(item))out.add(n++,Component.m_237113_(s));}
   return;
  }
  if(grade>=5)out.set(0,PactGearAffixes.coloredName(item.m_41786_().getString(),grade));
  int i=1;for(String s:PactGearAffixes.details(item))out.add(i++,Component.m_237113_(s));
  if(PactGearIdentity.tower(item)>0&&PactGearIdentity.key(item).startsWith("simplyswords:"))out.add(i++,Component.m_237113_("§eKhông chuyển Runic: giữ bậc Vọng Tinh, rèn tại Hội."));
  if(PactGearIdentity.protectRepair(item))out.add(i,Component.m_237113_("§eBảo vệ đồ quý: sửa bằng vật liệu trên đe/Mending; không dùng làm phôi ghép hoặc nguyên liệu."));
 }
 // Limit only the rendered text-only pop-up of identified RPG gear.
 // ItemTooltipEvent and saved NBT remain untouched; scrollable shop/Atlas
 // details still call the complete native tooltip path.
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void boundedTooltip(RenderTooltipEvent.GatherComponents e){
  if(PactGearAffixes.grade(e.getItemStack())<1)return;
  var mc=Minecraft.m_91087_();if(mc.f_91062_==null||mc.f_91080_ instanceof PactAppraisalScreen)return;
  var parts=e.getTooltipElements();for(var part:parts)if(part.left().isEmpty())return;
  var note=Component.m_237113_("Mở Thu mua → Chi tiết để xem đầy đủ");
  int width=PactTooltipBounds.nativeWidth(e.getScreenWidth(),e.getMaxWidth());
  // Use Forge's actual item tooltip font and native styled line splitting.
  // This remains safe even when the pointer makes Forge wrap narrower later.
  var font=net.minecraftforge.client.ForgeHooksClient.getTooltipFont(e.getItemStack(),mc.f_91062_);
  var rows=new ArrayList<Integer>(parts.size());int total=0,budget=PactTooltipBounds.rowBudget(e.getScreenHeight());
  for(var part:parts){int n=Math.max(1,font.m_92923_(part.left().orElseThrow(),width).size());rows.add(n);total+=n;if(total>budget)break;}
  int keep=PactTooltipBounds.prefixRows(rows,e.getScreenHeight(),Math.max(1,font.m_92923_(note,width).size()));
  if(keep<parts.size()){parts.subList(keep,parts.size()).clear();parts.add(com.mojang.datafixers.util.Either.left(note));e.setMaxWidth(width);}
 }
 // Native Forge Pre components are immutable. Preserve them and adjust
 // only the standard positioner anchor if the real 4px border would clip.
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void boundedTooltipPosition(RenderTooltipEvent.Pre e){
  if(PactGearAffixes.grade(e.getItemStack())<1||e.getTooltipPositioner()!=net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.f_262752_)return;
  int width=0,height=e.getComponents().size()==1?-2:0;for(var c:e.getComponents()){width=Math.max(width,c.m_142069_(e.getFont()));height+=c.m_142103_();}
  var a=PactTooltipBounds.clampDefault(e.getScreenWidth(),e.getScreenHeight(),e.getX(),e.getY(),width,height);
  if(a.x()!=e.getX())e.setX(a.x());if(a.y()!=e.getY())e.setY(a.y());
 }
 @SubscribeEvent public static void colors(RenderTooltipEvent.Color e){
  int grade=PactGearAffixes.grade(e.getItemStack());if(grade<1)return;
  var c=PactGearCatalog.palette(grade);
  e.setBackgroundStart(c.background());e.setBackgroundEnd(c.bottom());e.setBorderStart(c.border());e.setBorderEnd(grade==12?PactGearCatalog.nameColor(grade,4)|0xff000000:c.border());
 }
 static long tick;
 static Level trailWorld;
 private record Ribbon(int actor,int family,int kind,double x,double y,double z,long born,boolean major,PactCinematicGearFx.Scene scene){}
 private static final ArrayDeque<Ribbon> ribbons=new ArrayDeque<>();
 private static List<net.minecraft.world.entity.projectile.AbstractArrow> meshArrows=List.of();
 private record Flight(PactGearFxPlan.Cast cast,long born){}
 private static final ArrayDeque<Flight> flights=new ArrayDeque<>();

 private record SoundCue(int actor,double x,double y,double z,int family,int grade,boolean major,int priority){}
 private record SoundKey(int actor,String id){}
 private static final ArrayList<SoundCue> sounds=new ArrayList<>(18);
 private static final LinkedHashMap<SoundKey,Long> lastSound=new LinkedHashMap<>();
 private static int mode,remaining;
 private static long budgetTick=Long.MIN_VALUE;
 private static final PactFxFair.Cursor heldFair=new PactFxFair.Cursor(),dropFair=new PactFxFair.Cursor();
 private static void reset(){PactGearArrowState.clear();ribbons.clear();flights.clear();meshArrows=List.of();sounds.clear();lastSound.clear();heldFair.clear();dropFair.clear();budgetTick=Long.MIN_VALUE;}
 private static Level sync(){
  var mc=Minecraft.m_91087_();Level world=mc.f_91073_==null||mc.f_91074_==null?null:(Level)(Object)mc.f_91073_;
  if(world!=trailWorld){reset();trailWorld=world;}return world;
 }
 private static String dimension(Level world){return world.m_46472_().m_135782_().toString();}
 static void receiveCast(PactGearFxPlan.Cast f){var world=sync();if(world!=null)PactGearArrowState.cast(f,dimension(world),System.nanoTime());}
 static void receiveImpact(PactGearArrowState.Impact f){var world=sync();if(world!=null)PactGearArrowState.impact(f,dimension(world),System.nanoTime());}
 static void receiveArrow(UUID id,int f,int g){if(sync()!=null)PactGearArrowState.receive(id,f,g);}
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){trailWorld=null;reset();}
 static int density(){return CelestialFxSettings.get().density(Minecraft.m_91087_().f_91066_.m_231929_().m_231551_().m_35965_());}
 static void settingsChanged(){ribbons.clear();flights.clear();meshArrows=List.of();sounds.clear();budgetTick=Long.MIN_VALUE;}
 private static boolean enabled(CelestialFxPreferences.Layer layer){return CelestialFxSettings.enable(layer);}
 private static boolean claim(Level level){if(remaining<=0||!PactClientFxBudget.claim(level,level.m_46467_(),false))return false;remaining--;return true;}
 private static int motion(){return CelestialFxMotion.effective(CelestialFxSettings.get().motion(),mode);}
 private static void ribbon(int actor,int family,int kind,double x,double y,double z,long born,boolean major,PactCinematicGearFx.Scene scene){
  if(scene.parts().isEmpty())return;
  if(ribbons.size()>=10)ribbons.removeFirst();
  ribbons.addLast(new Ribbon(actor,family,kind,x,y,z,born,major,scene));
 }
 private static boolean visibleActor(int actor,Player self){
  if(actor==self.m_19879_())return true;
  var world=Minecraft.m_91087_().f_91073_;if(world==null)return false;
  var entity=world.m_6815_(actor);
  return entity instanceof Player p&&!concealed(p);
 }
 private static boolean showArrow(net.minecraft.world.entity.projectile.AbstractArrow arrow,Player self){
  return !(arrow.m_19749_() instanceof Player owner)||owner==self||!concealed(owner);
 }
 private static void sound(int actor,double x,double y,double z,int f,int g,boolean major,int priority){if(enabled(CelestialFxPreferences.Layer.AUDIO))sounds.add(new SoundCue(actor,x,y,z,f,g,major,priority));}
 private static double distance(Player player,double x,double y,double z){double a=x-player.m_20185_(),b=y-player.m_20186_(),c=z-player.m_20189_();return a*a+b*b+c*c;}
 private static void flushSound(Level level,Player player){
  if(sounds.isEmpty())return;
  long age=level.m_46467_();sounds.sort(Comparator.comparingInt(SoundCue::priority).thenComparingDouble(s->distance(player,s.x,s.y,s.z)));
  var selected=new ArrayList<SoundCue>();var seen=new HashSet<SoundKey>();
  for(var s:sounds){if(selected.size()>=6)break;var cue=PactGearFxPlan.sound(s.family,s.grade,s.major);var key=new SoundKey(s.actor,cue.id());
   var prior=lastSound.get(key);if(!seen.add(key)||prior!=null&&age>=prior&&age-prior<=2)continue;
   selected.add(s);lastSound.put(key,age);
  }
  while(lastSound.size()>64)lastSound.remove(lastSound.keySet().iterator().next());
  for(var s:selected){var cue=PactGearFxPlan.sound(s.family,s.grade,s.major);var event=ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("isekai",cue.id()));
   if(event!=null)level.m_7785_(s.x,s.y,s.z,event,SoundSource.PLAYERS,cue.volume()*(mode==2?.65f:mode==1?.85f:1)*PactGearFxPlan.audioGain(selected.size(),s.actor==player.m_19879_()),cue.pitch(),false);
  }
  sounds.clear();
 }
 private static void particles(Level level,double x,double y,double z,List<PactGearFxPlan.Point> points,int count){
  int n=Math.min(points.size(),Math.min(count,remaining));
  for(int i=0;i<n;i++){
   var pt=points.get(PactGearFxPlan.densityIndex(i,n,points.size()));double a=x+pt.x(),b=y+pt.y(),c=z+pt.z();var block=BlockPos.m_274561_(a,b,c);
   if(!level.m_46805_(block)||!level.m_8055_(block).m_60795_())continue;
   if(!claim(level))return;
   level.m_7106_(PactSignals.dust(pt.color(),pt.size()),a,b,c,0,0,0);
  }
 }
 private static void casts(Level level,Player player){
  // Search the entire bounded backlog, not only the oldest five, for the
  // actual local actor and nearest cues. Remaining fresh cues drain later.
  var pending=PactGearArrowState.takeCasts(5,System.nanoTime(),player.m_19879_(),player.m_20185_(),player.m_20186_(),player.m_20189_());
  for(int i=0;i<pending.size();i++){
   var cast=pending.get(i);boolean major=cast.kind()==PactGearFxPlan.G||cast.kind()==PactGearFxPlan.GUARD||cast.kind()==PactGearFxPlan.STAFF_SECONDARY;
   sound(cast.actor(),cast.x(),cast.y(),cast.z(),cast.family(),cast.grade(),major,cast.actor()==player.m_19879_()?(major?0:1):(major?2:3));
   // Air swing and ordinary launch obey the existing ordinary-impact switch,
   // so disabling the layer or selecting minimal density never adds hidden cost.
   if(!enabled(major?CelestialFxPreferences.Layer.CAST:CelestialFxPreferences.Layer.IMPACT))continue;
   ribbon(cast.actor(),cast.family(),cast.kind(),cast.x(),cast.y(),cast.z(),level.m_46467_(),major,(PactStaffSpell.available(cast.family(),cast.grade())&&(cast.kind()==PactGearFxPlan.STAFF_SECONDARY||cast.kind()==PactGearFxPlan.NORMAL_LAUNCH||cast.kind()==PactGearFxPlan.G))?PactStaffFx.scene(cast,mode,motion()):PactCinematicGearFx.scene(cast,mode,motion()));
   int available=Math.min(remaining,PactClientFxBudget.availableGeneric(level,level.m_46467_()));
   int quota=PactGearFxPlan.allowance(cast.grade(),mode);if(!major)quota=Math.max(7,quota/2);if(mode<2)quota=Math.min(quota,major?12:7); // meshes provide the silhouette; dust only accents
   if(cast.kind()==PactGearFxPlan.NORMAL_LAUNCH){
    if(PactStaffSpell.available(cast.family(),cast.grade()))continue;
    if(flights.size()>=8)flights.removeFirst();flights.addLast(new Flight(cast,level.m_46467_()));
   }else particles(level,cast.x(),cast.y(),cast.z(),PactGearFxPlan.frame(cast),PactGearFxPlan.fairQuota(available,pending.size()-i,quota));
  }
 }
 private static void vertex(VertexConsumer v,Matrix4f mat,PactGearFxPlan.Vertex p,double x,double y,double z,float fade){int c=p.color();v.m_252986_(mat,(float)(x+p.x()),(float)(y+p.y()),(float)(z+p.z())).m_6122_(c>>16&255,c>>8&255,c&255,(int)(255*p.alpha()*fade)).m_5752_();}
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;int density=density();if(density>=2)return;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null||trailWorld!=(Object)mc.f_91073_||ribbons.isEmpty()&&!enabled(CelestialFxPreferences.Layer.TRAIL))return;
  long now=trailWorld.m_46467_();var camera=event.getCamera().m_90583_();var self=(Player)(Object)mc.f_91074_;
  // Depth-tested position/color quads; no shader pack or post-processing.
  // Each scene is time-clipped and shares a strict frame budget. Self first,
  // then nearby scenes, with a fair remainder so other casters stay visible.
  var type=RenderType.m_269166_();var buffers=mc.m_91269_().m_110104_();var v=buffers.m_6299_(type);var mat=event.getPoseStack().m_85850_().m_252922_();
  int budget=density==0?540:240;
  var scenes=new ArrayList<>(ribbons);
  scenes.removeIf(s->!visibleActor(s.actor(),self)||!enabled(s.major()?CelestialFxPreferences.Layer.CAST:CelestialFxPreferences.Layer.IMPACT));
  scenes.sort(Comparator.<Ribbon>comparingInt(s->s.actor()==self.m_19879_()?0:1).thenComparingDouble(s->distance(self,s.x(),s.y(),s.z())));
  for(int i=0;i<scenes.size()&&budget>0;i++){var scene=scenes.get(i);double age=now-scene.born()+event.getPartialTick();
   if(age<0||age>=scene.scene().lifetime())continue;
   double x=scene.x()-camera.f_82479_,y=scene.y()-camera.f_82480_,z=scene.z()-camera.f_82481_;
   if(x*x+y*y+z*z>48*48)continue;
   int cap=Math.min(density==0?288:104,Math.max(1,budget/(scenes.size()-i)));
   var quads=PactCinematicGearFx.frame(scene.scene(),age,density,cap);
   for(var q:quads){vertex(v,mat,q.a(),x,y,z,1);vertex(v,mat,q.b(),x,y,z,1);vertex(v,mat,q.c(),x,y,z,1);vertex(v,mat,q.d(),x,y,z,1);}
   budget-=quads.size();
  }
  // Projectiles remain native: draw a narrow taper behind actual interpolated
  // tracked arrows, never a ray towards an assumed target.
  if(budget>=8&&enabled(CelestialFxPreferences.Layer.TRAIL)){
   for(var arrow:meshArrows){
    if(!arrow.m_6084_()||!showArrow(arrow,self)||arrow.m_20184_().m_82556_()<=.03)continue;
    var mark=PactGearArrowState.get(arrow.m_20148_());if(mark==null)continue;var vel=arrow.m_20184_();var position=arrow.m_20299_(event.getPartialTick());
    double x=position.f_82479_-camera.f_82479_,y=position.f_82480_-camera.f_82480_,z=position.f_82481_-camera.f_82481_;
    var quads=PactCinematicGearFx.arrow(mark.family(),mark.grade(),vel.f_82479_,vel.f_82480_,vel.f_82481_,density);if(quads.size()>budget)break;
    for(var q:quads){vertex(v,mat,q.a(),x,y,z,1);vertex(v,mat,q.b(),x,y,z,1);vertex(v,mat,q.c(),x,y,z,1);vertex(v,mat,q.d(),x,y,z,1);}
    budget-=quads.size();
   }
  }
  buffers.m_109912_(type);
 }
 @SubscribeEvent public static void ground(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;tick++;
  var mc=Minecraft.m_91087_();var level=sync();if(level==null)return;var player=(Player)(Object)mc.f_91074_;
  long age=level.m_46467_();if(age==budgetTick)return;budgetTick=age;
  mode=density();remaining=PactGearFxPlan.budget(mode);sounds.clear();ribbons.removeIf(r->age<r.born()||age-r.born()>=r.scene().lifetime());
  casts(level,player);ordinary(level,player);flightHeads(level);
  if(tick%2==0)arrows(level,player);
  flushSound(level,player);
  if(tick%5!=0)return;
  // Keep held visuals observable both in first person and for nearby players.
  // Never leak a concealed Ảnh Bộ player, and share the existing client budget.
  if(enabled(CelestialFxPreferences.Layer.HALO)){
  held(level,player);
  var others=level.m_6443_(Player.class,player.m_20191_().m_82400_(16),p->p!=player&&!concealed(p)&&(heldEligible(p.m_21205_())||heldEligible(p.m_21206_())));
  others.sort(Comparator.comparingDouble(player::m_20280_));
  for(var other:heldFair.choose(others,3))held(level,other);
  }
  if(tick%10!=0||!enabled(CelestialFxPreferences.Layer.DROP))return;
  var items=level.m_6443_(ItemEntity.class,player.m_20191_().m_82400_(16),d->PactGearAffixes.grade(d.m_32055_())>=5);
  items.sort(Comparator.comparingDouble(player::m_20280_));
  for(var d:dropFair.choose(items,4)){var stack=d.m_32055_();int g=PactGearAffixes.grade(stack),f=PactGearAffixes.family(stack);
   particles(level,d.m_20185_(),d.m_20186_(),d.m_20189_(),PactGearFxPlan.drop(f,g,mode,tick*.05),mode==0?6:mode==1?3:1);
  }
 }
 private static void ordinary(Level level,Player player){
  var pending=PactGearArrowState.takeImpacts(5,System.nanoTime(),player.m_19879_(),player.m_20185_(),player.m_20186_(),player.m_20189_());
  for(int i=0;i<pending.size();i++){
   var fx=pending.get(i);int f=fx.family(),g=fx.grade();
   if(fx.magic())sound(fx.actor(),fx.x(),fx.y(),fx.z(),f,g,false,fx.actor()==player.m_19879_()?1:3);
   if(!enabled(CelestialFxPreferences.Layer.IMPACT))continue;
   ribbon(fx.actor(),fx.family(),4,fx.x(),fx.y(),fx.z(),level.m_46467_(),false,PactCinematicGearFx.impact(f,g,fx.yaw(),fx.magic(),motion()));
   int available=Math.min(remaining,PactClientFxBudget.availableGeneric(level,level.m_46467_()));
   particles(level,fx.x(),fx.y(),fx.z(),PactGearFxPlan.hitSparks(f,g,fx.yaw()),PactGearFxPlan.fairQuota(available,pending.size()-i,mode==0?8:mode==1?5:3));
  }
 }
 // Render a compact moving orb/ring along the authoritative endpoint over just
 // a few ticks. It obeys ordinary FX and the same shared particle budget.
 private static void flightHeads(Level level){
  if(!enabled(CelestialFxPreferences.Layer.IMPACT)){flights.clear();return;}
  long age=level.m_46467_();flights.removeIf(f->age<f.born||age-f.born>PactGearFxPlan.flightTicks(f.cast));
  int pending=flights.size();
  for(var f:flights){
   var c=f.cast;int available=Math.min(remaining,PactClientFxBudget.availableGeneric(level,age));
   var pts=PactGearFxPlan.flightHead(c,age-f.born,mode);
   particles(level,c.x(),c.y(),c.z(),pts,PactGearFxPlan.fairQuota(available,pending--,mode==0?8:mode==1?6:4));
  }
 }
 private static void arrows(Level level,Player player){
  meshArrows=List.of();
  if(!enabled(CelestialFxPreferences.Layer.TRAIL)&&!enabled(CelestialFxPreferences.Layer.AUDIO))return;
  var arrows=level.m_6443_(net.minecraft.world.entity.projectile.AbstractArrow.class,player.m_20191_().m_82400_(32),a->PactGearArrowState.get(a.m_20148_())!=null&&a.m_20184_().m_82556_()>.03&&showArrow(a,player));
  arrows.sort(Comparator.comparingDouble(player::m_20280_));
  var nearby=arrows.stream().limit(mode==2?3:mode==1?5:8).toList();
  if(mode<2&&enabled(CelestialFxPreferences.Layer.TRAIL))meshArrows=nearby;
  for(var arrow:nearby){
   var mark=PactGearArrowState.get(arrow.m_20148_());if(mark==null)continue;var velocity=arrow.m_20184_();
   // Native launch sound is now substituted once at the actual release packet, no late arrow accent.
   if(!enabled(CelestialFxPreferences.Layer.TRAIL))continue;
   var points=PactGearFxPlan.trail(mark.family(),mark.grade(),velocity.f_82479_,velocity.f_82480_,velocity.f_82481_);
   particles(level,arrow.m_20185_(),arrow.m_20186_(),arrow.m_20189_(),points,mode==2?2:mode==1?3:4);
  }
 }
 @SubscribeEvent public static void nativeRelease(net.minecraftforge.event.PlayLevelSoundEvent.AtPosition event){
  if(!event.getLevel().f_46443_||event.getSound()==null)return;
  var alias=PactGearLaunchAudio.alias(event.getSound().m_203334_());if(alias==null)return;
  // Only dedicated release aliases can be translated. Existing G and ordinary
  // custom cues are not affected. Native pitch/volume pass through fallback.
  if(!enabled(CelestialFxPreferences.Layer.AUDIO)){event.setSound(net.minecraft.core.Holder.m_205709_(PactGearLaunchAudio.original(alias.equals("gear_release_crossbow"))));return;}
  event.setNewVolume(Math.min(event.getNewVolume(),.72f)*(density()==2?.75f:density()==1?.90f:1f));
  float multiplier=switch(alias){case "gear_release_frost"->1.10f;case "gear_release_storm"->1.15f;case "gear_release_shade"->.82f;case "gear_release_crossbow"->.94f;default->1f;};
  event.setNewPitch(Math.max(.5f,Math.min(2f,event.getNewPitch()*multiplier)));
 }
 private static boolean concealed(Player p){return !p.m_6084_()||p.m_20145_()||PactShadowVeilClient.hidden(p);}
 private static boolean heldEligible(ItemStack item){int f=PactGearAffixes.family(item);return PactGearAffixes.grade(item)>=5&&(PactGearCatalog.weapon(f)||f==12||f==20);}
 private static void held(Level level,Player player){
  if(concealed(player))return;
  int side=player.m_5737_().name().equals("LEFT")?-1:1;
  hand(level,player,player.m_21205_(),side);
  hand(level,player,player.m_21206_(),-side);
 }
 private static void hand(Level level,Player actor,ItemStack item,int side){
  int grade=PactGearAffixes.grade(item),f=PactGearAffixes.family(item);
  if(!(PactGearCatalog.weapon(f)||f==12||f==20)||grade<5)return;
  boolean awakened=PactGearCatalog.awakened(f,grade,PactAwake.tier(item));
  int n=PactGearFxPlan.heldPoints(grade,mode,f==12,awakened);
  if(n==0)return;
  Vec3 eye=actor.m_146892_(),look=actor.m_20154_();
  double horiz=Math.hypot(look.f_82479_,look.f_82481_);
  double dx=horiz>1e-4?look.f_82479_/horiz:0,dz=horiz>1e-4?look.f_82481_/horiz:1;
  // An eye-relative hand anchor remains visible near the actual grip, not at the feet.
  double rightX=-dz,rightZ=dx;
  double cx=eye.f_82479_+look.f_82479_*.80+rightX*side*.43,
   cy=eye.f_82480_+look.f_82480_*.80-.30,
   cz=eye.f_82481_+look.f_82481_*.80+rightZ*side*.43;
  for(int i=0;i<n;i++){
   if(!claim(level))return;
   var pt=PactGearCatalog.signaturePoint(f,grade,i,Math.max(2,n),tick*.075);
   int c=awakened&&i==0?0xffe7a6:i%2==0?PactGearFxPlan.core(f,grade):PactGearFxPlan.accent(f,grade);
   double form=awakened?1.25:1;
   double x=cx+form*(rightX*pt.x()+dx*pt.z()),y=cy+pt.y()*form,z=cz+form*(rightZ*pt.x()+dz*pt.z());
   var dust=new DustParticleOptions(new Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),grade>=10?.58f:.40f);
   level.m_7106_(dust,x,y,z,0,.025,0);
  }
 }
}
