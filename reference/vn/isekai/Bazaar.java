/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.StringTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Chime;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Rarity;
import vn.isekai.Retreat;
import vn.isekai.Stage;
import vn.isekai.TowerKit;

final class Bazaar {
    static final int[] WEIGHTS = new int[]{380000, 290000, 180000, 90000, 40000, 14000, 4500, 1200, 270, 30};
    static final int[] PRICE = new int[]{180, 270, 440, 690, 1150, 1850, 3000, 4850, 7700, 12000};
    static final SecureRandom rng = new SecureRandom();
    static final Map<ServerPlayer, Hold> pending = new WeakHashMap<ServerPlayer, Hold>();

    Bazaar() {
    }

    static int week(int n) {
        return Math.floorDiv(n + 3, 7);
    }

    static int grade(int n) {
        for (int i = 0; i < WEIGHTS.length; ++i) {
            if ((n -= WEIGHTS[i]) >= 0) continue;
            return i + 1;
        }
        throw new IllegalArgumentException();
    }

    static CompoundTag board(CompoundTag compoundTag, int n, Random random) {
        int n2;
        CompoundTag compoundTag2 = compoundTag.m_128469_("vtNight5");
        if (compoundTag2.m_128451_("week") == n && compoundTag2.m_128451_("t5") > 0) {
            return compoundTag2;
        }
        compoundTag2 = new CompoundTag();
        compoundTag2.m_128405_("week", n);
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (n2 = 1; n2 < TowerKit.ITEMS.length; ++n2) {
            arrayList.add(n2);
        }
        Collections.shuffle(arrayList, random);
        for (n2 = 0; n2 < 6; ++n2) {
            compoundTag2.m_128405_("p" + n2, ((Integer)arrayList.get(n2)).intValue());
            compoundTag2.m_128405_("t" + n2, Bazaar.grade(random.nextInt(1000000)));
            compoundTag2.m_128405_("d" + n2, 15 + 5 * random.nextInt(9));
        }
        compoundTag.m_128365_("vtNight5", (Tag)compoundTag2);
        return compoundTag2;
    }

    static boolean mark(CompoundTag compoundTag, String string, int n) {
        return (compoundTag.m_128451_(string) & 1 << n) != 0;
    }

    static void add(CompoundTag compoundTag, String string, int n) {
        compoundTag.m_128405_(string, compoundTag.m_128451_(string) | 1 << n);
    }

    static int price(CompoundTag compoundTag, int n) {
        return (PRICE[compoundTag.m_128451_("t" + n) - 1] * (100 - compoundTag.m_128451_("d" + n)) + 50) / 100;
    }

    static void view(ServerPlayer serverPlayer, CompoundTag compoundTag, int n, int n2) {
        LocalDate localDate = LocalDate.ofEpochDay(((long)n + 1L) * 7L - 3L);
        long l = Math.max(0L, Duration.between(Instant.now(), localDate.atStartOfDay(ZoneOffset.ofHours(7)).toInstant()).toMinutes());
        Isekai.say(serverPlayer, "C\u00f2n " + l / 1440L + " ng\u00e0y " + l / 60L % 24L + "h " + l % 60L + "p \u2022 " + Journey.fmt(Isekai.book((Player)serverPlayer).coin()) + " xu \u2022 " + Isekai.val((Player)serverPlayer, "nightStamp") + "/6 d\u1ea5u");
        String[] stringArray = new String[12];
        for (int i = 0; i < 6; ++i) {
            boolean bl = Bazaar.mark(compoundTag, "open", i);
            boolean bl2 = Bazaar.mark(compoundTag, "sold", i);
            int n3 = compoundTag.m_128451_("p" + i);
            Object object = bl ? compoundTag.m_128451_("t" + i) + "|" + TowerKit.ITEMS[n3].name() + "|" + Bazaar.price(compoundTag, i) + "|" + compoundTag.m_128451_("d" + i) + "|" + TowerKit.ITEMS[n3].group() + "|" + (i == n2 || n2 == -2 ? 1 : 0) : (stringArray[i * 2] = "\u00dap " + (i + 1));
            stringArray[i * 2 + 1] = (bl2 ? "sold" : (bl ? "deal" : "flip")) + i;
        }
        Isekai.btn(serverPlayer, stringArray);
    }

    static ItemStack item(int n, int n2) {
        ItemStack itemStack = TowerKit.make(new Stage(BigInteger.ONE, false, false), n, n2);
        if (itemStack.m_41619_()) {
            return itemStack;
        }
        CompoundTag compoundTag = itemStack.m_41784_();
        compoundTag.m_128359_("vtFloor", "Ch\u1ee3 \u0111en");
        CompoundTag compoundTag2 = itemStack.m_41698_("display");
        ListTag listTag = compoundTag2.m_128437_("Lore", 8);
        if (listTag.size() > 1) {
            listTag.set(1, (Tag)StringTag.m_129297_((String)TowerKit.json("Ch\u1ee3 \u0111en \u2022 V\u1ecdng Tinh", "#ad94ef")));
        }
        compoundTag2.m_128365_("Lore", (Tag)listTag);
        return itemStack;
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        if (!(string.equals("flipall") || string.equals("night") || string.equals("odds") || string.matches("(flip|deal|take|sold)[0-5]"))) {
            pending.remove(serverPlayer);
            return false;
        }
        Hold hold = pending.remove(serverPlayer);
        Economy.pending.remove(serverPlayer);
        if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "\u00a7eCh\u1ee3 m\u1edf cho ng\u01b0\u1eddi ch\u01a1i sinh t\u1ed3n ngo\u00e0i th\u00e1p.");
            return true;
        }
        if (string.equals("odds")) {
            Isekai.say(serverPlayer, "S\u00e1u m\u1eabu kh\u00e1c nhau m\u1ed7i tu\u1ea7n \u2022 L\u1eadt mi\u1ec5n ph\u00ed. M\u1ed7i th\u1ebb quay b\u1eadc \u0111\u1ed9c l\u1eadp. Gi\u1ea3m 15\u201355% tr\u00ean gi\u00e1 ch\u1ee3.");
            for (int i = 0; i < 10; ++i) {
                Isekai.say(serverPlayer, Rarity.NAME[i] + " \u2022 " + BigDecimal.valueOf(WEIGHTS[i], 4).stripTrailingZeros().toPlainString().replace('.', ',') + "%");
            }
            Isekai.btn(serverPlayer, "V\u1ec1 ch\u1ee3 \u0111en", "night");
            return true;
        }
        int n = Bazaar.week(Economy.day());
        CompoundTag compoundTag = Bazaar.board(Isekai.data((Player)serverPlayer), n, rng);
        if (string.equals("flipall")) {
            for (int i = 0; i < 6; ++i) {
                Bazaar.add(compoundTag, "open", i);
            }
            Chime.sound(serverPlayer, "item.book.page_turn", 1.2f);
            Bazaar.view(serverPlayer, compoundTag, n, -2);
            return true;
        }
        if (string.equals("night")) {
            Bazaar.view(serverPlayer, compoundTag, n, -1);
            return true;
        }
        int n2 = string.charAt(4) - 48;
        if (string.startsWith("flip") || string.startsWith("sold")) {
            int n3 = -1;
            if (string.startsWith("flip") && !Bazaar.mark(compoundTag, "open", n2)) {
                Bazaar.add(compoundTag, "open", n2);
                n3 = n2;
                Chime.sound(serverPlayer, "item.book.page_turn", 1.1f);
            }
            Bazaar.view(serverPlayer, compoundTag, n, n3);
            return true;
        }
        if (!Bazaar.mark(compoundTag, "open", n2) || Bazaar.mark(compoundTag, "sold", n2)) {
            Isekai.say(serverPlayer, "Th\u1ebb ch\u01b0a m\u1edf, \u0111\u00e3 b\u00e1n ho\u1eb7c \u0111\u00e3 sang tu\u1ea7n.");
            Isekai.btn(serverPlayer, "V\u1ec1 ch\u1ee3", "night");
            return true;
        }
        int n4 = Bazaar.price(compoundTag, n2);
        int n5 = compoundTag.m_128451_("p" + n2);
        int n6 = compoundTag.m_128451_("t" + n2);
        if (string.startsWith("deal")) {
            Isekai.say(serverPlayer, "\u2726 " + TowerKit.ITEMS[n5].name() + " \u2022 " + Rarity.NAME[n6 - 1]);
            Isekai.say(serverPlayer, TowerKit.stat(TowerKit.ITEMS[n5].group(), n6));
            Isekai.say(serverPlayer, "Gi\u00e1 ch\u1ee3 " + PRICE[n6 - 1] + " xu \u2022 Gi\u1ea3m " + compoundTag.m_128451_("d" + n2) + "% \u2022 V\u00ed " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
            pending.put(serverPlayer, new Hold(n, n2, n4, System.nanoTime() + 30000000000L));
            Isekai.btn(serverPlayer, "Mua \u2022 " + n4 + " xu", "take" + n2, "Quay l\u1ea1i", "night");
            return true;
        }
        if (hold == null || hold.week != n || hold.slot != n2 || hold.price != n4 || hold.until < System.nanoTime()) {
            Isekai.say(serverPlayer, "\u0110\u01a1n \u0111\u00e3 thay \u0111\u1ed5i ho\u1eb7c qu\u00e1 30 gi\u00e2y.");
        } else {
            Inventory inventory = serverPlayer.m_150109_();
            int n7 = -1;
            for (int i = 0; i < inventory.f_35974_.size(); ++i) {
                if (!((ItemStack)inventory.f_35974_.get(i)).m_41619_()) continue;
                n7 = i;
                break;
            }
            ItemStack itemStack = Bazaar.item(n5, n6);
            if (n7 < 0 || itemStack.m_41619_()) {
                Isekai.say(serverPlayer, "\u00a7eCh\u1eeba m\u1ed9t \u00f4 tr\u1ed1ng \u0111\u1ec3 nh\u1eadn \u0111\u1ed3. Ch\u01b0a tr\u1eeb xu.");
            } else if (!Isekai.book((Player)serverPlayer).spend(n4)) {
                Isekai.say(serverPlayer, "\u00a7eThi\u1ebfu xu. V\u1eabn gi\u1eef th\u1ebb \u0111\u1ebfn h\u1ebft tu\u1ea7n.");
            } else {
                Bazaar.add(compoundTag, "sold", n2);
                inventory.m_6836_(n7, itemStack);
                inventory.m_6596_();
                Chime.sound(serverPlayer, "entity.experience_orb.pickup", 1.3f);
                int n8 = Isekai.val((Player)serverPlayer, "nightStamp") + 1;
                Isekai.set((Player)serverPlayer, "nightStamp", n8 % 6);
                if (n8 >= 6) {
                    Dawn.give(serverPlayer, 12);
                    Isekai.say(serverPlayer, "\u00a76\u0110\u1ee7 6 d\u1ea5u mua \u2022 Th\u00eam 12 m\u1ea3nh");
                }
                Dawn.give(serverPlayer, 2);
                Dawn.record(serverPlayer, "Ch\u1ee3 \u0111en  \u2212" + n4 + " xu  +2 m\u1ea3nh");
                Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 nh\u1eadn " + TowerKit.ITEMS[n5].name() + " \u2022 C\u00f2n " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu.");
            }
        }
        Isekai.btn(serverPlayer, "V\u1ec1 ch\u1ee3 \u0111en", "night", "C\u1eeda h\u00e0ng", "shop");
        return true;
    }

    record Hold(int week, int slot, int price, long until) {
    }
}

