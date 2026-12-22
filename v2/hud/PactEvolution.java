package vn.isekai;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Milestones use the migrated story record. Choices are per kit, never per hotbar. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactEvolution {
 static final int[] GATE={600,700,800,850,900};
 enum Role {ASSAULT,GUARD,AID}
 static Role role(int k){
  return switch(k){
   case 0,8,12,20,30 -> Role.GUARD;
   case 4,5,18,19,21,22,23,28,29 -> Role.AID;
   default -> Role.ASSAULT;
  };
 }
 static final class State {
  final int kit;
  long combo,boost,shield,evade,echo,echoFrom;
  State(int k){kit=k;}
 }
 static final Map<ServerPlayer,State> sessions=new WeakHashMap<>();
 static long clock(ServerPlayer p){return p.m_20194_().m_129783_().m_46467_();}
 static String record(int kit){return "evo020.best."+kit;}
 // Import a pre-4 story record once. A new kit earns its own best on a credited clear.
 static int floor(ServerPlayer p){
  var k=PactJobCombat.kit(p);
  if(k==null)return 0;
  int cap=Math.min(1000,PactAwake.floor(p));
  if(cap>=500&&Pact.n(p,"evo020.imported")==0){
   Pact.set(p,record(k.id()),Pact.n(p,"skyEpoch")>=1?cap:500);
   Pact.set(p,"evo020.imported",1);
  }
  return Math.min(cap,Pact.n(p,record(k.id())));
 }
 static void credit(ServerPlayer p,Stage stage){
  if(stage.n<500||stage.n>1000||PactHeritage.active(stage))return;
  var k=PactJobCombat.kit(p);
  if(k==null)return;
  int prior=floor(p);
  int reached=Math.min(PactAwake.floor(p),stage.n);
  if(reached>prior)Pact.set(p,record(k.id()),reached);
 }
 static String key(int kit){return "evo020.path."+kit;}
 static int path(ServerPlayer p,int kit){return Pact.n(p,key(kit));}
 static State state(ServerPlayer p,int kit){
  var s=sessions.get(p);
  if(s==null||s.kit!=kit){s=new State(kit);sessions.put(p,s);}
  return s;
 }
 static void clear(ServerPlayer p){sessions.remove(p);}
 static void tick(ServerPlayer p){
  var s=sessions.get(p);
  if(s==null)return;
  var k=PactJobCombat.kit(p);
  if(k==null||k.id()!=s.kit||!p.m_6084_()){clear(p);return;}
  if(s.echo>clock(p)&&!PactShadowVeil.active(p)&&clock(p)%3==0)PactShadowDash.particle(p,p.m_20182_(),false,3);
 }
 static int choose(ServerPlayer p,int expected,int pick){
  var k=PactJobCombat.kit(p);
  if(k==null||k.id()!=expected||pick<1||pick>2||floor(p)<650||!Pact.idle(p)||!PactJobCombat.canCast(p))return 0;
  Pact.set(p,key(expected),pick);clear(p);
  return 1;
 }
 static String passive(int k){return switch(role(k)){
  case GUARD -> "Giảm 4% sát thương quái";
  case AID -> "Hồi 1 HP khi dùng chiêu 1";
  default -> "+4% sát thương lên quái";
 };}
 static void panel(ServerPlayer p,PactJobSkills.Kit k,StringBuilder out){
  int f=floor(p),b=path(p,k.id());
  out.append("\nevo ").append(k.id()).append(" 0\tTiến hóa • ").append(k.name()).append(" • T").append(f).append("/1000");
  String[] rows={"Thức tỉnh II • "+k.name(),passive(k.id()),"Chiêu 1 • Dấu cộng hưởng",
   "Chọn nhánh • "+(b==1?"Công":b==2?"Hỗ trợ":"Chưa chọn"),"Chiêu 2 • Liên kết",
   b==0?"Chọn nhánh để tiến hóa":b==1?"Công • +6% thay +3%":"Hỗ trợ • Hồi 2 thay 1 HP",
   "Chiêu 3 • Làm chậm nhóm","Chiêu 4 • Thủ thế","Tuyệt kỹ • Bùng nổ",
   "Giảm 35% đòn khi ≤30% HP • 60s",k.id()==26?"Thần Ảnh":"Khởi Nguyên • "+k.name()};
  for(int i=0;i<rows.length;i++){
   int gate=500+50*i;
   out.append("\nevo ").append(k.id()).append(" 0\t").append(f>=gate?"✓ ":"Khóa ").append("T").append(gate).append(" • ").append(rows[i]);
   if(i==3&&f>=650)for(int pick=1;pick<=2;pick++)
    out.append("\nevo ").append(k.id()).append(" ").append(pick).append("\t").append(b==pick?"● ":"Chọn ").append(pick==1?"Công • +3% lực PvE":"Hỗ trợ • Chiêu 2 hồi 1 HP nhóm");
  }
 }
 static void detail(ServerPlayer p,int i,List<String> rows){
  var k=PactJobCombat.kit(p);
  int f=floor(p);
  String effect=switch(i){
   case 0 -> "Dấu 6s, +6% lực PvE trong 3s";
   case 1 -> "Tiêu dấu chiêu 1 để hồi 2 HP";
   case 2 -> "Chậm tối đa 4 quái trong 5 ô, 2s";
   case 3 -> "Giảm 20% sát thương quái 3s";
   default -> "HP ≤50% hoặc có dấu: +6% lực 8s, thủ 5s";
  };
  if(i==0&&Pact.n(p,"variant020."+k.id())==1)effect=effect.replace("6s","8s");
  rows.add("Gốc → T"+GATE[i]+" • "+effect+(f<GATE[i]?" • Thiếu "+(GATE[i]-f)+" tầng":" • Đã mở"));
  if(k.id()==26&&i==2){
   rows.add("T500 +1 ô (tối đa 10) • T600 tàn ảnh • T700 lướt lại 1 lần trong 3s, tốn mana theo bậc");
   rows.add("T800 +15% lực lướt • T900 né quái 0,4s • T1000 Thần Ảnh");
  }
 }
 static void heal(ServerPlayer q){
  if(!q.m_6084_()||PactRescue.fallen(q))return;
  float missing=q.m_21233_()-q.m_21223_();
  if(missing>0)PactAscent.drain(q,Math.min(1f,missing));
 }
 static void support(ServerPlayer p,int amount){
  var r=PactEncounter.room(p);
  List<ServerPlayer> allies=r==null?(Pact.team(p,false).isEmpty()?List.of(p):Pact.mates(p)):
   r.party.stream().map(id->p.m_20194_().m_6846_().m_11259_(id)).filter(Objects::nonNull).filter(q->PactAscent.inRoom(q,r)).toList();
  for(var q:allies)if(q.m_284548_()==p.m_284548_()&&p.m_20280_(q)<=64)
   assist(p,q,r,amount);
 }
 static void assist(ServerPlayer p,ServerPlayer q,Isekai.Room r,int amount){
  float before=q.m_21223_();
  for(int i=0;i<amount;i++)heal(q);
  float gain=q.m_21223_()-before;
  if(gain<=0||p==q||!PactAscent.inRoom(p,r)||!PactAscent.inRoom(q,r))return;
  var run=PactAscent.runs.get(r);
  if(run==null||run.rest!=0)return;
  run.hits.add(Isekai.id(p));
  PactEncounter.stats(r,p).given+=gain;
 }
 static boolean warming(ServerPlayer p){
  var s=sessions.get(p);
  return s!=null&&s.kit==26&&s.echo>0&&clock(p)<s.echoFrom;
 }
 static boolean repeat(ServerPlayer p){
  var s=sessions.get(p);long now=clock(p);
  return s!=null&&s.kit==26&&PactJobCombat.shadow(p)&&floor(p)>=700&&now>=s.echoFrom&&now<s.echo;
 }
 static void dashStart(ServerPlayer p,boolean second){
  int f=floor(p);if(f<500)return;
  var s=state(p,26);long now=clock(p);
  s.echoFrom=0;s.echo=0;
  if(f>=900&&!second)s.evade=now+8;
 }
 static void dashFinish(ServerPlayer p,boolean second){
  if(!PactJobCombat.shadow(p)||floor(p)<700)return;
  var s=state(p,26);long now=clock(p);
  s.echoFrom=now+5;s.echo=!second?now+60:0;
 }
 // Called only after payment, never on a charge, failure or repeat press.
 static void paid(ServerPlayer p,int i){
  var k=PactJobCombat.kit(p);int f=floor(p);
  if(k==null||f<500)return;
  var s=state(p,k.id());long now=clock(p);
  if(f>=550&&i==0&&role(k.id())==Role.AID)heal(p);
  if(f>=650&&i==1&&path(p,k.id())==2)support(p,f>=750?2:1);
  if(f>=1000&&!PactShadowVeil.active(p)&&!p.m_20145_()&&k.skills().get(i).effect()!=PactJobSkills.Effect.VEIL){
   String color=String.format(Locale.ROOT,"%.2f %.2f %.2f",.25+.22*(k.id()%4),.25+.22*(k.id()/4%4),k.id()<16?.45:.95);
   Isekai.cmd(p,"particle minecraft:dust "+color+" 1.25 ~ ~1 ~ 0.55 0.7 0.55 0 28 normal");
   if(k.id()==26)Isekai.cmd(p,"particle minecraft:reverse_portal ~ ~1 ~ 0.6 0.95 0.6 0.08 36 normal");
   Isekai.bar(p,k.id()==26?"§5Thần Ảnh":"§6Khởi Nguyên • "+k.name());
  }
  if(f<GATE[i])return;
  switch(i){
   case 0 -> {s.combo=now+(Pact.n(p,"variant020."+k.id())==1?160:120);s.boost=Math.max(s.boost,now+60);}
   case 1 -> {if(s.combo>now){s.combo=0;heal(p);heal(p);}}
   case 2 -> {
    if(!PactShadowVeil.active(p))p.m_284548_().m_6443_(Mob.class,p.m_20191_().m_82400_(5),
     m->PactShadowDash.eligible(p,m)&&p.m_20280_(m)<=25&&p.m_142582_(m)).stream()
     .sorted(Comparator.comparingDouble(p::m_20280_)).limit(4).forEach(m->Pact.debuff(m,"slowness",2,0));
   }
   case 3 -> s.shield=Math.max(s.shield,now+60);
   case 4 -> {if(s.combo>now||p.m_21223_()<=p.m_21233_()/2){s.combo=0;s.boost=now+160;s.shield=now+100;}}
  }
 }
 static float scale(ServerPlayer p,boolean incoming,float amount){
  var k=PactJobCombat.kit(p);
  if(k==null||amount<=0)return amount;
  int f=floor(p);if(f<550)return amount;
  long now=clock(p);var s=state(p,k.id());
  if(!incoming){
   int attack=role(k.id())==Role.ASSAULT?4:0;
   if(f>=650&&path(p,k.id())==1)attack+=f>=750?6:3;
   if(s.boost>now)attack+=6;
   return amount*(100+attack)/100f;
  }
  if(s.evade>now)return 0;
  int guard=role(k.id())==Role.GUARD?4:0;
  if(s.shield>now)guard+=20;
  if(f>=950&&p.m_21223_()<=p.m_21233_()*.3f&&Pact.d(p).m_128454_("evo020.divine")<=now){
   Pact.d(p).m_128356_("evo020.divine",now+1200);guard+=35;
  }
  return amount*(100-guard)/100f;
 }
 @SubscribeEvent public static void hurt(LivingHurtEvent e){
  var source=e.getSource().m_7639_();
  if(source instanceof ServerPlayer p&&e.getEntity() instanceof Mob m&&PactShadowDash.eligible(p,m))
   e.setAmount(scale(p,false,e.getAmount()));
  else if(source instanceof Mob m&&e.getEntity() instanceof ServerPlayer p&&PactShadowDash.eligible(p,m))
   e.setAmount(scale(p,true,e.getAmount()));
 }
}
