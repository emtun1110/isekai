/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Catalog;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Shop14;

final class Capacity {
    Capacity() {
    }

    static boolean fits(Catalog.Goods goods, int n, int n2) {
        if (n2 <= 0) {
            return false;
        }
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        if (!Shop14.store(arrayList, goods.key(), goods.count() * n)) {
            return false;
        }
        if (!(goods.id() != 5 || Shop14.store(arrayList, "dimdungeons:block_gilded_portal", 2 * n) && Shop14.store(arrayList, "minecraft:stone_bricks", 9 * n))) {
            return false;
        }
        return arrayList.size() <= n2;
    }

    static void buttons(ServerPlayer serverPlayer, String[] stringArray, Catalog.Goods goods) {
        int n = Isekai.freeSlots(serverPlayer);
        ArrayList<String> arrayList = new ArrayList<String>();
        int n2 = 0;
        while (n2 < stringArray.length) {
            String string = stringArray[n2 + 1];
            int n3 = Integer.parseInt(string.substring(string.lastIndexOf(95) + 1));
            if (Capacity.fits(goods, n3, n)) {
                arrayList.add(stringArray[n2]);
                arrayList.add(string);
            }
            n2 += 2;
        }
        if (arrayList.isEmpty()) {
            Realm.msg(serverPlayer, "Kh\u00f4ng \u0111\u1ee7 ch\u1ed7 ho\u1eb7c thi\u1ebfu v\u1eadt ph\u1ea9m. T\u00fai ch\u00ednh c\u00f2n " + n + " \u00f4 tr\u1ed1ng.");
        } else {
            Isekai.btn(serverPlayer, arrayList.toArray(new String[0]));
        }
    }
}

