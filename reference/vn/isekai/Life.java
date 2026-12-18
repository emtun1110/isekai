/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.math.BigInteger;
import vn.isekai.Journey;

final class Life {
    static final String[] HOST = new String[]{"Hana", "Ren", "Yui"};
    static final String[] KIND = new String[]{"V\u01b0\u1eddn nh\u00e0", "B\u1ebfn c\u00e2u", "B\u1ebfp tr\u1ecd"};
    static final String[] LETTER = new String[]{"Sora \u2022 Ng\u01b0\u1eddi l\u1ea1 \u01a1i, chu\u00f4ng gi\u00f3 reo \u0111\u00fang l\u00fac b\u1ea1n t\u1ec9nh d\u1eady. T\u00f4i \u0111\u1ec3 s\u1eb5n m\u1ed9t c\u1ea7n c\u00e2u trong t\u00fai d\u00e3 ngo\u1ea1i.", "Hana \u2022 Lu\u1ed1ng rau h\u00f4m qua \u0111\u00e3 n\u1ea3y m\u1ea7m. C\u1ee9 gh\u00e9 v\u01b0\u1eddn h\u00e1i v\u00e0i c\u1ee7, nh\u1edb tr\u1ed3ng l\u1ea1i cho ng\u01b0\u1eddi \u0111\u1ebfn sau nh\u00e9.", "Ren \u2022 H\u1ed3i c\u00f2n leo th\u00e1p, t\u00f4i ch\u1ec9 \u0111\u1ebfm nh\u1eefng t\u1ea7ng \u0111\u00e3 qua. Gi\u1edd t\u00f4i \u0111\u1ebfm nh\u1eefng chi\u1ec1u c\u00f3 ng\u01b0\u1eddi ng\u1ed3i c\u00e2u c\u00f9ng.", "Yui \u2022 Qu\u00e1n v\u1eabn ch\u1eeba m\u1ed9t ch\u1ed7 b\u00ean c\u1eeda s\u1ed5. D\u00f9 th\u1eafng hay thua, v\u1ec1 \u0103n t\u1ed1i c\u00f9ng m\u1ecdi ng\u01b0\u1eddi nh\u00e9.", "Sora \u2022 Ch\u1eb3ng ai c\u00f2n g\u1ecdi b\u1ea1n l\u00e0 ng\u01b0\u1eddi l\u1ea1 n\u1eefa. H\u00f4m nay, t\u00ean b\u1ea1n \u0111\u00e3 \u0111\u01b0\u1ee3c vi\u1ebft v\u00e0o s\u1ed5 l\u00e0ng M\u00e2y \u0110\u00e0o."};
    static final String[] TITLE = new String[]{"L\u1eef kh\u00e1ch", "H\u00e0ng x\u00f3m", "B\u1ea1n \u0111\u01b0\u1eddng", "Tri k\u1ef7", "Ng\u01b0\u1eddi nh\u00e0"};
    static final String[] GIFT = new String[]{"cherry_sapling 3", "lantern 6", "flowering_azalea 5", "pink_candle 12", "music_disc_otherside"};
    static final int[] MILE = new int[]{0, 1, 5, 12, 25};
    static final Order[][] ORDERS = new Order[][]{{Life.o("wheat", "L\u00faa m\u00ec", 12, 10), Life.o("carrot", "C\u00e0 r\u1ed1t", 14, 10), Life.o("potato", "Khoai t\u00e2y", 14, 10), Life.o("beetroot", "C\u1ee7 d\u1ec1n", 10, 12), Life.o("pumpkin", "B\u00ed ng\u00f4", 6, 11), Life.o("sugar_cane", "M\u00eda", 24, 12)}, {Life.o("cod", "C\u00e1 tuy\u1ebft", 3, 18), Life.o("salmon", "C\u00e1 h\u1ed3i", 2, 20), Life.o("cooked_cod", "C\u00e1 tuy\u1ebft n\u01b0\u1edbng", 3, 21), Life.o("cod", "C\u00e1 tuy\u1ebft", 5, 27), Life.o("cooked_salmon", "C\u00e1 h\u1ed3i n\u01b0\u1edbng", 2, 24), Life.o("pufferfish", "C\u00e1 n\u00f3c", 1, 18)}, {Life.o("bread", "B\u00e1nh m\u00ec", 3, 10), Life.o("baked_potato", "Khoai n\u01b0\u1edbng", 8, 12), Life.o("pumpkin_pie", "B\u00e1nh b\u00ed ng\u00f4", 2, 18), Life.o("farmersdelight:vegetable_soup", "S\u00fap rau", 1, 25), Life.o("farmersdelight:fried_rice", "C\u01a1m chi\u00ean", 1, 30), Life.o("farmersdelight:apple_pie", "B\u00e1nh t\u00e1o", 1, 35)}};

    Life() {
    }

    static Order o(String string, String string2, int n, int n2) {
        return new Order((String)(string.contains(":") ? string : "minecraft:" + string), string2, n, n2);
    }

    static int stage(BigInteger bigInteger) {
        int n;
        for (n = 0; n < 4 && bigInteger.compareTo(BigInteger.valueOf(MILE[n + 1])) >= 0; ++n) {
        }
        return n;
    }

    static int index(Journey journey, int n) {
        return journey.read("orders" + n).mod(BigInteger.valueOf(ORDERS[n].length)).intValue();
    }

    static Order order(Journey journey, int n) {
        return ORDERS[n][Life.index(journey, n)];
    }

    static BigInteger count(Journey journey) {
        return journey.read("deliveries");
    }

    static int stage(Journey journey) {
        return Life.stage(Life.count(journey));
    }

    static int progress(Journey journey) {
        return Life.count(journey).mod(BigInteger.TEN).intValue();
    }

    static int reward(Journey journey, int n) {
        Order order = Life.order(journey, n);
        journey.add("orders" + n, 1);
        journey.add("deliveries", 1);
        int n2 = Life.progress(journey) == 0 ? 25 : 0;
        journey.add("coin", order.pay());
        journey.add("starlight", n2);
        return n2;
    }

    static int claim(Journey journey) {
        int n = journey.read("letters").min(BigInteger.valueOf(5L)).intValue();
        if (n > Life.stage(journey)) {
            return -1;
        }
        journey.add("letters", 1);
        return n;
    }

    record Order(String id, String name, int qty, int pay) {
    }
}

