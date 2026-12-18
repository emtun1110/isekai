/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Bazaar;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.Village;

final class Season {
    static final String[] NAMES = new String[]{"H\u1ea1 boss t\u1ea7ng m\u1edbi", "Thu ho\u1ea1ch \u0111\u00e0o", "B\u00e1n l\u00f4 n\u00f4ng s\u1ea3n", "Ph\u1ea3n k\u00edch tr\u00fang boss"};
    static final int[] GOAL = new int[]{3, 2, 8, 12};
    static final int[] PAY = new int[]{150, 65, 75, 100};
    static final int[] DUST = new int[]{6, 3, 3, 4};
    static final int[] COST = new int[]{250, 500, 900, 1400, 2000};

    Season() {
    }

    static CompoundTag progress(CompoundTag compoundTag, int n) {
        CompoundTag compoundTag2 = compoundTag.m_128469_("skyWeek");
        if (compoundTag2.m_128451_("w") != n || !compoundTag.m_128441_("skyWeek")) {
            compoundTag2 = new CompoundTag();
            compoundTag2.m_128405_("w", n);
            compoundTag.m_128365_("skyWeek", (Tag)compoundTag2);
        }
        return compoundTag2;
    }

    static CompoundTag state(ServerPlayer serverPlayer) {
        return Season.progress(Isekai.data((Player)serverPlayer), Bazaar.week(Economy.day()));
    }

    static void advance(ServerPlayer serverPlayer, int n) {
        String string;
        CompoundTag compoundTag;
        int n2;
        Constellation.advance(serverPlayer, n);
        if (n != 3) {
            Village.activity(serverPlayer, n);
        }
        if ((n2 = (compoundTag = Season.state(serverPlayer)).m_128451_(string = "n" + n)) < GOAL[n]) {
            compoundTag.m_128405_(string, n2 + 1);
            if (n2 + 1 == GOAL[n] && n != 3) {
                Isekai.bar(serverPlayer, "\u00a76\u2726 Ho\u00e0n th\u00e0nh \u2022 " + NAMES[n] + " \u2022 C\u1eeda h\u00e0ng \u2192 Tu\u1ea7n");
            }
        }
    }

    static int rank(ServerPlayer serverPlayer) {
        return Math.min(5, Math.max(0, Isekai.val((Player)serverPlayer, "skyRank")));
    }

    static int sale(ServerPlayer serverPlayer, int n) {
        return Isekai.val((Player)serverPlayer, "dsPath") == 3 ? n + n * (10 + 2 * Season.rank(serverPlayer)) / 100 : n;
    }

    static String fmt(int n) {
        return n / 10 + "," + n % 10 + "%";
    }

    static void menu(ServerPlayer serverPlayer, String string) {
        int n;
        int n2;
        int n3;
        CompoundTag compoundTag = Season.state(serverPlayer);
        int n4 = compoundTag.m_128451_("paid");
        if (string.startsWith("weekly") && string.length() == 7) {
            n3 = string.charAt(6) - 48;
            if (n3 >= 0 && n3 < 4 && (n4 & 1 << n3) == 0 && compoundTag.m_128451_("n" + n3) >= GOAL[n3]) {
                compoundTag.m_128405_("paid", n4 |= 1 << n3);
                n2 = Integer.bitCount(n4);
                n = PAY[n3] + (n2 == 4 ? 100 : 0);
                int n5 = DUST[n3] + (n2 == 4 ? 4 : 0);
                Isekai.book((Player)serverPlayer).add("coin", n);
                Dawn.give(serverPlayer, n5);
                if (n2 <= 3) {
                    Isekai.set((Player)serverPlayer, "skyToken", Math.min(9999, Isekai.val((Player)serverPlayer, "skyToken") + 1));
                }
                String string2 = "Tu\u1ea7n \u2022 +" + n + " xu \u2022 +" + n5 + " m\u1ea3nh" + (n2 <= 3 ? " \u2022 +1 \u1ea5n luy\u1ec7n" : " \u2022 \u0110\u1ee7 b\u1ed9");
                Dawn.record(serverPlayer, string2);
                Isekai.say(serverPlayer, "\u00a7a" + string2);
            } else {
                Isekai.say(serverPlayer, "Ch\u01b0a \u0111\u1ee7 ti\u1ebfn \u0111\u1ed9 ho\u1eb7c \u0111\u00e3 nh\u1eadn.");
            }
        }
        n3 = Season.rank(serverPlayer);
        if (string.startsWith("study") && string.length() == 6) {
            if (n3 == 5 || string.charAt(5) - 48 != n3 + 1) {
                Isekai.say(serverPlayer, "B\u1eadc chuy\u00ean m\u00f4n \u0111\u00e3 thay \u0111\u1ed5i.");
            } else if (Isekai.val((Player)serverPlayer, "skyToken") < 1) {
                Isekai.say(serverPlayer, "C\u1ea7n m\u1ed9t \u1ea5n luy\u1ec7n t\u1eeb ph\u1ea7n th\u01b0\u1edfng tu\u1ea7n.");
            } else if (!Isekai.book((Player)serverPlayer).spend(COST[n3])) {
                Isekai.say(serverPlayer, "Ch\u01b0a \u0111\u1ee7 xu.");
            } else {
                Isekai.set((Player)serverPlayer, "skyToken", Isekai.val((Player)serverPlayer, "skyToken") - 1);
                Isekai.set((Player)serverPlayer, "skyRank", ++n3);
                Dawn.record(serverPlayer, "Chuy\u00ean m\u00f4n " + n3 + "  \u2212" + COST[n3 - 1] + " xu");
                Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 m\u1edf chuy\u00ean m\u00f4n b\u1eadc " + n3);
            }
        }
        Isekai.say(serverPlayer, "\u00a76Chuy\u00ean m\u00f4n " + n3 + "/5 \u2022 " + Isekai.val((Player)serverPlayer, "skyToken") + " \u1ea5n luy\u1ec7n \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
        Isekai.say(serverPlayer, "M\u1ed7i b\u1eadc th\u00eam 1% c\u00f4ng Ti\u00ean phong, 0,6% th\u1ee7 H\u1ed9 v\u1ec7 ho\u1eb7c 2% gi\u00e1 b\u00e1n Th\u01b0\u01a1ng nh\u00e2n. Ch\u1ec9 h\u01b0\u1edbng \u0111ang ch\u1ecdn c\u00f3 hi\u1ec7u l\u1ef1c.");
        if (n3 < 5) {
            Isekai.btn(serverPlayer, "L\u00ean b\u1eadc " + (n3 + 1) + " \u2022 1 \u1ea5n + " + COST[n3] + " xu", "study" + (n3 + 1));
        }
        Isekai.say(serverPlayer, "\u00a7b\u0110\u1ed5i l\u00fac 0h th\u1ee9 Hai \u2022 Ba m\u1ee5c \u0111\u1ea7u nh\u1eadn m\u1ed7i m\u1ee5c 1 \u1ea5n. M\u1ee5c cu\u1ed1i th\u01b0\u1edfng th\u00eam 100 xu v\u00e0 4 m\u1ea3nh.");
        for (n2 = 0; n2 < 4; ++n2) {
            n = compoundTag.m_128451_("n" + n2);
            String string3 = NAMES[n2] + "  " + n + "/" + GOAL[n2];
            if ((n4 & 1 << n2) != 0) {
                Isekai.say(serverPlayer, "\u00a7a\u2713 " + string3 + " \u2022 \u0110\u00e3 nh\u1eadn");
                continue;
            }
            if (n >= GOAL[n2]) {
                Isekai.btn(serverPlayer, "Nh\u1eadn \u2022 " + string3, "weekly" + n2);
                continue;
            }
            Isekai.say(serverPlayer, string3 + " \u2022 " + PAY[n2] + " xu + " + DUST[n2] + " m\u1ea3nh");
        }
        Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "Th\u1eed t\u00e0i", "azweek", "T\u00e0i n\u0103ng", "hero", "C\u1eeda h\u00e0ng", "shop");
    }
}

