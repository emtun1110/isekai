/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import vn.isekai.Stage;
import vn.isekai.TowerKit;

final class Parcel {
    static final String KEY = "towerParcels";

    Parcel() {
    }

    static ListTag list(CompoundTag compoundTag) {
        return compoundTag.m_128437_(KEY, 10);
    }

    static boolean waiting(CompoundTag compoundTag) {
        return compoundTag.m_128441_(KEY) && !Parcel.list(compoundTag).isEmpty();
    }

    static void put(CompoundTag compoundTag, Stage stage) {
        Parcel.put(compoundTag, stage, false);
    }

    static void practice(CompoundTag compoundTag, Stage stage) {
        Parcel.put(compoundTag, stage, true);
    }

    static void put(CompoundTag compoundTag, Stage stage, boolean bl) {
        if (!stage.boss) {
            return;
        }
        ListTag listTag = Parcel.list(compoundTag);
        CompoundTag compoundTag2 = new CompoundTag();
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        compoundTag2.m_128359_("floor", stage.depth.toString());
        compoundTag2.m_128405_("risk", stage.risk ? 1 : 0);
        compoundTag2.m_128405_("aspect", 1 + threadLocalRandom.nextInt(3));
        compoundTag2.m_128405_("power", 100 + Stage.quality(threadLocalRandom.nextInt(1000000), stage));
        if (bl) {
            compoundTag2.m_128405_("practice", 1);
        }
        compoundTag2.m_128405_("vtGear", TowerKit.draw(compoundTag, threadLocalRandom));
        compoundTag2.m_128405_("vtGrade", Stage.quality(threadLocalRandom.nextInt(1000000), stage));
        listTag.add((Object)compoundTag2);
        compoundTag.m_128365_(KEY, (Tag)listTag);
    }

    static int take(CompoundTag compoundTag, int n, Give give) {
        int n2;
        if (n <= 0 || !Parcel.waiting(compoundTag)) {
            return 0;
        }
        ListTag listTag = Parcel.list(compoundTag);
        CompoundTag compoundTag2 = listTag.m_128728_(0);
        String string = compoundTag2.m_128461_("floor");
        if (string.length() > 2048 || !string.matches("[1-9][0-9]*")) {
            return 0;
        }
        Stage stage = new Stage(new BigInteger(string), false, compoundTag2.m_128451_("risk") == 1);
        int n3 = compoundTag2.m_128451_("next");
        int n4 = compoundTag2.m_128451_("aspect");
        int n5 = compoundTag2.m_128451_("power");
        int n6 = compoundTag2.m_128451_("vtGear");
        int n7 = compoundTag2.m_128451_("vtGrade");
        boolean bl = compoundTag2.m_128441_("vtGear");
        if (bl && !TowerKit.valid(n6, n7)) {
            return 0;
        }
        int n8 = (compoundTag2.m_128451_("practice") == 1 ? 1 : (stage.local % 20 == 0 ? 5 : (stage.local % 10 == 0 ? 4 : 3))) + (bl ? 1 : 0);
        if (!(stage.boss && n4 >= 1 && n4 <= 3 && (n5 >= 1 && n5 <= 5 || n5 >= 101 && n5 <= 110) && n3 >= 0 && n3 < n8)) {
            return 0;
        }
        for (n2 = 0; n3 < n8 && n2 < n; ++n2) {
            boolean bl2;
            boolean bl3 = bl && n3 == 1 ? give.send(stage, 5, n6, n7) : (bl2 = give.send(stage, bl && n3 >= 2 ? n3 - 1 : n3, n4, n5));
            if (!bl2) break;
            compoundTag2.m_128405_("next", ++n3);
        }
        if (n3 == n8) {
            listTag.remove(0);
            if (listTag.isEmpty()) {
                compoundTag.m_128473_(KEY);
            }
        }
        return n2;
    }

    static interface Give {
        public boolean send(Stage var1, int var2, int var3, int var4);
    }
}

