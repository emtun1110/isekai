package vn.isekai;
import java.util.*;
import java.io.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
class DropIndex{
 static Map<String,List<String>> from=new HashMap<>(),to=new HashMap<>();
 static{try(var r=new BufferedReader(new InputStreamReader(DropIndex.class.getResourceAsStream("/vn/isekai/drops32.tsv"),java.nio.charset.StandardCharsets.UTF_8))){
 String line;while((line=r.readLine())!=null){String[] f=line.split(" ");for(int i=1;i<f.length;i++){to.computeIfAbsent(f[0],k->new ArrayList<>()).add(f[i]);from.computeIfAbsent(f[i],k->new ArrayList<>()).add(f[0]);}}
 }catch(Exception ex){ex.printStackTrace();}}
 static void open(Guide32 g,Guide32.Row row){
 g.previous=g.mode;g.oldPage=g.page;g.oldText=g.query;g.oldRows=g.entries;g.entries=new ArrayList<>();g.heading=row.name();g.query="";g.mode=4;
 for(String s:(g.previous==2?to:from).getOrDefault(row.source(),List.of())){
 var id=ResourceLocation.m_135820_(s);if(id==null)continue;
 if(g.previous==2){if(!ForgeRegistries.ITEMS.containsKey(id))continue;var item=new ItemStack(ForgeRegistries.ITEMS.getValue(id));g.add(item.m_41786_().getString(),s,item,-1);}
 else{var mob=ForgeRegistries.ENTITY_TYPES.getValue(id);if(mob!=null)g.add(mob.m_20676_().getString(),s,null,-1);}}
 if(g.entries.isEmpty())g.add("Chưa có dữ liệu trong bảng rơi",row.source(),row.icon(),-1);g.filter();}
}
