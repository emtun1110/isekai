package vn.isekai;

import java.util.ArrayList;
import java.util.List;

final class PactSkillInfo {
 record Detail(String name,List<String> lines){}
 static Detail decode(String value){
  String[] cells=value.split("\t",-1);
  if(cells.length<2||cells.length>15||value.length()>1800||cells[0].isBlank())return null;
  var lines=new ArrayList<String>();
  for(int i=1;i<cells.length;i++)if(!cells[i].isBlank())lines.add(cells[i]);
  return new Detail(cells[0],List.copyOf(lines));
 }
 static String encode(String name,List<String> lines){
  return name+"\t"+String.join("\t",lines);
 }
 static int mana(int step){return 8+3*step;}
 static int cooldown(int step){return 3+3*step;}
 static int seconds(int step){return 3+step;}
 static int range(int branch){return branch>=9&&branch<=11?22:branch<3||branch>=6&&branch<=8?5:11;}
 static int targets(int branch,int step){return step==1||branch==3||branch==7?4:1;}
 static int power(int step,int rank){return 4+2*rank+2*step;}
 static String effect(int branch,int step,int rank,String family){
  if(step==4)return "Nội tại của nhánh: "+family;
  return switch(branch){
   case 3 -> "Thiêu đốt mục tiêu "+seconds(step)+" giây.";
   case 4 -> "Làm chậm mục tiêu "+seconds(step)+" giây.";
   case 6 -> "Ẩn thân "+seconds(step)+" giây khi dùng.";
   case 7 -> "Gây Độc "+switch(Math.min(3,Math.max(1,rank))){case 2->"II";case 3->"III";default->"I";}+" trong "+seconds(step)+" giây.";
   case 8 -> "Gây gấp đôi sát thương lên mục tiêu dưới 35% máu.";
   default -> family;
  };
 }
}
