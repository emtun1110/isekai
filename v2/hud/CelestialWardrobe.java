package vn.isekai;

import java.util.*;
import java.io.*;
import java.nio.file.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cosmetics by registry ID on this client only. Never send commands to the server. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT)
public final class CelestialWardrobe {
 static final Set<String> EXTRA=Set.of("axe","battlestaff","claws","dagger","gauntlet","heavy_special","launcher","mace","shredder","sickle","skillet","sword","trident","wand");
 private static final Path FILE=Path.of("config","isekai-celestial.properties");
 private static final Map<String,Integer> choices=new HashMap<>();
 static {
  if(Files.isRegularFile(FILE))try(var in=Files.newInputStream(FILE)){
   var p=new Properties();p.load(in);
   for(String id:p.stringPropertyNames())try{
    int n=Integer.parseInt(p.getProperty(id));
    if(n>=0&&n<288&&EXTRA.contains(CelestialForge.category(id)))choices.put(id,n);
   }catch(NumberFormatException ignored){}
  }catch(IOException|IllegalArgumentException ex){System.err.println("ISEKAI: "+ex);}
 }
 static int style(String id){return choices.getOrDefault(id,-1);}
 static void set(String id,int n){if(n<0)choices.remove(id);else choices.put(id,n);}
 static boolean active(){return !choices.isEmpty();}
 private static int message(String s){
  var player=Minecraft.m_91087_().f_91074_;
  if(player!=null)player.m_5661_(Component.m_237113_(s),false);
  return 1;
 }
 private static int select(int n){
  var player=Minecraft.m_91087_().f_91074_;if(player==null)return 0;
  ItemStack item=player.m_21205_();String id=PactGearIdentity.key(item);
  if(!EXTRA.contains(CelestialForge.category(id))||item.m_41613_()!=1||PactGearIdentity.tower(item)>0||
      PactGearIdentity.invalidTower(item)||PactGearIdentity.specialArtifact(item)||PactGearModelClient.customized(item))
   return message("Hãy cầm một món thuộc 14 nhóm mở rộng, chưa tùy biến.");
  int old=style(id);set(id,n);
  try{
   Files.createDirectories(FILE.getParent());var t=Files.createTempFile(FILE.getParent(),"celestial-",".tmp");
   try{
    var p=new Properties();choices.forEach((k,v)->p.setProperty(k,v.toString()));
    try(var out=Files.newOutputStream(t)){p.store(out,"ISEKAI cosmetic preferences only");}
    try{Files.move(t,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
    catch(AtomicMoveNotSupportedException ex){Files.move(t,FILE,StandardCopyOption.REPLACE_EXISTING);}
   }finally{Files.deleteIfExists(t);}
  }catch(IOException ex){set(id,old);return message("Không lưu được ngoại hình. Đã giữ thiết lập cũ.");}
  return message(id+" · "+(n<0?"Mẫu gốc":CelestialForge.DESIGNS.get(n/12)+" · "+CelestialForge.TIERS.get(n%12)+" (chỉ ngoại hình)"));
 }
 @SubscribeEvent public static void commands(RegisterClientCommandsEvent event){
  event.getDispatcher().register(Commands.m_82127_("celestial")
   .executes(c->message("Cầm món đồ · /celestial style <mẫu 1–24> <bậc hình ảnh 1–12> · /celestial reset để khôi phục loại đồ này"))
   .then(Commands.m_82127_("reset").executes(c->select(-1)))
   .then(Commands.m_82127_("style").then(Commands.m_82129_("design",IntegerArgumentType.integer(1,24))
    .then(Commands.m_82129_("tier",IntegerArgumentType.integer(1,12)).executes(c->select(
     (IntegerArgumentType.getInteger(c,"design")-1)*12+IntegerArgumentType.getInteger(c,"tier")-1))))));
 }
}
