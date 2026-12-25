package vn.isekai;
import java.util.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Registers standalone native resources; never changes globally installed item models. */
@Mod.EventBusSubscriber(modid="isekai",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class PactGearModelClient{
 static volatile Map<ResourceLocation,BakedModel> models=Map.of();
 // Immutable indexed state table replaced only after a real resource
 // bake. Hotbar/world/item-frame renders never parse or allocate model IDs.
 private static volatile Map<BakedModel,BakedModel> guiByModel=Map.of();
 private static volatile BakedModel[][][] states=new BakedModel[PactGearVisualProfile.MAX_FAMILY+1][13][5];
 private static final ResourceLocation[][] ARROWS=resources(0),ARMOR_BASE=resources(1),ARMOR_GLOW=resources(2),WINGS=resources(3);
 private static ResourceLocation[][] resources(int type){
  var out=new ResourceLocation[PactGearVisualProfile.MAX_FAMILY+1][13];
  for(int f=1;f<=PactGearVisualProfile.MAX_FAMILY;f++)for(int g=1;g<=12;g++){
   String path=switch(type){case 0->PactGearVisualProfile.arrow(f,g);case 1->PactGearVisualProfile.armorBase(f,g);case 2->PactGearVisualProfile.armorTexture(f,g);default->PactGearVisualProfile.wings(f,g);};
   if(path!=null)out[f][g]=loc(path);
  }
  return out;
 }
 private static ResourceLocation resource(ResourceLocation[][] values,int f,int g){return f<1||f>=values.length||g<1||g>=values[f].length?null:values[f][g];}
 private static ResourceLocation loc(String path){return new ResourceLocation("isekai",path);}
 // All keys are baked. Non-Tower items require explicit local opt-in.
 private static final Map<String,ResourceLocation[][][]> SKY=sky();
 private static Map<String,ResourceLocation[][][]> sky(){
  var out=new TreeMap<String,ResourceLocation[][][]>();
  for(String group:CelestialForge.GROUPS){
   int draws=switch(group){case "bow"->4;case "crossbow"->5;case "shield","trident"->2;default->1;};
   var a=new ResourceLocation[24][13][draws];
   for(int i=0;i<24;i++)for(int g=1;g<=12;g++)for(int d=0;d<draws;d++)
    a[i][g][d]=loc("item/celestial/"+group+"/"+i+"_"+g+"_"+d);
   out.put(group,a);
  }
  return Map.copyOf(out);
 }
 private static ResourceLocation loadedCrossbow(int g){return loc("item/gear/f42_b"+g+"_d4");}
 private static void eachSky(java.util.function.Consumer<ResourceLocation> action){
  for(var group:SKY.values())for(var variant:group)for(int g=1;g<=12;g++)for(var id:variant[g])action.accept(id);
 }
 @SubscribeEvent public static void additional(ModelEvent.RegisterAdditional e){
  for(String name:PactGearVisualProfile.models())e.register(loc(name));
  for(int g=1;g<=12;g++)e.register(loadedCrossbow(g));
  eachSky(e::register);
 }
 @SubscribeEvent public static void baked(ModelEvent.BakingCompleted e){
  var found=new HashMap<ResourceLocation,BakedModel>();
  var missing=e.getModelManager().m_119409_();
  for(String name:PactGearVisualProfile.models()){var key=loc(name);var model=e.getModels().get(key);if(model!=null&&model!=missing)found.put(key,model);}
  var next=new BakedModel[PactGearVisualProfile.MAX_FAMILY+1][13][5];
  for(int f=1;f<=PactGearVisualProfile.MAX_FAMILY;f++)for(int g=1;g<=PactGearVisualProfile.maxGrade(f);g++)for(int d=0;d<=PactGearVisualProfile.maxDraw(f);d++){
   next[f][g][d]=found.get(loc(PactGearVisualProfile.model(f,g,d)));
  }
  for(int g=1;g<=12;g++){var id=loadedCrossbow(g);var m=e.getModels().get(id);if(m!=null&&m!=missing){found.put(id,m);next[42][g][4]=m;}}
  eachSky(id->{var m=e.getModels().get(id);if(m!=null&&m!=missing)found.put(id,m);});
  var gui=new IdentityHashMap<BakedModel,BakedModel>();
  for(var m:found.values()){var small=PactGearGuiLod.wrap(m);if(small!=m)gui.put(m,small);}
  guiByModel=Collections.unmodifiableMap(gui);
  states=next;models=Map.copyOf(found);
 }
 static boolean customized(ItemStack item){
  var tag=item.m_41783_();
  if(tag==null)return false;
  if(tag.m_128441_("CustomModelData"))return true;
  if(item.m_41720_() instanceof net.minecraft.world.item.ShieldItem&&tag.m_128441_("BlockEntityTag"))return true; // original banner art
  return item.m_41720_() instanceof net.minecraft.world.item.ArmorItem&&tag.m_128469_("display").m_128441_("color"); // original dyed leather
 }
 public static boolean designated(ItemStack item){
  return PactGearVisualProfile.designated(PactGearIdentity.tower(item)>0,item.m_41720_() instanceof net.minecraft.world.item.ArmorItem&&Relics.tier(item)>0,customized(item));
 }
 public static BakedModel model(ItemStack item,LivingEntity entity){
  if(!designated(item)){
   if(!CelestialWardrobe.active()||item.m_41619_()||item.m_41613_()!=1)return null;
   String id=PactGearIdentity.key(item);int style=CelestialWardrobe.style(id);
   if(style<0||customized(item)||PactGearIdentity.invalidTower(item)||PactGearIdentity.specialArtifact(item))return null;
   String group=CelestialForge.category(id);
   if(!CelestialWardrobe.EXTRA.contains(group))return null;
   // A selected vanilla-style trident follows its own native SPEAR
   // charging transform. A separate held pose keeps the full mesh
   // visible; other cosmetics and every unselected item stay unchanged.
   int draw=group.equals("trident")&&item.m_41720_() instanceof net.minecraft.world.item.TridentItem
       &&entity!=null&&entity.m_6117_()&&entity.m_21211_()==item?1:0;
   return models.get(SKY.get(group)[style/12][style%12+1][draw]);
  }
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  if(!PactGearVisualProfile.visual(f,g))return null;
  int d=0;
  if(item.m_41720_() instanceof net.minecraft.world.item.CrossbowItem&&net.minecraft.world.item.CrossbowItem.m_40932_(item))d=entity!=null&&entity.m_21205_()==item?4:3;
  if(PactGearVisualProfile.bow(f)&&entity!=null&&entity.m_6117_()&&entity.m_21211_()==item){
   d=item.m_41720_() instanceof net.minecraft.world.item.CrossbowItem?PactGearVisualProfile.crossbowDraw(entity.m_21252_(),net.minecraft.world.item.CrossbowItem.m_40939_(item)):PactGearVisualProfile.draw(entity.m_21252_());
  }
  if(PactGearVisualProfile.shield(f)&&entity!=null&&entity.m_6117_()&&entity.m_21211_()==item)d=1;
  if(PactGearIdentity.tower(item)>0){
   var key=CelestialForge.preview(item).orElse(null);
   if(key!=null){
    var variants=SKY.get(key.group());
    if(variants!=null){
     var poses=variants[CelestialForge.DESIGNS.indexOf(key.design())][g];
     var result=models.get(poses[Math.min(d,poses.length-1)]);
     if(result!=null)return result;
    }
   }
  }
  if(f==42&&d==4&&states[f][g][4]!=null)return states[f][g][4];
  return states[f][g][Math.min(PactGearVisualProfile.maxDraw(f),d)];
 }
 public static BakedModel guiModel(BakedModel model,net.minecraft.world.item.ItemDisplayContext context,com.mojang.blaze3d.vertex.PoseStack pose){
  if(context!=net.minecraft.world.item.ItemDisplayContext.GUI)return model;
  var lod=guiByModel.get(model);if(lod==null)return model;
  var mat=pose.m_85850_().m_252922_();double scale=Math.max(Math.hypot(mat.m00(),mat.m01()),Math.hypot(mat.m10(),mat.m11()));
  double screen=net.minecraft.client.Minecraft.m_91087_().m_91268_().m_85449_();
  return PactGearGuiLodProfile.smallIcon(scale,screen)?lod:model;
 }
 public static ResourceLocation arrow(Arrow entity){
  var m=PactGearArrowState.get(entity.m_20148_());if(m==null)return null;
  return resource(ARROWS,m.family(),m.grade());
 }
 public static ResourceLocation armorBase(ItemStack item,ResourceLocation original,String type){
  if(type!=null||original==null||!original.toString().startsWith("minecraft:textures/models/armor/")||
      !PactGearAffixes.id(item).startsWith("minecraft:")||!designated(item))return null;
  return resource(ARMOR_BASE,PactGearAffixes.family(item),PactGearAffixes.grade(item));
 }
 public static ResourceLocation wings(ItemStack item,ResourceLocation original){
  if(original==null||!original.toString().equals("minecraft:textures/entity/elytra.png")||!designated(item))return null;
  return resource(WINGS,PactGearAffixes.family(item),PactGearAffixes.grade(item));
 }
 public static ResourceLocation armor(LivingEntity entity,EquipmentSlot slot){
  if(entity.m_20145_()||PactShadowVeilClient.hidden(entity))return null;
  var item=entity.m_6844_(slot);
  // Only native humanoid armor uses this overlay UV; custom mod geometry stays intact.
  if(!PactGearAffixes.id(item).startsWith("minecraft:")||!designated(item))return null;
  return resource(ARMOR_GLOW,PactGearAffixes.family(item),PactGearAffixes.grade(item));
 }
}

