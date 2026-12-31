package vn.isekai;
import java.util.*;
/** Pure server and client shared catalog. Percent units are integral, HP and MP flat. */
final class PactGearCatalog{
 // Append only: ordinals are persisted in ikGearLines37 item data.
 enum Stat{
  ATTACK("Công vật lý",65,1,10),MAGIC("Công phép",65,1,10),RANGED("Công tầm xa",65,1,10),
  CRIT("Chí mạng",35,1,8),CRIT_POWER("Sát thương chí mạng",40,2,12),PIERCE("Xuyên giáp",30,1,8),SPELL_PIERCE("Xuyên kháng phép",25,1,7),
  LEECH("Hút máu",8,1,3),HASTE("Tốc đánh",25,1,6),HP("HP tối đa",80,2,14),MANA("Mana nghề tối đa",50,2,10),
  REGEN("Mana nghề hồi thêm/5 giây",10,1,3),ARMOR("Giáp",18,1,5),RESIST("Kháng phép",25,1,7),GUARD("Giảm sát thương",25,1,7),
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
 f("Trường kiếm Bình Minh","Nhật Ấn","Ba đòn liên tiếp vào mục tiêu tạo Nhật Ấn.",AT,100,a("Bình Minh Phá","Quét rộng trước mặt, chia đều lực kiếm cho nhóm địch.",Shape.ARC,5,3,0,0,100),AT,CR,CP,PI,HA,LE),
 f("Kiếm Vũ Nguyệt","Nguyệt Liên","Liên kích tăng sát thương khi đánh cùng mục tiêu.",AT,85,a("Nguyệt Ảnh Liên Trảm","Liên kích khóa cùng một địch, nhát cuối dồn lực; bậc X thêm một nhát.",Shape.FOCUS,5,1,0,-2,105),AT,CR,CP,PI,HA,LE),
 f("Kiếm Lưu Quang","Lưu Quang","Đòn thường xuyên giáp.",AT,90,a("Lưu Quang Phá Giáp","Một đường kiếm hẹp xuyên giáp, dồn lực vào một mục tiêu.",Shape.LINE,6,1,0,-5,84),AT,CR,CP,PI,HA,MV),
 f("Búa Thiên Thạch","Thạch Chấn","Định kỳ làm chậm quái thường.",AT,120,a("Thiên Thạch Chấn","Đập đất chấn động quanh người, làm chậm và đẩy lùi quái thường.",Shape.RING,4,3,0,5,109),AT,PI,CP,ST,GU,HP),
 f("Thương Vân Hải","Vân Hải","Đánh từ ít nhất ba ô tăng sát thương.",AT,105,a("Hải Long Xuyên","Đâm xuyên hành lang cực hẹp, dồn lực vào mục tiêu đầu.",Shape.LINE,8,2,0,1,100),AT,CR,PI,CP,HA,MV),
 f("Lưỡi hái Dạ Khúc","Thu Hồn","Hút máu có giới hạn.",AT,80,a("Dạ Khúc Đoạt Hồn","Vòng lưỡi hái hút sinh lực từ tối đa ba mục tiêu; hồi máu có trần.",Shape.ARC,5,3,0,2,97),AT,LE,CR,CP,HA,PI),
 f("Cung Sao Băng","Tinh Nhãn","Tăng sát thương mũi tên từ xa; 3 đòn tích Tinh Ấn.",RA,110,a("Tinh Tiễn","Tinh tiễn đơn mục tiêu; 3 Tinh Ấn đổi thành Mưa Sao Băng (tối đa 3 mục tiêu).",Shape.FOCUS,16,1,0,-1,105),RA,CR,CP,PI,HA,MV),
 f("Trượng Sương Lam","Băng Liên","Đánh quái mang hàn khí có thưởng.",MA,90,a("Băng Liên Tuyệt Vực","Kết giới rộng làm chậm sâu tối đa bốn địch.",Shape.RING,9,4,0,2,95),MA,SP,MP,RE,CR,GU),
 f("Trượng Hồng Nguyệt","Huyết Ấn","Hồi sức giới hạn khi đánh trúng.",MA,95,a("Huyết Nguyệt Hấp Linh","Dồn lực vào một địch gần tâm, hút sinh lực có trần.",Shape.FOCUS,11,1,0,1,96),MA,SP,MP,RE,LE,HE),
 f("Kiếm","Kiếm ý","Đòn chính xác.",AT,75,a("Kiếm Ý Điểm Tâm","Một nhát kiếm chính xác, cận chiến đơn mục tiêu, hồi nhanh.",Shape.FOCUS,4,1,0,-7,79),AT,CR,CP,PI,HA,LE),
 f("Rìu và vũ khí nặng","Trọng kích","Tăng sát thương khi tung đòn.",AT,100,a("Trọng Kích Phá Vệ","Bổ đôi giáp địch phía trước, đẩy lùi quái phụ.",Shape.ARC,4,2,0,3,101),AT,PI,CP,ST,GU,HP),
 f("Khiên","Hộ thân","Giảm sát thương khi đỡ đòn.",BL,65,null,BL,GU,ST,RF,HP,RS),
 f("Mũ","Tỉnh thức","Kháng phép và điều hòa mana.",RS,30,null,RS,MP,RE,HP,AR,GU),
 f("Áo giáp","Kiên định","Tăng phòng thủ.",AR,25,null,AR,GU,ST,HP,RS,RF),
 f("Quần giáp","Bền bỉ","Duy trì phòng thủ và sức bền.",GU,25,null,GU,HP,AR,RS,ST,MV),
 f("Giày","Linh hoạt","Tăng tốc chạy.",MV,20,null,MV,HP,GU,ST,AR,RS),
 f("Phụ kiện","Tinh ấn","Bổ trợ theo thuộc tính.",MP,24,null,MP,RE,HE,HP,CR,RS,GU),
 f("Cung và nỏ","Tầm xa","Thưởng chính xác từ xa.",RA,80,a("Liên Tiễn Xuyên Phong","Hai mũi xuyên tuyến hẹp, địch trước chịu phần lớn sát thương.",Shape.LINE,13,2,0,-2,91),RA,CR,CP,PI,HA,MV),
 f("Trượng phép","Cộng minh","Công phép và mana.",MA,80,a("Tinh Môn Phá Giới","Hai địch gần tâm pháp trận chịu đòn xuyên phòng thủ.",Shape.LINE,11,2,0,3,90),MA,SP,MP,RE,HE,CR),
 f("Công cụ","Sức bền","Bổ trợ sức sống và công.",AT,25,null,AT,HP,AR,ST,MV,HA),
 f("Nhẫn Mạch Sao","Tinh mạch","Tăng mana và hồi phục năng lượng.",MP,30,null,MP,RE,MA,SP,HE,RS),
 f("Nhẫn Thời Vũ","Thời vũ","Tăng nhịp ra đòn và năng lượng.",HA,20,null,HA,RE,CR,MV,MP,AT),
 f("Dây chuyền Tĩnh Tâm","Tĩnh tâm","Bảo vệ pháp lực.",RS,25,null,RS,MP,GU,HE,RE,HP),
 f("Dây chuyền Thiên Sơn","Sơn hộ","Tăng sinh lực và kháng đòn.",HP,35,null,HP,ST,GU,AR,RF,RS),
 f("Cánh Ngân Hà","Tinh vũ","Tăng linh hoạt và sinh lực.",MV,20,null,MV,HP,RS,ST,RA,GU),
 f("Đại kiếm Long Hỏa","Long lực","Tăng sát thương khi địch yếu máu; 3 đòn tích nhiệt.",AT,115,a("Long Hỏa Quét","Kiếm khí nặng đẩy lùi quái thường; 3 Nhiệt Ấn bùng lửa.",Shape.ARC,6,3,5,4,110),AT,CP,PI,GU,HP,ST),
 f("Đao Bạch Phong","Phong trảm","Thưởng khi đổi mục tiêu.",AT,95,a("Bạch Phong Hoàn Trảm","Quét nhanh nhiều mục tiêu trước mặt; hồi chiêu ngắn.",Shape.ARC,5,3,0,-5,82),AT,CR,CP,HA,MV,PI),
 f("Đại phủ Phá Sơn","Sơn Phá","Lực xuyên giáp bổ sung.",AT,125,a("Phá Sơn Tuyệt Phủ","Cú bổ nặng đơn mục tiêu xuyên giáp mạnh; hồi lâu.",Shape.FOCUS,4,1,0,7,119),AT,PI,CP,GU,ST,HP),
 f("Kích Vân Long","Long tuyến","Tăng sát thương ở cự ly 3 ô trở lên.",AT,105,a("Long tuyến xuyên","Tuyến đâm dài và rộng hơn thương, đẩy lùi quái thứ cấp.",Shape.LINE,9,3,5,3,100),AT,PI,CR,CP,HA,MV),
 f("Đao Liên Hoa","Hoa ấn","Liên kích tích sát thương.",AT,95,a("Liên Hoa Vũ","Liên trảm theo ba cánh hoa, hút sinh lực có giới hạn.",Shape.FOCUS,5,1,0,-1,97),AT,CR,HA,LE,MV,CP),
 f("Song nguyệt đao","Nguyệt vòng","Đòn liên tục tăng chí mạng.",AT,90,a("Song Nguyệt Toàn Luân","Xoay hai lưỡi đao phủ vòng gần, chia lực cho ba mục tiêu.",Shape.RING,5,3,0,-1,91),AT,CR,CP,HA,MV,LE),
 f("Song đao Xích Ảnh","Xích liên","Đòn dồn liên tục.",AT,82,a("Xích Ảnh Liên Kích","Hai nhịp nhanh cách 11 tick, bậc cao ba nhịp; các nhát sau dồn lực.",Shape.FOCUS,5,1,-5,-3,95),AT,HA,CR,CP,LE,MV),
 f("Song sai Băng Tâm","Băng khóa","Định kỳ làm chậm quái thường.",AT,85,a("Băng Tâm Phong Tỏa","Khóa chậm mạnh và làm suy yếu hai địch gần nhất.",Shape.RING,4,2,0,0,82),AT,PI,CR,HA,GU,MV),
 f("Luân Tinh Vân","Tinh vòng","Đánh xa tăng sát thương.",RA,90,a("Tinh Vân Hồi Toàn","Luân đao bật tới địch gần nhất từ từng điểm chạm, tối đa ba địch, lực giảm dần.",Shape.BURST,12,3,5,3,90),RA,CR,CP,PI,MV,HA),
 f("Cung Tuyết Linh","Hàn Tiễn","Mỗi ba mũi tên khóa băng.",RA,98,a("Tuyết Linh Hàn Tiễn","Mũi tên băng khóa chậm mục tiêu chính, lan hàn khí tới một địch gần.",Shape.BURST,14,2,0,1,90),RA,PI,MV,CR,HA,GU),
 f("Cung Lôi Vũ","Lôi Ảnh","Liên xạ tích điện.",RA,100,a("Thiên Lôi Tiễn","Sét phân nhánh xa quanh địch chính, lan tối đa ba địch và làm chậm.",Shape.BURST,15,3,0,2,96),RA,CR,CP,PI,HA,MV),
 f("Cung U Minh","Ảnh Săn","Đòn mở và kết liễu.",RA,105,a("U Minh Liệp Sát","Mũi tên bóng tối dồn sát thương lên địch thấp máu.",Shape.FOCUS,16,1,0,3,100),RA,CR,CP,PI,MV,LE),
 f("Kiếm Nhật Thực","Hoàng Hôn","Đòn chí mạng khi địch yếu.",AT,110,a("Nhật Thực Trảm","Chém vòng nhật thực, ưu tiên mục tiêu yếu máu để kết liễu.",Shape.ARC,6,3,0,3,105),AT,CP,PI,GU,HP,CR),
 f("Kiếm Tinh Hà","Tinh Hạch","Nhịp chém xen phá giáp.",AT,94,a("Tinh Hà Phá Mạch","Đâm kiếm xuyên tuyến hẹp, phá giáp lên hai mục tiêu.",Shape.LINE,6,2,0,-3,89),AT,PI,HA,CP,CR,MV),
 f("Trượng Phượng Viêm","Hỏa Tâm","Liên phép dồn hỏa lực.",MA,105,a("Phượng Viêm Thiên Hỏa","Hỏa ngục rộng, tâm trận cháy lâu hơn và chịu lực lớn nhất.",Shape.BURST,10,5,0,4,103),MA,SP,CR,MP,RE,HP),
 f("Trượng Lôi Vực","Lôi Ấn","Phép mở dồn lực và khóa chậm.",MA,96,a("Lôi Vực Thiên Dẫn","Sét lan tới bốn địch, nhánh sau giảm lực và làm chậm.",Shape.BURST,13,4,0,2,88),MA,SP,MP,RE,CR,HE),
 f("Nỏ Hắc Tinh","Vực Tiễn","Xuyên giáp và hạ mục tiêu yếu.",RA,108,a("Hắc Tinh Phá Giáp","Một mũi năng lượng cần ngắm chuẩn, xuyên giáp và kết liễu địch yếu.",Shape.FOCUS,18,1,0,5,116),RA,PI,CP,CR,ST,LE),
 f("Mũ Tinh Vệ","Tinh Mạch","Tăng dự trữ mana nghề.",MP,30,null,MP,RE,RS,HP,GU,AR),
 f("Giáp Huyền Vũ","Bích Lũy","Tăng sinh lực bảo hộ.",HP,32,null,HP,AR,GU,RS,ST,RF),
 f("Quần Long Giáp","Long Trụ","Kháng đẩy lùi kiên định.",ST,29,null,ST,AR,GU,HP,MV,RS),
 f("Giày Vân Hành","Vân Bộ","Tốc chạy và hồi phục.",MV,23,null,MV,HE,HP,GU,ST,RS)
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
 static int leechPercent(int value){return cap(Stat.LEECH,value);}
 static int cap(Stat s,int value){return Math.max(0,Math.min(s.cap,value));}
 static int enhanced(int v,int upgrade){return Math.max(0,(int)Math.round(v*(100+Math.max(0,Math.min(20,upgrade)))/100d));}
 static int base(int f,int g,int u){return family(f)==null||g<1||g>12?0:enhanced(Math.max(1,Math.round(BASE[g-1]*family(f).scale()/100f)),u);}
 // Optional G is a property of the current family/grade, not a persisted item roll.
 // Old items therefore retain their ID, quality, upgrade and every saved affix.
 static boolean weapon(int f){return f>=1&&f<=11||f>=18&&f<=19||f>=26&&f<=42;}
 static boolean valid(int f,int g){return family(f)!=null&&g>=1&&g<=12;}
 static boolean hasG(int f,int g){
  return valid(f,g)&&g>=5&&weapon(f)&&family(f).active()!=null;
 }
 static Active active(int f,int g){return hasG(f,g)?family(f).active():null;}
 static int power(int f,int g,int u){var a=active(f,g);return a==null?0:enhanced(Math.round(POWER[g-1]*a.powerWeight()/100f),u);}
 static int mana(int f,int g){return 0;}
 static int cd(int f,int g){var a=active(f,g);if(a==null)return 0;var spell=PactStaffSpell.ultimate(f);return spell!=null?spell.cooldown():Math.max(10,CD[g-1]+a.cooldownOffset());}
 static int range(int f,int g){var a=active(f,g);return a==null?0:a.range()+(g>=7?1:0)+(g>=10?1:0);}
 static int hits(int f,int g){return !hasG(f,g)?0:f==2?(g>=10?4:3):f==32?(g>=7?3:2):f==30?3:1;}

 enum Trigger{THIRD,CHAIN,PIERCE,SLOW,LONG_MELEE,DRAIN,RANGED,FROST,OPEN,SECOND,EXECUTE,LOW_HP}
 record Passive(String name,Trigger trigger,int power){}
 record AttackContext(int hits,double distanceSquared,double targetHealth,double playerHealth,boolean ranged,boolean magic,boolean slowed){}
 record Proc(int bonus,int pierce,int slowTicks,int leech){boolean triggered(){return bonus>0||pierce>0||slowTicks>0||leech>0;}}
 static Trigger primary(int f){return switch(f){
  case 1->Trigger.THIRD;case 2,30,32->Trigger.CHAIN;case 3,28->Trigger.PIERCE;
  case 4,33->Trigger.SLOW;case 5,29->Trigger.LONG_MELEE;case 34->Trigger.RANGED;case 6,9->Trigger.DRAIN;
  case 7,18->Trigger.RANGED;case 8->Trigger.FROST;case 10,27->Trigger.OPEN;
  case 11,31->Trigger.SECOND;case 19->Trigger.THIRD;case 26,38->Trigger.EXECUTE;case 35->Trigger.FROST;case 36,40->Trigger.CHAIN;case 37,41->Trigger.OPEN;case 39,42->Trigger.PIERCE;default->null;
 };}
 static Trigger secondary(int f){return switch(f){
  case 4,11->Trigger.PIERCE;case 6->Trigger.EXECUTE;case 9->Trigger.LOW_HP;
  case 18->Trigger.OPEN;case 28->Trigger.SECOND;case 30->Trigger.DRAIN;
  case 31->Trigger.CHAIN;case 33->Trigger.OPEN;case 35->Trigger.RANGED;case 37,42->Trigger.EXECUTE;case 39->Trigger.SECOND;case 41->Trigger.FROST;default->null;
 };}
 static String secondName(int f){return switch(f){
  case 4->"Toái Giáp";case 6->"Tàn Hồn";case 9->"Huyết Hộ";case 11->"Trọng Phá";
  case 18->"Khai Viễn";case 28->"Sơn Liệt";case 30->"Hoa Sinh";case 31->"Nguyệt Khắc";
  case 33->"Băng Phong";case 35->"Tuyết Vũ";case 37->"Tàn Ảnh";case 39->"Tinh Nhịp";case 41->"Lôi Tỏa";case 42->"Vực Săn";default->"";
 };}
 static List<Passive> passives(int f,int g){
  if(!valid(f,g)||primary(f)==null)return List.of();
  var second=secondary(f);boolean dual=g>=7&&second!=null;
  int power=g<=4?2+g:7+(g-5)*2;
  if((!hasG(f,g)||newActive(f))&&g>=5)power+=dual?1:3;
  if(dual)return List.of(new Passive(family(f).passive(),primary(f),power),new Passive(secondName(f),second,Math.max(4,power/2)));
  return List.of(new Passive(family(f).passive(),primary(f),power));
 }
 // A separate, modest progression term avoids plateau when affix caps have been reached.
 // It affects only compatible ordinary weapon attacks, never profession or G casts.
 private static final int[] SIGNATURE={0,0,0,2,7,12,18,25,33,42,52,64};
 static boolean newActive(int f){return switch(f){case 3,4,6,9,10,11,18,27,28,30,31,33,35,37,39,41,42->true;default->false;};}
 static int normalBonus(int f,int g){
  if(!valid(f,g)||!weapon(f))return 0;
  int weight=switch(f){case 4,11,26,28->114;case 3,32,33->94;case 5,29->106;case 7,37,42->108;case 8,9,19,41->98;case 34->100;case 40->110;default->100;};
  return Math.round(SIGNATURE[g-1]*weight/100f)+(g>=5&&(!hasG(f,g)||newActive(f))?2+(g-5):0);
 }
 // Derived from the existing upgrade and rolled line; no new persistence or set requirement.
 static boolean awakened(int f,int g,int u){return valid(f,g)&&g>=9&&u>=10;}
 static int resonance(int f,int g,List<Line> lines){
  if(!weapon(f)||!valid(f,g)||g<5)return 0;
  return lines.stream().filter(l->(l.stat()==family(f).base()||f==34&&l.stat()==AT)).mapToInt(l->Math.min(6,Math.max(1,l.value()/2))).max().orElse(0);
 }
 // Single compatible equipped support piece gives a small optional bonus; never stacks.
 static int synergy(int f,int g,int support,int sg,List<Line> lines){
  if(!weapon(f)||!valid(f,g)||g<5||!valid(support,sg)||sg<5||weapon(support)||support==20)return 0;
  var compatible=switch(family(f).base()){
   case RANGED->EnumSet.of(Stat.MOVE,Stat.HASTE);
   case MAGIC->EnumSet.of(Stat.MANA,Stat.REGEN);
   default->EnumSet.of(Stat.ARMOR,Stat.GUARD,Stat.STABILITY,Stat.BLOCK);
  };
  return compatible.contains(family(support).base())||lines.stream().anyMatch(l->compatible.contains(l.stat()))?3:0;
 }
 static String synergyLabel(int f){return switch(family(f).base()){
  case RANGED->"tốc chạy/đánh";case MAGIC->"mana/hồi mana";default->"giáp/đỡ/kháng đẩy lùi";
 };}
 static boolean charged(int f,int g,int hits){return (f==7||f==26)&&g>=5&&hits>=3;}
 static int signaturePower(int f,int g,int u,int hits){
  return weapon(f)&&awakened(f,g,u)&&hits>=3&&hits%3==0?Math.min(18,8+g-9+(u-10)/2):0;
 }
 static String awakeningName(int f){return switch(f){case 7->"Tinh Vũ";case 26->"Long Viêm";case 12->"Hộ Giới";default->family(f).passive()+" Thức tỉnh";};}
 static boolean suited(int f,boolean ranged,boolean magic){
  if(!weapon(f))return false;
  return switch(f){case 7,18,34,35,36,37,42->ranged&&!magic;case 8,9,19,40,41->magic&&!ranged;default->!ranged&&!magic;};
 }
 static Proc evaluate(int f,int g,AttackContext c){
  if(!valid(f,g)||!suited(f,c.ranged(),c.magic()))return new Proc(0,0,0,0);
  int bonus=0,pierce=0,slow=0,leech=0;
  for(var p:passives(f,g)){
   int n=p.power();
   switch(p.trigger()){
    case THIRD->{if(c.hits()>0&&c.hits()%3==0)bonus+=n;}
    case CHAIN->{if(c.hits()>=2)bonus+=Math.min(n,c.hits()*3);}
    case PIERCE->pierce+=n;
    case SLOW->{if(c.hits()>0&&c.hits()%3==0){slow=Math.max(slow,24+g*3);bonus+=n;}}
    case LONG_MELEE->{if(c.distanceSquared()>=9)bonus+=n;}
    case DRAIN->leech+=Math.min(8,2+n/3);
    case RANGED->{if(c.distanceSquared()>=64)bonus+=n;}
    case FROST->{if(c.slowed())bonus+=n;if(c.hits()>0&&c.hits()%3==0)slow=Math.max(slow,24+g*3);}
    case OPEN->{if(c.hits()==1)bonus+=n;}
    case SECOND->{if(c.hits()>0&&c.hits()%2==0)bonus+=n;}
    case EXECUTE->{if(c.targetHealth()<.35)bonus+=n;}
    case LOW_HP->{if(c.playerHealth()<.5)bonus+=n;}
   }
  }
  return new Proc(Math.min(30,bonus),Math.min(24,pierce),Math.min(60,slow),Math.min(8,leech));
 }
 static String describe(Passive p,int g){
  int n=p.power();return p.name()+" • "+switch(p.trigger()){
   case THIRD->"Mỗi đòn thứ 3 vào cùng mục tiêu: +"+n+"% sát thương.";
   case CHAIN->"Liên kích cùng mục tiêu: +tối đa "+n+"% sát thương.";
   case PIERCE->"Đòn thường: +"+Math.min(24,n)+"% xuyên giáp (có trần).";
   case SLOW->"Mỗi đòn thứ 3: +"+n+"% sát thương, làm chậm quái thường "+(24+g*3)/20f+"s.";
   case LONG_MELEE->"Đánh từ 3 ô: +"+n+"% sát thương.";
   case DRAIN->"Hút máu thêm "+Math.min(8,2+n/3)+"% (hồi 3s, có trần).";
   case RANGED->"Đòn tầm xa trúng từ 8 ô: +"+n+"% sát thương.";
   case FROST->"Địch bị chậm: +"+n+"% sát thương; mỗi đòn thứ 3 làm chậm quái thường.";
   case OPEN->"Đòn mở vào mục tiêu mới: +"+n+"% sát thương.";
   case SECOND->"Mỗi đòn thứ 2 vào cùng mục tiêu: +"+n+"% sát thương.";
   case EXECUTE->"Mục tiêu dưới 35% HP: +"+n+"% sát thương.";
   case LOW_HP->"Khi bản thân dưới 50% HP: +"+n+"% sát thương.";
  };
 }
 // Additional deterministic role stat, separate from persisted randomized affixes.
 static Line weaponSignature(int f,int g){
  if(!valid(f,g)||!weapon(f))return null;
  Stat stat=switch(f){
   case 1,10,27,37->CR;case 2,30,32,33->HA;case 3,5,28,29,39,42->PI;
   case 4,11,26->ST;case 6,9->LE;case 7,38->CP;case 8,41->RE;
   case 18,34,35->MV;case 19->MP;case 31->CP;case 36->PI;case 40->SP;default->AT;
  };
  int value=2+g/2;if(stat==MP)value*=2;if(stat==LE||stat==RE)value=Math.max(1,value/2);
  return new Line(stat,value);
 }
 record NormalLaunch(int range,int ticks,float base,float growth,int targets,boolean magic,String name){}
 static NormalLaunch normalLaunch(int f){
  return switch(f){
   case 8->new NormalLaunch(12,14,4f,1.05f,1,true,"Hàn châu");
   case 9->new NormalLaunch(11,13,3.8f,1.05f,1,true,"Huyết châu");
   case 19->new NormalLaunch(14,15,4.0f,1.0f,1,true,"Tinh châu");
   case 34->new NormalLaunch(12,12,4.8f,1.05f,2,false,"Luân đao hồi toàn");
   case 40->new NormalLaunch(12,18,5.2f,1.20f,2,true,"Hỏa cầu");
   case 41->new NormalLaunch(15,12,4.0f,1.0f,2,true,"Lôi châu");
   default->null;
  };
 }
 static boolean hasNormalLaunch(int f){return normalLaunch(f)!=null;}
 static int normalRange(int f,int g){var a=normalLaunch(f);return a==null||!valid(f,g)?0:a.range()+Math.max(0,g-1)/3;}
 static float normalPower(int f,int g,int upgrade){var a=normalLaunch(f);return a==null||!valid(f,g)?0:(a.base()+a.growth()*(g-1))*(1+Math.max(0,Math.min(20,upgrade))/100f);}
 // Mechanical distinctions, not cosmetic palette changes. Ratios sum to one
 // for multi-target casts; controls are bounded and excluded on scripted bosses.
 static float castWeight(int f,int count,int index){
  if(count<=1)return 1;
  if(count==2)return switch(f){case 1,8,31->.5f;case 35->index==0?.68f:.32f;case 36->index==0?.55f:.45f;case 5,42->index==0?.82f:.18f;case 29,33,41->index==0?.65f:.35f;case 34->index==0?.58f:.42f;case 38->index==0?.78f:.22f;case 40->index==0?.84f:.16f;default->index==0?.70f:.30f;};
  return switch(f){case 1,8,31->index==2?.34f:.33f;case 4->index==0?.46f:.27f;case 6,27->index==0?.40f:.30f;case 36->index==0?.44f:.28f;case 5->index==0?.75f:index==1?.17f:.08f;case 29->index==0?.52f:index==1?.30f:.18f;case 34->index==0?.48f:index==1?.32f:.20f;case 38->index==0?.68f:index==1?.22f:.10f;case 40->index==0?.74f:index==1?.18f:.08f;default->index==0?.60f:index==1?.25f:.15f;};
 }
 static int castPierce(int f,int g){return switch(f){case 5->Math.min(40,12+g*2);case 29->Math.min(28,8+g);case 41->Math.min(18,6+g);case 3,28,42->Math.min(45,10+g*2);case 11,18,39->Math.min(32,8+g*2);default->0;};}
 static int castSlow(int f,int g){return switch(f){case 8->38+g*3;case 33->32+g*2;case 36->12+g;case 4->24+g*2;case 35->40+g*2;case 41->18+g*2;default->0;};}
 static int castSlow(int f,int g,int index){int base=castSlow(f,g);return f==41&&index>0?Math.max(1,base/2):base;}
 static int castBurn(int f,boolean charged,int index){return f==40&&index>0?2:castBurn(f,charged);}
 static int castBurn(int f,boolean charged){return f==40?4:f==26&&charged?2:0;}
 static float castExecute(int f,double health){return (f==37||f==38||f==42)&&health<.35?(f==42?1.22f:f==37?1.20f:1.16f):1f;}
 static float castSelf(int f,double health){return f==9&&health<.5?1.10f:1f;}
 static float castLeech(int f,int g){return f==9?.05f+g*.004f:f==6?.03f+g*.003f:f==30?.025f+g*.002f:0;}
 static int castWeakness(int f,int g){return f==33?2+(g>=9?1:0):f==19?2:0;}
 static double castPush(int f,int index){return f==26?.35:f==4?.29:(f==11||f==29)&&index>0?.22:0;}
 static int chainTicks(int f){return f==2?13:f==30?15:11;}
 static float chainWeight(int f,int hits,int index){if(hits<=1)return 1;return f==32?(float)(2*(index+1))/(hits*(hits+1)):f==2?(index==hits-1?1.35f:.85f)/(1.35f+.85f*(hits-1)):1f/hits;}
 static double castCluster(int f){return switch(f){case 34->3.5;case 35->2.2;case 36->4;case 40->2.5;default->3;};}
 static double castAimDot(int f){return switch(f){case 1->.05;case 6,27->.15;case 11->.30;case 28,37->.86;case 26->.12;case 38->.30;case 42->.89;case 7->.80;case 9->.65;default->.72;};}
 static double castLineWidth(int f){return switch(f){case 5->.72;case 3,39->.65;case 18->.80;case 29->1.35;case 41->1.62;default->1.15;};}
 static int shieldGuard(int g){return g>=5&&g<=12?3+g-5:0;}
 static int shieldReflect(int g){return g>=9&&g<=12?3+g-9:0;}
 // Non-weapon signatures provide real, bounded equipment stats; these are derived,
 // never appended to stored random lines so old rolls and appraisal stay unchanged.
 static Line supportSignature(int f,int g){
  if(!valid(f,g)||g<5)return null;
  Stat stat=switch(f){case 13->RE;case 14->GU;case 15->ST;case 16->MV;case 17,21->RE;
   case 20,24,44->HP;case 22->HA;case 23->RS;case 25->MV;case 43->MP;case 45->ST;case 46->HE;default->null;};
  if(stat==null)return null;
  int amount=2+(g-5)/2;if(stat==HP)amount*=3;
  return new Line(stat,amount);
 }

 // Pure geometric signature, family-specific and rarity-accented. Points are
 // bounded offsets; callers choose the holding/impact anchor and shared budget.
 static int heldPoints(int g){return g<5||g>12?0:4+(g-5)/2;}
 static int impactPoints(int g,boolean proc){return g<5||g>12?0:(proc?10:6)+(g-5);}
 static Fx signaturePoint(int f,int g,int i,int n,double phase){
  if(!valid(f,g)||n<2||i<0||i>=n||!Double.isFinite(phase))return new Fx(0,0,0,0);
  double t=i/(double)(n-1),a=2*Math.PI*t+phase+f*.19,r=.24+.018*(g-5),x,y,z;
  switch(f){
   case 1,2,3,10,26,27,30,31,32,33,38,39->{x=r*Math.cos(a);y=r*.35*Math.sin(a)+(t-.5)*.55;z=r*.45*Math.sin(a*2);}
   case 4,11,28->{x=r*Math.cos(a);y=r*.28*(i%2==0?1:-1);z=r*Math.sin(a);}
   case 5,29->{x=r*.36*Math.cos(a);y=(t-.5)*.66;z=r*.36*Math.sin(a);}
   case 6,34->{x=r*Math.cos(a*.65);y=r*.8*Math.sin(a*.65);z=r*.35*Math.sin(a*2);}
   case 7,18,35,36,37,42->{double star=1+.23*Math.cos(a*(f==7?5:3));x=r*star*Math.cos(a);y=r*star*Math.sin(a);z=.08*Math.sin(a*2);}
   case 8,9,19,40,41->{x=r*.69*Math.cos(a*1.7);y=(t-.5)*.65;z=r*.69*Math.sin(a*1.7);}
   case 12->{x=r*Math.cos(a);y=r*Math.sin(a);z=.04*Math.cos(a*4);}
   default->{x=r*Math.cos(a);y=r*.55*Math.sin(a*2);z=r*Math.sin(a);}
  }
  // Distinct family accent in the same rarity palette; high tiers add patterned spokes.
  double k=1+.04*Math.sin(a*(2+f%5))+.06*Math.cos(a*Math.max(2,g-3));
  int color=g==12?nameColor(12,i+f):i%3==0?palette(g).glow():signatureColor(f,g);
  return new Fx(x*k,y*k,z*k,color);
 }
 static int signatureColor(int f,int g){
  int base=switch(f){case 1->0xffd176;case 2,31->0xa89bff;case 3->0xb0ffff;case 4,11,28->0xff8148;
   case 5,29->0x40d8c7;case 6->0xd06bff;case 7,8,33->0x65ceff;case 9,32->0xff516b;case 12->0x73ddff;
   case 18,34->0xffea79;case 35->0x9cfaff;case 36,41->0xb89aff;case 37,42->0x8842c4;case 38->0xff9352;case 39->0x79e8ff;case 40->0xff572d;case 43->0x71c8ff;case 44->0x6dffcf;case 45->0xeba84b;case 46->0xeee7ff;case 26->0xff6a2b;case 27->0xf4fafa;case 30->0xffa6d9;default->palette(g).name();};
  int tier=palette(g).glow();
  return (((base>>16&255)*2+(tier>>16&255))/3<<16)|(((base>>8&255)*2+(tier>>8&255))/3<<8)|((base&255)*2+(tier&255))/3;
 }
}
