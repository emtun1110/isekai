/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Chime;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.TowerKit;
import vn.isekai.Village;

final class Temper {
    static final int LIMIT = 10;
    static final int[] FLOOR = new int[]{1, 6, 12, 20, 30, 40, 50, 60, 80, 100};
    static final int[] PRICE = new int[]{45, 105, 200, 330, 520, 720, 950, 1250, 1600, 2000};
    static final int[] ODDS = new int[]{100, 90, 75, 50, 30, 25, 15, 10, 5, 1};

    Temper() {
    }

    static int fails(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.m_41783_();
        return compoundTag == null ? 0 : Math.max(0, Math.min(9999, compoundTag.m_128451_("vtMiss")));
    }

    static int chance(int n, int n2) {
        return ODDS[n];
    }

    static int penalty(int n, int n2) {
        return n == 0 ? 0 : PRICE[n] * 2 / 5 / (1 << Math.min(3, n2));
    }

    static String bonus(ItemStack itemStack, int n) {
        int n2;
        boolean bl = true;
        if (TowerKit.tier(itemStack, 0, 3) > 0) {
            n2 = 12;
        } else if (TowerKit.tier(itemStack, 4, 4) > 0) {
            n2 = 6;
        } else if (TowerKit.tier(itemStack, 7, 7) > 0) {
            n2 = 4;
        } else {
            bl = false;
            n2 = TowerKit.tier(itemStack, 5, 5) > 0 ? 3 : (TowerKit.tier(itemStack, 6, 6) > 0 ? 4 : 2);
        }
        int n3 = n * n2;
        return "+" + n3 / 10 + (String)(n3 % 10 == 0 ? "" : "," + n3 % 10) + "% " + (bl ? "c\u00f4ng" : "th\u1ee7");
    }

    static String line(ItemStack itemStack, int n, int n2) {
        return "\u2726 R\u00e8n sao +" + n + " / 10 \u2022 " + Temper.bonus(itemStack, n) + (String)(n == 10 ? " \u2022 T\u1ed1i \u0111a" : (n2 == 0 ? "" : " \u2022 L\u1ea7n t\u1edbi " + Temper.chance(n, n2) + "%"));
    }

    static void write(ItemStack itemStack, int n, int n2) {
        CompoundTag compoundTag = itemStack.m_41784_();
        compoundTag.m_128405_("vtPlus", n);
        compoundTag.m_128405_("vtMiss", n2);
        CompoundTag compoundTag2 = itemStack.m_41698_("display");
        ListTag listTag = compoundTag2.m_128437_("Lore", 8);
        for (int i = listTag.size() - 1; i >= 0; --i) {
            if (!listTag.get(i).toString().contains("\u2726 R\u00e8n sao +")) continue;
            listTag.remove(i);
        }
        TowerKit.lore(listTag, Temper.line(itemStack, n, n2), n == 10 ? "gold" : "aqua");
        compoundTag.m_128405_("vtLine", listTag.size());
        compoundTag2.m_128365_("Lore", (Tag)listTag);
    }

    static void chart(ServerPlayer serverPlayer) {
        Isekai.say(serverPlayer, "\u00a76R\u00c8N SAO \u2022 K\u1ef7 l\u1ee5c th\u00e1p / Ph\u00ed th\u00e0nh c\u00f4ng / T\u1ef7 l\u1ec7 c\u1ed1 \u0111\u1ecbnh");
        for (int i = 0; i < 10; ++i) {
            Isekai.say(serverPlayer, "\u00a7b+" + (i + 1) + "   \u00a7fT" + FLOOR[i] + "  \u2022  " + PRICE[i] + " xu  \u2022  " + ODDS[i] + "%" + (String)(i == 0 ? "" : "  \u2022  Tr\u01b0\u1ee3t \u0111\u1ea7u \u2212" + Temper.penalty(i, 0)));
        }
        Isekai.say(serverPlayer, "Tr\u01b0\u1ee3t gi\u1eef c\u1ea5p. Ph\u00ed tr\u01b0\u1ee3t gi\u1ea3m 40% \u2192 20% \u2192 10% \u2192 5% gi\u00e1 g\u1ed1c. T\u1ef7 l\u1ec7 r\u00e8n gi\u1eef nguy\u00ean.");
        Isekai.btn(serverPlayer, "R\u00e8n m\u00f3n \u0111ang c\u1ea7m", "polish", "C\u1eeda h\u00e0ng", "shop");
    }

    static void open(ServerPlayer serverPlayer, boolean bl) {
        Temper.run(serverPlayer, bl, () -> ThreadLocalRandom.current().nextInt(100));
        Isekai.btn(serverPlayer, "B\u1ea3ng ph\u00ed v\u00e0 t\u1ef7 l\u1ec7", "renbang", "C\u1eeda h\u00e0ng", "shop");
    }

    static void run(ServerPlayer serverPlayer, boolean bl, IntSupplier intSupplier) {
        int n;
        ItemStack itemStack = serverPlayer.m_21205_();
        if (!Economy.gear(itemStack) || itemStack.m_41613_() != 1) {
            Isekai.say(serverPlayer, "\u00a7eC\u1ea7m m\u1ed9t m\u00f3n \u0111\u1ed3 V\u1ecdng Tinh \u1edf tay ch\u00ednh. Gi\u00e1p, c\u00e1nh v\u00e0 trang s\u1ee9c c\u0169ng r\u00e8n \u0111\u01b0\u1ee3c.");
            return;
        }
        int n2 = Economy.plus(itemStack);
        if (n2 == 10) {
            Isekai.say(serverPlayer, "\u00a76\u2726 \u0110\u00e3 \u0111\u1ea1t +10 \u2022 " + Temper.bonus(itemStack, n2) + " trong th\u00e1p.");
            return;
        }
        int n3 = Temper.fails(itemStack);
        int n4 = Temper.chance(n2, n3);
        int n5 = PRICE[n2];
        int n6 = Temper.penalty(n2, n3);
        Journey journey = Isekai.book((Player)serverPlayer);
        if (!bl) {
            Isekai.say(serverPlayer, "\u00a7d\u2726 " + itemStack.m_41786_().getString() + "  \u00a7f+" + n2 + " \u2192 \u00a7b+" + (n2 + 1));
            Isekai.say(serverPlayer, "Trong th\u00e1p \u2022 " + Temper.bonus(itemStack, n2) + " \u2192 " + Temper.bonus(itemStack, n2 + 1));
            Isekai.say(serverPlayer, "\u00a76" + n4 + "% th\u00e0nh c\u00f4ng \u2022 " + n5 + " xu  \u00a77|  V\u00ed " + String.valueOf(journey.coin()) + " xu");
            if (n4 < 100) {
                Isekai.say(serverPlayer, "Tr\u01b0\u1ee3t m\u1ea5t " + n6 + " xu, gi\u1eef \u0111\u1ed3 v\u00e0 c\u1ea5p. \u0110\u00e3 tr\u01b0\u1ee3t " + n3 + " l\u1ea7n.");
                Isekai.say(serverPlayer, "T\u1ef7 l\u1ec7 c\u1ed1 \u0111\u1ecbnh \u2022 Kh\u00f4ng c\u00f3 l\u01b0\u1ee3t b\u1ea3o \u0111\u1ea3m. Ph\u00ed n\u1ebfu tr\u01b0\u1ee3t ti\u1ebfp " + Temper.penalty(n2, n3 + 1) + " xu.");
            } else {
                Isekai.say(serverPlayer, "\u00a7aB\u1ea3o \u0111\u1ea3m th\u00e0nh c\u00f4ng.");
            }
        }
        if (journey.best().compareTo(BigInteger.valueOf(FLOOR[n2])) < 0) {
            Isekai.say(serverPlayer, "\u00a7eC\u1ea7n v\u01b0\u1ee3t t\u1ea7ng " + FLOOR[n2] + " \u0111\u1ec3 r\u00e8n +" + (n2 + 1) + ".");
            return;
        }
        if (journey.coin().compareTo(BigInteger.valueOf(n5)) < 0) {
            Isekai.say(serverPlayer, "\u00a7eC\u00f2n thi\u1ebfu " + String.valueOf(BigInteger.valueOf(n5).subtract(journey.coin())) + " xu. Ch\u01b0a tr\u1eeb ph\u00ed.");
            return;
        }
        if (!bl) {
            Economy.ask(serverPlayer, "polish", itemStack, n5);
            return;
        }
        boolean bl2 = n4 == 100 || intSupplier.getAsInt() < n4;
        int n7 = bl2 ? n5 : n6;
        int n8 = bl2 ? n2 + 1 : n2;
        int n9 = n = bl2 ? 0 : Math.min(9999, n3 + 1);
        if (!journey.spend(n7)) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ee7 xu.");
            return;
        }
        Temper.write(itemStack, n8, n);
        serverPlayer.m_150109_().m_6596_();
        Dawn.record(serverPlayer, "R\u00e8n +" + (n2 + 1) + (bl2 ? " th\u00e0nh c\u00f4ng" : " tr\u01b0\u1ee3t") + "  \u2212" + n7 + " xu");
        if (!bl2 && n2 >= 5) {
            Dawn.give(serverPlayer, 1);
        }
        Chime.forge(serverPlayer, bl2);
        if (bl2) {
            Isekai.say(serverPlayer, "\u00a7a\u2726 R\u00e8n th\u00e0nh c\u00f4ng +" + n8 + " \u2022 " + Temper.bonus(itemStack, n8) + " trong th\u00e1p.");
            Village.work(serverPlayer, 0, 3);
            if (n8 == 10) {
                Isekai.say(serverPlayer, "\u00a76\u0110\u00e3 \u0111\u1ea1t c\u1ea5p r\u00e8n t\u1ed1i \u0111a +10.");
            }
        } else {
            Isekai.say(serverPlayer, "\u00a7eGi\u1eef nguy\u00ean +" + n8 + " \u2022 \u0110\u00e3 tr\u01b0\u1ee3t " + n + " l\u1ea7n.");
            Isekai.say(serverPlayer, "\u00a7bT\u1ef7 l\u1ec7 " + Temper.chance(n8, n) + "% \u2022 Tr\u01b0\u1ee3t ti\u1ebfp m\u1ea5t " + Temper.penalty(n8, n) + " xu.");
        }
        Isekai.say(serverPlayer, "Ph\u00ed th\u1ef1c tr\u1ea3 " + n7 + " xu \u2022 C\u00f2n " + String.valueOf(journey.coin()) + " xu.");
        if (n8 < 10) {
            Isekai.btn(serverPlayer, bl2 ? "Xem c\u1ea5p ti\u1ebfp" : "Xem ph\u00ed v\u00e0 r\u00e8n l\u1ea1i", "polish");
        }
    }
}

