package vn.isekai;
import java.util.List;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;

/** Actual native board inventory and processing, not just recipe arithmetic. */
final class GearCuttingForgeCheck {
 static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static int leatherDrops(net.minecraft.server.level.ServerLevel level,BlockPos pos){return level.m_6443_(ItemEntity.class,new AABB(pos).m_82400_(2),e->PactGearAffixes.id(e.m_32055_()).equals("minecraft:leather")).stream().mapToInt(e->e.m_32055_().m_41613_()).sum();}
 static void run(MinecraftServer server){
  var level=server.m_129783_();var spawn=level.m_220360_();
  var pos=new BlockPos(spawn.m_123341_()+10,318,spawn.m_123343_()+10);var below=pos.m_7495_();
  var old=level.m_8055_(pos);var support=level.m_8055_(below);
  require(old.m_60795_()&&support.m_60795_(),"isolated test air space");
  var stone=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft:stone"));
  var boardBlock=ModBlocks.CUTTING_BOARD.get();
  try{
   require(level.m_7731_(below,stone.m_49966_(),3)&&level.m_7731_(pos,boardBlock.m_49966_(),3),"actual board placement");
   var board=(CuttingBoardBlockEntity)level.m_7702_(pos);require(board!=null,"real board entity");
   var p=new ServerPlayer(server,level,new GameProfile(UUID.randomUUID(),"GearCuttingAudit")){
    @Override public void m_213846_(net.minecraft.network.chat.Component c){}
    @Override public void m_5661_(net.minecraft.network.chat.Component c,boolean overlay){}
   };
   p.f_8906_=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND){
    @Override public void m_129512_(net.minecraft.network.protocol.Packet<?> packet){}
   },p);
   int errors=0;
   for(String kind:List.of("ordinary-auto","ordinary-hand","paid-auto","paid-hand","locked-auto","locked-hand")){
    var armor=new ItemStack(Economy.item("minecraft:leather_helmet"));PactGearAffixes.ensure(armor);
    if(kind.startsWith("paid")){PactAwake.put(armor,"L",7);PactAwake.put(armor,"O",1);PactAwake.put(armor,"G",2);PactAwake.put(armor,"Q",3);}
    if(kind.startsWith("locked"))Dawn.put(armor,"Lock",1);
    require(PactGearIdentity.protectRepair(armor)==!kind.startsWith("ordinary"),"classification "+kind);
    require(board.addItem(armor).m_41619_()&&!board.isEmpty(),"actual board insertion "+kind);
    var before=board.getStoredItem().m_41777_();var shears=new ItemStack(Economy.item("minecraft:shears"));int beforeDrops=leatherDrops(level,pos);
    // Native automation path uses null player, same real processing entry point as hand cutting.
    boolean processed=board.processStoredItemUsingTool(shears,kind.endsWith("-hand")?p:null);
    int drops=leatherDrops(level,pos)-beforeDrops;
    boolean preserved=ItemStack.m_41728_(before,board.getStoredItem());
    System.out.println("GEAR CUTTING "+kind+" processed="+processed+" stored="+!board.isEmpty()+" exact="+preserved+" leather="+drops+" tool damage="+shears.m_41773_());
    if(kind.startsWith("ordinary"))require(processed&&board.isEmpty()&&drops==1&&shears.m_41773_()==1,"ordinary native leather salvage");
    else{
     if(processed||!preserved||drops!=0||shears.m_41773_()!=0)errors++;
     if(!board.isEmpty())require(ItemStack.m_41728_(before,board.removeItem()),"blocked gear can be retrieved unchanged");
    }
   }
   require(errors==0,"protected native board gear destroyed "+errors+"/4");
   System.out.println("GEAR CUTTING PRESERVATION FORGE PASS");
  }finally{
   for(var e:level.m_6443_(ItemEntity.class,new AABB(pos).m_82400_(2),e->PactGearAffixes.id(e.m_32055_()).equals("minecraft:leather")))e.m_146870_();
   level.m_7731_(pos,old,3);level.m_7731_(below,support,3);
  }
 }
}
