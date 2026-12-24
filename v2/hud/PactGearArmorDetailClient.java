package vn.isekai;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
/** Native, shallow material panels follow existing animated body parts. They
 * do not replace armor renderer/model/trim or enlarge collision bounds. */
public final class PactGearArmorDetailClient {
 private static final java.util.Map<Integer,ResourceLocation> TEXTURES=textures();
 private static java.util.Map<Integer,ResourceLocation> textures(){var m=new java.util.HashMap<Integer,ResourceLocation>();for(int f=1;f<=46;f++)if(PactGearVisualProfile.armor(f))for(int g=5;g<=10;g++)m.put(f*16+g,new ResourceLocation("isekai","textures/item/gear/f"+f+"_b"+g+".png"));return java.util.Map.copyOf(m);}
 private static final int[][] FACES={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
 private static final int[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
 public static void render(PoseStack pose,MultiBufferSource buffers,LivingEntity actor,EquipmentSlot slot,int light,HumanoidModel model){
  if(!(actor instanceof Player)||actor.m_20145_()||PactShadowVeilClient.hidden(actor)||model.getClass()!=HumanoidModel.class&&!model.getClass().getName().equals("net.minecraft.client.model.HumanoidArmorModel"))return;
  var item=actor.m_6844_(slot);
  if(item.m_41783_()!=null&&item.m_41783_().m_128441_("Trim"))return; // native trim remains unobscured
  if(!PactGearModelClient.designated(item)||!PactGearAffixes.id(item).startsWith("minecraft:"))return;
  int f=PactGearAffixes.family(item),g=PactGearAffixes.grade(item);
  var boxes=PactGearArmorDetails.boxes(f,g);if(boxes.isEmpty())return;
  var texture=TEXTURES.get(f*16+g);
  var vertices=net.minecraft.client.renderer.entity.ItemRenderer.m_115184_(buffers,RenderType.m_110473_(texture),false,item.m_41790_());
  for(var b:boxes){
   ModelPart part=switch(b.part()){
    case HEAD->model.f_102808_;case BODY->model.f_102810_;
    case RIGHT_ARM->model.f_102811_;case LEFT_ARM->model.f_102812_;
    case RIGHT_LEG->model.f_102813_;case LEFT_LEG->model.f_102814_;
   };
   if(!part.f_104207_)continue;
   pose.m_85836_();part.m_104299_(pose);box(pose.m_85850_(),vertices,b,light);pose.m_85849_();
  }
 }
 private static void box(PoseStack.Pose p,VertexConsumer v,PactGearArmorDetails.Box b,int light){
  float x0=b.x0()/16f,x1=b.x1()/16f,y0=b.y0()/16f,y1=b.y1()/16f,z0=b.z0()/16f,z1=b.z1()/16f;
  float u0=(b.material()%4*16+2)/64f,u1=(b.material()%4*16+14)/64f,w0=(b.material()/4*16+2)/64f,w1=(b.material()/4*16+14)/64f;
  for(int i=0;i<6;i++)for(int j=0;j<4;j++){
   int index=FACES[i][j];var n=NORMALS[i];
   float x=index%4==1||index%4==2?x1:x0,y=index%4>=2?y1:y0,z=index>=4?z1:z0;
   v.m_252986_(p.m_252922_(),x,y,z).m_6122_(255,255,255,255)
    .m_7421_(j==0||j==3?u0:u1,j<2?w0:w1).m_86008_(655360).m_85969_(light)
    .m_252939_(p.m_252943_(),n[0],n[1],n[2]).m_5752_();
  }
 }
}
