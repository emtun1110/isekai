/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Locale;
import vn.isekai.Journey;
import vn.isekai.Stage;

final class Rarity {
    static final int[] WEIGHT = new int[]{577835, 250000, 100000, 50000, 15000, 5000, 1500, 500, 150, 15};
    static final String[] NAME = new String[]{"Th\u01b0\u1eddng", "Tinh x\u1ea3o", "Hi\u1ebfm", "S\u1eed thi", "Huy\u1ec1n tho\u1ea1i", "Th\u1ea7n tho\u1ea1i", "Th\u1ea7n kh\u00ed", "V\u0129nh h\u1eb1ng", "Thi\u00ean h\u00e0", "Kh\u1edfi nguy\u00ean"};
    static final String[] MOTIF = new String[]{"S\u1ecfi s\u1edbm", "M\u1ea7m xanh", "Th\u1ee7y tri\u1ec1u", "T\u1eed tinh", "N\u1eafng h\u1ea1", "H\u1ed3ng li\u00ean", "Nh\u1eadt mi\u1ec7n", "Tinh v\u00e2n", "Ng\u00e2n h\u00e0", "Kh\u1edfi tinh"};
    static final String[] GLYPH = new String[]{"\u2022", "\u25c7", "\u25c6", "\u2727", "\u2726", "\u2735", "\u2737", "\u2727 \u2726", "\u2726 \u2735", "\u2727 \u2736 \u2727"};
    static final int[] LIGHT = new int[]{-2301458, -6032494, -9838849, -3564545, -15519, -32359, -4207, -7536650, -1987073, -3644};
    static final int[] EDGE = new int[]{-8616814, -14116482, -12482577, -8038949, -3319016, -5301928, -1285566, -8296196, -43084, -9966081};
    static final int[] SKY = new int[]{-14077891, -15516619, -15584415, -13492907, -11982056, -11527886, -11063259, -15386265, -13167534, -13033371};
    static final String[] CODE = new String[]{"7", "a", "b", "d", "6", "c", "e", "b", "d", "e"};
    static final int[] POWER = new int[]{1, 2, 3, 4, 5, 6, 8, 10, 12, 15};
    static final String[] EFFECT = new String[]{"Ch\u1eafc tay", "Gi\u00f3 m\u1edbi", "H\u1ea3i l\u01b0u", "D\u01b0 \u00e2m", "M\u1ea1ch v\u00e0ng", "Huy\u1ebft nguy\u1ec7t", "L\u1eeda tr\u1eddi", "G\u1ea5p th\u1eddi gian", "M\u00e0n sao", "B\u00ecnh minh"};
    static final String[] NOTE = new String[]{"Gi\u00e1p h\u1ed9 th\u00e2n", "Th\u00eam xu khi qua t\u1ea7ng", "Gi\u1ea3m s\u00e1t th\u01b0\u01a1ng th\u00e1p", "T\u0103ng s\u00e1t th\u01b0\u01a1ng th\u00e1p", "Th\u01b0\u1edfng th\u00eam \u00e1nh sao", "H\u1ed3i m\u00e1u khi h\u1ea1 qu\u00e1i th\u00e1p", "Kh\u00e1ng l\u1eeda khi giao chi\u1ebfn", "R\u00fat ng\u1eafn h\u1ed3i k\u1ef9 n\u0103ng", "L\u00e1 ch\u1eafn khi c\u00f2n \u00edt m\u00e1u", "H\u1ed3i ph\u1ee5c v\u00e0 l\u00e1 ch\u1eafn nguy c\u1ea5p"};

    Rarity() {
    }

    static int roll(int n) {
        if (n < 0 || n >= 1000000) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < 10; ++i) {
            if ((n -= WEIGHT[i]) >= 0) continue;
            return i + 1;
        }
        throw new IllegalStateException();
    }

    static int tier(int n) {
        return n >= 1 && n <= 10 ? n : 0;
    }

    static String item(Stage stage, int n) {
        int n2 = n - 1;
        String[] stringArray = new String[]{"helmet", "chestplate", "leggings", "boots"};
        int n3 = (stage.local / 5 - 1) % 4;
        String string = n <= 2 ? "iron" : (n <= 5 ? "diamond" : "netherite");
        String string2 = GLYPH[n2] + " " + MOTIF[n2] + " \u2022 " + NAME[n2] + " " + GLYPH[n2];
        String string3 = String.format(Locale.ROOT, "#%06x", LIGHT[n2] & 0xFFFFFF);
        return string + "_" + stringArray[n3] + "{ikRelic:1,ikTier:" + n + ",ikOrigin:'" + Journey.fmt(stage.depth) + "',display:{Name:'{\"text\":\"" + string2 + "\",\"italic\":false,\"color\":\"" + string3 + "\",\"bold\":" + (n >= 7) + "}'},Enchantments:[{id:\"minecraft:protection\",lvl:" + Math.min(4, 1 + n2 / 2) + "s},{id:\"minecraft:unbreaking\",lvl:" + (1 + n2 / 3) + "s}]" + (n >= 7 ? ",Unbreakable:1b" : "") + "}";
    }

    static String desc(int n) {
        return switch (n) {
            case 1 -> "Gi\u00e1p h\u1ed9 th\u00e2n";
            case 2 -> "+2% xu qua t\u1ea7ng";
            case 3 -> "Gi\u1ea3m 2% s\u00e1t th\u01b0\u01a1ng";
            case 4 -> "+3% s\u00e1t th\u01b0\u01a1ng";
            case 5 -> "+2 \u00e1nh sao m\u1ed7i t\u1ea7ng m\u1edbi";
            case 6 -> "H\u1ea1 qu\u00e1i \u2022 H\u1ed3i ph\u1ee5c I 4s";
            case 7 -> "Ch\u1ecbu \u0111\u00f2n \u2022 Kh\u00e1ng l\u1eeda 12s";
            case 8 -> "K\u1ef9 n\u0103ng h\u1ed3i nhanh h\u01a1n 15%";
            case 9 -> "D\u01b0\u1edbi 35% m\u00e1u \u2022 H\u1ea5p th\u1ee5 II";
            default -> "Nguy c\u1ea5p \u2022 H\u1ea5p th\u1ee5 III v\u00e0 h\u1ed3i m\u00e1u";
        };
    }
}

