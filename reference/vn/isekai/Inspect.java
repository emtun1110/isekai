/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package vn.isekai;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vn.isekai.Boutique;
import vn.isekai.Cards;
import vn.isekai.Catalog;
import vn.isekai.Economy;
import vn.isekai.Lantern;
import vn.isekai.SmartDesk;
import vn.isekai.Style;
import vn.isekai.Uses;

final class Inspect {
    static Boutique.View last;
    static boolean restore;

    Inspect() {
    }

    static void key(SmartDesk smartDesk, String string, String string2, int n, int n2, int n3, int n4) {
        boolean bl = Lantern.hot(smartDesk, n, n2, n3, 17);
        smartDesk.button(string, "", n, n2, n3, 17, n4, -1, false);
        smartDesk.box(n, n2, n3, 17, bl ? -13544598 : -14929077);
        smartDesk.box(n, n2 + 15, n3, 2, bl ? n4 : -13875880);
        smartDesk.label(string2, n + 5, n2 + 4, n3 - 8, bl ? -722689 : n4);
    }

    static boolean tickets(SmartDesk smartDesk) {
        int n;
        if (smartDesk.kind != 2 || smartDesk.h < 203 || !"vbticket".equals(SmartDesk.awaiting)) {
            return false;
        }
        String string = "";
        HashMap<String, String> hashMap = new HashMap<String, String>();
        for (SmartDesk.Row row : SmartDesk.reply) {
            hashMap.put(row.id(), row.label());
            if (!row.label().contains("V\u00ed ") || !row.label().contains("V\u00e9 cao")) continue;
            string = row.label();
        }
        if (string.isEmpty() || !hashMap.keySet().containsAll(List.of("vbfree", "vbtk0", "vbtk1", "vqmm"))) {
            return false;
        }
        String[] stringArray = string.replaceAll("\u00a7.", "").split("\u2022");
        if (stringArray.length != 3) {
            return false;
        }
        smartDesk.pages = 1;
        smartDesk.page = 0;
        int n2 = smartDesk.x + 9;
        int n3 = smartDesk.y + 26;
        int n4 = smartDesk.w - 18;
        int n5 = (n4 - 6) / 3;
        for (n = 0; n < 3; ++n) {
            int n6 = n2 + n * (n5 + 3);
            int n7 = n == 0 ? -6829825 : (n == 1 ? -12933 : -9771836);
            smartDesk.box(n6, n3, n5, 21, -15126713);
            smartDesk.box(n6, n3 + 19, n5, 2, n7);
            Style.glyph(smartDesk, (new int[]{20, 5, 10})[n], n6 + 5, n3 + 6, n7, 1);
            smartDesk.label(stringArray[n].trim(), n6 + 16, n3 + 6, n5 - 18, -722689);
        }
        smartDesk.label("V\u01b0\u1ee3t 3 t\u1ea7ng m\u1edbi \u2022 Th\u00eam 1 v\u00e9 th\u01b0\u1eddng", n2 + 3, n3 + 26, n4 - 6, -6829825);
        smartDesk.label("Boss m\u1edbi \u0111\u1ea7u ng\u00e0y \u2022 Th\u00eam 1 v\u00e9 cao c\u1ea5p", n2 + 3, n3 + 38, n4 - 6, -12933);
        n = 0;
        for (String string2 : new String[]{"vbfree", "vbtk0", "vbtk1", "vqmm"}) {
            Cards.row(smartDesk, string2, (String)hashMap.get(string2), n2, n3 + 51 + n++ * 25, n4, 23, -9771836, -1, false);
        }
        Inspect.key(smartDesk, "!home", "B\u1ea3ng ch\u00ednh", n2, smartDesk.y + smartDesk.h - 22, 74, -6829825);
        Inspect.key(smartDesk, "!close", "\u0110\u00f3ng", n2 + n4 - 55, smartDesk.y + smartDesk.h - 22, 55, -27768);
        return true;
    }

    static boolean show(SmartDesk smartDesk) {
        String string;
        String string2 = SmartDesk.awaiting;
        if (smartDesk.kind != 2 || smartDesk.h < 203 || string2 == null || !string2.matches("vbi[0-9]{1,3}")) {
            return false;
        }
        int n2 = Integer.parseInt(string2.substring(3));
        if (n2 >= Catalog.ALL.length) {
            return false;
        }
        Catalog.Goods goods = Catalog.ALL[n2];
        String string3 = "";
        HashSet<String> hashSet = new HashSet<String>();
        for (SmartDesk.Row row : SmartDesk.reply) {
            hashSet.add(row.id());
            if (!row.label().contains("xu / l\u00f4 \u2022 V\u00ed")) continue;
            string3 = row.label();
        }
        if (string3.isBlank() || !hashSet.contains("vbb" + n2 + "_1")) {
            return false;
        }
        smartDesk.pages = 1;
        smartDesk.page = 0;
        int n3 = smartDesk.x + 9;
        int n4 = smartDesk.y + 26;
        int n5 = smartDesk.w - 18;
        smartDesk.box(n3, n4, n5, 37, -15454654);
        smartDesk.box(n3, n4, 2, 37, -9771836);
        smartDesk.box(n3 + 6, n4 + 5, 27, 27, -16181205);
        if (smartDesk.gui != null) {
            ItemStack itemStack = Boutique.pictures.computeIfAbsent(n2, n -> new ItemStack((ItemLike)Economy.item(goods.key()), 1));
            if (!itemStack.m_41619_()) {
                smartDesk.gui.m_280480_(itemStack, n3 + 11, n4 + 10);
            }
        } else {
            Style.glyph(smartDesk, 18, n3 + 12, n4 + 11, -9771836, 2);
        }
        smartDesk.label(goods.name() + " \u00d7" + goods.count(), n3 + 40, n4 + 4, n5 - 43, -722689);
        smartDesk.label(Catalog.GROUP[goods.group()] + "  \u2022  " + (String)(goods.gate() > 0 ? "T\u1eeb t\u1ea7ng " + goods.gate() : "M\u1ecdi t\u1ea7ng"), n3 + 40, n4 + 15, n5 - 43, -9771836);
        smartDesk.label(goods.key(), n3 + 40, n4 + 26, n5 - 43, -4797992);
        smartDesk.label(Uses.tip(goods), n3 + 3, n4 + 41, n5 - 6, -722689);
        smartDesk.label(string3, n3 + 3, n4 + 54, n5 - 6, -12933);
        smartDesk.label(goods.group() == 3 ? "Ch\u1ec9 mua t\u1ea1i ch\u1ee3 \u0110\u00e8n Hoa" : (n2 == 5 ? "K\u00e8m 2 kh\u1ed1i c\u1ed5ng v\u00e0 9 g\u1ea1ch \u0111\u00e1" : (n2 < 36 ? "Gi\u00e1 theo \u01b0u \u0111\u00e3i c\u1ee7a ng\u00e0y" : "Gi\u00e1 thay \u0111\u1ed5i theo cung c\u1ea7u trong ng\u00e0y")), n3 + 3, n4 + 66, n5 - 6, -4797992);
        smartDesk.label("Mua", n3 + 2, n4 + 84, 39, -12933);
        int n6 = (n5 - 43) / 4;
        int n7 = 0;
        for (int n8 : new int[]{1, 5, 10, 64}) {
            string = "vbb" + n2 + "_" + n8;
            if (hashSet.contains(string)) {
                Inspect.key(smartDesk, string, n8 + " l\u00f4", n3 + 43 + n7 * n6, n4 + 80, n6 - 2, -12933);
            }
            ++n7;
        }
        if (goods.sell() > 0) {
            smartDesk.label("B\u00e1n", n3 + 2, n4 + 104, 39, -9771836);
            n7 = 0;
            for (int n8 : new int[]{1, 5, 10}) {
                string = "vbs" + n2 + "_" + n8;
                if (hashSet.contains(string)) {
                    Inspect.key(smartDesk, string, n8 + " l\u00f4", n3 + 43 + n7 * n6, n4 + 100, n6 - 2, -9771836);
                }
                ++n7;
            }
            smartDesk.label("+" + goods.sell() + " xu/l\u00f4", n3 + 43 + 3 * n6, n4 + 104, n6, -9771836);
        } else {
            smartDesk.label("Qu\u1ea7y kh\u00f4ng thu mua m\u00f3n n\u00e0y", n3 + 3, n4 + 104, n5 - 6, -4797992);
        }
        Inspect.key(smartDesk, "vbp" + n2, "Gi\u00e1 7 ng\u00e0y", n3, n4 + 120, 76, -6829825);
        Inspect.key(smartDesk, "scmoney", "V\u00ed ti\u1ec1n", n3 + 79, n4 + 120, 61, -6829825);
        smartDesk.label("Ch\u1ecdn l\u00f4 \u0111\u1ec3 xem t\u1ed5ng ti\u1ec1n", n3 + 145, n4 + 124, n5 - 145, -4797992);
        Inspect.key(smartDesk, "~stock", "Danh m\u1ee5c", n3 + 82, smartDesk.y + smartDesk.h - 22, 66, -6829825);
        Inspect.key(smartDesk, "!home", "B\u1ea3ng ch\u00ednh", n3, smartDesk.y + smartDesk.h - 22, 78, -9771836);
        Inspect.key(smartDesk, "!close", "\u0110\u00f3ng", n3 + n5 - 55, smartDesk.y + smartDesk.h - 22, 55, -27768);
        return true;
    }
}

