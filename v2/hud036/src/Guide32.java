package vn.isekai;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
class Guide32 extends net.minecraft.client.gui.screens.Screen{
 record Row(String name,String source,ItemStack icon,int tab,String match){}
 PactAtlas parent;List<Row> entries=new ArrayList<>(),shown=new ArrayList<>();int mode,page;String query="";
 Guide32(PactAtlas a){super(net.minecraft.network.chat.Component.m_237113_("Bách khoa"));parent=a;load(0);}
 void add(String name,String source,ItemStack icon,int tab){entries.add(new Row(name,source,icon,tab,PactIndex.fold(name+" "+source)));}
 int previous,oldPage;String oldText,heading;List<Row> oldRows;
 void load(int m){entries=new ArrayList<>();mode=m;query="";entries.clear();
 if(m==0){for(int i=1;i<PactIndex.tabs.length;i++)if(i!=15)add(PactIndex.tabs[i],"Mở trang   ›",null,i);}
 if(m==1){for(var item:ForgeRegistries.ITEMS){if(item==net.minecraft.world.item.Items.f_41852_)continue;var stack=new ItemStack(item);add(stack.m_41786_().getString(),""+ForgeRegistries.ITEMS.getKey(item),stack,-1);}}
 if(m==2){for(var type:ForgeRegistries.ENTITY_TYPES){if(type.m_20674_()==net.minecraft.world.entity.MobCategory.MISC)continue;add(type.m_20676_().getString(),""+ForgeRegistries.ENTITY_TYPES.getKey(type),null,-1);}}
 if(m==3){var set=new HashSet<String>();for(var e:PactIndex.all)if(e.tab()>0&&e.tab()!=15&&set.add(e.label()))add(e.label(),PactIndex.tabs[e.tab()],null,e.tab());}
 if(m>0)entries.sort(Comparator.comparing(Row::match));filter();}
 void filter(){page=0;String k=PactIndex.fold(query);shown=entries.stream().filter(v->v.match.contains(k)).toList();}
 public boolean m_7043_(){return false;}
 public void m_7379_(){if(mode==4){mode=previous;entries=oldRows;query=oldText;filter();page=oldPage;return;}Royal.mc().m_91152_(parent);}
 public boolean m_5534_(char c,int mods){if(c>=32&&c!=127&&query.length()<40){query+=c;filter();}return true;}
 public boolean m_7933_(int k,int scan,int mods){if(k==256&&!query.isEmpty()){query="";filter();return true;}if(k==259&&!query.isEmpty()){query=query.substring(0,query.length()-1);filter();return true;}return super.m_7933_(k,scan,mods);}
 int last(){return Math.max(0,(shown.size()-1)/12);}
 public boolean m_6050_(double x,double y,double d){page=Math.min(last(),Math.max(0,page+(d>0?-1:1)));return true;}
 int gap(){return Royal.toast()?34:0;}
 float scale(){return Math.min((f_96543_-8)/480f,(f_96544_-gap()-8)/290f);}
 int hit(double x,double y){int a=(int)((x-f_96543_*.5)/scale()+240),b=(int)((y-(f_96544_+gap())*.5)/scale()+145);
 if(b>=31&&b<51&&a>=10&&a<470)return 20+(a-10)/115;
 if(b>=58&&b<256&&a>=10&&a<470)return (b-58)/33*2+(a-10)/230;
 if(b>=263&&b<286)return a<140?30:a>380?31:32;return -1;}
 public boolean m_6375_(double x,double y,int btn){int k=hit(x,y);if(btn==1||k==32)m_7379_();else if(k>=20&&k<24)load(k-20);else if(k==30||k==31)m_6050_(x,y,k==30?1:-1);else if(k>=0&&k<12&&k+page*12<shown.size()){var r=shown.get(k+page*12);if(mode==1||mode==2){DropIndex.open(this,r);return true;}if(r.tab>0){m_7379_();parent.navigate(r.tab);}}return true;}
 public void m_88315_(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
 var u=new Royal(g);int hover=hit(mx,my);u.box(0,0,u.w,u.h,0x99000815);u.push((u.w-480*scale())/2,(u.h+gap()-290*scale())/2,scale());u.card(0,0,480,290,0xff000000|u.base);u.t(mode==4?(previous==1?"NGUỒN RƠI":"CÓ THỂ RƠI"):"BÁCH KHOA",12,11,u.A,110);u.t(query.isBlank()?(mode==4?heading:mode==2?"Chọn để xem vật phẩm rơi":mode==1?"Chọn để xem nguồn rơi":"Gõ để tìm kiếm…"):query+"_",132,11,u.W,220);u.t(shown.size()+" mục",395,11,u.M,80);
 Trim33.rim(g,0,0,480,290,Trim33.edge);u.box(10,25,456,1,0xff344861);
 String[] labels={"Chức năng","Vật phẩm","Sinh vật","Thao tác"};
 for(int j=0;j<4;j++){u.box(10+115*j,31,112,20,j==mode?0xff365977:0xff1b314c);int current=mode==4?previous:mode;
 u.box(10+115*j,31,2,20,j==current?u.A:Trim33.edge);
 Trim33.icon(u,new int[]{17,16,11,1}[j],15+115*j,36,j==current?u.A:u.M);
 u.t(labels[j],29+115*j,37,j==current?u.A:u.W,89);}
 for(int j=0;j<12&&page*12+j<shown.size();j++){var r=shown.get(page*12+j);int x=10+230*(j%2),y=58+j/2*33;u.box(x,y,226,30,hover==j?0xff284764:0xff152943);u.box(x,y,1,30,hover==j?u.M:Trim33.edge);u.box(x+1,y,225,1,hover==j?u.A:0xff344861);
 if(r.icon==null){Trim33.icon(u,r.tab>=0&&r.tab<PactGlyph.glyphs.length?r.tab:11,x+6,y+10,u.M);x+=15;}
 if(r.icon!=null){g.m_280480_(r.icon,x+5,y+6);x+=20;}u.t(r.name,x+6,y+5,u.W,194);u.t(r.source,x+6,y+17,r.tab>0?u.M:u.D,194);}
 if(mode==4)u.t("Tùy điều kiện và cấu hình máy chủ",12,256,u.D,440);u.box(9,266,460,17,Trim33.hover);u.box(9,266,1,17,Trim33.edge);u.t("‹ Trước",12,270,u.A,95);u.t("Trở về   •   "+(page+1)+" / "+(last()+1),184,270,u.W,177);u.t("Tiếp ›",422,270,u.A,52);u.pop();}
}
