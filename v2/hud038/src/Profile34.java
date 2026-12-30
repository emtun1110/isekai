package vn.isekai;
import static vn.isekai.Royal.*;
import static com.rpgleveling.client.ClientLevelData.*;
import net.minecraft.world.entity.EquipmentSlot;
class Profile34{
 static java.util.UUID owner;
 static float prior=-1,delta;
 static long changed;
 static void draw(Royal u){
 var me=mc().f_91074_;var f=HudLink.current;if(f==null)return;
 var panel=new SmartPanel(new ClientHud.Surface(u.g,u.font),u.font,0,0);
 boolean voyage=!f.voyage().level().isBlank();int percent=Plan.clamp((int)(voyage?f.voyage().percent():xpNeeded>0?xp*100/xpNeeded:0),0,100);
 var mana=characterEnergy();var profession=mpEnergy();
 PactAurora.card(panel,0,voyage?f.voyage().level():""+level,Rules.RANK[SmartPanel.bound(f.rank(),Rules.RANK.length)],percent,
   (int)Math.ceil(me.m_21223_()),(int)me.m_21233_(),(int)me.m_6103_(),mana.current(),mana.cap(),profession.current(),profession.cap(),
   me.m_36324_().m_38702_(),me.m_21230_(),false,false);
 long now=System.nanoTime();float hp=me.m_21223_();
 if(!me.m_20148_().equals(owner)){prior=hp;owner=me.m_20148_();changed=0;}
 if(hp!=prior){delta=hp-prior;changed=now;prior=hp;}
 if(val("still",0)==0&&now-changed<1100000000L){
 int a=Math.max(0,Math.min(PactAurora.ENERGY_CELL,Math.round(PactAurora.ENERGY_CELL*hp/Math.max(1,me.m_21233_()))));
 int b=Math.max(0,Math.min(PactAurora.ENERGY_CELL,Math.round(PactAurora.ENERGY_CELL*(hp-delta)/Math.max(1,me.m_21233_()))));
 int shade=(int)(225*(1-(now-changed)/1100000000.0));
 u.box(6+Math.min(a,b),PactAurora.ENERGY_BAR_Y,Math.abs(a-b),2,shade<<24|(delta<0?0xffdaad:0xb6ffca));
 }
 if(val("still",0)!=0){PactAurora.hpBar=hp/Math.max(1,me.m_21233_());PactAurora.manaBar=PactAurora.fraction(mana.current(),mana.cap());PactAurora.mpBar=PactAurora.fraction(profession.current(),profession.cap());}
 if(me.m_6103_()>0)u.box(6,PactAurora.ENERGY_BAR_Y-1,Math.min(PactAurora.ENERGY_CELL,(int)Math.ceil(PactAurora.ENERGY_CELL*me.m_6103_()/Math.max(1,me.m_21233_()))),1,0xffffd68c);
 
 }
 static EquipmentSlot[] slots={EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND,EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 static int count(){int n=0;for(var slot:slots)if(mc().f_91074_.m_6844_(slot).m_41763_())n++;return n;}
 static void gear(Royal u,int bg){
 var me=mc().f_91074_;int n=count();if(n==0)return;
 int cell=180/n,j=0;Trim33.glass(u,0,0,182,31,bg);
 for(var slot:slots){var item=me.m_6844_(slot);if(!item.m_41763_())continue;
 int max=item.m_41776_(),left=Math.max(0,max-item.m_41773_()),pc=left*100/max;
 int x=1+cell*j++,color=pc<=5?0xffff546b:pc<=10?0xffff925b:pc<=20?u.A:M;
 if(pc<=20){u.box(x+1,1,cell-2,28,pc<=5?0x52ce2849:0x302e2430|0x00a00000);u.box(x+2,1,cell-4,1,color);}
 if(x>1)u.box(x,3,1,25,0xff38536b);
 if(n==1){u.g.m_280480_(item,x+5,5);u.t(item.m_41786_().getString(),x+25,4,W,149);u.t((pc<=15?"! ":"")+left+" / "+max+"   "+pc+"%",x+25,15,color,149);}
 else if(n<=3){u.g.m_280480_(item,x+3,5);u.t(pc+"%",x+22,4,color,cell-23);u.push(x+22,15,.76f);u.t(""+left,0,0,D,(cell-24)*100/76);u.pop();}
 else{u.g.m_280480_(item,x+(cell-16)/2,1);String t=pc+"%";u.push(x+cell/2f,17,.8f);u.t(t,-u.font.m_92895_(t)/2,0,color,34);u.pop();}
 u.bar(x+3,26,cell-6,2,left,max,color);if(pc<=20&&n>1)u.t(pc<=5?"!!":"!",x+2,3,color,9);
 }}
}
