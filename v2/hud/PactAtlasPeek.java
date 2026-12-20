package vn.isekai;

import java.util.List;

final class PactAtlasPeek {
 record Detail(String title,String count,List<String> lines){}
 static int index(String command,String prefix,String suffix,int min,int max){
  if(!command.startsWith(prefix)||!command.endsWith(suffix))return -1;
  String number=command.substring(prefix.length(),command.length()-suffix.length());
  if(!number.matches("[0-9]{1,2}"))return -1;
  int i=Integer.parseInt(number);
  return i>=min&&i<=max?i:-1;
 }
 static Detail detail(PactIndex.Entry entry){return detail(entry,new String[0]);}
 static Detail detail(PactIndex.Entry entry,String[] info){
  int id=index(entry.cmd(),"khue nv ","",1,30)-1;
  if(id>=0){
   int kind=id%10,goal=Pact.goals[kind]*(1+id/10);
   int min=kind==0?4:kind==1?3:2,max=kind==3?4:kind==1?5:6,time=kind==3?15:kind==1?20:30;
   String action=PactField.desc(id).replace("bằng /khue cuu","qua nút Cứu");
   return new Detail(PactField.title(id),"×"+goal,List.of(action,"Mục tiêu ×"+goal+" • "+time+" phút",
      min+"–"+max+" người • Đội trưởng nhận","Thưởng "+Pact.missionReward(id)+" xu"));
  }
  int item=index(entry.cmd(),"khue mua "," #",0,PactStore.goods.length-1);
  if(item>=0){
   var good=PactStore.goods[item];
   var lines=new java.util.ArrayList<String>();
   lines.add("Giá "+good.price()+" xu/gói • "+good.use());
   if(good.cap()>0)lines.add(PactStore.quotaText(info,item));
   lines.add(good.ticket()?"Cộng vé vào ví • Không giảm giá":good.cap()>0?"Nhận qua thư • Không giảm theo lô":"Nhận qua thư • 5+ giảm 5% • 20+ giảm 10%");
   return new Detail(good.label(),good.price()+" xu",lines);
  }
  return null;
 }
}
