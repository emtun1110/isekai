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
  if(grade>0||PactGearIdentity.invalidTower(item)||Relics.tier(item)>0){
   for(int i=1;i<out.size();i++){var old=out.get(i);String plain=old.getString(),shown=PactGearDetail.legacyLore(plain,PactKeys.menuBinding());
    if(!plain.equals(shown))out.set(i,Component.m_237113_(shown).m_6270_(old.m_7383_()));
   }
  }
  if(grade==0){
   if(PactGearIdentity.invalidTower(item))out.add(1,Component.m_237113_("§c"+PactGearIdentity.recoveryNotice(item)));
   return;
  }
  if(grade>=5)out.set(0,PactGearAffixes.coloredName(item.m_41786_().getString(),grade));
  int i=1;for(String s:PactGearAffixes.details(item))out.add(i++,Component.m_237113_(s));
  if(PactGearIdentity.tower(item)>0&&PactGearIdentity.key(item).startsWith("simplyswords:"))out.add(i++,Component.m_237113_("§eKhông chuyển Runic: giữ bậc Vọng Tinh, rèn tại Hội."));
  if(PactGearIdentity.protectRepair(item))out.add(i,Component.m_237113_("§eBảo vệ đồ quý: sửa bằng vật liệu trên đe/Mending; không dùng làm phôi ghép hoặc nguyên liệu."));
 }
 @SubscribeEvent public static void colors(RenderTooltipEvent.Color e){
  int grade=PactGearAffixes.grade(e.getItemStack());if(grade<1)return;
  var c=PactGearCatalog.palette(grade);
  e.setBackgroundStart(c.background());e.setBackgroundEnd(c.bottom());e.setBorderStart(c.border());e.setBorderEnd(grade==12?PactGearCatalog.nameColor(grade,4)|0xff000000:c.border());
 }
 static long tick;
 static Level trailWorld;
 @SubscribeEvent public static void ground(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;tick++;
  var mc=Minecraft.m_91087_();if(mc.f_91073_==null||mc.f_91074_==null){if(trailWorld!=null){trailWorld=null;PactGearArrowState.clear();}return;}
  var level=(Level)(Object)mc.f_91073_;var player=(Player)(Object)mc.f_91074_;
  if(trailWorld!=level){if(trailWorld!=null)PactGearArrowState.clear();trailWorld=level;}
  ordinary(level,player);
  if(tick%2==0)arrows(level,player);
  if(tick%5!=0)return;
  // Keep held visuals observable both in first person and for nearby players.
  // Never leak a concealed Ảnh Bộ player, and share the existing client budget.
  held(level,player);
  var others=level.m_6443_(Player.class,player.m_20191_().m_82400_(16),p->p!=player&&!concealed(p));
  others.sort(Comparator.comparingDouble(player::m_20280_));
  for(int i=0;i<Math.min(3,others.size());i++)held(level,others.get(i));
  if(tick%10!=0)return;
  var items=level.m_6443_(ItemEntity.class,player.m_20191_().m_82400_(16),d->PactGearAffixes.grade(d.m_32055_())>=5);
  items.sort(Comparator.comparingDouble(player::m_20280_));
  int count=0;
  for(var d:items){if(count++>=4)break;int g=PactGearAffixes.grade(d.m_32055_()),n=g>=10?14:8;
   for(int i=0;i<n;i++){
    if(!PactClientFxBudget.claim(level,level.m_46467_(),false))return;
    var at=PactGearCatalog.revealPoint(g,i,n,tick*.05);int c=at.color();
    var dust=new DustParticleOptions(new Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),g>=10?1.2f:.75f);
    level.m_7106_(dust,d.m_20185_()+.40*at.x(),d.m_20186_()+.12+.45*at.y(),d.m_20189_()+.40*at.z(),0,.01,0);
   }
  }
 }
 private static void ordinary(Level level,Player player){
  for(int k=0;k<8;k++){
   var fx=PactGearArrowState.nextImpact();if(fx==null)return;
   double dx=fx.x()-player.m_20185_(),dy=fx.y()-player.m_20186_(),dz=fx.z()-player.m_20189_();
   if(dx*dx+dy*dy+dz*dz>48*48)continue;
   int f=fx.family(),g=fx.grade(),n=PactGearVisualProfile.slashPoints(g);
   for(int i=0;i<n;i++){
    if(!PactClientFxBudget.claim(level,level.m_46467_(),false))return;
    PactGearCatalog.Fx pt;
    if(fx.magic()){
     double a=i*Math.PI*2/n,rad=.6+(g-5)*.09;
     pt=new PactGearCatalog.Fx(rad*Math.cos(a),.3+1.45*i/(n-1.),rad*Math.sin(a),i%3==0?PactGearCatalog.palette(g).glow():PactGearCatalog.signatureColor(f,g));
    }else pt=PactGearVisualProfile.slash(f,g,i,n,fx.yaw());
    int col=pt.color();var dust=new DustParticleOptions(new Vector3f((col>>16&255)/255f,(col>>8&255)/255f,(col&255)/255f),g>=9?1.5f:1.1f);
    level.m_7106_(dust,fx.x()+pt.x(),fx.y()+pt.y(),fx.z()+pt.z(),0,0,0);
   }
  }
 }
 private static void arrows(Level level,Player player){
  var arrows=level.m_6443_(net.minecraft.world.entity.projectile.AbstractArrow.class,player.m_20191_().m_82400_(32),a->PactGearArrowState.get(a.m_20148_())!=null&&a.m_20184_().m_82556_()>.03);
  arrows.sort(Comparator.comparingDouble(player::m_20280_));
  for(var arrow:arrows.stream().limit(8).toList()){
   var mark=PactGearArrowState.get(arrow.m_20148_());if(mark==null)continue;
   var velocity=arrow.m_20184_();double speed=Math.sqrt(velocity.m_82556_());if(speed<.17)continue;
   int f=mark.family(),g=mark.grade(),n=PactGearVisualProfile.trailPoints(g);
   for(int i=0;i<n;i++){
    if(!PactClientFxBudget.claim(level,level.m_46467_(),false))return;
    double t=i/(double)Math.max(1,n-1),dist=t*Math.min(2.5,speed*1.4),a=t*6.283+tick*.4+f;
    int col=i%3==0?PactGearCatalog.palette(g).glow():PactGearCatalog.signatureColor(f,g);
    double ring=g>=9?.10+.13*t:.06;
    var dust=new DustParticleOptions(new Vector3f((col>>16&255)/255f,(col>>8&255)/255f,(col&255)/255f),g>=9?1.1f:.75f);
    level.m_7106_(dust,arrow.m_20185_()-velocity.f_82479_/speed*dist+ring*Math.cos(a),arrow.m_20186_()-velocity.f_82480_/speed*dist+ring*Math.sin(a),arrow.m_20189_()-velocity.f_82481_/speed*dist+ring*Math.sin(a*2),0,0,0);
   }
  }
 }
 private static boolean concealed(Player p){return !p.m_6084_()||p.m_20145_()||PactShadowVeilClient.hidden(p);}
 private static void held(Level level,Player player){
  if(concealed(player))return;
  int side=player.m_5737_().name().equals("LEFT")?-1:1;
  hand(level,player,player.m_21205_(),side);
  hand(level,player,player.m_21206_(),-side);
 }
 private static void hand(Level level,Player actor,ItemStack item,int side){
  int grade=PactGearAffixes.grade(item),f=PactGearAffixes.family(item),n=PactGearCatalog.heldPoints(grade);
  if(n==0||!(PactGearCatalog.weapon(f)||f==12||f==20))return;
  boolean awakened=PactGearCatalog.awakened(f,grade,PactAwake.tier(item));
  if(awakened)n=Math.min(8,n+2);
  Vec3 eye=actor.m_146892_(),look=actor.m_20154_();
  double horiz=Math.hypot(look.f_82479_,look.f_82481_);
  double dx=horiz>1e-4?look.f_82479_/horiz:0,dz=horiz>1e-4?look.f_82481_/horiz:1;
  // An eye-relative hand anchor remains visible near the actual grip, not at the feet.
  double rightX=-dz,rightZ=dx;
  double cx=eye.f_82479_+look.f_82479_*.80+rightX*side*.43,
   cy=eye.f_82480_+look.f_82480_*.80-.30,
   cz=eye.f_82481_+look.f_82481_*.80+rightZ*side*.43;
  for(int i=0;i<n;i++){
   if(!PactClientFxBudget.claim(level,level.m_46467_(),false))return;
   var pt=PactGearCatalog.signaturePoint(f,grade,i,n,tick*.075);
   int c=awakened&&i%3==0?0xffe7a6:pt.color();
   double form=awakened?1.25:1;
   double x=cx+form*(rightX*pt.x()+dx*pt.z()),y=cy+pt.y()*form,z=cz+form*(rightZ*pt.x()+dz*pt.z());
   var dust=new DustParticleOptions(new Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),grade>=10?.85f:.55f);
   level.m_7106_(dust,x,y,z,0,.025,0);
  }
 }
}
