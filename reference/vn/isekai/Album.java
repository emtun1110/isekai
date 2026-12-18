/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import vn.isekai.HudArt;
import vn.isekai.Pix;
import vn.isekai.Spirits;

final class Album {
    static final int W = 306;
    static final int H = 214;
    static final int WHITE = -2588;
    static final int GOLD = -12411;
    static final int LILAC = -3620371;
    static final int BLUE = -7869441;
    static final String[] PAGE = new String[]{"Linh th\u00fa", "Du k\u00fd", "\u0110\u1ed5i qu\u00e0"};

    Album() {
    }

    static int hit(int n, int n2, int n3) {
        int n4;
        if (n2 >= 279 && n2 < 299 && n3 >= 4 && n3 < 23) {
            return 99;
        }
        for (n4 = 0; n4 < 3; ++n4) {
            if (n2 < 10 + 96 * n4 || n2 >= 104 + 96 * n4 || n3 < 26 || n3 >= 44) continue;
            return 70 + n4;
        }
        if (n == 0 || n == 3 || n == 4) {
            if (n3 >= 184 && n3 < 204 && (n2 >= 10 && n2 < 78 || n2 >= 228 && n2 < 296)) {
                return n2 < 78 ? 21 : 22;
            }
            for (n4 = 0; n4 < 4; ++n4) {
                if (n2 < 10 + n4 * 72 || n2 >= 80 + n4 * 72 || n3 < 51 || n3 >= 154) continue;
                return n4 + (n == 0 ? 0 : (n - 2) * 4);
            }
            if (n2 >= 81 && n2 < 225 && n3 >= 184 && n3 < 204) {
                return 20;
            }
        } else {
            n4 = n == 1 ? 6 : 4;
            int n5 = n == 1 ? 20 : 28;
            for (int i = 0; i < n4 * 2; ++i) {
                int n6 = 10 + i % 2 * 144;
                int n7 = 51 + i / 2 * n5;
                if (n2 < n6 || n2 >= n6 + 142 || n3 < n7 || n3 >= n7 + n5 - 2) continue;
                return 30 + i;
            }
        }
        return -1;
    }

    static void cell(Ink ink, int n, int n2, int n3, int n4, int n5, boolean bl) {
        ink.box(n, n2, n3, n4, n5, n5);
        ink.box(n + 1, n2 + 1, n3 - 2, n4 - 2, bl ? -12500885 : -14539453, bl ? -14147008 : -15527124);
    }

    static void draw(Ink ink, Spirits.State state, int n, int n2, int n3, int n4, int n5, long l) {
        int n6;
        int n7;
        int n8;
        ink.box(n2, n3, 306, 214, -12411, -8300403);
        ink.box(n2 + 1, n3 + 1, 304, 212, -14213827, -16051413);
        ink.box(n2 + 4, n3 + 4, 298, 206, -11520680, -14208173);
        ink.box(n2 + 5, n3 + 5, 296, 204, -15066055, -15921112);
        ink.label("V\u1eccNG TINH", n2 + 50, n3 + 11, 82, -12411);
        ink.label("H\u1ea1t sao  " + state.seeds(), n2 + 220, n3 + 11, 102, -12411);
        ink.label("\u00d7", n2 + 289, n3 + 11, 13, n4 == 99 ? -26215 : -3620371);
        for (n8 = 0; n8 < 3; ++n8) {
            n7 = n2 + 10 + 96 * n8;
            n6 = n8 == (n > 2 ? 0 : n) || n4 == 70 + n8 ? 1 : 0;
            Album.cell(ink, n7, n3 + 26, 94, 18, n8 == n ? -12411 : -12103305, n6 != 0);
            ink.label(PAGE[n8] + (String)(n8 == 1 ? "  " + Integer.bitCount(state.mask()) + "/12" : ""), n7 + 47, n3 + 31, 87, n6 != 0 ? -12411 : -3620371);
        }
        if (n == 0 || n == 3 || n == 4) {
            for (n7 = n8 = n == 0 ? 0 : (n - 2) * 4; n7 < n8 + 4; ++n7) {
                n6 = n2 + 10 + (n7 - n8) * 72;
                int n9 = n6 + 35;
                boolean bl = state.pet() == n7;
                boolean bl2 = state.open(n7);
                Album.cell(ink, n6, n3 + 51, 70, 103, bl || n4 == n7 ? Spirits.COLOR[n7] : -11778201, bl || n4 == n7);
                ink.label(Spirits.NAME[n7], n9, n3 + 56, 62, Spirits.COLOR[n7]);
                Pix.draw(ink, n7, n9 - 24, n3 + 65 + (int)Math.round(1.5 * Math.sin((double)l * 0.003 + (double)n7 * 1.4)), 48, (l + (long)(817 * n7)) % 4000L < 155L);
                ink.label(Spirits.SPECIES[n7], n9, n3 + 114, 63, -2588);
                ink.label((String)(bl2 ? "B\u1eadc " + (1 + state.bond(n7) / 20) : state.how(n7)), n9, n3 + 126, 62, bl2 ? Spirits.COLOR[n7] : -3620371);
                ink.label(bl ? "\u0110ang \u0111i c\u00f9ng" : (bl2 ? "Ch\u1ecdn" : "Ch\u01b0a m\u1edf"), n9, n3 + 140, 63, bl ? -12411 : (bl2 ? -2588 : -3620371));
            }
            n7 = n4 >= n8 && n4 < n8 + 4 ? n4 : state.pet();
            ink.label(Spirits.NAME[n7] + "  \u2022  " + Spirits.EFFECT[n7], n2 + 153, n3 + 160, 278, Spirits.COLOR[n7]);
            ink.label(state.open(n7) ? "G\u1eafn b\u00f3  " + state.bond(n7) % 20 + "/20   \u2022   H\u1ed3i chi\u00eau  " + Spirits.timer(state.bond(n7)) + "s" : "\u0110i\u1ec1u ki\u1ec7n  \u2022  " + state.how(n7), n2 + 153, n3 + 172, 273, -3620371);
            Album.cell(ink, n2 + 10, n3 + 184, 68, 20, -7869441, n4 == 21);
            Album.cell(ink, n2 + 228, n3 + 184, 68, 20, -7869441, n4 == 22);
            ink.label("\u2039  Tr\u01b0\u1edbc", n2 + 44, n3 + 190, 62, -2588);
            ink.label("Trang " + (n8 / 4 + 1) + "/3  \u203a", n2 + 262, n3 + 190, 63, -2588);
            Album.cell(ink, n2 + 81, n3 + 184, 144, 20, state.cd() == 0 ? -12411 : -11974791, n4 == 20);
            ink.label((String)(state.cd() > 0 ? "H\u1ed3i chi\u00eau  " + state.cd() + "s" : "Ch\u00fac ph\u00fac  \u2022  Alt + B"), n2 + 153, n3 + 190, 137, state.cd() == 0 ? -12411 : -3620371);
        } else if (n == 1) {
            for (n8 = 0; n8 < 12; ++n8) {
                n7 = n2 + 10 + n8 % 2 * 144;
                n6 = n3 + 51 + n8 / 2 * 20;
                boolean bl = (state.mask() & 1 << n8) != 0;
                Album.cell(ink, n7, n6, 142, 18, bl ? -11363175 : -13026990, n4 == 30 + n8 || n5 == n8);
                ink.label((String)(bl ? "\u2726" : "" + (n8 + 1)), n7 + 13, n6 + 5, 17, bl ? -12411 : -3620371);
                ink.label(Spirits.STAMPS[n8], n7 + 80, n6 + 5, 114, bl ? -6425648 : -2588);
            }
            n8 = n4 >= 30 && n4 < 42 ? n4 - 30 : n5;
            ink.label(n8 >= 0 && n8 < 12 ? Spirits.HINT[n8] : "Ch\u1ecdn m\u1ed9t d\u1ea5u \u0111\u1ec3 xem c\u00e1ch kh\u00e1m ph\u00e1", n2 + 153, n3 + 177, 283, -2588);
            ink.label("M\u1ed7i d\u1ea5u +1 H\u1ea1t sao  \u2022  \u0110\u1ee7 b\u1ed9 th\u01b0\u1edfng th\u00eam 8", n2 + 153, n3 + 192, 282, -12411);
        } else {
            for (n8 = 0; n8 < 8; ++n8) {
                n7 = n2 + 10 + n8 % 2 * 144;
                n6 = n3 + 51 + n8 / 2 * 28;
                boolean bl = state.seeds() >= Spirits.COST[n8];
                boolean bl3 = n5 == n8;
                Album.cell(ink, n7, n6, 142, 26, bl3 ? -12411 : -11451292, bl3 || n4 == 30 + n8);
                ink.label(bl3 ? "X\u00e1c nh\u1eadn \u0111\u1ed5i" : Spirits.GIFTS[n8], n7 + 71, n6 + 4, 130, bl3 ? -12411 : -2588);
                ink.label(Spirits.COST[n8] + " H\u1ea1t sao", n7 + 71, n6 + 14, 128, bl ? -12411 : -1074771);
            }
            ink.label("M\u1ed7i 20 \u0111i\u1ec3m g\u1eafn b\u00f3 nh\u1eadn 1 H\u1ea1t sao", n2 + 153, n3 + 168, 278, -7869441);
            ink.label("C\u00e2u c\u00e1 +2   \u2022   Giao h\u00e0ng +3   \u2022   T\u1ea7ng m\u1edbi +4 / boss +8", n2 + 153, n3 + 181, 281, -3620371);
            ink.label(n5 < 0 ? "Ch\u1ecdn qu\u00e0, b\u1ea5m l\u1ea7n n\u1eefa \u0111\u1ec3 x\u00e1c nh\u1eadn" : "Ch\u1eeba \u00f4 tr\u1ed1ng tr\u01b0\u1edbc khi x\u00e1c nh\u1eadn \u0111\u1ed5i", n2 + 153, n3 + 194, 278, -12411);
        }
    }

    static interface Ink
    extends HudArt.Canvas {
        public void box(int var1, int var2, int var3, int var4, int var5, int var6);

        public void portrait(int var1, int var2, int var3, int var4, boolean var5);
    }
}

