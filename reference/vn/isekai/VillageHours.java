/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.CloudCast;
import vn.isekai.CloudDay;
import vn.isekai.Cycle;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Neighbors;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Saga;
import vn.isekai.SkyLetters;

final class VillageHours {
    static final int[] X = new int[]{1, 1, -1, 0, -1, -1, -1, 1, 0, -1};
    static final int[] Z = new int[]{0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
    static final String[] PERIOD = new String[]{"S\u1edbm mai", "Gi\u1eefa ng\u00e0y", "Chi\u1ec1u mu\u1ed9n", "\u0110\u00eam khuya"};
    static final String[][] DAY = new String[][]{{"Nh\u00e0o b\u1ed9t", "D\u1ecdn c\u01a1m", "N\u01b0\u1edbng b\u00e1nh hoa", "G\u00f3i b\u00e1nh cho Sora"}, {"So\u1ea1n m\u1ed3i", "V\u00e1 l\u01b0\u1edbi", "C\u00e2u c\u00e1", "G\u1ee1 d\u00e2y c\u00e2u"}, {"H\u00e1i hoa", "T\u01b0\u1edbi \u0111\u00e0o", "K\u1ebft v\u00f2ng", "\u00c9p hoa v\u00e0o s\u1ed5"}, {"Chia th\u01b0", "Chuy\u1ec3n b\u01b0u ki\u1ec7n", "Nh\u1eadn h\u1ed3i \u00e2m", "\u0110\u1ebfm tem"}, {"Lau chu\u00f4ng", "Bu\u1ed9c d\u1ea3i l\u1ee5a", "Th\u1eed chu\u00f4ng", "Nghe gi\u00f3"}, {"Th\u1ea3 c\u00e1", "R\u1eafc th\u1ee9c \u0103n", "\u0110\u1ebfm s\u00f3ng", "Soi tr\u0103ng"}, {"V\u1ebd b\u1ea3n \u0111\u1ed3", "\u0110o b\u00f3ng n\u1eafng", "Ch\u1ec9nh k\u00ednh", "Theo d\u00f5i sao"}, {"S\u1ea5y l\u00e1", "\u1ee6 tr\u00e0", "R\u00f3t tr\u00e0", "R\u1eeda \u1ea5m"}, {"Ch\u1ecdn h\u1ea1t", "X\u1edbi \u0111\u1ea5t", "Ch\u0103m m\u1ea7m", "Che s\u01b0\u01a1ng"}, {"K\u00e9o bu\u1ed3m", "\u0110\u1ecdc h\u01b0\u1edbng gi\u00f3", "Th\u1eaft n\u00fat d\u00e2y", "Th\u1eafp \u0111\u00e8n b\u1ebfn"}};
    static final int[] A = new int[]{0, 1, 2, 3, 4};
    static final int[] B = new int[]{7, 5, 8, 9, 6};
    static final String[][] DIALOG = new String[][]{{"Tr\u00e0 \u01a1i, b\u00e1nh h\u00f4m nay h\u01a1i ng\u1ecdt. C\u00f3 l\u00e1 n\u00e0o h\u1ee3p kh\u00f4ng?", "\u0110\u1ec3 m\u00ecnh \u1ee7 sen nh\u1ea1t. Gi\u1eef cho m\u00ecnh mi\u1ebfng b\u00e1nh g\u00f3c gi\u00f2n nh\u00e9!", "H\u1ed9p b\u00e1nh \u0111\u00e3 t\u1edbi. C\u1eadu pha th\u1eed ch\u00e9n \u0111\u1ea7u v\u1edbi m\u00ecnh nh\u00e9."}, {"Mi\u00ean, con c\u00e1 \u0111u\u00f4i b\u1ea1c l\u1ea1i chui v\u00e0o l\u01b0\u1edbi r\u1ed3i!", "Ch\u00fa th\u00e1o n\u00fat b\u00ean tr\u00e1i nh\u00e9. Ch\u00e1u mang \u00edt rong qua \u0111\u00e2y.", "K\u00eca, n\u00f3 \u0111ang d\u1eabn c\u1ea3 \u0111\u00e0n v\u1ec1. C\u1ea3m \u01a1n \u0111\u00e3 c\u1ee9u n\u00f3!"}, {"M\u1ed9c n\u00e0y, c\u00e0nh \u0111\u00e0o cu\u1ed1i v\u01b0\u1eddn ch\u01b0a ch\u1ecbu h\u00e9 n\u1ee5.", "Th\u1eed \u1ee7 g\u1ed1c b\u1eb1ng l\u00e1 kh\u00f4. M\u00ecnh v\u1eeba gom m\u1ed9t gi\u1ecf.", "N\u1ee5 \u0111\u1ea7u m\u00f9a \u0111\u00e3 m\u1edf. T\u1eb7ng b\u1ea1n m\u1ed9t c\u00e1nh l\u00e0m d\u1ea5u s\u00e1ch nh\u00e9."}, {"Ch\u00fa Lam, chuy\u1ebfn t\u00e0u t\u1ed1i nay c\u00f2n ch\u1ed7 cho m\u1ed9t t\u00fai th\u01b0 ch\u1ee9?", "C\u00f2n ch\u1ee9! Nh\u1edb bu\u1ed9c d\u00e2y xanh \u0111\u1ec3 t\u00f4i bi\u1ebft th\u01b0 n\u00e0o \u0111i xa.", "Gi\u00f3 \u0111\u1ed5i chi\u1ec1u v\u1eeba k\u1ecbp l\u00fac. Th\u01b0 \u0111\u00e3 l\u00ean thuy\u1ec1n r\u1ed3i."}, {"T\u00fa \u01a1i, sao h\u00f4m nay chu\u00f4ng l\u1ea1i rung tr\u01b0\u1edbc khi gi\u00f3 t\u1edbi?", "C\u00f3 m\u1ed9t v\u1ec7t sao b\u0103ng v\u1ec1 ph\u00eda \u0111\u00f4ng. G\u00f5 th\u00eam m\u1ed9t ti\u1ebfng nh\u00e9.", "M\u00ecnh ghi \u0111\u01b0\u1ee3c \u0111\u01b0\u1eddng \u0111i c\u1ee7a sao r\u1ed3i. N\u00e9t cu\u1ed1i gi\u1ed1ng m\u1ed9t n\u1ed1t nh\u1ea1c!"}};
    static final String[] TOKEN = new String[]{"H\u1ed9p b\u00e1nh", "N\u00fat l\u01b0\u1edbi", "Gi\u1ecf l\u00e1", "T\u00fai th\u01b0", "Chu\u00f4ng nh\u1ecf"};
    static final long[] stamp = new long[10];
    static final long[] hold = new long[10];
    static final int[] step = new int[10];
    static final int[] skin = new int[10];
    static final Map<ServerPlayer, long[]> heard = new WeakHashMap<ServerPlayer, long[]>();
    static final Map<ServerPlayer, Letter> pending = new WeakHashMap<ServerPlayer, Letter>();
    static final long[] bell = new long[10];
    static final String[] INVITE = new String[]{"Chi\u1ebfc b\u00e1nh cu\u1ed1i c\u00f9ng m\u00ecnh \u0111\u1ec3 d\u00e0nh cho b\u1ea1n.", "T\u1edb k\u00e9o gh\u1ebf \u0111\u00e2y. C\u00f9ng ng\u1eafm phao m\u1ed9t l\u00e1t nh\u00e9.", "Nh\u1edb gi\u1eef c\u00e1nh hoa n\u00e0y trong s\u1ed5.", "C\u00f3 th\u01b0 g\u1eedi c\u1eadu \u0111\u00e2y. Ch\u1eef k\u00fd l\u00e0 m\u1ed9t h\u00ecnh tr\u00e1i tim!", "\u0110\u1ec3 m\u00ecnh g\u00f5 c\u00e2u ch\u00e0o b\u1eb1ng chu\u00f4ng nh\u00e9.", "\u0110\u1ee9ng y\u00ean n\u00e0o, c\u00e1 \u0111ang b\u01a1i quanh ch\u00e2n b\u1ea1n.", "M\u00ecnh v\u1eeba \u0111\u1eb7t t\u00ean b\u1ea1n cho m\u1ed9t ch\u1ea5m s\u00e1ng.", "Ch\u00e9n \u0111\u1ea7u l\u00e0 c\u1ee7a b\u1ea1n. Th\u1eed ng\u1eedi h\u01b0\u01a1ng \u0111\u00e0o nh\u00e9.", "M\u00ecnh s\u1ebd ch\u0103m c\u00e2y con n\u00e0y gi\u00fap b\u1ea1n.", "H\u00f4m n\u00e0o gi\u00f3 \u0111\u1eb9p, ta l\u1ea1i ra kh\u01a1i nh\u00e9!"};

    VillageHours() {
    }

    static int phase(long l) {
        return (int)(Math.floorMod(l, 24000L) / 6000L);
    }

    static int pair(int n) {
        for (int i = 0; i < 5; ++i) {
            if (n != A[i] && n != B[i]) continue;
            return i;
        }
        return 0;
    }

    static int goal(int n, long l, int n2) {
        long l2 = Math.floorMod(l + (long)(68 * n), n2 == 3 ? 800 : (n2 == 1 ? 280 : 400));
        return l2 >= 60L && l2 < (long)(n2 == 3 ? 150 : 212) ? (n2 == 3 ? 4 : 8) : 0;
    }

    static String target(int n, int n2) {
        String string = n2 == 0 ? "interaction" : (n2 == 1 ? "item_display" : "text_display");
        return "execute positioned " + ((double)CloudCast.POS[n][0] + 0.5) + " 286 " + ((double)CloudCast.POS[n][1] + 0.5) + " run tp @e[type=minecraft:" + string + ",tag=" + (n2 == 0 ? "md_id" : (n2 == 1 ? "md_vis" : "md_name")) + n + ",distance=..5,limit=1] ";
    }

    static void position(ServerPlayer serverPlayer, int n, int n2) {
        double d = (double)CloudCast.POS[n][0] + 0.5 + (double)(X[n] * n2) * 0.25;
        double d2 = (double)CloudCast.POS[n][1] + 0.5 + (double)(Z[n] * n2) * 0.25;
        for (int i = 0; i < 3; ++i) {
            Isekai.cmd(serverPlayer, VillageHours.target(n, i) + d + " " + (i == 0 ? 286.0 : (i == 1 ? 286.875 : 288.18)) + " " + d2);
        }
    }

    static void advance(ServerPlayer serverPlayer, int n, long l) {
        int n2;
        int n3;
        int n4;
        if (stamp[n] == l && l != 0L) {
            return;
        }
        boolean bl = stamp[n] == 0L || l < stamp[n] || l - stamp[n] > 40L;
        VillageHours.stamp[n] = l;
        if (bl) {
            VillageHours.step[n] = 0;
            VillageHours.skin[n] = 0;
            VillageHours.hold[n] = 0L;
            Neighbors.until[n] = 0L;
            Neighbors.last[n] = 0L;
        }
        int n5 = step[n];
        int n6 = n4 = l < hold[n] || l < Neighbors.until[n] ? n5 : VillageHours.goal(n, l, VillageHours.period(serverPlayer));
        if (n4 > 0 && n5 == 0) {
            for (n3 = 1; n3 <= 2; ++n3) {
                if (Retreat.safe(serverPlayer.m_284548_(), CloudCast.POS[n][0] + n3 * X[n], 286, CloudCast.POS[n][1] + n3 * Z[n])) continue;
                n4 = 0;
                break;
            }
        }
        VillageHours.step[n] = n3 = n5 + Integer.compare(n4, n5);
        if (bl || n5 != n3 || l % 200L == 0L) {
            VillageHours.position(serverPlayer, n, n3);
        }
        if (l < bell[n] && bell[n] - l <= 60L && l >= Neighbors.until[n]) {
            Neighbors.react(serverPlayer, n, l);
            VillageHours.bell[n] = 0L;
        }
        if (l < Neighbors.until[n]) {
            return;
        }
        int n7 = n5 != n3 ? 602041 + 10 * (n3 / 2 % 2) : (VillageHours.period(serverPlayer) == 3 ? 602071 : (n2 = n3 > 0 ? 602061 : 602001));
        if (skin[n] != n2 || l - Neighbors.last[n] >= 80L || Neighbors.posed[n]) {
            VillageHours.skin[n] = n2;
            Neighbors.pose(serverPlayer, n, false, (int)(l / 24L % 2L));
            Neighbors.last[n] = l;
            if (n2 == 602061) {
                Isekai.cmd(serverPlayer, "particle minecraft:" + Neighbors.fx[n] + " " + ((double)CloudCast.POS[n][0] + 0.5 + (double)(X[n] * 2)) + " 287 " + ((double)CloudCast.POS[n][1] + 0.5 + (double)(Z[n] * 2)) + " .18 .13 .18 .01 3 normal @a[distance=..14,tag=!ik_light13]");
            }
        }
    }

    static int period(ServerPlayer serverPlayer) {
        return VillageHours.phase(serverPlayer.m_284548_().m_46468_());
    }

    static void receive(ServerPlayer serverPlayer, long l) {
        Letter letter = pending.get(serverPlayer);
        if (letter == null) {
            return;
        }
        if (letter.due - l > 60L || l - letter.due > 40L) {
            pending.remove(serverPlayer);
            return;
        }
        if (l < letter.due) {
            return;
        }
        pending.remove(serverPlayer);
        if (!MoonFair.close(serverPlayer, CloudCast.POS[letter.local][0], CloudCast.POS[letter.local][1], 9.0) || CloudDay.games.containsKey(serverPlayer) || CloudDay.lights.containsKey(serverPlayer)) {
            return;
        }
        int n = letter.sender;
        int n2 = B[n];
        Realm.msg(serverPlayer, "\u00a7dH\u1ed3i \u00e2m \u2022 " + CloudCast.NAME[n2] + "  \u00a7f" + DIALOG[n][1]);
        int n3 = n2 == letter.local ? A[n] : n2;
        VillageHours.bell[n3] = l + 60L;
        VillageHours.hold[n3] = Math.max(hold[n3], l + 60L);
        MoonFair.sound(serverPlayer, "block.note_block.chime", 1.2f);
    }

    static void ambient(ServerPlayer serverPlayer2, int n, long l) {
        int n2 = VillageHours.pair(n);
        long[] lArray = heard.computeIfAbsent(serverPlayer2, serverPlayer -> new long[5]);
        if (lArray[n2] > l && lArray[n2] - l <= 2500L) {
            return;
        }
        if (pending.containsKey(serverPlayer2)) {
            return;
        }
        lArray[n2] = l + 2400L;
        Realm.msg(serverPlayer2, "\u00a7bTh\u01b0 gi\u00f3 \u2022 " + CloudCast.NAME[A[n2]] + "  \u00a7f" + DIALOG[n2][0]);
        pending.put(serverPlayer2, new Letter(n2, n, l + 48L));
        VillageHours.hold[n] = l + 60L;
    }

    static void greet(ServerPlayer serverPlayer, int n) {
        long l = MoonFair.time(serverPlayer);
        VillageHours.hold[n] = l + 100L;
        Realm.msg(serverPlayer, PERIOD[VillageHours.period(serverPlayer)] + " \u2022 " + DAY[n][VillageHours.period(serverPlayer)]);
        Isekai.btn(serverPlayer, "Ngh\u1ec9 c\u00f9ng " + CloudCast.NAME[n], "mdrest" + n, "C\u00f9ng gi\u00fap b\u1ea1n \u0111\u1ea3o", "mdpair", "L\u1ecbch h\u00f4m nay", "mdhours");
    }

    static boolean handle(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        String string2;
        if (string.matches("mdrest[0-9]")) {
            int n = string.charAt(6) - 48;
            if (!CloudCast.near(serverPlayer, n) || (Realm.get(compoundTag, "seen") & 1 << n) == 0) {
                Realm.msg(serverPlayer, "\u0110\u1ebfn g\u1eb7p " + CloudDay.dest(n));
                return true;
            }
            long l = MoonFair.time(serverPlayer);
            if ((Realm.get(compoundTag, "windChat") & 1 << n) == 0) {
                Realm.put(compoundTag, "windChat", Realm.get(compoundTag, "windChat") | 1 << n);
                VillageHours.hold[n] = l + 160L;
                Neighbors.react(serverPlayer, n, l);
                MoonFair.sound(serverPlayer, "block.note_block.chime", 0.8f + 0.065f * (float)n);
                Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 " + INVITE[n]);
            } else {
                Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 Mai l\u1ea1i gh\u00e9 nh\u00e9. M\u00ecnh c\u00f2n vi\u1ec7c ph\u1ea3i l\u00e0m r\u1ed3i.");
            }
            Isekai.btn(serverPlayer, "C\u00f9ng gi\u00fap b\u1ea1n \u0111\u1ea3o", "mdpair", "Nh\u1eadt tr\u00ecnh", "md");
            return true;
        }
        if (string.equals("mdhours")) {
            int n = VillageHours.period(serverPlayer);
            Realm.msg(serverPlayer, "\u00a76" + PERIOD[n] + " \u2022 L\u1ecbch c\u01b0 d\u00e2n");
            for (int i = 0; i < 10; ++i) {
                Realm.msg(serverPlayer, CloudCast.NAME[i] + " \u2022 " + DAY[i][n] + " \u2022 X " + CloudCast.POS[i][0] + " Z " + CloudCast.POS[i][1]);
            }
            Isekai.btn(serverPlayer, "C\u00f9ng gi\u00fap b\u1ea1n \u0111\u1ea3o", "mdpair", "Nh\u1eadt tr\u00ecnh", "md");
            return true;
        }
        if (!string.startsWith("mdpair")) {
            return false;
        }
        int n = Cycle.day();
        int n2 = Math.floorMod(n, 5);
        int n3 = A[n2];
        int n4 = B[n2];
        int n5 = n % 2 == 0 ? -27 : 27;
        int n6 = Realm.get(compoundTag, "windStep");
        String string3 = string2 = n5 < 0 ? "L\u1ea7u Hoa" : "\u0110\u00e0i Sao";
        if (string.equals("mdpair" + n6 + "_" + n) && n6 >= 0 && n6 < 3) {
            boolean bl;
            boolean bl2 = n6 == 1 ? MoonFair.close(serverPlayer, n5, 20, 3.0) : (CloudCast.near(serverPlayer, n6 == 0 ? n3 : n4) && (Realm.get(compoundTag, "seen") & 1 << (n6 == 0 ? n3 : n4)) != 0 ? true : (bl = false));
            if (bl) {
                Realm.put(compoundTag, "windStep", ++n6);
                MoonFair.sound(serverPlayer, "block.note_block.chime", 0.8f + (float)n6 * 0.2f);
                if (n6 == 1) {
                    Realm.msg(serverPlayer, CloudCast.NAME[n3] + " \u2022 " + DIALOG[n2][0]);
                    Realm.msg(serverPlayer, CloudCast.NAME[n4] + " \u2022 " + DIALOG[n2][1]);
                }
                if (n6 == 2) {
                    SkyLetters.bloom(serverPlayer, new int[]{n5, 20}, n5 < 0 ? 5 : 6);
                }
                if (n6 == 3) {
                    Saga.inc(compoundTag, "petal", 2);
                    Saga.inc(compoundTag, "heart" + n3, 1);
                    Saga.inc(compoundTag, "heart" + n4, 1);
                    Realm.msg(serverPlayer, CloudCast.NAME[n4] + " \u2022 " + DIALOG[n2][2]);
                }
            } else {
                Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u00fang n\u01a1i ho\u1eb7c ch\u01b0a g\u1eb7p b\u1ea1n. H\u00e3y ki\u1ec3m tra ch\u1ec9 d\u1eabn.");
            }
        }
        Realm.msg(serverPlayer, "\u00a7dB\u1ea1n \u0111\u1ea3o \u2022 " + TOKEN[n2] + " \u2022 " + n6 + "/3");
        if (n6 == 3) {
            Realm.msg(serverPlayer, "\u0110\u00e3 xong h\u00f4m nay \u2022 2 c\u00e1nh \u0111\u00e0o v\u00e0 1 tim v\u1edbi m\u1ed7i ng\u01b0\u1eddi.");
        } else {
            Realm.msg(serverPlayer, n6 == 1 ? string2 + " \u2022 X " + n5 + " Z 20 \u2022 Theo c\u1ea7u t\u1eeb ch\u1ee3 ph\u00eda nam." : "Nh\u1ea5p ph\u1ea3i \u2022 " + CloudDay.dest(n6 == 0 ? n3 : n4));
            Isekai.btn(serverPlayer, new String[]{n6 == 0 ? "Nh\u1eadn vi\u1ec7c" : (n6 == 1 ? "\u0110\u00f3ng d\u1ea5u t\u1ea1i " + string2 : "Trao " + TOKEN[n2]), "mdpair" + n6 + "_" + n});
        }
        Isekai.btn(serverPlayer, "L\u1ecbch h\u00f4m nay", "mdhours", "Nh\u1eadt tr\u00ecnh", "md");
        return true;
    }

    record Letter(int sender, int local, long due) {
    }
}

