/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package vn.isekai;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vn.isekai.Artisan;
import vn.isekai.Bazaar;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.Luck;
import vn.isekai.Myth;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Shop14;

final class Special {
    static final String[] LOOK = new String[]{"T\u1eaft", "\u0110\u00e0o r\u01a1i", "\u00c1nh sao", "Tia ch\u1edbp", "B\u1ee5i v\u00e0ng", "L\u1eeda lam", "Tuy\u1ebft"};
    static final String[] HATS = new String[]{"H\u1ed3ng \u0111\u00e0o", "Lam ng\u1ecdc", "Ho\u00e0ng kim"};
    static final int[] colors = new int[]{16680620, 2540474, 16760900};
    static final int[] type = new int[]{1, 8, 3, 7, 10, 12, 14, 9};
    static final String[] gear = new String[]{"Tr\u01b0\u1eddng ki\u1ebfm B\u00ecnh Minh", "Tr\u01b0\u1ee3ng S\u01b0\u01a1ng Lam", "Ki\u1ebfm L\u01b0u Quang", "Cung Sao B\u0103ng", "Nh\u1eabn M\u1ea1ch Sao", "D\u00e2y chuy\u1ec1n T\u0129nh T\u00e2m", "Khi\u00ean Nh\u1eadt Th\u1ef1c", "Tr\u01b0\u1ee3ng H\u1ed3ng Nguy\u1ec7t"};

    Special() {
    }

    static void menu(ServerPlayer serverPlayer2, String string) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer2);
        int n = Cycle.day();
        int n2 = Artisan.role(serverPlayer2);
        int n3 = Eternal.pet(serverPlayer2);
        Realm realm = Realm.of(serverPlayer2);
        if (string.equals("vbxjob") || string.matches("vbxgear[23]")) {
            if (n2 < 1 || n2 > 8) {
                Realm.msg(serverPlayer2, "C\u1ea7n ch\u1ecdn ngh\u1ec1 tr\u01b0\u1edbc.");
                Isekai.btn(serverPlayer2, "Ch\u1ecdn ngh\u1ec1", "nghe");
                return;
            }
            int n4 = n2 - 1;
            Realm.msg(serverPlayer2, "\u00a76" + Myth.JOB[n4] + " \u2022 " + gear[n4]);
            if (string.equals("vbxjob")) {
                Realm.msg(serverPlayer2, "Xem v\u00e0 so v\u1edbi tay ch\u00ednh. T\u1ea7ng m\u1edbi \u0111\u00e3 th\u1eafng \u2022 " + Saga.num(serverPlayer2, "clear"));
                Isekai.btn(serverPlayer2, "B\u1eadc 2 \u2022 320 xu", "vbxgear2", "B\u1eadc 3 \u2022 640 xu", "vbxgear3", "Trang b\u1ecb", "trangbi");
                return;
            }
            int n5 = string.endsWith("2") ? 2 : 3;
            int n6 = n5 == 2 ? 320 : 640;
            int n7 = n5 == 2 ? 3 : 10;
            ItemStack itemStack = Bazaar.item(type[n4], n5);
            if (itemStack == null || itemStack.m_41619_()) {
                Realm.msg(serverPlayer2, "Thi\u1ebfu mod \u0111\u1ed3 th\u00e1p.");
                return;
            }
            ItemStack itemStack2 = serverPlayer2.m_21205_();
            Realm.msg(serverPlayer2, "Mua \u2022 B\u1eadc " + n5 + " \u2022 " + Dawn.stats(itemStack));
            Realm.msg(serverPlayer2, (String)(itemStack2.m_41619_() || Dawn.tier(itemStack2) == 0 ? "C\u1ea7m \u0111\u1ed3 th\u00e1p \u0111\u1ec3 so s\u00e1nh." : "Tay ch\u00ednh \u2022 B\u1eadc " + Dawn.tier(itemStack2) + " \u2022 +" + Economy.plus(itemStack2) + " sao \u2022 " + Dawn.stats(itemStack2)));
            Shop14.ask(serverPlayer2, "C\u1ea7n " + n7 + " t\u1ea7ng m\u1edbi \u2022 " + n6 + " xu", "vbxjob", serverPlayer -> {
                int n5 = Realm.slot(serverPlayer);
                if (n5 < 0 || Saga.num(serverPlayer, "clear") < n7 || Artisan.role(serverPlayer) != n2) {
                    Realm.msg(serverPlayer, "C\u1ea7n \u0111\u00fang ngh\u1ec1, \u0111\u1ee7 t\u1ea7ng v\u00e0 \u00f4 tr\u1ed1ng.");
                    return;
                }
                if (Shop14.pay(serverPlayer, n6)) {
                    Realm.deliver(serverPlayer, n5, itemStack);
                    Realm.msg(serverPlayer, "\u0110\u00e3 nh\u1eadn " + gear[n4]);
                }
                Isekai.btn(serverPlayer, "Trang b\u1ecb", "trangbi");
            });
            return;
        }
        if (string.equals("vbxpet")) {
            Realm.msg(serverPlayer2, "\u00a7bLinh th\u00fa \u2022 " + (n3 == 12 ? "K\u1ef3 L\u00e2n" : (n3 == 13 ? "H\u1ed3 Ly" : Myth.PET[n3 % 6])) + " \u2022 G\u1eafn b\u00f3 " + Saga.num(serverPlayer2, "bond" + n3));
            Isekai.btn(serverPlayer2, "Th\u1ebb tri\u1ec7u h\u1ed3i \u2022 650 xu", "vbxsummon", "Th\u1ee9c \u0103n +2 \u2022 95 xu", "vbxfeed", "D\u00f9ng th\u1ebb", "vbcards", "V\u00f2ng", "ten13forge", "Th\u00fa c\u01b0\u1ee1i", "tenmount", "\u0110\u1ed3ng h\u00e0nh", "tenpet");
            return;
        }
        if (string.equals("vbxsummon") || string.equals("vbxfeed")) {
            boolean bl = string.endsWith("feed");
            Shop14.ask(serverPlayer2, bl ? "Th\u00fa hi\u1ec7n t\u1ea1i +2 g\u1eafn b\u00f3 \u2022 95 xu, m\u1ed9t l\u1ea7n/ng\u00e0y" : "Th\u1ebb tri\u1ec7u h\u1ed3i \u2022 650 xu", "vbxpet", serverPlayer -> {
                CompoundTag compoundTag = Shop14.bag(serverPlayer);
                if (bl && (Realm.get(compoundTag, "fed") == n || Eternal.pet(serverPlayer) != n3)) {
                    Realm.msg(serverPlayer, "\u0110\u00e3 cho \u0103n h\u00f4m nay ho\u1eb7c v\u1eeba \u0111\u1ed5i th\u00fa.");
                    return;
                }
                if (Shop14.pay(serverPlayer, bl ? 95 : 650)) {
                    if (bl) {
                        Saga.inc(Saga.bag(serverPlayer), "bond" + n3, 2);
                        Realm.put(compoundTag, "fed", n);
                    } else {
                        Shop14.add(compoundTag, "summon", 1);
                    }
                    Realm.msg(serverPlayer, "\u0110\u00e3 nh\u1eadn.");
                }
                Isekai.btn(serverPlayer, "Linh th\u00fa", "vbxpet", "D\u00f9ng th\u1ebb", "vbcards");
            });
            return;
        }
        if (string.equals("vbxstyle")) {
            Realm.msg(serverPlayer2, "\u00a7dTh\u1eddi trang \u2022 Mua h\u00e0o quang 240 xu m\u1ed9t l\u1ea7n, ch\u1ecdn l\u1ea1i mi\u1ec5n ph\u00ed. H\u1ea1t hi\u1ec7n trong th\u00e1p khi b\u1eadt hi\u1ec7u \u1ee9ng.");
            for (int i = 0; i < 7; i += 2) {
                int n8 = i + 1;
                String string2 = LOOK[i] + (i == 0 || Realm.get(compoundTag, "wear" + i) > 0 ? " \u2713" : "");
                if (n8 > 6) {
                    Isekai.btn(serverPlayer2, string2, "vbxlook" + i);
                    continue;
                }
                Isekai.btn(serverPlayer2, string2, "vbxlook" + i, LOOK[n8] + (Realm.get(compoundTag, "wear" + n8) > 0 ? " \u2713" : ""), "vbxlook" + n8);
            }
            Realm.msg(serverPlayer2, "M\u0169 da nhu\u1ed9m \u2022 90 xu / chi\u1ebfc");
            Isekai.btn(serverPlayer2, HATS[0], "vbxhat0", HATS[1], "vbxhat1", HATS[2], "vbxhat2");
            return;
        }
        if (string.matches("vbxhat[0-2]")) {
            int n9 = string.charAt(6) - 48;
            Shop14.ask(serverPlayer2, "M\u0169 " + HATS[n9] + " \u2022 90 xu", "vbxstyle", serverPlayer -> {
                int n2 = Realm.slot(serverPlayer);
                if (n2 < 0) {
                    Realm.msg(serverPlayer, "C\u1ea7n 1 \u00f4 tr\u1ed1ng.");
                    return;
                }
                ItemStack itemStack = new ItemStack((ItemLike)Economy.item("minecraft:leather_helmet"), 1);
                if (itemStack.m_41619_()) {
                    return;
                }
                CompoundTag compoundTag = new CompoundTag();
                Realm.put(compoundTag, "color", colors[n9]);
                itemStack.m_41784_().m_128365_("display", (Tag)compoundTag);
                if (Shop14.pay(serverPlayer, 90)) {
                    Realm.deliver(serverPlayer, n2, itemStack);
                    Realm.msg(serverPlayer, "\u0110\u00e3 nh\u1eadn m\u0169.");
                }
                Isekai.btn(serverPlayer, "Th\u1eddi trang", "vbxstyle");
            });
            return;
        }
        if (string.matches("vbxlook[0-6]")) {
            int n10 = string.charAt(7) - 48;
            if (n10 == 0 || Realm.get(compoundTag, "wear" + n10) > 0) {
                Realm.put(compoundTag, "look", n10);
                Realm.msg(serverPlayer2, "H\u00e0o quang \u2022 " + LOOK[n10]);
                Isekai.btn(serverPlayer2, "\u0110\u1ed5i", "vbxstyle");
            } else {
                Shop14.ask(serverPlayer2, "M\u1edf " + LOOK[n10] + " \u2022 240 xu", "vbxstyle", serverPlayer -> {
                    CompoundTag compoundTag = Shop14.bag(serverPlayer);
                    if (Realm.get(compoundTag, "wear" + n10) == 0 && Shop14.pay(serverPlayer, 240)) {
                        Realm.put(compoundTag, "wear" + n10, 1);
                        Realm.put(compoundTag, "look", n10);
                        Realm.msg(serverPlayer, "\u0110\u00e3 b\u1eadt " + LOOK[n10]);
                    }
                    Isekai.btn(serverPlayer, "\u0110\u1ed5i", "vbxstyle");
                });
            }
            return;
        }
        if (string.equals("vbxguild") || string.equals("vbxclan")) {
            String string3 = realm.group(serverPlayer2);
            if (string3.isBlank()) {
                Realm.msg(serverPlayer2, "C\u1ea7n gia nh\u1eadp bang.");
                Isekai.btn(serverPlayer2, "Bang", "tenguild");
                return;
            }
            int n11 = Realm.get(realm.clan(serverPlayer2), "fort10");
            Realm.msg(serverPlayer2, "Bang \u2022 Th\u00e0nh b\u1eadc " + n11 + " \u2022 M\u1ed7i ng\u01b0\u1eddi m\u1ed9t l\u01b0\u1ee3t m\u1ed7i tu\u1ea7n, d\u00f9ng xu c\u00e1 nh\u00e2n.");
            int n12 = Cycle.week(n);
            if (string.equals("vbxguild")) {
                Isekai.btn(serverPlayer2, "\u0110\u1ed5i 150 xu l\u1ea5y r\u01b0\u01a1ng b\u1ea1c", "vbxclan", "H\u1ed9 th\u00e0nh", "ten13team");
            } else {
                Shop14.ask(serverPlayer2, "R\u01b0\u01a1ng b\u1ea1c \u2022 C\u1ea7n th\u00e0nh b\u1eadc 1 \u2022 150 xu", "vbxguild", serverPlayer -> {
                    CompoundTag compoundTag = Shop14.bag(serverPlayer);
                    Realm realm = Realm.of(serverPlayer);
                    if (!string3.equals(realm.group((ServerPlayer)serverPlayer)) || Realm.get(realm.clan((ServerPlayer)serverPlayer), "fort10") < 1 || Realm.get(compoundTag, "clanWeek") == n12) {
                        Realm.msg(serverPlayer, "\u0110\u00e3 nh\u1eadn ho\u1eb7c ch\u01b0a \u0111\u1ee7 \u0111i\u1ec1u ki\u1ec7n.");
                        return;
                    }
                    if (Shop14.pay(serverPlayer, 150)) {
                        Realm.put(compoundTag, "clanWeek", n12);
                        Shop14.add(compoundTag, "silver", 1);
                    }
                    Isekai.btn(serverPlayer, "Kho", "vbbag");
                });
            }
            return;
        }
        if (string.startsWith("vbxboss")) {
            Realm.msg(serverPlayer2, "\u00a76\u0110\u1ed5i huy hi\u1ec7u boss \u2022 C\u00f2n " + Realm.get(compoundTag, "boss") + " \u2022 M\u1ed7i boss t\u1ea7ng m\u1edbi +1");
            if (string.matches("vbxboss[012]")) {
                int n13 = string.charAt(7) - 48;
                int n14 = (new int[]{2, 5, 12})[n13];
                String string4 = (new String[]{"skill", "silver", "tier6"})[n13];
                Shop14.ask(serverPlayer2, "\u0110\u1ed5i " + n14 + " huy hi\u1ec7u \u2022 " + (new String[]{"Th\u1ebb k\u1ef9 n\u0103ng", "R\u01b0\u01a1ng b\u1ea1c", "Th\u1ebb b\u1eadc 6"})[n13], "vbxboss", serverPlayer -> {
                    CompoundTag compoundTag = Shop14.bag(serverPlayer);
                    if (Realm.get(compoundTag, "boss") < n14) {
                        Realm.msg(serverPlayer, "Thi\u1ebfu huy hi\u1ec7u.");
                        return;
                    }
                    Shop14.add(compoundTag, "boss", -n14);
                    Shop14.add(compoundTag, string4, 1);
                    Realm.msg(serverPlayer, "\u0110\u1ed5i th\u00e0nh c\u00f4ng.");
                    Isekai.btn(serverPlayer, "Kho", "vbbag");
                });
            } else {
                Isekai.btn(serverPlayer2, "K\u1ef9 n\u0103ng \u2022 2", "vbxboss0", "B\u1ea1c \u2022 5", "vbxboss1", "B\u1eadc 6 \u2022 12", "vbxboss2");
            }
            return;
        }
        if (string.startsWith("vbxevent")) {
            int n15 = Math.floorMod(n, 4);
            String string5 = (new String[]{"gold", "skill", "armor", "silver"})[n15];
            String string6 = Myth.EVENT[n15] + " \u2022 " + (new String[]{"V\u00e9 cao c\u1ea5p", "Th\u1ebb k\u1ef9 n\u0103ng", "Th\u1ebb trang b\u1ecb", "R\u01b0\u01a1ng b\u1ea1c"})[n15] + " \u2022 140 xu";
            Realm.msg(serverPlayer2, "M\u1ed9t l\u1ea7n m\u1ed7i ng\u00e0y \u2022 " + string6);
            if (string.equals("vbxeventbuy")) {
                Shop14.ask(serverPlayer2, string6, "vbxevent", serverPlayer -> {
                    if (Realm.get(Shop14.bag(serverPlayer), "eventDay") == n) {
                        Realm.msg(serverPlayer, "H\u00f4m nay \u0111\u00e3 mua.");
                        return;
                    }
                    if (Shop14.pay(serverPlayer, 140)) {
                        Shop14.add(Shop14.bag(serverPlayer), string5, 1);
                        Realm.put(Shop14.bag(serverPlayer), "eventDay", n);
                    }
                    Isekai.btn(serverPlayer, "Kho", "vbbag");
                });
            } else {
                Isekai.btn(serverPlayer2, "\u0110\u1ed5i \u01b0u \u0111\u00e3i", "vbxeventbuy", "L\u1ecbch", "tenevent");
            }
            return;
        }
        if (string.startsWith("vbxwand")) {
            CompoundTag compoundTag2 = Realm.child(realm.root, "wander14");
            if (Realm.get(compoundTag2, "date") != n) {
                Realm.put(compoundTag2, "date", n);
                Realm.put(compoundTag2, "city", Luck.rng.nextInt(3));
                Realm.put(compoundTag2, "item", Luck.rng.nextInt(3));
                realm.m_77762_();
            }
            int n16 = Realm.get(compoundTag2, "city");
            int n17 = Realm.get(compoundTag2, "item");
            int n18 = (n16 - 1) * 64;
            String string7 = (new String[]{"R\u01b0\u01a1ng g\u1ed7", "Th\u1ebb k\u1ef9 n\u0103ng", "V\u00e9 cao c\u1ea5p"})[n17];
            Realm.msg(serverPlayer2, "Th\u01b0\u01a1ng nh\u00e2n b\u00ed \u1ea9n \u2022 " + Myth.TOWN[n16] + " \u2022 X " + n18 + " Z 4 \u2022 " + string7 + " gi\u00e1 65 xu, m\u1ed9t l\u1ea7n/ng\u00e0y.");
            if (Frontier10.city(serverPlayer2) != n16) {
                Isekai.btn(serverPlayer2, "Tam Th\u00e0nh", "tenworld");
                return;
            }
            if (!Special.near(serverPlayer2, n18)) {
                Isekai.cmd(serverPlayer2, "execute positioned " + n18 + " 64 4 unless entity @e[tag=vb_mystic,distance=..2] run summon minecraft:wandering_trader ~ ~ ~ {Attributes:[{Name:\"minecraft:generic.movement_speed\",Base:0.0d}],Invulnerable:1b,DespawnDelay:1800,Tags:[\"vb_mystic\"],CustomName:'{\"text\":\"V\u1ea1n B\u1ea3o \u2022 Kh\u00e1ch l\u1eef h\u00e0nh\"}',CustomNameVisible:1b}");
                Realm.msg(serverPlayer2, "\u0110\u1ee9ng trong 5 \u00f4 quanh th\u01b0\u01a1ng nh\u00e2n r\u1ed3i m\u1edf l\u1ea1i m\u1ee5c n\u00e0y.");
                Isekai.btn(serverPlayer2, "G\u1eb7p kh\u00e1ch", "vbxwand");
                return;
            }
            if (string.equals("vbxwandbuy")) {
                Shop14.ask(serverPlayer2, string7 + " \u2022 65 xu", "vbxwand", serverPlayer -> {
                    if (!Special.near(serverPlayer, n18) || Realm.get(Shop14.bag(serverPlayer), "mystery") == n) {
                        Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i ho\u1eb7c r\u1eddi qu\u1ea7y.");
                        return;
                    }
                    if (Shop14.pay(serverPlayer, 65)) {
                        Shop14.add(Shop14.bag(serverPlayer), (new String[]{"wood", "skill", "gold"})[n17], 1);
                        Realm.put(Shop14.bag(serverPlayer), "mystery", n);
                    }
                    Isekai.btn(serverPlayer, "Kho", "vbbag");
                });
            } else {
                Isekai.btn(serverPlayer2, "\u0110\u1ed5i h\u00f4m nay", "vbxwandbuy");
            }
            return;
        }
        if (string.startsWith("vbxstall")) {
            Realm.msg(serverPlayer2, "Gian t\u1ea1i \u0111i\u1ec1n trang \u2022 D\u00f9ng kho k\u00fd g\u1eedi chung, v\u1eabn gi\u1edbi h\u1ea1n 1 m\u00f3n. M\u1edf qu\u1ea7y 250 xu, \u0111\u1ed5i m\u00e0u mi\u1ec5n ph\u00ed. Gh\u00e9 l\u1ea1i \u0111i\u1ec1n trang \u0111\u1ec3 c\u1eadp nh\u1eadt.");
            if (string.matches("vbxstall[1-3]")) {
                int n19 = string.charAt(8) - 48;
                Shop14.ask(serverPlayer2, "D\u1ef1ng qu\u1ea7y \u2022 " + (Realm.get(compoundTag, "stall") == 0 ? 250 : 0) + " xu", "vbxstall", serverPlayer -> {
                    CompoundTag compoundTag = Shop14.bag(serverPlayer);
                    if (Realm.get(compoundTag, "stall") == 0 && !Shop14.pay(serverPlayer, 250)) {
                        return;
                    }
                    Realm.put(compoundTag, "stall", n19);
                    Realm.msg(serverPlayer, "\u0110\u00e3 ch\u1ecdn m\u1eabu. Gh\u00e9 \u0111i\u1ec1n trang \u0111\u1ec3 d\u1ef1ng qu\u1ea7y ph\u00eda \u0111\u00f4ng nam.");
                    Isekai.btn(serverPlayer, "\u0110i\u1ec1n trang", "tencourt", "\u0110\u0103ng m\u00f3n", "zm");
                });
            } else {
                Isekai.btn(serverPlayer2, "M\u00e1i \u0111\u00e0o", "vbxstall1", "M\u00e1i lam", "vbxstall2", "M\u00e1i v\u00e0ng", "vbxstall3");
                Isekai.btn(serverPlayer2, "\u0110\u0103ng b\u00e1n", "zm", "\u0110i\u1ec1n trang", "tencourt");
            }
            return;
        }
        Realm.msg(serverPlayer2, "\u00a76V\u1ea1n B\u1ea3o \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer2).coin()) + " xu \u2022 M\u1edf Alt+V > C\u1eeda h\u00e0ng \u0111\u1ec3 g\u00f5 t\u00ean v\u00e0 ch\u1ecdn l\u00f4.");
        Isekai.btn(serverPlayer2, "VQMM", "vqmm", "T\u00fai th\u1ebb", "vbcards", "R\u01b0\u01a1ng", "vbboxes", "Ch\u1ee3 \u0111en", "night");
        Isekai.btn(serverPlayer2, "Ngh\u1ec1", "vbxjob", "Linh th\u00fa", "vbxpet", "Th\u1eddi trang", "vbxstyle", "Bang h\u1ed9i", "vbxguild");
        Isekai.btn(serverPlayer2, "Boss", "vbxboss", "S\u1ef1 ki\u1ec7n", "vbxevent", "Kh\u00e1ch b\u00ed \u1ea9n", "vbxwand", "Gian ri\u00eang", "vbxstall");
        Isekai.btn(serverPlayer2, "R\u00e8n", "scgear", "Ch\u1ee3 & v\u00ed", "scmoney", "Th\u1ebf gi\u1edbi", "sctravel", "C\u1eeda h\u00e0ng c\u0169", "shop");
    }

    static boolean near(ServerPlayer serverPlayer, int n) {
        return Frontier10.ground(serverPlayer) && Math.hypot(serverPlayer.m_20185_() - (double)n, serverPlayer.m_20189_() - 4.0) <= 5.0 && Isekai.cmd(serverPlayer, "execute positioned " + n + " 64 4 if entity @e[tag=vb_mystic,distance=..2] run particle minecraft:happy_villager ~ ~2 ~ .2 .2 .2 0 2 normal @s") > 0;
    }
}

