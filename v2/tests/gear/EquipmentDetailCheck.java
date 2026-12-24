package vn.isekai;

import java.util.Arrays;
import java.util.List;

public final class EquipmentDetailCheck {
 static void check(boolean pass,String message){if(!pass)throw new AssertionError(message);}
 public static void main(String[] args){
  var details=new String[30];Arrays.fill(details,"");
  String longName="Giày của Mầm xanh qua những tháng dài ở Vọng Tinh";
  details[10]="Tay chính • Gươm|Chân • "+longName+" • Bền 65/100|Gốc • Giáp +3|Đầu • Mũ";
  String[] roman={"I","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII"};
  for(int i=1;i<=12;i++){int max=i<=10?10:12;
   check(PactGearDetail.roman(i).equals(roman[i-1]),"roman tier "+i);
   String label=PactGearDetail.rarityText("Tên",i,max);
   check(label.equals("Độ hiếm: Tên "+roman[i-1]+" ("+roman[i-1]+"/"+roman[max-1]+")"),"rarity label");
   check(PactGearDetail.rarity(new PactGearDetail.Detail(0,"test",List.of(label)))==i,"roman profile decode");
   check(PactGearDetail.rarity(new PactGearDetail.Detail(0,"test",List.of("Độ hiếm: Tên ("+i+"/"+max+")")))==i,"legacy profile decode");
   check(PactGearDetail.legacyLore("✦ Tên  ·  Bậc "+i+"/"+max,"N").equals("✦ Tên · "+roman[i-1]+"/"+roman[max-1]),"legacy stored lore");
   check(PactGearDetail.legacyGearText("Chính • Tên +7 • Bậc "+i).equals("Chính • Tên +7 • Bậc "+roman[i-1]),"exact old shop display");
  }
  check(PactGearDetail.legacyLore("Alt + V  /  Trang bị","N").equals("N → Trang bị"),"old tooltip shortcut");
  check(PactGearDetail.legacyLore("N → Mây Đào  /  Trang bị","K").equals("K → Trang bị"),"actual remapped shortcut");
  check(PactGearDetail.legacyLore("Độ bền: 12/100 (12%)","N").equals("Độ bền: 12/100 (12%)"),"durability unchanged");
  check(PactGearDetail.legacyLore("Alt + V là tên người","N").equals("Alt + V là tên người"),"arbitrary text unchanged");
  check(PactGearDetail.legacyGearText("Chính • Kiếm bậc 5 +7 • Bậc 10").equals("Chính • Kiếm bậc 5 +7 • Bậc X"),"preserve custom item name");
  String[] workshopKinds={"sword","axe","bow","crossbow","trident","shield","helmet","chestplate","leggings","boots","pickaxe","fishing_rod"};
  for(int id=1;id<=48;id++){
   int g=(id-1)/12+1,k=(id-1)%12;
   String item="minecraft:"+(switch(k){case 2,3,4,5,11->workshopKinds[k];default->(g==1?"iron":g==4?"netherite":"diamond")+"_"+workshopKinds[k];});
   String line="Xưởng sao • Bậc "+g,shown="Xưởng sao • Bậc "+roman[g-1];
   check(PactGearDetail.workshopLore(line,id,item).equals(shown),"valid generated workshop lore "+id);
   check(PactGearDetail.workshopLore(line,id,"minecraft:bread").equals(line),"wrong native type preserved");
   check(PactGearDetail.workshopLore(line,0,item).equals(line),"no legacy ID preserves player lore");
   check(PactGearDetail.workshopLore(line+" của tôi",id,item).equals(line+" của tôi"),"custom lore untouched");
   check(PactGearDetail.workshopLore(shown,id,item).equals(shown),"already normalized stable");
  }
  System.out.println("LEGACY WORKSHOP ROMAN DETAIL PASS 48 VALID IDENTITIES EXACT GENERATED ONLY");
  System.out.println("ROMAN GEAR TIER PRESENTATION PASS 12 WEAPON 10 ARMOR LEGACY LORE HOTKEY");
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
