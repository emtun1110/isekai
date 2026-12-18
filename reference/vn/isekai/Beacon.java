/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.IntTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Chart;
import vn.isekai.Constellation;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Rift;

final class Beacon {
    static final String KEY = "beacon9";
    static final String[] ships = new String[]{"Ngh\u1ec9", "C\u00e1nh bu\u1ed3m", "V\u1ecf t\u00e0u", "Khoang thu\u1ed1c"};
    static final String[] dir = new String[]{"\u0110\u00f4ng", "Nam", "T\u00e2y", "B\u1eafc"};
    static final String[] light = new String[]{"flame", "snowflake", "happy_villager", "electric_spark", "end_rod", "wax_on"};

    Beacon() {
    }

    static boolean valid(CompoundTag compoundTag) {
        int n;
        if (!compoundTag.m_128441_(KEY)) {
            return true;
        }
        Tag tag = compoundTag.m_128423_(KEY);
        if (!(tag instanceof CompoundTag)) {
            return false;
        }
        CompoundTag compoundTag2 = (CompoundTag)tag;
        for (String string : compoundTag2.m_128431_()) {
            if (!(compoundTag2.m_128423_(string) instanceof IntTag) || compoundTag2.m_128451_(string) < 0) {
                return false;
            }
            switch (string) {
                case "leg": 
                case "sails": {
                    int n2 = 2;
                    break;
                }
                case "ship1": 
                case "ship2": 
                case "ship3": 
                case "pick": 
                case "active": 
                case "paid": 
                case "sailDayN": 
                case "signalsN": {
                    int n2 = 3;
                    break;
                }
                case "signal": 
                case "trial": {
                    int n2 = 1;
                    break;
                }
                case "album": {
                    int n2 = 4095;
                    break;
                }
                case "grid": 
                case "prev": {
                    int n2 = 511;
                    break;
                }
                case "workDayN": 
                case "lampWeekN": {
                    int n2 = 9;
                    break;
                }
                case "aura": {
                    int n2 = 6;
                    break;
                }
                default: {
                    int n2 = n = 1000000000;
                }
            }
            if (Realm.get(compoundTag2, string) <= n) continue;
            return false;
        }
        int n3 = Realm.get(compoundTag2, "used");
        int n4 = Chart.pick(compoundTag2);
        n = Realm.get(compoundTag2, "done");
        if ((n3 & 0xFFFFFFF1) != 0 || Realm.get(compoundTag2, "sails") > Chart.leg(compoundTag2)) {
            return false;
        }
        if (Realm.get(compoundTag2, "trial") == 1 && (Integer.bitCount(n3) != Chart.leg(compoundTag2) || Chart.sealed(compoundTag2, n4))) {
            return false;
        }
        return !(n4 == 0 ? n != 0 : n >= Chart.target(compoundTag2, Chart.current(compoundTag2)));
    }

    static CompoundTag save(ServerPlayer serverPlayer) {
        return Realm.child(Isekai.data((Player)serverPlayer), KEY);
    }

    static boolean joined(ServerPlayer serverPlayer) {
        return Isekai.data((Player)serverPlayer).m_128441_(KEY) && Realm.get(Isekai.data((Player)serverPlayer), "repair8") == 0;
    }

    static String rev(CompoundTag compoundTag) {
        return "_" + Realm.get(compoundTag, "rev");
    }

    static String progress(CompoundTag compoundTag) {
        int n = Chart.current(compoundTag);
        return n < 0 ? "Ch\u1ecdn \u0111\u01b0\u1eddng cho ch\u1eb7ng n\u00e0y" : Chart.jobs[n] + "  " + Realm.get(compoundTag, "done") + "/" + Chart.target(compoundTag, n);
    }

    static void goal(ServerPlayer serverPlayer, int n) {
        Object object;
        if (!Beacon.joined(serverPlayer)) {
            return;
        }
        CompoundTag compoundTag = Beacon.save(serverPlayer);
        if (Chart.current(compoundTag) != n) {
            return;
        }
        int n2 = Realm.get(compoundTag, "champion");
        int n3 = Cycle.day();
        Chart.Result result = Chart.advance(compoundTag, n, n3);
        if (result == null) {
            Isekai.bar(serverPlayer, "\u00a7bH\u1ea3i tr\u00ecnh \u00b7 " + Beacon.progress(compoundTag));
            return;
        }
        if (result.light()) {
            object = Realm.of(serverPlayer);
            CompoundTag compoundTag2 = Realm.child(object.root, KEY);
            int n4 = Cycle.week(n3);
            Chart.resetWeek(compoundTag2, n4);
            if (Realm.get(compoundTag2, "week") == n4) {
                Realm.put(compoundTag2, "power", Math.min(9, Realm.get(compoundTag2, "power") + 1));
                object.m_77762_();
            }
        }
        if (result.dust() > 0) {
            Dawn.give(serverPlayer, result.dust());
        }
        if (result.tickets() > 0) {
            Constellation.grant(serverPlayer, result.tickets());
        }
        Object object2 = object = result.card() < 0 ? "\u0110\u00e3 qua ch\u1eb7ng " + Chart.leg(compoundTag) : "C\u1eadp b\u1ebfn " + Chart.land[result.card() / 2];
        if (result.shells() > 0) {
            object = (String)object + " \u00b7 +" + result.shells() + " \u1ed1c";
        }
        if (result.dust() > 0) {
            object = (String)object + " \u00b7 +" + result.dust() + " m\u1ea3nh";
        }
        if (result.tickets() > 0) {
            object = (String)object + " \u00b7 +" + result.tickets() + " v\u00e9";
        }
        Realm.msg(serverPlayer, "\u00a76" + (String)object);
        if (Realm.get(compoundTag, "champion") > n2) {
            Realm.msg(serverPlayer, "\u00a76Tam l\u1ed9 \u00b7 Ho\u00e0n t\u1ea5t l\u1ea7n " + Realm.get(compoundTag, "champion"));
        }
        if (result.card() >= 0) {
            Realm.msg(serverPlayer, (result.fresh() ? "\u00a7bB\u01b0u thi\u1ebfp m\u1edbi \u00b7 " : "\u00a77") + Chart.cards[result.card()]);
        }
        Realm.msg(serverPlayer, "\u00a7aM\u1edf H\u1ea3i \u0110\u0103ng \u0111\u1ec3 ch\u1ecdn ch\u1eb7ng k\u1ebf ti\u1ebfp.");
    }

    static void hub(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        int n = Chart.island(compoundTag);
        int n2 = Chart.weather(compoundTag);
        Realm.msg(serverPlayer, "\u00a76H\u1ea2I \u0110\u0102NG \u00b7 Chuy\u1ebfn " + (1 + Chart.trip(compoundTag)) + " \u00b7 " + Chart.land[n] + " \u00b7 Ch\u1eb7ng " + (1 + Chart.leg(compoundTag)) + "/3");
        Realm.msg(serverPlayer, "\u00a7b" + Chart.tale[n]);
        Realm.msg(serverPlayer, "Gi\u00f3 " + Chart.wind[n2] + " \u00b7 " + (new String[]{"T\u00edn hi\u1ec7u c\u00e1ch t\u00e2m 4 \u00f4", "T\u00edn hi\u1ec7u c\u00e1ch t\u00e2m 5 \u00f4", "Th\u00eam 1 l\u1ea7n khi b\u00e1n, c\u00e2u ho\u1eb7c leo 2 t\u1ea7ng", "C\u1ea7n gi\u1ea3i 2 b\u1ea3ng n\u1ebfu \u0111i l\u1ed1i \u0110\u00e8n"})[n2]);
        Realm.msg(serverPlayer, "\u00a7a" + Beacon.progress(compoundTag) + (Realm.get(compoundTag, "trial") == 1 ? " \u00b7 Tam l\u1ed9" : ""));
        if (Chart.current(compoundTag) == 7) {
            Realm.msg(serverPlayer, "\u0110i m\u1ed9t m\u00ecnh c\u00f3 th\u1ec3 b\u1eaft \u0111\u1ee7 hai t\u00edn hi\u1ec7u r\u1ed3i th\u1eafng.");
        }
        Realm.msg(serverPlayer, "\u00a7e" + Realm.get(compoundTag, "shell") + " \u1ed1c \u00b7 " + Integer.bitCount(Realm.get(compoundTag, "album") & 0xFFF) + "/12 thi\u1ebfp \u00b7 " + Realm.get(compoundTag, "sails") + " l\u1ea7n \u0111i \u0111\u01b0\u1eddng Ki\u1ebfm trong chuy\u1ebfn n\u00e0y");
        Isekai.btn(serverPlayer, "Ch\u1ecdn \u0111\u01b0\u1eddng", "zqroute", "Tam l\u1ed9", "zqtrial", "B\u1ea3ng \u0111\u00e8n", "zqlamp", "X\u01b0\u1edfng t\u00e0u", "zqship", "Th\u00e1p s\u00e1ng", "zqcoop", "B\u01b0u thi\u1ebfp", "zqbook", "S\u0103n t\u00edn hi\u1ec7u", "zqsignal", "Th\u1ebf gi\u1edbi", "zhome");
    }

    static void nav(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "H\u1ea3i \u0110\u0103ng", "zq", "Th\u1ebf gi\u1edbi", "zhome");
    }

    static void routes(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        Realm.msg(serverPlayer, "\u00a76" + Chart.land[Chart.island(compoundTag)] + " \u00b7 ch\u1eb7ng " + (1 + Chart.leg(compoundTag)) + "/3 \u00b7 " + Chart.wind[Chart.weather(compoundTag)]);
        Realm.msg(serverPlayer, "\u0110i \u0111\u01b0\u1eddng Ki\u1ebfm \u1edf \u00edt nh\u1ea5t 2 ch\u1eb7ng \u0111\u1ec3 m\u1edf thi\u1ebfp th\u1ee9 hai. C\u00e1c l\u1ed1i kh\u00e1c d\u1eabn v\u1ec1 b\u1ebfn.");
        Realm.msg(serverPlayer, "\u0110\u1ed5i l\u1ed1i ch\u1ec9 x\u00f3a ti\u1ebfn \u0111\u1ed9 ch\u1eb7ng hi\u1ec7n t\u1ea1i. Kh\u00f4ng c\u00f3 h\u1ea1n ch\u00f3t.");
        String[] stringArray = new String[]{"B\u1ebfn", "Ki\u1ebfm", "\u0110\u00e8n"};
        for (int i = 1; i <= 3; ++i) {
            int n = Chart.offer(compoundTag, i);
            Realm.msg(serverPlayer, (Chart.sealed(compoundTag, i) ? "\u00a77\u0110\u00e3 qua \u00b7 " : (Chart.pick(compoundTag) == i ? "\u00a7a\u0110ang \u0111i \u00b7 " : "\u00a7b")) + stringArray[i - 1] + " \u00b7 " + Chart.jobs[n] + " \u00d7" + Chart.target(compoundTag, n));
            if (n != 7) continue;
            Realm.msg(serverPlayer, "\u0110i m\u1ed9t m\u00ecnh c\u1ea7n b\u1eaft \u0111\u1ee7 2 t\u00edn hi\u1ec7u. \u0110i theo \u0111\u1ed9i c\u1ea7n \u00edt nh\u1ea5t 2 ng\u01b0\u1eddi ho\u00e0n th\u00e0nh.");
        }
        String string = Beacon.rev(compoundTag);
        Isekai.btn(serverPlayer, "B\u1ebfn", "zqgo1" + string, "Ki\u1ebfm", "zqgo2" + string, "\u0110\u00e8n", "zqgo3" + string);
        Beacon.nav(serverPlayer);
    }

    static void puzzle(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        int n2 = Chart.board(compoundTag);
        String string = Beacon.rev(compoundTag);
        Realm.msg(serverPlayer, "\u00a76CH\u00cdN NG\u1eccN \u0110\u00c8N \u00b7 B\u1ea3ng " + (Realm.get(compoundTag, "solved") + 1) + " \u00b7 " + Realm.get(compoundTag, "moves") + " l\u01b0\u1ee3t");
        Realm.msg(serverPlayer, "B\u1eadt s\u00e1ng c\u1ea3 9 \u00f4. \u0110\u1ea3o theo lu\u1eadt " + Chart.rule[Chart.mode(compoundTag)] + ".");
        Realm.msg(serverPlayer, "\u00a7a+ s\u00e1ng   \u00a77\u2013 t\u1eaft   \u00a7e\u00b7 Ho\u00e0n h\u1ea3o " + Realm.get(compoundTag, "perfect") + " l\u1ea7n");
        for (int i = 0; i < 9; i += 3) {
            String[] stringArray = new String[6];
            StringBuilder stringBuilder = new StringBuilder();
            for (int j = 0; j < 3; ++j) {
                int n3 = i + j;
                String string2 = (n2 & 1 << n3) != 0 ? "+" : "\u2013";
                stringBuilder.append("   ").append(string2.equals("+") ? "\u00a7a" : "\u00a77").append(n3 + 1).append(string2).append("    ");
                stringArray[2 * j] = n3 + 1 + " " + string2;
                stringArray[2 * j + 1] = "zqt" + n3 + string;
            }
            Realm.msg(serverPlayer, stringBuilder.toString());
            Isekai.btn(serverPlayer, stringArray);
        }
        if (n >= 0) {
            Realm.msg(serverPlayer, "\u00a7eTh\u1eed \u00f4 " + (n + 1) + ". C\u00f2n \u00edt nh\u1ea5t " + Integer.bitCount(Chart.solve[Chart.mode(compoundTag)][n2 ^ 0x1FF]) + " l\u01b0\u1ee3t.");
        }
        Realm.msg(serverPlayer, (String)(Chart.current(compoundTag) == 10 ? "\u00a7b" + Beacon.progress(compoundTag) : "Ch\u1ecdn \u0111\u01b0\u1eddng \u0110\u00e8n tr\u01b0\u1edbc n\u1ebfu mu\u1ed1n t\u00ednh v\u00e0o h\u1ea3i tr\u00ecnh."));
        Isekai.btn(serverPlayer, "G\u1ee3i \u00fd", "zqhint", "L\u00f9i 1 b\u01b0\u1edbc", "zqundo" + string, "L\u00e0m l\u1ea1i", "zqreset" + string, "Ch\u1ecdn \u0111\u01b0\u1eddng", "zqroute");
        Beacon.nav(serverPlayer);
    }

    static void ship(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        Realm.msg(serverPlayer, "\u00a76X\u01af\u1edeNG T\u00c0U \u00b7 " + Realm.get(compoundTag, "shell") + " \u1ed1c \u00b7 \u0111\u1ea7u \u0111\u1ee3t ch\u1ec9 b\u1eadt m\u1ed9t b\u1ed9 ph\u1eadn");
        Realm.msg(serverPlayer, "Bu\u1ed3m t\u0103ng t\u1ed1c, V\u1ecf t\u0103ng kh\u00e1ng, Thu\u1ed1c h\u1ed3i ph\u1ee5c. Hi\u1ec7u l\u1ef1c 2/4/6 gi\u00e2y theo b\u1eadc.");
        for (int i = 1; i <= 3; ++i) {
            int n = Math.min(3, Realm.get(compoundTag, "ship" + i));
            String string = ships[i];
            Realm.msg(serverPlayer, (Realm.get(compoundTag, "active") == i ? "\u00a7a\u0110ang b\u1eadt \u00b7 " : "\u00a7b") + string + " \u00b7 " + n + "/3" + (String)(n < 3 ? " \u00b7 b\u1eadc sau " + (n + 1) * 4 + " \u1ed1c" : ""));
            if (n > 0) {
                Isekai.btn(serverPlayer, "B\u1eadt " + string, "zqequip" + i);
            }
            if (n >= 3) continue;
            Isekai.btn(serverPlayer, "N\u00e2ng " + string, "zqup" + i + n);
        }
        Isekai.btn(serverPlayer, "T\u1eaft h\u1ed7 tr\u1ee3", "zqequip0");
        Beacon.nav(serverPlayer);
    }

    static void co(ServerPlayer serverPlayer, CompoundTag compoundTag, boolean bl) {
        int n;
        int n2 = Cycle.week(Cycle.day());
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag2 = Realm.child(realm.root, KEY);
        if (Chart.resetWeek(compoundTag2, n2)) {
            realm.m_77762_();
        }
        if (bl) {
            n = Chart.collect(compoundTag, compoundTag2, n2);
            if (n > 0) {
                Dawn.give(serverPlayer, 3 * n);
                Constellation.grant(serverPlayer, n);
                Realm.msg(serverPlayer, "\u00a7a+" + n + " v\u00e9 v\u00e0 +" + 3 * n + " m\u1ea3nh.");
            } else {
                Realm.msg(serverPlayer, "Ch\u01b0a c\u00f3 m\u1ed1c m\u1edbi \u0111\u1ec3 nh\u1eadn.");
            }
        }
        n = Realm.get(compoundTag, "paidWeek") == n2 ? Realm.get(compoundTag, "paid") : 0;
        Realm.msg(serverPlayer, "\u00a76TH\u00c1P S\u00c1NG \u00b7 to\u00e0n th\u1ebf gi\u1edbi " + Realm.get(compoundTag2, "power") + "/9 \u00b7 b\u1ea1n g\u00f3p " + (Realm.get(compoundTag, "lampWeek") == n2 ? Realm.get(compoundTag, "lampWeekN") : 0));
        Realm.msg(serverPlayer, "M\u1ed7i ch\u1eb7ng xong g\u00f3p 1 \u00e1nh \u0111\u00e8n, t\u1ed1i \u0111a 9 m\u1ed7i ng\u01b0\u1eddi m\u1ed7i tu\u1ea7n. \u0110\u1ed5i tu\u1ea7n v\u00e0o th\u1ee9 Hai, gi\u1edd Vi\u1ec7t Nam.");
        Realm.msg(serverPlayer, "M\u1ed1c 3, 6, 9 \u00b7 m\u1ed7i m\u1ed1c 1 v\u00e9 v\u00e0 3 m\u1ea3nh cho ng\u01b0\u1eddi \u0111\u00e3 g\u00f3p. \u0110\u00e3 nh\u1eadn " + n + "/3 m\u1ed1c.");
        Isekai.btn(serverPlayer, "Nh\u1eadn m\u1ed1c tu\u1ea7n", "zqget");
        Beacon.nav(serverPlayer);
    }

    static void album(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        int n2 = Realm.get(compoundTag, "album") & 0xFFF;
        Realm.msg(serverPlayer, "\u00a76" + Chart.land[n] + " \u00b7 B\u01b0u thi\u1ebfp " + Integer.bitCount(n2) + "/12");
        for (int i = n * 2; i < n * 2 + 2; ++i) {
            Realm.msg(serverPlayer, (n2 & 1 << i) != 0 ? Chart.cards[i] : ((i & 1) == 0 ? "B\u1ebfn \u00b7 Ch\u01b0a m\u1edf" : "Ki\u1ebfm \u00b7 Ch\u01b0a m\u1edf"));
        }
        if ((n2 >> n * 2 & 3) == 3) {
            Isekai.btn(serverPlayer, "D\u00f9ng v\u1ec7t s\u00e1ng", "zqaura" + (n + 1));
        }
        if (n2 == 4095) {
            Realm.msg(serverPlayer, "\u00a76Ch\u01b0\u01a1ng cu\u1ed1i \u00b7 V\u00e0o \u0111\u00eam kh\u00f4ng tr\u0103ng, ng\u01b0\u1eddi \u0111i bi\u1ec3n th\u1ea5y m\u01b0\u1eddi hai \u0111\u1ed1m s\u00e1ng. \u0110\u00f3 l\u00e0 c\u1eeda s\u1ed5 c\u1ee7a nh\u1eefng ng\u01b0\u1eddi t\u1eebng \u0111\u01b0\u1ee3c b\u1ea1n \u0111\u01b0a v\u1ec1.");
        }
        Isekai.btn(serverPlayer, "\u0110\u1ea3o tr\u01b0\u1edbc", "zqread" + (n + 5) % 6, "\u0110\u1ea3o sau", "zqread" + (n + 1) % 6, "T\u1eaft v\u1ec7t", "zqaura0");
        Beacon.nav(serverPlayer);
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        CompoundTag compoundTag = Beacon.save(serverPlayer);
        String string2 = Beacon.rev(compoundTag);
        if (string.matches("zq(go[123]|t[0-8]|undo|reset)_[0-9]+")) {
            if (!string.endsWith(string2)) {
                Realm.msg(serverPlayer, "B\u1ea3ng \u0111\u00e3 thay \u0111\u1ed5i. \u0110\u00e3 gi\u1eef ti\u1ebfn \u0111\u1ed9 hi\u1ec7n t\u1ea1i.");
                Beacon.hub(serverPlayer, compoundTag);
                return;
            }
            String string3 = string.substring(0, string.indexOf(95));
            if (string3.startsWith("zqgo")) {
                int n = string3.charAt(4) - 48;
                if (Chart.sealed(compoundTag, n)) {
                    Realm.msg(serverPlayer, "L\u1ed1i n\u00e0y \u0111\u00e3 \u0111i. C\u00f3 th\u1ec3 d\u1eebng Tam l\u1ed9 trong H\u1ea3i \u0110\u0103ng.");
                    Beacon.routes(serverPlayer, compoundTag);
                    return;
                }
                if (n != Chart.pick(compoundTag) && Realm.get(compoundTag, "done") > 0 && !bl) {
                    Realm.confirm(serverPlayer, string, "\u0110\u1ed5i l\u1ed1i s\u1ebd x\u00f3a s\u1ed1 l\u1ea7n \u0111\u00e3 l\u00e0m \u1edf ch\u1eb7ng n\u00e0y. \u0110\u1ed5i?", false);
                    return;
                }
                if (Chart.select(compoundTag, n)) {
                    Chart.bump(compoundTag);
                }
                if (n == 3) {
                    Beacon.puzzle(serverPlayer, compoundTag, -1);
                } else {
                    Beacon.hub(serverPlayer, compoundTag);
                }
                return;
            }
            if (string3.startsWith("zqt")) {
                if (Chart.move(compoundTag, string3.charAt(3) - 48)) {
                    Realm.msg(serverPlayer, "\u00a7aC\u1ea3 b\u1ebfn \u0111\u00e3 s\u00e1ng! B\u1eaft \u0111\u1ea7u b\u1ea3ng m\u1edbi.");
                    if (Cycle.once(compoundTag, "dailyGrid", Cycle.day())) {
                        Dawn.give(serverPlayer, 2);
                        Realm.msg(serverPlayer, "\u00a76B\u1ea3ng \u0111\u1ea7u ng\u00e0y \u00b7 +2 m\u1ea3nh");
                    }
                    Beacon.goal(serverPlayer, 10);
                }
            } else {
                Chart.rewind(compoundTag, string3.equals("zqreset"));
            }
            Beacon.puzzle(serverPlayer, compoundTag, -1);
            return;
        }
        if (string.equals("zqlamp") || string.equals("zqhint")) {
            Beacon.puzzle(serverPlayer, compoundTag, string.equals("zqhint") ? Chart.hint(compoundTag) : -1);
            return;
        }
        if (string.equals("zqtrial") || string.equals("zqbegin") || string.equals("zqcancel")) {
            if (string.equals("zqbegin") && !Chart.trial(compoundTag, true)) {
                Realm.msg(serverPlayer, "Ch\u1ec9 m\u1edf \u0111\u1ea7u ch\u1eb7ng 1, khi ch\u01b0a c\u00f3 ti\u1ebfn \u0111\u1ed9.");
            }
            if (string.equals("zqcancel") && Realm.get(compoundTag, "trial") == 1) {
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "D\u1eebng Tam l\u1ed9 chuy\u1ebfn n\u00e0y? Gi\u1eef ti\u1ebfn \u0111\u1ed9 th\u01b0\u1eddng.", false);
                    return;
                }
                Chart.trial(compoundTag, false);
            }
            Realm.msg(serverPlayer, "\u00a76TAM L\u1ed8 \u00b7 " + (Realm.get(compoundTag, "trial") == 1 ? "\u0110ang th\u1eed" : "Ch\u01b0a b\u1eadt") + " \u00b7 \u0110\u00e3 ho\u00e0n t\u1ea5t " + Realm.get(compoundTag, "champion") + " l\u1ea7n");
            Realm.msg(serverPlayer, "\u0110i \u0111\u1ee7 B\u1ebfn, Ki\u1ebfm v\u00e0 \u0110\u00e8n trong m\u1ed9t chuy\u1ebfn, th\u1ee9 t\u1ef1 t\u00f9y ch\u1ecdn. M\u1ed7i l\u1ed1i \u0111\u00e3 xong s\u1ebd kh\u00f3a t\u1edbi h\u1ebft chuy\u1ebfn.");
            Realm.msg(serverPlayer, "L\u1ea7n \u0111\u1ea7u th\u00e0nh c\u00f4ng m\u1ed7i tu\u1ea7n th\u00eam 2 v\u00e9 v\u00e0 6 m\u1ea3nh. D\u1eebng gi\u1eefa \u0111\u01b0\u1eddng v\u1eabn gi\u1eef h\u00e0nh tr\u00ecnh th\u01b0\u1eddng.");
            if (Realm.get(compoundTag, "trial") == 1) {
                Isekai.btn(serverPlayer, "D\u1eebng th\u1eed", "zqcancel");
            } else {
                Isekai.btn(serverPlayer, "B\u1eaft \u0111\u1ea7u", "zqbegin");
            }
            Isekai.btn(serverPlayer, "Ch\u1ecdn \u0111\u01b0\u1eddng", "zqroute");
            Beacon.nav(serverPlayer);
            return;
        }
        if (string.equals("zqroute")) {
            Beacon.routes(serverPlayer, compoundTag);
            return;
        }
        if (string.matches("zqup[1-3][0-2]")) {
            int n = string.charAt(4) - 48;
            int n2 = string.charAt(5) - 48;
            if (Realm.get(compoundTag, "ship" + n) != n2 || Realm.get(compoundTag, "shell") < 4 * (n2 + 1)) {
                Realm.msg(serverPlayer, "B\u1eadc \u0111\u00e3 \u0111\u1ed5i ho\u1eb7c ch\u01b0a \u0111\u1ee7 \u1ed1c.");
            } else {
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "N\u00e2ng " + ships[n] + " v\u1edbi " + (n2 + 1) * 4 + " \u1ed1c v\u00e0 b\u1eadt ngay?", false);
                    return;
                }
                if (Chart.level(compoundTag, n, n2)) {
                    Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 n\u00e2ng " + ships[n]);
                }
            }
            Beacon.ship(serverPlayer, compoundTag);
            return;
        }
        if (string.matches("zqequip[0-3]")) {
            int n = string.charAt(7) - 48;
            if (n == 0 || Realm.get(compoundTag, "ship" + n) > 0) {
                Realm.put(compoundTag, "active", n);
            }
            Beacon.ship(serverPlayer, compoundTag);
            return;
        }
        if (string.equals("zqship")) {
            Beacon.ship(serverPlayer, compoundTag);
            return;
        }
        if (string.equals("zqcoop") || string.equals("zqget")) {
            Beacon.co(serverPlayer, compoundTag, string.equals("zqget"));
            return;
        }
        if (string.matches("zqread[0-5]")) {
            Beacon.album(serverPlayer, compoundTag, string.charAt(6) - 48);
            return;
        }
        if (string.matches("zqaura[0-6]")) {
            int n = string.charAt(6) - 48;
            if (n == 0 || (Realm.get(compoundTag, "album") >> 2 * n - 2 & 3) == 3) {
                Realm.put(compoundTag, "aura", n);
            }
            Beacon.album(serverPlayer, compoundTag, Math.max(0, n - 1));
            return;
        }
        if (string.equals("zqbook")) {
            Beacon.album(serverPlayer, compoundTag, Math.min(11, Math.max(0, Realm.get(compoundTag, "last") - 1)) / 2);
            return;
        }
        if (string.equals("zqsignal") || string.matches("zqon[01]")) {
            if (string.length() == 5) {
                Realm.put(compoundTag, "signal", string.charAt(4) - 48);
            }
            Realm.msg(serverPlayer, "\u00a76S\u0102N T\u00cdN HI\u1ec6U \u00b7 " + (Realm.get(compoundTag, "signal") == 1 ? "\u0110\u00e3 b\u1eadt" : "\u0110\u00e3 t\u1eaft"));
            Realm.msg(serverPlayer, "Ch\u1ea1m l\u1ea7n l\u01b0\u1ee3t hai lu\u1ed3ng h\u1ea1t ch\u1ec9 h\u01b0\u1edbng r\u1ed3i th\u1eafng t\u1ea7ng m\u1edbi. C\u00f3 th\u1ec3 l\u1ea5y c\u1ea3 hai trong m\u1ed9t \u0111\u1ee3t. Th\u1eed th\u00e1ch t\u1ef1 b\u1eadt \u1edf ch\u1eb7ng T\u00edn hi\u1ec7u ho\u1eb7c T\u1ed5 \u0111\u1ed9i.");
            Realm.msg(serverPlayer, "Ba t\u1ea7ng th\u00e0nh c\u00f4ng \u0111\u1ea7u ng\u00e0y m\u1ed7i t\u1ea7ng th\u00eam 2 m\u1ea3nh. Kh\u00f4ng ph\u1ea1t khi b\u1ecf qua.");
            Isekai.btn(serverPlayer, "B\u1eadt", "zqon1", "T\u1eaft", "zqon0");
            Beacon.nav(serverPlayer);
            return;
        }
        Beacon.hub(serverPlayer, compoundTag);
    }

    static void wave(ServerPlayer serverPlayer) {
        int n;
        if (!Beacon.joined(serverPlayer)) {
            return;
        }
        CompoundTag compoundTag = Beacon.save(serverPlayer);
        int n2 = Realm.get(compoundTag, "active");
        if (n2 > 0 && n2 <= 3 && Chart.crew(compoundTag, n2) > 0) {
            Isekai.fx(serverPlayer, n2 == 1 ? "speed" : (n2 == 2 ? "resistance" : "regeneration"), Chart.crew(compoundTag, n2) * 2, 0);
        }
        if ((n = Realm.get(compoundTag, "aura")) >= 1 && n <= 6) {
            Isekai.cmd(serverPlayer, "particle minecraft:" + light[n - 1] + " ~ ~1 ~ 0.6 0.6 0.6 0.02 16 normal");
        }
    }

    static void pulse(ServerLevel serverLevel, Isekai.Room room, Rift.Run run, List<ServerPlayer> list) {
        if (run.round == 1) {
            for (ServerPlayer serverPlayer : list) {
                Beacon.wave(serverPlayer);
            }
        }
        if (room.training) {
            return;
        }
        for (ServerPlayer serverPlayer : list) {
            int n;
            int n2;
            int n3;
            if (!Beacon.joined(serverPlayer)) continue;
            CompoundTag compoundTag = Beacon.save(serverPlayer);
            int n4 = Chart.current(compoundTag);
            if (Realm.get(compoundTag, "signal") != 1 && n4 != 9 && n4 != 7 || (n3 = run.bells.getOrDefault(Isekai.id((Entity)serverPlayer), 0).intValue()) >= 2) continue;
            int n5 = Chart.weather(compoundTag);
            int n6 = n5 == 0 ? 4 : 5;
            int n7 = (room.plan.n % 4 + n5 + (n3 == 0 ? 0 : (n5 == 3 ? 2 : 1))) % 4;
            int n8 = n7 == 0 ? n6 : (n2 = n7 == 2 ? -n6 : 0);
            int n9 = n7 == 1 ? n6 : (n = n7 == 3 ? -n6 : 0);
            if (run.round == 1 || run.round % 15 == 0 || run.notice.getOrDefault(Isekai.id((Entity)serverPlayer), -1) != n3) {
                Realm.msg(serverPlayer, "\u00a73T\u00edn hi\u1ec7u " + (n3 + 1) + "/2 \u00b7 " + dir[n7] + " " + n6 + " \u00f4 t\u1eeb t\u00e2m \u00b7 " + (n3 == 0 ? "l\u1eeda" : "tuy\u1ebft"));
            }
            run.notice.put(Isekai.id((Entity)serverPlayer), n3);
            Isekai.cmd(serverPlayer, "particle minecraft:" + (n3 == 0 ? "flame" : "snowflake") + " " + ((double)(room.x + n2) + 0.5) + " 81 " + (0.5 + (double)n) + " 0.2 0.65 0.2 0.01 22 normal @s");
            if (!(serverPlayer.m_20275_((double)(room.x + n2) + 0.5, 80.0, 0.5 + (double)n) <= 6.25)) continue;
            run.bells.put(Isekai.id((Entity)serverPlayer), n3 + 1);
            Realm.msg(serverPlayer, n3 == 0 ? "\u00a7b\u0110\u00e3 b\u1eaft l\u1eeda \u00b7 t\u00ecm tuy\u1ebft" : "\u00a7a\u0110\u1ee7 t\u00edn hi\u1ec7u \u00b7 th\u1eafng t\u1ea7ng n\u00e0y \u0111\u1ec3 ghi nh\u1eadn");
        }
    }

    static void clear(ServerPlayer serverPlayer, Isekai.Room room) {
        int n;
        boolean bl;
        if (!Beacon.joined(serverPlayer) || room.training) {
            return;
        }
        Rift.Run run = Rift.runs.get(room);
        CompoundTag compoundTag = Beacon.save(serverPlayer);
        boolean bl2 = bl = run != null && run.bells.getOrDefault(Isekai.id((Entity)serverPlayer), 0) == 2;
        if (bl && Chart.limit(compoundTag, "signals", Cycle.day(), 3) > 0) {
            Dawn.give(serverPlayer, 2);
            Realm.msg(serverPlayer, "\u00a7bT\u00edn hi\u1ec7u \u00b7 +2 m\u1ea3nh");
        }
        if ((n = Chart.current(compoundTag)) == 6 || n == 7 && (room.finishers >= 2 || bl && run.soloStart) || n == 8 && room.seconds - 30 <= 90 || n == 9 && bl) {
            Beacon.goal(serverPlayer, n);
        }
    }
}

