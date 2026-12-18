/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.CloudCast;
import vn.isekai.CloudDay;
import vn.isekai.Cycle;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Neighbors;
import vn.isekai.Realm;
import vn.isekai.Saga;

final class SkyLetters {
    static final int[][] PAIR = new int[][]{{3, 0}, {1, 5}, {2, 8}, {7, 6}, {4, 9}};
    static final int[] SPOT = new int[]{0, 1, 3, 2, 4};
    static final String[] TITLE = new String[]{"Phong b\u00ec r\u1ed7ng", "B\u1ea7u tr\u1eddi d\u01b0\u1edbi n\u01b0\u1edbc", "M\u1ed9t h\u1ea1t ch\u01b0a n\u1edf", "M\u1ef1c tr\u0103ng", "H\u1ed3i chu\u00f4ng th\u1ee9 n\u0103m"};
    static final String[] WORD = new String[]{"L\u00e1 th\u01b0 r\u1ed7ng, nh\u01b0ng g\u00f3c gi\u1ea5y c\u00f3 b\u1ed9t m\u00ec. H\u00f4m qua m\u00ecnh ch\u1ec9 gh\u00e9 b\u1ebfp.", "Gi\u00f3 cu\u1ed1n b\u1ed9t l\u00ean c\u00e1nh qu\u1ea1t. H\u1ec5 c\u00e1nh quay th\u00ec ch\u1eef tr\u00ean th\u01b0 l\u1ea1i \u0111\u1ed5i.", "Ta c\u00e2u \u0111\u01b0\u1ee3c m\u1ed9t v\u00ec sao. V\u1eeba k\u00e9o l\u00ean kh\u1ecfi h\u1ed3 l\u00e0 n\u00f3 bi\u1ebfn m\u1ea5t.", "M\u1ed7i g\u1ee3n s\u00f3ng l\u00e0m n\u00f3 v\u1ee1 ra. \u0110\u1ee3i m\u1eb7t n\u01b0\u1edbc ph\u1eb3ng r\u1ed3i nh\u00ecn xu\u1ed1ng nh\u00e9.", "Trong th\u01b0 c\u00f3 h\u1ea1t \u0111\u00e0o. M\u00ecnh \u01b0\u01a1m b\u00ean ngo\u00e0i m\u00e3i m\u00e0 n\u00f3 c\u1ee9 ng\u1ee7.", "D\u01b0\u1edbi m\u00e1i k\u00ednh, m\u1ea7m nghi\u00eang v\u1ec1 v\u1ec7t n\u1eafng. R\u1ec5 th\u00ec t\u00ecm h\u01a1i \u1ea9m.", "\u0110\u00e1y ch\u00e9n hi\u1ec7n h\u00ecnh tr\u0103ng khi tr\u00e0 ngu\u1ed9i. T\u00fa b\u1ea3o \u0111em t\u1edbi \u0111i\u1ec7n.", "Ch\u1eef b\u1ea1c s\u1ee3 \u00e1nh \u0111\u00e8n. T\u1eaft \u0111\u00e8n r\u1ed3i \u0111\u01b0a gi\u1ea5y ra d\u01b0\u1edbi tr\u0103ng.", "B\u1ed1n chu\u00f4ng tr\u00ean \u0111\u1ea3o im r\u1ed3i m\u00e0 m\u00ecnh v\u1eabn nghe m\u1ed9t ti\u1ebfng t\u1eeb ph\u00eda b\u1ebfn.", "Chu\u00f4ng tr\u00ean thuy\u1ec1n thi\u1ebfu qu\u1ea3 l\u1eafc. C\u00f3 th\u1ee9 g\u00ec tr\u00ean ng\u01b0\u1eddi c\u1eadu b\u1eb1ng kim lo\u1ea1i kh\u00f4ng?"};
    static final String[][] PICK = new String[][]{{"\u0110\u1ed1t l\u00e1 th\u01b0", "Xoay t\u1edd gi\u1ea5y", "Nh\u00fang v\u00e0o n\u01b0\u1edbc"}, {"Ch\u1edd n\u01b0\u1edbc l\u1eb7ng", "Qu\u0103ng c\u00e2u", "Khu\u1ea5y m\u1eb7t h\u1ed3"}, {"V\u00f9i c\u1ea3 m\u1ea7m", "\u0110\u1ec3 r\u1ec5 tr\u00ean \u0111\u00e1", "H\u01b0\u1edbng l\u00e1 v\u1ec1 n\u1eafng"}, {"Soi b\u1eb1ng \u0111u\u1ed1c", "T\u1eaft \u0111\u00e8n", "H\u01a1 tr\u00ean l\u1eeda"}, {"G\u00f5 b\u1eb1ng \u0111\u1ed3ng xu", "Qu\u1ea5n v\u1ea3i", "Th\u1ed5i v\u00e0o bu\u1ed3m"}};
    static final int[] RIGHT = new int[]{1, 0, 2, 1, 0};
    static final String[] FOUND = new String[]{"N\u00e9t m\u1ef1c xoay th\u00e0nh h\u00ecnh m\u1ed9t con thuy\u1ec1n. N\u00f3 \u0111ang \u0111i ng\u01b0\u1ee3c l\u00ean tr\u1eddi.", "M\u1eb7t h\u1ed3 hi\u1ec7n b\u00f3ng ng\u01b0\u1eddi c\u1ea7m m\u1ed9t h\u1ea1t \u0111\u00e0o. Tr\u00ean \u00e1o c\u00f3 th\u00eau t\u00ean Sora.", "M\u1ea7m m\u1edf ra. Trong v\u1ecf h\u1ea1t l\u00e0 l\u1eddi nh\u1eafn c\u1ee7a m\u1eb9 Sora g\u1eedi t\u1eeb chuy\u1ebfn t\u00e0u \u0111\u1ea7u ti\u00ean.", "D\u01b0\u1edbi tr\u0103ng, d\u00f2ng cu\u1ed1i hi\u1ec7n ra. \u201cN\u1ebfu con nh\u1edb m\u1eb9, h\u00e3y rung chu\u00f4ng \u0111\u1ec3 m\u1eb9 t\u00ecm v\u1ec1.\u201d", "Chu\u00f4ng \u0111\u00e1p l\u1ea1i t\u1eeb tr\u00ean m\u00e2y. M\u1ed9t chi\u1ebfc thuy\u1ec1n gi\u1ea5y mang n\u00e9t ch\u1eef quen thu\u1ed9c h\u1ea1 xu\u1ed1ng."};
    static final String[][] AFTER = new String[][]{{"M\u00ecnh \u0111\u00e3 d\u00e0nh gh\u1ebf c\u1ea1nh b\u1ebfp cho hai m\u1eb9 con.", "Thuy\u1ec1n gi\u1ea5y \u0111\u1eadu c\u1ea1nh phao c\u1ee7a ta su\u1ed1t \u0111\u00eam.", "M\u00ecnh \u00e9p m\u1ed9t c\u00e1nh \u0111\u00e0o v\u00e0o th\u01b0 c\u1ee7a Sora.", "T\u1edb \u0111\u00e3 \u0111\u1ecdc th\u01b0 \u0111\u1ebfn thu\u1ed9c l\u00f2ng. C\u1ea3m \u01a1n c\u1eadu \u0111\u00e3 \u0111em m\u1eb9 v\u1ec1 b\u00ean t\u1edb.", "T\u1eeb \u1ea5y chu\u00f4ng lu\u00f4n ng\u00e2n th\u00eam m\u1ed9t nh\u1ecbp.", "Sora v\u00e0 m\u00ecnh \u0111\u00e3 soi l\u00e1 th\u01b0 d\u01b0\u1edbi h\u1ed3.", "B\u1ea3n \u0111\u1ed3 c\u1ee7a m\u00ecnh v\u1eeba c\u00f3 th\u00eam ng\u00f4i sao mang t\u00ean m\u1eb9 Sora.", "Tr\u00e0 cho hai ng\u01b0\u1eddi, h\u00f4m nay m\u00ecnh m\u1eddi.", "H\u1ea1t \u0111\u00e0o \u1ea5y \u0111\u00e3 ra chi\u1ebfc l\u00e1 \u0111\u1ea7u ti\u00ean.", "T\u1eeb gi\u1edd chuy\u1ebfn n\u00e0o t\u00f4i c\u0169ng gi\u1eef m\u1ed9t ch\u1ed7 cho b\u00e0 \u1ea5y."}, {"M\u00ecnh g\u00f3i b\u00e1nh cho nh\u1eefng ng\u01b0\u1eddi \u0111\u01b0a th\u01b0 tr\u00ean tr\u1eddi.", "H\u00f4m nay ta c\u00e2u \u0111\u01b0\u1ee3c h\u1eb3n ba l\u1eddi ch\u00fac!", "C\u1ea3 v\u01b0\u1eddn \u0111ang bu\u1ed9c th\u01b0 l\u00ean c\u00e0nh.", "T\u1edb \u0111\u00e3 g\u1eedi l\u1eddi m\u1eb9 \u0111\u1ebfn m\u1ecdi ng\u01b0\u1eddi xa nh\u00e0. C\u1eadu c\u00f3 nh\u1eadn \u0111\u01b0\u1ee3c kh\u00f4ng?", "M\u1ed7i l\u00e1 th\u01b0 bay qua l\u1ea1i l\u00e0m chu\u00f4ng ng\u00e2n.", "M\u1eb7t h\u1ed3 \u0111\u1ea7y sao gi\u1ea5y r\u1ed3i k\u00eca.", "T\u1ed1i nay m\u00ecnh \u0111\u1ebfm th\u01b0 thay v\u00ec \u0111\u1ebfm sao.", "Kh\u00e1ch gh\u00e9 qu\u00e1n ai c\u0169ng \u0111\u1ec3 l\u1ea1i m\u1ed9t l\u1eddi ch\u00fac.", "M\u1ea7m m\u1edbi nh\u00fa t\u1eeb trang gi\u1ea5y \u0111\u1ea7u ti\u00ean.", "Gi\u1edd c\u00e1nh bu\u1ed3m c\u1ee7a t\u00f4i ch\u1edf c\u1ea3 ng\u00e0n l\u1eddi nh\u1eafn."}};
    static final String[][] HINT = new String[][]{{"C\u00e1nh c\u1ee7a t\u00f4i quay m\u00e0 ch\u1eb3ng bay.", "T\u00f4i nghi\u1ec1n h\u1ea1t cho c\u0103n b\u1ebfp."}, {"M\u00e2y tr\u00f4i c\u1ea3 d\u01b0\u1edbi ch\u00e2n b\u1ea1n.", "C\u1ea7n c\u00e2u c\u1ee7a Ren ch\u1ea1m m\u1eb7t t\u00f4i."}, {"Tr\u0103ng ng\u1ed3i tr\u00ean m\u00e1i, sao n\u1eb1m tr\u00ean b\u1eadc.", "T\u00fa \u0111\u1ecdc b\u1ea7u tr\u1eddi \u1edf ph\u00eda b\u1eafc."}, {"M\u01b0a kh\u00f4ng t\u1edbi \u0111\u01b0\u1ee3c nh\u1eefng chi\u1ebfc l\u00e1 \u1edf \u0111\u00e2y.", "Nh\u00ecn qua m\u00e1i trong su\u1ed1t, b\u1ea1n th\u1ea5y m\u1ea7m c\u1ee7a M\u1ed9c."}, {"T\u00f4i bu\u1ed9c con thuy\u1ec1n l\u1ea1i khi gi\u00f3 n\u1ed5i.", "T\u1ea5m bu\u1ed3m \u1edf ph\u00eda \u0111\u00f4ng nam \u0111ang \u0111\u1ee3i."}};

    SkyLetters() {
    }

    static void bloom(ServerPlayer serverPlayer, int[] nArray, int n) {
        String string = (new String[]{"cloud", "splash", "happy_villager", "end_rod", "wax_on", "cherry_leaves", "end_rod"})[n];
        for (int i = 0; i < 12; ++i) {
            double d = (double)i * Math.PI / 6.0;
            double d2 = n == 6 ? 0.3 + (double)i * 0.13 : 1.6;
            double d3 = (double)nArray[0] + 0.5 + d2 * Math.cos(d);
            double d4 = (double)nArray[1] + 0.5 + d2 * Math.sin(d);
            double d5 = n == 6 ? 286.7 + (double)i * 0.27 : 287.2 + 0.55 * Math.cos(d * 3.0);
            Isekai.cmd(serverPlayer, "particle minecraft:" + string + " " + String.format(Locale.ROOT, "%.2f %.2f %.2f", d3, d5, d4) + " .08 .12 .08 .01 3 normal @a[distance=..22,tag=!ik_light13]");
        }
    }

    static String where(int n) {
        return CloudDay.VISTA[n] + " \u2022 X " + CloudDay.VIEW[n][0] + " Z " + CloudDay.VIEW[n][1];
    }

    static boolean here(ServerPlayer serverPlayer, int n) {
        return MoonFair.close(serverPlayer, CloudDay.VIEW[n][0], CloudDay.VIEW[n][1], 4.0);
    }

    static void meet(ServerPlayer serverPlayer, int n, CompoundTag compoundTag) {
        int n2 = Realm.get(compoundTag, "echoEnd");
        int n3 = Realm.get(compoundTag, "echoPart");
        if (n2 == 1 || n2 == 2) {
            Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 " + AFTER[n2 - 1][n]);
            return;
        }
        if (n3 < 0 || n3 >= 5) {
            return;
        }
        for (int i = 0; i < 2; ++i) {
            if (PAIR[n3][i] != n) continue;
            Realm.put(compoundTag, "echoBits", Realm.get(compoundTag, "echoBits") | 1 << i);
            Realm.msg(serverPlayer, "\u00a7b" + CloudCast.NAME[n] + " \u2022 " + WORD[n3 * 2 + i]);
            Isekai.btn(serverPlayer, "M\u1edf th\u01b0 \u2022 " + TITLE[n3], "mde");
            return;
        }
    }

    static void archive(ServerPlayer serverPlayer, int n) {
        for (int i = 0; i < n; ++i) {
            Realm.msg(serverPlayer, TITLE[i] + " \u2022 " + FOUND[i]);
        }
        Isekai.btn(serverPlayer, "Tr\u1edf l\u1ea1i", "mde");
    }

    static void open(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        int n = Realm.get(compoundTag, "echoPart");
        int n2 = Realm.get(compoundTag, "echoEnd");
        int n3 = Realm.get(compoundTag, "echoBits");
        if (n < 0 || n > 5) {
            return;
        }
        if (n < 5) {
            int n4;
            Realm.msg(serverPlayer, "\u00a7dTh\u01b0 t\u1eeb tr\u1eddi \u2022 " + (n + 1) + "/5 \u2022 " + TITLE[n]);
            for (n4 = 0; n4 < 2; ++n4) {
                int n5 = PAIR[n][n4];
                Realm.msg(serverPlayer, (n3 & 1 << n4) == 0 ? "Nh\u1ea5p ph\u1ea3i \u2022 " + CloudDay.dest(n5) : CloudCast.NAME[n5] + " \u2022 " + WORD[n * 2 + n4]);
            }
            if (n3 == 3) {
                Realm.msg(serverPlayer, SkyLetters.here(serverPlayer, SPOT[n]) ? "\u0110\u00e3 t\u1edbi " + CloudDay.VISTA[SPOT[n]] + " \u2022 Ch\u1ecdn c\u00e1ch gi\u1ea3i." : "\u0110\u1ebfn " + SkyLetters.where(SPOT[n]) + " v\u00e0 m\u1edf l\u1ea1i Th\u01b0 t\u1eeb tr\u1eddi.");
                if (SkyLetters.here(serverPlayer, SPOT[n])) {
                    for (n4 = 0; n4 < 3; ++n4) {
                        Isekai.btn(serverPlayer, PICK[n][n4], "mdep" + n + n4);
                    }
                }
            }
        } else if (n2 == 0) {
            Realm.msg(serverPlayer, "Sora \u2022 M\u00ecnh c\u00f3 th\u1ec3 gi\u1eef th\u01b0 c\u1ee7a m\u1eb9, ho\u1eb7c th\u1ea3 n\u00f3 cho nh\u1eefng ng\u01b0\u1eddi xa nh\u00e0. C\u1eadu ngh\u0129 sao?");
            Realm.msg(serverPlayer, "\u0110\u1ebfn c\u1ea1nh " + CloudDay.dest(3) + " \u0111\u1ec3 ch\u1ecdn k\u1ebft th\u00fac.");
            if (CloudCast.near(serverPlayer, 3)) {
                Isekai.btn(serverPlayer, "Trao th\u01b0 cho Sora", "mdec1", "Th\u1ea3 th\u01b0 l\u00ean tr\u1eddi", "mdec2");
            }
        } else {
            Realm.msg(serverPlayer, n2 == 1 ? "\u00a7dL\u00e1 th\u01b0 v\u1ec1 nh\u00e0 \u2022 Sora c\u1ea5t th\u01b0 v\u00e0o chi\u1ebfc t\u00fai s\u00e1t tim." : "\u00a7bNg\u00e0n c\u00e1nh th\u01b0 \u2022 C\u1ea3 \u0111\u1ea3o c\u00f9ng g\u1eedi l\u1eddi nh\u1eafn l\u00ean tr\u1eddi.");
        }
        if (n > 0) {
            Isekai.btn(serverPlayer, "\u0110\u1ecdc l\u1ea1i \u2022 " + n + "/5", "mdea");
        }
        Isekai.btn(serverPlayer, "D\u1ea5u ch\u00e2n b\u00ed m\u1eadt", "mdtrail", "Nh\u1eadt tr\u00ecnh", "md");
    }

    static boolean handle(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        if (string.startsWith("mdtrail")) {
            SkyLetters.trail(serverPlayer, string, compoundTag);
            return true;
        }
        if (!string.startsWith("mde")) {
            return false;
        }
        int n = Realm.get(compoundTag, "echoPart");
        if (n < 0 || n > 5) {
            return true;
        }
        if (string.equals("mdea")) {
            SkyLetters.archive(serverPlayer, n);
            return true;
        }
        if (n < 5 && string.matches("mdep" + n + "[0-2]") && Realm.get(compoundTag, "echoBits") == 3 && SkyLetters.here(serverPlayer, SPOT[n])) {
            if (string.charAt(5) - 48 == RIGHT[n]) {
                Realm.put(compoundTag, "echoPart", n + 1);
                Realm.put(compoundTag, "echoBits", 0);
                Saga.inc(compoundTag, "petal", 2);
                SkyLetters.bloom(serverPlayer, CloudDay.VIEW[SPOT[n]], n);
                MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 0.8f + (float)n * 0.2f);
                Realm.msg(serverPlayer, "\u00a76" + FOUND[n]);
                Realm.msg(serverPlayer, "+2 c\u00e1nh \u0111\u00e0o");
                Isekai.btn(serverPlayer, "Ti\u1ebfp t\u1ee5c", "mde");
                return true;
            }
            Realm.msg(serverPlayer, "Ch\u01b0a kh\u1edbp. \u0110\u1ecdc l\u1ea1i l\u1eddi c\u1ee7a " + CloudCast.NAME[PAIR[n][1]] + " nh\u00e9.");
        }
        if (n == 5 && Realm.get(compoundTag, "echoEnd") == 0 && CloudCast.near(serverPlayer, 3) && string.matches("mde[cy][12]")) {
            int n2 = string.charAt(4) - 48;
            if (string.charAt(3) == 'c') {
                Realm.put(compoundTag, "echoAsk", n2);
                Realm.msg(serverPlayer, "Ch\u1ec9 ch\u1ecdn m\u1ed9t l\u1ea7n. C\u1ea3 hai k\u1ebft th\u00fac \u0111\u1ec1u t\u1eb7ng 6 c\u00e1nh v\u00e0 m\u1ed9t tim v\u1edbi Sora.");
                Isekai.btn(serverPlayer, n2 == 1 ? "X\u00e1c nh\u1eadn trao th\u01b0" : "X\u00e1c nh\u1eadn th\u1ea3 th\u01b0", "mdey" + n2, "Quay l\u1ea1i", "mde");
                return true;
            }
            if (Realm.get(compoundTag, "echoAsk") == n2) {
                Realm.put(compoundTag, "echoEnd", n2);
                Saga.inc(compoundTag, "petal", 6);
                Saga.inc(compoundTag, "heart3", 1);
                Realm.msg(serverPlayer, "+6 c\u00e1nh \u0111\u00e0o \u2022 +1 th\u00e2n thi\u1ebft v\u1edbi Sora");
                MoonFair.sound(serverPlayer, "block.bell.resonate", n2 == 1 ? 0.8f : 1.4f);
                SkyLetters.bloom(serverPlayer, CloudCast.POS[3], 4 + n2);
                Neighbors.react(serverPlayer, 3, MoonFair.time(serverPlayer));
            }
        }
        Realm.put(compoundTag, "echoAsk", 0);
        SkyLetters.open(serverPlayer, compoundTag);
        return true;
    }

    static int point(int n, int n2) {
        return Math.floorMod(n + (1 + Math.floorMod(n / 5, 4)) * n2, 5);
    }

    static void trail(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        int n = Cycle.day();
        int n2 = Realm.get(compoundTag, "trailStep");
        if (n2 < 0 || n2 >= 3) {
            Realm.msg(serverPlayer, "\u0110\u00e3 t\u00ecm \u0111\u1ee7 ba d\u1ea5u ch\u00e2n h\u00f4m nay.");
            Isekai.btn(serverPlayer, "Th\u01b0 t\u1eeb tr\u1eddi", "mde");
            return;
        }
        int n3 = SkyLetters.point(n, n2);
        if (string.equals("mdtrailfind" + n2 + "_" + n)) {
            if (SkyLetters.here(serverPlayer, n3)) {
                Realm.put(compoundTag, "trailStep", ++n2);
                MoonFair.sound(serverPlayer, "block.note_block.chime", 0.75f + (float)n2 * 0.25f);
                if (n2 == 3) {
                    Saga.inc(compoundTag, "petal", 3);
                    Realm.msg(serverPlayer, "\u00a76\u0110\u00e3 t\u00ecm \u0111\u1ee7 d\u1ea5u ch\u00e2n \u2022 +3 c\u00e1nh \u0111\u00e0o");
                    Isekai.btn(serverPlayer, "Th\u01b0 t\u1eeb tr\u1eddi", "mde");
                    return;
                }
                Realm.msg(serverPlayer, "\u0110\u00fang r\u1ed3i \u2022 " + CloudDay.VISTA[n3]);
                n3 = SkyLetters.point(n, n2);
            } else {
                Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u00fang ch\u1ed7 \u2022 " + HINT[n3][1]);
            }
        }
        Realm.msg(serverPlayer, "D\u1ea5u ch\u00e2n " + (n2 + 1) + "/3 \u2022 " + HINT[n3][0]);
        if (string.equals("mdtrailhint")) {
            Realm.msg(serverPlayer, SkyLetters.where(n3));
        }
        Isekai.btn(serverPlayer, "T\u00ecm t\u1ea1i \u0111\u00e2y", "mdtrailfind" + n2 + "_" + n, "Xem t\u1ecda \u0111\u1ed9", "mdtrailhint", "Th\u01b0 t\u1eeb tr\u1eddi", "mde");
    }
}

