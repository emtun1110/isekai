/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Isekai;
import vn.isekai.Rarity;

final class Relics {
    Relics() {
    }

    static int tier(ItemStack itemStack) {
        if (itemStack == null || itemStack.m_41619_()) {
            return 0;
        }
        CompoundTag compoundTag = itemStack.m_41783_();
        return compoundTag != null && compoundTag.m_128451_("ikRelic") == 1 ? Rarity.tier(compoundTag.m_128451_("ikTier")) : 0;
    }

    static Load load(ServerPlayer serverPlayer) {
        int n = 0;
        int n2 = 0;
        for (ItemStack itemStack : serverPlayer.m_6168_()) {
            int n3 = Relics.tier(itemStack);
            if (n3 <= 0) continue;
            n = Math.max(n, n3);
            n2 += Rarity.POWER[n3 - 1];
        }
        return new Load(n, n2);
    }

    static void ward(ServerPlayer serverPlayer, int n) {
        if (n >= 7 && Isekai.val((Player)serverPlayer, "emberCd") == 0) {
            Isekai.fx(serverPlayer, "fire_resistance", 12, 0);
            Isekai.set((Player)serverPlayer, "emberCd", 25);
        }
        if (n >= 9 && (double)serverPlayer.m_21223_() <= (double)serverPlayer.m_21233_() * 0.35 && Isekai.val((Player)serverPlayer, "novaCd") == 0) {
            Isekai.fx(serverPlayer, "absorption", 12, n == 10 ? 2 : 1);
            if (n == 10) {
                Isekai.fx(serverPlayer, "regeneration", 7, 1);
            }
            Isekai.set((Player)serverPlayer, "novaCd", 60);
        }
    }

    record Load(int top, int sum) {
        double attack() {
            return (double)this.sum * 0.004 + (this.top >= 4 ? 0.03 : 0.0);
        }

        double guard() {
            return (double)this.sum * 0.002 + (this.top >= 3 ? 0.02 : 0.0);
        }
    }
}

