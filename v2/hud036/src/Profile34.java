package vn.isekai;
import static vn.isekai.Royal.*;
import static com.rpgleveling.client.ClientLevelData.*;
import net.minecraft.world.entity.EquipmentSlot;
class Profile34{
 static void draw(Royal u){
 var me=mc().f_91074_;var f=HudLink.current;if(f==null)return;
 var panel=new SmartPanel(new ClientHud.Surface(u.g,u.font),u.font,0,0);
 boolean voyage=!f.voyage().level().isBlank();int percent=Plan.clamp((int)(voyage?f.voyage().percent():xpNeeded>0?xp*100/xpNeeded:0),0,100);
 String[] mana=mp().split("/");
 int cap=num(at(mana,1)),current=num(at(mana,0));
 if(cap==0){cap=(int)me.m_21133_(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());current=(int)io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(me).getMana();}
 PactAurora.card(panel,0,voyage?f.voyage().level():""+level,Rules.RANK[SmartPanel.bound(f.rank(),Rules.RANK.length)],percent,(int)Math.ceil(me.m_21223_()),(int)me.m_21233_(),(int)me.m_6103_(),current,cap,me.m_36324_().m_38702_(),me.m_21230_(),false,false);
 }
 static EquipmentSlot[] slots={EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 static int count(){int n=0;for(var slot:slots)if(mc().f_91074_.m_6844_(slot).m_41763_())n++;return n;}
 static void gear(Royal u,int bg){
 var me=mc().f_91074_;int n=count();if(n==0)return;
 int cell=180/n,j=0;Trim33.glass(u,0,0,182,31,bg);
 for(var slot:slots){var item=me.m_6844_(slot);if(!item.m_41763_())continue;
 int max=item.m_41776_(),left=Math.max(0,max-item.m_41773_()),pc=left*100/max;
 int x=1+cell*j++,color=pc<=15?R:pc<=30?u.A:M;
 if(x>1)u.box(x,3,1,25,0xff38536b);
 if(n==1){u.g.m_280480_(item,x+5,5);u.t(item.m_41786_().getString(),x+25,4,W,149);u.t((pc<=15?"! ":"")+left+" / "+max+"   "+pc+"%",x+25,15,color,149);}
 else if(n<=3){u.g.m_280480_(item,x+3,5);u.t(pc+"%",x+22,4,color,cell-23);u.push(x+22,15,.76f);u.t(""+left,0,0,D,(cell-24)*100/76);u.pop();}
 else{u.g.m_280480_(item,x+(cell-16)/2,1);String t=pc+"%";u.push(x+cell/2f,17,.8f);u.t(t,-u.font.m_92895_(t)/2,0,color,34);u.pop();}
 u.bar(x+3,26,cell-6,2,left,max,color);if(pc<=15)u.t("!",x+2,2,R,6);
 }}
}
