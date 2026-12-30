package vn.isekai;
import static com.rpgleveling.client.ClientLevelData.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
class Desk extends Royal{
 private static final int[] ORB=new int[180];
 static{for(int i=0;i<90;i++){double angle=i*Math.PI/45;ORB[2*i]=210+(int)(62*Math.sin(angle));ORB[2*i+1]=143+(int)(62*Math.cos(angle));}}
 int x,y,mouseX,mouseY,hit=-1;float z;PactAtlas a;
 // Both sides of the dashboard use the same live snapshot, not old atlas stats.
 record Status(String hp,String xp,PactEnergyWire.Pair mana,PactEnergyWire.Pair profession){
  String mp(){return "MP nghề "+profession.display();}
  String manaLabel(){return "Mana "+mana.display();}
  String row(String value){return value.startsWith("HP ")?hp:value.startsWith("MP ")?mp():value.startsWith("Mana ")?manaLabel():value.startsWith("XP ")?xp:value;}
  static boolean resource(String value){return value.startsWith("HP ")||value.startsWith("Mana ")||value.startsWith("MP ")||value.startsWith("XP ");}
 }
 static Status stats(){
  var p=mc().f_91074_;
  return new Status("HP "+(int)Math.ceil(p.m_21223_())+"/"+(int)p.m_21233_(),"XP "+(int)xp+" / "+(int)xpNeeded,characterEnergy(),mpEnergy());
 }
 void statusRows(Status status,int y){
  t(status.hp(),316,y,W,97);t(status.manaLabel(),419,y,PactAurora.BLUE,106);
  t(status.mp(),316,y+11,PactAurora.PURPLE,101);t(status.xp(),419,y+11,W,106);
 }
 static boolean home(PactAtlas a){return mc().f_91074_!=null&&MenuFrame.bounds(a.f_96543_,a.f_96544_).rail()>0&&(a.tab==0||a.tab==8)&&!a.directory&&a.query.isEmpty()&&a.choice==null&&!a.moving&&a.featureGroup<0&&a.gearSlot<0&&a.readingDetail==null&&!a.showingResult();}
 Desk(PactAtlas menu,GuiGraphics g,int mx,int my){super(g);a=menu;mouseX=mx;mouseY=my;w=a.f_96543_;h=a.f_96544_;var f=MenuFrame.bounds(w,h);z=Math.min(f.w()/540f,f.h()/300f);x=(int)Math.floor((mx-(w-540*z)/2)/z);y=(int)Math.floor((my-(h-300*z)/2)/z);}
 boolean button(int id,String s,int left,int top,int width,int height,int color){
 boolean hover=x>=left&&x<left+width&&y>=top&&y<top+height;if(hover)hit=id;
 if(g!=null){boolean primary=id==94||id==98;
 box(left,top,width,height,hover?0xff304f67:primary?0xff164544:0xff1a314a);
 box(left,top,width,1,hover?M:primary?0xff367169:0xff304a64);
 if(hover||primary)box(left,top+1,2,height-1,hover?A:M);boolean quick=left>=307&&top>=214;
 if(quick)Trim33.icon(this,switch(id){case 92->30;case 93->3;case 95->1;case 96->18;default->id;},left+5,top+(height-8)/2,hover?A:M);
 int pad=quick?18:Math.max(5,(width-font.m_92895_(s))/2);t(s,left+pad,top+(height-8)/2,hover?W:color,width-pad-4);}return hover;}
 void layout(){
 PactOverlay overlay=null;
 if(g!=null){
 overlay=new PactOverlay(g,font);overlay.mouseX=mouseX;overlay.mouseY=mouseY;box(0,0,w,h,0x95050b14);
 a.paintChrome(overlay);
 push((w-540*z)/2,(h-300*z)/2,z);
 }
 button(43,"Vân Mây",121,27,75,12,M);
 button(90,a.tab==8?"Hồ sơ • Thao tác":"Tất cả / Tìm",200,27,125,12,D);
 button(23,"★ Yêu thích",329,27,100,12,A);
 button(24,"Gần đây",433,27,98,12,D);
 var p=mc().f_91074_;String[] wealth=at(PactWire.profile,1).split(" • ");int sp=num(field(5)),mail=num(at(wealth,3));
 boolean daily=a.days()[9]==1;
 int next=free()||sp>0?1:mail>0?21:daily?38:3;
 String[] frame=PactWire.lines;boolean learned=false;for(int j=0;j<5;j++)if(frame.length>=16&&Pact.num(frame[4+j*2])>=0&&!frame[3+j*2].equals("—"))learned=true;
 if(g!=null){
 card(121,41,178,211,0xff10233c);box(127,74,166,1,0xff27445b);box(127,211,166,1,0xff27445b);t(p.m_7755_().getString(),131,48,W,110);t("Lv "+level,251,48,A,44);
 t(field(0)+"  •  "+job(),131,62,M,162);
 for(int i=0;i<6;i++){
 var stack=p.m_6844_(Profile34.slots[i]);int sx=i<3?126:274,sy=101+30*(i%3);
 box(sx,sy,20,22,0xff0a192c);if(stack.m_41619_())continue;g.m_280480_(stack,sx+2,sy+2);
 if(stack.m_41763_()){int cap=stack.m_41776_(),dur=cap-stack.m_41773_();bar(sx+1,sy+19,18,2,dur,cap,dur<=cap*.1?R:dur<=cap*.2?A:M);}}
 for(int i=0;i<ORB.length;i+=2)box(ORB[i],ORB[i+1],1,1,0x90678daf);
 for(int j=0;j<4;j++){
 int cx=210+(j==0?62:j==2?-62:0),cy=143+(j==1?62:j==3?-62:0);
 for(int q=-2;q<=2;q++)box(cx-2+Math.abs(q),cy+q,5-2*Math.abs(q),1,A);}
 box(164,202,92,1,A);
 if(a.spin==0&&val("still",0)==0)InventoryScreen.m_274545_(g,210,201,61,210-x,127-y,p);
 else InventoryScreen.renderEntityInInventoryFollowsAngle(g,210,201,61,a.spin,0,p);
 String hoverGear="";
 for(int i=0;i<6;i++){int sx=i<3?126:274,sy=101+30*(i%3);if(x>=sx&&x<sx+20&&y>=sy&&y<sy+22){
 var it=p.m_6844_(Profile34.slots[i]);hoverGear=Rows35.names[i]+(it.m_41763_()?"  "+(it.m_41776_()-it.m_41773_())+"/"+it.m_41776_():"");}}
 if(!hoverGear.isBlank()){box(127,77,166,13,0xf809162b);t(hoverGear,130,80,W,158);}
 else if(x>121&&x<299&&y>80&&y<204)t("Kéo xoay",130,78,D,64);
 Status status=stats();t(status.xp(),131,209,D,155);bar(131,220,157,3,xp,xpNeeded,M);
 t("HP",131,227,R,50);t("Mana",184,227,PactAurora.BLUE,50);t("MP nghề",237,227,PactAurora.PURPLE,50);
 t(status.hp().substring(3),131,237,W,49);t(status.mana().display(),184,237,W,49);t(status.profession().display(),237,237,W,49);
 bar(131,247,49,2,p.m_21223_(),p.m_21233_(),R);bar(184,247,49,2,status.mana().known()?status.mana().current():0,status.mana().cap(),PactAurora.BLUE);
 bar(237,247,49,2,status.profession().known()?status.profession().current():0,status.profession().cap(),PactAurora.PURPLE);
 if(a.tab==8){
 card(306,41,225,169,0xff132840);t("NHÂN VẬT • CHỈ SỐ",316,48,A,207);
 int yy=63;boolean drawn=false;
 for(int j:new int[]{0,1,7,3,2})for(String value:PactAtlas.profileField(PactWire.profile,j).split(" • ")){
  if(j==0&&Status.resource(value)){
   if(!drawn){statusRows(status,yy);yy+=22;drawn=true;}
   continue;
  }
  if(!value.isBlank()&&yy<199){t(value,316,yy,j==0?W:j==1?A:M,205);yy+=11;}
 }
 if(!drawn)statusRows(status,Math.min(yy,177));
 if(Royal.profileStale())t("Đang đồng bộ dữ liệu",316,199,D,206);
 }else{
 card(306,41,225,48,0xff132840);t(PactWire.profile.length==0?"Đang tải…":profileStale()?"Dữ liệu cũ":"TÀI SẢN",316,47,A,92);t(PactWire.profile.length==0?"SP —":"SP  "+sp,470,47,M,54);for(int j=0;j<3;j++){int px=315+j*71;box(px,61,67,20,0xff0b1a30);box(px,79,67,2,j==0?M:j==1?0xffb5a3ff:A);t(at(wealth,j),px+4,67,W,61);}
 card(306,96,225,92,0xff132840);
 if(!free()&&learned){
 t(stale()?"Dữ liệu cũ":"BỘ KỸ NĂNG",316,105,A,101);t(status.mp(),420,105,PactAurora.PURPLE,107);
 String hint="Chọn kỹ năng để xem chi tiết";
 for(int j=0;j<5;j++){
 int bx=318+j*42;String name=frame[3+2*j];if(Pact.num(frame[4+2*j])<0||name.equals("—")||name.isBlank())continue;
 var info=Badge.detail(j,name);int id=info.length==5?Math.min(4,num(info[0])):j;
 boolean hot=x>=bx-2&&x<bx+36&&y>=119&&y<152;
 box(bx-2,119,37,31,hot?0xff355370:0xff0b1a30);SkillGlyph.draw(this,name,j,bx+10,122,Badge.colors[id]);t(PactKeys.binding(j),bx+13,139,A,21);
 box(bx-2,149,37,1,Badge.colors[id]);
 if(info.length==5){
 String cost=info[2]+" MP";
 if(font.m_92895_(cost)>41)cost=info[2];float scale=.86f;
 push(bx+16.5f,154,scale);t(cost,-Math.min(20,font.m_92895_(cost)/2),0,hot?M:0xff94cdff,41);pop();}
 if(hot)hint=name+(info.length==5?"  •  Bậc "+info[1]+"  •  Hồi "+info[3]+"s":"");}
 t(hint,316,170,W,207);
 }else{t("BƯỚC TIẾP THEO",316,105,A,158);t(free()?"Mở khóa kỹ năng theo nghề":sp>0?"Có điểm kỹ năng chưa dùng":mail>0?"Bạn có thư trong hộp thư":daily?"Có thể điểm danh hôm nay":"Theo dõi hành trình của bạn",316,122,W,207);}
 t(field(6),415,198,M,113);t("TRUY CẬP NHANH",309,198,A,101);}}
 if(a.tab==8){button(98,"Chi tiết • Thao tác nhân vật",307,214,224,22,A);button(16,"Trang bị",307,240,109,22,M);button(1,"Kỹ năng",421,240,110,22,M);button(90,"Tất cả thao tác",307,266,224,19,W);}
 else {if(!free()&&learned){if(x>=306&&x<531&&y>=96&&y<188)hit=1;}
 else button(next,free()?"Chọn nghề   ›":sp>0?"Xem kỹ năng   ›":mail>0?"Đọc thư   ›":daily?"Điểm danh   ›":"Xem nhiệm vụ   ›",315,144,207,31,M);
 button(21,"Thư  ("+mail+")",307,214,109,22,W);button(9,"Tìm đội",421,214,110,22,W);
 button(92,"Nhập giftcode",307,240,109,22,W);button(93,"Bách khoa",421,240,110,22,W);
 }
 button(94,"◆ Chỉnh HUD",121,259,92,26,A);button(97,"Khám Phá",216,259,83,26,M);if(a.tab!=8){button(95,Trail32.active()?"Bỏ ghim vị trí":"Ghim điểm ngắm",307,266,109,19,M);button(96,daily?"Điểm danh +":"Phúc lợi",421,266,110,19,A);
 if(g!=null&&hit==95)t(Trail32.active()?Trail32.direction():"Ghim khối đang ngắm hoặc vị trí đứng",310,287,D,218);
 if(g!=null&&hit==96)t("Chuỗi "+a.days()[0]+" ngày  •  "+a.days()[3]+" vé bù",310,287,D,218);}
 if(g!=null){pop();overlay.tooltip();}}
 boolean click(int b){if(b==0&&y>=101&&y<183&&(y-101)%30<22&&(x>=126&&x<146||x>=274&&x<294)){a.navigate(16);return true;}if(b==1){a.back();return true;}if(b!=0)return true;layout();switch(hit){
 case -1->{}case 97->PactWorldExploreScreen.open(a);case 90,98->{a.directory=true;a.page=0;a.filter();}case 91->a.escape();case 92->a.pick(PactIndex.entry(0,PactGiftScreen.ENTRY,"Giftcode"));case 93->mc().m_91152_(new Guide32(a));case 95->Trail32.toggle();case 96->a.navigate(38);case 94->mc().m_91152_(new Studio32(a));default->a.navigate(hit);}return true;}
}
