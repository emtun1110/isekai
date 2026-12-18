/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.ItemLike
 *  top.theillusivec4.curios.api.CuriosApi
 *  top.theillusivec4.curios.api.type.capability.ICuriosItemHandler
 *  top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler
 *  top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler
 */
package vn.isekai;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import vn.isekai.Bazaar;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.Exchange;
import vn.isekai.Isekai;
import vn.isekai.Island;
import vn.isekai.Realm;
import vn.isekai.Relics;
import vn.isekai.Retreat;
import vn.isekai.Season;
import vn.isekai.Temper;
import vn.isekai.TowerKit;

final class Economy {
    static final Offer[] STORE = new Offer[]{Economy.o("M\u1ea3nh t\u00edm", "amethyst_shard", 1, 5, 0), Economy.o("M\u0169i t\u00ean", "arrow", 32, 9, 0), Economy.o("T\u00e1o v\u00e0ng", "golden_apple", 1, 28, 0), Economy.o("Ch\u00eca m\u00ea cung", "dimdungeons:item_portal_key", 1, 30, 0), Economy.o("B\u1ec7 s\u1ea1c ch\u00eca", "dimdungeons:block_key_charger", 1, 52, 0), Economy.o("B\u1ed9 c\u1ed5ng", "dimdungeons:block_portal_keyhole", 1, 75, 0), Economy.o("S\u00e1ch ph\u00e9p s\u1eaft", "irons_spellbooks:iron_spell_book", 1, 125, 0), Economy.o("B\u00edt t\u1ebft", "cooked_beef", 12, 16, 0), Economy.o("C\u00e0 r\u1ed1t v\u00e0ng", "golden_carrot", 8, 35, 0), Economy.o("Ng\u1ecdc Ender", "ender_pearl", 4, 60, 10), Economy.o("B\u00ecnh kinh nghi\u1ec7m", "experience_bottle", 12, 90, 30), Economy.o("Kim c\u01b0\u01a1ng", "diamond", 2, 220, 60), Economy.o("B\u1ed9t qu\u1ef7 l\u1eeda", "blaze_powder", 6, 115, 30), Economy.o("M\u00e0ng Phantom", "phantom_membrane", 2, 135, 60), Economy.o("Ph\u00e1o hoa", "firework_rocket", 32, 95, 100), Economy.o("M\u1ea3nh Netherite", "netherite_scrap", 1, 640, 150), Economy.o("V\u1ecf Shulker", "shulker_shell", 2, 850, 200), Economy.o("V\u1eadt t\u1ed5 b\u1ea5t t\u1eed", "totem_of_undying", 1, 1250, 300), Economy.o("\u0110\u00e8n bi\u1ec3n", "sea_lantern", 16, 42, 0), Economy.o("C\u00e2y anh \u0111\u00e0o", "cherry_sapling", 8, 15, 0), Economy.o("C\u00e1nh hoa", "pink_petals", 32, 24, 0), Economy.o("\u0110\u00e8n l\u1ed3ng", "lantern", 12, 30, 0), Economy.o("B\u00e1nh b\u00ed ng\u00f4", "pumpkin_pie", 12, 12, 0), Economy.o("T\u00e1o v\u00e0ng ph\u00f9 ph\u00e9p", "enchanted_golden_apple", 1, 1800, 300), Economy.o("\u0110u\u1ed1c", "torch", 64, 12, 0), Economy.o("D\u00e2y th\u1eebng", "lead", 2, 36, 0), Economy.o("Nh\u00e3n t\u00ean", "name_tag", 2, 95, 10), Economy.o("Y\u00ean c\u01b0\u1ee1i", "saddle", 1, 75, 10), Economy.o("H\u1ed9p Ender", "ender_chest", 1, 245, 30), Economy.o("H\u1ea3i mi\u00ean", "sponge", 4, 170, 60), Economy.o("Ng\u1ecdc bi\u1ec3n s\u00e2u", "heart_of_the_sea", 1, 420, 80), Economy.o("\u0110inh ba", "trident", 1, 780, 100), Economy.o("V\u1ecf \u1ed1c", "nautilus_shell", 4, 180, 40), Economy.o("M\u1eaft Ender", "ender_eye", 4, 145, 50), Economy.o("Sao Nether", "nether_star", 1, 2100, 250), Economy.o("H\u01a1i th\u1edf r\u1ed3ng", "dragon_breath", 8, 390, 120)};
    static final Offer[] FARM = new Offer[]{Economy.o("L\u00faa m\u00ec", "wheat", 32, 12, 0), Economy.o("Khoai t\u00e2y", "potato", 32, 10, 0), Economy.o("C\u00e0 r\u1ed1t", "carrot", 32, 10, 0), Economy.o("B\u00ed ng\u00f4", "pumpkin", 16, 12, 0), Economy.o("C\u00e1 tuy\u1ebft s\u1ed1ng", "cod", 8, 16, 0), Economy.o("M\u1eadt ong", "honey_bottle", 6, 22, 0), Economy.o("Len tr\u1eafng", "white_wool", 16, 14, 0), Economy.o("C\u1ee7 d\u1ec1n", "beetroot", 24, 12, 0)};
    static final String[] TAB = new String[]{"V\u1eadt t\u01b0", "Th\u00e1m hi\u1ec3m", "Cao c\u1ea5p", "Ch\u1ee3 M\u00e2y \u0110\u00e0o", "H\u00e0nh trang", "B\u1ea3o v\u1eadt"};
    static final int[] GATE = new int[]{0, 10, 60, 150, 300, 500};
    static final Map<ServerPlayer, Quote> pending = new WeakHashMap<ServerPlayer, Quote>();

    Economy() {
    }

    static Offer o(String string, String string2, int n, int n2, int n3) {
        return new Offer(string, string2, n, n2, n3);
    }

    static int day() {
        return (int)LocalDate.now(ZoneOffset.ofHours(7)).toEpochDay();
    }

    static Item item(String string) {
        return (Item)BuiltInRegistries.f_257033_.m_7745_(ResourceLocation.m_135820_((String)string));
    }

    static int price(int n) {
        return Economy.STORE[n].price * (Economy.day() % STORE.length == n ? 80 : 100) / 100;
    }

    static int reward(int n) {
        return Economy.FARM[n].price * (Economy.day() % FARM.length == n ? 3 : 2) / 2;
    }

    static int rank(ServerPlayer serverPlayer) {
        return Math.max(0, Math.min(5, Isekai.val((Player)serverPlayer, "vtMaster")));
    }

    static int plus(ItemStack itemStack) {
        return itemStack.m_41783_() == null ? 0 : Math.max(0, Math.min(10, itemStack.m_41783_().m_128451_("vtPlus")));
    }

    static int power(ItemStack itemStack, int n, int n2) {
        return TowerKit.tier(itemStack, n, n2) > 0 ? Economy.plus(itemStack) : 0;
    }

    static int jewel(ServerPlayer serverPlayer, String string, int n) {
        ICuriosItemHandler iCuriosItemHandler = CuriosApi.getCuriosInventory((LivingEntity)serverPlayer).resolve().orElse(null);
        if (iCuriosItemHandler == null) {
            return 0;
        }
        ICurioStacksHandler iCurioStacksHandler = (ICurioStacksHandler)iCuriosItemHandler.getCurios().get(string);
        if (iCurioStacksHandler == null) {
            return 0;
        }
        IDynamicStackHandler iDynamicStackHandler = iCurioStacksHandler.getStacks();
        int n2 = 0;
        for (int i = 0; i < iDynamicStackHandler.getSlots(); ++i) {
            n2 = Math.max(n2, Economy.power(iDynamicStackHandler.getStackInSlot(i), n, n));
        }
        return n2;
    }

    static double offense(ServerPlayer serverPlayer) {
        return Eternal.bonus(serverPlayer, true) + Dawn.boost(serverPlayer, true) + 0.015 * (double)Economy.rank(serverPlayer) + 0.012 * (double)Economy.power(serverPlayer.m_21205_(), 0, 3) + 0.006 * (double)Economy.jewel(serverPlayer, "ring", 4) + 0.004 * (double)Economy.power(serverPlayer.m_6844_(EquipmentSlot.CHEST), 7, 7);
    }

    static double ward(ServerPlayer serverPlayer) {
        int n = 0;
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35975_) {
            if (Relics.tier(itemStack) <= 0) continue;
            n += Economy.plus(itemStack);
        }
        return Eternal.bonus(serverPlayer, false) + Dawn.boost(serverPlayer, false) + 0.005 * (double)Economy.rank(serverPlayer) + 0.002 * (double)n + 0.003 * (double)Economy.jewel(serverPlayer, "necklace", 5) + 0.004 * (double)Math.max(Economy.power(serverPlayer.m_21205_(), 6, 6), Economy.power(serverPlayer.m_21206_(), 6, 6));
    }

    static boolean gear(ItemStack itemStack) {
        return TowerKit.tier(itemStack, 0, 7) > 0 || Relics.tier(itemStack) > 0;
    }

    static void master(ServerPlayer serverPlayer, boolean bl) {
        int n = Economy.rank(serverPlayer);
        if (n == 5) {
            Isekai.say(serverPlayer, "\u00a7aTinh l\u1ef1c \u0111\u00e3 \u0111\u1ea1t c\u1ea5p t\u1ed1i \u0111a +5.");
            return;
        }
        int n2 = 150 * (n + 1) * (n + 1);
        int n3 = GATE[n + 1];
        Isekai.say(serverPlayer, "\u00a7bTinh l\u1ef1c +" + n + " \u2192 +" + (n + 1) + " \u2022 " + n2 + " xu \u2022 T\u1ea7ng " + n3);
        Isekai.say(serverPlayer, "M\u1ed7i c\u1ea5p +1,5% c\u00f4ng v\u00e0 +0,5% th\u1ee7 trong th\u00e1p.");
        if (Isekai.book((Player)serverPlayer).best().compareTo(BigInteger.valueOf(n3)) < 0) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ea1t k\u1ef7 l\u1ee5c y\u00eau c\u1ea7u.");
            return;
        }
        if (!bl) {
            Economy.ask(serverPlayer, "master", null, n2);
            return;
        }
        if (!Isekai.book((Player)serverPlayer).spend(n2)) {
            Isekai.say(serverPlayer, "\u00a7eKh\u00f4ng \u0111\u1ee7 xu.");
            return;
        }
        Isekai.set((Player)serverPlayer, "vtMaster", n + 1);
        Isekai.say(serverPlayer, "\u00a7aTh\u00e0nh c\u00f4ng +" + (n + 1) + " \u2022 C\u00f2n " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu.");
    }

    static void ask(ServerPlayer serverPlayer, String string, ItemStack itemStack, int n) {
        pending.put(serverPlayer, new Quote(string, Economy.day(), System.nanoTime() + 30000000000L, itemStack == null ? null : itemStack.m_41777_()));
        Isekai.btn(serverPlayer, (n > 0 ? (string.equals("master") || string.equals("polish") ? "N\u00e2ng \u2022 " : "Mua \u2022 ") + n : "B\u00e1n \u2022 +" + -n) + " xu", "ok_" + string, "H\u1ee7y", "shop");
    }

    static boolean market(ServerPlayer serverPlayer) {
        return Retreat.here(serverPlayer) && serverPlayer.m_146904_() >= 285 && serverPlayer.m_146904_() <= 292 && Math.abs(serverPlayer.m_146903_()) <= 10 && serverPlayer.m_146907_() >= 30 && serverPlayer.m_146907_() <= 49;
    }

    static int sold(ServerPlayer serverPlayer) {
        return Isekai.val((Player)serverPlayer, "vtDay") == Economy.day() ? Isekai.val((Player)serverPlayer, "vtLots") : 0;
    }

    static void trade(ServerPlayer serverPlayer, int n, boolean bl, boolean bl2) {
        int n2;
        Offer offer = bl ? FARM[n] : STORE[n];
        int n3 = n2 = bl ? -Economy.reward(n) : Economy.price(n);
        if (bl) {
            n2 = -Season.sale(serverPlayer, Economy.reward(n));
        }
        if (!bl && n >= 18 && n < 24 && !Economy.market(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ebfn ch\u1ee3 ph\u00eda nam \u0110\u1ea3o M\u00e2y \u0110\u00e0o \u0111\u1ec3 giao d\u1ecbch.");
            Isekai.btn(serverPlayer, "B\u1ebfn M\u00e2y \u0110\u00e0o", "maydao");
            return;
        }
        if (!bl && Isekai.val((Player)serverPlayer, "floor") < offer.gate && Isekai.book((Player)serverPlayer).best().compareTo(BigInteger.valueOf(offer.gate)) < 0) {
            Isekai.say(serverPlayer, "\u00a7eC\u1ea7n v\u01b0\u1ee3t t\u1ea7ng " + offer.gate);
            return;
        }
        Inventory inventory = serverPlayer.m_150109_();
        NonNullList nonNullList = inventory.f_35974_;
        Item item = Economy.item(offer.key);
        if (item == Items.f_41852_) {
            Isekai.say(serverPlayer, "\u00a7cThi\u1ebfu v\u1eadt ph\u1ea9m. Kh\u00f4ng tr\u1eeb xu.");
            return;
        }
        Isekai.say(serverPlayer, offer.name + " \u00d7" + offer.qty + (bl ? " \u2022 Thu mua" : " \u2022 Gi\u00e1") + " " + Math.abs(n2) + " xu" + (!bl && n == 5 ? " \u2022 K\u00e8m 2 kh\u1ed1i c\u1ed5ng v\u00e0 9 g\u1ea1ch \u0111\u00e1" : ""));
        if (bl) {
            int n4 = Economy.sold(serverPlayer);
            if (n4 >= 12) {
                Isekai.say(serverPlayer, "\u00a7e\u0110\u00e3 b\u00e1n \u0111\u1ee7 12 l\u00f4 h\u00f4m nay.");
                return;
            }
            int n5 = 0;
            for (Object object : nonNullList) {
                if (object.m_41720_() != item || object.m_41783_() != null) continue;
                n5 += object.m_41613_();
            }
            if (n5 < offer.qty) {
                Isekai.say(serverPlayer, "\u00a7eThi\u1ebfu h\u00e0ng th\u01b0\u1eddng, kh\u00f4ng nh\u1eadn v\u1eadt ph\u1ea9m c\u00f3 d\u1eef li\u1ec7u ri\u00eang.");
                return;
            }
            if (!bl2) {
                Economy.ask(serverPlayer, "sell" + n, null, n2);
                return;
            }
            int n6 = offer.qty;
            for (ItemStack itemStack : nonNullList) {
                if (itemStack.m_41720_() != item || itemStack.m_41783_() != null) continue;
                int n7 = Math.min(n6, itemStack.m_41613_());
                itemStack.m_41774_(n7);
                if ((n6 -= n7) != 0) continue;
                break;
            }
            Season.advance(serverPlayer, 2);
            Isekai.set((Player)serverPlayer, "vtDay", Economy.day());
            Isekai.set((Player)serverPlayer, "vtLots", n4 + 1);
            Isekai.book((Player)serverPlayer).add("coin", -n2);
        } else {
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            arrayList.add(new ItemStack((ItemLike)item, offer.qty));
            if (n == 5) {
                arrayList.add(new ItemStack((ItemLike)Economy.item("dimdungeons:block_gilded_portal"), 2));
                arrayList.add(new ItemStack((ItemLike)Economy.item("stone_bricks"), 9));
            }
            for (ItemStack itemStack : arrayList) {
                if (!itemStack.m_41619_() && itemStack.m_41613_() <= itemStack.m_41741_()) continue;
                Isekai.say(serverPlayer, "\u00a7cKh\u00f4ng th\u1ec3 giao h\u00e0ng, v\u1eabn gi\u1eef xu.");
                return;
            }
            if (Isekai.freeSlots(serverPlayer) < arrayList.size()) {
                Isekai.say(serverPlayer, "\u00a7eC\u1ea7n " + arrayList.size() + " \u00f4 t\u00fai tr\u1ed1ng.");
                return;
            }
            if (!bl2) {
                Economy.ask(serverPlayer, "buy" + n, null, n2);
                return;
            }
            if (!Isekai.book((Player)serverPlayer).spend(n2)) {
                Isekai.say(serverPlayer, "\u00a7eKh\u00f4ng \u0111\u1ee7 xu.");
                return;
            }
            block3: for (ItemStack itemStack : arrayList) {
                for (int i = 0; i < nonNullList.size(); ++i) {
                    if (!((ItemStack)nonNullList.get(i)).m_41619_()) continue;
                    inventory.m_6836_(i, itemStack);
                    continue block3;
                }
            }
        }
        inventory.m_6596_();
        Dawn.record(serverPlayer, offer.name + " \u00d7" + offer.qty + "  " + -n2 + " xu");
        Isekai.say(serverPlayer, "\u00a7aGiao d\u1ecbch xong \u2022 S\u1ed1 d\u01b0 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu.");
    }

    static void route(Isekai isekai, ServerPlayer serverPlayer, String object) {
        boolean bl;
        if (Realm.route(serverPlayer, (String)object)) {
            return;
        }
        if (Constellation.route(serverPlayer, (String)object)) {
            return;
        }
        if (Exchange.route(serverPlayer, (String)object)) {
            return;
        }
        if (Dawn.route(serverPlayer, (String)object)) {
            return;
        }
        if (Bazaar.route(serverPlayer, (String)object)) {
            return;
        }
        if (((String)object).equals("maydao")) {
            Island.hub(serverPlayer);
            return;
        }
        if (((String)object).equals("chomay")) {
            Island.travel(serverPlayer);
            return;
        }
        if (((String)object).equals("tramay")) {
            Island.tea(serverPlayer);
            return;
        }
        if (((String)object).matches("m[1-7]")) {
            object = "buy" + (((String)object).charAt(1) - 49);
        }
        if (bl = ((String)object).startsWith("ok_")) {
            object = ((String)object).substring(3);
        }
        if (!((String)object).matches("shop|tab[0-5]|farm|master|polish|renbang|buy([0-9]|[12][0-9]|3[0-5])|sell[0-7]")) {
            if (!bl) {
                isekai.act(serverPlayer, (String)object);
            }
            return;
        }
        Quote quote = pending.remove(serverPlayer);
        if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "\u00a7eGiao d\u1ecbch \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n, ngo\u00e0i th\u00e1p.");
            return;
        }
        if (bl && (quote == null || !quote.code.equals(object) || quote.day != Economy.day() || quote.until < System.nanoTime() || quote.item != null && !ItemStack.m_41728_((ItemStack)quote.item, (ItemStack)serverPlayer.m_21205_()))) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u01a1n \u0111\u00e3 \u0111\u1ed5i ho\u1eb7c qu\u00e1 30 gi\u00e2y. Vui l\u00f2ng ch\u1ecdn l\u1ea1i.");
            Isekai.btn(serverPlayer, "C\u1eeda h\u00e0ng", "shop");
            return;
        }
        if (((String)object).equals("renbang")) {
            if (!bl) {
                Temper.chart(serverPlayer);
            }
            return;
        }
        if (((String)object).equals("polish")) {
            Temper.open(serverPlayer, bl);
            return;
        }
        if (((String)object).equals("shop")) {
            Isekai.say(serverPlayer, "\u00a76V\u00ed \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu   \u00a7bTinh l\u1ef1c +" + Economy.rank(serverPlayer) + "/5");
            Isekai.say(serverPlayer, "M\u1ed7i ng\u00e0y m\u1ed9t m\u00f3n gi\u1ea3m 20%, m\u1ed9t n\u00f4ng s\u1ea3n t\u0103ng gi\u00e1 50%. \u0110\u1ed5i l\u00fac 0h Vi\u1ec7t Nam.");
            Isekai.btn(serverPlayer, "\u2726 Th\u1ebf gi\u1edbi", "zhome", "\u2726 Tinh l\u1ed9", "az", "Tu\u1ea7n \u2022 Chuy\u00ean m\u00f4n", "weekly", "X\u01b0\u1edfng tinh th\u1ea1ch", "atelier", "T\u1ee7 c\u00e1 nh\u00e2n", "vault", "T\u00e0i n\u0103ng", "hero", "Nh\u1eadt k\u00fd", "ledger", "Ch\u1ee3 \u0111en \u2022 6 th\u1ebb", "night", "R\u00e8n sao +10", "polish", "V\u1eadt t\u01b0", "tab0", "Th\u00e1m hi\u1ec3m", "tab1", "Cao c\u1ea5p", "tab2", "Ch\u1ee3 M\u00e2y \u0110\u00e0o", "tab3", "B\u00e1n n\u00f4ng s\u1ea3n", "farm", "H\u00e0nh trang", "tab4", "B\u1ea3o v\u1eadt", "tab5", "N\u00e2ng Tinh l\u1ef1c", "master", "Trang b\u1ecb", "trangbi", "B\u1ebfn M\u00e2y \u0110\u00e0o", "maydao");
            return;
        }
        if (((String)object).startsWith("tab")) {
            int n = ((String)object).charAt(3) - 48;
            Isekai.say(serverPlayer, "\u00a76" + TAB[n] + " \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
            for (int i = n * 6; i < n * 6 + 6; ++i) {
                Offer offer = STORE[i];
                Isekai.btn(serverPlayer, offer.name + " \u00d7" + offer.qty + " \u00b7 " + Economy.price(i) + " xu" + (String)(offer.gate > 0 ? " \u00b7 T" + offer.gate : "") + (Economy.price(i) < offer.price ? " \u2193" : ""), "buy" + i);
            }
            if (n == 3) {
                Isekai.btn(serverPlayer, "\u0110\u1ebfn ch\u1ee3", "chomay");
            }
        } else if (((String)object).equals("farm")) {
            Isekai.say(serverPlayer, "\u0110\u00e3 b\u00e1n " + Economy.sold(serverPlayer) + "/12 l\u00f4 h\u00f4m nay.");
            for (int i = 0; i < FARM.length; ++i) {
                Isekai.btn(serverPlayer, Economy.FARM[i].name + " \u00d7" + Economy.FARM[i].qty + " \u00b7 +" + Season.sale(serverPlayer, Economy.reward(i)) + " xu", "sell" + i);
            }
        } else if (((String)object).startsWith("buy")) {
            Economy.trade(serverPlayer, Integer.parseInt(((String)object).substring(3)), false, bl);
        } else if (((String)object).startsWith("sell")) {
            Economy.trade(serverPlayer, Integer.parseInt(((String)object).substring(4)), true, bl);
        } else {
            Economy.master(serverPlayer, bl);
        }
        if (bl && ((String)object).startsWith("buy")) {
            Isekai.btn(serverPlayer, "V\u1ec1 qu\u1ea7y", "tab" + Integer.parseInt(((String)object).substring(3)) / 6);
        }
        if (bl && ((String)object).startsWith("sell")) {
            Isekai.btn(serverPlayer, "B\u00e1n ti\u1ebfp", "farm");
        }
        if (bl && ((String)object).equals("master") && Economy.rank(serverPlayer) < 5) {
            Isekai.btn(serverPlayer, "Xem c\u1ea5p ti\u1ebfp", (String)object);
        }
        Isekai.btn(serverPlayer, "C\u1eeda h\u00e0ng", "shop");
    }

    record Offer(String name, String key, int qty, int price, int gate) {
    }

    record Quote(String code, int day, long until, ItemStack item) {
    }
}

