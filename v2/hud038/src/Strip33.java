package vn.isekai;
import static vn.isekai.Royal.*;
import static com.rpgleveling.client.ClientLevelData.*;
class Strip33{
 static boolean active(PactAtlas a){return a.height>=242&&a.width>=340&&a.featureGroup<0&&a.query.isBlank()&&!a.bindingSkills&&switch(a.tab){case 1,2,3,8,9,16,18,21,22,23,24,30,44->true;default->false;};}
 static void draw(PactAtlas a,PactOverlay p,int x,int y,int w){
 if(!active(a)||mc().f_91074_==null)return;
 var u=new Royal(p.g);var pl=mc().f_91074_;var frame=HudLink.current;
 Trim33.glass(u,x,y,w,27,0xff132840);
 String line="",sub="";
 int offset=32,limit=w-40;
 if(a.tab==8||a.tab==1||a.tab==16){
 u.face(x+5,y+4,19);line=pl.m_7755_().getString()+"   •   "+job()+"   •   Lv "+level;
 if(a.tab==8){
 sub="Giáp "+pl.m_21230_()+"   •   "+field(5)+"   •   XP "+(int)xp+" / "+(int)xpNeeded;limit=w-184;
 var mana=characterEnergy();var profession=mpEnergy();int left=x+w-145;
 u.t("HP",left,y+3,R,43);u.t("Mana",left+46,y+3,PactAurora.BLUE,43);u.t("MP",left+92,y+3,PactAurora.PURPLE,43);
 u.t((int)pl.m_21223_()+"/"+(int)pl.m_21233_(),left,y+12,W,43);
 u.t(mana.display(),left+46,y+12,W,43);u.t(profession.display(),left+92,y+12,W,43);
 u.bar(left,y+22,43,3,pl.m_21223_(),pl.m_21233_(),R);
 u.bar(left+46,y+22,43,3,mana.current(),mana.cap(),PactAurora.BLUE);
 u.bar(left+92,y+22,43,3,profession.current(),profession.cap(),PactAurora.PURPLE);
 }else if(a.tab==16){
 sub="Giáp "+pl.m_21230_()+"   •   Chọn món để xem chi tiết";limit=w-169;
 int left=x+w-134;for(var slot:net.minecraft.world.entity.EquipmentSlot.values()){
 var item=pl.m_6844_(slot);u.box(left,y+3,20,21,0xff0a172c);
 if(!item.m_41619_())p.g.m_280480_(item,left+2,y+5);if(item.m_41763_()){int max=item.m_41776_(),leftover=max-item.m_41773_();
 u.bar(left+1,y+22,18,2,leftover,max,leftover<=max*.1?R:leftover<=max*.2?u.A:M);}left+=22;}
 }else{
 sub=free()?"Chọn nghề để bắt đầu":field(5)+"   •   MP "+mp();var f=wire();
 if(!free()&&f.length>=16){limit=w-174;for(int j=0;j<5;j++){if(Pact.num(f[4+j*2])<0)continue;
 int left=x+w-140+j*27;var inf=Badge.detail(j,f[3+2*j]);int id=inf.length==5?Math.min(4,num(inf[0])):j;
 u.box(left,y+2,25,23,0xff0b192e);u.box(left+1,y+24,23,1,Badge.colors[id]);SkillGlyph.draw(u,f[3+2*j],j,left+6,y+3,Badge.colors[id]);u.t(PactKeys.binding(j),left+9,y+16,u.A,15);}}}
 }else{
 int icon=a.tab<PactGlyph.glyphs.length?a.tab:0;
 u.push(x+5,y+4,2);Trim33.icon(u,icon,0,0,M);u.pop();
 switch(a.tab){
 case 3->{line=Trail32.active()?"Đã ghim   •   "+Trail32.direction():"Hành trình   •   "+field(0);sub=at(wire(),13);if(sub.isBlank())sub=frame!=null&&frame.goal()>0?"Tiến độ   "+frame.done()+" / "+frame.goal():"Chọn nhiệm vụ để xem yêu cầu và phần thưởng";}
 case 2,9->{line="Đồng đội   •   "+job();sub="Mời bạn bè hoặc tìm nhóm";if(frame!=null&&frame.group()!=null&&!frame.group().rows().isEmpty()){StringBuilder b=new StringBuilder();for(var r:frame.group().rows())b.append(r.name()).append("   ").append(r.percent()).append("%     ");sub=b.toString();}}
 case 18->{line="Bố cục "+(get("slot",0)+1)+"   •   "+themes[val("theme",0)];sub="Chỉnh HUD để di chuyển, đổi kích thước và lưu từng cụm";}
 case 21->{line=at(at(PactWire.profile,1).split(" • "),3);sub="Kiểm tra ô trống trong túi trước khi nhận";}
 case 22->{line=at(PactWire.profile,2);sub=TradePanel32.watch?"Đang theo dõi biến động trong phiên":"Bật theo dõi để nhận thông báo giá";}
 case 23,24->{line=a.tab==23?"Đã ghim   •   "+a.shownRows.size():"Lịch sử thao tác";sub="Bấm chuột giữa để ghim hoặc bỏ ghim";}
 case 30->{line="Ví   •   "+TradePanel32.wallet()+" xu";sub="Chọn nhóm hàng hoặc dùng bộ lọc để so giá";}
 default->{line="Nhà của tôi";sub="Quản lý điểm trở về và di chuyển";}}
 }
 u.t(line,x+offset,y+4,Trim33.gold,limit);u.t(sub,x+offset,y+15,Trim33.ice,limit);
 }
}
