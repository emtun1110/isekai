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
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.VillageHours;

final class Neighbors {
    static final String[] welcome = new String[]{"V\u1eeba k\u1ecbp l\u00fac! M\u1ebb b\u00e1nh \u0111\u1ea7u ti\u00ean \u0111\u00e3 ra l\u00f2.", "Kh\u1ebd b\u01b0\u1edbc th\u00f4i, \u0111\u00e0n c\u00e1 v\u1eeba quay l\u1ea1i.", "\u0110\u1ee1 gi\u00fap m\u00ecnh c\u00e0nh \u0111\u00e0o n\u00e0y nh\u00e9?", "May qu\u00e1, m\u00ecnh \u0111ang c\u1ea7n ng\u01b0\u1eddi nh\u1edb \u0111\u01b0\u1eddng!", "Th\u1eed nghe n\u1ed1t cao nh\u1ea5t trong gi\u00f3 nh\u00e9.", "\u0110\u1ee3i ch\u00fat\u2026 phao v\u1eeba nh\u00fac nh\u00edch!", "\u0110\u1ebfm c\u00f9ng m\u00ecnh m\u1ed9t v\u1ec7t sao nh\u00e9?", "Tr\u00e0 m\u1edbi pha \u0111\u00e2y. B\u1ea1n th\u00edch v\u1ecb n\u00e0o?", "L\u1ea1i \u0111\u00e2y, c\u00f3 m\u1ea7m v\u1eeba nh\u00fa!", "Gi\u1eef m\u0169 nh\u00e9! S\u1eafp \u0111\u1ed5i h\u01b0\u1edbng gi\u00f3 \u0111\u1ea5y."};
    static final String[] ask = new String[]{"Qu\u00e1n \u0111\u00f4ng th\u1ebf, m\u00ecnh gi\u00fap g\u00ec \u0111\u01b0\u1ee3c?", "Ch\u00fa \u0111\u00e3 t\u1eebng c\u00e2u tr\u01b0\u1ee3t ch\u01b0a?", "Sao b\u1ea1n bu\u1ed9c ch\u1ec9 l\u00ean c\u00e0nh \u0111\u00e0o?", "B\u1ee9c th\u01b0 n\u00e0o kh\u00f3 g\u1eedi nh\u1ea5t?", "Chu\u00f4ng v\u1ee1 th\u00ec l\u00e0m th\u1ebf n\u00e0o?", "Sao c\u1ee9 nh\u00ecn xu\u1ed1ng n\u01b0\u1edbc v\u1eady?", "C\u00f3 ng\u00f4i sao n\u00e0o \u0111i l\u1ea1c kh\u00f4ng?", "N\u1ebfu tr\u00e0 qu\u00e1 ng\u1ecdt th\u00ec sao?", "Sao chi\u1ebfc l\u00e1 n\u00e0y c\u1ee9 rung?", "M\u00ecnh s\u1ee3 \u0111\u1ed9 cao, \u0111i thuy\u1ec1n sao \u0111\u00e2y?"};
    static final String[] reply = new String[]{"Gi\u1eef h\u1ed9 chi\u1ebfc gh\u1ebf c\u1ea1nh c\u1eeda. Sora \u0111i c\u1ea3 ng\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c ng\u1ed3i.", "Su\u1ed1t \u0111\u1ea5y! T\u1ed1i qua c\u00f2n k\u00e9o l\u00ean \u0111\u00f4i gi\u00e0y c\u1ee7a ch\u00ednh m\u00ecnh.", "\u0110\u1ec3 bi\u1ebft c\u00e0nh n\u00e0o \u0111\u00e3 h\u1ee9a t\u1eb7ng Yui. C\u00e0nh n\u00e0y l\u00e0 ph\u1ea7n b\u1ea1n.", "Th\u01b0 g\u1eedi cho m\u00ecnh. T\u1edb c\u1ee9 v\u00f2ng qua c\u1eeda nh\u00e0 m\u00e0 qu\u00ean th\u1ea3 v\u00e0o h\u00f2m.", "T\u1edb treo m\u1ea3nh v\u1ee1 l\u00ean d\u00e2y. Gi\u00f3 t\u00ecm ra m\u1ed9t n\u1ed1t m\u1edbi.", "C\u00e1 ch\u01b0a c\u1eafn, nh\u01b0ng d\u01b0\u1edbi \u0111\u00f3 c\u00f3 hai ch\u00fang ta \u0111ang n\u00f3i chuy\u1ec7n.", "C\u00f3 ch\u1ee9. M\u00ecnh th\u1eafp \u0111\u00e8n \u1edf c\u1ea7u t\u00e0u \u0111\u1ec3 n\u00f3 bi\u1ebft \u0111\u01b0\u1eddng v\u1ec1.", "Chia \u0111\u00f4i ch\u00e9n r\u1ed3i th\u00eam n\u01b0\u1edbc. Ti\u1ec7n th\u1ec3 m\u00ecnh u\u1ed1ng c\u00f9ng nh\u00e9!", "N\u00f3 \u0111ang nghe ti\u1ebfng chu\u00f4ng \u0111\u1ea5y. C\u00fai xu\u1ed1ng g\u1ea7n h\u01a1n m\u1ed9t ch\u00fat.", "Nh\u00ecn v\u00e0o \u0111\u01b0\u1eddng ch\u00e2n tr\u1eddi. C\u1ee9 n\u1eafm tay l\u00e1i, t\u00f4i gi\u1eef bu\u1ed3m cho."};
    static final String[] question = new String[]{"Ai giao th\u01b0 quanh \u0111\u1ea3o?", "H\u1ed3 L\u01b0u Ly do ai tr\u00f4ng?", "Ai ch\u0103m v\u01b0\u1eddn \u00f4 s\u00e1ng?", "Ai \u0111ang pha tr\u00e0 \u1edf ch\u1ee3?", "Ai l\u00e1i thuy\u1ec1n \u1edf b\u1ebfn bu\u1ed3m?", "Ai \u0111\u1ecdc sao \u1edf \u0111i\u1ec7n?", "Ai gi\u1eef chu\u00f4ng ph\u00eda t\u00e2y?", "Ai ch\u1edd \u1edf b\u1ebfp \u0111\u1ea7u \u0111\u1ea3o?", "Ai c\u1ea7m c\u1ea7n c\u00e2u c\u1ea1nh qu\u00e1n?", "Ai gi\u1eef v\u01b0\u1eddn g\u1ea7n b\u01b0u tr\u1ea1m?"};
    static final String[][] more = new String[][]{{"T\u00fai th\u01b0 c\u1ee7a ai b\u1ecb gi\u00f3 cu\u1ed1n?", "Ai canh phao \u0111\u1ec3 b\u00e1o l\u00fac k\u00e9o?", "Ai ch\u0103m m\u1ea7m c\u00e2y d\u01b0\u1edbi m\u00e1i k\u00ednh?", "Ai bi\u1ebft c\u00f4ng th\u1ee9c ba v\u1ecb h\u00f4m nay?", "Chu\u00f4ng v\u1ee1 \u0111\u01b0\u1ee3c ai treo l\u1ea1i tr\u00ean d\u00e2y?", "Ai c\u00e2u nh\u1ea7m gi\u00e0y c\u1ee7a m\u00ecnh?", "Ai \u0111\u1ebfm v\u1ec7t sao tr\u00ean tr\u1eddi?", "Ai v\u1eeba n\u01b0\u1edbng xong m\u1ebb b\u00e1nh \u0111\u1ea7u?", "Ai bu\u1ed9c ch\u1ec9 l\u00ean c\u00e0nh \u0111\u00e0o?", "Ai gi\u1eef bu\u1ed3m khi b\u1ea1n c\u1ea7m l\u00e1i?"}, {"Ai hay qu\u00ean g\u1eedi th\u01b0 cho ch\u00ednh m\u00ecnh?", "Ai k\u1ec3 v\u1ec1 b\u1ea7u tr\u1eddi th\u1ee9 hai d\u01b0\u1edbi h\u1ed3?", "G\u1ea1c c\u1ee7a ai m\u1ecdc l\u00e1 khi gi\u1ea3i xong v\u01b0\u1eddn?", "Ai pha th\u00eam n\u01b0\u1edbc khi tr\u00e0 qu\u00e1 ng\u1ecdt?", "Ai t\u00ecm ra n\u1ed1t m\u1edbi t\u1eeb m\u1ea3nh v\u1ee1?", "Ai t\u01b0\u1edfng b\u00f3ng kh\u00ed c\u1ea7u l\u00e0 c\u00e1 l\u1edbn?", "Ai th\u1eafp \u0111\u00e8n cho sao \u0111i l\u1ea1c?", "Ai gi\u1eef gh\u1ebf c\u1ea1nh c\u1eeda cho Sora?", "Ai \u0111\u1ec3 d\u00e0nh c\u00e0nh hoa cho Yui?", "Ai c\u00f3 c\u00e1nh bu\u1ed3m may b\u1eb1ng th\u01b0 c\u0169?"}};
    static final int[] answer = new int[]{3, 5, 8, 7, 9, 6, 4, 0, 1, 2};
    static final String[] fx = new String[]{"smoke", "splash", "cherry_leaves", "cloud", "note", "bubble_pop", "end_rod", "smoke", "happy_villager", "cloud"};
    static final Map<ServerPlayer, long[]> greetings = new WeakHashMap<ServerPlayer, long[]>();
    static final long[] last = new long[10];
    static final long[] until = new long[10];
    static final boolean[] posed = new boolean[10];

    Neighbors() {
    }

    static int indexQ(int n, int n2) {
        return Math.floorMod(n + n2, 10);
    }

    static int target(int n, int n2) {
        return answer[Neighbors.indexQ(n, n2)];
    }

    static String prompt(int n, int n2) {
        int n3 = Neighbors.indexQ(n, n2);
        int n4 = Math.floorMod(n2 / 10 + n, 3);
        return n4 == 0 ? question[n3] : more[n4 - 1][n3];
    }

    static int slot(int n, int n2) {
        return Math.floorMod(n * 7 + n2, 3);
    }

    static int who(int n, int n2, int n3) {
        return (Neighbors.target(n, n2) + (n3 - Neighbors.slot(n, n2) + 3) % 3 * 3) % 10;
    }

    static void pose(ServerPlayer serverPlayer, int n, boolean bl, int n2) {
        String string;
        String string2;
        double d = (double)CloudCast.POS[n][0] + 0.5;
        double d2 = (double)CloudCast.POS[n][1] + 0.5;
        String string3 = bl ? ".034" : (string2 = n2 == 0 ? "-.009" : ".009");
        String string4 = bl ? "1.026" : (string = n2 == 0 ? "1.0" : "1.012");
        String string5 = bl ? ".024" : (n2 == 0 ? "0.0" : ".011");
        String string6 = "execute positioned " + d + " 286 " + d2 + " run data merge entity @e[type=minecraft:item_display,tag=md_vis" + n + ",distance=..5,limit=1] ";
        String string7 = ",item:{id:\"minecraft:knowledge_book\",Count:1b,tag:{CustomModelData:" + ((bl ? 602021 : Math.max(602001, VillageHours.skin[n])) + n) + "}}";
        Isekai.cmd(serverPlayer, string6 + "{start_interpolation:0,interpolation_duration:" + (bl ? 5 : 18) + ",transformation:{translation:[0f," + string5 + "f,0f],left_rotation:[0f,0f," + string2 + "f,0.99996f],scale:[1f," + string + "f,1f],right_rotation:[0f,0f,0f,1f]}" + string7 + "}");
        Neighbors.posed[n] = bl;
        if (bl) {
            Isekai.cmd(serverPlayer, "particle minecraft:" + fx[n] + " " + (d + (double)(VillageHours.X[n] * VillageHours.step[n]) * 0.25) + " 287.9 " + (d2 + (double)(VillageHours.Z[n] * VillageHours.step[n]) * 0.25) + " .23 .16 .23 .01 5 normal @a[distance=..18,tag=!ik_light13]");
        }
    }

    static void react(ServerPlayer serverPlayer, int n, long l) {
        if (until[n] > l && until[n] - l <= 36L) {
            return;
        }
        Neighbors.pose(serverPlayer, n, true, 0);
        Neighbors.last[n] = l;
        Neighbors.until[n] = l + 36L;
        MoonFair.sound(serverPlayer, n % 2 == 0 ? "block.note_block.harp" : "block.note_block.chime", 0.74f + 0.085f * (float)n);
    }

    static void pulse(ServerPlayer serverPlayer2, long l) {
        if (l % 4L != 0L) {
            return;
        }
        VillageHours.receive(serverPlayer2, l);
        for (int i = 0; i < 10; ++i) {
            boolean bl;
            double d;
            double d2 = serverPlayer2.m_20185_() - (double)CloudCast.POS[i][0] - 0.5;
            double d3 = d2 * d2 + (d = serverPlayer2.m_20189_() - (double)CloudCast.POS[i][1] - 0.5) * d;
            if (d3 > 256.0) continue;
            VillageHours.advance(serverPlayer2, i, l);
            if (d3 > 121.0) continue;
            boolean bl2 = bl = l < last[i] || l - last[i] > 80L;
            if (bl) {
                Neighbors.last[i] = 0L;
                Neighbors.until[i] = 0L;
            }
            if (!(d3 < 10.0) || !CloudCast.near(serverPlayer2, i) || CloudDay.games.containsKey(serverPlayer2) || CloudDay.lights.containsKey(serverPlayer2)) continue;
            long[] lArray = greetings.computeIfAbsent(serverPlayer2, serverPlayer -> new long[10]);
            if (lArray[i] == 0L || l - lArray[i] > 1200L || l < lArray[i]) {
                MoonFair.tell(serverPlayer2, "\u00a7e" + CloudCast.NAME[i] + " \u00a7f\u2022 " + welcome[i]);
                Neighbors.react(serverPlayer2, i, l);
                VillageHours.ambient(serverPlayer2, i, l);
            }
            lArray[i] = Math.max(1L, l);
        }
    }

    static void greet(ServerPlayer serverPlayer, int n) {
        Neighbors.react(serverPlayer, n, MoonFair.time(serverPlayer));
        VillageHours.greet(serverPlayer, n);
        Isekai.btn(serverPlayer, ask[n], "mdsay" + n, "\u0110\u1ed1 vui quanh \u0111\u1ea3o", "mdask" + n);
    }

    static void quiz(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        int n2 = Cycle.day();
        Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 " + Neighbors.prompt(n, n2));
        for (int i = 0; i < 3; ++i) {
            Isekai.btn(serverPlayer, CloudCast.NAME[Neighbors.who(n, n2, i)], "mdquiz" + n + i);
        }
    }

    static boolean handle(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        if (string.equals("mdcircle")) {
            int n = Realm.get(compoundTag, "circle");
            Realm.msg(serverPlayer, "B\u1ea1n \u0111\u1ea3o \u2022 " + Integer.bitCount(n) + "/10 \u2022 M\u1ed7i ng\u01b0\u1eddi m\u1ed9t c\u00e2u m\u1ed7i ng\u00e0y.");
            Realm.msg(serverPlayer, "\u0110\u00fang 3 c\u00e2u nh\u1eadn 2 c\u00e1nh \u0111\u00e0o. \u0110\u1ee7 10 c\u00e2u nh\u1eadn th\u00eam 3 c\u00e1nh.");
            for (int i = 0; i < 10; ++i) {
                Realm.msg(serverPlayer, ((n & 1 << i) == 0 ? "Ch\u01b0a gi\u1ea3i \u2022 " : "\u0110\u00e3 gi\u1ea3i \u2022 ") + CloudDay.dest(i));
            }
            Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md");
            return true;
        }
        if (!string.matches("md(say|ask)[0-9]|mdquiz[0-9][0-2]")) {
            return false;
        }
        boolean bl = string.startsWith("mdquiz");
        int n = string.charAt(bl ? 6 : 5) - 48;
        int n2 = 1 << n;
        if (!CloudCast.near(serverPlayer, n) || (Realm.get(compoundTag, "seen") & n2) == 0) {
            Realm.msg(serverPlayer, "\u0110\u1ebfn g\u1ea7n v\u00e0 nh\u1ea5p ph\u1ea3i \u0111\u1ec3 g\u1eb7p " + CloudDay.dest(n));
            return true;
        }
        Neighbors.react(serverPlayer, n, MoonFair.time(serverPlayer));
        int n3 = Realm.get(compoundTag, "circle");
        if (string.startsWith("mdsay")) {
            Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 " + reply[n]);
            Realm.msg(serverPlayer, Realm.get(compoundTag, "heart" + n) >= 3 ? CloudDay.SECRET[n] : "G\u1eb7p l\u1ea1i v\u00e0o ng\u00e0y mai \u0111\u1ec3 t\u0103ng th\u00e2n thi\u1ebft.");
            Isekai.btn(serverPlayer, "\u0110\u1ed1 vui quanh \u0111\u1ea3o", "mdask" + n);
        } else if ((n3 & n2) != 0) {
            Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 H\u00f4m nay b\u1ea1n gi\u1ea3i \u0111\u01b0\u1ee3c c\u00e2u c\u1ee7a m\u00ecnh r\u1ed3i!");
        } else if (!bl) {
            Neighbors.quiz(serverPlayer, compoundTag, n);
        } else if (string.charAt(7) - 48 != Neighbors.slot(n, Cycle.day())) {
            Realm.msg(serverPlayer, CloudCast.NAME[n] + " \u2022 G\u1ee3i \u00fd nh\u00e9, ng\u01b0\u1eddi \u1ea5y l\u00e0 " + CloudCast.ROLE[Neighbors.target(n, Cycle.day())] + ".");
            Isekai.btn(serverPlayer, "Th\u1eed l\u1ea1i", "mdask" + n);
        } else {
            Realm.put(compoundTag, "circle", n3 |= n2);
            int n4 = Integer.bitCount(n3);
            int n5 = n4 == 3 ? 2 : (n4 == 10 ? 3 : 0);
            Realm.msg(serverPlayer, "\u0110\u00fang r\u1ed3i! " + CloudCast.NAME[Neighbors.target(n, Cycle.day())] + " \u2022 " + n4 + "/10");
            if (n5 > 0) {
                Saga.inc(compoundTag, "petal", n5);
                Realm.msg(serverPlayer, "Qu\u00e0 \u0111\u1ed1 vui \u2022 +" + n5 + " c\u00e1nh \u0111\u00e0o");
            }
            for (int i = 1; i < 10; ++i) {
                int n6 = (n + i) % 10;
                if ((n3 & 1 << n6) != 0) continue;
                Realm.msg(serverPlayer, "Gh\u00e9 ti\u1ebfp \u2022 " + CloudDay.dest(n6));
                break;
            }
        }
        Isekai.btn(serverPlayer, "Ti\u1ebfn \u0111\u1ed9 \u0111\u1ed1 vui", "mdcircle", "Nh\u1eadt tr\u00ecnh", "md");
        return true;
    }
}

