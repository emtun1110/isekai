package vn.isekai;
import java.util.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
/** Shares original baked quad objects, textures and camera transforms.
 * It is selected only for ordinary-sized GUI icons of our native models. */
final class PactGearGuiLod implements BakedModel {
 final BakedModel original;final List<List<BakedQuad>> lists;
 private PactGearGuiLod(BakedModel original,List<List<BakedQuad>> lists){this.original=original;this.lists=lists;}
 static BakedModel wrap(BakedModel model){
  if(model==null||model.m_7521_()||!model.getClass().getName().equals("net.minecraft.client.resources.model.SimpleBakedModel"))return model;
  var data=new ArrayList<List<BakedQuad>>(7);int source=0,kept=0;
  for(int i=0;i<7;i++){
   Direction side=i==6?null:Direction.values()[i];
   var quads=model.m_213637_(null,side,RandomSource.m_216335_(42));source+=quads.size();
   var reduced=new ArrayList<BakedQuad>(quads.size());for(var q:quads)if(!PactGearGuiLodProfile.omit(q.m_111303_()))reduced.add(q);
   kept+=reduced.size();data.add(List.copyOf(reduced));
  }
  return kept==0||kept>=source?model:new PactGearGuiLod(model,List.copyOf(data));
 }
 public List<BakedQuad> m_213637_(BlockState block,Direction side,RandomSource random){return block==null?lists.get(side==null?6:side.ordinal()):original.m_213637_(block,side,random);}
 public boolean m_7541_(){return original.m_7541_();}
 public boolean m_7539_(){return original.m_7539_();}
 public boolean m_7547_(){return original.m_7547_();}
 public boolean m_7521_(){return original.m_7521_();}
 public TextureAtlasSprite m_6160_(){return original.m_6160_();}
 public ItemTransforms m_7442_(){return original.m_7442_();}
 public ItemOverrides m_7343_(){return original.m_7343_();}
}
