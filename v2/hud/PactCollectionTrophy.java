package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Three non-loot exhibition markers in the existing private house. No copied items or models. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactCollectionTrophy {
 static final String KEY="mayaExhibit51";
 static final String[] NAMES={"Kệ chiến tích Tháp","Bản đồ hành trình","Góc ngoại trang"};
 static final String[] BLOCKS={"gold_block","cartography_table","amethyst_block"};
 static BlockPos pos(int plot,int i){return PactIsles.pos(plot,i-1,1,-8);}
 // Tea table uses the legacy centre cell. New maps hang one block above it.
 static BlockPos displayPos(CompoundTag record,int plot,int slot){
  return slot==1&&record.m_128471_("wallMap")?PactIsles.pos(plot,0,2,-8):pos(plot,slot);
 }
 static void illuminate(ServerPlayer p,BlockPos origin,int slot,CompoundTag saved){
  // Viewer-only, no persistent entities or tradable copies.
  double x=origin.m_123341_()+.5,y=origin.m_123342_()+1.15,z=origin.m_123343_()+.55;
  if(slot==1){
   int visited=saved.m_128451_("visited");
   for(int n=0;n<7;n++){
    double a=Math.PI*2*n/7;
    PactSignals.particle(p,(visited&(1<<n))!=0?PactSignals.GOLD:PactSignals.BLUE,x+.65*Math.sin(a),y+.65+.6*Math.cos(a),z,2);
   }
   return;
  }
  String[] shape=slot==0?new String[]{"11111","10101","01110","00100","01110"}:
    new String[]{"01010","11111","01110","01010","11011"};
  for(int r=0;r<5;r++)for(int c=0;c<5;c++)if(shape[r].charAt(c)=='1')
   PactSignals.particle(p,slot==0?PactSignals.GOLD:PactSignals.BLUE,x+(c-2)*.15,y+(4-r)*.16,z,1);
 }
 static CompoundTag row(CompoundTag root,UUID owner){return root.m_128469_(KEY).m_128469_(owner.toString());}
 static int mask(CompoundTag row,String key){return row.m_128451_(key)&7;}
 static String text(ServerPlayer p,int i){
  if(i==0){
   var best=PactCollection.bosses(p);var side=PactSideTrial.personal(p);
   if(best.isEmpty()&&side.contains("Chưa có chiến tích"))return "";
   return (best.isEmpty()?"":("Boss cao nhất T"+Journey.fmt(best.keySet().stream().max(Comparator.naturalOrder()).orElseThrow())+" • "))+side;
  }
  if(i==1){
   var sites=PactCollection.travel(p).stream().filter(r->r.status()>0).map(PactCollectionPage.Row::title).toList();
   return sites.isEmpty()?"":"Đã khám phá "+sites.size()+"/7 • "+String.join(", ",sites);
  }
  if(i==2){
   var owned=PactCollection.cosmetic(p).stream().filter(r->r.status()==2).map(PactCollectionPage.Row::title).toList();
   return owned.isEmpty()?"":"Đã sở hữu "+owned.size()+"/58 • "+String.join(", ",owned);
  }return "";
 }
 static boolean safe(ServerLevel l,BlockPos p){
  return l.m_46749_(p)&&l.m_46749_(p.m_7495_())&&l.m_6857_().m_61937_(p)&&l.m_7702_(p)==null&&!l.m_8055_(p.m_7495_()).m_60795_();
 }
 static void save(ServerPlayer p,UUID id,CompoundTag updated){
  var root=Pact.world(p);var all=root.m_128469_(KEY).m_6426_();all.m_128365_(id.toString(),updated);root.m_128365_(KEY,all);
 }
 static String apply(ServerPlayer p,int plot,int slot,int expected,boolean install){
  if(slot<0||slot>=3||!PactMayaWork.safe(p)||PactIsles.current(p)!=plot||!Isekai.id(p).equals(PactMayaAccess.owner(Pact.db(p).root,plot)))return "Đứng tại nhà riêng đã xây";
  UUID me=Isekai.id(p);var old=row(Pact.db(p).root,me);int mask=mask(old,"display");
  if(mask!=expected||mask!=0&&old.m_128451_("plot")!=plot)return "Góc trưng bày đã đổi";
  var l=p.m_284548_();boolean wall=slot==1&&((mask&2)==0||old.m_128471_("wallMap"));
  var at=wall?PactIsles.pos(plot,0,2,-8):pos(plot,slot);
  if(wall?(!l.m_46749_(at)||!l.m_6857_().m_61937_(at)||l.m_7702_(at)!=null):!safe(l,at))return "Vị trí không an toàn";
  var before=l.m_8055_(at);var expectedBlock=Island.block(BLOCKS[slot]);boolean was=(mask&(1<<slot))!=0;
  String evidence=install?PactCollectionPage.clean(text(p,slot),220):"";
  if(install&&evidence.isBlank())return "Chưa có bằng chứng để trưng bày";
  if(!before.m_60795_()&&(!was||!before.equals(expectedBlock)))return "Có công trình khác • giữ nguyên";
  var after=install?expectedBlock:Island.block("air");
  if(!before.equals(after)&&!l.m_7731_(at,after,2))return "Không đặt được";
  try{
   var next=old.m_6426_();next.m_128405_("display",install?mask|(1<<slot):mask&~(1<<slot));
   if(install){next.m_128359_("text"+slot,evidence);next.m_128405_("plot",plot);}
   else{next.m_128473_("text"+slot);next.m_128405_("public",mask(old,"public")&~(1<<slot));}
   if(slot==1){
    next.m_128379_("wallMap",install&&wall);
    int visited=0;
    if(install){var sites=PactCollection.travel(p);for(int i=0;i<Math.min(7,sites.size());i++)if(sites.get(i).status()>0)visited|=1<<i;}
    next.m_128405_("visited",visited);
   }
   save(p,me,next);
  }catch(RuntimeException e){if(l.m_8055_(at).equals(after))l.m_7731_(at,before,2);return "Không lưu được • đã giữ nguyên";}
  return install?"Đã đặt hoặc làm mới chiến tích":"Đã cất đúng góc trưng bày";
 }
 static String share(ServerPlayer p,int plot,int slot,int expected){
  if(slot<0||slot>=3||!PactMayaWork.safe(p)||!Isekai.id(p).equals(PactMayaAccess.owner(Pact.db(p).root,plot)))return "Không có quyền";
  UUID me=Isekai.id(p);var old=row(Pact.db(p).root,me);int shown=mask(old,"public");
  if(shown!=expected||(mask(old,"display")&(1<<slot))==0)return "Trưng bày đã đổi";
  var next=old.m_6426_();next.m_128405_("public",shown^(1<<slot));save(p,me,next);return "Đã đổi quyền xem";
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void read(PlayerInteractEvent.RightClickBlock e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!PactMayaAccess.maya(p.m_284548_()))return;
  int plot=PactMayaAccess.personal(e.getPos());if(plot<7)return;
  int i=-1;for(int j=0;j<3;j++)if(pos(plot,j).equals(e.getPos())||j==1&&PactIsles.pos(plot,0,2,-8).equals(e.getPos()))i=j;
  if(i<0||p.m_20275_(e.getPos().m_123341_()+.5,e.getPos().m_123342_()+.5,e.getPos().m_123343_()+.5)>16)return;var root=Pact.db(p).root;UUID owner=PactMayaAccess.owner(root,plot);if(owner==null)return;
  var row=row(root,owner);if(!displayPos(row,plot,i).equals(e.getPos())||row.m_128451_("plot")!=plot||(mask(row,"display")&(1<<i))==0||!p.m_284548_().m_8055_(e.getPos()).equals(Island.block(BLOCKS[i])))return;
  if(e.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND){
   boolean allowed=owner.equals(Isekai.id(p))||PactMayaAccess.visit(p,plot)&&(mask(row,"public")&(1<<i))!=0;
   if(allowed&&(i!=1||row.m_128441_("visited")))illuminate(p,e.getPos(),i,row);
   Isekai.say(p,allowed?"§b"+NAMES[i]+" • "+PactCollectionPage.clean(row.m_128461_("text"+i),220):"§7Chủ nhà giữ chiến tích riêng tư");
  }
  e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
 }
 static void render(PactHarbor h){
  var p=h.p;var root=Pact.db(p).root;UUID me=Isekai.id(p);int plot=h.g("plot8")+6;
  if(!me.equals(PactMayaAccess.owner(root,plot)))h.info("Bộ sưu tập tại nhà","Cần nhà riêng đã xây");
  else{
   var row=row(root,me);int display=mask(row,"display"),shared=mask(row,"public");
   for(int i=0;i<3;i++){
    int slot=i;String proof=text(p,i);boolean exists=(display&(1<<i))!=0;
    h.info(NAMES[i],proof.isBlank()?"Chưa có bằng chứng":PactCollectionPage.clean(proof,130));
    if(!proof.isBlank())h.row(exists?"Làm mới "+NAMES[i]:"Đặt "+NAMES[i],"Tại nhà • không nhận vật phẩm",()->apply(p,plot,slot,display,true));
    if(exists){
     h.row("Cất "+NAMES[i],"Chỉ gỡ đúng khối đã ghi",()->apply(p,plot,slot,display,false));
     h.row("Quyền xem "+NAMES[i],(shared&(1<<i))!=0?"Khách được xem • bấm để ẩn":"Riêng tư • bấm để chia sẻ",()->share(p,plot,slot,shared));
    }
   }
  }
  h.row("Quay lại","Nhà vườn",()->{h.tab=4;return "";});
 }
}
