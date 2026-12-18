/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Iterator;
import vn.isekai.Agenda;
import vn.isekai.Album;
import vn.isekai.Atlas;
import vn.isekai.Bulletin;
import vn.isekai.Eclipse;
import vn.isekai.HudLink;
import vn.isekai.HudPrefs;
import vn.isekai.Journey;
import vn.isekai.Life;
import vn.isekai.Pix;
import vn.isekai.Rules;
import vn.isekai.Spirits;
import vn.isekai.Squad;
import vn.isekai.Voyage;

public final class HudArt {
    static final int WHITE = -1813;
    static final int GOLD = -10628;
    static final int MINT = -7405589;
    static final int PINK = -24911;
    static final String[] TASK = new String[]{"V\u01b0\u1ee3t 5 t\u1ea7ng m\u1edbi", "H\u1ea1 2 th\u1ee7 l\u0129nh", "V\u01b0\u1ee3t 2 c\u1ed5ng \u0111\u1ecf", "3 t\u1ea7ng \u226490s", "C\u00e2u c\u00e1 8 l\u1ea7n", "Giao 4 \u0111\u01a1n", "3 t\u1ea7ng c\u00f9ng \u0111\u1ed9i", "Xong 2 ch\u01b0\u01a1ng"};

    static int size(int n, double d, double d2) {
        if (!Double.isFinite(d) || !Double.isFinite(d2) || d <= 0.0 || d2 <= 0.0) {
            return 0;
        }
        return Math.max(1, (int)Math.round((double)n * Math.min(1.0, d / d2)));
    }

    static void bar(Canvas canvas, int n, int n2, int n3, int n4, int n5, double d, double d2) {
        int n6 = HudArt.size(n3, d, d2);
        if (n6 > 0) {
            canvas.sprite(0, n5, n6, n4, n, n2);
        }
    }

    static float scale(int n, int n2) {
        float f = Math.min(1.08f, Math.min((float)n / 930.0f, (float)n2 / 500.0f));
        return f * (HudPrefs.size == 0 ? 0.84f : (HudPrefs.size == 2 ? 1.18f : 1.0f));
    }

    static int safe(int n, int n2) {
        return Math.max(0, Math.min(n, n2 - 1));
    }

    /*
     * WARNING - void declaration
     */
    static void draw(Canvas canvas, int n, int n2, float f, HudLink.Frame frame, int n3, boolean bl, boolean bl2, int n4, double d, double d2, int n5, int n6, int n7, int n8, int n9, String string, long l, long l2) {
        boolean bl3;
        int n10;
        int n11;
        int n12;
        int n13;
        int n14;
        int n15;
        int n16;
        int n17;
        int n18;
        boolean bl4;
        int n19 = bl2 ? n - 163 : 9;
        int n20 = 8;
        int n21 = HudArt.safe(frame.job(), Rules.SKILL.length);
        canvas.sprite(0, 0, 154, 60, n19, n20);
        boolean bl5 = bl4 = !frame.voyage().level().isEmpty();
        if (bl4) {
            d = frame.voyage().percent();
            d2 = 100.0;
        }
        canvas.label("Lv. " + String.valueOf(bl4 ? frame.voyage().level() : Integer.valueOf(n4)), n19 + 62, n20 + 5, 38, -1813);
        canvas.label(Rules.RANK[HudArt.safe(frame.rank(), Rules.RANK.length)], n19 + 105, n20 + 5, 32, -10628);
        boolean bl6 = n6 > 0 && (double)n5 <= (double)n6 * 0.25;
        HudArt.bar(canvas, n19 + 55, n20 + 18, 90, 8, bl6 && l2 % 880L < 440L ? 242 : 170, n5, n6);
        HudArt.bar(canvas, n19 + 55, n20 + 31, 90, 8, 182, n8, n9);
        HudArt.bar(canvas, n19 + 55, n20 + 44, 90, 8, 194, d, d2);
        canvas.label("HP", n19 + 65, n20 + 18, 16, -1813);
        canvas.label(n5 + "/" + n6 + (String)(n7 > 0 ? " +" + n7 : ""), n19 + 109, n20 + 18, 65, bl6 ? -24911 : -1813);
        canvas.label("MP", n19 + 65, n20 + 31, 16, -1813);
        canvas.label((String)(n9 > 0 ? n8 + "/" + n9 : "\u2014"), n19 + 109, n20 + 31, 65, -1813);
        canvas.label("EXP", n19 + 68, n20 + 44, 22, -1813);
        canvas.label((String)(d2 > 0.0 ? (int)Math.min(100.0, Math.max(0.0, 100.0 * d / d2)) + "%" : "\u2014"), n19 + 109, n20 + 44, 55, -1813);
        if (n3 == 0 && canvas instanceof Album.Ink) {
            void var37_46;
            Iterator<Squad.Row> iterator;
            Album.Ink ink = (Album.Ink)canvas;
            n18 = n19 + 3;
            n17 = n20 + 62;
            n16 = HudArt.safe(frame.goal(), TASK.length);
            n15 = frame.island() && !bl && n16 < 4 ? 1 : 0;
            int n22 = n14 = bl && frame.quest() == 0 ? 1 : 0;
            int n23 = n15 != 0 ? 10 : (bl ? (n14 != 0 ? 25 : Math.max(1, frame.quest())) : (n13 = Journey.NEED[n16]));
            int n24 = n15 != 0 ? frame.progress() : (n12 = bl ? Math.min(n13, frame.cleared()) : frame.done());
            Object object = n15 != 0 ? Life.TITLE[HudArt.safe(frame.trust(), 5)] : (bl ? (n14 != 0 ? "Ch\u1eb7ng 25 t\u1ea7ng" : "V\u01b0\u1ee3t t\u1ea7ng " + n13) : (iterator = TASK[n16]));
            String object3 = n15 != 0 ? "M\u00c2Y \u0110\u00c0O" : (bl ? "\u1ee6Y TH\u00c1C" : "NHI\u1ec6M V\u1ee4");
            Bulletin bulletin = frame.board();
            if (bulletin.pin() >= 0) {
                String string2 = bulletin.pin() >= 48 ? "TH\u01af H\u1ed8I" : (bulletin.pin() < 8 ? "NG\u00c0Y" : (bulletin.pin() < 24 ? "TU\u1ea6N" : "TH\u00c1NG"));
                iterator = Agenda.SHORT[bulletin.held()];
                n12 = bulletin.current();
                n13 = bulletin.target();
                n15 = 0;
            }
            Spirits.State state = frame.spirits();
            n11 = HudArt.safe(state.pet(), Spirits.COLOR.length);
            ink.box(n18, n17, 148, 35, -927428522, -1436333251);
            ink.box(n18 + 1, n17 + 1, 146, 33, -250012359, -284487386);
            ink.box(n18 + 32, n17 + 5, 1, 25, -1872472239, -1872472239);
            Pix.draw(ink, n11, n18 + 5, n17 + 1, 23, l2 % 3900L < 145L);
            canvas.label((String)(state.cd() > 0 ? state.cd() + "s" : "Alt+B"), n18 + 16, n17 + 23, 27, Spirits.COLOR[n11]);
            canvas.label((String)var37_46, n18 + 67, n17 + 5, 58, n15 != 0 ? -17449 : -10628);
            canvas.label(n12 + "/" + n13, n18 + 123, n17 + 5, 36, -7405589);
            canvas.label((String)((Object)iterator), n18 + 90, n17 + 16, 102, -1813);
            ink.box(n18 + 39, n17 + 28, 102, 2, -13024669, -13024669);
            n10 = HudArt.size(102, n12, n13);
            if (n10 > 0) {
                ink.box(n18 + 39, n17 + 28, n10, 2, -7405589, -11494462);
            }
        }
        boolean bl7 = bl3 = n3 == 0 && !frame.group().rows().isEmpty() && canvas instanceof Album.Ink;
        if (bl3) {
            Album.Ink ink = (Album.Ink)canvas;
            n17 = n19 + 4;
            n16 = 109;
            n15 = frame.group().rows().size();
            n14 = 18 + 12 * n15;
            ink.box(n17, n16, 146, n14, -4221354, -11905927);
            ink.box(n17 + 1, n16 + 1, 144, n14 - 2, -349626306, -686811091);
            ink.box(n17 + 5, n16 + 14, 136, 1, -8820921, -8820921);
            int n25 = n13 = frame.group().waiting() > 0 ? 1 : 0;
            canvas.label(frame.group().replay() ? "\u0110I TI\u1ebeP" : (n13 != 0 ? "T\u1eacP H\u1ee2P" : "T\u1ed4 \u0110\u1ed8I"), n17 + 34, n16 + 4, 55, -10628);
            canvas.label(n15 + "/" + frame.group().target() + (String)(n13 != 0 ? " \u2022 " + frame.group().waiting() + "s" : (frame.phase() == 0 ? " \u2022 Ch\u1edd" : " \u2022 " + frame.time() + "s")), n17 + 104, n16 + 4, 72, -7405589);
            n12 = 0;
            for (Squad.Row row : frame.group().rows()) {
                int n26 = n16 + 18 + n12++ * 12;
                int n27 = row.percent() <= 25 ? -24911 : (row.percent() <= 50 ? -10628 : -7405589);
                canvas.label(row.name(), n17 + 35, n26, 61, -1813);
                ink.box(n17 + 69, n26 + 2, 43, 4, -16314846, -16314846);
                n11 = HudArt.size(43, row.percent(), 100.0);
                if (n11 > 0) {
                    ink.box(n17 + 69, n26 + 2, n11, 4, n27, -12036489);
                }
                n10 = (n13 == 0 || frame.group().replay()) && frame.phase() == 0 && row.ready() ? 1 : 0;
                canvas.label((String)(n10 != 0 ? "OK" : row.percent() + "%"), n17 + 128, n26, 28, n10 != 0 ? -10628 : n27);
            }
        }
        n18 = n / 2;
        n17 = !frame.floor().isEmpty() ? 1 : 0;
        n16 = n17 != 0 && frame.max() > 0 ? 1 : 0;
        n15 = 8;
        if (n16 != 0) {
            n14 = n18 - 111;
            canvas.sprite(160, 0, 222, 31, n14, n15);
            HudArt.bar(canvas, n14 + 35, n15 + 17, 170, 8, 206, frame.hp(), frame.max());
            canvas.label(frame.boss(), n18, n15 + 4, 141, -1813);
            canvas.label((int)Math.ceil(100.0 * (double)frame.hp() / (double)frame.max()) + "%", n18, n15 + 17, 68, -1813);
            n15 += 33;
        }
        if (n17 != 0) {
            canvas.sprite(272, 64, 190, 20, n18 - 95, n15);
            String string2 = "T\u1ea7ng " + frame.floor();
            String string3 = frame.phase() == 0 ? "Chu\u1ea9n b\u1ecb " + frame.time() + "s" : "\u0110\u1ee3t " + frame.phase() + "/" + frame.waves() + "  \u2022  " + frame.left() + " \u0111\u1ecbch";
            canvas.label(string2 + "  \u2022  " + string3, n18, n15 + 6, 155, -10628);
            n15 += 22;
        }
        Voyage.View view = frame.voyage();
        if (n17 != 0 && view.signal() != 0 && view.timer() > 0 && canvas instanceof Album.Ink) {
            Album.Ink ink = (Album.Ink)canvas;
            n12 = view.signal() > 0 ? 1 : 0;
            int n28 = n12 != 0 ? -7405589 : -10628;
            ink.box(n18 - 99, n15, 198, 19, -266264520, -401599194);
            ink.box(n18 - 98, n15 + 17, 196 * view.timer() / 5, 2, n28, n28);
            canvas.label((n12 != 0 ? "\u0110\u00daNG \u2022 " : "") + Eclipse.LABEL[Math.abs(view.signal())] + " \u2022 " + view.timer() + "s", n18, n15 + 5, 192, n28);
            n15 += 22;
        }
        if (n17 != 0 && view.signal() == 0 && view.hint() > 0 && canvas instanceof Album.Ink) {
            String string3;
            boolean bl8;
            Album.Ink ink = (Album.Ink)canvas;
            n12 = view.hint();
            boolean bl9 = bl8 = n12 > 20;
            if (bl8) {
                n12 -= 16;
            }
            switch (n12) {
                case 1: 
                case 2: 
                case 3: 
                case 4: {
                    Object object = "Tinh anh \u2022 " + Atlas.COUNTER[n12];
                    break;
                }
                case 11: {
                    Object object = "Cu\u1ed3ng n\u1ed9 \u2022 N\u00e9 \u0111\u00f2n boss";
                    break;
                }
                case 12: {
                    Object object = "D\u1ea5u sao \u2022 C\u00f2n " + Math.max(0, frame.time() - 320) + "s";
                    break;
                }
                case 13: 
                case 14: 
                case 15: 
                case 16: {
                    Object object = "D\u1ea5u sao \u2022 \u0110\u00e3 tr\u00fang " + (n12 - 13) + "/3 \u0111\u00f2n";
                    break;
                }
                case 17: {
                    Object object = "\u0110\u00e3 \u0111\u1ea1t \u2022 Th\u1eafng \u0111\u1ec3 l\u1ea5y d\u1ea5u";
                    break;
                }
                case 18: {
                    Object object = Atlas.GOAL[3];
                    break;
                }
                case 19: {
                    Object object = Atlas.GOAL[4];
                    break;
                }
                case 20: {
                    Object object = Atlas.GOAL[5];
                    break;
                }
                default: {
                    Object object = string3 = "Ph\u00e1 th\u1ebf \u2022 +" + (bl8 ? 50 : 35) + "% \u2022 " + (n12 - 4) + "s";
                }
            }
            int n28 = n12 == 11 ? -24911 : (n12 < 5 ? -10628 : -7405589);
            ink.box(n18 - 99, n15, 198, 17, -534633919, -753920979);
            if (n12 >= 5 && n12 <= 10) {
                ink.box(n18 - 99, n15 + 16, 198 * (n12 - 4) / 6, 1, n28, n28);
            }
            canvas.label(string3, n18, n15 + 4, 190, n28);
        }
        if (n21 > 0) {
            int n30 = n2 - 55;
            if ((float)(n / 2) - 96.0f / f < 144.0f) {
                n30 = Math.min(n30, n2 - 49 - (int)Math.ceil(51.0f / f));
            }
            canvas.sprite(0, 64, 132, 46, 6, n30);
            canvas.sprite(n21 * 48, 120, 46, 46, 6, n30);
            canvas.label(Rules.SKILL[n21], 79, n30 + 13, 53, -1813);
            canvas.label((String)(frame.cd() > 0 ? frame.cd() + "s" : "OK"), 117, n30 + 13, 26, frame.cd() > 0 ? -10628 : -7405589);
            HudArt.bar(canvas, 53, n30 + 30, 72, 3, frame.cd() > 0 ? 226 : 234, frame.total() - frame.cd(), frame.total());
        }
        if (string != null && !string.isBlank() && l >= 0L && l < 4300L) {
            int n31 = n15 + 3 - (int)(7.0 * Math.pow(1.0 - Math.min(1.0, (double)l / 260.0), 2.0));
            canvas.sprite(272, 86, 190, 33, n18 - 95, n31);
            canvas.label("TRANG B\u1eca M\u1edaI", n18, n31 + 6, 110, -10628);
            canvas.label(string, n18, n31 + 18, 135, -1813);
        }
    }

    public static interface Canvas {
        public void sprite(int var1, int var2, int var3, int var4, int var5, int var6);

        public void label(String var1, int var2, int var3, int var4, int var5);
    }
}

