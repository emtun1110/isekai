/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Artisan;
import vn.isekai.Beacon;
import vn.isekai.CloudDay;
import vn.isekai.Combat;
import vn.isekai.CommissionFix2;
import vn.isekai.Counter;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Myth;
import vn.isekai.Nova;
import vn.isekai.Realm;
import vn.isekai.Sanctum;
import vn.isekai.Shop14;

final class Saga {
    static final String[] tasks = new String[]{"\u0110\u1ebfn g\u00f3c \u0110\u00f4ng Nam, X v\u00e0 Z \u2265 6", "\u0110\u1ee9ng \u1edf t\u00e2m 3 gi\u00e2y", "C\u00f3 \u00edt nh\u1ea5t 1 ki\u1ec7n h\u00e0ng d\u1ef1 tr\u1eef", "Tr\u1ee5 \u0111\u1ee7 15 gi\u00e2y", "Gi\u1eef c\u1ea1nh \u0111\u00e8n T\u00e2y 4 gi\u00e2y", "T\u00ecm \u0111\u00e8n B\u1eafc r\u1ed3i \u0111\u00e8n Nam", "Ch\u1ea1m \u0110\u00f4ng, B\u1eafc, T\u00e2y theo th\u1ee9 t\u1ef1", "Sau gi\u00e2y th\u1ee9 5, c\u00e1ch t\u00e2m h\u01a1n 5 \u00f4"};

    Saga() {
    }

    static CompoundTag bag(ServerPlayer serverPlayer) {
        return Realm.child(Isekai.data((Player)serverPlayer), "myth10");
    }

    static int num(ServerPlayer serverPlayer, String string) {
        return Realm.get(Saga.bag(serverPlayer), string);
    }

    static void inc(CompoundTag compoundTag, String string, int n) {
        Realm.put(compoundTag, string, (int)Math.min(1000000000L, Math.max(0L, (long)Realm.get(compoundTag, string) + (long)n)));
    }

    static String sideTip(int n) {
        return tasks[n];
    }

    static void trial(ServerPlayer serverPlayer, Isekai.Room room, Combat.Cast cast) {
        UUID uUID = Isekai.id((Entity)serverPlayer);
        if (cast.success.contains(uUID)) {
            return;
        }
        int n = cast.ticks.getOrDefault(uUID, 0);
        double d = serverPlayer.m_20185_() - (double)room.x - 0.5;
        double d2 = serverPlayer.m_20189_() - 0.5;
        boolean bl = switch (cast.side) {
            case 0 -> {
                if (d >= 6.0 && d2 >= 6.0) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                int v1 = n = d * d + d2 * d2 < 9.0 ? n + 1 : 0;
                if (n >= 3) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                CompoundTag var10_7 = Saga.bag(serverPlayer);
                if (Realm.get(var10_7, "day") > 0) {
                    Frontier10.stock(var10_7, Cycle.day());
                }
                if (Realm.get(var10_7, "stock") >= 1) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (cast.age >= 15) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                int v2 = n = Math.hypot(d + 5.0, d2) < 3.0 ? n + 1 : 0;
                if (n >= 4) {
                    yield true;
                }
                yield false;
            }
            case 5 -> {
                if (d2 < -4.0) {
                    n = 1;
                }
                if (n == 1 && d2 > 4.0) {
                    yield true;
                }
                yield false;
            }
            case 6 -> {
                if (n == 0 && d > 4.0) {
                    ++n;
                } else if (n == 1 && d2 < -4.0) {
                    ++n;
                } else if (n == 2 && d < -4.0) {
                    ++n;
                }
                if (n == 3) {
                    yield true;
                }
                yield false;
            }
            default -> {
                if (cast.age == 6 && d * d + d2 * d2 <= 25.0) {
                    Isekai.fx(serverPlayer, "slowness", 3, 0);
                }
                yield cast.age >= 6 && d * d + d2 * d2 > 25.0;
            }
        };
        cast.ticks.put(uUID, n);
        if (bl) {
            cast.success.add(uUID);
            Isekai.fx(serverPlayer, cast.side == 1 ? "regeneration" : "speed", 4, 0);
            Isekai.bar(serverPlayer, "\u00a7a" + Myth.SIDE[cast.side] + " \u2022 Th\u1eafng \u0111\u1ec3 nh\u1eadn m\u1ea3nh");
        }
    }

    static void win(ServerPlayer serverPlayer, Isekai.Room room) {
        Realm realm;
        String string;
        Combat.Cast cast;
        Beacon.clear(serverPlayer, room);
        if (room.training || Eternal.held(serverPlayer)) {
            return;
        }
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        if (Realm.str(compoundTag, "lastWin").equals(room.plan.depth.toString())) {
            return;
        }
        Realm.put(compoundTag, "lastWin", room.plan.depth.toString());
        Saga.inc(compoundTag, "clear", 1);
        Shop14.earned(serverPlayer, room.plan.boss);
        Nova.clear(serverPlayer, room);
        Saga.inc(compoundTag, "bond" + Eternal.pet(serverPlayer), 1);
        if (room.plan.boss) {
            Saga.inc(compoundTag, "boss", 1);
        }
        if ((cast = Combat.casts.get(room)) != null && cast.success.contains(Isekai.id((Entity)serverPlayer))) {
            int n = cast.route.getOrDefault(Isekai.id((Entity)serverPlayer), 0);
            int n2 = n == 1 && room.finishers >= 2 ? 3 : (n == 2 && room.finishers == 1 ? 3 : 1);
            Dawn.give(serverPlayer, n2);
            Realm.msg(serverPlayer, "\u00a7b" + Myth.SIDE[cast.side] + " \u2022 +" + n2 + " m\u1ea3nh");
        }
        if (!(string = (realm = Realm.of(serverPlayer)).group(serverPlayer)).isBlank() && room.plan.boss && room.finishers > 1) {
            CompoundTag compoundTag2 = realm.clan(serverPlayer);
            Saga.inc(compoundTag2, "hero10", 1);
            realm.m_77762_();
            if (Realm.get(compoundTag2, "fort10") > 0) {
                Dawn.give(serverPlayer, Math.min(3, Realm.get(compoundTag2, "fort10")));
            }
            if (cast != null && string.equals(cast.guilds.get(Isekai.id((Entity)serverPlayer)))) {
                if (cast.guilds.values().stream().filter(string::equals).count() >= 2L && cast.success.contains(Isekai.id((Entity)serverPlayer))) {
                    int n = Cycle.week(Cycle.day());
                    if (Realm.get(compoundTag, "raidWeek") != n) {
                        Realm.put(compoundTag, "raidWeek", n);
                        Realm.put(compoundTag, "raidPts", 0);
                    }
                    if (Realm.get(compoundTag, "raidPts") < 3) {
                        Saga.inc(compoundTag, "raidPts", 1);
                        Realm.msg(serverPlayer, "\u00a7bVi\u1ec5n chinh bang \u2022 " + Realm.get(compoundTag, "raidPts") + "/3");
                        if (Realm.get(compoundTag, "raidPts") == 3) {
                            Dawn.give(serverPlayer, 6);
                            Saga.inc(compoundTag2, "hero10", 2);
                            realm.m_77762_();
                            Realm.msg(serverPlayer, "\u00a76+6 m\u1ea3nh v\u00e0 +2 c\u00f4ng hu\u00e2n cho bang.");
                        }
                    }
                }
            }
        }
        if (Realm.get(compoundTag, "oath") == 1 && room.plan.boss) {
            Dawn.give(serverPlayer, 1);
        }
        if (room.plan.boss && Realm.get(compoundTag, "dailyBoss") < Cycle.day()) {
            Realm.put(compoundTag, "dailyBoss", Cycle.day());
            Dawn.give(serverPlayer, 1 + Math.floorMod(Cycle.day(), 4));
        }
    }

    static void work(ServerPlayer serverPlayer, int n) {
        Beacon.goal(serverPlayer, n);
        if (n >= 1 && n <= 4) {
            CompoundTag compoundTag = Saga.bag(serverPlayer);
            Saga.inc(compoundTag, "supplies", 1);
            Nova.work(serverPlayer);
            if (Realm.get(compoundTag, "oath") == 2 && Realm.get(compoundTag, "workerDay") < Cycle.day()) {
                Realm.put(compoundTag, "workerDay", Cycle.day());
                Saga.inc(compoundTag, "supplies", 3);
            }
        }
    }

    static void login(ServerPlayer serverPlayer) {
        CommissionFix2.login(serverPlayer);
        Nova.sync(serverPlayer);
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        if (Realm.get(compoundTag, "intro") == 0) {
            Realm.put(compoundTag, "intro", 1);
            Realm.msg(serverPlayer, "\u00a7bLam \u2022 Ch\u00e0o b\u1ea1n! Alt+V m\u1edf h\u00e0nh tr\u00ecnh. Ch\u1ecdn t\u1ed9c, ngh\u1ec1 r\u1ed3i xem tr\u01b0\u1edbc t\u1ea7ng \u0111\u1ea7u.");
        }
    }

    static void nav(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "Th\u1ea7n tho\u1ea1i", "ten", "H\u00e0nh tr\u00ecnh c\u0169", "zhome");
    }

    static void main(ServerPlayer serverPlayer) {
        Realm.msg(serverPlayer, "\u00a7bTH\u1ea6N THO\u1ea0I  \u2022  " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu  \u2022  " + Saga.num(serverPlayer, "stock") + " ki\u1ec7n");
        Isekai.btn(serverPlayer, "Th\u1ee9c t\u1ec9nh", "tenjob", "Linh th\u00fa", "tenpet", "B\u1ed9 trang b\u1ecb", "tengear", "Truy\u1ec7n", "tenstory");
        Isekai.btn(serverPlayer, "Tam th\u00e0nh", "tenworld", "X\u01b0\u1edfng", "tenhome", "Th\u01b0\u01a1ng \u0111o\u00e0n", "tenmarket", "Bang", "tenguild");
        Isekai.btn(serverPlayer, "Thi\u00ean Quang", "ten13");
        Isekai.btn(serverPlayer, "\u0110\u01b0\u1eddng th\u00e1p", "tenroad", "S\u1ef1 ki\u1ec7n", "tenevent", "V\u0129nh H\u1eb1ng", "zx", "\u0110i\u1ec1n trang", "tencourt");
    }

    static boolean ready(ServerPlayer serverPlayer, int n) {
        return switch (n) {
            case 0 -> {
                if (Artisan.role(serverPlayer) > 0 && Isekai.val((Player)serverPlayer, "race") > 0) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (Saga.num(serverPlayer, "clear") > 0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (Saga.num(serverPlayer, "boss") > 0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (Saga.num(serverPlayer, "trade") > 0) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if ((Saga.num(serverPlayer, "visit") & 7) == 7) {
                    yield true;
                }
                yield false;
            }
            case 5 -> {
                if (Saga.num(serverPlayer, "boss") >= 3) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        if (Shop14.route(serverPlayer, string)) {
            return true;
        }
        if (CloudDay.route(serverPlayer, string)) {
            return true;
        }
        if (string.startsWith("moon")) {
            Frontier10.offers.remove(serverPlayer);
            MoonFair.open(serverPlayer, string);
            return true;
        }
        if (!string.startsWith("tenok")) {
            Frontier10.offers.remove(serverPlayer);
        }
        if (!string.startsWith("ten")) {
            return Counter.route(serverPlayer, string);
        }
        if (Eternal.held(serverPlayer)) {
            return true;
        }
        if (string.equals("tenpetuse") && Isekai.val((Player)serverPlayer, "inside") > 0) {
            Combat.Fighter fighter = Combat.fighter(serverPlayer);
            if (!fighter.live()) {
                Realm.msg(serverPlayer, "Ch\u1edd giao tranh b\u1eaft \u0111\u1ea7u \u0111\u1ec3 g\u1ecdi th\u00fa.");
                return true;
            }
            if (Myth.tier(Saga.num(serverPlayer, "bond" + Eternal.pet(serverPlayer))) < 1) {
                Realm.msg(serverPlayer, "C\u1ea7n v\u01b0\u1ee3t 2 t\u1ea7ng c\u00f9ng th\u00fa n\u00e0y.");
            } else if (fighter.petCd > 0) {
                Realm.msg(serverPlayer, "Ch\u1edd " + fighter.petCd + " gi\u00e2y.");
            } else {
                Combat.companion(serverPlayer, fighter);
                Realm.msg(serverPlayer, "\u00a7a\u0110\u00e3 g\u1ecdi k\u1ef9 n\u0103ng linh th\u00fa.");
            }
            return true;
        }
        if (string.equals("tenback") && Frontier10.here(serverPlayer)) {
            Frontier10.back(serverPlayer);
            return true;
        }
        if (!Realm.ready7(serverPlayer)) {
            Realm.msg(serverPlayer, "Ch\u1ec9 m\u1edf ngo\u00e0i th\u00e1p \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
            return true;
        }
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        if (string.startsWith("ten13")) {
            Nova.menu(serverPlayer, string);
            return true;
        }
        if (string.equals("ten")) {
            Saga.main(serverPlayer);
            return true;
        }
        if (Set.of("tencourt", "tenvisit", "tenkeep", "tenport").contains(string)) {
            Sanctum.menu(serverPlayer, string);
            return true;
        }
        if (string.equals("tenfollow")) {
            Realm.put(compoundTag, "hideSpirit", Realm.get(compoundTag, "hideSpirit") == 0 ? 1 : 0);
            string = "tenpet";
        }
        int n = Artisan.role(serverPlayer);
        int n2 = Eternal.pet(serverPlayer);
        if (string.startsWith("tenjob")) {
            if (n < 1) {
                Realm.msg(serverPlayer, "Ch\u1ecdn ngh\u1ec1 tr\u01b0\u1edbc.");
                Saga.nav(serverPlayer);
                return true;
            }
            int n3 = Realm.get(compoundTag, "clear");
            if (string.matches("tenjob[123]") && n3 >= 1) {
                Realm.put(compoundTag, "branch" + n, string.charAt(6) - 48);
            }
            Realm.msg(serverPlayer, "\u00a76" + Myth.JOB[n - 1] + " \u2022 " + (n3 == 0 ? "Th\u1eafng m\u1ed9t t\u1ea7ng m\u1edbi \u0111\u1ec3 m\u1edf" : "\u0110\u1ed5i nh\u00e1nh mi\u1ec5n ph\u00ed ngo\u00e0i th\u00e1p"));
            for (int i = 1; i <= 3; ++i) {
                int n4 = Myth.index(n, i);
                Realm.msg(serverPlayer, (Realm.get(compoundTag, "branch" + n) == i ? "\u00a7a\u0110ang d\u00f9ng \u2022 " : "") + Myth.PATH[n4] + " \u2022 " + Myth.ART[n4] + " \u2022 " + (new String[]{"C\u00f4ng +4,5%", "Th\u1ee7 +4,5%", "N\u1ea1p x2"})[i - 1]);
                if (n3 <= 0) continue;
                Isekai.btn(serverPlayer, "Ch\u1ecdn " + Myth.PATH[n4], "tenjob" + i);
            }
            Realm.msg(serverPlayer, "D\u00f9ng Alt+G. \u0110\u1ee7 10 \u0111i\u1ec3m s\u1ebd k\u00edch ho\u1ea1t tuy\u1ec7t k\u1ef9.");
        } else if (string.equals("tenpet")) {
            int n5 = Realm.get(compoundTag, "bond" + n2);
            Realm.msg(serverPlayer, "\u00a7bLinh th\u00fa " + (n2 + 1) + " \u2022 " + Myth.PET[n2 % 6] + " \u2022 B\u1eadc " + Myth.tier(n5) + "/3");
            Realm.msg(serverPlayer, "Th\u1eafng c\u00f9ng nhau " + n5 + " t\u1ea7ng m\u1edbi. M\u1ed1c 2, 6, 15. \u0110\u00f2n th\u1ee9 t\u01b0 g\u1ecdi th\u00fa n\u1ebfu \u0111\u00e3 h\u1ed3i.");
            Isekai.btn(serverPlayer, "\u0110\u1ed5i th\u00fa", "pet", "G\u1ecdi th\u00fa c\u01b0\u1ee1i", "tenmount", Realm.get(compoundTag, "hideSpirit") == 0 ? "\u1ea8n th\u00fa \u0111i theo" : "Hi\u1ec7n th\u00fa \u0111i theo", "tenfollow");
        } else if (string.startsWith("tengear")) {
            if (string.matches("tengear[123]") && Realm.get(compoundTag, "clear") >= 2) {
                Realm.put(compoundTag, "gem", string.charAt(7) - 48);
            }
            Realm.msg(serverPlayer, "\u00a76B\u1ed9 Th\u1ea7n tho\u1ea1i \u2022 " + Combat.set(serverPlayer) + "/4 gi\u00e1p th\u00e1p");
            Realm.msg(serverPlayer, "2 m\u00f3n +2,5% c\u00f4ng. 4 m\u00f3n th\u00eam 4% th\u1ee7. C\u1ed9ng d\u1ed3n v\u1edbi b\u1ed9 c\u0169.");
            Realm.msg(serverPlayer, "Th\u1eafng 2 t\u1ea7ng m\u1edbi \u0111\u1ec3 ch\u1ecdn ng\u1ecdc cho v\u0169 kh\u00ed th\u00e1p. \u0110\u00f2n th\u1ee9 ba k\u00edch ho\u1ea1t.");
            Realm.msg(serverPlayer, "\u0110ang g\u1eafn \u2022 " + (new String[]{"Ch\u01b0a ch\u1ecdn", "H\u1ecfa +18% c\u00f4ng", "B\u0103ng kh\u00e1ng 3s", "S\u00e9t t\u1ed1c 4s"})[Math.min(3, Realm.get(compoundTag, "gem"))]);
            if (Realm.get(compoundTag, "clear") >= 2) {
                Isekai.btn(serverPlayer, "H\u1ecfa", "tengear1", "B\u0103ng", "tengear2", "S\u00e9t", "tengear3");
            }
            Isekai.btn(serverPlayer, "\u0110\u1ed3 \u0111ang m\u1eb7c", "trangbi", "R\u00e8n", "scgear");
        } else if (string.startsWith("tenstory")) {
            int n6 = Math.min(6, Realm.get(compoundTag, "chapter"));
            boolean bl = Saga.ready(serverPlayer, n6);
            if (n6 < 6 && bl && (string.equals("tenstory" + n6 + "a") || n6 == 2 && string.equals("tenstory2b"))) {
                if (n6 == 2) {
                    Realm.put(compoundTag, "oath", string.endsWith("a") ? 1 : 2);
                }
                Realm.put(compoundTag, "chapter", ++n6);
                Dawn.give(serverPlayer, n6 + 1);
                Realm.msg(serverPlayer, "\u00a7aHo\u00e0n th\u00e0nh ch\u01b0\u01a1ng " + n6 + " \u2022 +" + (n6 + 1) + " m\u1ea3nh");
            }
            if (n6 == 6) {
                Realm.msg(serverPlayer, "\u00a76Lam \u2022 Ba th\u00e0nh l\u1ea1i s\u00e1ng. Ng\u1ecdn \u0111\u00e8n cu\u1ed1i c\u00f9ng mang t\u00ean b\u1ea1n.");
            } else {
                Realm.msg(serverPlayer, "\u00a76Ch\u01b0\u01a1ng " + (n6 + 1) + " \u2022 " + Myth.CHAPTER[n6]);
                Realm.msg(serverPlayer, "Lam \u2022 " + (new String[]{"Ch\u1ecdn l\u1ea5y t\u00ean g\u1ecdi c\u1ee7a s\u1ee9c m\u1ea1nh trong b\u1ea1n.", "Sau c\u1eeda \u0111\u00e1 l\u00e0 m\u1ea3nh b\u1ea3n \u0111\u1ed3 \u0111\u1ea7u ti\u00ean.", "D\u1ea5u \u1ea5n kia d\u00e0nh cho l\u01b0\u1ee1i ki\u1ebfm hay b\u00e0n tay d\u1ef1ng l\u00e0ng?", "G\u1eedi h\u00f2m thu\u1ed1c t\u1edbi th\u00e0nh \u0111ang ch\u1edd.", "M\u1ed7i tr\u1ea1m c\u00f3 m\u1ed9t m\u1ea9u th\u01b0. H\u00e3y t\u00ecm \u0111\u1ee7 ba.", "Ba th\u1ee7 l\u0129nh gi\u1eef ba ch\u00eca kh\u00f3a c\u1ee7a b\u00ecnh minh."})[n6]);
                Realm.msg(serverPlayer, (bl ? "\u00a7a\u0110\u00e3 \u0111\u1ee7 \u2022 " : "\u00a7eM\u1ee5c ti\u00eau \u2022 ") + Myth.TASK[n6]);
                if (bl) {
                    if (n6 == 2) {
                        Isekai.btn(serverPlayer, "L\u1eddi th\u1ec1 Ki\u1ebfm \u2022 +1 m\u1ea3nh/boss", "tenstory2a", "L\u1eddi th\u1ec1 X\u01b0\u1edfng \u2022 +3 v\u1eadt t\u01b0/ng\u00e0y", "tenstory2b");
                    } else {
                        Isekai.btn(serverPlayer, "Nh\u1eadn qu\u00e0 v\u00e0 \u0111i ti\u1ebfp", "tenstory" + n6 + "a");
                    }
                }
            }
        } else if (string.startsWith("tenroad")) {
            if (string.matches("tenroad[012]")) {
                Realm.put(compoundTag, "road", string.charAt(7) - 48);
            }
            Realm.msg(serverPlayer, "\u00a7bL\u1ed9 tr\u00ecnh \u2022 " + (new String[]{"T\u1ef1 do", "\u0110\u1ed3ng h\u00e0nh", "\u0110\u1ed9c h\u00e0nh"})[Math.min(2, Realm.get(compoundTag, "road"))]);
            Realm.msg(serverPlayer, "M\u1ee5c ti\u00eau ph\u1ee5 +1 m\u1ea3nh. Ch\u1ecdn \u0111\u00fang s\u1ed1 ng\u01b0\u1eddi v\u1ec1 \u0111\u00edch \u0111\u01b0\u1ee3c +3 thay cho +1.");
            Isekai.btn(serverPlayer, "T\u1ef1 do", "tenroad0", "T\u1eeb hai ng\u01b0\u1eddi", "tenroad1", "M\u1ed9t ng\u01b0\u1eddi", "tenroad2");
            Isekai.btn(serverPlayer, "Xem t\u1ea7ng", "scmap", "B\u00ed c\u1ea3nh", "zxrift");
        } else {
            Frontier10.menu(serverPlayer, string);
            return true;
        }
        Saga.nav(serverPlayer);
        return true;
    }
}

