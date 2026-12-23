package vn.isekai;
import com.mojang.authlib.GameProfile;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;
@Mod.EventBusSubscriber(modid="isekai")
public final class EquipmentForgeCheck {
 @SubscribeEvent public static void run(ServerStartedEvent event){
  try{
   var p=new ServerPlayer(event.getServer(),event.getServer().m_129783_(),new GameProfile(UUID.randomUUID(),"EqProbe"));
   var x=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:diamond_boots")));
   if(x.m_41619_()||x.m_41776_()<=0)throw new AssertionError("empty native equipment fixture: "+x.m_41720_());
   x.m_41784_().m_128405_("Damage",13);x.m_41714_(Component.m_237113_("Giày thử Mầm xanh rất dài: không được cắt tên món trang bị khi bấm để xem toàn bộ chỉ số"));
   x.m_41784_().m_128405_("ikRelic",1);x.m_41784_().m_128405_("ikTier",2);
   p.m_150109_().m_6836_(36,x);
   if(p.m_150109_().m_8020_(36)!=x||p.m_6168_().iterator().next()!=x)throw new AssertionError("fixture did not equip boots");
   PactStatus.watch(p,8);
   String[] payload=PactStatus.summary(p).substring(1).split("\n",-1);
   var detail=PactGearDetail.detail(payload,2);
   int expected=Math.max(0,x.m_41776_()-13);
   if(detail==null||!detail.name().equals(x.m_41786_().getString())||
    detail.lines().stream().noneMatch(s->s.equals("Độ hiếm: Tinh xảo II (II/X)"))||
    detail.lines().stream().noneMatch(s->s.equals("Độ bền: "+expected+"/"+x.m_41776_()+" ("+(100L*expected/x.m_41776_())+"%)"))||
    detail.lines().stream().noneMatch(s->s.equals("Giáp: +3")))
    throw new AssertionError("invalid equipped item metadata "+detail);
   for(int kind=0;kind<2;kind++)for(int r=1;r<=(kind==0?12:10);r++){
    var item=kind==0?TowerKit.make(new Stage(java.math.BigInteger.ONE,false,false),1,r):new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:diamond_boots")));
    if(kind==1){item.m_41784_().m_128405_("ikRelic",1);item.m_41784_().m_128405_("ikTier",r);}
    PactGearAffixes.ensure(item);
    var oldLore=new net.minecraft.nbt.ListTag();
    oldLore.add(net.minecraft.nbt.StringTag.m_129297_("{\"text\":\"✦ Cấp hiếm · Bậc "+r+"/"+(kind==0?12:10)+"\"}"));
    oldLore.add(net.minecraft.nbt.StringTag.m_129297_("{\"text\":\"Alt + V  /  Trang bị\"}"));
    item.m_41784_().m_128469_("display");item.m_41784_().m_128365_("display",item.m_41784_().m_128469_("display"));
    item.m_41784_().m_128469_("display").m_128365_("Lore",oldLore);
    var before=item.m_41783_().m_6426_();
    String[] profile=new String[30];java.util.Arrays.fill(profile,"");
    profile[29]=PactStatus.gearDetails(kind==0?0:2,item,"");
    var d=PactGearDetail.detail(profile,kind==0?0:2);
    if(d==null||PactGearDetail.rarity(d)!=r||PactGearAffixes.grade(item)!=r||!before.equals(item.m_41783_()))
     throw new AssertionError("Roman live gear tier/NBT changed "+kind+"/"+r);
    if(d.lines().stream().anyMatch(q->q.contains("Alt + V")||q.matches(".*Bậc [0-9]+/(10|12).*")))
     throw new AssertionError("stale old lore in live profile "+d);
   }
   System.out.println("ROMAN GEAR FORGE PASS 22 TIERS EXACT NBT OLD LORE");
   System.out.println("EQUIPMENT DETAIL FORGE PASS");
  }catch(Throwable t){t.printStackTrace();System.out.println("EQUIPMENT DETAIL FORGE FAIL");}
 }
}
