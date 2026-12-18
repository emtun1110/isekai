/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.Album;
import vn.isekai.Rarity;

final class SkyCard {
    SkyCard() {
    }

    static void fill(Album.Ink ink, int n, int n2, int n3, int n4, int n5) {
        ink.box(n, n2, n3, n4, n5, n5);
    }

    static void star(Album.Ink ink, int n, int n2, int n3, int n4) {
        SkyCard.fill(ink, n - n3, n2, n3 * 2 + 1, 1, n4);
        SkyCard.fill(ink, n, n2 - n3, 1, n3 * 2 + 1, n4);
        if (n3 >= 4) {
            SkyCard.fill(ink, n - 1, n2 - 1, 3, 3, -1569);
        }
    }

    static int mix(int n, int n2, int n3) {
        int n4 = 100 - n3;
        return 0xFF000000 | ((n >> 16 & 0xFF) * n4 + (n2 >> 16 & 0xFF) * n3) / 100 << 16 | ((n >> 8 & 0xFF) * n4 + (n2 >> 8 & 0xFF) * n3) / 100 << 8 | ((n & 0xFF) * n4 + (n2 & 0xFF) * n3) / 100;
    }

    static void draw(Album.Ink ink, int n, int n2, int n3, long l) {
        int n4;
        int n5;
        int n6;
        int n7;
        int n8;
        int n9 = n3 - 1;
        int n10 = Rarity.LIGHT[n9];
        int n11 = Rarity.EDGE[n9];
        int n12 = Rarity.SKY[n9];
        int n13 = 216;
        int n14 = 37;
        int n15 = n3 >= 6 ? SkyCard.mix(n10, -1, (int)(25.0 + 25.0 * Math.sin((double)l * 0.003))) : n10;
        ink.box(n + 4, n2, n13 - 8, n14, n15, n11);
        ink.box(n, n2 + 4, n13, n14 - 8, n15, n11);
        ink.box(n + 2, n2 + 2, n13 - 4, n14 - 4, n15, n11);
        ink.box(n + 1, n2 + 5, n13 - 2, n14 - 10, n12, -16052191);
        ink.box(n + 5, n2 + 1, n13 - 10, n14 - 2, n12, -16249827);
        if (n3 >= 4) {
            for (n8 = 0; n8 < n3 * 2; ++n8) {
                n7 = 9 + (n8 * 53 + 19 * n9) % 198;
                int n16 = 3 + (n8 * 13 + n9) % 30;
                SkyCard.fill(ink, n + n7, n2 + n16, 1, 1, SkyCard.mix(n12, n10, 20 + (int)(12.0 * Math.sin((double)l * 0.002 + (double)n8))));
            }
        }
        if (n3 >= 7) {
            n8 = (int)(l / 20L % 186L);
            for (n7 = 0; n7 < 3; ++n7) {
                SkyCard.fill(ink, n + 8 + n8 + n7 * 5, n2, 5, 1, SkyCard.mix(n10, -1, 20 + 30 * n7));
            }
            SkyCard.star(ink, n + 6, n2 + 5, 3, n15);
            SkyCard.star(ink, n + n13 - 7, n2 + 5, 3, n15);
            SkyCard.star(ink, n + 6, n2 + n14 - 6, 3, n11);
            SkyCard.star(ink, n + n13 - 7, n2 + n14 - 6, 3, n11);
        }
        for (n8 = -10; n8 <= 10; ++n8) {
            n7 = 10 - Math.abs(n8);
            SkyCard.fill(ink, n + 22 - n7, n2 + 18 + n8, 2 * n7 + 1, 1, SkyCard.mix(n10, n11, (n8 + 10) * 5));
            if (n7 < 2) continue;
            SkyCard.fill(ink, n + 24 - n7, n2 + 18 + n8, 2 * n7 - 3, 1, n12);
        }
        SkyCard.star(ink, n + 22, n2 + 18, 2 + n3 / 3, n15);
        if (n3 >= 8) {
            for (n8 = 0; n8 < 16; ++n8) {
                double d = (double)l * 0.001 + (double)n8 * Math.PI / 8.0;
                int n17 = (int)Math.round(15.0 * Math.cos(d));
                n6 = (int)Math.round(5.0 * Math.sin(d) - (double)n17 * 0.4);
                SkyCard.fill(ink, n + 22 + n17, n2 + 18 + n6, n8 == 0 ? 2 : 1, n8 == 0 ? 2 : 1, n8 == 0 ? -1 : n15);
            }
        }
        if (n3 >= 9) {
            for (n8 = 0; n8 < 28; ++n8) {
                double d = 2.0 + (double)n8 * 0.39;
                double d2 = (double)n8 * 0.27 + (double)l * 0.0018;
                n5 = (int)(Math.cos(d2) * d);
                n4 = (int)(Math.sin(d2) * d);
                int n18 = SkyCard.mix(n11, n15, 35 + n8 * 2);
                for (int n19 : new int[]{-1, 1}) {
                    SkyCard.fill(ink, n + 22 + n19 * n5, n2 + 18 + n19 * n4, 1, 1, n18);
                }
            }
            if (n3 == 10) {
                SkyCard.star(ink, n + 22, n2 + 18, 5, -1);
                SkyCard.star(ink, n + 37, n2 + 8, 2, n15);
            }
        }
        SkyCard.fill(ink, n + 41, n2 + 7, 1, 23, SkyCard.mix(n12, n10, 52));
        ink.label(Rarity.MOTIF[n9], n + 111, n2 + 7, 124, n15);
        ink.label(Rarity.NAME[n9] + "   \u2022   " + Rarity.EFFECT[n9], n + 111, n2 + 21, 129, -461057);
        ink.label("" + n3, n + 193, n2 + 10, 21, n15);
        for (n8 = 0; n8 < 10; ++n8) {
            SkyCard.fill(ink, n + 179 + 3 * n8, n2 + 24, 2, 3, n8 < n3 ? n15 : -12894635);
        }
        if (n3 >= 9) {
            for (int n17 : new int[]{-1, 1}) {
                n6 = n + (n17 > 0 ? n13 : 0);
                for (n5 = 0; n5 < 4; ++n5) {
                    n4 = (n3 == 10 ? 15 : 10) - n5 * 3;
                    SkyCard.fill(ink, n6 + (n17 == 1 ? 1 : -n4 - 1), n2 + 11 + n5 * 4, n4, 2, SkyCard.mix(n15, n11, n5 * 27));
                }
                if (n3 != 10) continue;
                SkyCard.star(ink, n6 + n17 * 19, n2 + 11, 3, n15);
            }
        }
    }
}

