package vn.isekai;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sparse, dimension-local placement provenance. No change to the block, drops or tools. */
@Mod.EventBusSubscriber(modid="isekai")
public final class PactOreProvenance {
 private PactOreProvenance(){}
 // One SavedData shard per 64x64 column region. No global eviction or arbitrary cap
 // that would forget provenance; each shard has a physical maximum of unique positions.
 static final class Region extends SavedData {
  final int x,z;
  final Set<Long> placed=new HashSet<>();
  Region(int x,int z,CompoundTag nbt){
   this.x=x;this.z=z;
   for(long p:nbt.m_128467_("placed"))if(contains(BlockPos.m_122022_(p)))placed.add(p);
  }
  boolean contains(BlockPos p){return (p.m_123341_()>>6)==x&&(p.m_123343_()>>6)==z;}
  @Override public CompoundTag m_7176_(CompoundTag t){
   t.m_128388_("placed",placed.stream().mapToLong(Long::longValue).sorted().toArray());
   return t;
  }
 }
 static boolean ore(BlockState s){return s.m_204336_(Tags.Blocks.ORES);}
 static Region region(ServerLevel l,BlockPos p,boolean create){
  int x=p.m_123341_()>>6,z=p.m_123343_()>>6;
  String name="isekai_ore_placement_v1_"+x+"_"+z;
  var storage=l.m_8895_();
  var reader=(java.util.function.Function<CompoundTag,Region>)(n->new Region(x,z,n));
  return create?storage.m_164861_(reader,()->new Region(x,z,new CompoundTag()),name):storage.m_164858_(reader,name);
 }
 static boolean isPlaced(ServerLevel l,BlockPos p){
  var r=region(l,p,false);return r!=null&&r.placed.contains(p.m_121878_());
 }
 static void set(ServerLevel l,BlockPos p,boolean placed){
  var r=region(l,p,placed);if(r!=null&&(placed?r.placed.add(p.m_121878_()):r.placed.remove(p.m_121878_())))r.m_77762_();
 }
 // BreakEvent runs before the actual block removal. Keep the mark until a later
 // successful mutation is observed so cancellation cannot wash provenance.
 private static final Map<ServerLevel,Set<BlockPos>> pending=new WeakHashMap<>();
 static boolean naturalBreak(BlockEvent.BreakEvent e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l))return false;
  if(!isPlaced(l,e.getPos()))return true;
  pending.computeIfAbsent(l,k->new HashSet<>()).add(e.getPos().m_7949_());
  return false;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void markOrePlacement(BlockEvent.EntityPlaceEvent e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l))return;
  if(e instanceof BlockEvent.EntityMultiPlaceEvent multi){
   for(var snap:multi.getReplacedBlockSnapshots()){
    boolean placed=ore(snap.getCurrentBlock());
    if(placed||ore(snap.getReplacedBlock()))set(l,snap.getPos(),placed);
   }
  }else{
   boolean placed=ore(e.getPlacedBlock());
   if(placed||ore(e.getBlockSnapshot().getReplacedBlock()))set(l,e.getPos(),placed);
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void markOreExplosion(ExplosionEvent.Detonate e){
  if(!(e.getLevel() instanceof ServerLevel l))return;
  for(var p:e.getAffectedBlocks())if(ore(l.m_8055_(p))&&isPlaced(l,p))pending.computeIfAbsent(l,k->new HashSet<>()).add(p.m_7949_());
 }
 // Piston moves do not produce EntityPlaceEvent. Transfer each source mark
 // to the destination only when the post-event moving block verifies actual movement.
 private record Move(BlockPos from,BlockPos to,BlockState state,boolean placed){}
 private static final Map<ServerLevel,Map<BlockPos,List<Move>>> pistons=new WeakHashMap<>();
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void orePistonPre(PistonEvent.Pre e){
  if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l))return;
  var resolver=e.getStructureHelper();if(resolver==null||!resolver.m_60422_())return;
  var moves=new ArrayList<Move>();
  for(var pos:resolver.m_60436_()){
   var state=l.m_8055_(pos);if(ore(state))moves.add(new Move(pos.m_7949_(),pos.m_121945_(resolver.m_155942_()),state,isPlaced(l,pos)));
  }
  if(!moves.isEmpty())pistons.computeIfAbsent(l,k->new HashMap<>()).put(e.getPos().m_7949_(),moves);
 }
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void orePistonPost(PistonEvent.Post e){
  if(!(e.getLevel() instanceof ServerLevel l))return;
  var byPos=pistons.get(l);if(byPos==null)return;
  var moves=byPos.remove(e.getPos());if(moves==null)return;
  var applied=new ArrayList<Move>();
  for(var m:moves){
   var be=l.m_7702_(m.to());
   if(be instanceof PistonMovingBlockEntity moving&&moving.m_60400_().equals(m.state()))applied.add(m);
  }
  for(var m:applied)set(l,m.from(),false);
  for(var m:applied)set(l,m.to(),m.placed());
 }
 @SubscribeEvent
 public static void oreProvenanceTick(TickEvent.LevelTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l))return;
  var checks=pending.remove(l);
  if(checks!=null)for(var p:checks){
   // A moving piston is a transient state; retain transferred provenance.
   if(!ore(l.m_8055_(p))&&!(l.m_7702_(p) instanceof PistonMovingBlockEntity))set(l,p,false);
  }
  pistons.remove(l); // canceled pre-events never accumulate
 }
}
