package vn.isekai;
import net.minecraft.server.level.ServerPlayer;
import static vn.isekai.Realm.*;
import static vn.isekai.Shop14.bag;
import static vn.isekai.Shop14.add;
import java.util.*;

final class PactOrbit {
 static int[] extend(int[] a){int[] b=Arrays.copyOf(a,13);b[11]=b[10]+1;b[12]=b[10]+2;return b;}
 static String[] extend(String[] a){String[] b=Arrays.copyOf(a,12);b[10]="#ff81eb";b[11]="#fff09a";return b;}
 static String[] titles(String[] a){String[] b=Arrays.copyOf(a,12);b[10]="Thiên Vương";b[11]="Thiên Đế";return b;}
 static final String[] names={"Ngẫu nhiên","Cao cấp","","","Vũ khí","Phụ kiện","Kiếm hội","Cung & Trượng","Tinh thạch","Thiên giới"};
 static final String[] grade={"Thường","Tốt","Hiếm","Sử thi","Huyền thoại","Thần thoại"};
 // Equipment weights are per ten thousand. Cash and ticket modes use identical draws.
 static final int[] gear={2200,1900,1600,1300,1000,800,550,350,200,100};
 static final int[] festival={2000,2400,2000,1500,1100,600,300,100};
 static final int[] sky={6000,3480,300,150,50,15,5};
 static final int[] regularRarity={0,0,1,2,2,3,4,5};
 static final String[] captions=new String[10001];
 static int rarity(int t,int index){
  if(t<2)return regularRarity[index];
  return Math.min(5,(floor(t)+index-1)/2);
 }
 static final int[][] oldPools={{1,2,3,4,5,6,7,8,9,16,17,18,19,20,21,22,23,24},{10,11,12,13},{1,2,3,4,5,6,16,17,18,19,20,21,22,23},{7,8,9,24},{10,11,12,13},{1,2,3,4,5,6,7,8,9,10,11,12,13,16,17,18,19,20,21,22,23,24}};
 static final int[][] pools={
  {1,2,3,4,5,6,7,8,9,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32},
  {10,11,12,13},{1,2,3,4,5,6,16,17,18,19,20,21,22,23,28,29},
  {7,8,9,24,25,26,27,30,31,32},{10,11,12,13},
  {1,2,3,4,5,6,7,8,9,10,11,12,13,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32}};
 static int slot(int now){return (now+25200)/21600;}
 static int offset(int s){return new Random(0x8fac1171L*s).nextInt(7)*900;}
 static int event(int now){
  int s=slot(now);
  int elapsed=(now+25200)%21600-offset(s);if(elapsed<0||elapsed>=14400)return 0;
  return 6+new Random(0x7aef6b34L*s).nextInt(3);
 }
 static int left(int now){int s=slot(now),t=(now+25200)%21600-offset(s);return t<0?-t:t<14400?14400-t:21600+offset(s+1)-offset(s)-t;}
 static int type(int mode){return mode<4?mode%2:mode%10;}
 static int tickets(int t){return switch(t){case 9->60;case 6,7,8->t-3;case 4,5->2;default->1;};}
 static int price(int t,int n){return tickets(t)*PactStore.total(t==0?20:21,n);}
 static int floor(int t){return t==9?6:t>=6?t-4:1;}
 static int[] odds(int t){return t<2?Luck.weights[t]:t==9?sky:t>=6?festival:gear;}
 static String percent(int value){if(captions[value]!=null)return captions[value];return captions[value]=java.math.BigDecimal.valueOf(value,2).stripTrailingZeros().toPlainString()+"%";}
 static boolean valid(int mode,int count){return mode>=0&&mode<=19&&(mode<10||mode>13)&&(count==1||count==5||count==10);}
 static boolean cash(int mode){return mode==2||mode==3||mode>=14;}
 static int payment(int mode,int count){return !valid(mode,count)?-1:cash(mode)?price(type(mode),count):count*tickets(type(mode));}
 static String charge(int mode,int count){return payment(mode,count)+(cash(mode)?" xu":" vé");}
 static int quoted(ServerPlayer p,int mode,int count,int event,int now,String token,int cost){
  if(!valid(mode,count)||payment(mode,count)!=cost||!token.matches("[0-9a-f]{32}"))return 0;
  try{
   var last=PactActionReceipt.get(p,PactActionReceipt.ORBIT);
   if(last!=null&&last.token().equals(token)){
    if(last.kind()!=mode||last.amount()!=count||last.cost()!=cost)return 0;
    Isekai.say(p,PactActionReceipt.label(last));PactStatus.send(p,true);return 1;
   }
  }catch(RuntimeException bad){Isekai.say(p,PactActionReceipt.WAIT);return 0;}
  if(!PactStore.consumeOffer(p,token)){Isekai.say(p,"§eBáo giá vòng quay đã đổi; chưa trừ xu/vé.");PactStatus.send(p,true);return 0;}
  return start(p,mode,count,event,now,token);
 }
 static int start(ServerPlayer p,int mode,int count,int quoted,int now){return start(p,mode,count,quoted,now,PactStoreReceipt.token());}
 static int start(ServerPlayer p,int mode,int count,int quoted,int now,String token){
  if(!valid(mode,count))return 0;
  int t=type(mode);
  var b=bag(p);
  if(get(b,"orbitN")!=0){Isekai.say(p,"§eĐang quay • vui lòng đợi kết quả.");return 0;}
  if(!PactActionReceipt.available(p,PactActionReceipt.ORBIT)){Isekai.say(p,PactActionReceipt.WAIT);return 0;}
  if(t>=6&&t<=8&&(quoted!=slot(now)||event(now)!=t)){Isekai.say(p,"§eSự kiện đã đổi • mở lại VQMM.");return 0;}
  if(t>=4&&get(b,"stash")+count>200){Isekai.say(p,"§eHãy nhận trang bị trong VQMM trước.");return 0;}
  String key=Luck.key[Math.min(t,1)];
  if(mode==2||mode==3||mode>=14){
   if(!Shop14.pay(p,price(t,count)))return 0;
  }else{
   if(get(b,key)<count*tickets(t)){Isekai.say(p,"§eCần "+count*tickets(t)+" "+Luck.name[Math.min(t,1)]);return 0;}
   add(b,key,-count*tickets(t));
  }
  for(int i=0;i<count;i++)put(b,"orbitR"+i,Luck.rng.nextInt(t<2?100:10000));
  put(b,"orbitVersion",372);put(b,"orbitBase",floor(t));put(b,"orbitT",t);put(b,"orbitN",count);put(b,"orbitEnd",now+5);put(b,"orbitShow",0);
  var receipt=new PactActionReceipt.Entry(token,mode,count,payment(mode,count),System.currentTimeMillis(),PactActionReceipt.Stage.PAID,
   names[t]+" ×"+count+" • −"+charge(mode,count));
  if(!PactActionReceipt.persist(p,PactActionReceipt.ORBIT,receipt)){Isekai.say(p,PactActionReceipt.WAIT);PactStatus.send(p,true);return 0;}
  PactStatus.send(p,true);
  Isekai.say(p,"§b✦ "+names[t]+" ×"+count+" • Đang quay…");
  return 1;
 }
 static String profile(ServerPlayer p){
  var b=bag(p);int now=Star.now();
  return now+","+get(b,"orbitEnd")+","+get(b,"orbitN")+","+get(b,"orbitT")+","+get(b,"orbitShow")+","+get(b,"orbitGrade")+","+get(b,"stash")+","+str(b,"orbitBest");
 }
 static int collect(ServerPlayer p){
  var b=bag(p);int n=get(b,"stash"),m=n;
  while(n>0){
   int pos=Realm.slot(p);if(pos<0)break;
   int code=get(b,"drop36"+n);
   // Old saves use ten grades per item. New entries are outside that range.
   var item=code>=1000?Bazaar.item((code-1000)/16,(code-1000)%16):Bazaar.item((code-1)/10,1+(code-1)%10);
   if(item==null||item.m_41619_())break;
   Realm.deliver(p,pos,item);put(b,"stash",--n);
  }
  if(m>n){
   try{PactCosmeticReceiptStore.flush(p);PactActionReceipt.verifyInventory(p);}
   catch(java.io.IOException|RuntimeException bad){Isekai.say(p,PactActionReceipt.WAIT);PactStatus.send(p,true);return 0;}
  }
  if(m>n||n>0)Isekai.say(p,"§bĐã nhận "+(m-n)+" món • còn "+n+" trong VQMM.");
  PactStatus.send(p,true);return m-n;
 }
 static int draw(int t,int roll){return Luck.pick(odds(t),roll);}
 static final Map<ServerPlayer,Long> lastVerify=new WeakHashMap<>();
 static boolean verifyGate(ServerPlayer p){
  long now=System.nanoTime();Long previous=lastVerify.get(p);
  if(previous!=null&&now-previous<5_000_000_000L)return false;
  lastVerify.put(p,now);return true;
 }
 static void tick(ServerPlayer p,int now){
  var b=bag(p);int q=get(b,"orbitN");
  if(q==0){
   if(p.f_19797_%100!=0)return;
   try{var pending=PactActionReceipt.get(p,PactActionReceipt.ORBIT);
    if(pending!=null&&pending.stage()==PactActionReceipt.Stage.COMMITTED&&verifyGate(p))
     {if(PactActionReceipt.settle(p,PactActionReceipt.ORBIT,pending))lastVerify.remove(p);}
   }catch(RuntimeException ignored){/* corrupted state: no new payment */}
   return;
  }
  int left=get(b,"orbitEnd")-now;
  if(left>0){
   if(p.f_8906_!=null)Isekai.cmd(p,"playsound minecraft:block.note_block.chime player @s ~ ~ ~ 0.4 "+(1.8-left*.2));
   return;
  }
  if(!verifyGate(p))return;
  PactActionReceipt.Entry receipt;
  try{
   receipt=PactActionReceipt.get(p,PactActionReceipt.ORBIT);
   if(receipt==null){
    int oldType=get(b,"orbitT");
    if(!valid(oldType,q))return;
    receipt=new PactActionReceipt.Entry(PactStoreReceipt.token(),oldType,q,0,System.currentTimeMillis(),PactActionReceipt.Stage.PAID,
      names[oldType]+" ×"+q+" • lượt cũ, chưa có dữ liệu chi phí");
   }
   if(receipt.stage()!=PactActionReceipt.Stage.PAID||receipt.amount()!=q||type(receipt.kind())!=get(b,"orbitT")||
       !PactActionReceipt.persist(p,PactActionReceipt.ORBIT,receipt))return;
  }catch(RuntimeException broken){return;}
  lastVerify.remove(p);
  int t=get(b,"orbitT"),best=-1;String highlight="";
  var summary=new StringJoiner(" • ");
  for(int i=0;i<q;i++){
   int roll=get(b,"orbitR"+i),hit;
   String label;
   if(t<2){
    add(b,Luck.key[t],1);
    hit=Luck.spin(b,t,roll);
    if(hit==0)credit(p,40);
    if(hit==1)Dawn.give(p,6);
    label=Luck.wheel[hit];
   }else{
    // Finish already paid 3.7.0 orders with the original base probabilities.
    boolean legacy=get(b,"orbitVersion")<371;
    hit=legacy?Luck.pick(t>=6?new int[]{20,24,20,15,11,6,3,1}:new int[]{30,25,18,12,8,4,2,1},roll):draw(t,roll);
    int[] pool=(get(b,"orbitVersion")>=372?pools:oldPools)[t-4];int id=pool[Luck.rng.nextInt(pool.length)];
    int tier=hit+Math.max(1,get(b,"orbitBase"));
    add(b,"stash",1);put(b,"drop36"+get(b,"stash"),1000+id*16+tier);
    label=TowerKit.ITEMS[id].name()+" "+PactGearDetail.roman(tier);
    add(b,"total",1);
    String bonus=switch(get(b,"total")%30){case 5->"wood";case 10->"gold";case 20->"silver";case 0->"star";default->"";};
    if(!bonus.isEmpty())add(b,bonus,1);
   }
   int total=get(b,"total"),h=get(b,"history");
   String line="#"+total+" "+names[t]+" • "+label+Luck.bonus(total);
   put(b,"event"+h,line);put(b,"history",(h+1)%24);
   Dawn.record(p,line);summary.add(label+Luck.bonus(total));
   if(hit>best){best=hit;highlight=label;}
  }
  int g=rarity(t,best);
  put(b,"orbitN",0);put(b,"orbitGrade",g);put(b,"orbitBest",highlight);put(b,"orbitShow",now+4);
  var result=receipt.result(PactActionReceipt.Stage.COMMITTED,receipt.detail()+" • "+summary);
  PactActionReceipt.put(p,PactActionReceipt.ORBIT,result);
  if(!PactActionReceipt.settle(p,PactActionReceipt.ORBIT,result)){Isekai.say(p,PactActionReceipt.WAIT);PactStatus.send(p,true);return;}
  Isekai.say(p,"§6"+grade[g]+" §f• "+summary);
  if(p.f_8906_!=null){
   String fx=new String[]{"happy_villager","wax_on","enchant","end_rod","firework","totem_of_undying"}[g];
   Isekai.cmd(p,"particle minecraft:"+fx+" ~ ~1 ~ .55 .65 .55 .08 "+(6+g*g*3)+" normal @s");
   Isekai.cmd(p,"playsound minecraft:"+(g>=4?"ui.toast.challenge_complete":g>=2?"entity.player.levelup":"entity.experience_orb.pickup")+" player @s ~ ~ ~ 0.65 "+(1+g*.13));
  }
  if(t>=4&&best>=0&&best+Math.max(1,get(b,"orbitBase"))>=5)PactGearCombat.reveal(p,best+Math.max(1,get(b,"orbitBase")));
  if(t>=4&&Star.free(p)&&p.f_36096_==p.f_36095_)collect(p);
  else PactStatus.send(p,true);
 }
}
