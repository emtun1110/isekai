/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Arrays;
import java.util.List;
import vn.isekai.Archipelago;
import vn.isekai.CloudCast;
import vn.isekai.CloudMap;
import vn.isekai.Eclipse;
import vn.isekai.FairGame;
import vn.isekai.Finder;
import vn.isekai.Hud110;
import vn.isekai.HudLink;
import vn.isekai.Lantern;
import vn.isekai.Myth;
import vn.isekai.Painter;
import vn.isekai.Readout;
import vn.isekai.SmartLog;
import vn.isekai.SmartPanel;
import vn.isekai.Squad;
import vn.isekai.Style;

final class Overlay {
    static final String[] face = new String[]{"..HHHHH..", ".HHHHHHH.", "HHHHHHHHH", "HSSHHSSSH", "HSESSSESH", ".SSSSSSS.", "..SSSSS..", ".ACCCCCA.", "AACCCCCAA"};

    Overlay() {
    }

    static void card(SmartPanel smartPanel, int n, int n2, int n3) {
        smartPanel.box(2, n, 178, n2, -452586974);
        smartPanel.box(0, n + 2, 182, n2 - 4, -267181256);
        smartPanel.box(3, n, 176, 1, -13217429);
        smartPanel.box(0, n + 4, 2, n2 - 8, n3);
        smartPanel.box(5, n + 1, 172, 13, 1143623013);
    }

    static void portrait(SmartPanel smartPanel, int n, int n2, int n3) {
        int n4 = (new int[]{-4797992, -12933, -6829825, -27768, -9771836, -4482562, -2890500, -28553, -7747092})[Math.floorMod(n, 9)];
        for (int i = 0; i < 9; ++i) {
            for (int j = 0; j < 9; ++j) {
                int n5;
                switch (face[i].charAt(j)) {
                    case 'H': {
                        int n6 = n4;
                        break;
                    }
                    case 'E': {
                        int n6 = -15720658;
                        break;
                    }
                    case 'S': {
                        int n6 = -11088;
                        break;
                    }
                    case 'A': {
                        int n6 = -722689;
                        break;
                    }
                    case 'C': {
                        int n6 = n3;
                        break;
                    }
                    default: {
                        int n6 = n5 = 0;
                    }
                }
                if (n5 == 0) continue;
                smartPanel.box(7 + j, n2 + 4 + i, 1, 1, n5);
            }
        }
    }

    static void paint(SmartPanel smartPanel, HudLink.Frame frame, int n, boolean bl, int n2, double d, double d2, int n3, int n4, int n5, int n6, int n7, String string, long l, long l2, int n8) {
        int n9;
        String string2;
        int n10;
        int n11;
        Object object;
        boolean bl2;
        boolean bl3;
        int n12 = smartPanel.top;
        if (n == 2 || n8 - n12 < 18) {
            return;
        }
        int[] nArray = Readout.values.length < 37 ? Arrays.copyOf(Readout.values, 37) : Readout.values;
        boolean bl4 = !frame.floor().isBlank();
        boolean bl5 = bl4 && frame.phase() > 0;
        boolean bl6 = bl5 && frame.max() > 0;
        boolean bl7 = n4 > 0 && (double)n3 <= (double)n4 * 0.3;
        boolean bl8 = bl5 && frame.time() <= 10;
        boolean bl9 = n == 1;
        boolean bl10 = bl3 = bl5 && frame.voyage().signal() != 0 && frame.voyage().timer() > 0;
        int n13 = bl7 || bl8 ? -27768 : (bl4 ? -12933 : -9771836);
        boolean bl11 = bl2 = bl5 && nArray[0] != 0 && nArray[1] > 0 && Math.abs((long)nArray[0]) <= 12L;
        if ((bl3 || bl2) && n8 - n12 < 88) {
            boolean bl12 = (bl3 ? frame.voyage().signal() : nArray[0]) > 0;
            int n14 = bl3 ? frame.voyage().timer() : nArray[1];
            int n15 = bl12 ? -9771836 : -27768;
            int n16 = n8 - n12;
            Overlay.card(smartPanel, n12, n16 >= 31 ? 30 : 18, n15);
            smartPanel.txt((bl12 ? "Gi\u1eef v\u1ecb tr\u00ed" : "Di chuy\u1ec3n") + "  /  " + n14 + "s", 8, n12 + 5, 166, n15);
            if (n16 >= 31) {
                smartPanel.txt(bl3 ? "Nh\u1eadt th\u1ef1c" : (bl12 ? Myth.FORM[nArray[0] - 1] : Myth.HINT[-nArray[0] - 1]), 8, n12 + 17, 166, -722689);
            }
            if (n16 >= 54) {
                Overlay.card(smartPanel, n12 + 33, 20, n13);
                smartPanel.txt("M\u00e1u " + n3 + "/" + n4 + "   \u2022   Mana " + n6, 8, n12 + 38, 166, n13);
            }
            return;
        }
        if (n8 - n12 < 40) {
            Overlay.card(smartPanel, n12, 18, n13);
            smartPanel.txt("M\u00e1u " + n3 + "/" + n4 + "   \u2022   Mana " + n6, 8, n12 + 5, 166, n13);
            return;
        }
        Object object2 = object = frame.voyage().level().isBlank() ? "" + n2 : frame.voyage().level();
        double d3 = frame.voyage().level().isBlank() ? (d2 > 0.0 ? 100.0 * d / d2 : 0.0) : (double)frame.voyage().percent();
        int n17 = (int)Math.max(0.0, Math.min(100.0, d3));
        int n18 = n11 = bl9 ? 40 : 54;
        if (n12 + n11 > n8) {
            n11 = 40;
        }
        Painter.group(smartPanel, 0, 0, n12);
        Overlay.card(smartPanel, n12, Painter.running ? 17 : n11, n13);
        smartPanel.box(5, n12 + 2, 13, 12, -16180948);
        Overlay.portrait(smartPanel, frame.job(), n12, n13);
        smartPanel.box(123, n12 + 2, 54, 12, -16049618);
        smartPanel.txt((String)(bl4 ? "T\u1ea6NG " + frame.floor() : (nArray[9] > 0 ? (nArray[8] > 2000 ? "\u0110I\u1ec0N TRANG" : "TAM TH\u00c0NH") : (frame.island() ? "M\u00c2Y \u0110\u00c0O" : "TH\u1ea6N THO\u1ea0I"))), 20, n12 + 5, 99, n13);
        smartPanel.end((String)(bl4 ? SmartPanel.time(frame.time()) : "C\u1ea5p " + (String)object), 174, n12 + 5, 53, bl8 ? -27768 : -722689);
        Painter.group(smartPanel, 1, 0, n12 + 17);
        if (Painter.running) {
            smartPanel.box(0, n12 + 17, 92, 19, -351067336);
        }
        Style.sigil(smartPanel, 22, 7, n12 + 20, -27768);
        smartPanel.txt("M\u00e1u " + n3 + "/" + n4 + (String)(n5 > 0 ? " +" + n5 : ""), 17, n12 + 19, 72, bl7 ? -27768 : -722689);
        Lantern.meter(smartPanel, 7, n12 + 31, 81, n3, n4, bl7 ? -44981 : -30318);
        Painter.group(smartPanel, 2, 92, n12 + 17);
        if (Painter.running) {
            smartPanel.box(92, n12 + 17, 90, 19, -351067336);
        }
        Style.sigil(smartPanel, 23, 94, n12 + 20, -6829825);
        smartPanel.txt("Mana " + n6 + "/" + n7, 104, n12 + 19, 72, -6829825);
        Lantern.meter(smartPanel, 94, n12 + 31, 81, n6, n7, -6829825);
        if (n11 > 40) {
            Painter.group(smartPanel, bl4 ? 4 : 3, 0, n12 + 36);
            if (Painter.running) {
                smartPanel.box(0, n12 + 36, 182, 17, -351067336);
            }
            if (bl4) {
                Style.sigil(smartPanel, 1, 8, n12 + 40, frame.cd() > 0 ? -4797992 : -12933);
                smartPanel.txt((String)(frame.cd() > 0 ? "Alt+G " + frame.cd() + "s" : "Alt+G S\u1eb5n"), 18, n12 + 39, 64, -722689);
                Style.sigil(smartPanel, 14, 87, n12 + 40, -6829825);
                smartPanel.txt("Alt+B", 97, n12 + 39, 41, -6829825);
                smartPanel.end(nArray[2] + "/10", 174, n12 + 39, 33, nArray[2] >= 10 ? -12933 : -9771836);
                for (int i = 0; i < 10; ++i) {
                    smartPanel.box(140 + i * 3, n12 + 49, 2, 1, i < nArray[2] ? -12933 : -13875880);
                }
            } else {
                Style.sigil(smartPanel, 14, 7, n12 + 40, -12933);
                smartPanel.txt("EXP " + n17 + "%", 17, n12 + 39, 52, -12933);
                Lantern.meter(smartPanel, 70, n12 + 42, 104, n17, 100.0, -12933);
            }
        }
        n12 += n11 + 3;
        Object object3 = "";
        Object object4 = "";
        Object object5 = "";
        Object object6 = "";
        int n19 = 0;
        int n20 = 0;
        int n21 = Math.abs(nArray[0]) - 1;
        int n22 = -27768;
        if (bl3) {
            n10 = frame.voyage().signal();
            object3 = (n10 > 0 ? "Gi\u1eef v\u1ecb tr\u00ed" : "Di chuy\u1ec3n") + " \u2022 " + frame.voyage().timer() + "s";
            string2 = Math.abs((long)n10) < (long)Eclipse.LABEL.length ? Eclipse.LABEL[Math.abs(n10)] : "Nh\u1eadt th\u1ef1c";
            object5 = string2;
            n22 = n10 > 0 ? -9771836 : -27768;
        } else if (bl4 && n21 >= 0 && n21 < Myth.FORM.length && nArray[1] > 0) {
            object3 = Myth.FORM[n21] + "  /  " + nArray[1] + "s";
            n22 = nArray[0] > 0 ? -9771836 : -27768;
            object5 = nArray[0] > 0 ? "An to\u00e0n \u2022 Gi\u1eef v\u1ecb tr\u00ed" : Myth.HINT[n21];
        } else if (bl7) {
            object3 = "M\u00e1u th\u1ea5p  /  H\u1ed3i m\u00e1u ngay";
        } else if (bl8) {
            object3 = "C\u00f2n " + frame.time() + " gi\u00e2y";
        } else if (!bl4 && SmartLog.alertUntil > l2) {
            object3 = "\u0110\u1ee9ng v\u1eefng, ch\u1edd h\u1ebft giao tranh";
        }
        if (!((String)object3).isEmpty() && n12 + 18 <= n8) {
            n10 = !((String)object5).isEmpty() && n12 + 31 <= n8 ? 1 : 0;
            Painter.group(smartPanel, 6, 0, n12);
            Overlay.card(smartPanel, n12, n10 != 0 ? 30 : 18, n22);
            Style.sigil(smartPanel, 16, 7, n12 + 5, n22);
            smartPanel.txt((String)(n10 == 0 && !((String)object5).isEmpty() ? object5 : object3), 20, n12 + 5, 154, n22);
            if (n10 != 0) {
                smartPanel.txt((String)object5, 8, n12 + 17, 166, -722689);
                if (bl3 || bl2) {
                    Lantern.meter(smartPanel, 8, n12 + 26, 166, bl3 ? (double)frame.voyage().timer() : (double)nArray[1], bl3 ? 5.0 : 4.0, n22);
                }
            }
            n12 += n10 != 0 ? 33 : 21;
        }
        if (bl6 && n12 + 31 <= n8) {
            n10 = Myth.phase(frame.hp(), frame.max());
            Painter.group(smartPanel, 7, 0, n12);
            Overlay.card(smartPanel, n12, 31, -27768);
            smartPanel.txt(frame.boss().isBlank() ? "Th\u1ee7 l\u0129nh" : frame.boss(), 8, n12 + 4, 107, -722689);
            smartPanel.end("Pha " + n10 + "/3", 174, n12 + 4, 54, -27768);
            Lantern.meter(smartPanel, 8, n12 + 15, 166, frame.hp(), frame.max(), -27768);
            smartPanel.box(58, n12 + 15, 1, 3, -15720658);
            smartPanel.box(116, n12 + 15, 1, 3, -15720658);
            smartPanel.txt(nArray[6] < 0 ? "V\u1ee1 gi\u00e1p " + -nArray[6] + "s" : "Gi\u00e1p " + nArray[6], 8, n12 + 20, 81, -12933);
            smartPanel.end(frame.hp() + "/" + frame.max(), 174, n12 + 20, 80, -4797992);
            n12 += 34;
        }
        if (bl6 && !bl9 && n12 + 30 <= n8 && nArray[25] >= 1 && nArray[25] <= 6) {
            n10 = nArray[25] - 1;
            Painter.group(smartPanel, 8, 0, n12);
            Overlay.card(smartPanel, n12, 28, -6829825);
            smartPanel.txt(Myth.FAMILY[n10], 8, n12 + 4, 83, -12933);
            smartPanel.end((String)(nArray[23] > 0 ? "\u0110\u1ee1 " + nArray[23] + "s" : (nArray[24] > 0 ? "Ph\u1ea3n " + nArray[24] + "s" : (nArray[22] > 0 ? "Shift " + nArray[22] + "s" : "Shift s\u1eb5n"))), 174, n12 + 4, 80, nArray[22] == 0 || nArray[23] > 0 ? -9771836 : -4797992);
            smartPanel.txt((String)(bl2 ? "Th\u00fa " + (String)(nArray[14] > 0 ? nArray[14] + "s" : "s\u1eb5n") + "  \u2022  " + (nArray[28] == 2 ? "\u0110\u00e3 xong m\u1ee5c ti\u00eau ph\u1ee5" : "Ch\u1edd nh\u1ecbp n\u00e9") : Myth.TRAIT[n10]), 8, n12 + 16, 166, -722689);
            n12 += 31;
        }
        if (bl4) {
            object4 = bl5 ? "\u0110\u1ee2T " + frame.phase() + " / " + frame.waves() : "CHU\u1ea8N B\u1eca";
            object6 = bl5 ? "C\u00f2n " + frame.left() + " qu\u00e1i" : "Alt+V";
            Object object7 = object5 = !bl5 ? "Alt+V  /  Ch\u1ecdn S\u1eb5n s\u00e0ng" : SmartPanel.hint(frame);
            if (object5 == null || ((String)object5).isBlank()) {
                Object object8 = frame.left() == 0 ? "Ch\u1edd \u0111\u1ee3t ti\u1ebfp theo" : (object5 = nArray[13] > 0 && nArray[13] <= 8 ? "Th\u1eed th\u00e1ch \u2022 " + Myth.SIDE[nArray[13] - 1] : "Alt+G k\u1ef9 n\u0103ng   Alt+B ph\u00fac");
            }
            if (bl5 && frame.cd() > 0 && ((String)object5).contains("Alt+G")) {
                object5 = "C\u00f2n " + frame.left() + " qu\u00e1i \u2022 K\u1ef9 n\u0103ng " + frame.cd() + "s";
            }
            if (bl5 && frame.cd() == 0 && !bl2 && !bl3 && nArray[2] == 10 && nArray[12] > 0 && nArray[12] <= 24) {
                object5 = "Alt+G  /  " + Myth.ART[nArray[12] - 1];
            }
        } else if (nArray[9] > 0) {
            n10 = nArray[9] - 2;
            object4 = n10 < 0 || n10 >= Myth.TOWN.length ? "LI\u00caN TH\u00c0NH" : Myth.TOWN[n10];
            object6 = "X " + nArray[7] + "  Z " + nArray[8];
            if (nArray[8] > 2000) {
                object4 = "\u0110I\u1ec0N TRANG";
                object5 = "\u0110i\u1ec1n trang > V\u1ec1 Ng\u1ecdc C\u1ea3ng";
            } else if (nArray[15] > 0 && nArray[15] <= Myth.TOWN.length) {
                int n23 = nArray[15] - 1;
                n9 = (n23 - 1) * 64 - nArray[7];
                String string3 = n10 == n23 ? "\u0110\u00e3 \u0111\u1ebfn / " : (n9 >= 15 ? "\u0110\u00f4ng > " : (n9 <= -15 ? "< T\u00e2y " : (nArray[8] > 0 ? "B\u1eafc > " : "Nam > ")));
                object5 = string3 + Myth.TOWN[n23] + "  Z 0";
            } else {
                object5 = "Alt+V  /  Th\u1ea7n tho\u1ea1i > Tam Th\u00e0nh";
            }
        } else if (frame.island() && nArray[13] < 0 && nArray[14] <= -10 && nArray[18] == 0 && nArray[20] == 0 && nArray[21] == 0) {
            n10 = -nArray[14];
            if (n10 >= 3000) {
                object4 = "TR\u00c0 B\u1ed0N V\u1eca";
                object6 = n10 - 3000 + "/3";
                object5 = n10 == 3003 ? "Ch\u1edd R\u00d3T \u2022 3 \u0111\u1ebfn 7 gi\u00e2y" : "Ch\u1ecdn theo c\u00f4ng th\u1ee9c";
            } else if (n10 >= 2000) {
                object4 = "B\u1ebeN BU\u1ed2M";
                object6 = (n10 - 2000) / 10 + "/8";
                object5 = "\u0110\u00e8n " + (1 + n10 % 10) + "  \u2022  X " + (21 + n10 % 10 * 2) + "  Z 46";
            } else if (n10 >= 1000) {
                object4 = "V\u01af\u1edcN M\u1ed8C";
                int n24 = n10 - 1000;
                object6 = Integer.bitCount(n24) + "/9";
                StringBuilder stringBuilder = new StringBuilder();
                for (int i = 0; i < 9; ++i) {
                    if (i % 3 == 0 && i > 0) {
                        stringBuilder.append("  /  ");
                    }
                    stringBuilder.append((n24 & 1 << i) == 0 ? "\u00b7" : "*");
                }
                object5 = stringBuilder.toString() + "   B\u1eafc > Nam";
            } else if (n10 < 20) {
                int n25 = n10 - 10;
                object4 = "TH\u01af \u2022 " + CloudCast.NAME[n25];
                object6 = "Giao t\u1eadn tay";
                object5 = "X " + CloudCast.POS[n25][0] + "  Z " + CloudCast.POS[n25][1] + " \u2022 Nh\u1ea5p ph\u1ea3i";
            }
        } else if (frame.island() && nArray[13] < 0 && CloudMap.friend >= 0 && nArray[18] == 0 && nArray[20] == 0 && nArray[21] == 0) {
            n10 = CloudMap.friend;
            object4 = CloudCast.NAME[n10];
            object6 = CloudCast.ROLE[n10];
            object5 = CloudMap.guide(nArray[7], nArray[8]);
        } else if (frame.island() && nArray[13] < 0 && CloudMap.pin >= 0 && nArray[18] == 0 && nArray[20] == 0 && nArray[21] == 0) {
            n10 = CloudMap.pin;
            object4 = CloudMap.N[n10];
            object6 = "X " + CloudMap.XZ[n10][0] + " Z " + CloudMap.XZ[n10][1];
            object5 = CloudMap.bearing(n10, nArray[7], nArray[8]);
        } else if (frame.island() && nArray[13] < 0) {
            n10 = nArray[17] >= 1 && nArray[17] <= 4 ? nArray[17] - 1 : 3;
            int n26 = Math.max(0, Math.min(4, nArray[18]));
            int[] nArray2 = Archipelago.STARS[n26];
            object4 = FairGame.AREAS[n10];
            object6 = Integer.bitCount(-1 - nArray[13] & 7) + "/3 d\u1ea5u";
            switch (n10) {
                case 0: {
                    Object object9 = "G\u00f5 \u00f4 m\u00e0u theo m\u1eabu \u2022 " + nArray[20] + "/5";
                    break;
                }
                case 1: {
                    Object object9;
                    if (nArray[21] == 9) {
                        object9 = "K\u00c9O \u2022 Nh\u1ea5p \u0111\u00e8n ngay!";
                        break;
                    }
                    if (nArray[21] >= 4) {
                        object9 = "C\u00e1 " + (nArray[21] - 4) + "/3 \u2022 Ch\u1edd c\u00e1 c\u1eafn";
                        break;
                    }
                    object9 = "C\u00e1 " + nArray[21] + "/3 \u2022 Nh\u1ea5p \u0111\u00e8n xanh";
                    break;
                }
                case 2: {
                    Object object9 = "Sao " + (n26 + 1) + "  X " + nArray2[0] + "  Z " + nArray2[1] + "  " + (String)(n26 == 0 ? "" : nArray[19] + "s");
                    break;
                }
                default: {
                    Object object9 = nArray[8] >= 36 && nArray[7] < -15 ? Hud110.hint("V\u01b0\u1eddn M\u1ed9c \u2022 /hoi mdgame2", nArray) : (object5 = nArray[8] >= 36 && nArray[7] > 15 ? Hud110.hint("B\u1ebfn bu\u1ed3m \u2022 /hoi mdgame3", nArray) : Hud110.hint("/hoi md \u2022 Nh\u1eadt tr\u00ecnh \u0111\u1ea3o", nArray));
                }
            }
            if (n10 == 2) {
                object6 = n26 + "/5  " + (nArray2[0] > nArray[7] ? "\u0110\u00f4ng" : (nArray2[0] < nArray[7] ? "T\u00e2y" : "")) + (nArray2[1] > nArray[8] ? " Nam" : (nArray2[1] < nArray[8] ? " B\u1eafc" : ""));
            }
        } else if (frame.group().replay() || frame.group().waiting() > 0) {
            object4 = "T\u1ed4 \u0110\u1ed8I";
            object5 = frame.group().replay() ? "Alt+V / \u0110i ti\u1ebfp c\u00f9ng \u0111\u1ed9i" : "Alt+V / Xem h\u00e0ng ch\u1edd";
        } else if (frame.job() <= 0) {
            object4 = "LAM  /  B\u1eaeT \u0110\u1ea6U";
            object6 = "Alt+V";
            object5 = nArray[11] == 0 ? "M\u1edf H\u00e0nh tr\u00ecnh > Ch\u1ecdn t\u1ed9c" : "H\u00e0nh tr\u00ecnh > Ch\u1ecdn ngh\u1ec1";
        } else if (Finder.pin == 2 || Finder.pin == 0 && Style.profile == 0 && nArray[10] >= 6) {
            object4 = "THI\u00caN QUANG";
            object6 = nArray[29] + "/5";
            object5 = nArray[36] == 1 ? "N\u0103m ch\u01b0\u01a1ng m\u1edbi \u2022 Nh\u1eadn qu\u00e0" : (new String[]{"Th\u1eafng c\u00f9ng nh\u00e1nh ph\u1ee5", "Giao h\u1ee3p \u0111\u1ed3ng", "N\u00e9 2 l\u1ea7n v\u00e0 th\u1eafng boss", "T\u00ecm 3 c\u00e1o tr\u00ean \u0111\u1ea3o", "Nh\u1eadn qu\u00e0 \u0111\u1ea5u tr\u01b0\u1eddng", "Ho\u00e0n t\u1ea5t \u2022 Alt+V > T\u00ecm"})[Math.min(5, Math.max(0, nArray[29]))];
        } else if (Finder.pin == 3) {
            object4 = "KI\u1ec6N H\u00c0NG";
            object6 = nArray[30] + " chuy\u1ebfn";
            object5 = nArray[15] > 0 && nArray[15] <= 3 ? "Giao t\u1ea1i " + Myth.TOWN[nArray[15] - 1] : "T\u00ecm > Th\u01b0\u01a1ng \u0111o\u00e0n";
        } else if (Finder.pin == 4) {
            object4 = "T\u01af\u1ee2NG C\u00c1O";
            object6 = Integer.bitCount(nArray[34] & 7) + "/3";
            object5 = "M\u00e2y \u0110\u00e0o \u2022 T\u00ecm t\u01b0\u1ee3ng c\u00e1o";
        } else if (Finder.pin == 5) {
            object4 = "BOSS M\u1edaI";
            object6 = "\u0110\u00e3 h\u1ea1 " + nArray[32];
            object5 = "T\u00ecm > T\u1eadp n\u00e9 boss";
        } else if (Finder.pin == 1 && nArray[10] >= 6) {
            object4 = "C\u1ed0T TRUY\u1ec6N";
            object5 = "Ho\u00e0n t\u1ea5t \u2022 M\u1edf Thi\u00ean Quang";
        } else if ((Style.profile == 0 || Finder.pin == 1) && nArray[10] >= 0 && nArray[10] < 6) {
            object4 = "CH\u01af\u01a0NG " + (nArray[10] + 1) + " / 6";
            object6 = "Alt+V";
            object5 = nArray[16] == 1 ? "C\u1ed1t truy\u1ec7n \u2022 Nh\u1eadn qu\u00e0" : (nArray[10] == 0 ? "Th\u1ea7n tho\u1ea1i > C\u1ed1t truy\u1ec7n" : Myth.TASK[nArray[10]]);
        } else {
            SmartPanel.Job job = SmartPanel.focus(frame, bl);
            object4 = job.tag();
            object5 = job.action();
            n19 = job.done();
            n20 = job.goal();
            if (n20 > 0) {
                object6 = n19 + " / " + n20;
            }
        }
        if (n12 + 28 <= n8) {
            int n27 = n20 > 0 && n12 + 34 <= n8 ? 34 : 28;
            Painter.group(smartPanel, 5, 0, n12);
            Overlay.card(smartPanel, n12, n27, bl4 ? -12933 : -9771836);
            Style.sigil(smartPanel, bl4 ? 1 : (frame.island() ? 17 : 7), 7, n12 + 5, bl4 ? -12933 : -9771836);
            smartPanel.txt((String)object4, 18, n12 + 4, 87, bl4 ? -12933 : -9771836);
            smartPanel.end((String)object6, 174, n12 + 4, 68, -722689);
            smartPanel.txt((String)object5, 8, n12 + 16, 166, -722689);
            if (n27 > 28) {
                Lantern.meter(smartPanel, 8, n12 + 27, 166, n19, n20, -9771836);
            }
            n12 += n27 + 3;
        }
        if (!bl9 && Style.profile == 2 && bl4 && n12 + 19 <= n8) {
            Painter.group(smartPanel, 9, 0, n12);
            Overlay.card(smartPanel, n12, 19, -6829825);
            smartPanel.txt("Chu\u1ed7i " + nArray[3] + "/5", 8, n12 + 5, 56, -6829825);
            smartPanel.txt((String)(nArray[4] == 0 ? "\u0110\u00f2n  \u2014" : (nArray[4] < 0 ? "B\u1ea1o " + -nArray[4] : "\u0110\u00f2n " + nArray[4])), 68, n12 + 5, 62, -12933);
            smartPanel.end("H\u1ed3i +" + nArray[5], 174, n12 + 5, 41, -9771836);
            n12 += 22;
        }
        List<Squad.Row> list = frame.group().rows();
        if (!bl9 && list.size() > 1 && n12 + 24 <= n8) {
            int n28 = Math.min(list.size(), 5);
            n9 = 166 / n28;
            Painter.group(smartPanel, 10, 0, n12);
            Overlay.card(smartPanel, n12, 24, -6829825);
            for (int i = 0; i < n28; ++i) {
                Squad.Row row = list.get(i);
                int n29 = 8 + i * n9;
                smartPanel.txt(row.name(), n29, n12 + 4, n9 - 3, row.ready() ? -9771836 : -722689);
                Lantern.meter(smartPanel, n29, n12 + 16, n9 - 3, row.percent(), 100.0, row.percent() <= 30 ? -27768 : -6829825);
            }
            n12 += 27;
        }
        if (!bl9 && Style.map && (bl4 || nArray[9] > 0 && nArray[8] < 2000) && n12 + 38 <= n8) {
            Painter.group(smartPanel, 11, 0, n12);
            Overlay.card(smartPanel, n12, 38, -6829825);
            int n30 = 25;
            n9 = n12 + 18;
            smartPanel.box(9, n12 + 3, 33, 32, -16313053);
            smartPanel.box(n30, n12 + 4, 1, 30, -13875880);
            smartPanel.box(10, n9, 31, 1, -13875880);
            if (nArray[9] > 0) {
                for (int i = -1; i <= 1; ++i) {
                    smartPanel.box(n30 + 12 * i - 1, n9 - 1, 3, 3, -12933);
                }
            } else {
                smartPanel.box(n30 - 1, n9 - 1, 3, 3, -12933);
                if (n21 >= 0 && n21 < 12 && !bl3) {
                    for (int i = -10; i <= 10; i += 2) {
                        for (int j = -10; j <= 10; j += 2) {
                            if (Myth.safe(n21, i, j, nArray[26], nArray[27])) continue;
                            smartPanel.box(n30 + i, n9 + j, 2, 2, -6010799);
                        }
                    }
                }
            }
            int n31 = Math.max(-14, Math.min(14, (int)Math.round((double)nArray[7] * (bl4 ? 1.0 : 0.1875))));
            int n32 = Math.max(-13, Math.min(13, (int)Math.round((double)nArray[8] * (bl4 ? 1.0 : 0.25))));
            smartPanel.box(n30 + n31 - 1, n9 + n32 - 1, 3, 3, -9771836);
            smartPanel.txt(bl4 ? "T\u00e2m v\u00e0ng  /  B\u1ea1n xanh" : "T\u00e2y  \u00b7  Ng\u1ecdc C\u1ea3ng  \u00b7  \u0110\u00f4ng", 49, n12 + 7, 125, -6829825);
            smartPanel.txt((String)(bl4 ? "X " + nArray[7] + "   Z " + nArray[8] + "   B\u1eafc \u1edf tr\u00ean" : "X -64      0      +64"), 49, n12 + 21, 125, -4797992);
            n12 += 41;
        }
        if (((String)object3).isBlank() && n12 + 19 <= n8) {
            string2 = "";
            if (!SmartLog.award.isEmpty() && l2 >= SmartLog.lastPay && l2 - SmartLog.lastPay < 6500L) {
                string2 = SmartLog.award;
            } else if (SmartLog.noteUntil > l2) {
                string2 = SmartLog.note;
            } else if (string != null && !string.isBlank() && l >= 0L && l < 4300L) {
                string2 = string;
            } else if (!bl4 && frame.quest() > 0 && frame.cleared() >= frame.quest()) {
                string2 = "Alt+V  /  Nh\u1eadn qu\u00e0 \u1ee7y th\u00e1c";
            } else if (!bl4 && Style.profile == 0 && !bl9) {
                Painter.group(smartPanel, 13, 0, n12);
                smartPanel.box(2, n12, 178, 15, -619964376);
                smartPanel.box(6, n12 + 1, 34, 13, -14269863);
                smartPanel.box(96, n12 + 1, 34, 13, -14269863);
                smartPanel.txt("Alt+V", 9, n12 + 3, 30, -9771836);
                smartPanel.txt("Menu", 45, n12 + 3, 48, -722689);
                smartPanel.txt("Alt+H", 99, n12 + 3, 30, -6829825);
                smartPanel.txt("G\u1ecdn", 135, n12 + 3, 40, -722689);
            }
            if (!string2.isBlank()) {
                Painter.group(smartPanel, 12, 0, n12);
                Overlay.card(smartPanel, n12, 19, -12933);
                smartPanel.txt(string2, 8, n12 + 5, 166, -12933);
            }
        }
    }
}

