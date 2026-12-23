package vn.isekai;
import java.util.*;
/** Pure server and client shared catalog. Percent units are integral, HP and MP flat. */
final class PactGearCatalog{
 // Append only: ordinals are persisted in ikGearLines37 item data.
 enum Stat{
  ATTACK("Công vật lý",65,1,10),MAGIC("Công phép",65,1,10),RANGED("Công tầm xa",65,1,10),
  CRIT("Chí mạng",35,1,8),CRIT_POWER("Sát thương chí mạng",40,2,12),PIERCE("Xuyên giáp",30,1,8),SPELL_PIERCE("Xuyên kháng phép",25,1,7),
  LEECH("Hút máu",10,1,3),HASTE("Tốc đánh",25,1,6),HP("HP tối đa",80,2,14),MANA("Mana nghề/G tối đa",50,2,10),
  REGEN("Mana nghề/G hồi thêm/5 giây",10,1,3),ARMOR("Giáp",18,1,5),RESIST("Kháng phép",25,1,7),GUARD("Giảm sát thương",25,1,7),
  MOVE("Tốc chạy",15,1,4),STABILITY("Kháng đẩy lùi",35,1,8),BLOCK("Đỡ đòn",25,1,7),REFLECT("Phản đòn",15,1,4),HEAL("Hồi phục",20,1,6);
  final String vn;final int cap,low,high;
  Stat(String vn,int cap,int low,int high){this.vn=vn;this.cap=cap;this.low=low;this.high=high;}
  String describe(int v){return vn+" +"+v+(this==HP||this==MANA||this==ARMOR||this==REGEN?"":"%");}
 }
 enum Shape{ARC,FOCUS,LINE,RING,SHIELD,BURST}
 record Active(String name,String desc,Shape shape,int range,int targets,int manaOffset,int cooldownOffset,int powerWeight){}
 record Family(String name,String passive,String detail,Stat base,int scale,List<Stat> pool,Active active){}
 record Line(Stat stat,int value){}
 record Palette(int name,int background,int bottom,int border,int glow){}
 static final String[] RARITY={"","Thường","Tinh xảo","Hiếm","Sử thi","Huyền thoại","Thần thoại","Thần khí","Vĩnh hằng","Thiên hà","Khởi nguyên","Thiên Vương","Thiên Đế"};
 static final int[] BASE={3,5,8,11,14,18,22,26,30,34,38,42},POWER={18,28,42,62,90,125,180,250,330,430,550,720},
 MANA={20,20,25,25,30,35,40,45,50,55,60,65},CD={36,35,34,33,32,31,30,29,28,27,26,25};
 static Active a(String n,String d,Shape s,int r,int t,int m,int c,int w){return new Active(n,d,s,r,t,m,c,w);}
 static Family f(String n,String p,String d,Stat b,int w,Active a,Stat...stats){return new Family(n,p,d,b,w,List.of(stats),a);}
 static final Stat AT=Stat.ATTACK,MA=Stat.MAGIC,RA=Stat.RANGED,CR=Stat.CRIT,CP=Stat.CRIT_POWER,PI=Stat.PIERCE,SP=Stat.SPELL_PIERCE,
 LE=Stat.LEECH,HA=Stat.HASTE,HP=Stat.HP,MP=Stat.MANA,RE=Stat.REGEN,AR=Stat.ARMOR,RS=Stat.RESIST,GU=Stat.GUARD,MV=Stat.MOVE,ST=Stat.STABILITY,BL=Stat.BLOCK,RF=Stat.REFLECT,HE=Stat.HEAL;
 static final Family[] F={null,
 f("Trường kiếm Bình Minh","Nhật Ấn","Ba đòn liên tiếp vào mục tiêu tạo Nhật Ấn.",AT,100,a("Bình Minh Phá","Quét kiếm khí trước mặt.",Shape.ARC,5,3,0,0,100),AT,CR,CP,PI,HA,LE),
 f("Kiếm Vũ Nguyệt","Nguyệt Liên","Liên kích tăng lực khi đánh cùng mục tiêu.",AT,85,a("Nguyệt Ảnh Liên Trảm","Ba nhát cách nhau, bậc 10 thêm một nhát.",Shape.FOCUS,5,1,0,-2,105),AT,CR,CP,PI,HA,LE),
 f("Kiếm Lưu Quang","Lưu Quang","Đòn thường xuyên giáp.",AT,90,a("Điểm Huyệt","Đâm chính xác xuyên giáp.",Shape.FOCUS,6,1,-5,-1,85),AT,CR,CP,PI,HA,MV),
 f("Búa Thiên Thạch","Thạch Chấn","Định kỳ làm chậm quái thường.",AT,120,a("Thiên Thạch Chấn","Chấn động vòng tròn.",Shape.RING,5,3,5,5,110),AT,PI,CP,ST,GU,HP),
 f("Thương Vân Hải","Vân Hải","Đánh từ ít nhất ba ô tăng lực.",AT,105,a("Hải Long Xuyên","Đâm xuyên đường thẳng.",Shape.LINE,8,2,0,1,100),AT,CR,PI,CP,HA,MV),
 f("Lưỡi hái Dạ Khúc","Thu Hồn","Hút máu có giới hạn.",AT,80,a("Dạ Khúc Thu Hồn","Quét vòng cung hồi sinh lực.",Shape.ARC,5,3,0,3,90),AT,LE,CR,CP,HA,PI),
 f("Cung Sao Băng","Tinh Nhãn","Tăng lực mũi tên từ xa.",RA,110,a("Tinh Tiễn","Tinh tiễn đơn mục tiêu.",Shape.FOCUS,16,1,0,-1,105),RA,CR,CP,PI,HA,MV),
 f("Trượng Sương Lam","Băng Liên","Đánh quái mang hàn khí có thưởng.",MA,90,a("Lam Băng Ấn","Vòng băng làm chậm quái thường.",Shape.RING,7,3,5,2,95),MA,SP,MP,RE,CR,GU),
 f("Trượng Hồng Nguyệt","Huyết Ấn","Hồi sức giới hạn khi đánh trúng.",MA,95,a("Huyết Nguyệt Ấn","Dồn lực và hồi sức.",Shape.FOCUS,8,1,5,2,90),MA,SP,MP,RE,LE,HE),
 f("Kiếm","Kiếm ý","Đòn chính xác.",AT,75,a("Phá không","Một vòng kiếm khí.",Shape.ARC,4,2,-5,-2,75),AT,CR,CP,PI,HA,LE),
 f("Rìu và vũ khí nặng","Trọng kích","Tăng lực khi tung đòn.",AT,100,a("Phá giáp","Chấn động nặng.",Shape.RING,4,2,0,4,85),AT,PI,CP,ST,GU,HP),
 f("Khiên","Hộ thân","Giảm sát thương khi đỡ đòn.",BL,65,a("Thành Lũy","Tạo lá chắn trong chín giây.",Shape.SHIELD,0,0,-5,5,60),BL,GU,ST,RF,HP,RS),
 f("Mũ","Tỉnh thức","Kháng phép và điều hòa mana.",RS,30,null,RS,MP,RE,HP,AR,GU),
 f("Áo giáp","Kiên định","Tăng phòng thủ.",AR,25,null,AR,GU,ST,HP,RS,RF),
 f("Quần giáp","Bền bỉ","Duy trì phòng thủ và sức bền.",GU,25,null,GU,HP,AR,RS,ST,MV),
 f("Giày","Linh hoạt","Tăng tốc chạy.",MV,20,null,MV,HP,GU,ST,AR,RS),
 f("Phụ kiện","Tinh ấn","Bổ trợ theo thuộc tính.",MP,24,null,MP,RE,HE,HP,CR,RS,GU),
 f("Cung và nỏ","Tầm xa","Thưởng chính xác từ xa.",RA,80,a("Xuyên Vân","Mũi tên xuyên hướng ngắm.",Shape.LINE,14,2,0,0,80),RA,CR,CP,PI,HA,MV),
 f("Trượng phép","Cộng minh","Công phép và mana.",MA,80,a("Tinh thuật","Pháp lực bùng lên quanh điểm ngắm.",Shape.RING,6,2,5,3,75),MA,SP,MP,RE,HE,CR),
 f("Công cụ","Sức bền","Bổ trợ sức sống và công.",AT,25,null,AT,HP,AR,ST,MV,HA),
 f("Nhẫn Mạch Sao","Tinh mạch","Tăng mana và hồi phục năng lượng.",MP,30,null,MP,RE,MA,SP,HE,RS),
 f("Nhẫn Thời Vũ","Thời vũ","Tăng nhịp ra đòn và năng lượng.",HA,20,null,HA,RE,CR,MV,MP,AT),
 f("Dây chuyền Tĩnh Tâm","Tĩnh tâm","Bảo vệ pháp lực.",RS,25,null,RS,MP,GU,HE,RE,HP),
 f("Dây chuyền Thiên Sơn","Sơn hộ","Tăng sinh lực và kháng đòn.",HP,35,null,HP,ST,GU,AR,RF,RS),
 f("Cánh Ngân Hà","Tinh vũ","Tăng linh hoạt và sinh lực.",MV,20,null,MV,HP,RS,ST,RA,GU),
 f("Đại kiếm Long Hỏa","Long lực","Tăng lực khi địch yếu máu.",AT,115,a("Long Hỏa Quét","Kiếm khí quét rộng.",Shape.ARC,6,3,5,4,110),AT,CP,PI,GU,HP,ST),
 f("Đao Bạch Phong","Phong trảm","Thưởng khi đổi mục tiêu.",AT,95,a("Bạch Phong Đoạn","Chém chính xác vào mục tiêu yếu.",Shape.FOCUS,5,1,-5,-3,90),AT,CR,CP,HA,MV,PI),
 f("Đại phủ Phá Sơn","Sơn Phá","Lực xuyên giáp bổ sung.",AT,125,a("Phá Sơn","Bổ hai mục tiêu gần.",Shape.ARC,5,2,5,5,115),AT,PI,CP,GU,ST,HP),
 f("Kích Vân Long","Long tuyến","Tăng lực ở cự ly 3 ô trở lên.",AT,105,a("Long tuyến xuyên","Đâm theo tuyến dài.",Shape.LINE,9,3,5,3,100),AT,PI,CR,CP,HA,MV),
 f("Đao Liên Hoa","Hoa ấn","Liên kích tích lực.",AT,95,a("Liên Hoa Vũ","Vòng đao rộng.",Shape.ARC,7,3,0,1,90),AT,CR,HA,LE,MV,CP),
 f("Song nguyệt đao","Nguyệt vòng","Đòn liên tục tăng chí mạng.",AT,90,a("Nguyệt luân","Quét vòng tròn cận thân.",Shape.RING,4,3,0,0,95),AT,CR,CP,HA,MV,LE),
 f("Song đao Xích Ảnh","Xích liên","Đòn dồn liên tục.",AT,82,a("Xích Ảnh Liên Kích","Hai nhịp nhanh, bậc cao ba nhịp.",Shape.FOCUS,5,1,-5,-3,95),AT,HA,CR,CP,LE,MV),
 f("Song sai Băng Tâm","Băng khóa","Định kỳ làm chậm quái thường.",AT,85,a("Băng Tâm Khóa","Đâm chặn địch, làm chậm.",Shape.FOCUS,4,1,-5,-2,85),AT,PI,CR,HA,GU,MV),
 f("Luân Tinh Vân","Tinh vòng","Đánh xa tăng sát thương.",AT,90,a("Tinh Vân Bạo","Luân đao nổ quanh điểm trúng.",Shape.BURST,12,3,5,3,90),AT,CR,CP,PI,MV,HA)
 };
 static final int FAMILIES=F.length-1;
 static final Palette[] COLORS={null,
 new Palette(0xe1e9f5,0xf0141822,0xf0232938,0xff8596ad,0xb0bdd0),
 new Palette(0x77eba4,0xf00c2619,0xf0184230,0xff49c87a,0x76ffc2),
 new Palette(0x6cb6ff,0xf0112245,0xf01b3d68,0xff398ce8,0x75d4ff),
 new Palette(0xce99ff,0xf025163d,0xf0432064,0xffa967ed,0xe0adff),
 new Palette(0xffac4c,0xf03b1b0a,0xf0643514,0xffe87b24,0xffcb68),
 new Palette(0xff6979,0xf036101d,0xf069202c,0xffe53d65,0xff8da8),
 new Palette(0xffe982,0xf02e240e,0xf0694d14,0xffffd34d,0xffffbf),
 new Palette(0x64f4eb,0xf00b3034,0xf01d5354,0xff3ee8d6,0xb5fff1),
 new Palette(0xc0acff,0xf015102d,0xf03b2d67,0xff9686ff,0xddd0ff),
 new Palette(0xff3c3c,0xf035080e,0xf06b0915,0xffff2626,0xff5454),
 new Palette(0x999ca3,0xf008090b,0xf02a2b30,0xff888c96,0xc0c3cc),
 new Palette(0xffe3fc,0xf023143c,0xf04a3b60,0xffffd3fa,0xffffff)};
 static Family family(int f){return f>0&&f<F.length?F[f]:null;}
 static Palette palette(int g){return g>=1&&g<=12?COLORS[g]:null;}
 static String rarity(int g){return g>=1&&g<=12?RARITY[g]:"";}
 static final int[] RAINBOW={0xff4757,0xffa502,0xffee55,0x4cdf79,0x45c7ff,0x7772ff,0xe66dff};
 static int nameColor(int g,int index){return g==12?RAINBOW[Math.floorMod(index,RAINBOW.length)]:palette(g).name();}
 record Fx(double x,double y,double z,int color){}
 static Fx revealPoint(int g,int i,int n,double phase){
  double t=i/(double)Math.max(1,n-1),a=2*Math.PI*i/n+phase,r=1;
  double y=.7;
  switch(g){
   case 5->{r=.65+t*.45;y=.2+t*1.5;}
   case 6->{r=.35+.68*Math.sin(Math.PI*t);y=.15+1.8*t;a*=1.8;}
   case 7->{r=.7+.35*Math.cos(5*a);y=.65+.22*Math.sin(5*a);}
   case 8->{r=.7+(i%2)*.3;a+=i%2*Math.PI;y=.2+1.5*t;}
   case 9->{r=.65+.5*Math.cos(6*a);y=.6+.45*Math.sin(3*a);}
   case 10->{r=.75+.4*Math.cos(3*a);y=.25+1.1*(i%3)/2.;}
   case 11->{r=1+.28*Math.cos(4*a);y=.25+(i%2)*1.1;}
   case 12->{r=1.0+.35*Math.cos(7*a);y=.45+.7*Math.abs(Math.sin(3.5*a));}
  }
  return new Fx(r*Math.cos(a),y,r*Math.sin(a),nameColor(g,i));
 }
 static int count(int g){return g<1?0:g<=2?1:g<=4?2:g<=6?3:g<=8?4:g<=10?5:6;}
 static int min(Stat s,int g){return Math.max(1,s.low+(g-1)*s.high/20);}
 static int max(Stat s,int g){return min(s,g)+Math.max(1,g*s.high/12);}
 static List<Line> roll(int f,int g,long seed){
  var v=family(f);if(v==null||g<1||g>12)return List.of();
  var rng=new Random(seed^0x16b7fae81356bd4aL^(long)f*31337L^(long)g*3719L);
  var pool=new ArrayList<>(v.pool());Collections.shuffle(pool,rng);var lines=new ArrayList<Line>();
  for(int i=0;i<Math.min(count(g),pool.size());i++){var s=pool.get(i);int lo=min(s,g),hi=max(s,g);lines.add(new Line(s,lo+rng.nextInt(hi-lo+1)));}
  return List.copyOf(lines);
 }
 static int cap(Stat s,int value){return Math.max(0,Math.min(s.cap,value));}
 static int enhanced(int v,int upgrade){return Math.max(0,(int)Math.round(v*(100+Math.max(0,Math.min(20,upgrade)))/100d));}
 static int base(int f,int g,int u){return family(f)==null||g<1||g>12?0:enhanced(Math.max(1,Math.round(BASE[g-1]*family(f).scale()/100f)),u);}
 static int power(int f,int g,int u){var v=family(f);return v==null||v.active()==null||g<1||g>12?0:enhanced(Math.round(POWER[g-1]*v.active().powerWeight()/100f),u);}
 static int mana(int f,int g){return Math.max(5,MANA[g-1]+family(f).active().manaOffset());}
 static int cd(int f,int g){return Math.max(10,CD[g-1]+family(f).active().cooldownOffset());}
 static int range(int f,int g){return family(f).active().range()+(g>=7?1:0)+(g>=10?1:0);}
 static int hits(int f,int g){return f==2?(g>=10?4:3):f==32?(g>=7?3:2):1;}
}
