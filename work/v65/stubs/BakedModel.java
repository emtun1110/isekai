package net.minecraft.client.resources.model;
import java.util.List;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
public interface BakedModel{
 List<BakedQuad> m_213637_(BlockState b,Direction d,RandomSource r);
 boolean m_7541_();boolean m_7539_();boolean m_7547_();boolean m_7521_();
 TextureAtlasSprite m_6160_();ItemTransforms m_7442_();ItemOverrides m_7343_();
}
