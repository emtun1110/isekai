package vn.isekai;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
/** Client-only root pose and native humanoid accents. Save each reused
 * ModelPart before adjusting it, then restore after model and armor layers. */
public final class PactBossPoseClient {
 public static void root(LivingEntity actor,float partial,PoseStack stack){
  var p=PactBossFxClient.actorPose(actor,partial);if(p==PactBossPosePlan.REST)return;
  stack.m_252880_(0,p.lift()*Math.min(4,actor.m_20206_()),0);
  stack.m_252781_(new Quaternionf().rotationXYZ(p.pitch(),p.yaw(),p.roll()));
  stack.m_85841_(p.width(),p.height(),p.width());
 }
 public record Saved(int actor,ModelPart[] parts,float[] angles){}
 // MutantMonsters 8.0.8 model parts are private but have stable declared
 // names in the shipped JAR. Resolve only these known models, once per
 // instance. Optional mod absent/changed: retain native pose + root motion.
 private static final java.util.Map<EntityModel<?>,ModelPart[]> mutantParts=new java.util.WeakHashMap<>();
 private static final ModelPart[] NONE=new ModelPart[0];
 private static Object field(Object target,String name){
  if(target==null||name==null)return null;
  try{var f=target.getClass().getDeclaredField(name);if(!f.trySetAccessible())return null;return f.get(target);}
  catch(ReflectiveOperationException|RuntimeException failure){return null;}
 }
 private static ModelPart part(Object model,String name){var o=field(model,name);return o instanceof ModelPart p?p:null;}
 private static ModelPart arm(Object model,String name){return part(field(model,name),"arm");}
 private static ModelPart[] lookup(EntityModel<?> model){
  String name=model.getClass().getName();
  if(!name.startsWith("fuzs.mutantmonsters.client.model."))return NONE;
  return switch(name.substring(name.lastIndexOf('.')+1)){
   case "MutantZombieModel","MutantSnowGolemModel"->new ModelPart[]{part(model,"head"),null,part(model,"chest"),part(model,"arm1"),part(model,"arm2")};
   case "MutantSkeletonModel"->new ModelPart[]{part(model,"head"),null,part(model,"waist"),part(model,"arm1"),part(model,"arm2")};
   case "MutantCreeperModel"->new ModelPart[]{part(model,"head"),null,part(model,"body"),part(model,"frleg"),part(model,"flleg")};
   case "MutantEndermanModel"->new ModelPart[]{part(model,"head"),null,part(model,"chest"),arm(model,"rightArm"),arm(model,"leftArm"),arm(model,"lowerRightArm"),arm(model,"lowerLeftArm")};
   default->NONE;
  };
 }
 private static void rotate(ModelPart p,float pitch,float roll){if(p!=null){p.f_104203_+=pitch;p.f_104205_+=roll;}}
 public static Saved limbs(LivingEntity actor,float partial,EntityModel<?> model){
  var p=PactBossFxClient.actorPose(actor,partial);if(p==PactBossPosePlan.REST)return null;
  ModelPart[] parts;float factor;
  if(model instanceof HumanoidModel<?> h){parts=new ModelPart[]{h.f_102808_,h.f_102809_,h.f_102810_,h.f_102811_,h.f_102812_};factor=1;}
  else {parts=mutantParts.computeIfAbsent(model,PactBossPoseClient::lookup);factor=model.getClass().getSimpleName().equals("MutantCreeperModel")?.24f:.56f;}
  if(parts.length==0)return null;
  var values=new float[parts.length*3];
  for(int i=0;i<parts.length;i++)if(parts[i]!=null){values[i*3]=parts[i].f_104203_;values[i*3+1]=parts[i].f_104204_;values[i*3+2]=parts[i].f_104205_;}
  rotate(parts[0],p.head()*factor,0);rotate(parts[1],p.head()*factor,0);
  rotate(parts[2],p.chest()*factor,0);
  rotate(parts[3],p.right()*factor,p.spread()*factor);rotate(parts[4],p.left()*factor,-p.spread()*factor);
  if(parts.length>5){rotate(parts[5],p.right()*factor*.63f,p.spread()*factor*.5f);rotate(parts[6],p.left()*factor*.63f,-p.spread()*factor*.5f);}
  return new Saved(actor.m_19879_(),parts,values);
 }
 public static void restore(Saved saved){
  var parts=saved.parts();var a=saved.angles();
  for(int i=0;i<parts.length;i++)if(parts[i]!=null){parts[i].f_104203_=a[i*3];parts[i].f_104204_=a[i*3+1];parts[i].f_104205_=a[i*3+2];}
 }
 private PactBossPoseClient(){}
}
