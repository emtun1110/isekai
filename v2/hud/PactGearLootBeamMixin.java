package vn.isekai.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vn.isekai.PactGearDropVisualClient;
/** Pinned bundled Loot Beams 1.2.2: keep native tooltip/nameplate and drop
 * sound, bound only designated ISEKAI beam geometry and avoid two particle
 * systems. Optional mod removal or compatible newer layout falls back. */
@Pseudo
@Mixin(targets="com.lootbeams.LootBeamRenderer",remap=false)
public abstract class PactGearLootBeamMixin {
 private static final String METHOD="renderLootBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;FJLnet/minecraft/world/entity/item/ItemEntity;)V";
 private static final String DOUBLE="Lnet/minecraftforge/common/ForgeConfigSpec$DoubleValue;get()Ljava/lang/Object;";
 private static final String BOOL="Lnet/minecraftforge/common/ForgeConfigSpec$BooleanValue;get()Ljava/lang/Object;";
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=DOUBLE,ordinal=0),require=0,expect=1)
 private static Object isekai$beamAlpha(ForgeConfigSpec.DoubleValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return PactGearDropVisualClient.clamp(entity,0,cfg.get());}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=DOUBLE,ordinal=2),require=0,expect=1)
 private static Object isekai$beamRadius(ForgeConfigSpec.DoubleValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return PactGearDropVisualClient.clamp(entity,1,cfg.get());}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=DOUBLE,ordinal=3),require=0,expect=1)
 private static Object isekai$beamHeight(ForgeConfigSpec.DoubleValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return PactGearDropVisualClient.clamp(entity,2,cfg.get());}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=DOUBLE,ordinal=4),require=0,expect=1)
 private static Object isekai$beamOffset(ForgeConfigSpec.DoubleValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return PactGearDropVisualClient.clamp(entity,3,cfg.get());}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=DOUBLE,ordinal=5),require=0,expect=1)
 private static Object isekai$beamGlow(ForgeConfigSpec.DoubleValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return PactGearDropVisualClient.clamp(entity,4,cfg.get());}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=BOOL,ordinal=3),require=0,expect=1)
 private static Object isekai$whiteCenter(ForgeConfigSpec.BooleanValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return !PactGearDropVisualClient.managed(entity)&&cfg.get();}
 @Redirect(method=METHOD,at=@At(value="INVOKE",target=BOOL,ordinal=8),require=0,expect=1)
 private static Object isekai$duplicateParticles(ForgeConfigSpec.BooleanValue cfg,PoseStack pose,MultiBufferSource buffer,float partial,long time,ItemEntity entity){return !PactGearDropVisualClient.managed(entity)&&cfg.get();}
}
