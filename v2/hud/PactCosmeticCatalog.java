package vn.isekai;
import java.util.*;
import java.text.Normalizer;
/** Private catalog preview: sale deliberately disabled until rights and YSM IDs are cleared. */
final class PactCosmeticCatalog {
 static final String ENTRY="@cosmetics58";
 static final String[] ROMAN={"","I","II","III","IV","V","VI","VII","VIII"};
 static final String[] TIERS={"","Thông Thường","Hiếm","Tinh Anh","Sử Thi","Huyền Thoại","Thần Thoại","Thiên Giới","Vĩnh Hằng"};
 private static final int[] PRICE={0,50000,100000,250000,500000,1000000,2500000,5000000,25000000};
 record Model(int image,String code,String name,int tier){
  int price(){return PRICE[tier];}
  boolean saleEnabled(){return false;}
 }
 private static final List<Model> MODELS=List.of(
  new Model(1,"C005","CatDad",1),
  new Model(2,"C007","Phoenix",1),
  new Model(3,"C033","Shirou Emiya",5),
  new Model(5,"C046","Helldiver",2),
  new Model(6,"C067","Tech Jacket",3),
  new Model(8,"F01","Hoshimi Miyabi",3),
  new Model(9,"F02","Youmu Konpaku",7),
  new Model(10,"F06","Furina",4),
  new Model(12,"F08","Mash Kyrielight",8),
  new Model(13,"F15","Wiš'adel",2),
  new Model(14,"F17","Niya",1),
  new Model(15,"F18","Marisa Kirisame",5),
  new Model(16,"F21","Morline",7),
  new Model(17,"F23","Wine Fox · Wedding",4),
  new Model(18,"F29","Faust",4),
  new Model(19,"F30","Sancho",5),
  new Model(20,"F31","Don Quixote",3),
  new Model(21,"F37","Ye Shunguang",6),
  new Model(22,"F40","Elysia · Chibi",3),
  new Model(24,"F45","Stardust · Spring",3),
  new Model(26,"M01","Khaslana",3),
  new Model(27,"M02","Vergil",2),
  new Model(28,"M07","Madara Uchiha",2),
  new Model(29,"M10","Ulpianus",3),
  new Model(31,"M22","Hong Lu · Yurodivy",3),
  new Model(32,"M29","Escanor",3),
  new Model(33,"N001","Von Lycaon",3),
  new Model(35,"N004","Logos",2),
  new Model(36,"N008","Viego",4),
  new Model(37,"N009","Naruto",5),
  new Model(38,"N010","Frieren",6),
  new Model(39,"N018","Raiden Shogun",6),
  new Model(40,"N022","Gray",6),
  new Model(41,"N026","Cartethyia",7),
  new Model(42,"N028","Frostnova",5),
  new Model(43,"N029","Mavuika",4),
  new Model(45,"N032","The Shorekeeper",4),
  new Model(46,"N037","Specter The Unchained",3),
  new Model(48,"N062","Carlotta",6),
  new Model(49,"N063","Chisa",4),
  new Model(50,"N069","Tingyun",7),
  new Model(53,"N098","Mon3tr",5),
  new Model(54,"N099","Narantuya",6),
  new Model(55,"P003","Izayoi Sakuya",6),
  new Model(58,"P014","Ender Dragon",7),
  new Model(59,"P025","NancyLu",6),
  new Model(60,"P027","Lapluma",6),
  new Model(61,"P033","Kiana",7),
  new Model(62,"P034","Bronya",5),
  new Model(63,"P049","Haruka",6),
  new Model(64,"P062","Cao Tháp Ác Hồn",7),
  new Model(65,"P126","Narmaya",7),
  new Model(66,"P138","Molliena",8),
  new Model(68,"P173","Jiangjiang",5),
  new Model(69,"P178","Otto",1),
  new Model(70,"05_magical","Magical Wine Fox",7),
  new Model(71,"15_kluonoa","KLUO-0217",3),
  new Model(72,"21_saint","Saintess Wine Fox",8)
 );
 static List<Model> models(){return MODELS;}
 static List<Model> tier(int t){return MODELS.stream().filter(r->r.tier()==t).toList();}
 static String fold(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","").replace('đ','d');}
 static List<Model> search(int t,String q){String term=fold(q==null?"":q.trim());return tier(t).stream().filter(r->fold(r.name()+" "+r.code()).contains(term)).toList();}
 static String money(int p){return String.format(Locale.ROOT,"%,d",p).replace(',','.')+" xu";}
}
