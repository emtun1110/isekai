package vn.isekai;
import net.minecraft.client.gui.GuiGraphics;
import static vn.isekai.Royal.*;
class Trim33{
 static int navy=0xff0b192e,slate=0xff152943,hover=0xff213e5b,gold=0xffffd387,edge=0xffcba772,ice=0xff79e2da;
 static boolean keep(PactAtlas a){return a.choice!=null&&a.choice.cmd().startsWith("khue mua ");}
 static int vintage(int c){var screen=mc().f_91080_;return screen!=null&&screen.getClass().getName().startsWith("vn.isekai.")&&!(screen instanceof PactAtlas)?tone(c):c;}
 static int tone(int c){
 if((c>>>24)<185)return c;
 int a=c&0xff000000,r=c>>16&255,g=c>>8&255,b=c&255;
 if(b>=r&&b>=g&&b<120&&b-r>4&&r<80)return a|((b<48?navy:b<73?slate:b<98?hover:0xff31526d)&0xffffff);
 if(r>180&&g>139&&b<166&&r-g>14)return a|(r>222?gold:edge)&0xffffff;
 if(g>183&&b>161&&r<145&&g-r>53)return a|ice&0xffffff;
 return c;}
 static void rim(GuiGraphics g,int x,int y,int w,int h,int color){
 if(w<12||h<8)return;
 g.m_280509_(x,y,x+w,y+1,color);g.m_280509_(x,y+h-1,x+w,y+h,color);
 g.m_280509_(x,y+1,x+1,y+h-1,color);g.m_280509_(x+w-1,y+1,x+w,y+h-1,color);
 for(int a:new int[]{x,x+w-4})for(int b:new int[]{y,y+h-2})g.m_280509_(a,b,a+4,b+2,gold);}
 static void panel(PactOverlay p,int x,int y,int w,int h,int c){
 p.rect(x,y,w,h,c);rim(p.g,x,y,w,h,edge);}
 static int glyph(PactIndex.Entry e,boolean read){
 String k=e.key();
 if(k.contains("nhiem vu")||k.contains("nhat ky"))return 3;
 if(k.contains("qua")||k.contains("thuong"))return 38;
 if(k.contains("tien do")||k.contains("thong ke"))return 10;
 if(k.contains("cua hang")||k.contains("mua "))return 30;
 if(k.contains("tien")||k.contains("vi ")||k.contains("gia "))return 22;
 if(k.contains("doi hinh")||k.contains("tim doi")||k.contains("ghep doi"))return 9;
 if(k.contains("doi")||k.contains("moi "))return 2;
 if(k.contains("bang "))return 4;
 if(k.contains("boss")||k.contains("danh "))return 5;
 if(k.contains("ren ")||k.contains("che tac"))return 34;
 if(k.contains("luu ")||k.contains("thu "))return 21;
 if(k.contains("chien")||k.contains("ky nang")||k.contains("chieu"))return 1;
 if(k.contains("linh thu"))return 11;
 if(k.contains("thuoc tinh")||k.contains("tang "))return 14;
 if(k.contains("cai dat")||k.contains("chinh "))return 18;
 if(k.contains("tien hoa"))return 36;
 return read?10:Math.floorMod(e.tab(),PactGlyph.glyphs.length);}
 static void tile(PactOverlay p,int x,int y,int w,int h,boolean focus,boolean read,boolean blocked,boolean pin){
 p.rect(x,y,w,h,blocked?0xff1d2636:focus?hover:read?0xff122b37:slate);
 p.rect(x,y,1,h,blocked?0xff4c5b6b:focus?ice:pin?gold:edge);
 p.rect(x+1,y,w-1,1,focus?gold:0xff344861);
 if(focus){p.rect(x+1,y+h-1,w-1,1,edge);p.rect(x+w-1,y,1,h,edge);}
 if(pin)p.rect(x+1,y,5,2,gold);}
 static void glass(Royal u,int x,int y,int w,int h,int bg){
 u.box(x,y,w,h,bg);u.box(x,y,1,h,u.A);u.box(x+1,y,w-1,1,0x99a8936c);u.box(x,y,4,1,u.A);u.box(x+w-4,y,4,1,u.A);
 u.box(x,y+h-1,w,1,0x99263d59);}
 static void icon(Royal u,int id,int x,int y,int tint){PactGlyph.drawThin(new PactOverlay(u.g,u.font),id,x,y,tint);}
 static void portrait(Royal u,int bg){
 var p=mc().f_91074_;glass(u,0,0,177,70,bg);
 u.box(5,5,35,35,edge);u.box(6,6,33,33,navy);u.face(7,7,31);
 u.t(p.m_7755_().getString(),45,5,W,86);u.t("Lv "+com.rpgleveling.client.ClientLevelData.level,134,5,u.A,40);
 u.t(job(),45,17,M,86);u.t(field(0),132,17,u.A,42);
 float hp=p.m_21223_(),max=p.m_21233_();var m=mp().split("/");
 int hpColor=val("cb",0)>0?0xffcd9128:hp<=max*.25?0xfff03b48:0xffc94e66;
 u.bar(45,29,126,10,hp,max,hpColor);u.t((hp<=max*.25?"! ":"")+"HP  "+(int)Math.ceil(hp)+" / "+(int)max+(p.m_6103_()>0?"  +"+(int)p.m_6103_():""),48,30,W,121);
 u.bar(45,42,126,10,num(m[0]),num(at(m,1)),0xff287db2);u.t("MP  "+(mp().isBlank()?"—":mp()),48,43,W,121);
 icon(u,16,6,43,M);u.t(""+p.m_21230_(),19,44,W,22);
 u.t("XP",6,57,u.A,18);u.bar(24,60,82,3,com.rpgleveling.client.ClientLevelData.xp,com.rpgleveling.client.ClientLevelData.xpNeeded,M);
 u.t("Đói "+p.m_36324_().m_38702_()+"/20",112,57,D,61);}
 static void hotbar(Royal u){
 var player=mc().f_91074_;if(mc().f_91080_!=null||player.m_5833_()||val("rim",1)==0||u.w<224)return;
 int x=u.w/2-91,y=u.h-22,s=x+1+20*player.m_150109_().f_35977_;
 u.box(x,y,182,1,edge);u.box(x,u.h-1,182,1,edge);
 for(int j=0;j<10;j++)u.box(x+20*j,y+1,1,20,0xaaaf9671);
 u.box(s,y,20,2,u.A);u.box(s,u.h-2,20,2,u.A);
 u.box(s,y,1,22,u.A);u.box(s+19,y,1,22,u.A);}
}
