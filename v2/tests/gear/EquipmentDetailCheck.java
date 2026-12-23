package vn.isekai;

import java.util.Arrays;
import java.util.List;

public final class EquipmentDetailCheck {
 static void check(boolean pass,String message){if(!pass)throw new AssertionError(message);}
 public static void main(String[] args){
  var details=new String[30];Arrays.fill(details,"");
  String longName="Giày của Mầm xanh qua những tháng dài ở Vọng Tinh";
  details[10]="Tay chính • Gươm|Chân • "+longName+" • Bền 65/100|Gốc • Giáp +3|Đầu • Mũ";
  details[29]=PactGearDetail.encode(2,longName,List.of("Độ hiếm: Tinh xảo (2/10)","Độ bền: 65/100","Giáp: +3","Trong tháp • Thủ +1%"));
  check(PactGearDetail.slot("Chân • "+longName)==2&&PactGearDetail.slot("Gốc • Giáp +3")==-1,"only equipped rows");
  var live=PactGearDetail.detail(details,2);
  check(live.name().equals(longName)&&live.lines().contains("Giáp: +3")&&live.lines().size()==4,"specific slot and full server details");
  check(!PactGearDetail.detail(details,5).lines().contains("Giáp: +3"),"never mix attribute rows across slots");
  var legacy=PactGearDetail.detail(Arrays.copyOf(details,29),2);
  check(legacy.name().equals(longName)&&legacy.lines().equals(List.of("Độ bền: 65/100","Gốc: Giáp +3")),"honest compatibility fallback");
  check(PactGearDetail.detail(details,1)==null,"empty slot");
  String carried=PactGearDetail.encode(1,"§aTên\tnguy hiểm\n",List.of("Tốc độ\r\nX","\u001eKhông tạo bản ghi mới"));
  check(!carried.contains("\n")&&!carried.contains("\r")&&!carried.contains("§")&&!carried.contains("\u001e"),"sanitize packet delimiters");
  var wrap=PactGearDetail.wrap("Thanh kiếm siêu dài",8,String::length);
  check(String.join(" ",wrap).equals("Thanh kiếm siêu dài")&&wrap.stream().allMatch(line->line.length()<=8),"wrap without truncation");
  check(PactGearDetail.wrap("😃abc",1,s->s.codePointCount(0,s.length())).get(0).equals("😃"),"preserve codepoint");
  var newLines=new java.util.ArrayList<String>();
  for(int i=0;i<24;i++)newLines.add("Chỉ số trang bị "+i);
  newLines.add("Phù phép: Bảo vệ IV");
  details[29]=PactGearDetail.encode(2,longName,newLines);
  check(PactGearDetail.detail(details,2).lines().contains("Phù phép: Bảo vệ IV"),"additional gear signatures must not displace enchantments");
  String oversized=PactGearDetail.encode(2,"A".repeat(300),java.util.Collections.nCopies(100,"B".repeat(200)));
  check(oversized.length()*6+5<=12000,"six maximally packed gear records stay inside decoder bound");
  check(PactGearDetail.durability(100,80,false).equals("20/100 (20%)"),"exact ratio and percentage");
  check(PactGearDetail.durability(100,150,false).equals("0/100 (0%)"),"damaged past cap clamps");
  check(PactGearDetail.durability(100,-10,false).equals("100/100 (100%)"),"negative damage clamps");
  check(PactGearDetail.durability(100,99,true).equals("Vĩnh cửu"),"unbreakable label");
  check(PactGearDetail.durability(0,0,false).equals("Không hao mòn"),"non-damageable label");
  check(PactGearDetail.durabilityColor("Độ bền: 20/100 (20%)")==0xffff655e&&PactGearDetail.durabilityColor("Độ bền: 21/100 (21%)")==0xffffd387,"warning thresholds");
  newLines.add(0,"Độ bền: 42/100 (42%)");details[29]=PactGearDetail.encode(2,longName,newLines);
  var rich=PactGearDetail.detail(details,2);check(rich.lines().contains("Phù phép: Bảo vệ IV")&&rich.lines().contains("Độ bền: 42/100 (42%)"),"durability + 24 gear stats + enchantment remain in packet budget");
  System.out.println("EQUIPMENT DETAIL PASS");
 }
}
