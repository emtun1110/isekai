/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.Map;
import java.util.StringJoiner;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Artisan;
import vn.isekai.Beacon;
import vn.isekai.Constellation;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Exchange;
import vn.isekai.Guardian;
import vn.isekai.Inlay;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Realm;
import vn.isekai.Rift;
import vn.isekai.Saga;
import vn.isekai.Stage;

final class Eternal {
    static final Map<ServerPlayer, ItemStack> other = new WeakHashMap<ServerPlayer, ItemStack>();

    Eternal() {
    }

    static CompoundTag data(ServerPlayer serverPlayer) {
        return Realm.child(Isekai.data((Player)serverPlayer), "eternal8");
    }

    static int n(ServerPlayer serverPlayer, String string) {
        return Realm.get(Eternal.data(serverPlayer), string);
    }

    static void inc(CompoundTag compoundTag, String string) {
        Realm.put(compoundTag, string, Math.min(1000000000, Realm.get(compoundTag, string)) + 1);
    }

    static void front(ServerPlayer serverPlayer, String[] stringArray) {
        Isekai.btn(serverPlayer, "H\u1ea3i \u0110\u0103ng", "zq", "\u2726 V\u0129nh H\u1eb1ng", "zx", "B\u00ed c\u1ea3nh", "zxrift", "Nh\u1eadt tr\u00ecnh", "zxday");
        Isekai.btn(serverPlayer, stringArray);
    }

    static void nav8(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "V\u0129nh H\u1eb1ng", "zx", "Th\u1ebf gi\u1edbi", "zhome");
    }

    static int pet(ServerPlayer serverPlayer) {
        return Cycle.clamp(Artisan.pet(serverPlayer), 0, 13);
    }

    static int role(ServerPlayer serverPlayer) {
        return Artisan.role(serverPlayer);
    }

    static String skill(int n) {
        return switch (n) {
            case 1 -> "Li\u00ean tr\u1ea3m";
            case 2 -> "Ph\u00e1p tr\u1eadn";
            case 3 -> "B\u00f3ng m\u1edd";
            case 4 -> "\u01afng nh\u00e3n";
            case 5 -> "C\u1ed9ng h\u01b0\u1edfng";
            case 6 -> "H\u1ed3i quang";
            case 7 -> "Kim c\u01b0\u01a1ng";
            default -> "Song \u1ea5n";
        };
    }

    static void medal(ServerPlayer serverPlayer, int n) {
        if (Cycle.flag(Eternal.data(serverPlayer), "medals", n)) {
            Dawn.give(serverPlayer, 4);
            Realm.msg(serverPlayer, "\u00a76Th\u00e0nh t\u1ef1u \u00b7 " + Cycle.medal[n] + "   +4 m\u1ea3nh");
        }
    }

    static boolean held(ServerPlayer serverPlayer) {
        return Realm.get(Isekai.data((Player)serverPlayer), "repair8") != 0;
    }

    static void audit(ServerPlayer serverPlayer) {
        if (Eternal.held(serverPlayer)) {
            return;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = journey.best().min(BigInteger.valueOf(100000L)).intValue();
        if (n >= 5) {
            Eternal.medal(serverPlayer, 0);
        }
        if (n >= 500) {
            Eternal.medal(serverPlayer, 1);
        }
        if (n >= 1000) {
            Eternal.medal(serverPlayer, 2);
        }
        if (n >= 100) {
            Eternal.medal(serverPlayer, 3);
        }
        if (Eternal.n(serverPlayer, "wins") >= 25) {
            Eternal.medal(serverPlayer, 4);
        }
        if (Eternal.n(serverPlayer, "secrets") >= 3) {
            Eternal.medal(serverPlayer, 5);
        }
        if ((Eternal.n(serverPlayer, "zones") & 0x1F) == 31) {
            Eternal.medal(serverPlayer, 6);
        }
        if (Eternal.n(serverPlayer, "teams") >= 5) {
            Eternal.medal(serverPlayer, 7);
        }
        if (Eternal.n(serverPlayer, "village") >= 6) {
            Eternal.medal(serverPlayer, 8);
        }
        if (Eternal.n(serverPlayer, "cross") > 0) {
            Eternal.medal(serverPlayer, 9);
        }
        if (Eternal.n(serverPlayer, "forge") >= 5) {
            Eternal.medal(serverPlayer, 10);
        }
        if (Eternal.n(serverPlayer, "hunts") >= 3) {
            Eternal.medal(serverPlayer, 11);
        }
    }

    static void activity(ServerPlayer serverPlayer, int n) {
        int n2 = Cycle.event(n);
        if (n2 >= 0) {
            Eternal.track(serverPlayer, n2);
        }
    }

    static void track(ServerPlayer serverPlayer, int n) {
        if (Eternal.held(serverPlayer)) {
            return;
        }
        Saga.work(serverPlayer, n);
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        int n2 = Cycle.day();
        int n3 = Cycle.progress(compoundTag, n, n2);
        if ((n3 & 1) != 0) {
            Dawn.give(serverPlayer, 3);
            Isekai.bar(serverPlayer, "\u00a7eNh\u1eadt tr\u00ecnh +3 m\u1ea3nh");
        }
        if ((n3 & 2) != 0) {
            Constellation.grant(serverPlayer, 2);
            Realm.msg(serverPlayer, "\u00a76H\u1ed9i th\u00e1ng +2 v\u00e9");
        }
        if ((n3 & 4) != 0) {
            Constellation.grant(serverPlayer, 1);
            Realm.msg(serverPlayer, "\u00a7bVi\u1ec7c tu\u1ea7n +1 v\u00e9");
        }
        if (n > 0 && n < 5) {
            int n4 = Math.floorMod(Cycle.month(n2), 4);
            if (n == (new int[]{4, 2, 1, 3})[n4] && Cycle.once(compoundTag, "fest", n2)) {
                Dawn.give(serverPlayer, 2);
                Isekai.bar(serverPlayer, "\u00a7d" + Cycle.festival[n4] + " +2 m\u1ea3nh");
            }
            if (n == 1 || n == 4) {
                Eternal.inc(compoundTag, "supplies");
            }
            if (Realm.get(compoundTag, "village") >= 2 && Cycle.once(compoundTag, "garden", n2)) {
                Dawn.give(serverPlayer, Math.min(3, Realm.get(compoundTag, "village") / 2));
            }
        }
    }

    static void hunt(ServerPlayer serverPlayer, int n) {
        if (Eternal.held(serverPlayer)) {
            return;
        }
        Eternal.track(serverPlayer, 5);
        if (n < 4) {
            return;
        }
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        Eternal.inc(compoundTag, "hunts");
        if (Cycle.once(compoundTag, "huntWeek", Cycle.week(Cycle.day()))) {
            Constellation.grant(serverPlayer, 1);
            Dawn.give(serverPlayer, 6);
            Realm.msg(serverPlayer, "\u00a76V\u1ec7 th\u1ea7n tu\u1ea7n \u00b7 +1 v\u00e9, +6 m\u1ea3nh");
        }
        Eternal.audit(serverPlayer);
    }

    static void clear(ServerPlayer serverPlayer, Isekai.Room room) {
        if (Eternal.held(serverPlayer)) {
            return;
        }
        if (room.training || !Rift.firstAward(room, serverPlayer)) {
            return;
        }
        Saga.win(serverPlayer, room);
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        Stage stage = room.plan;
        if (stage.late) {
            Cycle.flag(compoundTag, "zones", Cycle.region(stage.depth));
            if (Cycle.rank(stage.depth) > 0 && Cycle.flag(compoundTag, "peaks", Cycle.rank(stage.depth) - 1)) {
                Constellation.grant(serverPlayer, 3);
                Realm.msg(serverPlayer, "\u00a76\u0110\u1ec9nh " + String.valueOf(stage.depth) + " \u00b7 +3 v\u00e9");
            }
        }
        if (!stage.boss) {
            return;
        }
        Eternal.inc(compoundTag, "wins");
        if (room.finishers >= 2) {
            Eternal.inc(compoundTag, "teams");
        }
        Rift.finish(serverPlayer, room);
        int n = Math.min(3, Realm.get(Realm.of(serverPlayer).clan(serverPlayer), "study8"));
        int n2 = n + Math.min(10, Realm.get(compoundTag, "path2")) / 3;
        if (Realm.get(compoundTag, "story") == 2 && room.finishers >= 2) {
            ++n2;
        }
        if (Realm.get(compoundTag, "story") == 1 && room.finishers == 1) {
            ++n2;
        }
        if (n > 0) {
            Eternal.inc(compoundTag, "service");
        }
        if (n2 > 0) {
            Dawn.give(serverPlayer, n2);
        }
        if (Cycle.once(compoundTag, "season" + Cycle.theme(Cycle.day()), Math.floorDiv(Cycle.week(Cycle.day()), 4))) {
            Dawn.give(serverPlayer, 5);
            Realm.msg(serverPlayer, "\u00a7bM\u00f9a " + Cycle.season[Cycle.theme(Cycle.day())] + " \u00b7 +5 m\u1ea3nh");
        }
        Eternal.audit(serverPlayer);
    }

    static int affix(ItemStack itemStack, int n) {
        if (itemStack.m_41619_() || Dawn.tier(itemStack) <= 0) {
            return 0;
        }
        return Dawn.read(itemStack, "Vein") == n ? Inlay.value(itemStack.m_41783_()) : 0;
    }

    static double bonus(ServerPlayer serverPlayer, boolean bl) {
        int n;
        double d = Artisan.bonus(serverPlayer, bl);
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        int n2 = Eternal.role(serverPlayer);
        int n3 = Realm.get(compoundTag, "class" + n2);
        int n4 = Eternal.pet(serverPlayer);
        int n5 = Cycle.clamp(Realm.get(compoundTag, bl ? "path0" : "path1"), 0, 10) * 3;
        if (n2 > 0 && n3 > 0) {
            n = Cycle.clamp(Artisan.ATK[n2] + (n3 == 1 ? 1 : -1), 1, 5);
            n5 += 4 * (bl ? n : 6 - n);
        }
        if (Realm.get(compoundTag, "link" + n4) == (bl ? 1 : 2)) {
            n5 += 10;
        }
        if (Realm.get(compoundTag, "charm" + n4) > 0) {
            n5 += 5;
        }
        if (Realm.get(compoundTag, "cross") == n4 + 1) {
            n5 += 5;
        }
        if (Realm.get(compoundTag, "relic") == (bl ? 1 : 2)) {
            n5 += 10;
        }
        n = bl ? 1 : 2;
        int n6 = Eternal.affix(serverPlayer.m_21205_(), n);
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35975_) {
            n6 += Eternal.affix(itemStack, n);
        }
        return d + (double)Math.min(bl ? 90 : 65, n5 += Math.min(25, n6)) / 1000.0;
    }

    static void mainPage(ServerPlayer serverPlayer) {
        Eternal.audit(serverPlayer);
        Journey journey = Isekai.book((Player)serverPlayer);
        Realm.msg(serverPlayer, "\u00a7bV\u0128NH H\u1eb0NG   \u00a7f" + String.valueOf(journey.coin()) + " xu \u00b7 " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh");
        Realm.msg(serverPlayer, "\u00a77M\u00f9a " + Cycle.season[Cycle.theme(Cycle.day())] + " \u00b7 " + Cycle.festival[Cycle.month(Cycle.day()) % 4] + " \u00b7 " + Integer.bitCount(Eternal.n(serverPlayer, "medals") & 0xFFF) + "/12 huy hi\u1ec7u");
        Isekai.btn(serverPlayer, "H\u1ea3i \u0110\u0103ng", "zq", "Di s\u1ea3n", "zxlegacy", "Ngh\u1ec1 n\u00e2ng cao", "zxjob", "Tinh v\u0103n", "zxgear", "Kh\u1ebf \u01b0\u1edbc th\u00fa", "zxpet", "B\u00ed c\u1ea3nh", "zxrift", "Nh\u1eadt tr\u00ecnh", "zxday", "H\u1ed9i & L\u00e0ng", "zxtown", "H\u1eadu truy\u1ec7n", "zxstory", "Th\u00e0nh t\u1ef1u", "zxmarks", "Th\u1ebf gi\u1edbi", "zhome");
    }

    static boolean charge(ServerPlayer serverPlayer, int n, int n2) {
        if (Isekai.val((Player)serverPlayer, "dsDust") < n2 || !Realm.spend(serverPlayer, n)) {
            Realm.msg(serverPlayer, "\u00a7eThi\u1ebfu xu ho\u1eb7c m\u1ea3nh.");
            return false;
        }
        Dawn.give(serverPlayer, -n2);
        return true;
    }

    static boolean ask(ServerPlayer serverPlayer, String string, String string2, boolean bl, boolean bl2) {
        if (!bl) {
            Realm.confirm(serverPlayer, string, string2, bl2);
        }
        return !bl;
    }

    static void checklist(ServerPlayer serverPlayer, String string, int n, int n2, String string2, boolean bl) {
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (int i = 0; i < Cycle.task.length; ++i) {
            if ((n & 1 << i) != 0) continue;
            stringJoiner.add(Cycle.task[i]);
        }
        Realm.msg(serverPlayer, string + " \u00b7 " + Math.min(n2, Integer.bitCount(n & 0x3F)) + "/" + n2 + " lo\u1ea1i \u00b7 " + string2 + (String)(bl ? " \u00b7 \u0110\u00e3 nh\u1eadn" : " \u00b7 C\u00f2n c\u00f3 th\u1ec3 l\u00e0m: " + String.valueOf(stringJoiner)));
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        if (!Guardian.allowed(serverPlayer)) {
            return;
        }
        if (string.startsWith("zq")) {
            Beacon.menu(serverPlayer, string, bl);
            return;
        }
        if (!string.startsWith("zx")) {
            Artisan.menu(serverPlayer, string, bl);
            return;
        }
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = Cycle.day();
        if (string.equals("zx")) {
            Eternal.mainPage(serverPlayer);
            return;
        }
        if (string.equals("zxlegacy") || string.matches("zxpoint[012]") || string.equals("zxreset")) {
            int n2;
            if (string.equals("zxreset")) {
                if ((Realm.get(compoundTag, "path0") | Realm.get(compoundTag, "path1") | Realm.get(compoundTag, "path2")) == 0) {
                    Realm.msg(serverPlayer, "B\u1ea1n ch\u01b0a ph\u00e2n \u0111i\u1ec3m di s\u1ea3n.");
                    Eternal.menu(serverPlayer, "zxlegacy", false);
                    return;
                }
                if (Eternal.ask(serverPlayer, string, "Ho\u00e0n to\u00e0n b\u1ed9 \u0111i\u1ec3m \u00b7 500 xu", bl, false)) {
                    return;
                }
                if (Eternal.charge(serverPlayer, 500, 0)) {
                    for (n2 = 0; n2 < 3; ++n2) {
                        Realm.put(compoundTag, "path" + n2, 0);
                    }
                }
            } else if (string.startsWith("zxpoint") && !Cycle.allocate(compoundTag, string.charAt(7) - 48, Cycle.points(journey))) {
                Realm.msg(serverPlayer, "\u0110\u00e3 h\u1ebft \u0111i\u1ec3m ho\u1eb7c nh\u00e1nh \u0111\u00e3 \u0111\u1ea7y.");
            }
            n2 = Realm.get(compoundTag, "path0");
            int n3 = Realm.get(compoundTag, "path1");
            int n4 = Realm.get(compoundTag, "path2");
            Realm.msg(serverPlayer, "\u00a7bDi s\u1ea3n \u00b7 c\u00f2n " + (Cycle.points(journey) - n2 - n3 - n4) + " \u0111i\u1ec3m. M\u1ed7i 100 t\u1ea7ng k\u1ef7 l\u1ee5c +1 \u0111i\u1ec3m, t\u1ed1i \u0111a 30.");
            Realm.msg(serverPlayer, "\u00a77K\u1ef7 l\u1ee5c " + String.valueOf(journey.best()) + " \u00b7 S\u00e1t th\u01b0\u01a1ng +" + String.valueOf((double)(Cycle.force(journey) * 25) / 10.0).replace('.', ',') + "% \u00b7 M\u1ed7i 300 t\u1ea7ng +2,5%, t\u1ed1i \u0111a 25%.");
            int n5 = Math.max(Cycle.points(journey) + 1, Cycle.earned(journey) + 1);
            if (n5 <= 30) {
                Realm.msg(serverPlayer, "\u00a77\u0110i\u1ec3m Di s\u1ea3n ti\u1ebfp theo \u1edf t\u1ea7ng " + n5 * 100 + ".");
            }
            Realm.msg(serverPlayer, "C\u00f4ng, th\u1ee7 +0,3% m\u1ed7i b\u1eadc. M\u1ed7i 3 b\u1eadc T\u00e0i l\u1ed9c +1 m\u1ea3nh/boss m\u1edbi.");
            Isekai.btn(serverPlayer, "C\u00f4ng " + n2 + "/10", "zxpoint0", "Th\u1ee7 " + n3 + "/10", "zxpoint1", "T\u00e0i l\u1ed9c " + n4 + "/10", "zxpoint2", "Ho\u00e0n \u0111i\u1ec3m", "zxreset");
        } else if (string.equals("zxjob") || string.matches("zxclass[12]")) {
            int n6 = Eternal.role(serverPlayer);
            String string2 = "class" + n6;
            if (n6 < 1 || journey.best().compareTo(BigInteger.valueOf(100L)) < 0) {
                Realm.msg(serverPlayer, "Ch\u1ecdn ngh\u1ec1 v\u00e0 \u0111\u1ea1t k\u1ef7 l\u1ee5c 100 tr\u01b0\u1edbc.");
            } else {
                if (!string.equals("zxjob")) {
                    int n7;
                    int n8 = n7 = string.endsWith("1") ? 1 : 2;
                    if (n7 != Realm.get(compoundTag, string2)) {
                        if (!bl) {
                            Realm.put(compoundTag, "pendingJob", n6);
                        }
                        if (bl && Realm.get(compoundTag, "pendingJob") != n6) {
                            Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i ngh\u1ec1, h\u1ee7y y\u00eau c\u1ea7u.");
                            return;
                        }
                        if (Eternal.ask(serverPlayer, string, Cycle.roles[n6] + " \u00b7 " + (n7 == 1 ? "Ti\u00ean phong" : "H\u1ed9 v\u1ec7") + " \u00b7 900 xu, 6 m\u1ea3nh", bl, false)) {
                            return;
                        }
                        if (Eternal.charge(serverPlayer, 900, 6)) {
                            Realm.put(compoundTag, string2, n7);
                        }
                    }
                }
                Realm.msg(serverPlayer, "\u00a76" + Cycle.roles[n6] + " \u00b7 " + Eternal.skill(n6) + " \u00b7 " + (new String[]{"Ch\u01b0a m\u1edf", "Ti\u00ean phong", "H\u1ed9 v\u1ec7"})[Math.min(2, Realm.get(compoundTag, string2))]);
                Realm.msg(serverPlayer, "Th\u1ee5 \u0111\u1ed9ng khi giao chi\u1ebfn. C\u1ea3 hai h\u01b0\u1edbng c\u00f9ng chia 2,4% gi\u1eefa c\u00f4ng v\u00e0 th\u1ee7.");
                Isekai.btn(serverPlayer, "Ti\u00ean phong", "zxclass1", "H\u1ed9 v\u1ec7", "zxclass2");
            }
        } else if (string.equals("zxgear") || string.equals("zxroll") || string.equals("zxmove")) {
            if (!Eternal.gear(serverPlayer, string, bl)) {
                return;
            }
        } else if (string.equals("zxpet") || string.matches("zx(link[12]|charm|breed)")) {
            if (!Eternal.pets(serverPlayer, string, bl)) {
                return;
            }
        } else if (string.equals("zxrift") || string.matches("zxroad[012]")) {
            if (!string.equals("zxrift")) {
                Realm.put(compoundTag, "road", string.charAt(6) - 48);
            }
            Rift.page(serverPlayer);
        } else if (string.equals("zxday")) {
            int n9 = Math.floorMod(n, 6);
            int n10 = Cycle.month(n);
            Realm.msg(serverPlayer, "\u00a7eH\u00f4m nay \u00b7 " + Cycle.task[n9] + " " + (Realm.get(compoundTag, "day") == n ? Realm.get(compoundTag, "count") : 0) + "/" + Cycle.needs[n9] + " \u00b7 3 m\u1ea3nh" + (Realm.get(compoundTag, "rewardDay") == n ? " \u00b7 \u0110\u00e3 nh\u1eadn" : ""));
            Eternal.checklist(serverPlayer, "Tu\u1ea7n", Realm.get(compoundTag, "divWeek") == Cycle.week(n) ? Realm.get(compoundTag, "div") : 0, 3, "1 v\u00e9", Realm.get(compoundTag, "rewardWeek") == Cycle.week(n));
            Eternal.checklist(serverPlayer, "Th\u00e1ng", Realm.get(compoundTag, "month") == n10 ? Realm.get(compoundTag, "marks") : 0, 4, "2 v\u00e9", Realm.get(compoundTag, "rewardMonth") == n10);
            Realm.msg(serverPlayer, "Th\u1ee7 l\u0129nh tu\u1ea7n \u00b7 " + (Realm.get(compoundTag, "huntWeek") == Cycle.week(n) ? "\u0110\u00e3 nh\u1eadn" : "H\u1ea1 Vua \u0111\u1ed3ng hoang ho\u1eb7c Song Nguy\u1ec7t"));
            Isekai.btn(serverPlayer, "D\u00e3 ngo\u1ea1i", "ze", "Th\u00e1p m\u00f9a", "zr");
        } else if (string.equals("zxtown") || string.matches("zx(study|build|supply)")) {
            if (!Eternal.town(serverPlayer, string, bl)) {
                return;
            }
        } else if (string.equals("zxstory") || string.matches("zxend[12]")) {
            int n11 = Integer.bitCount(Realm.get(compoundTag, "medals") & 0xFFF);
            Realm.msg(serverPlayer, "\u00a76I \u00b7 T\u00e0n tro   Sau tr\u1eadn chi\u1ebfn, m\u1ea3nh tr\u0103ng cu\u1ed1i r\u01a1i gi\u1eefa v\u01b0\u1eddn \u0111\u00e0o.");
            if (n11 >= 3) {
                Realm.msg(serverPlayer, "\u00a7bII \u00b7 V\u1ebft n\u1ee9t   Yui t\u00ecm th\u1ea5y hai b\u00f3ng ng\u01b0\u1eddi b\u01b0\u1edbc ra t\u1eeb c\u00f9ng m\u1ed9t c\u00e1nh c\u1eeda.");
            }
            if (n11 >= 6) {
                Realm.msg(serverPlayer, "\u00a7dIII \u00b7 Tr\u1edf v\u1ec1   M\u1ed9t ng\u01b0\u1eddi mu\u1ed1n \u0111i xa. M\u1ed9t ng\u01b0\u1eddi mu\u1ed1n m\u1edf c\u1eeda cho c\u1ea3 l\u00e0ng.");
            }
            if (n11 >= 6 && journey.best().compareTo(Stage.END) >= 0) {
                int n12 = Realm.get(compoundTag, "story");
                if (!string.equals("zxstory") && n12 == 0) {
                    if (Eternal.ask(serverPlayer, string, "Ch\u1ecdn k\u1ebft c\u1ee5c v\u0129nh vi\u1ec5n cho nh\u00e2n v\u1eadt n\u00e0y?", bl, false)) {
                        return;
                    }
                    n12 = string.endsWith("1") ? 1 : 2;
                    Realm.put(compoundTag, "story", n12);
                    Constellation.grant(serverPlayer, 2);
                }
                if (n12 == 0) {
                    Isekai.btn(serverPlayer, "\u0110\u1ed9c h\u00e0nh", "zxend1", "Chung \u0111\u01b0\u1eddng", "zxend2");
                } else {
                    Realm.msg(serverPlayer, n12 == 1 ? "B\u1ea1n \u0111em tr\u0103ng \u0111i t\u00ecm ch\u00e2n tr\u1eddi. +1 m\u1ea3nh/boss m\u1edbi m\u1ed9t m\u00ecnh." : "B\u1ea1n th\u1eafp c\u1ed5ng l\u00e0ng cho m\u1ecdi ng\u01b0\u1eddi. +1 m\u1ea3nh/boss m\u1edbi c\u00f9ng \u0111\u1ed9i.");
                }
            } else {
                Realm.msg(serverPlayer, "K\u1ebft c\u1ee5c c\u1ea7n 6 huy hi\u1ec7u v\u00e0 k\u1ef7 l\u1ee5c t\u1ea7ng 500.");
            }
        } else if (string.equals("zxmarks") || string.matches("zxrelic[012]")) {
            Eternal.audit(serverPlayer);
            int n13 = Integer.bitCount(Realm.get(compoundTag, "medals") & 0xFFF);
            Realm.msg(serverPlayer, "\u00a77B\u00e1ch t\u1ea7ng \u00b7 \u0111\u1ea1t k\u1ef7 l\u1ee5c t\u1ea7ng 100 \u00b7 +4 m\u1ea3nh m\u1ed9t l\u1ea7n.");
            for (int i = 0; i < 12; i += 2) {
                Realm.msg(serverPlayer, ((Realm.get(compoundTag, "medals") & 1 << i) != 0 ? "\u00a7a\u2713 " : "\u00a77\u00b7 ") + Cycle.medal[i] + ((Realm.get(compoundTag, "medals") & 2 << i) != 0 ? "   \u00a7a\u2713 " : "   \u00a77\u00b7 ") + Cycle.medal[i + 1]);
            }
            if (n13 >= 8) {
                if (string.startsWith("zxrelic")) {
                    Realm.put(compoundTag, "relic", string.charAt(7) - 48);
                }
                Realm.msg(serverPlayer, "Di v\u1eadt \u00b7 +1% v\u00e0 v\u1ec7t h\u1ea1t trong th\u00e1p \u00b7 " + (new String[]{"T\u1eaft", "Nh\u1eadt", "Nguy\u1ec7t"})[Math.min(2, Realm.get(compoundTag, "relic"))]);
                Isekai.btn(serverPlayer, "Nh\u1eadt", "zxrelic1", "Nguy\u1ec7t", "zxrelic2", "T\u1eaft", "zxrelic0");
            }
        }
        Eternal.nav8(serverPlayer);
    }

    static String describe(ItemStack itemStack) {
        int n = Dawn.read(itemStack, "Vein");
        return n == 1 || n == 2 ? (n == 1 ? "Nh\u1eadt c\u00f4ng" : "Nguy\u1ec7t th\u1ee7") + " +" + Inlay.value(itemStack.m_41783_()) + "\u2030" : "Ch\u01b0a kh\u1eafc";
    }

    static boolean gear(ServerPlayer serverPlayer, String string, boolean bl) {
        ItemStack itemStack = serverPlayer.m_21205_();
        ItemStack itemStack2 = serverPlayer.m_21206_();
        ItemStack itemStack3 = other.remove(serverPlayer);
        boolean bl2 = string.equals("zxmove");
        Realm.msg(serverPlayer, "\u00a7dTay ch\u00ednh \u00b7 " + Eternal.describe(itemStack) + "   Tay ph\u1ee5 \u00b7 " + Eternal.describe(itemStack2));
        if (!string.equals("zxgear")) {
            if (!Realm.stock(itemStack) || bl2 && (!Realm.stock(itemStack2) || itemStack == itemStack2 || Dawn.read(itemStack, "Vein") != 0 || Dawn.read(itemStack2, "Vein") == 0)) {
                Realm.msg(serverPlayer, "C\u1ea7n \u0111\u1ed3 th\u00e1p m\u1edf kh\u00f3a. K\u1ebf th\u1eeba c\u1ea7n tay ch\u00ednh tr\u1ed1ng tinh v\u0103n, tay ph\u1ee5 c\u00f3 tinh v\u0103n.");
            } else {
                if (!bl) {
                    if (bl2) {
                        other.put(serverPlayer, itemStack2.m_41777_());
                    }
                    Realm.confirm(serverPlayer, string, bl2 ? "Chuy\u1ec3n tinh v\u0103n t\u1eeb tay ph\u1ee5 \u00b7 600 xu, 5 m\u1ea3nh" : "Quay m\u1edbi, thay d\u00f2ng c\u0169 \u00b7 300 xu, 3 m\u1ea3nh", true);
                    return false;
                }
                if (bl2 && (itemStack3 == null || !ItemStack.m_41728_((ItemStack)itemStack3, (ItemStack)itemStack2))) {
                    Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i tay ph\u1ee5, h\u1ee7y thao t\u00e1c.");
                } else if (Eternal.charge(serverPlayer, bl2 ? 600 : 300, bl2 ? 5 : 3)) {
                    if (bl2) {
                        Inlay.transfer(itemStack.m_41784_(), itemStack2.m_41784_());
                    } else {
                        Dawn.put(itemStack, "Vein", ThreadLocalRandom.current().nextInt(1, 3));
                        Dawn.put(itemStack, "VeinRoll", ThreadLocalRandom.current().nextInt(1, 6));
                        Eternal.inc(Eternal.data(serverPlayer), "forge");
                    }
                    Exchange.closeShop(serverPlayer);
                    serverPlayer.m_150109_().m_6596_();
                    Realm.log(serverPlayer, "Tinh v\u0103n m\u1edbi \u00b7 " + Eternal.describe(itemStack));
                    Eternal.audit(serverPlayer);
                }
            }
        }
        Realm.msg(serverPlayer, "C\u1ed9ng d\u1ed3n t\u1eeb tay ch\u00ednh v\u00e0 gi\u00e1p. T\u1ed1i \u0111a 25\u2030 m\u1ed7i lo\u1ea1i.");
        Isekai.btn(serverPlayer, "Quay d\u00f2ng", "zxroll", "K\u1ebf th\u1eeba", "zxmove", "B\u1ed9 ngh\u1ec1", "zarmor");
        return true;
    }

    static boolean pets(ServerPlayer serverPlayer, String string, boolean bl) {
        int n = Eternal.pet(serverPlayer);
        int n2 = Artisan.level(serverPlayer, n);
        CompoundTag compoundTag = Eternal.data(serverPlayer);
        int n3 = Realm.get(compoundTag, "parent") - 1;
        if (bl && (string.startsWith("zxlink") || string.equals("zxcharm") || string.equals("zxbreed")) && (Realm.get(compoundTag, "pendingPet") != n + 1 || string.equals("zxbreed") && Realm.get(compoundTag, "pendingParent") != n3 + 1)) {
            Realm.msg(serverPlayer, "Th\u00fa \u0111\u01b0\u1ee3c ch\u1ecdn \u0111\u00e3 \u0111\u1ed5i. H\u00e3y ki\u1ec3m tra v\u00e0 x\u00e1c nh\u1eadn l\u1ea1i.");
            return true;
        }
        if (string.startsWith("zxlink") || string.equals("zxcharm")) {
            boolean bl2 = string.equals("zxcharm");
            String string2 = (bl2 ? "charm" : "link") + n;
            int n4 = string.endsWith("2") ? 2 : 1;
            if (n2 < (bl2 ? 10 : 5)) {
                Realm.msg(serverPlayer, bl2 ? "C\u1ea7n c\u1ea5p 10." : "C\u1ea7n c\u1ea5p 5.");
            } else if (Realm.get(compoundTag, string2) != n4) {
                if (!bl) {
                    Realm.put(compoundTag, "pendingPet", n + 1);
                    Realm.confirm(serverPlayer, string, bl2 ? "\u0110eo b\u00f9a \u00b7 800 xu, 8 m\u1ea3nh" : "\u0110\u1ed5i nh\u00e1nh \u00b7 400 xu, 3 m\u1ea3nh", false);
                    return false;
                }
                if (Realm.get(compoundTag, "pendingPet") == n + 1 && Eternal.charge(serverPlayer, bl2 ? 800 : 400, bl2 ? 8 : 3)) {
                    Realm.put(compoundTag, string2, n4);
                }
            }
        } else if (string.equals("zxbreed")) {
            if (n2 < 10) {
                Realm.msg(serverPlayer, "M\u1ed7i th\u00fa c\u1ea7n \u0111\u1ea1t c\u1ea5p 10.");
            } else if (n3 < 0 || n3 >= 14 || n3 == n) {
                Realm.put(compoundTag, "parent", n + 1);
                Realm.msg(serverPlayer, "\u0110\u00e3 ch\u1ecdn th\u00fa \u0111\u1ea7u. \u0110\u1ed5i th\u00fa r\u1ed3i ch\u1ecdn Lai \u1ea5n l\u1ea7n n\u1eefa.");
            } else if (Artisan.level(serverPlayer, n3) >= 10) {
                if (!bl) {
                    Realm.put(compoundTag, "pendingPet", n + 1);
                    Realm.put(compoundTag, "pendingParent", n3 + 1);
                    Realm.confirm(serverPlayer, string, "Lai " + Artisan.label(n3) + " v\u00e0 " + Artisan.label(n) + " \u00b7 1200 xu, 10 m\u1ea3nh. Thay \u1ea5n c\u0169.", false);
                    return false;
                }
                if (Realm.get(compoundTag, "pendingPet") == n + 1 && Eternal.charge(serverPlayer, 1200, 10)) {
                    Realm.put(compoundTag, "cross", n + 1);
                    Realm.put(compoundTag, "blood", n3 + 1);
                    Realm.put(compoundTag, "parent", 0);
                    Eternal.audit(serverPlayer);
                    Realm.msg(serverPlayer, "\u0110\u00e3 t\u1ea1o \u1ea5n lai cho th\u00fa hi\u1ec7n t\u1ea1i.");
                }
            }
        }
        Realm.msg(serverPlayer, "\u00a7d" + Artisan.label(n) + " \u00b7 C\u1ea5p " + n2 + " \u00b7 " + (new String[]{"Ch\u01b0a hu\u1ea5n luy\u1ec7n", "C\u00f4ng +1%", "Th\u1ee7 +1%"})[Math.min(2, Realm.get(compoundTag, "link" + n))]);
        Realm.msg(serverPlayer, "B\u00f9a \u00b7 " + (Realm.get(compoundTag, "charm" + n) > 0 ? "+0,5% c\u00f4ng v\u00e0 th\u1ee7" : "ch\u01b0a \u0111eo") + " \u00b7 \u1ea4n lai \u00b7 " + (Realm.get(compoundTag, "cross") == n + 1 ? "+0,5% c\u00f4ng v\u00e0 th\u1ee7" : "ch\u01b0a k\u00edch ho\u1ea1t"));
        Isekai.btn(serverPlayer, "C\u00f4ng", "zxlink1", "Th\u1ee7", "zxlink2", "\u0110eo b\u00f9a", "zxcharm", "Lai \u1ea5n", "zxbreed", "\u0110\u1ed5i th\u00fa", "zpet");
        return true;
    }

    static boolean town(ServerPlayer serverPlayer, String string, boolean bl) {
        int n;
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag = realm.clan(serverPlayer);
        CompoundTag compoundTag2 = Eternal.data(serverPlayer);
        int n2 = Math.min(3, Realm.get(compoundTag, "study8"));
        int n3 = Math.min(6, Realm.get(compoundTag2, "village"));
        int n4 = Realm.get(compoundTag, "fund");
        if (string.equals("zxstudy") && n2 < 3) {
            n = 1500 * (n2 + 1);
            if (!realm.group(serverPlayer).equals(Realm.uid(serverPlayer)) || Realm.get(compoundTag, "lv") <= n2 || n4 < n) {
                Realm.msg(serverPlayer, "C\u1ea7n tr\u01b0\u1edfng h\u1ed9i, c\u1ea5p c\u0103n c\u1ee9 cao h\u01a1n b\u1eadc nghi\u00ean c\u1ee9u v\u00e0 qu\u1ef9 " + n + " xu.");
            } else {
                if (!bl) {
                    Realm.put(compoundTag2, "pendingStudy", n2 + 1);
                }
                if (bl && Realm.get(compoundTag2, "pendingStudy") != n2 + 1) {
                    Realm.msg(serverPlayer, "B\u1eadc \u0111\u00e3 \u0111\u1ed5i.");
                    return true;
                }
                if (Eternal.ask(serverPlayer, string, "Nghi\u00ean c\u1ee9u b\u1eadc " + (n2 + 1) + " \u00b7 " + n + " xu qu\u1ef9", bl, false)) {
                    return false;
                }
                Realm.put(compoundTag, "fund", n4 - n);
                Realm.put(compoundTag, "study8", ++n2);
                realm.m_77762_();
                Guardian.flush(serverPlayer);
            }
        }
        if (string.equals("zxbuild") && n3 < 6) {
            n = 400 * (n3 + 1);
            if (Realm.get(compoundTag2, "supplies") < 3 || Isekai.val((Player)serverPlayer, "v7home") + Isekai.val((Player)serverPlayer, "v7farm") <= n3) {
                Realm.msg(serverPlayer, "C\u1ea7n 3 v\u1eadt t\u01b0 v\u00e0 t\u1ed5ng c\u1ea5p nh\u00e0 + v\u01b0\u1eddn cao h\u01a1n b\u1eadc l\u00e0ng.");
            } else {
                if (Eternal.ask(serverPlayer, string, "X\u00e2y b\u1eadc " + (n3 + 1) + " \u00b7 3 v\u1eadt t\u01b0, " + n + " xu", bl, false)) {
                    return false;
                }
                if (Eternal.charge(serverPlayer, n, 0)) {
                    Realm.put(compoundTag2, "supplies", Realm.get(compoundTag2, "supplies") - 3);
                    Realm.put(compoundTag2, "village", ++n3);
                    Eternal.audit(serverPlayer);
                }
            }
        }
        Realm.msg(serverPlayer, "\u00a76H\u1ecdc vi\u1ec7n bang " + n2 + "/3 \u00b7 m\u1ed7i b\u1eadc +1 m\u1ea3nh/boss m\u1edbi.");
        Realm.msg(serverPlayer, "\u00a7aL\u00e0ng " + n3 + "/6 \u00b7 " + Realm.get(compoundTag2, "supplies") + " v\u1eadt t\u01b0. Thu \u0111\u00e0o ho\u1eb7c giao \u0111\u01a1n \u0111\u1ec3 t\u00edch.");
        Realm.msg(serverPlayer, "M\u1ed7i 2 b\u1eadc +1 m\u1ea3nh \u1edf vi\u1ec7c \u0111\u1eddi s\u1ed1ng \u0111\u1ea7u ng\u00e0y.");
        Isekai.btn(serverPlayer, "Nghi\u00ean c\u1ee9u", "zxstudy", "X\u00e2y l\u00e0ng", "zxbuild", "C\u0103n c\u1ee9", "zgland", "Nh\u00e0 v\u01b0\u1eddn", "zfarm", "L\u1ec5 h\u1ed9i", "zv");
        return true;
    }
}

