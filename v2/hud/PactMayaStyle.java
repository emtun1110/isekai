package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.state.BlockState;

/** Optional physical facade, roof and yard variants. Own exact cells only. */
final class PactMayaStyle {
 static final String KEY="mayaStyle51";
 static final String[] PART={"Mặt tiền","Mái","Sân"},PALETTE={"Đào ấm","Lam triều","Đêm sao"};
 static final String[][] BLOCKS={{"cherry_planks","prismarine_bricks","polished_blackstone_bricks"},{"ochre_froglight","sea_lantern","pearlescent_froglight"},{"flowering_azalea","blue_orchid","lantern"}};
 static final int[][][] CELLS={{{-3,1,-2},{3,1,-2},{-4,1,-2},{4,1,-2},{-5,1,-2},{5,1,-2}},{{-2,8,-5},{2,8,-5},{-1,8,-5},{0,8,-5},{1,8,-5}},{{-3,1,5},{3,1,5},{-3,1,6},{3,1,6},{-3,1,7},{3,1,7}}};
 static List<BlockPos> cells(int plot,int part){return Arrays.stream(CELLS[part]).map(a->PactIsles.pos(plot,a[0],a[1],a[2])).toList();}
 static CompoundTag record(CompoundTag root,UUID id){return root.m_128469_(KEY).m_128469_(id.toString());}
 static int prior(CompoundTag t,int part){return t.m_128425_("part"+part,3)?t.m_128451_("part"+part):-1;}
 static BlockState block(int part,int style){return Island.block(style<0?"air":BLOCKS[part][style]);}
 static boolean owner(ServerPlayer p,int plot){
  return PactMayaWork.safe(p)&&Isekai.id(p).equals(PactMayaAccess.owner(Pact.db(p).root,plot))&&PactIsles.current(p)==plot;
 }
 static String alternative(ServerPlayer p,int plot,int part){
  var l=p.m_284548_();
  for(int other=0;other<PART.length;other++)if(other!=part){
   var spots=cells(plot,other);
   if(spots.stream().allMatch(at->PactCollectionTrophy.safe(l,at)&&l.m_8055_(at).m_60795_())){
    var a=spots.get(0);
    return "Có công trình • giữ nguyên • thử "+PART[other]+" tại "+a.m_123341_()+", "+a.m_123342_()+", "+a.m_123343_();
   }
  }
  return "Có công trình • giữ nguyên • chưa có vùng trống an toàn";
 }
 static String preview(ServerPlayer p,int plot,int part){
  if(part<0||part>=3||!owner(p,plot))return "Đứng tại nhà riêng";
  var l=p.m_284548_();for(var at:cells(plot,part)){
   if(!l.m_46749_(at))return "Khu vực chưa tải";
   for(double x:new double[]{.1,.9})for(double y:new double[]{.1,.9})for(double z:new double[]{.1,.9})
    PactSignals.particle(p,PactSignals.GOLD,at.m_123341_()+x,at.m_123342_()+y,at.m_123343_()+z,1);
  }
  return "Đã đánh dấu "+PART[part]+" • chỉ đổi vùng đã kiểm tra";
 }
 static String apply(ServerPlayer p,int plot,int part,int expected,int style){
  if(part<0||part>=3||style<-1||style>=3||!owner(p,plot))return "Đứng tại nhà riêng";
  var l=p.m_284548_();UUID me=Isekai.id(p);var old=record(Pact.db(p).root,me);int previous=prior(old,part);
  if(previous!=expected||previous<-1||previous>=3||old.m_128441_("plot")&&old.m_128451_("plot")!=plot)return "Biến thể đã đổi";
  // Generated base, original player additions and any data-bearing block are
  // protected. Changes happen only to air or exact previously installed style.
  var before=new LinkedHashMap<BlockPos,BlockState>();var after=block(part,style);
  int owned=old.m_128451_("span"+part);
  if(owned==0&&previous>=0)owned=2; // Legacy two-cell design.
  var footprint=cells(plot,part);
  if(owned<0||owned>footprint.size())return "Dữ liệu vùng không hợp lệ";
  for(int i=0;i<(style<0?owned:footprint.size());i++){
   var at=footprint.get(i);
   if(!PactCollectionTrophy.safe(l,at))return alternative(p,plot,part);
   var found=l.m_8055_(at);
   if(!found.m_60795_()&&(i>=owned||previous<0||!found.equals(block(part,previous))))return alternative(p,plot,part);
   before.put(at,found);
  }
  var changed=new ArrayList<BlockPos>();
  try{
   for(var e:before.entrySet())if(!e.getValue().equals(after)){
    if(!l.m_8055_(e.getKey()).equals(e.getValue()))throw new IllegalStateException("style changed");
    changed.add(e.getKey());
    if(!l.m_7731_(e.getKey(),after,2)||!l.m_8055_(e.getKey()).equals(after))throw new IllegalStateException("style write");
   }
   var next=old.m_6426_();next.m_128405_("plot",plot);next.m_128405_("part"+part,style);next.m_128405_("span"+part,style<0?0:footprint.size());
   var root=Pact.world(p);var all=root.m_128469_(KEY).m_6426_();all.m_128365_(me.toString(),next);root.m_128365_(KEY,all);
  }catch(RuntimeException bad){
   for(var at:changed)if(l.m_8055_(at).equals(after))l.m_7731_(at,before.get(at),2);
   return "Không thể hoàn tất • đã giữ nguyên khối cũ";
  }
  return style<0?"Đã cất biến thể":"Đã đổi "+PART[part]+" • "+PALETTE[style];
 }
 static void render(PactHarbor h){
  var p=h.p;int plot=h.g("plot8")+6;var old=record(Pact.db(p).root,Isekai.id(p));
  if(!Isekai.id(p).equals(PactMayaAccess.owner(Pact.db(p).root,plot)))h.info("Biến thể nhà","Cần nhà riêng đã xây");
  else for(int part=0;part<3;part++){
   int group=part,prior=prior(old,part);
   h.info(PART[part],prior>=0&&prior<3?PALETTE[prior]:"Nguyên bản");
   h.row("Xem trước "+PART[part],"Đường viền toàn vùng • không đổi khối",()->preview(p,plot,group));
   for(int i=0;i<3;i++){
    int option=i;h.row(PART[part]+" • "+PALETTE[i],"Chỉ hình thức • không đổi sức mạnh",()->apply(p,plot,group,prior,option));
   }
   if(prior>=0)h.row("Cất biến thể "+PART[part],"Gỡ đúng các khối do hệ thống tạo",()->apply(p,plot,group,prior,-1));
  }
  h.row("Quay lại","Nhà vườn",()->{h.tab=4;return "";});
 }
}
