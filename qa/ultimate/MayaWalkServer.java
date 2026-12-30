package vn.isekai;

import java.util.*;
import java.nio.file.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Isolated generated village; only the initial placement/tool is synthetic.
 * All journey movement thereafter is actual client input and server physics. */
@Mod.EventBusSubscriber(modid="isekai")
public final class MayaWalkServer {
 static final int[] route={4,5,8,6};
 static ServerPlayer player,owner;static UUID workOwner;static int timer,progress;
 static final boolean DUO=Boolean.getBoolean("isekai.ultimateWalkDuo");
 static double distance,lastX,lastZ;
 static boolean finished;
 record Cell(int x,int z){}
 static final int[][] direction={{1,0},{-1,0},{0,1},{0,-1}};
 static boolean at(Cell c,int site){var d=PactEstate.DEST[site];return Math.hypot(c.x-d[0],c.z-PactVale.Z-d[1])<=1.4;}
 static List<Cell> path(ServerLevel l,Cell start,int site){
  var queue=new ArrayDeque<Cell>();var back=new HashMap<Cell,Cell>();queue.add(start);back.put(start,start);
  Cell goal=null;
  while(!queue.isEmpty()){
   var c=queue.removeFirst();if(at(c,site)){goal=c;break;}
   for(var d:direction){
    var n=new Cell(c.x+d[0],c.z+d[1]);
    if(n.x<-31||n.x>30||n.z<-127||n.z>-66||back.containsKey(n)||!Retreat.safe(l,n.x,286,n.z))continue;
    back.put(n,c);queue.add(n);
   }
  }
  if(goal==null)throw new AssertionError("no physical village route site "+site);
  var out=new ArrayList<Cell>();for(var c=goal;!c.equals(start);c=back.get(c))out.add(c);
  Collections.reverse(out);return out;
 }
 static ServerLevel village(net.minecraft.server.MinecraftServer s){
  for(var l:s.m_129785_())if(Isekai.dim(l).equals("isekai:maydao"))return l;
  throw new AssertionError("missing Maya dimension");
 }
 static void setup(ServerPlayer p)throws Exception{
  var l=village(p.m_20194_());
  var design=new PactVale();
  for(int x=-2;x<=1;x++)for(int z=-8;z<=-5;z++)l.m_6325_(x,z);
  for(int i=0;i<16;i++)if(!design.install(l,i))throw new AssertionError("village collision "+i);
  var bloom=new PactBloom(Pact.world(p),Isekai.id(p).toString());Realm.put(bloom.w,"vale",33);
  Cell start=new Cell(-5,PactVale.Z);
  if(!Retreat.safe(l,start.x,286,start.z))throw new AssertionError("initial market position");
  var routeRows=new ArrayList<String>();
  Cell from=start;
  for(int dest:route){
   var segment=path(l,from,dest);
   for(var c:segment)routeRows.add(c.x+" "+c.z);
   if(!segment.isEmpty())from=segment.get(segment.size()-1);
  }
  if(routeRows.size()<20)throw new AssertionError("route too short");
  p.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
  p.m_8999_(l,start.x+.5,286,start.z+.5,0,0);
  if(DUO){
   if(!Retreat.safe(l,start.x+1,286,start.z))throw new AssertionError("owner initial market position");
   owner.m_143403_(net.minecraft.world.level.GameType.SURVIVAL);
   owner.m_8999_(l,start.x+1.5,286,start.z+.5,0,0);
  }
  p.m_21008_(InteractionHand.MAIN_HAND,new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft","water_bucket"))));
  lastX=p.m_20185_();lastZ=p.m_20189_();
  Files.write(Path.of("walk-plan.tsv"),routeRows);
  System.out.println("MAYA WALK PLACED actual village, "+routeRows.size()+" physical steps; no further position changes");
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END||finished||!Boolean.getBoolean("isekai.ultimateWalkServer"))return;
  var s=e.getServer();
  if(player==null){
   if(s.m_6846_().m_11314_().size()!=(DUO?2:1)||++timer<180)return;
   owner=s.m_6846_().m_11255_("ShieldQA");player=DUO?s.m_6846_().m_11255_("OtherQA"):owner;
   if(owner==null||player==null)throw new AssertionError("expected actual clients");
   workOwner=Isekai.id(owner);setup(player);timer=0;return;
  }
  if(++timer>12000)throw new AssertionError("walking timeout");
  var p=player;
  if(!p.m_6084_()||p.m_284548_()!=village(s))
   throw new AssertionError("player left village");
  double x=p.m_20185_(),z=p.m_20189_(),delta=Math.hypot(x-lastX,z-lastZ);
  if(delta>3)throw new AssertionError("unexpected position jump "+delta);
  distance+=delta;lastX=x;lastZ=z;
  if(progress==0){
   if(!PactMayaWork.at(p,4))return;
   if(!PactMayaWork.start(owner,0,null).startsWith("Đã nhận"))throw new AssertionError("market start");
   if(DUO&&!PactMayaWork.permission(owner,Isekai.id(p),true,PactMayaWork.get(owner,workOwner)).startsWith("Đã cấp"))
    throw new AssertionError("actual owner granted helper");
   progress=1;
  }
  var plan=PactMayaWork.get(p,workOwner);
  if(plan!=null&&!plan.complete()&&PactMayaWork.at(p,plan.site())){
   String result=PactMayaWork.step(p,workOwner,plan);
   if(!result.startsWith("Đã góp")&&!result.startsWith("Hoàn thành"))throw new AssertionError(result);
   System.out.println("MAYA WALK SITE "+plan.site()+" actual pos="+x+","+z+" distance="+distance);
   if(plan.progress()==3){
    if(distance<20||!PactMayaWork.finished(p,workOwner))throw new AssertionError("not physical route");
    if(DUO){
     if(s.m_6846_().m_11259_(workOwner)!=null||!PactMayaWork.get(p,workOwner).contributors().stream().allMatch(id->id.equals(Isekai.id(p))))
      throw new AssertionError("owner must disconnect and helper must finish");
     System.out.println("MAYA WALK OWNER OFFLINE actual second client completed owner's authorized work");
    }
    var actors=PactEstate.actors.entrySet().stream().filter(entry->entry.getKey().matches("n[0-9]+")).toList();
    if(actors.isEmpty()||actors.stream().map(entry->entry.getValue().m_20148_()).distinct().count()!=actors.size()||
       actors.stream().anyMatch(entry->Math.hypot(entry.getValue().m_20185_()-p.m_20185_(),entry.getValue().m_20189_()-p.m_20189_())>PactNpcActors.VIEW_RADIUS+5))
     throw new AssertionError("nearby unique residents not retained");
    System.out.println("MAYA WALK RESIDENTS "+actors.size()+" local, actual positions; "+PactNpcActors.board(p,2));
    finished=true;System.out.println("MAYA WALK PASS four sites; no further position changes; distance="+distance);
   }
  }
 }
}
