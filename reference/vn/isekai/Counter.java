/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Bazaar;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Exchange;
import vn.isekai.Expedition;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Rift;
import vn.isekai.Season;
import vn.isekai.Stage;

final class Counter {
    static final String[] GROUP = new String[]{"V\u1eadt t\u01b0 & c\u1ed5ng", "Th\u00e1m hi\u1ec3m", "Nguy\u00ean li\u1ec7u hi\u1ebfm", "Ch\u1ee3 M\u00e2y \u0110\u00e0o", "H\u00e0nh trang", "B\u1ea3o v\u1eadt"};
    static final String[] DETAIL = new String[]{"M\u1ea3nh t\u00edm, t\u00ean, b\u1ed9 c\u1ed5ng", "Th\u1ee9c \u0103n, s\u00e1ch, ng\u1ecdc", "Netherite, v\u1ecf, v\u1eadt t\u1ed5", "Mua t\u1ea1i \u0111\u1ea3o ph\u00eda nam", "\u0110u\u1ed1c, y\u00ean, h\u1ed9p Ender", "\u0110inh ba, sao Nether"};
    static final String[] USE = new String[]{"D\u00f9ng trong ch\u1ebf t\u1ea1o v\u00e0 c\u00e1c c\u00f4ng th\u1ee9c c\u1ea7n th\u1ea1ch anh t\u00edm.", "D\u00f9ng l\u00e0m \u0111\u1ea1n khi mang cung.", "H\u1ed3i ph\u1ee5c v\u00e0 nh\u1eadn l\u1edbp m\u00e1u h\u1ea5p th\u1ee5.", "D\u00f9ng v\u1edbi b\u1ec7 s\u1ea1c v\u00e0 c\u1ed5ng m\u00ea cung.", "S\u1ea1c ch\u00eca tr\u01b0\u1edbc khi m\u1edf m\u00ea cung.", "K\u00e8m 2 kh\u1ed1i c\u1ed5ng v\u00e0 9 g\u1ea1ch \u0111\u00e1. Chu\u1ea9n b\u1ecb 3 \u00f4 t\u00fai.", "D\u00f9ng \u0111\u1ec3 trang b\u1ecb ph\u00e9p c\u1ee7a Iron\u2019s Spells.", "Th\u1ee9c \u0103n cho nhi\u1ec1u \u0111\u1ee3t leo th\u00e1p.", "Th\u1ee9c \u0103n c\u00f3 \u0111\u1ed9 b\u00e3o h\u00f2a cao.", "N\u00e9m \u0111\u1ec3 d\u1ecbch chuy\u1ec3n. C\u00f3 th\u1ec3 m\u1ea5t m\u00e1u khi \u0111\u00e1p.", "N\u00e9m xu\u1ed1ng \u0111\u1ea5t \u0111\u1ec3 l\u1ea5y kinh nghi\u1ec7m.", "D\u00f9ng ch\u1ebf t\u1ea1o c\u00f4ng c\u1ee5 ho\u1eb7c gi\u00e1p.", "Nhi\u00ean li\u1ec7u pha thu\u1ed1c v\u00e0 nguy\u00ean li\u1ec7u M\u1eaft Ender.", "S\u1eeda c\u00e1nh Elytra ho\u1eb7c pha thu\u1ed1c r\u01a1i ch\u1eadm.", "D\u00f9ng t\u0103ng t\u1ed1c khi bay v\u1edbi Elytra.", "C\u1ea7n 4 m\u1ea3nh v\u00e0 4 v\u00e0ng \u0111\u1ec3 ch\u1ebf t\u1ea1o m\u1ed9t th\u1ecfi.", "Hai v\u1ecf v\u00e0 m\u1ed9t r\u01b0\u01a1ng \u0111\u1ec3 l\u00e0m h\u1ed9p Shulker.", "C\u1ea7m \u1edf tay ch\u00ednh ho\u1eb7c tay ph\u1ee5 \u0111\u1ec3 c\u1ee9u m\u1ea1ng.", "Chi\u1ebfu s\u00e1ng d\u01b0\u1edbi n\u01b0\u1edbc v\u00e0 trong nh\u00e0.", "Tr\u1ed3ng tr\u00ean \u0111\u1ea5t c\u00f3 \u0111\u1ee7 \u00e1nh s\u00e1ng.", "Trang tr\u00ed m\u1eb7t \u0111\u1ea5t ho\u1eb7c ch\u1ebf thu\u1ed1c nhu\u1ed9m h\u1ed3ng.", "Treo ho\u1eb7c \u0111\u1eb7t tr\u00ean kh\u1ed1i \u0111\u1ec3 chi\u1ebfu s\u00e1ng.", "Th\u1ee9c \u0103n d\u00f9ng ngay.", "D\u00f9ng tr\u01b0\u1edbc tr\u1eadn kh\u00f3 \u0111\u1ec3 t\u0103ng kh\u1ea3 n\u0103ng s\u1ed1ng s\u00f3t.", "Soi \u0111\u01b0\u1eddng v\u00e0 \u0111\u00e1nh d\u1ea5u trong hang.", "Gi\u1eef ho\u1eb7c d\u1eaft sinh v\u1eadt ph\u00f9 h\u1ee3p.", "\u0110\u1eb7t t\u00ean tr\u00ean \u0111e tr\u01b0\u1edbc khi d\u00f9ng l\u00ean sinh v\u1eadt.", "Trang b\u1ecb cho th\u00fa c\u01b0\u1ee1i t\u01b0\u01a1ng th\u00edch.", "Kho c\u00e1 nh\u00e2n. C\u1ea7n Ch\u1ea1m l\u1ee5a \u0111\u1ec3 thu l\u1ea1i r\u01b0\u01a1ng.", "H\u00fat n\u01b0\u1edbc quanh v\u1ecb tr\u00ed \u0111\u1eb7t.", "K\u1ebft h\u1ee3p v\u1edbi 8 v\u1ecf \u1ed1c \u0111\u1ec3 l\u00e0m \u1ed1ng d\u1eabn.", "D\u00f9ng c\u1eadn chi\u1ebfn ho\u1eb7c ph\u00f3ng \u0111i. Nh\u1edb nh\u1eb7t l\u1ea1i.", "K\u1ebft h\u1ee3p v\u1edbi ng\u1ecdc bi\u1ec3n s\u00e2u \u0111\u1ec3 l\u00e0m \u1ed1ng d\u1eabn.", "D\u00f2 ph\u00e1o \u0111\u00e0i ho\u1eb7c k\u00edch ho\u1ea1t c\u1ed5ng End.", "Nguy\u00ean li\u1ec7u ch\u1ebf t\u1ea1o \u0111\u00e8n hi\u1ec7u.", "Pha thu\u1ed1c k\u00e9o d\u00e0i t\u1eeb thu\u1ed1c n\u00e9m."};

    Counter() {
    }

    static String funds(ServerPlayer serverPlayer) {
        return Journey.fmt(Isekai.book((Player)serverPlayer).coin()) + " xu";
    }

    static String price(ServerPlayer serverPlayer, int n) {
        int n2;
        Economy.Offer offer = Economy.STORE[n];
        String string = n2 + " xu" + ((n2 = Economy.price(n)) < offer.price() ? " \u2193" : "");
        if (Isekai.val((Player)serverPlayer, "floor") < offer.gate() && Isekai.book((Player)serverPlayer).best().compareTo(BigInteger.valueOf(offer.gate())) < 0) {
            return string + " \u00b7 c\u1ea7n T" + offer.gate();
        }
        if (n / 6 == 3 && !Economy.market(serverPlayer)) {
            return string + " \u00b7 \u0111\u1ebfn ch\u1ee3";
        }
        BigInteger bigInteger = BigInteger.valueOf(n2).subtract(Isekai.book((Player)serverPlayer).coin());
        if (bigInteger.signum() > 0) {
            return string + " \u00b7 thi\u1ebfu " + String.valueOf(bigInteger);
        }
        if (Isekai.freeSlots(serverPlayer) < (n == 5 ? 3 : 1)) {
            return string + " \u00b7 thi\u1ebfu \u00f4";
        }
        return string + " \u00b7 \u0111\u1ee7 xu";
    }

    static String card(String string, String string2) {
        return string + "  \u2022  " + string2;
    }

    static void root(ServerPlayer serverPlayer) {
        Isekai.say(serverPlayer, "V\u00ed " + Counter.funds(serverPlayer) + "  |  Ch\u1ecdn m\u1ee5c \u0111\u1ec3 xem, ch\u01b0a tr\u1eeb xu");
        int n = Math.floorMod(Economy.day(), Economy.STORE.length);
        Isekai.btn(serverPlayer, Counter.card("Mua v\u1eadt ph\u1ea9m", "6 qu\u1ea7y, 36 m\u1eb7t h\u00e0ng"), "scbuy", Counter.card("B\u00e1n n\u00f4ng s\u1ea3n", "C\u00f2n " + Math.max(0, 12 - Economy.sold(serverPlayer)) + " l\u00f4 h\u00f4m nay"), "farm", Counter.card("\u0110ang gi\u1ea3m 20%", Economy.STORE[n].name() + " \u00b7 " + Economy.price(n) + " xu"), "buy" + n, Counter.card("R\u00e8n & n\u00e2ng c\u1ea5p", "Tinh l\u1ef1c, \u0111\u1ed3, t\u00e0i n\u0103ng"), "scgear", Counter.card("Ch\u1ee3 & ng\u00e2n h\u00e0ng", "K\u00fd g\u1eedi, ch\u1ee3 \u0111en, v\u00ed"), "scmoney", Counter.card("Th\u1ebf gi\u1edbi & nhi\u1ec7m v\u1ee5", "H\u1ea3i \u0110\u0103ng, tu\u1ea7n, \u0111\u1ea3o"), "sctravel");
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        if (string.isEmpty()) {
            return false;
        }
        boolean bl = string.matches("tab[0-5]");
        boolean bl2 = string.equals("farm");
        if (!(bl || bl2 || Set.of("shop", "scbuy", "scgear", "scmoney", "sctravel", "scmap").contains(string))) {
            if (string.matches("buy([0-9]|[12][0-9]|3[0-5])") && Isekai.val((Player)serverPlayer, "inside") == 0) {
                int n = Integer.parseInt(string.substring(3));
                Economy.Offer offer = Economy.STORE[n];
                Isekai.say(serverPlayer, "\u00a76" + offer.name() + " \u00d7" + offer.qty() + "   \u2022   V\u00ed " + Counter.funds(serverPlayer));
                Isekai.say(serverPlayer, USE[n]);
                Isekai.say(serverPlayer, "Gi\u00e1 g\u1ed1c " + offer.price() + " xu \u00b7 H\u00f4m nay " + Counter.price(serverPlayer, n));
                if (n / 6 == 3 && !Economy.market(serverPlayer)) {
                    Isekai.say(serverPlayer, "Tr\u00ean \u0111\u1ea3o, \u0111\u1ebfn X t\u1eeb -10 \u0111\u1ebfn 10, Y 285\u2013292, Z 30\u201349.");
                }
                if (Isekai.book((Player)serverPlayer).coin().compareTo(BigInteger.valueOf(Economy.price(n))) >= 0) {
                    Isekai.say(serverPlayer, "Sau mua c\u00f2n " + Journey.fmt(Isekai.book((Player)serverPlayer).coin().subtract(BigInteger.valueOf(Economy.price(n)))) + " xu. X\u00e1c nh\u1eadn trong 30 gi\u00e2y.");
                }
            } else if (string.matches("sell[0-7]") && Isekai.val((Player)serverPlayer, "inside") == 0) {
                int n = string.charAt(4) - 48;
                Economy.Offer offer = Economy.FARM[n];
                int n2 = Season.sale(serverPlayer, Economy.reward(n));
                Isekai.say(serverPlayer, "B\u00e1n " + offer.qty() + " " + offer.name() + " th\u01b0\u1eddng. V\u00ed s\u1ebd c\u00f3 " + Journey.fmt(Isekai.book((Player)serverPlayer).coin().add(BigInteger.valueOf(n2))) + " xu.");
                Isekai.say(serverPlayer, "X\u00e1c nh\u1eadn trong 30 gi\u00e2y. M\u1ed7i l\u1ea7n b\u00e1n \u0111\u00fang 1 l\u00f4.");
            }
            return false;
        }
        Realm.pending.remove(serverPlayer);
        Constellation.quotes.remove(serverPlayer);
        Exchange.orders.remove(serverPlayer);
        Exchange.listing.remove(serverPlayer);
        Dawn.holds.remove(serverPlayer);
        Bazaar.pending.remove(serverPlayer);
        Economy.pending.remove(serverPlayer);
        if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "Ra ngo\u00e0i th\u00e1p \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n \u0111\u1ec3 m\u1edf m\u1ee5c n\u00e0y.");
            return true;
        }
        if (bl) {
            int n = string.charAt(3) - 48;
            Isekai.say(serverPlayer, GROUP[n] + "  |  V\u00ed " + Counter.funds(serverPlayer) + "  |  Ch\u1ecdn m\u00f3n \u0111\u1ec3 xem");
            for (int i = n * 6; i < n * 6 + 6; ++i) {
                Economy.Offer offer = Economy.STORE[i];
                Isekai.btn(serverPlayer, Counter.card(offer.name() + " \u00d7" + offer.qty(), Counter.price(serverPlayer, i)), "buy" + i);
            }
        } else if (bl2) {
            Isekai.say(serverPlayer, "C\u00f2n " + Math.max(0, 12 - Economy.sold(serverPlayer)) + "/12 l\u00f4 \u00b7 Gi\u00e1 cho c\u1ea3 l\u00f4 \u00b7 Ch\u1ec9 h\u00e0ng th\u01b0\u1eddng");
            for (int i = 0; i < 8; ++i) {
                Economy.Offer offer = Economy.FARM[i];
                int n = 0;
                for (ItemStack itemStack : serverPlayer.m_150109_().f_35974_) {
                    if (itemStack.m_41720_() != Economy.item(offer.key()) || itemStack.m_41783_() != null) continue;
                    n += itemStack.m_41613_();
                }
                Isekai.btn(serverPlayer, Counter.card(offer.name() + " \u00d7" + offer.qty(), "+" + Season.sale(serverPlayer, Economy.reward(i)) + " xu \u00b7 c\u00f3 " + n + "/" + offer.qty()), "sell" + i);
            }
        } else {
            switch (string) {
                case "shop": {
                    Counter.root(serverPlayer);
                    break;
                }
                case "scbuy": {
                    Isekai.say(serverPlayer, "V\u00ed " + Counter.funds(serverPlayer) + "  |  Ch\u1ecdn qu\u1ea7y \u00b7 Gi\u00e1 \u0111\u1ed5i l\u00fac 0h Vi\u1ec7t Nam");
                    for (int i = 0; i < 6; ++i) {
                        Isekai.btn(serverPlayer, Counter.card(GROUP[i], DETAIL[i]), "tab" + i);
                    }
                    break;
                }
                case "scgear": {
                    Isekai.say(serverPlayer, "N\u00e2ng nh\u00e2n v\u1eadt \u00b7 Xem chi ph\u00ed tr\u01b0\u1edbc khi x\u00e1c nh\u1eadn");
                    Isekai.btn(serverPlayer, Counter.card("R\u00e8n sao", "\u0110\u1eb7t \u0111\u1ed3 \u1edf tay ch\u00ednh"), "polish", Counter.card("Tinh l\u1ef1c", "\u0110ang \u1edf +" + Economy.rank(serverPlayer) + "/5"), "master", Counter.card("T\u00e0i n\u0103ng", "Ph\u00e2n \u0111i\u1ec3m nh\u00e2n v\u1eadt"), "hero", Counter.card("X\u01b0\u1edfng tinh th\u1ea1ch", "Ch\u1ebf t\u1ea1o v\u00e0 n\u00e2ng \u0111\u1ed3"), "atelier", Counter.card("Trang b\u1ecb", "Xem \u0111\u1ed3 v\u00e0 ch\u1ec9 s\u1ed1"), "trangbi", Counter.card("T\u1ee7 c\u00e1 nh\u00e2n", "Qu\u1ea3n l\u00fd v\u1eadt ph\u1ea9m"), "vault", Counter.card("Tinh l\u1ed9", "Ch\u00f2m sao v\u00e0 \u0111\u00fac m\u1eabu"), "az", Counter.card("Di s\u1ea3n", "\u0110i\u1ec3m theo k\u1ef7 l\u1ee5c"), "zxlegacy");
                    break;
                }
                case "scmoney": {
                    Isekai.say(serverPlayer, "V\u00ed " + Counter.funds(serverPlayer) + " \u00b7 D\u00f9ng xu trong v\u00ed khi mua h\u00e0ng");
                    Isekai.btn(serverPlayer, Counter.card("Ng\u00e2n h\u00e0ng", "G\u1eedi ho\u1eb7c r\u00fat xu"), "zbank", Counter.card("Ch\u1ee3 k\u00fd g\u1eedi", "Giao d\u1ecbch v\u1edbi ng\u01b0\u1eddi ch\u01a1i"), "zm", Counter.card("Ch\u1ee3 \u0111en", "Xem t\u1ef7 l\u1ec7 tr\u01b0\u1edbc khi l\u1eadt"), "night", Counter.card("Nh\u1eadt k\u00fd", "Tra giao d\u1ecbch \u0111\u00e3 l\u00e0m"), "ledger", Counter.card("Ch\u1ee3 ng\u01b0\u1eddi ch\u01a1i", "\u0110\u1ea5u gi\u00e1 t\u1ea1i ch\u1ee3 \u0111\u1ea3o"), "fair", Counter.card("\u0110\u1ebfn ch\u1ee3 \u0111\u1ea3o", "\u0110i t\u1edbi ch\u1ee3 \u0110\u00e8n Hoa"), "chomay");
                    break;
                }
                case "sctravel": {
                    Isekai.say(serverPlayer, "Ho\u1ea1t \u0111\u1ed9ng \u00b7 Ch\u1ecdn n\u01a1i mu\u1ed1n \u0111\u1ebfn");
                    Isekai.btn(serverPlayer, Counter.card("Th\u1ebf gi\u1edbi", "Bang, s\u1ef1 ki\u1ec7n, x\u1ebfp h\u1ea1ng"), "zhome", Counter.card("H\u1ea3i \u0110\u0103ng", "Chuy\u1ebfn \u0111i, \u0111\u00e8n v\u00e0 t\u00e0u"), "zq", Counter.card("Tu\u1ea7n & chuy\u00ean m\u00f4n", "M\u1ee5c ti\u00eau tu\u1ea7n"), "weekly", Counter.card("\u0110\u1ea3o M\u00e2y \u0110\u00e0o", "D\u1ecbch chuy\u1ec3n v\u00e0 ch\u1ee3 \u0111\u1ea3o"), "maydao", Counter.card("B\u00ed c\u1ea3nh", "Ch\u1ecdn \u0111\u01b0\u1eddng tr\u01b0\u1edbc boss"), "zxrift", Counter.card("V\u0129nh H\u1eb1ng", "Ngh\u1ec1, th\u00fa, di s\u1ea3n"), "zx", Counter.card("Nh\u1eadt tr\u00ecnh", "Theo d\u00f5i ti\u1ebfn \u0111\u1ed9"), "zxday", Counter.card("Xem tr\u01b0\u1edbc t\u1ea7ng", "\u0110\u1ecba h\u00ecnh v\u00e0 qu\u00e1i"), "scmap");
                    break;
                }
                case "scmap": {
                    Stage stage = new Stage(Isekai.book((Player)serverPlayer).next(), false, false);
                    Isekai.say(serverPlayer, "\u00a76T\u1ea7ng k\u1ebf ti\u1ebfp " + Journey.fmt(stage.depth) + " \u00b7 " + (stage.boss ? "C\u00f3 boss" : "\u0110\u1ee3t th\u01b0\u1eddng"));
                    Expedition.brief(serverPlayer, stage);
                    Isekai.say(serverPlayer, "S\u00e2n " + Stage.LAYOUT[stage.layout] + " \u00b7 " + Stage.CONDITIONS[stage.condition]);
                    if (stage.boss) {
                        Isekai.say(serverPlayer, "Boss \u00b7 " + Rift.title(stage));
                    }
                    Isekai.btn(serverPlayer, "Ch\u1ecdn b\u00ed c\u1ea3nh", "zxrift", "Th\u1ebf gi\u1edbi", "zhome", "C\u1eeda h\u00e0ng", "shop");
                }
            }
        }
        return true;
    }
}

