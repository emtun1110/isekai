/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vn.isekai.Bazaar;
import vn.isekai.Capacity;
import vn.isekai.Catalog;
import vn.isekai.Combat;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Exchange;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.Luck;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Special;
import vn.isekai.Uses;

final class Shop14 {
    static final Map<ServerPlayer, Quote> quotes = new WeakHashMap<ServerPlayer, Quote>();

    Shop14() {
    }

    static CompoundTag bag(ServerPlayer serverPlayer) {
        return Realm.child(Isekai.data((Player)serverPlayer), "vanbao14");
    }

    static void add(CompoundTag compoundTag, String string, int n) {
        Saga.inc(compoundTag, string, n);
    }

    static boolean pay(ServerPlayer serverPlayer, int n) {
        if (n > 0 && Realm.spend(serverPlayer, n)) {
            Realm.log(serverPlayer, "V\u1ea1n B\u1ea3o \u2212" + n + " xu");
            return true;
        }
        Realm.msg(serverPlayer, "Thi\u1ebfu xu trong v\u00ed.");
        return false;
    }

    static void ask(ServerPlayer serverPlayer, String string, String string2, Consumer<ServerPlayer> consumer) {
        String string3 = "vbok" + UUID.randomUUID().toString().replace("-", "");
        quotes.put(serverPlayer, new Quote(string3, System.nanoTime() + 30000000000L, Cycle.day(), consumer));
        Realm.msg(serverPlayer, "\u00a76" + string);
        Realm.msg(serverPlayer, "X\u00e1c nh\u1eadn trong 30 gi\u00e2y \u2022 V\u00ed " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
        Isekai.btn(serverPlayer, "X\u00e1c nh\u1eadn", string3, "H\u1ee7y", string2);
    }

    static void earned(ServerPlayer serverPlayer, boolean bl) {
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        if (Saga.num(serverPlayer, "clear") % 3 == 0) {
            Shop14.add(compoundTag, "ticket", 1);
            Realm.msg(serverPlayer, "\u00a7bV\u1ea1n B\u1ea3o \u2022 +1 v\u00e9 th\u01b0\u1eddng");
        }
        if (!bl) {
            return;
        }
        Shop14.add(compoundTag, "boss", 1);
        Realm.msg(serverPlayer, "\u00a76+1 huy hi\u1ec7u boss");
        if (Realm.get(compoundTag, "goldDay") < Cycle.day()) {
            Realm.put(compoundTag, "goldDay", Cycle.day());
            Shop14.add(compoundTag, "gold", 1);
            Realm.msg(serverPlayer, "\u00a76+1 v\u00e9 cao c\u1ea5p");
        }
    }

    static void power(ServerPlayer serverPlayer, Combat.Fighter fighter, Combat.Cast cast, boolean bl) {
        int n;
        CompoundTag compoundTag = Shop14.bag(serverPlayer);
        if (cast.age == 1 && !bl && Realm.get(compoundTag, "charge") > 0) {
            Realm.put(compoundTag, "charge", 0);
            fighter.energy = Math.min(10, fighter.energy + 4);
            Isekai.fx(serverPlayer, "strength", 8, 0);
            Isekai.bar(serverPlayer, "\u00a7dTh\u1ebb k\u1ef9 n\u0103ng \u2022 +4 n\u0103ng l\u01b0\u1ee3ng");
        }
        if ((n = Realm.get(compoundTag, "look")) > 0 && n <= 6 && cast.age % 4 == 1 && cast.left == 0 && Saga.num(serverPlayer, "lightFx") == 0) {
            Isekai.cmd(serverPlayer, "particle minecraft:" + (new String[]{"cherry_leaves", "end_rod", "electric_spark", "wax_on", "soul_fire_flame", "snowflake"})[n - 1] + " ~ ~1 ~ 0.35 0.6 0.35 0.01 9 normal @a[distance=..16,tag=!ik_light13]");
        }
    }

    static int volume(CompoundTag compoundTag, int n) {
        if (Realm.get(compoundTag, "date") != n) {
            return 0;
        }
        return Realm.get(compoundTag, "value") - 15;
    }

    static void update(CompoundTag compoundTag, Catalog.Goods goods, int n, int n2) {
        if (goods.id() < 36) {
            return;
        }
        int n3 = Math.max(-15, Math.min(15, Shop14.volume(compoundTag, n) + n2));
        Realm.put(compoundTag, "date", n);
        Realm.put(compoundTag, "value", n3 + 15);
        int n4 = Math.floorMod(n, 7);
        Realm.put(compoundTag, "day" + n4, n);
        Realm.put(compoundTag, "price" + n4, Catalog.cost(goods, n, n3));
    }

    static int past(CompoundTag compoundTag, Catalog.Goods goods, int n) {
        int n2 = Math.floorMod(n, 7);
        return goods.id() < 36 ? Catalog.daily(goods, n) : (Realm.get(compoundTag, "day" + n2) == n ? Realm.get(compoundTag, "price" + n2) : goods.price());
    }

    static CompoundTag flow(ServerPlayer serverPlayer, Catalog.Goods goods) {
        return Realm.child(Realm.of((ServerPlayer)serverPlayer).root, "vb14_" + goods.id());
    }

    static int price(ServerPlayer serverPlayer, Catalog.Goods goods) {
        return Catalog.cost(goods, Cycle.day(), Shop14.volume(Shop14.flow(serverPlayer, goods), Cycle.day()));
    }

    static boolean canBuy(ServerPlayer serverPlayer, Catalog.Goods goods) {
        if (goods.group() == 3 && !Economy.market(serverPlayer)) {
            Realm.msg(serverPlayer, "\u0110\u1ebfn ch\u1ee3 \u0110\u00e8n Hoa tr\u00ean M\u00e2y \u0110\u00e0o.");
            Isekai.btn(serverPlayer, "B\u1ebfn M\u00e2y \u0110\u00e0o", "maydao");
            return false;
        }
        if (Isekai.val((Player)serverPlayer, "floor") < goods.gate() && Isekai.book((Player)serverPlayer).best().compareTo(BigInteger.valueOf(goods.gate())) < 0) {
            Realm.msg(serverPlayer, "C\u1ea7n \u0111\u1ea1t t\u1ea7ng " + goods.gate() + ".");
            return false;
        }
        return true;
    }

    static void detail(ServerPlayer serverPlayer, Catalog.Goods goods) {
        Realm.msg(serverPlayer, "\u00a7b" + goods.name() + " \u00d7" + goods.count() + " \u2022 " + Catalog.GROUP[goods.group()]);
        Realm.msg(serverPlayer, Uses.tip(goods));
        int n = Shop14.price(serverPlayer, goods);
        Realm.msg(serverPlayer, "Gi\u00e1 " + n + " xu / l\u00f4 \u2022 V\u00ed " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
        Realm.msg(serverPlayer, (String)(goods.gate() == 0 ? "Kh\u00f4ng y\u00eau c\u1ea7u t\u1ea7ng" : "C\u1ea7n \u0111\u1ea1t t\u1ea7ng " + goods.gate()) + " \u2022 " + (String)(goods.sell() > 0 ? "B\u00e1n l\u1ea1i " + goods.sell() + " xu / l\u00f4" : "Kh\u00f4ng thu mua"));
        Realm.msg(serverPlayer, "M\u00e3 v\u1eadt ph\u1ea9m \u2022 " + goods.key());
        Realm.msg(serverPlayer, goods.id() < 36 ? "Gi\u00e1 ni\u00eam y\u1ebft \u2022 \u01afu \u0111\u00e3i \u0111\u1ed5i theo ng\u00e0y" : "Gi\u00e1 to\u00e0n th\u1ebf gi\u1edbi dao \u0111\u1ed9ng \u00b115% trong ng\u00e0y.");
        if (goods.id() == 5) {
            Realm.msg(serverPlayer, "K\u00e8m 2 kh\u1ed1i c\u1ed5ng v\u00e0 9 g\u1ea1ch \u0111\u00e1 m\u1ed7i b\u1ed9.");
        }
        if (goods.group() == 3) {
            Realm.msg(serverPlayer, "C\u1ea7n \u0111\u1ee9ng \u1edf ch\u1ee3 \u0110\u00e8n Hoa.");
        }
        String string = "vbb" + goods.id() + "_";
        Capacity.buttons(serverPlayer, new String[]{"Mua \u00d71", string + "1", "\u00d75", string + "5", "\u00d710", string + "10", "\u00d764", string + "64"}, goods);
        if (goods.sell() > 0) {
            Isekai.btn(serverPlayer, "B\u00e1n 1 l\u00f4 \u2022 +" + goods.sell() + " xu", "vbs" + goods.id() + "_1", "B\u00e1n 5 l\u00f4", "vbs" + goods.id() + "_5", "B\u00e1n 10 l\u00f4", "vbs" + goods.id() + "_10");
        }
        Isekai.btn(serverPlayer, "Gi\u00e1 7 ng\u00e0y", "vbp" + goods.id(), "Ch\u1ee3 & v\u00ed", "scmoney", "V\u1ea1n B\u1ea3o", "vb");
    }

    static boolean store(List<ItemStack> list, String string, int n) {
        Item item = Economy.item(string);
        if (item == null) {
            return false;
        }
        ItemStack itemStack = new ItemStack((ItemLike)item, 1);
        if (itemStack.m_41619_() || itemStack.m_41741_() < 1) {
            return false;
        }
        while (n > 0) {
            if (list.size() >= 36) {
                return false;
            }
            int n2 = Math.min(itemStack.m_41741_(), n);
            list.add(new ItemStack((ItemLike)item, n2));
            n -= n2;
        }
        return true;
    }

    static boolean fits(ServerPlayer serverPlayer, List<ItemStack> list) {
        if (Isekai.freeSlots(serverPlayer) < list.size()) {
            Realm.msg(serverPlayer, "C\u1ea7n " + list.size() + " \u00f4 tr\u1ed1ng trong t\u00fai ch\u00ednh.");
            return false;
        }
        return true;
    }

    static void trade(ServerPlayer serverPlayer, Catalog.Goods goods, int n, boolean bl, int n2) {
        int n3 = Cycle.day();
        int n4 = goods.count() * n;
        int n5 = n * n2;
        if (!List.of(Integer.valueOf(1), Integer.valueOf(5), Integer.valueOf(10), Integer.valueOf(64)).contains(n) || !Realm.ready7(serverPlayer)) {
            return;
        }
        if (bl) {
            int n6;
            if (n2 != goods.sell() || n2 < 1) {
                return;
            }
            CompoundTag compoundTag = Shop14.bag(serverPlayer);
            int n7 = n6 = Realm.get(compoundTag, "saleDay") == n3 ? Realm.get(compoundTag, "sales") : 0;
            if (n6 + n > 24) {
                Realm.msg(serverPlayer, "Thu mua m\u1edf r\u1ed9ng c\u00f2n " + (24 - n6) + "/24 l\u00f4 h\u00f4m nay.");
                return;
            }
            Item item = Economy.item(goods.key());
            Inventory inventory = serverPlayer.m_150109_();
            int n8 = 0;
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            for (ItemStack itemStack : inventory.f_35974_) {
                if (itemStack.m_41619_() || itemStack.m_41720_() != item || itemStack.m_41783_() != null) continue;
                n8 += itemStack.m_41613_();
                arrayList.add(itemStack);
            }
            if (n8 < n4) {
                Realm.msg(serverPlayer, "H\u00e0ng th\u01b0\u1eddng trong t\u00fai \u2022 " + n8 + "/" + n4);
                return;
            }
            for (ItemStack itemStack : arrayList) {
                int n9 = Math.min(n4, itemStack.m_41613_());
                itemStack.m_41774_(n9);
                if ((n4 -= n9) != 0) continue;
                break;
            }
            inventory.m_6596_();
            Realm.credit(serverPlayer, n5);
            Realm.put(compoundTag, "saleDay", n3);
            Realm.put(compoundTag, "sales", n6 + n);
            Realm.log(serverPlayer, "B\u00e1n " + goods.name() + " +" + n5 + " xu");
        } else {
            if (!Shop14.canBuy(serverPlayer, goods)) {
                return;
            }
            if (Shop14.price(serverPlayer, goods) != n2) {
                Realm.msg(serverPlayer, "Gi\u00e1 \u0111\u00e3 thay \u0111\u1ed5i. Xem l\u1ea1i tr\u01b0\u1edbc khi mua.");
                Shop14.detail(serverPlayer, goods);
                return;
            }
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            if (!(Shop14.store(arrayList, goods.key(), n4) && (goods.id() != 5 || Shop14.store(arrayList, "dimdungeons:block_gilded_portal", 2 * n) && Shop14.store(arrayList, "minecraft:stone_bricks", 9 * n)))) {
                Realm.msg(serverPlayer, "V\u01b0\u1ee3t 36 \u00f4 ho\u1eb7c thi\u1ebfu v\u1eadt ph\u1ea9m. Th\u1eed l\u00f4 nh\u1ecf h\u01a1n.");
                return;
            }
            if (!Shop14.fits(serverPlayer, arrayList) || !Shop14.pay(serverPlayer, n5)) {
                return;
            }
            for (ItemStack itemStack : arrayList) {
                Realm.deliver(serverPlayer, Realm.slot(serverPlayer), itemStack);
            }
        }
        Shop14.update(Shop14.flow(serverPlayer, goods), goods, n3, bl ? -n : n);
        Realm.of(serverPlayer).m_77762_();
        Realm.msg(serverPlayer, "\u00a7a" + (bl ? "\u0110\u00e3 b\u00e1n " : "\u0110\u00e3 mua ") + goods.name() + " \u00d7" + goods.count() * n + " \u2022 " + n5 + " xu");
        Isekai.btn(serverPlayer, "Xem l\u1ea1i", "vbi" + goods.id(), "V\u1ea1n B\u1ea3o", "vb");
    }

    static boolean route(ServerPlayer serverPlayer2, String string) {
        Quote quote = quotes.remove(serverPlayer2);
        if (!string.startsWith("vb") && !string.equals("vqmm")) {
            return false;
        }
        Frontier10.offers.remove(serverPlayer2);
        Realm.pending.remove(serverPlayer2);
        Economy.pending.remove(serverPlayer2);
        Bazaar.pending.remove(serverPlayer2);
        Dawn.holds.remove(serverPlayer2);
        Exchange.orders.remove(serverPlayer2);
        Exchange.listing.remove(serverPlayer2);
        if (Eternal.held(serverPlayer2) || !Realm.ready7(serverPlayer2)) {
            Realm.msg(serverPlayer2, "C\u1ea7n \u0111\u1ee9ng ngo\u00e0i th\u00e1p \u1edf ch\u1ebf \u0111\u1ed9 Sinh t\u1ed3n.");
            return true;
        }
        if (string.startsWith("vbok")) {
            if (quote != null && quote.code.equals(string) && quote.day == Cycle.day() && quote.expires >= System.nanoTime()) {
                quote.commit.accept(serverPlayer2);
            } else {
                Realm.msg(serverPlayer2, "Y\u00eau c\u1ea7u \u0111\u00e3 d\u00f9ng ho\u1eb7c h\u1ebft h\u1ea1n. H\u00e3y ch\u1ecdn l\u1ea1i.");
            }
        } else if (string.matches("vb[ip][0-9]{1,3}")) {
            int n = Integer.parseInt(string.substring(3));
            if (n >= Catalog.ALL.length) {
                return true;
            }
            Catalog.Goods goods = Catalog.ALL[n];
            if (string.charAt(2) == 'i') {
                Shop14.detail(serverPlayer2, goods);
            } else {
                CompoundTag compoundTag = Shop14.flow(serverPlayer2, goods);
                Realm.msg(serverPlayer2, "\u00a76" + goods.name() + " \u2022 Gi\u00e1 cu\u1ed1i m\u1ed7i ng\u00e0y, xu / l\u00f4");
                for (int i = 0; i < 7; ++i) {
                    Realm.msg(serverPlayer2, (String)(i == 0 ? "Hi\u1ec7n t\u1ea1i" : i + " ng\u00e0y tr\u01b0\u1edbc") + " \u2022 " + Shop14.past(compoundTag, goods, Cycle.day() - i));
                }
                Realm.msg(serverPlayer2, "Ng\u00e0y kh\u00f4ng c\u00f3 giao d\u1ecbch d\u00f9ng gi\u00e1 ni\u00eam y\u1ebft theo l\u1ecbch.");
                Isekai.btn(serverPlayer2, "Chi ti\u1ebft", "vbi" + n);
            }
        } else if (string.matches("vb[bs][0-9]{1,3}_(1|5|10|64)")) {
            int n;
            String[] stringArray = string.substring(3).split("_");
            int n2 = Integer.parseInt(stringArray[0]);
            int n3 = Integer.parseInt(stringArray[1]);
            if (n2 >= Catalog.ALL.length) {
                return true;
            }
            Catalog.Goods goods = Catalog.ALL[n2];
            boolean bl = string.charAt(2) == 's';
            int n4 = n = bl ? goods.sell() : Shop14.price(serverPlayer2, goods);
            if (n <= 0 || bl && n3 == 64 || !bl && !Shop14.canBuy(serverPlayer2, goods)) {
                return true;
            }
            Shop14.ask(serverPlayer2, (bl ? "B\u00e1n " : "Mua ") + n3 + " l\u00f4 \u2022 " + goods.name() + " \u00d7" + n3 * goods.count() + " \u2022 " + n * n3 + " xu", "vbi" + n2, serverPlayer -> Shop14.trade(serverPlayer, goods, n3, bl, n));
        } else if (string.equals("vb") || string.startsWith("vbx")) {
            Special.menu(serverPlayer2, string);
        } else {
            Luck.menu(serverPlayer2, string);
        }
        return true;
    }

    record Quote(String code, long expires, int day, Consumer<ServerPlayer> commit) {
    }
}

