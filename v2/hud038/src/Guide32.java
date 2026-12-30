package vn.isekai;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
class Guide32 extends net.minecraft.client.gui.screens.Screen{
 record Row(String name,String source,ItemStack icon,int tab,String match){}
 PactAtlas parent;List<Row> entries=new ArrayList<>(),shown=new ArrayList<>();int mode,page;String query="";
 Guide32(PactAtlas a){super(net.minecraft.network.chat.Component.m_237113_("Bách khoa"));parent=a;load(10);}
 void add(String name,String source,ItemStack icon,int tab){entries.add(new Row(name,source,icon,tab,PactIndex.fold(name+" "+source)));}
 static final TowerProfiles.Profile[] TOWER_MOBS=TowerProfiles.roster();
 static final int[] MODES={0,1,2,5,6,3,9,7};
 static final String[] LABELS={"Cơ chế","Trang bị","Quái","Boss","Nghề","Kỹ năng","Chiêu G","Tháp"};
 static final String[] CATEGORY_INFO={"Hướng dẫn và chức năng","46 họ trang bị • vật phẩm","Quái tháp • sinh vật","Dự báo và mốc Boss","32 nghề","160 kỹ năng • 10 bậc","17 kỹ năng trang bị","Tiến độ và thử thách"};
 static final int[] CATEGORY_ICON={17,16,11,5,8,1,36,20};
 static final int[] CATEGORY_COLOR={0xff5edeca,0xffffc77d,0xff87d8a7,0xfff48691,0xff80d9f4,0xffad98fe,0xfff7ce8c,0xff7bbcff};
 static final int CW=540,CH=300,CATEGORY_Y=35,LIST_Y=64,ROW_H=33,DETAIL_X=171,DETAIL_W=358;
 int previous,oldPage;String oldText,heading;List<Row> oldRows;
 Row previewRow;
 record State(int mode,int page,String query,String heading,List<Row> rows,Row preview){}
 final Deque<State> history=new ArrayDeque<>();
 void load(int m){entries=new ArrayList<>();mode=m;query="";previewRow=null;entries.clear();
 if(m==10)for(int i=0;i<MODES.length;i++)entries.add(new Row(LABELS[i],"category:"+i,null,-1,PactIndex.fold(LABELS[i]+" "+CATEGORY_INFO[i])));
 if(m==0){for(int i=1;i<PactIndex.tabs.length;i++)if(i!=15)add(PactIndex.tabs[i],"Mở trang ›",null,i);var seen=new HashSet<String>();for(var e:PactIndex.all)if(e.tab()>0&&e.tab()!=15&&seen.add(e.label()))add(e.label(),PactIndex.tabs[e.tab()],null,e.tab());}
 if(m==5){var tower=PactTowerView.profile(PactWire.profile);
  if(tower!=null)add(tower.boss(),"boss:current",null,-1);
  else add("Boss tiếp theo • Đang chờ dữ liệu","boss:current",null,-1);
  var seen=new HashSet<String>();for(int floor=5;floor<=2500;floor+=5){
   String name=PactTowerVariety.forecast(java.math.BigInteger.valueOf(floor));
   if(!name.isBlank()&&seen.add(name))add(name,"boss:"+floor,null,-1);
  }}
 if(m==6)for(int k=0;k<32;k++){var kit=kit(k);add(kit.name(),"job:"+k,null,-1);}
 if(m==7){var tower=PactTowerView.profile(PactWire.profile);
  if(tower==null)add("Đang lấy dự báo tầng…","tower:current",null,-1);else add(PactTowerView.summary(tower),"tower:current",null,-1);
  add("Vào tháp • Solo / Tổ đội","Trang Tháp Vọng Tinh ›",null,20);}
 if(m==1){for(int family=1;family<=PactGearCatalog.FAMILIES;family++){
 var f=PactGearCatalog.family(family);entries.add(new Row(f.name(),"gear:"+family,gearPreview(family),-1,PactIndex.fold(f.name()+" "+f.passive()+" "+f.detail())));
 }for(var item:ForgeRegistries.ITEMS){if(item==net.minecraft.world.item.Items.f_41852_)continue;var stack=new ItemStack(item);add(stack.m_41786_().getString(),""+ForgeRegistries.ITEMS.getKey(item),stack,-1);}}
 if(m==2){var roster=TOWER_MOBS;for(int i=0;i<roster.length;i++){
  var profile=roster[i];
  // Same model mask index as the actual TowerProfiles.model mapping.
  var icon=new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","knowledge_book")));
  icon.m_41784_().m_128405_("CustomModelData",731000+i);
  entries.add(new Row(profile.name(),"towerMob:"+i,icon,-1,PactIndex.fold(profile.name()+" "+profile.move().cue)));
 }for(var type:ForgeRegistries.ENTITY_TYPES){if(type.m_20674_()==net.minecraft.world.entity.MobCategory.MISC)continue;add(type.m_20676_().getString(),""+ForgeRegistries.ENTITY_TYPES.getKey(type),null,-1);}}
 if(m==3)for(int k=0;k<32;k++)for(int slot=0;slot<5;slot++){
 var skill=PactCareerFxPlan.skill(k,slot);String key="skill:"+k+":"+slot;
 entries.add(new Row(skill.name(),key,null,-1,PactIndex.fold(skill.name()+" "+kit(k).name()+" "+skill.effect().label)));
 }
 if(m==9)for(int family=1;family<=PactGearCatalog.FAMILIES;family++){
  var active=PactGearCatalog.active(family,5);if(active==null)continue;
  String name=active.name();
  entries.add(new Row(name,"gear-skill:"+family,null,-1,PactIndex.fold(name+" "+PactGearCatalog.family(family).name()+" "+active.desc())));
 }
 if(m>0&&m!=10)entries.sort(Comparator.comparing(Row::match));filter();}
 // Read-only preview stack: never deposited, bought or sent to the server.
 // Tower identities use the exact native item and real model grade V. Generic
 // families without a named Tower piece use a clearly labeled representative.
 static ItemStack registryStack(String id){
  var key=net.minecraft.resources.ResourceLocation.m_135820_(id);
  if(key==null||!ForgeRegistries.ITEMS.containsKey(key))return null;
  var item=ForgeRegistries.ITEMS.getValue(key);return item==null?null:new ItemStack(item);
 }
 static int towerPiece(int id){
  if(id>=1&&id<=9)return id;
  if(id==12)return 14;if(id>=21&&id<=24)return id-11;if(id==25)return 15;
  return id>=26&&id<=42?id-10:0;
 }
 static ItemStack gearPreview(int id){
  int piece=towerPiece(id);
  if(piece>0&&TowerKit.valid(piece,5)){
   var stack=registryStack(TowerKit.key(piece,5).toString());
   if(stack!=null&&!stack.m_41619_()){
    var tag=stack.m_41784_();tag.m_128405_("vtGear",piece);tag.m_128405_("vtGrade",5);
    if(PactGearIdentity.tower(stack)==5&&PactGearAffixes.family(stack)==id)return stack;
   }
  }
  String name=switch(id){
   case 10->"minecraft:diamond_sword";case 11->"minecraft:diamond_axe";
   case 13,43->"minecraft:diamond_helmet";case 14,44->"minecraft:diamond_chestplate";
   case 15,45->"minecraft:diamond_leggings";case 16,46->"minecraft:diamond_boots";
   case 17->"irons_spellbooks:mana_ring";case 18->"minecraft:bow";
   case 19->"irons_spellbooks:ice_staff";case 20->"minecraft:diamond_pickaxe";default->null;
  };
  return name==null?null:registryStack(name);
 }
 static PactJobSkills.Kit kit(int k){return k<6?PactJobSkills.kit(k+1,-1):k<24?PactJobSkills.kit((k-6)/3+1,k-6):PactJobSkills.journey(k-23);}
 void details(Row row){
  history.push(new State(mode,page,query,heading,entries,previewRow));entries=new ArrayList<>();heading=row.name();previewRow=row;query="";mode=8;
  if(row.source.startsWith("skill:")){
   var ids=row.source.split(":");int k=Integer.parseInt(ids[1]),slot=Integer.parseInt(ids[2]);var skill=PactCareerFxPlan.skill(k,slot);
   add(kit(k).name()+" • "+skill.name(),skill.effect().label,null,-1);
   for(int r=1;r<=skill.maxRank();r++){var v=skill.stats(r);add("Bậc "+r+" • Lv "+skill.level(r-1)+" • "+skill.cost(r-1)+" SP",v.mana()+" MP · "+v.cooldown()+"s · "+v.power()+" lực · "+v.seconds()+"s",null,-1);}
  }else if(row.source.startsWith("job:")){
   int k=Integer.parseInt(row.source.substring(4));
   for(int slot=0;slot<5;slot++){var skill=PactCareerFxPlan.skill(k,slot);String key="skill:"+k+":"+slot;entries.add(new Row(skill.name(),key,null,-1,PactIndex.fold(skill.name()+" "+skill.effect().label)));}
  }else if(row.source.startsWith("towerMob:")){
   int i=Integer.parseInt(row.source.substring(9));var profile=TOWER_MOBS[i];
   add(row.name(),"Quái thường • Mặt nạ thật trong game",row.icon(),-1);
   add("Cách tránh chiêu",profile.move().cue,null,-1);
   add("Hiệu ứng đòn trúng",switch(profile.hit()){case SLOW->"Chậm 2s";case WEAK->"Suy yếu 2s";case STRIKE->"2 sát thương phép";case STAGGER->"Chậm 1s • ngắt chuỗi đòn";case GLOW->"Phát sáng 3s";case BREAK->"Mệt mỏi 2s • ngắt chuỗi đòn";case HASTE->"Tăng tốc cho quái";case FORTIFY->"Tăng chống chịu cho quái";},null,-1);
   add("Mốc xuất hiện sớm nhất","Tầng "+(i<6?35:i<12?70:i<18?110:200)+" · Theo quy luật luân phiên",null,-1);
   add("HP / cấp / công","Thay đổi theo tầng và độ khó; không cố định theo loài.",null,-1);
  }else if(row.source.startsWith("gear-skill:")){
   int id=Integer.parseInt(row.source.substring(11));var f=PactGearCatalog.family(id);var active=PactGearCatalog.active(id,5);
   add(f.name(),"Kỹ năng G • từ bậc V",null,-1);
   if(PactStaffSpell.profile(id)!=null){
    var u=PactStaffSpell.ultimate(id);add(u.name(),"Giữ G chọn vùng • thả để tụ "+u.cast()/20f+"s",null,-1);
    add("Không tốn Mana/MP","Hồi "+u.cooldown()+"s • hồi riêng món",null,-1);
    add("Tầm và sát thương",u.effect()+" • bán kính "+u.radius()+" ô",null,-1);
   }else if(active!=null){
    add(active.name(),active.desc(),null,-1);
    for(int grade=5;grade<=12;grade++)add(PactGearCatalog.rarity(grade),PactGearCatalog.cd(id,grade)+"s · "+PactGearCatalog.range(id,grade)+" ô · "+PactGearCatalog.power(id,grade,0)+" lực gốc",null,-1);
   }
  }else if(row.source.startsWith("gear:")){
   int id=Integer.parseInt(row.source.substring(5));var f=PactGearCatalog.family(id);
   add(f.name(),"Chỉ số gốc: "+f.base().vn,null,-1);
   add("Bị động • "+f.passive(),f.detail(),null,-1);
   if(PactStaffSpell.profile(id)!=null){
    var a=PactStaffSpell.primary(id);var b=PactStaffSpell.profile(id);var u=PactStaffSpell.ultimate(id);
    add(a.name()+" · LMB",a.mana()+" Mana · "+a.ticks()/20f+"s",null,-1);
    add(b.name()+" · RMB",b.mana()+" Mana · tụ "+PactStaffSpell.secondaryCast(id)/20f+"s · hồi "+b.ticks()/20f+"s",null,-1);
    add(u.name()+" · G","Từ bậc V • miễn Mana/MP · tụ "+u.cast()/20f+"s · hồi "+u.cooldown()+"s",null,-1);
   }else if(f.active()!=null)add("G • "+f.active().name(),f.active().desc(),null,-1);
   for(int grade=1;grade<=12;grade++)add(PactGearCatalog.rarity(grade)+" • "+PactGearCatalog.count(grade)+" dòng","Chỉ số ngẫu nhiên theo bậc",null,-1);
  }else if(row.source.startsWith("boss:")&&!row.source.equals("boss:current")){
   String floor=row.source.substring(5);var depth=new java.math.BigInteger(floor);
   add("Tầng đã ghi nhận • T"+floor,row.name(),null,-1);
   String mutant=PactMutants.bossSpecies(depth);
   var profile=mutant==null?TowerProfiles.pick(depth,1,true,false,0):TowerProfiles.nativeBoss(mutant);
   if(profile!=null){add("Cách né dấu hiệu",profile.move().cue,null,-1);add("Kiểu tấn công",profile.move().name(),null,-1);}
   add("HP / cấp / sát thương","Theo tầng, quy mô tổ đội và chế độ đang chạy.",null,-1);
   add("Thông tin chiến đấu","Mở Tháp Vọng Tinh để xem dự báo, đợt và thưởng thực tế.",null,-1);
  }else{
   var v=PactTowerView.profile(PactWire.profile);
   for(String line:PactTowerMenu.wrap(PactTowerView.detail(v),320,Royal.mc().f_91062_::m_92895_))add(line,"",null,-1);
  }filter();
 }
 void filter(){page=0;String k=PactIndex.fold(query);shown=entries.stream().filter(v->v.match.contains(k)).toList();}
 public boolean m_7043_(){return false;}
 public void m_7379_(){if(mode==8&&!history.isEmpty()){var s=history.pop();mode=s.mode();entries=s.rows();query=s.query();heading=s.heading();previewRow=s.preview();filter();page=s.page();return;}if(mode==4){mode=previous;entries=oldRows;query=oldText;previewRow=null;filter();page=oldPage;return;}Royal.mc().m_91152_(parent);}
 public boolean m_5534_(char c,int mods){if(c>=32&&c!=127&&query.length()<40){query+=c;filter();}return true;}
 public boolean m_7933_(int k,int scan,int mods){if(k==256&&!query.isEmpty()){query="";filter();return true;}if(k==259&&!query.isEmpty()){query=query.substring(0,query.length()-1);filter();return true;}return super.m_7933_(k,scan,mods);}
 boolean detailMode(){return mode==8||mode==4;}
 int count(){return mode==10?8:detailMode()?6:12;}
 int last(){return Math.max(0,(shown.size()-1)/count());}
 public boolean m_6050_(double x,double y,double d){page=Math.min(last(),Math.max(0,page+(d>0?-1:1)));return true;}
 int gap(){return 0;}
 float scale(){var f=MenuFrame.bounds(f_96543_,f_96544_);return Math.min(f.w()/(float)CW,f.h()/(float)CH);}
 double localX(double x){return (x-f_96543_*.5)/scale()+CW/2.;}
 double localY(double y){return (y-f_96544_*.5)/scale()+CH/2.;}
 static int rowHit(int mode,double a,double b){
  if(b<CATEGORY_Y||a<10||a>=530)return -1;
  if(b<CATEGORY_Y+23){int slot=(int)((a-10)/65);return a<10+slot*65+63?20+slot:-1;}
  if(b>=272&&b<292)return a<142?30:a>398?31:32;
  if(mode==10){
   if(b<LIST_Y||b>=LIST_Y+202)return -1;
   int col=(int)((a-10)/130),row=(int)((b-LIST_Y)/101);
   return a<10+col*130+126&&b<LIST_Y+row*101+94?row*4+col:-1;
  }
  if(b<LIST_Y||b>=LIST_Y+6*ROW_H)return -1;
  int row=(int)((b-LIST_Y)/ROW_H);
  if(b>=LIST_Y+row*ROW_H+30)return -1;
  if(mode==8||mode==4)return a>=DETAIL_X&&a<DETAIL_X+DETAIL_W?row:-1;
  int col=(int)((a-10)/260);
  return a<10+col*260+256?row*2+col:-1;
 }
 int hit(double x,double y){double a=localX(x),b=localY(y);
  if(a>=498&&a<530&&b>=6&&b<27)return 32;
  if(a>=5&&a<36&&b>=6&&b<27)return 33;
  return rowHit(mode,a,b);
 }
 public boolean m_6375_(double x,double y,int btn){int k=hit(x,y);if(btn==1||k==32)m_7379_();
  else if(btn!=0)return true;
  else if(k==33){history.clear();load(10);}
  else if(k>=20&&k<20+MODES.length){history.clear();load(MODES[k-20]);}
  else if(k==30||k==31)m_6050_(x,y,k==30?1:-1);
  else if(k>=0&&k<count()&&k+page*count()<shown.size()){
   var r=shown.get(k+page*count());
   if(mode==10){history.clear();load(MODES[Integer.parseInt(r.source.substring(9))]);return true;}
   if(mode==2&&r.source.startsWith("towerMob:")||mode==1&&r.source.startsWith("gear:")){details(r);return true;}
   if(mode==1||mode==2){previewRow=r;DropIndex.open(this,r);return true;}
   if(((mode==3||mode==5||mode==6||mode==7||mode==9)||mode==8&&r.source.startsWith("skill:"))&&r.tab<0){details(r);return true;}
   if(r.tab>0){m_7379_();parent.navigate(r.tab);}
  }return true;
 }
 static void card(Royal u,int x,int y,int w,int h,int color,boolean hot){
  u.box(x,y,w,h,color);u.box(x,y,w,1,hot?0xffffd387:0xff31536d);
  u.box(x,y,2,h,hot?0xff79e2da:0xff45647d);u.box(x,y+h-1,w,1,0xff142638);
 }
 static void centered(Royal u,String text,int cx,int y,int max,int color){
  int w=Math.min(max,u.font.m_92895_(text));u.t(text,cx-w/2,y,color,max);
 }
 static void emblem(Royal u,int symbol,int cx,int cy,float size,int color){
  u.push(cx-size*4.5f,cy-size*4.5f,size);
  Trim33.icon(u,symbol,0,0,color);u.pop();
 }
 static void icon(Royal u,Row r,int cx,int cy,float size,int color){
  if(r.icon()!=null&&!r.icon().m_41619_()){
   u.push(cx-size*8,cy-size*8,size);
   u.g.m_280480_(r.icon(),0,0);u.pop();return;
  }
  String s=r.source();
  if(s.startsWith("skill:")||s.startsWith("gear-skill:")){
   u.push(cx-size*6,cy-size*6,size);
   if(s.startsWith("skill:")){var ids=s.split(":");SkillGlyph.draw(u,Integer.parseInt(ids[1]),Integer.parseInt(ids[2]),0,0,color);}
   else SkillGlyph.weapon(u,Integer.parseInt(s.substring(11)),0,0,color);
   u.pop();return;
  }
  int symbol=s.startsWith("boss:")?5:s.startsWith("job:")?8:s.startsWith("gear:")?16:s.startsWith("tower:")?20:r.tab()>=0?r.tab():11;
  emblem(u,symbol,cx,cy,size,color);
 }
 static String caption(Row r){
  String s=r.source();
  if(s.startsWith("skill:")){var ids=s.split(":");return kit(Integer.parseInt(ids[1])).name()+" • "+PactCareerFxPlan.skill(Integer.parseInt(ids[1]),Integer.parseInt(ids[2])).effect().label;}
  if(s.startsWith("job:"))return "5 kỹ năng • 10 bậc";
  if(s.startsWith("boss:"))return s.equals("boss:current")?"Boss tiếp theo":"Tầng "+s.substring(5);
  if(s.startsWith("towerMob:"))return "Né: "+TOWER_MOBS[Integer.parseInt(s.substring(9))].move().cue;
  if(s.startsWith("gear-skill:"))return PactGearCatalog.family(Integer.parseInt(s.substring(11))).name();
  if(s.startsWith("gear:"))return PactGearCatalog.family(Integer.parseInt(s.substring(5))).passive();
  if(s.startsWith("tower:"))return "Tiến độ • Mục tiêu • Thưởng";
  return s;
 }
 static int accent(Row r){
  String s=r.source();
  if(s.startsWith("towerMob:"))return 0xff000000|TOWER_MOBS[Integer.parseInt(s.substring(9))].color();
  if(s.startsWith("boss:"))return CATEGORY_COLOR[3];
  if(s.startsWith("gear:"))return CATEGORY_COLOR[1];
  if(s.startsWith("gear-skill:"))return CATEGORY_COLOR[6];
  if(s.startsWith("skill:"))return CATEGORY_COLOR[5];
  return 0xff79e2da;
 }
 void paintLanding(Royal u,int hover){
  for(int j=0;j<Math.min(8,shown.size());j++){
   int i=Integer.parseInt(shown.get(j).source().substring(9)),x=10+130*(j%4),y=LIST_Y+101*(j/4),c=CATEGORY_COLOR[i];
   boolean hot=hover==j;card(u,x,y,126,94,hot?0xff284764:0xff142941,hot);
   u.box(x+2,y+1,122,2,c);card(u,x+39,y+9,48,47,0xff0b192e,hot);
   emblem(u,CATEGORY_ICON[i],x+63,y+32,3.7f,c);
   centered(u,LABELS[i],x+63,y+62,118,hot?u.A:u.W);
   centered(u,CATEGORY_INFO[i],x+63,y+75,116, hot?u.W:u.D);
   u.box(x+4,y+88,118,1,c);
  }
 }
 void paintPreview(Royal u){
  Row r=previewRow;
  int c=r==null?0xff79e2da:accent(r);
  card(u,10,LIST_Y,151,195,0xff10233c,false);u.box(12,LIST_Y+1,147,2,c);
  centered(u,mode==4?"NGUỒN & VẬT PHẨM":"HỒ SƠ",85,LIST_Y+7,145,c);
  card(u,18,LIST_Y+21,135,88,0xff0a182b,false);
  // Decorative rings frame the real item/model or clearly symbolic icon.
  u.box(29,LIST_Y+30,113,1,0xff304d68);u.box(29,LIST_Y+101,113,1,0xff304d68);
  if(r!=null)icon(u,r,85,LIST_Y+65,r.icon()!=null?4f:4.5f,c);
  if(r==null)return;
  int yy=LIST_Y+115;
  for(String line:PactTowerMenu.wrap(r.name(),137,u.font::m_92895_)){
   if(yy>LIST_Y+147)break;centered(u,line,85,yy,137,u.W);yy+=11;
  }
  String kind=r.source().startsWith("towerMob:")?"Mặt nạ thực tế":r.source().startsWith("gear:")?
   r.icon()!=null&&PactGearIdentity.tower(r.icon())==5?"Mẫu thực • Bậc V":"Phôi đại diện":
   r.source().startsWith("skill:")||r.source().startsWith("gear-skill:")?"Biểu tượng kỹ năng":
   r.source().startsWith("boss:")?"Biểu trưng Boss • không phải model":r.icon()!=null?"Vật phẩm thực tế":"Biểu trưng danh mục";
  for(String line:PactTowerMenu.wrap(kind,135,u.font::m_92895_)){
   if(yy>LIST_Y+177)break;centered(u,line,85,yy,135,c);yy+=11;
  }
  centered(u,"Dữ liệu từ trò chơi",85,LIST_Y+183,139,u.D);
 }
 void paintRows(Royal u,int hover){
  boolean detail=detailMode();if(detail)paintPreview(u);
  for(int j=0;j<count()&&page*count()+j<shown.size();j++){
   var r=shown.get(page*count()+j);
   int x=detail?DETAIL_X:10+260*(j%2),y=LIST_Y+(detail?j:j/2)*ROW_H,w=detail?DETAIL_W:256,c=detail&&previewRow!=null?accent(previewRow):accent(r);
   boolean hot=j==hover;card(u,x,y,w,30,hot?0xff284764:0xff152943,hot);
   if(!detail){
    card(u,x+5,y+3,29,24,0xff0b192e,hot);icon(u,r,x+19,y+15,r.icon()!=null?1f:1.2f,c);
    u.t(r.name(),x+41,y+4,hot?u.A:u.W,w-53);u.t(caption(r),x+41,y+17,r.tab()>0?u.M:u.D,w-53);
   }else{
    // Detail text keeps the model visible while showing real data, not a repeated generic glyph.
    u.box(x+3,y+3,2,23,c);int inset=9;
    if(r.icon()!=null&&!r.icon().m_41619_()||r.source().startsWith("skill:")||r.source().startsWith("gear-skill:")){
     icon(u,r,x+15,y+15,1,c);inset=26;
    }
    int max=w-inset-8;
    u.t(r.name(),x+inset,y+3,hot?u.A:c,max);
    var lines=PactTowerMenu.wrap(caption(r),max,u.font::m_92895_);int n=0;
    for(String line:lines){if(n>=2)break;u.t(line,x+inset,y+13+8*n,u.W,max);n++;}
   }
   if(!detail||r.source().startsWith("skill:"))u.t("›",x+w-9,y+10,c,7);
  }
 }
 public void m_88315_(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
  var u=new Royal(g);int hover=hit(mx,my);u.box(0,0,u.w,u.h,0x95050b14);
  float z=scale();u.push((u.w-CW*z)/2,(u.h-CH*z)/2,z);
  u.card(0,0,CW,CH,0xff0b192e);Trim33.rim(g,0,0,CW,CH,Trim33.edge);
  card(u,6,5,29,23,0xff162d46,hover==33);emblem(u,17,20,17,1.6f,u.M);
  u.t("ISEKAI  •  BÁCH KHOA",41,9,u.A,151);
  if(detailMode())u.t(mode==4?(previous==1?"Nguồn rơi":"Có thể rơi"):"Chi tiết",41,19,u.M,148);else u.t("SỔ DỊ GIỚI",41,19,u.D,148);
  card(u,202,6,226,22,0xff132840,false);Trim33.icon(u,9,208,13,u.M);
  String prompt=mode==10?"Tìm danh mục":detailMode()?"Tìm trong hồ sơ":"Tìm kiếm • Gõ tên";
  u.t(query.isBlank()?prompt:query+"_",222,13,query.isBlank()?u.D:u.W,199);
  u.t(shown.size()+" mục",435,12,u.M,58);card(u,498,6,32,22,0xff162d46,hover==32);centered(u,"‹",514,12,14,u.A);
  u.box(8,31,524,1,0xff405a73);
  int current=mode==8&&!history.isEmpty()?history.peekLast().mode():mode==4?previous:mode;
  for(int j=0;j<MODES.length;j++){
   int x=10+65*j;boolean active=MODES[j]==current,hot=hover==20+j;int c=CATEGORY_COLOR[j];
   card(u,x,CATEGORY_Y,63,23,active?0xff274866:hot?0xff284764:0xff152943,hot||active);
   Trim33.icon(u,CATEGORY_ICON[j],x+3,CATEGORY_Y+7,c);
   u.t(LABELS[j],x+15,CATEGORY_Y+8,active?u.A:u.W,45);
  }
  if(mode==10)paintLanding(u,hover);else paintRows(u,hover);
  if(shown.isEmpty())centered(u,"Không tìm thấy kết quả",CW/2,150,400,u.D);
  card(u,10,272,520,20,0xff213e5b,false);u.t("‹ Trước",16,278,page>0?u.A:u.D,102);
  centered(u,"Quay lại  •  "+(page+1)+" / "+(last()+1),270,278,230,u.W);u.t("Tiếp ›",481,278,page<last()?u.A:u.D,43);
  u.pop();
 }
}
