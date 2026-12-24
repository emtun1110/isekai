package vn.isekai;
import java.io.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.item.*;
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid="isekai")
public class Audit {
 @net.minecraftforge.eventbus.api.SubscribeEvent
 public static void run(net.minecraftforge.event.server.ServerStartedEvent event) throws Exception {
  if(!CelestialForge.category("minecraft:lightning_rod").isEmpty()||!CelestialForge.category("irons_spellbooks:lightning_rod").equals("staff"))throw new AssertionError("namespace");
  var keys=new java.util.HashSet<String>();
  try(var out=new PrintWriter("special.tsv","UTF-8")){
   for(int i=0;i<Star.bases.length;i++){
    String id="minecraft:"+Star.bases[i];
    var x=new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id)));
    x.m_41784_().m_128405_("awakeGear",i+1);
    if(!PactGearIdentity.paidArtifact(x)||CelestialForge.preview(x).isPresent())throw new AssertionError(id);
    out.println("awakeGear\t"+(i+1)+"\t"+id);
   }
   for(int floor=500;floor<=2500;floor+=100){
    var x=new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("minecraft:netherite_sword")));
    x.m_41784_().m_128405_("skyBlade020",floor);
    if(!PactGearIdentity.chapterArtifact(x)||CelestialForge.preview(x).isPresent())throw new AssertionError(floor);
    out.println("skyBlade020\t"+floor+"\tminecraft:netherite_sword");
   }
  }
  try(var out=new PrintWriter("families.tsv","UTF-8")){
   for(int f=1;f<PactGearCatalog.F.length;f++){
    var a=PactGearCatalog.family(f);
    out.println(f+"\t"+a.name()+"\t"+a.passive()+"\t"+(a.active()==null?"-":a.active().name())+"\t"+PactGearVisualProfile.maxGrade(f));
   }
  }
  for(int g:new int[]{0,13}){
   try{new CelestialForge.Key("bow","dawn",g);throw new AssertionError(g);}
   catch(IllegalArgumentException expected){}
  }
  for(var k:CelestialForge.catalog()){
   if(!keys.add(k.id())||k.roman().isBlank()||k.stage()<1||k.stage()>3)throw new AssertionError(k);
  }
  if(keys.size()!=288*CelestialForge.GROUPS.size()||keys.isEmpty())throw new AssertionError();
  int swords=0,materials=0,checked=0;
  for(var id:ForgeRegistries.ITEMS.getKeys()){
   var x=new ItemStack(ForgeRegistries.ITEMS.getValue(id));
   var original=x.m_41783_()==null?null:x.m_41783_().m_6426_();
   var group=CelestialForge.category(id.toString());
   var first=CelestialForge.preview(x);
   if(!first.equals(CelestialForge.preview(x.m_41777_()))||!java.util.Objects.equals(original,x.m_41783_()))
    throw new AssertionError("mutation "+id);
   if(PactGearAffixes.family(x)>0&&group.isEmpty())throw new AssertionError("unmapped "+id);
   if(id.m_135827_().equals("simplyswords")){
    if(first.isPresent())swords++;
    else if(group.equals("material"))materials++;
    else throw new AssertionError(id);
   }
   if(first.isPresent())checked++;
  }
  if(swords!=121||materials!=6)throw new AssertionError();
  var designs=new java.util.HashMap<Integer,String>();
  for(int i=1;i<=32;i++)for(int g=1;g<=12;g++){
   var x=new ItemStack(ForgeRegistries.ITEMS.getValue(TowerKit.key(i,g)));
   x.m_41784_().m_128405_("vtGear",i);
   x.m_41784_().m_128405_("vtGrade",g);
   x.m_41784_().m_128356_(PactGearAffixes.SEED,13579L);
   var original=x.m_41783_().m_6426_();
   var k=CelestialForge.preview(x);
   if(k.isPresent()&&!designs.computeIfAbsent(i,j->k.get().design()).equals(k.get().design()))throw new AssertionError("upgrade reroll");
   if((i<10||i==14||i>=16)?k.isEmpty()||k.get().tier()!=g:k.isPresent())
    throw new AssertionError(i+" / "+g);
   if(!original.equals(x.m_41783_()))throw new AssertionError("NBT");
  }
  System.out.println("CF RESULTS "+keys.size()+" keys "+checked+" equipment "+swords+" weapons "+materials+" materials");
  try(var out=new PrintWriter("registry.tsv","UTF-8")){
   for(var id:new java.util.TreeSet<>(ForgeRegistries.ITEMS.getKeys())){
    var item=ForgeRegistries.ITEMS.getValue(id);
    var x=new ItemStack(item);
    out.println(id+"\t"+item.getClass().getName()+"\t"+PactGearAffixes.family(x)+"\t"+x.m_41776_());
   }
  }
  try(var out=new PrintWriter("tower.tsv","UTF-8")){
   for(int i=1;i<TowerKit.ITEMS.length;i++)for(int g=1;g<=12;g++)
    if(TowerKit.valid(i,g))out.println(i+"\t"+TowerKit.ITEMS[i].name()+"\t"+g+"\t"+TowerKit.key(i,g));
  }
  System.out.println("CF PASS");
 }
}
