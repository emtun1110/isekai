package vn.isekai;

import net.minecraft.server.level.ServerPlayer;

final class PactSecretCatalog {
 static final String COMMAND="khue an #";
 static final int ROW=32, START=47;
 static final String[] criteria={
  "Thắng Hang Hỏa Long 3 lần",
  "Hạ 20 quái bằng kiếm và dùng kỹ năng bóng tối",
  "Hoàn thành 5 nhiệm vụ Khế Ước",
  "Thắng Ma Vương Thành 1 lần",
  "Thắng Đền Thời Gian 3 lần",
  "Thắng Lâu đài Huyết Nguyệt 3 lần",
  "Thắng Thủ Mây Đào 3 lần"
 };
 static final String[] perks={
  "+10% sát thương trong raid Khế Ước",
  "+10% sát thương khi cầm kiếm",
  "+10% sát thương khi có đồng đội",
  "+10% sát thương khi dưới 10 HP",
  "Giảm hồi chiêu Khế Ước 1 giây",
  "20% cơ hội hồi 1 HP khi đánh trúng",
  "Giảm 10% sát thương nhận từ quái"
 };
 static final int[] icons={25,16,13,27,17,21,4};
 static String wire(ServerPlayer p){
  int mask=0;
  for(int i=1;i<=criteria.length;i++)if(Pact.hidden(p,i))mask|=1<<(i-1);
  return "nghean:"+mask+":"+Pact.n(p,"hidden")+":"+(Pact.idle(p)?1:0);
 }
 static int[] availability(){
  var profile=PactWire.profile;
  if(profile.length<=25)return new int[]{-1,0,0};
  String field=profile[profile.length-1];
  if(!field.matches("nghean:[0-9]{1,3}:[0-7]:[01]"))return new int[]{-1,0,0};
  String[] a=field.split(":");
  return new int[]{Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3])};
 }
 static boolean unlocked(int[] data,int index){return data[0]>=0&&(data[0]&(1<<index))!=0;}
 static boolean canChoose(int[] data,int index){return unlocked(data,index)&&data[1]!=index+1&&data[2]==1;}
 static String availabilityLabel(int[] data,int index){
  if(data[0]<0)return "Chưa có dữ liệu mở khóa";
  if(data[1]==index+1)return "Đang dùng";
  return unlocked(data,index)?"Đã mở":"Chưa mở";
 }
}
