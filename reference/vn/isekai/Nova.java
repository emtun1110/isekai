/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import vn.isekai.Combat;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.FairGame;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Myth;
import vn.isekai.Realm;
import vn.isekai.Saga;

final class Nova {
    Nova() {
    }

    static int[] festival(ServerPlayer serverPlayer) {
        FairGame.Round round = MoonFair.round(serverPlayer);
        long l = MoonFair.time(serverPlayer);
        return new int[]{MoonFair.area(serverPlayer) + 1, round.step, round.step == 0 ? 0 : (int)Math.max(0L, 30L - (l - round.start) / 20L), round.notes, round.hit(l) ? 9 : (round.bite > 0L ? 4 + round.fish : round.fish)};
    }

    static int talent(ServerPlayer serverPlayer) {
        int n = Combat.spec(serverPlayer);
        return n < 0 ? 0 : Saga.num(serverPlayer, "tal13_" + n);
    }

    static int petSpeed(ServerPlayer serverPlayer) {
        return Saga.num(serverPlayer, "collar13_" + Eternal.pet(serverPlayer)) == 1 ? 3 : 0;
    }

    static int duration(ServerPlayer serverPlayer) {
        return Nova.talent(serverPlayer) == 3 ? 2 : 0;
    }

    static double power(ServerPlayer serverPlayer, Combat.Fighter fighter, int n) {
        double d;
        double d2 = d = Nova.talent(serverPlayer) == 1 && n == 5 ? 0.14 : 0.0;
        if (n == 3 && Saga.num(serverPlayer, "gem") > 0 && Saga.num(serverPlayer, "gem") == 1 + Eternal.pet(serverPlayer) % 3 && Saga.num(serverPlayer, "bond" + Eternal.pet(serverPlayer)) >= 6 && Dawn.tier(serverPlayer.m_21205_()) > 0) {
            d += 0.09;
            fighter.energy = Math.min(10, fighter.energy + 1);
            Isekai.bar(serverPlayer, "\u00a7bC\u1ed9ng h\u01b0\u1edfng \u2022 +1 n\u0103ng l\u01b0\u1ee3ng");
        }
        if (Saga.num(serverPlayer, "seal13") == 1 && Combat.set(serverPlayer) >= 4) {
            d += 0.035;
        }
        return d;
    }

    static double defense(ServerPlayer serverPlayer, Combat.Fighter fighter) {
        return (Nova.talent(serverPlayer) == 2 ? 0.04 : 0.0) + (fighter.ward > 0 ? 0.35 : 0.0) + (Saga.num(serverPlayer, "seal13") == 2 && Combat.set(serverPlayer) >= 4 ? 0.035 : 0.0);
    }

    static void pulse(ServerPlayer serverPlayer, Isekai.Room room, Combat.Fighter fighter, Combat.Cast cast) {
        boolean bl;
        if (fighter.stanceCd > 0) {
            --fighter.stanceCd;
        }
        if (fighter.ward > 0) {
            --fighter.ward;
        }
        if ((bl = serverPlayer.m_6144_()) && !fighter.sneaking && fighter.stanceCd == 0 && cast.left > 0) {
            fighter.ward = 2;
            fighter.stanceCd = 12;
            Isekai.fx(serverPlayer, "speed", 2, 1);
            Isekai.bar(serverPlayer, "\u00a7bB\u01b0\u1edbc \u1ea3nh \u2022 \u0110\u1ee1 \u0111\u00f2n 2 gi\u00e2y");
        }
        fighter.sneaking = bl;
        if (room.training || fighter.link >= 3) {
            return;
        }
        int n = Saga.num(serverPlayer, "way13");
        if (n == 0) {
            return;
        }
        double d = serverPlayer.m_20185_() - (double)room.x - 0.5;
        double d2 = serverPlayer.m_20189_() - 0.5;
        if (n == 1) {
            if (fighter.link == 0 && d < -4.0) {
                fighter.link = 1;
            } else if (fighter.link == 1 && d2 < -4.0) {
                fighter.link = 2;
            } else if (fighter.link == 2 && d > 4.0) {
                fighter.link = 3;
                Isekai.fx(serverPlayer, "strength", 5, 0);
            }
            if (cast.age % 3 == 1 && fighter.link < 3) {
                int n2 = fighter.link == 0 ? -5 : (fighter.link == 2 ? 5 : 0);
                int n3 = fighter.link == 1 ? -5 : 0;
                Isekai.cmd(serverPlayer, "particle minecraft:end_rod " + ((double)(room.x + n2) + 0.5) + " 81 " + ((double)n3 + 0.5) + " .2 .3 .2 0 6 normal @s");
                Isekai.bar(serverPlayer, "\u00a7bBa \u1ea5n \u2022 " + (new String[]{"T\u00e2y", "B\u1eafc", "\u0110\u00f4ng"})[fighter.link]);
            }
        } else if (n == 2) {
            if (cast.age >= 5 && d * d + d2 * d2 < 6.25) {
                fighter.link = 3;
                Isekai.fx(serverPlayer, "regeneration", 6, 0);
            }
        } else if (n == 3 && cast.age >= 12 && cast.success.contains(Isekai.id((Entity)serverPlayer))) {
            fighter.link = 3;
            Isekai.fx(serverPlayer, "absorption", 6, 0);
        }
        if (fighter.link == 3) {
            cast.wayDone.add(Isekai.id((Entity)serverPlayer));
            Isekai.bar(serverPlayer, "\u00a76\u0110\u00e3 xong th\u1eed th\u00e1ch Thi\u00ean Quang");
        }
    }

    static void clear(ServerPlayer serverPlayer, Isekai.Room room) {
        Object object;
        String string;
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        Combat.Cast cast = Combat.casts.get(room);
        if (cast != null && cast.wayDone.contains(Isekai.id((Entity)serverPlayer))) {
            Saga.inc(compoundTag, "paths13", 1);
            Dawn.give(serverPlayer, 2);
        }
        if (!room.plan.boss) {
            return;
        }
        if (cast != null && cast.dodges.getOrDefault(Isekai.id((Entity)serverPlayer), 0) >= 2) {
            Saga.inc(compoundTag, "flawless13", 1);
            Dawn.give(serverPlayer, 2);
        }
        if (cast != null && cast.guilds.containsKey(Isekai.id((Entity)serverPlayer)) && cast.success.contains(Isekai.id((Entity)serverPlayer)) && room.finishers >= 2 && !(string = ((Realm)((Object)(object = Realm.of(serverPlayer)))).group(serverPlayer)).isBlank() && string.equals(cast.guilds.get(Isekai.id((Entity)serverPlayer))) && Realm.get(((Realm)((Object)object)).clan(serverPlayer), "fort10") > 0) {
            if (cast.guilds.values().stream().filter(string::equals).count() >= 2L && Realm.get(compoundTag, "citadelDay") < Cycle.day()) {
                Realm.put(compoundTag, "citadelDay", Cycle.day());
                Saga.inc(((Realm)((Object)object)).clan(serverPlayer), "hero10", 1);
                object.m_77762_();
                Dawn.give(serverPlayer, 3);
                Realm.msg(serverPlayer, "\u00a76H\u1ed9 th\u00e0nh \u2022 +3 m\u1ea3nh, +1 c\u00f4ng hu\u00e2n");
            }
        }
        if (Realm.get(compoundTag, "lightFx") == 0) {
            object = Realm.get(compoundTag, "laurel") > 0 ? "cherry_leaves" : "totem_of_undying";
            Isekai.cmd(serverPlayer, "particle minecraft:" + (String)object + " ~ ~1 ~ 0.6 0.9 0.6 0.18 22 normal @s");
        }
    }

    static void work(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        if (Realm.get(compoundTag, "worker13") > 0 && Realm.get(compoundTag, "staff") > 0 && Realm.get(compoundTag, "artisanDay") < Cycle.day()) {
            Realm.put(compoundTag, "artisanDay", Cycle.day());
            Saga.inc(compoundTag, "supplies", Realm.get(compoundTag, "worker13"));
            Realm.msg(serverPlayer, "Th\u1ee3 c\u1ea3 g\u1eedi th\u00eam v\u1eadt t\u01b0.");
        }
    }

    static void trade(ServerPlayer serverPlayer, int n) {
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        int n2 = Cycle.day();
        if (Realm.get(compoundTag, "pledge13") == n + 1 && Realm.get(compoundTag, "favor13") < n2) {
            Realm.put(compoundTag, "favor13", n2);
            Saga.inc(compoundTag, "rep" + n, 1);
            Realm.msg(serverPlayer, "\u00a7b\u0110\u1ed3ng minh \u2022 Danh v\u1ecdng +1");
        }
        if (Realm.get(compoundTag, "contract13") == n2 && Realm.get(compoundTag, "port13") == n + 1 && Realm.get(compoundTag, "paid13") < n2) {
            Realm.put(compoundTag, "paid13", n2);
            Saga.inc(compoundTag, "deliver13", 1);
            Realm.credit(serverPlayer, 25);
            Realm.msg(serverPlayer, "\u00a76Ho\u00e0n th\u00e0nh h\u1ee3p \u0111\u1ed3ng \u2022 +25 xu");
        }
    }

    static void raid(ServerPlayer serverPlayer) {
        Saga.inc(Saga.bag(serverPlayer), "defend13", 1);
    }

    static void relay(ServerPlayer serverPlayer, int n) {
        int n2;
        Realm realm = Realm.of(serverPlayer);
        if (realm.group(serverPlayer).isBlank()) {
            return;
        }
        CompoundTag compoundTag = realm.clan(serverPlayer);
        int n3 = Cycle.day();
        int n4 = Cycle.week(n3);
        if (Realm.get(compoundTag, "relayDay") != n3) {
            Realm.put(compoundTag, "relayDay", n3);
            Realm.put(compoundTag, "relay", 0);
            Realm.put(compoundTag, "relayDone", 0);
            Realm.put(compoundTag, "runners", 0);
        }
        int n5 = Realm.get(compoundTag, "runners");
        for (n2 = 0; n2 < n5 && !Realm.str(compoundTag, "runner" + n2).equals(Isekai.id((Entity)serverPlayer).toString()); ++n2) {
        }
        if (n2 >= 5) {
            return;
        }
        if (n2 == n5) {
            Realm.put(compoundTag, "runner" + n2, Isekai.id((Entity)serverPlayer).toString());
            Realm.put(compoundTag, "runners", ++n5);
        }
        if (Realm.get(compoundTag, "lightWeek") != n4) {
            Realm.put(compoundTag, "lightWeek", n4);
            Realm.put(compoundTag, "lightWins", 0);
        }
        Realm.put(compoundTag, "relay", Realm.get(compoundTag, "relay") | 1 << n);
        if (Realm.get(compoundTag, "relay") == 7 && n5 >= 2 && Realm.get(compoundTag, "relayDone") == 0) {
            Realm.put(compoundTag, "relayDone", 1);
            Saga.inc(compoundTag, "hero10", 2);
            Saga.inc(compoundTag, "lightWins", 1);
            Realm.msg(serverPlayer, "\u00a76Ti\u1ebfp s\u1ee9c H\u1ed9i Tr\u0103ng \u2022 Bang +2 c\u00f4ng hu\u00e2n");
        }
        realm.m_77762_();
    }

    static boolean ready(ServerPlayer serverPlayer) {
        return switch (Saga.num(serverPlayer, "light13")) {
            case 0 -> {
                if (Saga.num(serverPlayer, "paths13") > 0) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (Saga.num(serverPlayer, "deliver13") > 0) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (Saga.num(serverPlayer, "flawless13") > 0) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if ((Saga.num(serverPlayer, "foxes") & 7) == 7) {
                    yield true;
                }
                yield false;
            }
            case 4 -> {
                if (Saga.num(serverPlayer, "defend13") > 0) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    static void menu(ServerPlayer serverPlayer, String string) {
        int n;
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        int n2 = Cycle.day();
        int n3 = Combat.spec(serverPlayer);
        int n4 = Eternal.pet(serverPlayer);
        int n5 = Myth.tier(Realm.get(compoundTag, "bond" + n4));
        if (string.equals("ten13fx")) {
            n = 1 - Math.min(1, Realm.get(compoundTag, "lightFx"));
            Realm.put(compoundTag, "lightFx", n);
            Nova.sync(serverPlayer);
            Realm.msg(serverPlayer, n == 1 ? "\u0110\u00e3 gi\u1ea3m h\u1ea1t trang tr\u00ed. Gi\u1eef v\u00f2ng nguy hi\u1ec3m." : "\u0110\u00e3 b\u1eadt hi\u1ec7u \u1ee9ng \u0111\u1ea7y \u0111\u1ee7.");
            string = "ten13";
        }
        if (string.startsWith("ten13spec")) {
            if (n3 < 0) {
                Realm.msg(serverPlayer, "Ch\u1ecdn nh\u00e1nh Th\u1ee9c t\u1ec9nh tr\u01b0\u1edbc.");
                Isekai.btn(serverPlayer, "Th\u1ee9c t\u1ec9nh", "tenjob");
            } else {
                if (string.matches("ten13spec[123]") && Saga.num(serverPlayer, "clear") >= 12) {
                    Realm.put(compoundTag, "tal13_" + n3, string.charAt(string.length() - 1) - 48);
                }
                Realm.msg(serverPlayer, "\u00a7b" + Myth.PATH[n3] + " \u2022 Th\u1ee9c t\u1ec9nh II \u2022 " + Saga.num(serverPlayer, "clear") + "/12 t\u1ea7ng m\u1edbi");
                Realm.msg(serverPlayer, "M\u1ed7i nh\u00e1nh l\u01b0u ri\u00eang. \u0110\u01b0\u1ee3c \u0111\u1ed5i mi\u1ec5n ph\u00ed ngo\u00e0i th\u00e1p.");
                String[] stringArray = new String[]{"Ch\u01b0a ch\u1ecdn", "\u0110\u00f2n 5 th\u00eam 14%", "Gi\u1ea3m s\u00e1t th\u01b0\u01a1ng 4%", "Chi\u00eau d\u00e0i th\u00eam 2 gi\u00e2y"};
                Realm.msg(serverPlayer, "\u0110ang d\u00f9ng \u2022 " + stringArray[Nova.talent(serverPlayer)]);
                if (Saga.num(serverPlayer, "clear") >= 12) {
                    Isekai.btn(serverPlayer, stringArray[1], "ten13spec1", stringArray[2], "ten13spec2", stringArray[3], "ten13spec3");
                }
            }
        } else if (string.startsWith("ten13forge")) {
            if (string.equals("ten13forgec") && n5 >= 2) {
                Realm.put(compoundTag, "collar13_" + n4, 1);
            }
            if (Saga.num(serverPlayer, "boss") >= 3 && string.matches("ten13forge[12]")) {
                Realm.put(compoundTag, "seal13", string.endsWith("1") ? 1 : 2);
            }
            Realm.msg(serverPlayer, "\u00a76" + Myth.PET[n4 % 6] + " \u2022 Th\u00fa b\u1eadc " + n5 + " \u2022 " + (Nova.petSpeed(serverPlayer) > 0 ? "\u0110\u00e3 \u0111eo v\u00f2ng" : "Ch\u01b0a \u0111eo v\u00f2ng"));
            Realm.msg(serverPlayer, "B\u1eadc 2 m\u1edf v\u00f2ng gi\u1ea3m h\u1ed3i 3 gi\u00e2y. \u0110\u00f2n 3 d\u00f9ng ng\u1ecdc " + Myth.PET[n4 % 3] + " \u0111\u1ec3 c\u1ed9ng h\u01b0\u1edfng c\u00f9ng v\u0169 kh\u00ed th\u00e1p.");
            if (n5 >= 2) {
                Isekai.btn(serverPlayer, "\u0110eo v\u00f2ng", "ten13forgec");
            }
            Realm.msg(serverPlayer, "3 boss m\u1edbi m\u1edf \u1ea5n cho b\u1ed9 4 m\u00f3n. \u0110ang ch\u1ecdn \u2022 " + (new String[]{"Ch\u01b0a c\u00f3", "C\u00f4ng", "Th\u1ee7"})[Realm.get(compoundTag, "seal13")]);
            if (Saga.num(serverPlayer, "boss") >= 3) {
                Isekai.btn(serverPlayer, "C\u00f4ng +3,5%", "ten13forge1", "Th\u1ee7 +3,5%", "ten13forge2");
            }
            Isekai.btn(serverPlayer, "\u0110\u1ed5i th\u00fa", "tenpet", "\u0110\u1ed5i ng\u1ecdc", "tengear");
        } else if (string.startsWith("ten13road")) {
            if (string.matches("ten13road[0123]")) {
                Realm.put(compoundTag, "way13", string.charAt(string.length() - 1) - 48);
            }
            Realm.msg(serverPlayer, "\u00a7bNh\u00e1nh ph\u1ee5 \u2022 " + (new String[]{"T\u1eaft", "Ba \u1ea5n", "Su\u1ed1i h\u1ed3i ph\u1ee5c", "Canh g\u00e1c"})[Realm.get(compoundTag, "way13")]);
            Realm.msg(serverPlayer, "Ba \u1ea5n \u2022 Qua T\u00e2y, B\u1eafc, \u0110\u00f4ng c\u00e1ch t\u00e2m h\u01a1n 4 \u00f4 theo t\u1eebng tr\u1ee5c.");
            Realm.msg(serverPlayer, "Su\u1ed1i \u2022 T\u1eeb gi\u00e2y 5 v\u1ec1 t\u00e2m. Canh g\u00e1c \u2022 Tr\u1ee5 12 gi\u00e2y v\u00e0 xong m\u1ee5c ti\u00eau ph\u1ee5 g\u1ed1c.");
            Realm.msg(serverPlayer, "Ho\u00e0n th\u00e0nh v\u00e0 th\u1eafng t\u1ea7ng m\u1edbi +2 m\u1ea3nh. N\u00e9 \u0111\u00fang 2 chi\u00eau boss +2 m\u1ea3nh khi th\u1eafng.");
            Isekai.btn(serverPlayer, "Ba \u1ea5n", "ten13road1", "Su\u1ed1i", "ten13road2", "Canh g\u00e1c", "ten13road3", "T\u1eaft", "ten13road0");
        } else if (string.startsWith("ten13trade")) {
            n = Math.floorMod(n2, 3);
            if (string.equals("ten13tradeaccept") && Realm.get(compoundTag, "paid13") < n2) {
                Realm.put(compoundTag, "contract13", n2);
                Realm.put(compoundTag, "port13", n + 1);
            }
            if (string.equals("ten13tradework") && Realm.get(compoundTag, "staff") > 0) {
                Realm.put(compoundTag, "worker13", Math.min(3, Realm.get(compoundTag, "staff")));
            }
            Realm.msg(serverPlayer, "\u00a76H\u1ee3p \u0111\u1ed3ng \u2022 " + Myth.TOWN[n] + " \u2022 +25 xu m\u1ed9t l\u1ea7n trong ng\u00e0y.");
            Realm.msg(serverPlayer, Realm.get(compoundTag, "paid13") == n2 ? "\u0110\u00e3 ho\u00e0n th\u00e0nh" : (Realm.get(compoundTag, "contract13") == n2 ? "\u0110ang nh\u1eadn \u2022 Giao \u0111\u00fang \u0111\u00edch tr\u01b0\u1edbc n\u1eeda \u0111\u00eam" : "Nh\u1eadn tr\u01b0\u1edbc khi giao. \u0110\u00edch chuy\u1ebfn theo lu\u1eadt c\u0169."));
            Realm.msg(serverPlayer, "Xu\u1ea5t ph\u00e1t t\u1eeb " + Myth.TOWN[Math.floorMod(n - 1 - Math.floorMod(n2, 2), 3)] + ". Th\u1ee3 c\u1ea3 +" + Realm.get(compoundTag, "worker13") + " v\u1eadt t\u01b0 \u1edf vi\u1ec7c \u0111\u1eddi s\u1ed1ng \u0111\u1ea7u ng\u00e0y.");
            Isekai.btn(serverPlayer, "Nh\u1eadn h\u1ee3p \u0111\u1ed3ng", "ten13tradeaccept", "Th\u01b0\u01a1ng \u0111o\u00e0n", "tenmarket", "Giao th\u1ee3 c\u1ea3", "ten13tradework", "X\u01b0\u1edfng", "tenhome");
        } else if (string.startsWith("ten13story")) {
            n = Realm.get(compoundTag, "light13");
            String[] stringArray = new String[]{"L\u1eddi g\u1ecdi \u2022 Ho\u00e0n th\u00e0nh 1 nh\u00e1nh ph\u1ee5 m\u1edbi trong th\u00e1p", "Gi\u00f3 bi\u1ec3n \u2022 Giao xong 1 h\u1ee3p \u0111\u1ed3ng", "V\u1ebft ch\u00e2n \u2022 Th\u1eafng boss sau 2 l\u1ea7n n\u00e9 \u0111\u00fang trong tr\u1eadn", "\u00c1nh s\u00e1ng \u2022 T\u00ecm \u0111\u1ee7 3 c\u00e1o tr\u00ean M\u00e2y \u0110\u00e0o", "B\u00ecnh minh \u2022 Nh\u1eadn th\u01b0\u1edfng \u0111\u1ea5u tr\u01b0\u1eddng Tam Th\u00e0nh"};
            if (n < 5 && Nova.ready(serverPlayer) && string.equals("ten13story" + n)) {
                Realm.put(compoundTag, "light13", ++n);
                Dawn.give(serverPlayer, 4 + n);
                Realm.msg(serverPlayer, "\u00a76+" + (4 + n) + " m\u1ea3nh");
            }
            if (n >= 5) {
                Realm.msg(serverPlayer, "\u00a76Lam \u2022 \u0110\u00e8n \u0111\u00e3 s\u00e1ng tr\u00ean c\u1ea3 ba th\u00e0nh. B\u1ea1n \u0111\u00e3 ho\u00e0n t\u1ea5t Thi\u00ean Quang.");
            } else {
                Realm.msg(serverPlayer, "\u00a7b" + (n + 1) + "/5 \u2022 " + stringArray[n]);
                if (Nova.ready(serverPlayer)) {
                    Isekai.btn(serverPlayer, "Nh\u1eadn v\u00e0 \u0111i ti\u1ebfp", "ten13story" + n);
                }
            }
            Isekai.btn(serverPlayer, "Nh\u00e1nh ph\u1ee5", "ten13road", "H\u1ee3p \u0111\u1ed3ng", "ten13trade", "H\u1ed9i Tr\u0103ng", "moon", "\u0110\u1ea5u tr\u01b0\u1eddng", "tenevent");
        } else if (string.startsWith("ten13hunt")) {
            boolean bl;
            CompoundTag compoundTag2 = Realm.child(Realm.of((ServerPlayer)serverPlayer).root, "myth10");
            boolean bl2 = Frontier10.ground(serverPlayer) && Math.hypot(serverPlayer.m_20185_(), serverPlayer.m_20189_() - 24.0) <= 8.0;
            boolean bl3 = bl = bl2 && Realm.get(compoundTag2, "siege") == n2 && Realm.get(compoundTag, "challenge") != n2 && Realm.get(compoundTag, "aidPay") < n2;
            if (string.equals("ten13huntjoin")) {
                if (bl && Isekai.cmd(serverPlayer, "execute if entity @e[tag=myth_chief,distance=..20] run particle minecraft:happy_villager ~ ~1 ~ 0.2 0.2 0.2 0 4 normal @s") > 0) {
                    Realm.put(compoundTag, "aidDay", n2);
                    Realm.msg(serverPlayer, "\u00a7b\u0110\u00e3 \u0111\u0103ng k\u00fd ti\u1ebfp vi\u1ec7n.");
                } else {
                    Realm.msg(serverPlayer, "C\u1ea7n c\u00f3 m\u1eb7t l\u00fac th\u1ee7 l\u0129nh c\u00f2n s\u1ed1ng v\u00e0 ch\u01b0a nh\u1eadn th\u01b0\u1edfng.");
                }
            } else if (string.equals("ten13huntpay")) {
                if (bl && Realm.get(compoundTag, "aidDay") == n2 && Isekai.cmd(serverPlayer, "execute unless entity @e[tag=myth_raid] run particle minecraft:happy_villager ~ ~1 ~ 1 1 1 0 12 normal @s") > 0) {
                    Realm.put(compoundTag, "aidPay", n2);
                    Nova.raid(serverPlayer);
                    Dawn.give(serverPlayer, 3);
                    Realm.msg(serverPlayer, "\u00a76Ti\u1ebfp vi\u1ec7n \u2022 +3 m\u1ea3nh");
                } else {
                    Realm.msg(serverPlayer, "Ph\u1ea3i \u0111\u0103ng k\u00fd tr\u01b0\u1edbc khi h\u1ea1 th\u1ee7 l\u0129nh, d\u1ecdn h\u1ebft qu\u00e1i v\u00e0 tr\u1edf l\u1ea1i \u0111\u1ea5u tr\u01b0\u1eddng.");
                }
            }
            Realm.msg(serverPlayer, "\u00a76V\u1ec7 th\u1ea7n \u2022 X 0 Z 24 t\u1ea1i Tam Th\u00e0nh. Trong 8 \u00f4 \u2022 M\u1ed7i ng\u00e0y m\u1ed9t \u0111\u1ee3t.");
            Realm.msg(serverPlayer, "Ng\u01b0\u1eddi m\u1edf \u0111\u1ee3t l\u1ea5y 6 m\u1ea3nh. Ng\u01b0\u1eddi kh\u00e1c \u0111\u0103ng k\u00fd khi th\u1ee7 l\u0129nh c\u00f2n s\u1ed1ng, d\u1ecdn s\u1ea1ch v\u00e0 nh\u1eadn 3 m\u1ea3nh trong ng\u00e0y.");
            Realm.msg(serverPlayer, "Tr\u00e1nh xa th\u1ee7 l\u0129nh khi th\u1ea5y h\u1ea1t t\u1ee5 tr\u00ean \u0111\u1ea7u \u2022 " + (new String[]{"Y\u1ebfu s\u1ee9c", "Ch\u1eadm", "Ph\u00e1t s\u00e1ng", "M\u1ecfi tay"})[Math.floorMod(n2, 4)]);
            Isekai.btn(serverPlayer, "M\u1edf \u0111\u1ee3t", "tensiege", "Qu\u00e0 ch\u1ee7 tr\u1eadn", "tenreward", "Ti\u1ebfp vi\u1ec7n", "ten13huntjoin", "Qu\u00e0 h\u1ed7 tr\u1ee3", "ten13huntpay");
        } else if (string.equals("ten13land")) {
            Realm realm = Realm.of(serverPlayer);
            CompoundTag compoundTag3 = realm.clan(serverPlayer);
            CompoundTag compoundTag4 = Realm.child(realm.root, "myth10");
            int n6 = Cycle.week(n2);
            Realm.msg(serverPlayer, "\u00a76L\u00e3nh \u0111\u1ecba \u2022 Th\u00e0nh b\u1eadc " + Realm.get(compoundTag3, "fort10") + " \u2022 C\u00f4ng hu\u00e2n " + Realm.get(compoundTag3, "hero10"));
            for (int i = 0; i < 3; ++i) {
                Realm.msg(serverPlayer, Myth.TOWN[i] + " \u2022 " + (Realm.get(compoundTag4, "flagWeek" + i) != n6 ? "C\u1edd tr\u1ed1ng" : (realm.group(serverPlayer).equals(Realm.str(compoundTag4, "flag" + i)) ? "Bang m\u00ecnh gi\u1eef" : "Bang kh\u00e1c gi\u1eef")));
            }
            Isekai.btn(serverPlayer, "Tranh c\u1edd", "tenguild", "Th\u00e0nh tr\u00ec", "tenkeep", "H\u1ed9 th\u00e0nh", "ten13team");
        } else if (string.startsWith("ten13sky")) {
            if (string.matches("ten13sky[012]")) {
                n = string.charAt(string.length() - 1) - 48;
                if (Realm.get(compoundTag, "rep" + n) >= 3 && Realm.get(compoundTag, "pledgeDay") < n2) {
                    Realm.put(compoundTag, "pledgeDay", n2);
                    Realm.put(compoundTag, "pledge13", n + 1);
                } else {
                    Realm.msg(serverPlayer, "C\u1ea7n 3 danh v\u1ecdng t\u1ea1i th\u00e0nh v\u00e0 h\u00f4m nay ch\u01b0a \u0111\u1ed5i.");
                }
            }
            Realm.msg(serverPlayer, "\u00a7b\u0110\u1ed3ng minh \u2022 " + (Saga.num(serverPlayer, "pledge13") == 0 ? "Ch\u01b0a ch\u1ecdn" : Myth.TOWN[Saga.num(serverPlayer, "pledge13") - 1]) + " \u2022 Giao h\u00e0ng t\u1ea1i th\u00e0nh \u0111\u00e3 ch\u1ecdn +1 danh v\u1ecdng m\u1ed7i ng\u00e0y.");
            Realm.msg(serverPlayer, "C\u1ea7n 3 danh v\u1ecdng t\u1ea1i th\u00e0nh. Ch\u1ecdn t\u1ed1i \u0111a m\u1ed9t l\u1ea7n m\u1ed7i ng\u00e0y.");
            Isekai.btn(serverPlayer, Myth.TOWN[0], "ten13sky0", Myth.TOWN[1], "ten13sky1", Myth.TOWN[2], "ten13sky2");
            Isekai.btn(serverPlayer, "L\u1ecbch", "tenevent", "Tam Th\u00e0nh", "tenworld", "M\u00e2y \u0110\u00e0o", "maydao");
        } else if (string.equals("ten13team") || string.equals("ten13petals")) {
            int n7;
            if (Realm.of(serverPlayer).group(serverPlayer).isBlank()) {
                Realm.msg(serverPlayer, "H\u00e3y gia nh\u1eadp bang tr\u01b0\u1edbc.");
                Isekai.btn(serverPlayer, "Bang h\u1ed9i", "tenguild");
                return;
            }
            CompoundTag compoundTag5 = Realm.of(serverPlayer).clan(serverPlayer);
            int n8 = Realm.get(compoundTag5, "relayDay") == n2 ? Realm.get(compoundTag5, "relay") : 0;
            int n9 = n7 = Realm.get(compoundTag5, "lightWeek") == Cycle.week(n2) ? Realm.get(compoundTag5, "lightWins") : 0;
            if (string.equals("ten13petals") && (n7 > 0 || Realm.get(compoundTag, "crown13") > 0)) {
                Realm.put(compoundTag, "crown13", 1);
                Realm.put(compoundTag, "laurel", Realm.get(compoundTag, "laurel") == 1 ? 0 : 1);
            }
            Realm.msg(serverPlayer, "Th\u00e0nh t\u00edch tu\u1ea7n \u2022 " + n7 + " ng\u00e0y th\u00e0nh c\u00f4ng. H\u00f4m nay " + (Realm.get(compoundTag5, "relayDay") == n2 ? Realm.get(compoundTag5, "runners") : 0) + "/5 ng\u01b0\u1eddi.");
            if (n7 > 0 || Realm.get(compoundTag, "crown13") > 0) {
                Isekai.btn(serverPlayer, Realm.get(compoundTag, "laurel") == 1 ? "T\u1eaft hoa chi\u1ebfn th\u1eafng" : "B\u1eadt hoa chi\u1ebfn th\u1eafng", "ten13petals");
            }
            Realm.msg(serverPlayer, "\u00a7bTi\u1ebfp s\u1ee9c \u2022 " + Integer.bitCount(n8) + "/3 tr\u00f2 \u2022 " + (n8 == 7 && Realm.get(compoundTag5, "relayDone") > 0 ? "\u0110\u00e3 nh\u1eadn" : "Ch\u01b0a nh\u1eadn"));
            Realm.msg(serverPlayer, "2\u20135 th\u00e0nh vi\u00ean \u0111\u1ea7u ti\u00ean c\u00f9ng g\u00f3p \u0111\u1ee7 ba d\u1ea5u H\u1ed9i Tr\u0103ng \u0111\u1ea7u ng\u00e0y \u0111\u1ec3 bang \u0111\u01b0\u1ee3c 2 c\u00f4ng hu\u00e2n.");
            Realm.msg(serverPlayer, "H\u1ed9 th\u00e0nh \u2022 Bang c\u00f3 th\u00e0nh, kh\u1edfi h\u00e0nh c\u00f9ng \u0111\u1ed3ng h\u1ed9i, xong m\u1ee5c ti\u00eau ph\u1ee5, th\u1eafng boss m\u1edbi v\u1edbi \u00edt nh\u1ea5t 2 ng\u01b0\u1eddi v\u1ec1 \u0111\u00edch. +3 m\u1ea3nh v\u00e0 +1 c\u00f4ng hu\u00e2n m\u1ed7i ng\u01b0\u1eddi m\u1ed7i ng\u00e0y.");
            Isekai.btn(serverPlayer, "Bang h\u1ed9i", "tenguild", "M\u00e2y \u0110\u00e0o", "maydao");
        } else {
            Realm.msg(serverPlayer, "\u00a7bTHI\u00caN QUANG \u2022 Ch\u01b0\u01a1ng " + Realm.get(compoundTag, "light13") + "/5 \u2022 " + (Realm.get(compoundTag, "lightFx") == 0 ? "\u0110\u1ea7y \u0111\u1ee7" : "\u00cdt h\u1ea1t"));
            Isekai.btn(serverPlayer, "N\u0103m ch\u01b0\u01a1ng", "ten13story", "Th\u1ee9c t\u1ec9nh II", "ten13spec", "\u1ea4n v\u00e0 v\u00f2ng", "ten13forge", "Nh\u00e1nh ph\u1ee5", "ten13road");
            Isekai.btn(serverPlayer, "V\u1ec7 th\u1ea7n", "ten13hunt", "L\u00e3nh \u0111\u1ecba", "ten13land", "\u0110\u1ed3ng minh", "ten13sky");
            Isekai.btn(serverPlayer, "H\u1ee3p \u0111\u1ed3ng", "ten13trade", "Ti\u1ebfp s\u1ee9c", "ten13team", "\u0110\u1ed5i hi\u1ec7u \u1ee9ng", "ten13fx", "Th\u1ea7n tho\u1ea1i", "ten");
            return;
        }
        Isekai.btn(serverPlayer, "Thi\u00ean Quang", "ten13", "Th\u1ea7n tho\u1ea1i", "ten");
    }

    static void sync(ServerPlayer serverPlayer) {
        Isekai.cmd(serverPlayer, "tag @s " + (Saga.num(serverPlayer, "lightFx") == 1 ? "add" : "remove") + " ik_light13");
    }
}

