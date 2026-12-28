package vn.isekai;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Menu-only travel receipts. Only a confirmed move can consume the home cooldown. */
final class PactTravelServer {
 static int run(ServerPlayer p,String action) {
  var source=p.m_284548_();
  String dim=Isekai.dim(source);
  boolean cloud=PactTravel.CLOUD.equals(dim), garden=PactTravel.GARDEN.equals(dim);
  var overworld=p.m_20194_().m_129783_();
  boolean saved=Isekai.val(p,"hasHouse")==1, forest=Isekai.val(p,"forestHouse")==1;
  if(action.equals("info"))return reply(p,saved?"Nhà đã lưu ở "+(forest?"Mây Đào":"Thế giới chính")+".":"Chưa đặt nhà.",saved);
  if(!Retreat.player(p)||!Pact.idle(p)||p.f_36096_!=p.f_36095_)
   return reply(p,"Hãy kết thúc trận hoặc thử thách trước khi dịch chuyển.",false);
  if(!cloud&&!garden&&source!=overworld)return reply(p,"Không thể dùng đường này trong thế giới hiện tại.",false);
  if(p.m_20159_()||p.m_20160_()||p.m_5803_()||!p.m_20096_()||p.m_20069_()||p.m_6060_()||p.m_20077_())
   return reply(p,"Hãy xuống thú cưỡi và đứng vững ở chỗ an toàn.",false);
  int battle=Isekai.val(p,"battle"), transit=Isekai.val(p,"transit");
  if(battle>0)return reply(p,"Chờ "+battle+" giây sau giao tranh.",false);
  if(transit>0)return reply(p,"Vừa dịch chuyển. Chờ "+transit+" giây.",false);
  switch(action){
   case "enter": {
    if(source!=overworld)return reply(p,cloud?"Bạn đã ở Vân Mây.":"Hãy vào Vân Mây từ Thế giới chính.",false);
    var dest=level(p,PactTravel.CLOUD);
    return land(p,dest,dest==null?null:Retreat.find(dest,0,0,0,true),"Đã đến Vân Mây.",false);
   }
   case "exit": {
    if(!cloud)return reply(p,"Nút này dùng để rời Vân Mây.",false);
    var point=Retreat.find(overworld,0,0,0,true);
    if(point==null)point=Retreat.returnPoint(overworld,0,overworld.m_220360_().m_123342_(),0);
    return land(p,overworld,point,"Đã về Thế giới chính.",false);
   }
   case "home": {
    if(!saved)return reply(p,"Chưa đặt nhà. Bạn vẫn có thể về Thế giới chính.",false);
    if(!cloud&&forest!=garden)return reply(p,"Nhà đã lưu ở "+(forest?"Mây Đào":"Thế giới chính")+". Hãy đến đúng nơi trước.",false);
    int cooldown=Isekai.val(p,"houseCd");
    if(cooldown>0)return reply(p,"Còn "+cooldown+" giây để về nhà.",false);
    var dest=forest?level(p,PactTravel.GARDEN):overworld;
    if(dest==null)return reply(p,"Không tìm thấy thế giới có nhà đã lưu.",false);
    int x=Isekai.val(p,"hx"),y=Isekai.val(p,"hy"),z=Isekai.val(p,"hz");
    dest.m_6325_(x>>4,z>>4);
    return land(p,dest,Retreat.find(dest,x,y,z,false),"Đã về nhà.",true);
   }
   case "set": {
    if(cloud)return reply(p,"Chỉ đặt nhà ở Thế giới chính hoặc Mây Đào.",false);
    if(Retreat.commons(source,p.m_20183_())||!Retreat.safe(source,p.m_146903_(),p.m_146904_(),p.m_146907_()))
     return reply(p,"Chọn một nền vững có khoảng trống, ngoài khu chung.",false);
    Isekai.set(p,"hasHouse",1);Isekai.set(p,"forestHouse",garden?1:0);
    Isekai.set(p,"hx",p.m_146903_());Isekai.set(p,"hy",p.m_146904_());Isekai.set(p,"hz",p.m_146907_());
    PactWorldDirector.remember(p);
    return reply(p,"Đã lưu vị trí nhà tại đây.",true);
   }
   default: return 0;
  }
 }
 private static ServerLevel level(ServerPlayer p,String key){
  for(var world:p.m_20194_().m_129785_())if(key.equals(Isekai.dim(world)))return world;
  return null;
 }
 private static int land(ServerPlayer p,ServerLevel world,BlockPos at,String message,boolean home){
  if(world==null||at==null)return reply(p,home?"Điểm nhà bị chắn. Bạn vẫn ở chỗ cũ.":"Chưa tìm được điểm đến an toàn.",false);
  double x=at.m_123341_()+0.5,y=at.m_123342_(),z=at.m_123343_()+0.5;
  p.m_8999_(world,x,y,z,p.m_146908_(),0.0f);
  if(p.m_284548_()!=world||Math.abs(p.m_20185_()-x)>1.0||Math.abs(p.m_20186_()-y)>1.0||Math.abs(p.m_20189_()-z)>1.0)
   return reply(p,"Máy chủ chưa xác nhận đã tới nơi.",false);
  p.f_19789_=0.0f;
  Isekai.set(p,"transit",3);
  if(home)Isekai.set(p,"houseCd",120);
  return reply(p,message,true);
 }
 private static int reply(ServerPlayer p,String text,boolean ok){
  if(!Pact.menuCapture(p,text))Pact.menuSay(p,text);return ok?1:0;
 }
}
