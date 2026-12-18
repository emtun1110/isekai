/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.HolderGetter
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package vn.isekai.mixin;

import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={StructureTemplate.class}, remap=false)
abstract class StructureFix {
    StructureFix() {
    }

    @Inject(method={"m_74543_"}, at={@At(value="HEAD")}, remap=false)
    private static void vongtinh$place(ServerLevelAccessor serverLevelAccessor, CompoundTag compoundTag, CallbackInfoReturnable<Optional<Entity>> callbackInfoReturnable) {
        double d;
        double d2;
        if (!(compoundTag.m_128425_("TileX", 3) && compoundTag.m_128425_("TileZ", 3) && compoundTag.m_128425_("TileY", 3))) {
            return;
        }
        switch (compoundTag.m_128461_("id")) {
            case "minecraft:item_frame": 
            case "minecraft:glow_item_frame": 
            case "minecraft:painting": 
            case "minecraft:leash_knot": {
                break;
            }
            default: {
                return;
            }
        }
        String string = compoundTag.m_128437_("Pos", 6);
        if (string.size() != 3) {
            return;
        }
        int n = (int)Math.floor(string.m_128772_(0));
        int n2 = (int)Math.floor(string.m_128772_(1));
        int n3 = (int)Math.floor(string.m_128772_(2));
        double d3 = (double)n - (double)compoundTag.m_128451_("TileX");
        if (d3 * d3 + (d2 = (double)n2 - (double)compoundTag.m_128451_("TileY")) * d2 + (d = (double)n3 - (double)compoundTag.m_128451_("TileZ")) * d < 256.0) {
            return;
        }
        compoundTag.m_128405_("TileX", n);
        compoundTag.m_128405_("TileY", n2);
        compoundTag.m_128405_("TileZ", n3);
    }

    @Inject(method={"m_246595_"}, at={@At(value="HEAD")}, remap=false)
    private void vongtinh$legacyBlocks(HolderGetter<Block> holderGetter, CompoundTag compoundTag, CallbackInfo callbackInfo) {
        ListTag listTag = compoundTag.m_128437_("palette", 10);
        boolean bl = listTag.isEmpty();
        for (int i = 0; !bl && i < listTag.size(); ++i) {
            String string = listTag.m_128728_(i).m_128461_("Name");
            bl = string.endsWith("sculk_sensor") || string.equals("minecraft:jigsaw");
        }
        if (!bl) {
            return;
        }
        ListTag listTag2 = compoundTag.m_128437_("blocks", 10);
        for (int i = 0; i < listTag2.size(); ++i) {
            String string;
            CompoundTag compoundTag2 = listTag2.m_128728_(i);
            if (!compoundTag2.m_128425_("nbt", 10)) continue;
            CompoundTag compoundTag3 = compoundTag2.m_128469_("nbt");
            if ("minecraft:jigsaw".equals(compoundTag3.m_128461_("id"))) {
                string = compoundTag3.m_128461_("pool");
                if (!"minecraft:".equals(string) && (!string.isEmpty() || !"minecraft:empty".equals(compoundTag3.m_128461_("target_pool")))) continue;
                compoundTag3.m_128359_("pool", "minecraft:empty");
                continue;
            }
            if (!compoundTag3.m_128425_("listener", 10) || (string = compoundTag3.m_128469_("listener")).m_128441_("selector") || !string.m_128441_("event_distance") || string.m_128451_("event_delay") != 0 || string.m_128441_("event")) continue;
            compoundTag3.m_128473_("listener");
        }
    }
}

