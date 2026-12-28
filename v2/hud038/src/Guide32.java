package vn.isekai;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
class Guide32 extends net.minecraft.client.gui.screens.Screen{
 record Row(String name,String source,ItemStack icon,int tab,String match){}
 PactAtlas parent;List<Row> entries=new ArrayList<>(),shown=new ArrayList<>();int mode,page;String query="";
 Guide32(PactAtlas a){super(net.minecraft.network.chat.Component.m_237113_("Bách khoa"));parent=a;load(0);}
 void add(String name,String source,ItemStack icon,int tab){entries.add(new Row(name,source,icon,tab,PactIndex.fold(name+" "+source)));}
 static final TowerProfiles.Profile[] TOWER_MOBS=TowerProfiles.roster();
 static final int[] MODES={0,1,2,5,6,3,9,7};
 static final String[] LABELS={"Cơ chế","Trang bị","Quái","Boss","Nghề","Kỹ năng","Chiêu G","Tháp"};
 int previous,oldPage;String oldText,heading;List<Row> oldRows;
 record State(int mode,int page,String query,String heading,List<Row> rows){}
 final Deque<State> history=new ArrayDeque<>();
 void load(int m){entries=new ArrayList<>();mode=m;query="";entries.clear();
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
 var f=PactGearCatalog.family(family);entries.add(new Row(f.name(),"gear:"+family,null,-1,PactIndex.fold(f.name()+" "+f.passive()+" "+f.detail())));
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
  String name=PactStaffSpell.profile(family)!=null?"Thiên Tinh Giáng Thế":active.name();
  entries.add(new Row(name,"gear-skill:"+family,null,-1,PactIndex.fold(name+" "+PactGearCatalog.family(family).name()+" "+active.desc())));
 }
 if(m>0)entries.sort(Comparator.comparing(Row::match));filter();}
 static PactJobSkills.Kit kit(int k){return k<6?PactJobSkills.kit(k+1,-1):k<24?PactJobSkills.kit((k-6)/3+1,k-6):PactJobSkills.journey(k-23);}
 void details(Row row){
  history.push(new State(mode,page,query,heading,entries));entries=new ArrayList<>();heading=row.name();query="";mode=8;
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
    add("Thiên Tinh Giáng Thế","Giữ G chọn vùng • thả để tụ 2s",null,-1);
    add("100 MP","Hồi 50s • hồi riêng món",null,-1);
    add("Tầm và sát thương","Theo chỉ số món và cơ chế lan diện rộng",null,-1);
   }else if(active!=null){
    add(active.name(),active.desc(),null,-1);
    for(int grade=5;grade<=12;grade++)add(PactGearCatalog.rarity(grade),PactGearCatalog.cd(id,grade)+"s · "+PactGearCatalog.range(id,grade)+" ô · "+PactGearCatalog.power(id,grade,0)+" lực gốc",null,-1);
   }
  }else if(row.source.startsWith("gear:")){
   int id=Integer.parseInt(row.source.substring(5));var f=PactGearCatalog.family(id);
   add(f.name(),"Chỉ số gốc: "+f.base().vn,null,-1);
   add("Bị động • "+f.passive(),f.detail(),null,-1);
   if(PactStaffSpell.profile(id)!=null){
    add("Linh Quang · LMB","10 MP · 0,8s",null,-1);
    add("Ma Pháp Bạo Tinh · RMB","25 MP · tụ 3s · hồi 10s",null,-1);
    add("Thiên Tinh Giáng Thế · G","Từ bậc V • 100 MP · tụ 2s · hồi 50s",null,-1);
   }else if(f.active()!=null)add("G • "+f.active().name(),f.active().desc(),null,-1);
   for(int grade=1;grade<=12;grade++)add(PactGearCatalog.rarity(grade)+" • "+PactGearCatalog.count(grade)+" dòng","Chỉ số ngẫu nhiên theo bậc",null,-1);
  }else if(row.source.startsWith("boss:")&&!row.source.equals("boss:current")){
   add("Tầng đã ghi nhận "+row.source.substring(5),row.name(),null,-1);
  }else{
   var v=PactTowerView.profile(PactWire.profile);
   for(String line:PactTowerMenu.wrap(PactTowerView.detail(v),420,Royal.mc().f_91062_::m_92895_))add(line,"",null,-1);
  }filter();
 }
 void filter(){page=0;String k=PactIndex.fold(query);shown=entries.stream().filter(v->v.match.contains(k)).toList();}
 public boolean m_7043_(){return false;}
 public void m_7379_(){if(mode==8&&!history.isEmpty()){var s=history.pop();mode=s.mode();entries=s.rows();query=s.query();heading=s.heading();filter();page=s.page();return;}if(mode==4){mode=previous;entries=oldRows;query=oldText;filter();page=oldPage;return;}Royal.mc().m_91152_(parent);}
 public boolean m_5534_(char c,int mods){if(c>=32&&c!=127&&query.length()<40){query+=c;filter();}return true;}
 public boolean m_7933_(int k,int scan,int mods){if(k==256&&!query.isEmpty()){query="";filter();return true;}if(k==259&&!query.isEmpty()){query=query.substring(0,query.length()-1);filter();return true;}return super.m_7933_(k,scan,mods);}
 int count(){return mode==8?6:12;}
 int last(){return Math.max(0,(shown.size()-1)/count());}
 public boolean m_6050_(double x,double y,double d){page=Math.min(last(),Math.max(0,page+(d>0?-1:1)));return true;}
 int gap(){return 0;}
 float scale(){var f=MenuFrame.bounds(f_96543_,f_96544_);return Math.min(f.w()/480f,f.h()/290f);}
 int hit(double x,double y){int a=(int)((x-f_96543_*.5)/scale()+240),b=(int)((y-(f_96544_+gap())*.5)/scale()+145);
 if(b>=31&&b<51&&a>=10&&a<466)return 20+(a-10)/57;
 if(b>=58&&b<256&&a>=10&&a<470)return mode==8?(b-58)/33:(b-58)/33*2+(a-10)/230;
 if(b>=263&&b<286)return a<140?30:a>380?31:32;return -1;}
 public boolean m_6375_(double x,double y,int btn){int k=hit(x,y);if(btn==1||k==32)m_7379_();else if(k>=20&&k<20+MODES.length){history.clear();load(MODES[k-20]);}else if(k==30||k==31)m_6050_(x,y,k==30?1:-1);else if(k>=0&&k<count()&&k+page*count()<shown.size()){var r=shown.get(k+page*count());if(mode==2&&r.source.startsWith("towerMob:")||mode==1&&r.source.startsWith("gear:")){details(r);return true;}if(mode==1||mode==2){DropIndex.open(this,r);return true;}if(((mode==3||mode==5||mode==6||mode==7||mode==9)||mode==8&&r.source.startsWith("skill:"))&&r.tab<0){details(r);return true;}if(r.tab>0){m_7379_();parent.navigate(r.tab);}}return true;}
 public void m_88315_(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
 var u=new Royal(g);int hover=hit(mx,my);u.box(0,0,u.w,u.h,0x99000815);var shell=MenuFrame.bounds(u.w,u.h);u.card(shell.x(),shell.y(),shell.w(),shell.h(),0xff0b192e);Trim33.rim(g,shell.x(),shell.y(),shell.w(),shell.h(),Trim33.edge);u.push((u.w-480*scale())/2,(u.h+gap()-290*scale())/2,scale());u.card(0,0,480,290,0xff000000|u.base);u.t(mode==4?(previous==1?"NGUỒN RƠI":"CÓ THỂ RƠI"):mode==8?"CHI TIẾT":"BÁCH KHOA",12,11,u.A,110);u.t(query.isBlank()?(mode==4||mode==8?heading:mode==2?"Chọn để xem vật phẩm rơi":mode==1?"Chọn để xem nguồn rơi":"Gõ để tìm kiếm…"):query+"_",132,11,u.W,220);u.t(shown.size()+" mục",395,11,u.M,80);
 Trim33.rim(g,0,0,480,290,Trim33.edge);u.box(10,25,456,1,0xff344861);
 for(int j=0;j<MODES.length;j++){int xx=10+57*j,current=mode==8&&!history.isEmpty()?history.peekLast().mode():mode==4?previous:mode;
 u.box(xx,31,55,20,MODES[j]==current?0xff365977:0xff1b314c);
 u.box(xx,31,2,20,MODES[j]==current?u.A:Trim33.edge);
 u.t(LABELS[j],xx+5,37,MODES[j]==current?u.A:u.W,47);}
 for(int j=0;j<count()&&page*count()+j<shown.size();j++){var r=shown.get(page*count()+j);int x=10+(mode==8?0:230*(j%2)),y=58+(mode==8?j:j/2)*33,ww=mode==8?456:226;u.box(x,y,ww,30,hover==j?0xff284764:0xff152943);u.box(x,y,1,30,hover==j?u.M:Trim33.edge);u.box(x+1,y,ww-1,1,hover==j?u.A:0xff344861);
 if(r.icon==null){
 if(r.source.startsWith("skill:")){var ids=r.source.split(":");SkillGlyph.draw(u,Integer.parseInt(ids[1]),Integer.parseInt(ids[2]),x+6,y+8,u.M);}
 else if(r.source.startsWith("gear-skill:"))SkillGlyph.weapon(u,Integer.parseInt(r.source.substring(11)),x+6,y+8,u.M);
 else Trim33.icon(u,r.tab>=0&&r.tab<PactGlyph.glyphs.length?r.tab:11,x+6,y+10,u.M);x+=15;}
 if(r.icon!=null){g.m_280480_(r.icon,x+5,y+6);x+=20;}u.t(r.name,x+6,y+5,u.W,ww-32);String caption=r.source;
 if(caption.startsWith("skill:")){var ids=caption.split(":");caption=kit(Integer.parseInt(ids[1])).name()+" • "+PactCareerFxPlan.skill(Integer.parseInt(ids[1]),Integer.parseInt(ids[2])).effect().label;}
 else if(caption.startsWith("job:"))caption="5 kỹ năng • 10 bậc";
 else if(caption.startsWith("boss:"))caption=caption.equals("boss:current")?"Boss tiếp theo":"Tầng "+caption.substring(5);
 else if(caption.startsWith("towerMob:"))caption="Né: "+TOWER_MOBS[Integer.parseInt(caption.substring(9))].move().cue;
 else if(caption.startsWith("gear-skill:"))caption=PactGearCatalog.family(Integer.parseInt(caption.substring(11))).name();
 else if(caption.startsWith("gear:"))caption=PactGearCatalog.family(Integer.parseInt(caption.substring(5))).passive();
 else if(caption.startsWith("tower:"))caption="Tiến độ • Mục tiêu • Thưởng";
 u.t(caption,x+6,y+17,r.tab>0?u.M:u.D,ww-32);}
 if(mode==4)u.t("Tùy điều kiện và cấu hình máy chủ",12,256,u.D,440);u.box(9,266,460,17,Trim33.hover);u.box(9,266,1,17,Trim33.edge);u.t("‹ Trước",12,270,u.A,95);u.t("Trở về   •   "+(page+1)+" / "+(last()+1),184,270,u.W,177);u.t("Tiếp ›",422,270,u.A,52);u.pop();}
}
