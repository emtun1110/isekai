package vn.isekai;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

final class PactFeature {
 static final Map<ServerPlayer,Long> last=new WeakHashMap<>();
 static final String[] GROUPS={"Danh mục tính năng","Nhân vật","Di vật","Tháp Vọng Tinh","Nhiệm vụ","Giao thương","Hầm Sao","Giáp bộ","Cây tiến hóa","Phả hệ linh thú","Rèn trang bị","Bang hội","Xưởng đảo"};
 static int group(int id){
  if(id>=201&&id<=248)return 10;
  if(id>=95&&id<=107||id>=60&&id<=64)return 6;
  if(id>=90&&id<=94)return 9;
  if(id>=80&&id<=84)return 8;
  if(id>=70&&id<=78)return 7;
  if(id>=50&&id<=55)return 5;
  if(id>=33&&id<=35)return 9;
  if(id>=36&&id<=37)return 12;
  if(id>=41&&id<=44)return 11;
  if(id>=30&&id<=37||id>=41&&id<=47)return 4;
  if(id>=20&&id<=23)return 3;
  if(id>=2&&id<=7)return 2;
  return id>=11&&id<=14?1:-1;
 }
 static int menu(int id){
  return switch(id){case 1->0;case 60->6;case 70->7;case 80->8;case 90->9;default->-1;};
 }
 static int id(String cmd){
  return cmd.startsWith("trigger i2 set ")?Pact.num(cmd.substring(15)):-1;
 }
 static String run(ServerPlayer p,int id){
  if(PactTowerMenu.valid(id)){
   if(!p.m_6084_()||p.m_5833_()||p.f_36096_!=p.f_36095_)return "Chưa sẵn sàng • thử lại sau";
   return PactAwake.towerMenu(p,id-900);
  }
  if(group(id)<0||menu(id)>=0||id==51)return "Tính năng chưa khả dụng";
  if(!p.m_19880_().contains("i21")||!p.m_6084_()||p.m_5833_()||p.f_36096_!=p.f_36095_)return "Chưa sẵn sàng • thử lại sau";
  var board=p.m_20194_().m_129896_();
  var ok=board.m_83477_("i2ok");
  if(ok==null||PactStatus.personal(p,"")!=0)return "Đang xử lý • thử lại sau";
  var score=board.m_83471_(Pact.name(p),ok);
  score.m_83402_(0);
  var source=p.m_20203_().m_81325_(2).m_81324_();
  var dispatcher=p.m_20194_().m_129892_();
  dispatcher.m_230957_(source,"execute if dimension i2:maze run function i2:rejoin");
  dispatcher.m_230957_(source,"function i2:menu/"+id);
  if(score.m_83400_()!=1)return "Chưa đủ điều kiện hoặc đang hồi";
  return "Đã thực hiện";
 }
 static void handle(ServerPlayer p,int id,int seq){
  if(p==null||seq<=0)return;
  long tick=p.m_284548_().m_46467_();
  Long previous=last.get(p);
  String result;
  if(previous!=null&&tick-previous>=0&&tick-previous<3)result="Thao tác quá nhanh";
  else{last.put(p,tick);result=run(p,id);}
  PactWire.channel.send(PacketDistributor.PLAYER.with(()->p),new PactWire.Book("&"+seq+"|"+result));
 }
}
