package vn.isekai.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Forge 47.4.28: Reset uses both the vanilla default key and Forge default modifier. */
@Mixin(value=KeyMapping.class,remap=false)
public interface PactKeyDefaultAccessor {
 @Mutable @Accessor("f_90814_") void isekai$profileDefaultKey(InputConstants.Key value);
 @Accessor("keyModifierDefault") void isekai$profileDefaultModifier(KeyModifier value);
}
