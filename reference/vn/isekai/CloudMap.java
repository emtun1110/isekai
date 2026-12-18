/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.CloudCast;
import vn.isekai.Lantern;
import vn.isekai.Readout;
import vn.isekai.SmartDesk;
import vn.isekai.Style;

final class CloudMap {
    static final String[] N = new String[]{"B\u01b0u tr\u1ea1m", "Chu\u00f4ng Gi\u00f3", "H\u1ed3 L\u01b0u Ly", "\u0110i\u1ec7n Nguy\u1ec7t", "Ch\u1ee3 \u0110\u00e8n Hoa", "V\u01b0\u1eddn M\u1ed9c", "B\u1ebfn bu\u1ed3m", "C\u1ea7u \u0111\u00e8n", "L\u1ea7u Hoa", "\u0110\u00e0i Sao"};
    static final String[] TASK = new String[]{"Th\u01b0 gi\u00f3", "Chu\u00f4ng Gi\u00f3", "C\u00e2u c\u00e1", "\u0110\u01b0\u1eddng sao", "Pha tr\u00e0", "V\u01b0\u1eddn \u00f4 s\u00e1ng", "L\u00e1i bu\u1ed3m", "Th\u1eafp \u0111\u00e8n", "\u0110\u00f3ng d\u1ea5u", "\u0110\u00f3ng d\u1ea5u"};
    static final String[] ID = new String[]{"mdgame0", "moon", "moon", "moon", "mdgame1", "mdgame2", "mdgame3", "mdlight", "mdpair", "mdpair"};
    static final int[][] XZ = new int[][]{{-2, 7}, {-38, 5}, {38, 7}, {0, -29}, {-4, 37}, {-29, 40}, {29, 40}, {0, 50}, {-27, 20}, {27, 20}};
    static final int[][] P = new int[][]{{77, 56}, {25, 56}, {129, 56}, {77, 15}, {77, 94}, {38, 105}, {116, 105}, {77, 117}, {38, 81}, {116, 81}};
    static final int[] GL = new int[]{15, 13, 6, 14, 11, 17, 19, 16, 17, 14};
    static int pin = -1;
    static int friend = -1;
    static final int[] coats = new int[]{-2532500, -12934213, -6764459, -1273285, -15020, -10830358, -5072650, -1214093, -10236281, -9066759};

    CloudMap() {
    }

    static String guide(int n, int n2) {
        int n3 = CloudCast.POS[friend][0] - n;
        int n4 = CloudCast.POS[friend][1] - n2;
        if (n3 * n3 + n4 * n4 <= 10) {
            return "\u0110\u00e3 \u0111\u1ebfn \u2022 Nh\u1ea5p ph\u1ea3i \u0111\u1ec3 n\u00f3i chuy\u1ec7n";
        }
        return (String)(n3 == 0 ? "" : (n3 > 0 ? "\u0110\u00f4ng " : "T\u00e2y ") + Math.abs(n3) + "  ") + (String)(n4 == 0 ? "" : (n4 > 0 ? "Nam " : "B\u1eafc ") + Math.abs(n4));
    }

    static void people(SmartDesk smartDesk, Lantern.State state) {
        int n = (smartDesk.w - 22) / 2;
        state.hint = "Ch\u1ecdn m\u1ed9t ng\u01b0\u1eddi \u0111\u1ec3 HUD ch\u1ec9 \u0111\u01b0\u1eddng tr\u00ean \u0111\u1ea3o.";
        for (int i = 0; i < 10; ++i) {
            int n2 = smartDesk.x + 9 + i % 2 * (n + 4);
            int n3 = smartDesk.y + 48 + i / 2 * 22;
            int n4 = coats[i];
            boolean bl = Lantern.hot(smartDesk, n2, n3, n, 20);
            smartDesk.button("~pal" + i, "", n2, n3, n, 20, n4, -1, false);
            smartDesk.box(n2, n3, n, 20, bl || friend == i ? -14397339 : -15192509);
            smartDesk.box(n2, n3 + 2, 2, 16, n4);
            Style.glyph(smartDesk, friend == i ? 22 : 0, n2 + 6, n3 + 6, n4, 1);
            smartDesk.label(CloudCast.NAME[i] + " \u2022 " + CloudCast.ROLE[i], n2 + 17, n3 + 5, n - 19, friend == i ? -12933 : -722689);
            if (!bl) continue;
            state.hint = "X " + CloudCast.POS[i][0] + "  Z " + CloudCast.POS[i][1] + "   \u2022   Ch\u1ecdn \u0111\u1ec3 ghim";
        }
        Lantern.chip(smartDesk, 9, 159, 64, 17, "~isle", "B\u1ea3n \u0111\u1ed3", -6829825, false);
        Lantern.chip(smartDesk, 76, 159, 78, 17, "mdcircle", "\u0110\u1ed1 vui", -12933, false);
        Lantern.chip(smartDesk, 157, 159, 75, 17, "mde", "Th\u01b0 t\u1eeb tr\u1eddi", -27768, false);
        Lantern.chip(smartDesk, 235, 159, smartDesk.w - 244, 17, "~unpin", friend < 0 ? "Ch\u01b0a ghim" : "B\u1ecf ghim", -9771836, false);
    }

    static void line(SmartDesk smartDesk, int n, int n2, int n3, int n4) {
        int n5 = P[n3][0];
        int n6 = P[n3][1];
        int n7 = P[n4][0];
        int n8 = P[n4][1];
        int n9 = Math.max(Math.abs(n7 - n5), Math.abs(n8 - n6));
        for (int i = 0; i <= n9; i += 2) {
            smartDesk.box(n + n5 + (n7 - n5) * i / n9, n2 + n6 + (n8 - n6) * i / n9, 2, 2, -11963001);
        }
    }

    static String bearing(int n, int n2, int n3) {
        int n4 = XZ[n][0] - n2;
        int n5 = XZ[n][1] - n3;
        if (n4 * n4 + n5 * n5 <= 12) {
            return "\u0110\u00e3 t\u1edbi \u2022 Alt+V m\u1edf b\u1ea3n \u0111\u1ed3";
        }
        return (String)(n4 == 0 ? "" : (n4 > 0 ? "\u0110\u00f4ng " : "T\u00e2y ") + Math.abs(n4) + "  ") + (String)(n5 == 0 ? "" : (n5 > 0 ? "Nam " : "B\u1eafc ") + Math.abs(n5));
    }

    static void draw(SmartDesk smartDesk, Lantern.State state) {
        int n;
        int n2;
        int n3 = smartDesk.x + 9;
        int n4 = smartDesk.y + 48;
        int n5 = 166;
        int n6 = smartDesk.w - n5 - 9;
        smartDesk.box(n3, n4, 152, 128, -15718855);
        int[][] nArrayArray = new int[][]{{0, 1}, {0, 2}, {0, 3}, {1, 3}, {2, 3}, {0, 4}, {1, 5}, {2, 6}, {4, 5}, {4, 6}, {4, 7}, {1, 8}, {8, 5}, {2, 9}, {9, 6}};
        int n7 = nArrayArray.length;
        for (n2 = 0; n2 < n7; ++n2) {
            int[] nArray = nArrayArray[n2];
            CloudMap.line(smartDesk, n3, n4, nArray[0], nArray[1]);
        }
        smartDesk.label("B\u1eafc", n3 + 6, n4 + 5, 24, -4797992);
        for (n = 0; n < N.length; ++n) {
            n7 = n3 + P[n][0];
            n2 = n4 + P[n][1];
            boolean bl = n == pin;
            boolean bl2 = Lantern.hot(smartDesk, n7 - 10, n2 - 10, 20, 20);
            int n8 = bl ? -12933 : (bl2 ? -722689 : (n == 8 ? -27768 : (n == 9 ? -12933 : (n == 5 ? -9771836 : (n == 6 ? -6829825 : (n == 4 ? -27768 : -7479314))))));
            smartDesk.button("~spot" + n, "", n7 - 10, n2 - 10, 20, 20, n8, -1, false);
            smartDesk.box(n7 - 10, n2 - 10, 20, 20, -15720658);
            for (int i = -9; i <= 9; ++i) {
                int n9 = (int)Math.sqrt(85 - i * i);
                smartDesk.box(n7 - n9, n2 + i, 1 + n9 * 2, 1, Math.abs(i) == 9 ? n8 : (bl ? -8893396 : -14592664));
            }
            Style.glyph(smartDesk, GL[n], n7 - 3, n2 - 3, n8, 1);
            if (!bl2) continue;
            state.hint = N[n] + " \u2022 " + TASK[n] + "  /  Ghim tr\u00ean HUD";
        }
        n = pin < 0 ? 0 : pin;
        int n10 = n7 = Readout.get(13) < 0 ? 1 : 0;
        if (n7 != 0) {
            n2 = n3 + 77 + Math.max(-69, Math.min(69, (int)((double)Readout.get(7) * 1.32)));
            int n11 = n4 + 53 + Math.max(-48, Math.min(70, (int)((double)Readout.get(8) * 1.24)));
            smartDesk.box(n2 - 2, n11 - 2, 5, 5, -15588554);
            smartDesk.box(n2 - 1, n11 - 1, 3, 3, -722689);
        }
        smartDesk.label(pin < 0 ? "M\u00c2Y \u0110\u00c0O" : N[n], smartDesk.x + n5, smartDesk.y + 50, n6, -12933);
        smartDesk.label((String)(pin < 0 ? "B\u1ea5m bi\u1ec3u t\u01b0\u1ee3ng \u0111\u1ec3 ghim" : "X " + XZ[n][0] + "   Z " + XZ[n][1]), smartDesk.x + n5, smartDesk.y + 63, n6, -4797992);
        Lantern.chip(smartDesk, n5, 77, n6, 18, n7 != 0 ? (pin < 0 ? "mdstory" : ID[n]) : "dao", n7 != 0 ? (pin < 0 ? "Truy\u1ec7n \u0111\u1ea3o" : TASK[n]) : "L\u00ean \u0111\u1ea3o", -9771836, true);
        Lantern.chip(smartDesk, n5, 97, n6, 18, "md", "Nh\u1eadt tr\u00ecnh \u2022 5 vi\u1ec7c", -6829825, false);
        Lantern.chip(smartDesk, n5, 117, 56, 18, "mdfriends", "S\u1ed5 b\u1ea1n", -27768, false);
        Lantern.chip(smartDesk, n5 + 59, 117, n6 - 59, 18, "~people", "T\u00ecm b\u1ea1n", -9771836, false);
        Lantern.chip(smartDesk, n5, 137, n6, 18, "maydao", "B\u1ebfn & tr\u1edf v\u1ec1", -12933, false);
        Lantern.chip(smartDesk, n5, 157, n6, 18, pin < 0 ? "moon" : "~unpin", pin < 0 ? "H\u1ed9i Tr\u0103ng" : "B\u1ecf ghim", -9771836, false);
    }
}

