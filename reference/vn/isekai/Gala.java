/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import vn.isekai.Rarity;
import vn.isekai.SkyIcons;
import vn.isekai.SmartDesk;

final class Gala {
    static final int[] COLOR = new int[]{-5324837, -10293062, -10305281, -4289281, -21416, -39300, -9112, -9240577, -31266, -4206};
    static final String[][] PIX = new String[][]{{"..........+++", ".........+WW+", "........+WW+.", ".......+WW+..", "......+WW+...", ".....+WW+....", "..G.+WW+.....", "..GGWW+......", "...GG+.......", "..G.GG.......", ".G...G.......", "G............"}, {"..........+++", ".........+WW+", ".........+WW+", "........+G++.", ".......+G+...", "......+G+....", ".....+G+.....", "....+G+......", "...+G+.......", "..+G+........", ".+G+.........", "+G+.........."}, {"...GGGG......", "..G...+GG....", "..+.....GG...", "..+......GG..", "..+.......G..", "..+.......GG.", "WWWWWWWWWWWW+", "..+.......GG.", "..+.......G..", "..+......GG..", "..+.....GG...", "..G...+GG....", "...GGGG......"}, {"........+.G..", ".......G.+.G.", "......G.+W+.G", "......G..+.G.", ".......GGGG..", "......GWG....", ".....GG......", "....GG.......", "...GG........", "..GG.........", ".GG..........", "GG..........."}, {".....+++.....", "....+WWW+....", "...G.+W+.G...", "..GG..+..GG..", ".GG.......GG.", ".G.........G.", ".G.........G.", ".GG.......GG.", "..GG.....GG..", "...GGGGGGG...", ".....GGG....."}, {"G...........G", ".G.........G.", ".G.........G.", "..G.......G..", "...G.....G...", "....GGGGG....", "......G......", ".....+++.....", "....+WWW+....", "....++W++....", ".....+++.....", "......+......"}, {".....GGG.....", "..GGG+++GGG..", "GG++WWWWW++GG", "G+WW+++++WW+G", "G+W++GGG++W+G", "G+W+++G+++W+G", "G+W+++G+++W+G", ".G+W+++++W+G.", ".G++W+++W++G.", "..G++WWW++G..", "...GG+++GG...", ".....GGG....."}, {"W...........W", "WW.........WW", "WWW.......WWW", "WWWW.....WWWW", "+WWWW...WWWW+", "..+WW+.+WW+..", ".WW+++.+++WW.", "..+WW+G+WW+..", "...++GGG++...", "..WW+.G.+WW..", "...+..G..+..."}};
    static final int WHITE = -723457;
    static final int GOLD = -11910;
    static final int VIOLET = -4348417;
    static final int MINT = -9767986;
    static final Map<SmartDesk, Long> start = new WeakHashMap<SmartDesk, Long>();

    Gala() {
    }

    static void icon(SmartDesk smartDesk, int n, int n2, int n3, int n4) {
        String[] stringArray = PIX[n];
        for (int i = 0; i < stringArray.length; ++i) {
            int n5 = 0;
            while (n5 < stringArray[i].length()) {
                int n6;
                char c = stringArray[i].charAt(n5);
                for (n6 = n5 + 1; n6 < stringArray[i].length() && stringArray[i].charAt(n6) == c; ++n6) {
                }
                if (c != '.') {
                    smartDesk.box(n2 - 6 + n5, n3 + i, n6 - n5, 1, c == 'W' ? -723457 : (c == 'G' ? -11910 : n4));
                }
                n5 = n6;
            }
        }
    }

    static String compact(int n) {
        if (n < 1000) {
            return "" + n;
        }
        int n2 = n < 1000000 ? 1000 : 1000000;
        int n3 = n % n2 / (n2 / 10);
        return n / n2 + (String)(n3 == 0 ? "" : "." + n3) + (n2 == 1000 ? "k" : "M");
    }

    static String health(int n, int n2) {
        return Gala.compact(n) + "/" + Gala.compact(n2);
    }

    static void mid(SmartDesk smartDesk, String string, int n, int n2, int n3, int n4) {
        int n5 = Math.min(n3, smartDesk.surface.font().m_92895_(string));
        smartDesk.label(string, n - n5 / 2, n2, n3, n4);
    }

    static void gem(SmartDesk smartDesk, int n, int n2, int n3, int n4) {
        for (int i = -n3; i <= n3; ++i) {
            int n5 = n3 - Math.abs(i);
            smartDesk.box(n - n5, n2 + i, 1 + 2 * n5, 1, n4);
        }
    }

    static void star(SmartDesk smartDesk, int n, int n2, int n3, int n4) {
        smartDesk.box(n - n3, n2, n3 * 2 + 1, 1, n4);
        smartDesk.box(n, n2 - n3, 1, 2 * n3 + 1, n4);
        smartDesk.box(n, n2, 1, 1, -723457);
    }

    static void face(SmartDesk smartDesk, int n, int n2, int n3, int n4, int n5, boolean bl) {
        smartDesk.box(n + 2, n2 + 2, n3, n4, -2147219694);
        smartDesk.box(n, n2 + 2, n3, n4 - 4, n5);
        smartDesk.box(n + 2, n2, n3 - 4, n4, n5);
        smartDesk.box(n + 1, n2 + 2, n3 - 2, n4 - 4, -15591376);
        smartDesk.box(n + 2, n2 + 1, n3 - 4, n4 - 2, -15591376);
        for (int i = 0; i < 10; ++i) {
            int n6 = (bl ? 104 : 68) - i * 6;
            int n7 = (n4 - 4) * i / 10;
            int n8 = (n4 - 4) * (i + 1) / 10;
            smartDesk.box(n + 2, n2 + 2 + n7, n3 - 4, n8 - n7, n5 & 0xFFFFFF | n6 << 24);
        }
        smartDesk.box(n + 4, n2 + 2, n3 - 8, 1, 0x36FFFFFF);
        smartDesk.box(n + 3, n2 + n4 - 4, n3 - 6, 1, 0x46FFFFFF);
    }

    static void card(SmartDesk smartDesk, SmartDesk.Row row, int n, int n2, int n3, int n4, int n5, long l) {
        int n6;
        int n7;
        boolean bl;
        boolean bl2 = row.id().startsWith("flip");
        boolean bl3 = row.id().startsWith("sold");
        String[] stringArray = row.label().split("[|]", -1);
        if (!bl2 && stringArray.length != 6) {
            return;
        }
        boolean bl4 = !bl2 && stringArray[5].equals("1") && l < 760L;
        double d = bl4 ? (double)l / 760.0 : 1.0;
        boolean bl5 = bl2 || d < 0.5;
        boolean bl6 = bl = !bl3 && !bl4 && smartDesk.mouseX >= n2 && smartDesk.mouseX < n2 + n4 && smartDesk.mouseY >= n3 && smartDesk.mouseY < n3 + n5;
        if (!bl3 && !bl4) {
            smartDesk.zones.add(new SmartDesk.Hot(n2, n3, n4, n5, row.id()));
        }
        int n8 = n2 + n4 / 2;
        int n9 = n3 + n5 / 2;
        int n10 = Math.max(9, (int)Math.round((double)n4 * Math.abs(Math.cos(d * Math.PI))));
        int n11 = n8 - n10 / 2;
        int n12 = n7 = bl5 ? 0 : Integer.parseInt(stringArray[0]);
        int n13 = bl3 ? -9338473 : (bl5 ? (bl ? -11910 : -4348417) : COLOR[n7 - 1]);
        int n14 = (int)(Math.sin(Math.PI * d) * 3.0) + (bl ? 1 : 0);
        n9 -= n14;
        Gala.face(smartDesk, n11, n3 -= n14, n10, n5, n13, bl || bl4);
        if (n10 < 20) {
            return;
        }
        if (bl5) {
            var24_22 = Math.min(n10 / 3, Math.min(19, n5 / 3));
            Gala.gem(smartDesk, n8, n9 - 3, var24_22, n13);
            Gala.gem(smartDesk, n8, n9 - 3, var24_22 - 1, -15132875);
            Gala.gem(smartDesk, n8, n9 - 3, var24_22 - 4, -11648904);
            Gala.star(smartDesk, n8, n9 - 3, Math.min(7, var24_22 - 5), -11910);
            if (n10 > 54) {
                smartDesk.label("0" + (n + 1), n11 + 6, n3 + 5, 18, n13);
                Gala.star(smartDesk, n11 + n10 - 10, n3 + 9, 2, -11910);
                Gala.mid(smartDesk, bl ? "L\u1eadt mi\u1ec5n ph\u00ed" : "B\u00ed \u1ea9n", n8, n3 + n5 - 14, n10 - 6, -723457);
            }
        } else if (n10 >= 42) {
            int n15;
            var24_22 = Integer.parseInt(stringArray[4]);
            int n16 = n15 = n5 >= 78 ? 18 : 11;
            if (n5 >= 65) {
                Gala.icon(smartDesk, var24_22, n8, n3 + 5, n13);
            }
            if (n5 >= 65 && n10 >= 76) {
                smartDesk.label("\u2212" + stringArray[3] + "%", n11 + 5, n3 + 6, 29, -11910);
            }
            n6 = n3 + Math.max(4, (n5 - 36) / 2 + (n5 >= 65 ? 6 : 0));
            Gala.mid(smartDesk, Rarity.NAME[n7 - 1], n8, n6, n10 - 7, n13);
            Gala.mid(smartDesk, stringArray[1], n8, n6 + 12, n10 - 7, -723457);
            Gala.mid(smartDesk, (String)(bl3 ? "\u0110\u00c3 MUA" : stringArray[2] + " xu" + (String)(n5 < 65 ? "  \u2212" + stringArray[3] + "%" : "")), n8, n6 + 25, n10 - 6, bl3 ? -7036744 : -11910);
        }
        if (!bl2 && stringArray[5].equals("1") && l >= 470L && l < 1300L) {
            double d2 = (double)(l - 470L) / 830.0;
            for (n6 = 0; n6 < 12; ++n6) {
                double d3 = (double)n6 * Math.PI / 6.0;
                Gala.star(smartDesk, n8 + (int)(Math.cos(d3) * (double)(n10 / 2 - 5) * d2), n9 + (int)(Math.sin(d3) * (double)(n5 / 2 - 5) * d2), d2 > 0.8 ? 1 : 2, n13);
            }
        }
    }

    static void market(SmartDesk smartDesk, List<SmartDesk.Row> list, String string, long l) {
        int n;
        int n2 = smartDesk.x;
        int n3 = smartDesk.y;
        int n4 = smartDesk.w;
        int n5 = smartDesk.h;
        smartDesk.box(n2 + 4, n3 + 23, n4 - 8, n5 - 26, -15986655);
        Gala.mid(smartDesk, string, n2 + n4 / 2, n3 + 26, n4 - 14, -11910);
        int n6 = (n4 - 30) / 3;
        int n7 = (n5 - 72) / 2;
        for (n = 0; n < 6; ++n) {
            Gala.card(smartDesk, list.get(n), n, n2 + 9 + n % 3 * (n6 + 6), n3 + 40 + n / 3 * (n7 + 5), n6, n7, l);
        }
        n = n3 + n5 - 23;
        smartDesk.button("odds", "T\u1ef7 l\u1ec7", n2 + 8, n, 52, 18, -4348417, 2, false);
        smartDesk.button("shop", "C\u1eeda h\u00e0ng", n2 + 63, n, 76, 18, -9767986, 7, false);
        smartDesk.button("flipall", "L\u1eadt c\u1ea3 6", n2 + 142, n, 62, 18, -11910, 2, false);
        smartDesk.button("!close", "\u0110\u00f3ng", n2 + n4 - 64, n, 55, 18, -723457, -1, false);
    }

    static void ritual(SmartDesk smartDesk, String string, boolean bl, long l) {
        int n;
        int n2 = smartDesk.x;
        int n3 = smartDesk.y;
        int n4 = smartDesk.w;
        int n5 = smartDesk.h;
        int n6 = n2 + n4 / 2;
        int n7 = n3 + n5 / 2 - 3;
        boolean bl2 = l >= 2400L;
        double d = Math.min(1.0, (double)l / 2400.0);
        int n8 = bl2 ? (bl ? -9767986 : -28066) : (d < 0.6 ? -4348417 : -11910);
        smartDesk.box(n2 + 4, n3 + 23, n4 - 8, n5 - 27, -16117984);
        int n9 = Math.min(66, (n5 - 90) / 2);
        if (l >= 2360L && l < 2670L) {
            smartDesk.box(n2 + 4, n3 + 23, n4 - 8, n5 - 27, (int)((double)(2670L - l) * 0.44) << 24 | n8 & 0xFFFFFF);
        }
        for (n = 0; n < 3; ++n) {
            for (int i = 0; i < 32; ++i) {
                double d2 = Math.PI * 2 * (double)i / 32.0 + (double)(n == 1 ? -1 : 1) * (0.6 + d * 3.0) * (double)l * 0.001;
                double d3 = (double)(n9 - 4 - n * 6) * (1.0 - 0.55 * d) + (bl2 ? (double)n9 * 0.46 : 0.0);
                int n10 = n6 + (int)(Math.cos(d2) * d3);
                int n11 = n7 + (int)(Math.sin(d2) * d3);
                if (i % 8 == 0) {
                    Gala.star(smartDesk, n10, n11, 2, n8);
                    continue;
                }
                smartDesk.box(n10, n11, 1, 1, n8);
            }
        }
        for (n = 0; n < 22; ++n) {
            double d4 = (double)n * 2.39996;
            double d5 = (double)n9 * (bl2 ? Math.min(1.0, (double)(l - 2400L) / 580.0) : 1.0 - (double)((l + (long)(n * 129)) % 900L) / 900.0);
            smartDesk.box(n6 + (int)(Math.cos(d4) * d5), n7 + (int)(Math.sin(d4) * d5), 2, 2, n8);
        }
        n = bl2 ? 24 : 16 + (int)(Math.sin(d * d * 44.0) * 3.0);
        Gala.gem(smartDesk, n6, n7, n - 1, n8);
        Gala.gem(smartDesk, n6, n7, n - 2, -15198152);
        SkyIcons.draw(smartDesk.gui, bl2 ? (bl ? 12 : 5) : 2, n6 - n / 2, n7 - n / 2, n);
        Gala.mid(smartDesk, bl2 ? (bl ? "TH\u00c0NH C\u00d4NG" : "GI\u1eee NGUY\u00caN C\u1ea4P") : (d < 0.4 ? "D\u1eaaN TINH L\u1ef0C" : (d < 0.8 ? "H\u1ed8I T\u1ee4" : "KHAI \u1ea4N")), n6, n3 + 29, n4 - 24, n8);
        Gala.mid(smartDesk, bl2 ? string : "\u0110ang r\u00e8n trang b\u1ecb\u2026", n6, n3 + n5 - 32, n4 - 20, -723457);
        smartDesk.box(n2 + 18, n3 + n5 - 15, n4 - 36, 3, -13025186);
        smartDesk.box(n2 + 18, n3 + n5 - 15, (int)((double)(n4 - 36) * d), 3, n8);
    }

    static void results(SmartDesk smartDesk) {
        if (smartDesk.kind == 2) {
            long l;
            String string;
            boolean bl;
            String string2 = String.valueOf(SmartDesk.awaiting);
            ArrayList<SmartDesk.Row> arrayList = SmartDesk.reply;
            if (("night".equals(string2) || string2.startsWith("flip") || string2.startsWith("sold")) && arrayList.size() == 7) {
                long l2 = Gala.elapsed(smartDesk);
                Gala.market(smartDesk, arrayList.subList(1, 7), arrayList.get(0).label(), l2);
                return;
            }
            if ("ok_polish".equals(string2) && !arrayList.isEmpty() && ((bl = (string = arrayList.get(0).label()).contains("R\u00e8n th\u00e0nh c\u00f4ng")) || string.contains("Gi\u1eef nguy\u00ean +")) && (l = Gala.elapsed(smartDesk)) < 3550L) {
                Gala.ritual(smartDesk, string, bl, l);
                return;
            }
        }
        smartDesk.results();
    }

    static long elapsed(SmartDesk smartDesk2) {
        long l = System.nanoTime();
        return (l - start.computeIfAbsent(smartDesk2, smartDesk -> l)) / 1000000L;
    }
}

