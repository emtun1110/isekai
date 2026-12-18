/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Realm;

final class Inlay {
    Inlay() {
    }

    static int value(CompoundTag compoundTag) {
        if (compoundTag == null || Realm.get(compoundTag, "dsVein") == 0) {
            return 0;
        }
        return Math.min(5, Realm.get(compoundTag, compoundTag.m_128441_("dsVeinRoll") ? "dsVeinRoll" : "dsRoll"));
    }

    static void preserve(CompoundTag compoundTag) {
        if (compoundTag != null && Realm.get(compoundTag, "dsVein") > 0 && !compoundTag.m_128441_("dsVeinRoll")) {
            Realm.put(compoundTag, "dsVeinRoll", Inlay.value(compoundTag));
        }
    }

    static void beforeWrite(ItemStack itemStack, String string) {
        if ("Roll".equals(string)) {
            Inlay.preserve(itemStack.m_41783_());
        }
    }

    static void transfer(CompoundTag compoundTag, CompoundTag compoundTag2) {
        int n = Inlay.value(compoundTag2);
        Realm.put(compoundTag, "dsVein", Realm.get(compoundTag2, "dsVein"));
        Realm.put(compoundTag, "dsVeinRoll", n);
        Realm.put(compoundTag2, "dsVein", 0);
        Realm.put(compoundTag2, "dsVeinRoll", 0);
    }
}

