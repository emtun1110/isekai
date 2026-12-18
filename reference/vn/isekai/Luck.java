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

import java.security.SecureRandom;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Bazaar;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Shop14;

final class Luck {
    static final Random rng = new SecureRandom();
    static final String[] key = new String[]{"ticket", "gold", "summon", "armor", "skill", "wood", "silver", "star"};
    static final String[] name = new String[]{"V\u00e9 th\u01b0\u1eddng", "V\u00e9 cao c\u1ea5p", "Th\u1ebb tri\u1ec7u h\u1ed3i", "Th\u1ebb trang b\u1ecb", "Th\u1ebb k\u1ef9 n\u0103ng", "R\u01b0\u01a1ng g\u1ed7", "R\u01b0\u01a1ng b\u1ea1c", "R\u01b0\u01a1ng sao"};
    static final String[] wheel = new String[]{"40 xu", "6 m\u1ea3nh", "R\u01b0\u01a1ng g\u1ed7", "Th\u1ebb k\u1ef9 n\u0103ng", "Th\u1ebb tri\u1ec7u h\u1ed3i", "Th\u1ebb trang b\u1ecb", "R\u01b0\u01a1ng b\u1ea1c", "R\u01b0\u01a1ng sao"};
    static final int[][] weights = new int[][]{{30, 23, 18, 12, 8, 5, 3, 1}, {5, 7, 10, 18, 20, 20, 14, 6}};
    static final int[] guarantee = new int[]{20, 8};
    static final String[] loot = new String[]{"80 xu", "12 m\u1ea3nh", "V\u00e9 cao c\u1ea5p", "Th\u1ebb k\u1ef9 n\u0103ng", "Th\u1ebb tri\u1ec7u h\u1ed3i", "Th\u1ebb trang b\u1ecb", "Th\u1ebb trang b\u1ecb b\u1eadc 6", "Th\u1ebb trang b\u1ecb b\u1eadc 8"};
    static final int[][] crates = new int[][]{{40, 30, 8, 10, 6, 5, 1, 0}, {15, 22, 20, 12, 12, 12, 6, 1}, {0, 0, 20, 10, 10, 25, 25, 10}};
    static final String[] grant = new String[]{"", "", "gold", "skill", "summon", "armor", "tier6", "tier8"};
    static final int[] gears = new int[]{30, 25, 19, 12, 8, 4, 2};

    Luck() {
    }

    static int pick(int[] nArray, int n) {
        for (int i = 0; i < nArray.length; ++i) {
            if ((n -= nArray[i]) >= 0) continue;
            return i;
        }
        throw new IllegalArgumentException();
    }

    static int draw(int n, int n2, int n3) {
        return n2 >= guarantee[n] - 1 ? 5 + Luck.pick(new int[]{50, 35, 15}, n3) : Luck.pick(weights[n], n3);
    }

    static int spin(CompoundTag compoundTag, int n, int n2) {
        String string = "loss" + n;
        if (Realm.get(compoundTag, key[n]) < 1) {
            return -1;
        }
        int n3 = Luck.draw(n, Realm.get(compoundTag, string), n2);
        Shop14.add(compoundTag, key[n], -1);
        Realm.put(compoundTag, string, n3 >= 5 ? 0 : Realm.get(compoundTag, string) + 1);
        Shop14.add(compoundTag, "total", 1);
        int n4 = Realm.get(compoundTag, "total") % 30;
        if (n4 == 5) {
            Shop14.add(compoundTag, "wood", 1);
        }
        if (n4 == 10) {
            Shop14.add(compoundTag, "gold", 1);
        }
        if (n4 == 20) {
            Shop14.add(compoundTag, "silver", 1);
        }
        if (n4 == 0) {
            Shop14.add(compoundTag, "star", 1);
        }
        if (n3 >= 2) {
            Shop14.add(compoundTag, (new String[]{"", "", "wood", "skill", "summon", "armor", "silver", "star"})[n3], 1);
        }
        Realm.put(compoundTag, "last", n3 + 1);
        return n3;
    }

    static String bonus(int n) {
        return switch (n % 30) {
            case 5 -> " + R\u01b0\u01a1ng g\u1ed7";
            case 10 -> " + V\u00e9 cao c\u1ea5p";
            case 20 -> " + R\u01b0\u01a1ng b\u1ea1c";
            case 0 -> " + R\u01b0\u01a1ng sao";
            default -> "";
        };
    }

    static void log(ServerPlayer serverPlayer, String string, boolean bl) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        int n = Realm.get(compoundTag, "history");
        Realm.put(compoundTag, "event" + n, string);
        Realm.put(compoundTag, "history", (n + 1) % 24);
        Dawn.record(serverPlayer, string);
        Isekai.cmd(serverPlayer, "playsound minecraft:" + (bl ? "ui.toast.challenge_complete" : "entity.experience_orb.pickup") + " player @s ~ ~ ~ 0.65 1.12");
        if (bl) {
            Isekai.cmd(serverPlayer, "tellraw @a [{\"text\":\"\u2726 V\u1ea1n B\u1ea3o \u2022 \",\"color\":\"gold\"},{\"selector\":\"@s\"},{\"text\":\" \u2022 " + string + "\",\"color\":\"aqua\"}]");
            Isekai.cmd(serverPlayer, "particle minecraft:end_rod ~ ~1 ~ .5 .6 .5 .05 32 normal @s");
        }
    }

    static void panel(ServerPlayer serverPlayer, int n, int n2) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        int n3 = Realm.get(compoundTag, "total");
        if (n >= 0) {
            Realm.msg(serverPlayer, "VB14#" + n + "#" + n3 + "#" + wheel[n] + Luck.bonus(n3));
        } else {
            Realm.msg(serverPlayer, "VB14#8#" + n3 + "#V\u00d2NG QUAY MAY M\u1eaeN");
        }
        Realm.msg(serverPlayer, "Th\u01b0\u1eddng " + Realm.get(compoundTag, "ticket") + " \u2022 Cao c\u1ea5p " + Realm.get(compoundTag, "gold"));
        Realm.msg(serverPlayer, "B\u1ea3o \u0111\u1ea3m sau t\u1ed1i \u0111a " + (20 - Realm.get(compoundTag, "loss0")) + " / " + (8 - Realm.get(compoundTag, "loss1")) + " l\u01b0\u1ee3t");
        Realm.msg(serverPlayer, "Ti\u1ebfn \u0111\u1ed9 " + n3 % 30 + "/30 \u2022 M\u1ed1c 5, 10, 20, 30");
        Isekai.btn(serverPlayer, "Quay th\u01b0\u1eddng", "vbspin0", "Cao c\u1ea5p", "vbspin1", "T\u1ef7 l\u1ec7", "vbchance", "Nh\u1eadn v\u00e9", "vbticket", "Kho qu\u00e0", "vbbag", "L\u1ecbch s\u1eed", "vbh0");
    }

    static void odds(ServerPlayer serverPlayer) {
        Realm.msg(serverPlayer, "\u00a76T\u1ef7 l\u1ec7 % \u2022 Th\u01b0\u1eddng / Cao c\u1ea5p");
        for (int i = 0; i < 8; ++i) {
            Realm.msg(serverPlayer, wheel[i] + " \u2022 " + weights[0][i] + "% / " + weights[1][i] + "%");
        }
        Realm.msg(serverPlayer, "Sau 19 / 7 l\u1ea7n ch\u01b0a ra 3 m\u00f3n cu\u1ed1i, l\u1ea7n t\u1edbi ch\u1ec9 c\u00f3 ba m\u00f3n \u0111\u00f3 theo t\u1ef7 l\u1ec7 50 / 35 / 15%. Tr\u00fang \u0111\u1eb7t l\u1ea1i ri\u00eang t\u1eebng v\u00f2ng.");
        Realm.msg(serverPlayer, "C\u1ed9ng d\u1ed3n 30 l\u01b0\u1ee3t \u2022 M\u1ed1c 5 nh\u1eadn g\u1ed7, 10 nh\u1eadn v\u00e9 cao, 20 nh\u1eadn b\u1ea1c, 30 nh\u1eadn sao. T\u1ef1 nh\u1eadn r\u1ed3i l\u1eb7p.");
        Isekai.btn(serverPlayer, "VQMM", "vqmm", "R\u01b0\u01a1ng", "vbboxes");
    }

    static void inventory(ServerPlayer serverPlayer) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        Realm.msg(serverPlayer, "\u00a76T\u00fai th\u1ebb v\u00e0 r\u01b0\u01a1ng \u2022 L\u01b0u theo nh\u00e2n v\u1eadt");
        for (int i = 0; i < 8; i += 2) {
            Realm.msg(serverPlayer, name[i] + " " + Realm.get(compoundTag, key[i]) + " \u2022 " + name[i + 1] + " " + Realm.get(compoundTag, key[i + 1]));
        }
        Realm.msg(serverPlayer, "Th\u1ebb b\u1eadc 6 \u2022 " + Realm.get(compoundTag, "tier6") + "    B\u1eadc 8 \u2022 " + Realm.get(compoundTag, "tier8"));
        Isekai.btn(serverPlayer, "D\u00f9ng th\u1ebb", "vbcards", "M\u1edf r\u01b0\u01a1ng", "vbboxes", "VQMM", "vqmm", "L\u1ecbch s\u1eed", "vbh0");
    }

    static void menu(ServerPlayer serverPlayer2, String string) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer2);
        if (string.equals("vqmm")) {
            Luck.panel(serverPlayer2, -1, 0);
            return;
        }
        if (string.equals("vbchance")) {
            Luck.odds(serverPlayer2);
            return;
        }
        if (string.equals("vbbag")) {
            Luck.inventory(serverPlayer2);
            return;
        }
        if (string.matches("vbh[0-3]")) {
            int n = string.charAt(3) - 48;
            Realm.msg(serverPlayer2, "\u00a76L\u1ecbch s\u1eed nh\u1eadn qu\u00e0 \u2022 " + (n + 1) + "/4 \u2022 T\u1ed5ng " + Realm.get(compoundTag, "total") + " l\u01b0\u1ee3t quay");
            for (int i = n * 6; i < n * 6 + 6; ++i) {
                String string2 = Realm.str(compoundTag, "event" + Math.floorMod(Realm.get(compoundTag, "history") - 1 - i, 24));
                if (string2.isEmpty()) continue;
                Realm.msg(serverPlayer2, i + 1 + "  " + string2);
            }
            Isekai.btn(serverPlayer2, "Ti\u1ebfp", "vbh" + (n + 1) % 4, "VQMM", "vqmm", "Kho qu\u00e0", "vbbag");
            return;
        }
        if (string.equals("vbticket")) {
            Realm.msg(serverPlayer2, "\u00a76V\u00e9 th\u01b0\u1eddng " + Realm.get(compoundTag, "ticket") + " \u2022 V\u00e9 cao " + Realm.get(compoundTag, "gold") + " \u2022 V\u00ed " + String.valueOf(Isekai.book((Player)serverPlayer2).coin()) + " xu");
            Realm.msg(serverPlayer2, "M\u1ed7i ng\u00e0y 1 v\u00e9 mi\u1ec5n ph\u00ed. Th\u1eafng 3 t\u1ea7ng m\u1edbi nh\u1eadn 1 v\u00e9. Boss m\u1edbi \u0111\u1ea7u ng\u00e0y th\u00eam 1 v\u00e9 cao.");
            Isekai.btn(serverPlayer2, Realm.get(compoundTag, "free") == Cycle.day() ? "\u0110\u00e3 nh\u1eadn" : "Nh\u1eadn v\u00e9 ng\u00e0y", "vbfree", "100 xu / v\u00e9", "vbtk0", "350 xu / v\u00e9 cao", "vbtk1", "VQMM", "vqmm");
            return;
        }
        if (string.equals("vbfree")) {
            if (Realm.get(compoundTag, "free") < Cycle.day()) {
                Realm.put(compoundTag, "free", Cycle.day());
                Shop14.add(compoundTag, "ticket", 1);
                Realm.msg(serverPlayer2, "+1 v\u00e9 th\u01b0\u1eddng");
            } else {
                Realm.msg(serverPlayer2, "H\u00f4m nay \u0111\u00e3 nh\u1eadn.");
            }
            Isekai.btn(serverPlayer2, "Quay ngay", "vqmm");
            return;
        }
        if (string.matches("vbtk[01]")) {
            int n = string.endsWith("0") ? 0 : 1;
            int n2 = n == 0 ? 100 : 350;
            Shop14.ask(serverPlayer2, name[n] + " \u2022 " + n2 + " xu", "vbticket", serverPlayer -> {
                if (Shop14.pay(serverPlayer, n2)) {
                    Shop14.add(Shop14.bag(serverPlayer), key[n], 1);
                    Realm.msg(serverPlayer, "+1 " + name[n]);
                }
                Isekai.btn(serverPlayer, "V\u00e9", "vbticket", "Quay", "vqmm");
            });
            return;
        }
        if (string.matches("vbspin[01]")) {
            int n;
            int n3 = n = string.endsWith("0") ? 0 : 1;
            if (Realm.get(compoundTag, key[n]) <= 0) {
                Realm.msg(serverPlayer2, "H\u1ebft " + name[n]);
                Isekai.btn(serverPlayer2, "Nh\u1eadn v\u00e9", "vbticket", "Tr\u1edf v\u1ec1", "vqmm");
                return;
            }
            Shop14.ask(serverPlayer2, "Quay 1 l\u1ea7n \u2022 D\u00f9ng 1 " + name[n] + " \u2022 C\u00f2n " + Realm.get(compoundTag, key[n]), "vqmm", serverPlayer -> {
                int n2 = Luck.spin(Shop14.bag(serverPlayer), n, rng.nextInt(100));
                if (n2 < 0) {
                    Realm.msg(serverPlayer, "H\u1ebft v\u00e9.");
                    return;
                }
                if (n2 == 0) {
                    Realm.credit(serverPlayer, 40);
                }
                if (n2 == 1) {
                    Dawn.give(serverPlayer, 6);
                }
                int n3 = Realm.get(Shop14.bag(serverPlayer), "total");
                Luck.log(serverPlayer, "#" + n3 + (n == 0 ? " th\u01b0\u1eddng \u2022 " : " cao \u2022 ") + wheel[n2] + Luck.bonus(n3), n2 >= 5);
                Luck.panel(serverPlayer, n2, n);
            });
            return;
        }
        if (string.equals("vbboxes")) {
            Realm.msg(serverPlayer2, "\u00a76M\u1edf m\u1ed9t r\u01b0\u01a1ng \u2022 g\u1ed7 / b\u1ea1c / sao");
            for (int i = 0; i < 8; ++i) {
                Realm.msg(serverPlayer2, loot[i] + " \u2022 " + crates[0][i] + " / " + crates[1][i] + " / " + crates[2][i] + " %");
            }
            Isekai.btn(serverPlayer2, "G\u1ed7 " + Realm.get(compoundTag, "wood"), "vbopen0", "B\u1ea1c " + Realm.get(compoundTag, "silver"), "vbopen1", "Sao " + Realm.get(compoundTag, "star"), "vbopen2", "Kho qu\u00e0", "vbbag");
            return;
        }
        if (string.matches("vbopen[0-2]")) {
            int n = string.charAt(6) - 48;
            Shop14.ask(serverPlayer2, "M\u1edf 1 " + name[5 + n], "vbboxes", serverPlayer -> {
                CompoundTag compoundTag = Shop14.bag(serverPlayer);
                if (Realm.get(compoundTag, key[5 + n]) < 1) {
                    Realm.msg(serverPlayer, "Kh\u00f4ng c\u00f2n r\u01b0\u01a1ng n\u00e0y.");
                    Isekai.btn(serverPlayer, "VQMM", "vqmm");
                    return;
                }
                int n2 = Luck.pick(crates[n], rng.nextInt(100));
                Shop14.add(compoundTag, key[5 + n], -1);
                if (n2 == 0) {
                    Realm.credit(serverPlayer, 80);
                } else if (n2 == 1) {
                    Dawn.give(serverPlayer, 12);
                } else {
                    Shop14.add(compoundTag, grant[n2], 1);
                }
                String string = name[5 + n] + " \u2022 " + loot[n2];
                Luck.log(serverPlayer, string, n2 >= 6);
                Realm.msg(serverPlayer, "\u00a76" + string);
                Isekai.btn(serverPlayer, "R\u01b0\u01a1ng", "vbboxes", "D\u00f9ng th\u1ebb", "vbcards", "Kho", "vbbag");
            });
            return;
        }
        if (string.equals("vbcards")) {
            Realm.msg(serverPlayer2, "\u00a76Tri\u1ec7u h\u1ed3i \u2022 Ch\u1ecdn m\u1ed9t th\u00fa hi\u1ebfm. \u0110\u00e3 c\u00f3 th\u00fa th\u00ec c\u1ed9ng 3 g\u1eafn b\u00f3.");
            Realm.msg(serverPlayer2, "K\u1ef9 n\u0103ng \u2022 N\u1ea1p 1 l\u1ea7n, v\u00e0o t\u1ea7ng m\u1edbi k\u1ebf ti\u1ebfp l\u1ea5y 4 n\u0103ng l\u01b0\u1ee3ng v\u00e0 s\u1ee9c m\u1ea1nh 8 gi\u00e2y. \u0110ang ch\u1edd " + Realm.get(compoundTag, "charge"));
            Realm.msg(serverPlayer2, "Trang b\u1ecb \u2022 Ng\u1eabu nhi\u00ean 1 trong 15 m\u1eabu th\u00e1p. B\u1eadc 1\u20137 \u2022 30/25/19/12/8/4/2%.");
            Realm.msg(serverPlayer2, "Th\u1ebb ch\u1ec9 \u0111\u1ecbnh b\u1eadc 6 v\u00e0 8 gi\u1eef \u0111\u00fang b\u1eadc. C\u1ea7n m\u1ed9t \u00f4 tr\u1ed1ng.");
            Isekai.btn(serverPlayer2, "K\u1ef3 L\u00e2n", "vbuse0", "H\u1ed3 Ly", "vbuse1", "K\u1ef9 n\u0103ng", "vbuse2");
            Isekai.btn(serverPlayer2, "Trang b\u1ecb", "vbuse3", "B\u1eadc 6", "vbuse4", "B\u1eadc 8", "vbuse5", "Xem kho", "vbbag");
            return;
        }
        if (string.matches("vbuse[0-5]")) {
            int n = string.charAt(5) - 48;
            String string3 = (new String[]{"summon", "summon", "skill", "armor", "tier6", "tier8"})[n];
            Shop14.ask(serverPlayer2, "D\u00f9ng 1 th\u1ebb \u2022 " + (new String[]{"K\u1ef3 L\u00e2n", "H\u1ed3 Ly", "K\u1ef9 n\u0103ng", "Trang b\u1ecb", "B\u1eadc 6", "B\u1eadc 8"})[n] + " \u2022 C\u00f2n " + Realm.get(compoundTag, string3), "vbcards", serverPlayer -> Luck.use(serverPlayer, n, string3));
            return;
        }
        Luck.inventory(serverPlayer2);
    }

    static void use(ServerPlayer serverPlayer, int n, String string) {
        Object object;
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        if (Realm.get(compoundTag, string) < 1) {
            Realm.msg(serverPlayer, "Thi\u1ebfu th\u1ebb.");
            Isekai.btn(serverPlayer, "Kho", "vbbag");
            return;
        }
        if (n < 2) {
            boolean bl;
            int n2 = Isekai.val((Player)serverPlayer, "v7rare");
            boolean bl2 = bl = (n2 & 1 << n) != 0;
            if (bl) {
                Saga.inc(Saga.bag(serverPlayer), "bond" + (12 + n), 3);
            }
            Isekai.set((Player)serverPlayer, "v7rare", n2 | 1 << n);
            Isekai.set((Player)serverPlayer, "v7pet", 12 + n);
            Realm.put(Saga.bag(serverPlayer), "hideSpirit", 0);
            object = (n == 0 ? "K\u1ef3 L\u00e2n Tinh V\u00e2n" : "H\u1ed3 Ly Nguy\u1ec7t") + (bl ? " +3 g\u1eafn b\u00f3" : " \u2022 \u0110\u00e3 tri\u1ec7u h\u1ed3i");
        } else if (n == 2) {
            if (Realm.get(compoundTag, "charge") > 0) {
                Realm.msg(serverPlayer, "\u0110\u00e3 n\u1ea1p. Gi\u1eef l\u1ea1i th\u1ebb.");
                Isekai.btn(serverPlayer, "Kho", "vbbag");
                return;
            }
            Realm.put(compoundTag, "charge", 1);
            object = "\u0110\u00e3 n\u1ea1p cho t\u1ea7ng m\u1edbi ti\u1ebfp theo";
        } else {
            int n3 = n == 3 ? Luck.pick(gears, rng.nextInt(100)) + 1 : (n == 4 ? 6 : 8);
            int n4 = Realm.slot(serverPlayer);
            if (n4 < 0) {
                Realm.msg(serverPlayer, "T\u00fai \u0111\u1ea7y. Gi\u1eef nguy\u00ean th\u1ebb.");
                Isekai.btn(serverPlayer, "Kho", "vbbag");
                return;
            }
            ItemStack itemStack = Bazaar.item(1 + rng.nextInt(15), n3);
            if (itemStack == null || itemStack.m_41619_()) {
                Realm.msg(serverPlayer, "Ch\u01b0a c\u1ea5p \u0111\u01b0\u1ee3c \u0111\u1ed3, gi\u1eef nguy\u00ean th\u1ebb.");
                return;
            }
            Realm.deliver(serverPlayer, n4, itemStack);
            object = "\u0110\u00e3 nh\u1eadn trang b\u1ecb b\u1eadc " + n3;
        }
        Shop14.add(compoundTag, string, -1);
        Realm.msg(serverPlayer, "\u00a7b" + (String)object);
        Luck.log(serverPlayer, (String)object, n >= 5);
        Isekai.btn(serverPlayer, "Kho qu\u00e0", "vbbag", "Trang b\u1ecb", "trangbi");
    }
}

