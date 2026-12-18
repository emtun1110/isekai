/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  top.theillusivec4.curios.api.CuriosApi
 *  top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler
 *  top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import vn.isekai.Bazaar;
import vn.isekai.Chime;
import vn.isekai.Constellation;
import vn.isekai.Economy;
import vn.isekai.Inlay;
import vn.isekai.Isekai;
import vn.isekai.Relics;
import vn.isekai.Retreat;
import vn.isekai.Season;
import vn.isekai.Stage;
import vn.isekai.Temper;
import vn.isekai.TowerKit;

final class Dawn {
    static final String[] JOB = new String[]{"", "H\u1ecfa ng\u1ecdc", "B\u0103ng ng\u1ecdc", "T\u1ea9y luy\u1ec7n", "Th\u1ee9c t\u1ec9nh", "Ph\u00e2n r\u00e3", "Chuy\u1ec3n c\u1ea5p", "Kh\u00f3a / m\u1edf", "\u1ea4n Nh\u1eadt", "\u1ea4n Nguy\u1ec7t", "G\u1ee1 ng\u1ecdc", "T\u1ea9y gi\u1eef m\u1ee9c cao"};
    static final int[] PRICE = new int[]{0, 160, 160, 100, 1200, 0, 500, 0, 350, 350, 50, 220};
    static final int[] COST = new int[]{0, 6, 6, 3, 25, 0, 10, 0, 9, 9, 0, 6};
    static final String[] NOTE = new String[]{"", "Th\u00eam 0,6% c\u00f4ng", "Th\u00eam 0,4% th\u1ee7", "Quay l\u1ea1i ch\u1ec9 s\u1ed1 c\u00f4ng t\u1eeb 0,2% t\u1edbi 1,2%", "Th\u00eam 1% c\u00f4ng v\u00e0 0,6% th\u1ee7", "M\u1ea5t m\u00f3n n\u00e0y v\u00e0 to\u00e0n b\u1ed9 ng\u1ecdc", "Tay ch\u00ednh nh\u1eadn c\u1ea5p r\u00e8n c\u1ee7a tay ph\u1ee5. Tay ph\u1ee5 v\u1ec1 +0", "B\u1ea3o v\u1ec7 kh\u1ecfi ph\u00e2n r\u00e3 v\u00e0 chuy\u1ec3n c\u1ea5p", "\u0110\u1ed5i \u1ea5n \u2022 3 m\u00f3n c\u00f9ng \u1ea5n th\u00eam 5% c\u00f4ng", "\u0110\u1ed5i \u1ea5n \u2022 3 m\u00f3n c\u00f9ng \u1ea5n th\u00eam 3% th\u1ee7", "G\u1ee1 h\u1ebft ng\u1ecdc, thu l\u1ea1i 3 m\u1ea3nh m\u1ed7i vi\u00ean", "Gi\u1eef ch\u1ec9 s\u1ed1 cao h\u01a1n gi\u1eefa l\u1ea7n m\u1edbi v\u00e0 c\u0169. V\u1eabn t\u1ed1n ph\u00ed n\u1ebfu kh\u00f4ng t\u0103ng."};
    static final Map<ServerPlayer, Quote> holds = new WeakHashMap<ServerPlayer, Quote>();

    Dawn() {
    }

    static int read(ItemStack itemStack, String string) {
        return itemStack.m_41783_() == null ? 0 : Math.max(0, Math.min(10, itemStack.m_41783_().m_128451_("ds" + string)));
    }

    static void put(ItemStack itemStack, String string, int n) {
        Inlay.beforeWrite(itemStack, string);
        itemStack.m_41784_().m_128405_("ds" + string, n);
    }

    static int tier(ItemStack itemStack) {
        return Math.max(TowerKit.tier(itemStack, 0, 7), Relics.tier(itemStack));
    }

    static int holes(ItemStack itemStack) {
        return Dawn.read(itemStack, "Fire") + Dawn.read(itemStack, "Ice");
    }

    static int cap(ItemStack itemStack) {
        return Math.min(4, 1 + Dawn.tier(itemStack) / 3);
    }

    static String stats(ItemStack itemStack) {
        return "Ng\u1ecdc " + Dawn.holes(itemStack) + "/" + Dawn.cap(itemStack) + " \u2022 H\u1ecfa " + Dawn.read(itemStack, "Fire") + " \u2022 B\u0103ng " + Dawn.read(itemStack, "Ice") + " \u2022 T\u1ea9y " + Dawn.read(itemStack, "Roll") + "/6" + (Dawn.read(itemStack, "Awake") > 0 ? " \u2022 Th\u1ee9c t\u1ec9nh" : "") + (Dawn.read(itemStack, "Seal") == 1 ? " \u2022 Nh\u1eadt" : (Dawn.read(itemStack, "Seal") == 2 ? " \u2022 Nguy\u1ec7t" : "")) + (Dawn.read(itemStack, "Lock") == 1 ? " \u2022 Kh\u00f3a" : "");
    }

    static void give(ServerPlayer serverPlayer, int n) {
        Isekai.set((Player)serverPlayer, "dsDust", (int)Math.max(0L, Math.min(1000000000L, (long)Isekai.val((Player)serverPlayer, "dsDust") + (long)n)));
    }

    static void record(ServerPlayer serverPlayer, String string) {
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        for (int i = 7; i >= 1; --i) {
            compoundTag.m_128359_("dsLog" + i, compoundTag.m_128461_("dsLog" + (i - 1)));
        }
        compoundTag.m_128359_("dsLog0", string);
    }

    static void award(CompoundTag compoundTag, Stage stage, ServerPlayer serverPlayer) {
        Stage.award(compoundTag, stage);
        Season.advance(serverPlayer, 0);
        if (stage.risk && stage.boss) {
            Constellation.weekly(serverPlayer, Constellation.week(), true);
        }
        int n = 1 + Math.min(5, stage.n / 100) + (stage.risk ? 2 : 0) + (stage.local % 25 == 0 ? 2 : 0);
        Dawn.give(serverPlayer, n);
        Dawn.record(serverPlayer, "Boss T" + String.valueOf(stage.depth) + "  +" + n + " m\u1ea3nh");
        if (stage.local % 25 == 0) {
            Isekai.book((Player)serverPlayer).add("coin", 25 + Math.min(500, stage.n) / 2);
            Isekai.say(serverPlayer, "\u00a76R\u01b0\u01a1ng m\u1ed1c \u2022 +" + (25 + Math.min(500, stage.n) / 2) + " xu \u2022 +" + n + " m\u1ea3nh");
        }
    }

    static int points(ItemStack itemStack, boolean bl) {
        int n = bl ? 6 * Dawn.read(itemStack, "Fire") + 2 * Dawn.read(itemStack, "Roll") + 10 * Dawn.read(itemStack, "Awake") : 4 * Dawn.read(itemStack, "Ice") + 6 * Dawn.read(itemStack, "Awake");
        return n + (Dawn.read(itemStack, "Seal") == (bl ? 1 : 2) ? 1000 : 0);
    }

    static double boost(ServerPlayer serverPlayer, boolean bl) {
        int n = 0;
        ItemStack itemStack = serverPlayer.m_21205_();
        ItemStack itemStack2 = serverPlayer.m_21206_();
        if (TowerKit.tier(itemStack, 0, 3) > 0 || TowerKit.tier(itemStack, 6, 6) > 0) {
            n += Dawn.points(itemStack, bl);
        }
        if (TowerKit.tier(itemStack2, 6, 6) > 0 && TowerKit.tier(itemStack, 6, 6) == 0) {
            n += Dawn.points(itemStack2, bl);
        }
        for (ItemStack itemStack3 : serverPlayer.m_150109_().f_35975_) {
            if (Relics.tier(itemStack3) <= 0 && TowerKit.tier(itemStack3, 7, 7) <= 0) continue;
            n += Dawn.points(itemStack3, bl);
        }
        Iterator iterator = CuriosApi.getCuriosInventory((LivingEntity)serverPlayer).resolve().orElse(null);
        if (iterator != null) {
            for (int i = 4; i <= 5; ++i) {
                ICurioStacksHandler iCurioStacksHandler = (ICurioStacksHandler)iterator.getCurios().get(i == 4 ? "ring" : "necklace");
                if (iCurioStacksHandler == null) continue;
                IDynamicStackHandler iDynamicStackHandler = iCurioStacksHandler.getStacks();
                int n2 = 0;
                for (int j = 0; j < iDynamicStackHandler.getSlots(); ++j) {
                    ItemStack itemStack4 = iDynamicStackHandler.getStackInSlot(j);
                    if (TowerKit.tier(itemStack4, i, i) <= 0) continue;
                    n2 = Math.max(n2, Dawn.points(itemStack4, bl));
                }
                n += n2;
            }
        }
        int n3 = n % 1000 + (n / 1000 >= 3 ? (bl ? 50 : 30) : 0);
        int n4 = Isekai.val((Player)serverPlayer, "dsPath");
        int n5 = Math.min(10, Isekai.book((Player)serverPlayer).best().min(BigInteger.valueOf(500L)).intValue() / 50);
        if (n4 == (bl ? 1 : 2)) {
            n3 += n5 * (bl ? 6 : 4) + Season.rank(serverPlayer) * (bl ? 10 : 6);
        }
        return (double)Math.min(bl ? 300 : 170, n3) / 1000.0;
    }

    static String diff(int n) {
        return (n < 0 ? "\u2212" : "+") + Season.fmt(Math.abs(n));
    }

    static void show(ServerPlayer serverPlayer) {
        int n;
        ItemStack itemStack = serverPlayer.m_21205_();
        ItemStack itemStack2 = serverPlayer.m_21206_();
        Isekai.say(serverPlayer, "\u00a7bX\u01b0\u1edfng \u2022 " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
        if (Dawn.tier(itemStack) == 0) {
            Isekai.say(serverPlayer, "C\u1ea7m trang b\u1ecb th\u00e1p \u1edf tay ch\u00ednh. \u0110\u1ed3 so s\u00e1nh \u0111\u1eb7t \u1edf tay ph\u1ee5.");
        } else {
            Isekai.say(serverPlayer, "Ch\u00ednh \u2022 " + itemStack.m_41786_().getString() + "  +" + Economy.plus(itemStack) + " \u2022 B\u1eadc " + Dawn.tier(itemStack));
            Isekai.say(serverPlayer, Dawn.stats(itemStack));
            if (Dawn.tier(itemStack2) > 0) {
                int n2 = Dawn.points(itemStack, true) % 1000 - Dawn.points(itemStack2, true) % 1000;
                n = Dawn.points(itemStack, false) % 1000 - Dawn.points(itemStack2, false) % 1000;
                Isekai.say(serverPlayer, "Ch\u00ednh so v\u1edbi ph\u1ee5 \u2022 Ri\u00eang x\u01b0\u1edfng tr\u01b0\u1edbc c\u1ed9ng h\u01b0\u1edfng \u2022 C\u00f4ng " + Dawn.diff(n2) + " \u2022 Th\u1ee7 " + Dawn.diff(n));
                Isekai.say(serverPlayer, "Ph\u1ee5 \u2022 " + itemStack2.m_41786_().getString() + "  +" + Economy.plus(itemStack2) + " \u2022 B\u1eadc " + Dawn.tier(itemStack2));
                Isekai.say(serverPlayer, Dawn.stats(itemStack2));
            }
        }
        String[] stringArray = new String[26];
        stringArray[24] = "T\u1ea9y gi\u1eef m\u1ee9c cao";
        stringArray[25] = "gem11";
        for (n = 1; n <= 10; ++n) {
            stringArray[2 * n - 2] = JOB[n];
            stringArray[2 * n - 1] = "gem" + n;
        }
        stringArray[20] = "R\u00e8n sao";
        stringArray[21] = "polish";
        stringArray[22] = "C\u1eeda h\u00e0ng";
        stringArray[23] = "shop";
        Isekai.btn(serverPlayer, stringArray);
    }

    static String block(ServerPlayer serverPlayer, int n, ItemStack itemStack, ItemStack itemStack2) {
        if (Dawn.tier(itemStack) == 0 || itemStack.m_41613_() != 1) {
            return "C\u1ea7m m\u1ed9t trang b\u1ecb th\u00e1p \u1edf tay ch\u00ednh.";
        }
        if (n <= 2 && Dawn.holes(itemStack) >= Dawn.cap(itemStack)) {
            return "\u0110\u00e3 \u0111\u1ea7y \u00f4 ng\u1ecdc.";
        }
        if (n == 4 && (Economy.plus(itemStack) < 5 || Dawn.read(itemStack, "Awake") > 0)) {
            return "C\u1ea7n \u0111\u1ed3 +5 tr\u1edf l\u00ean ch\u01b0a th\u1ee9c t\u1ec9nh.";
        }
        if ((n == 5 || n == 6) && Dawn.read(itemStack, "Lock") != 0) {
            return "H\u00e3y m\u1edf kh\u00f3a m\u00f3n ch\u00ednh.";
        }
        if (n == 5 && (Economy.plus(itemStack) > 0 || Dawn.read(itemStack, "Awake") != 0)) {
            return "Kh\u00f4ng ph\u00e2n r\u00e3 \u0111\u1ed3 \u0111\u00e3 r\u00e8n ho\u1eb7c th\u1ee9c t\u1ec9nh.";
        }
        if (n == 6 && (Dawn.tier(itemStack2) == 0 || itemStack2.m_41613_() != 1 || Dawn.read(itemStack2, "Lock") != 0 || Economy.plus(itemStack2) == 0 || Economy.plus(itemStack) != 0 || Dawn.read(itemStack2, "Awake") > 0)) {
            return "Tay ch\u00ednh +0. Tay ph\u1ee5 ph\u1ea3i c\u00f3 c\u1ea5p r\u00e8n, ch\u01b0a kh\u00f3a, ch\u01b0a th\u1ee9c t\u1ec9nh.";
        }
        if ((n == 8 || n == 9) && Dawn.read(itemStack, "Seal") == n - 7) {
            return "\u0110\u00e3 c\u00f3 \u1ea5n n\u00e0y.";
        }
        if (n == 11 && Dawn.read(itemStack, "Roll") >= 6) {
            return "\u0110\u00e3 \u0111\u1ea1t m\u1ee9c t\u1ea9y cao nh\u1ea5t.";
        }
        if (n == 10 && Dawn.holes(itemStack) == 0) {
            return "Ch\u01b0a c\u00f3 ng\u1ecdc.";
        }
        if (Isekai.val((Player)serverPlayer, "dsDust") < COST[n] || Isekai.book((Player)serverPlayer).coin().compareTo(BigInteger.valueOf(PRICE[n])) < 0) {
            return "Ch\u01b0a \u0111\u1ee7 xu ho\u1eb7c m\u1ea3nh.";
        }
        return null;
    }

    static void craft(ServerPlayer serverPlayer, int n, boolean bl, Quote quote) {
        ItemStack itemStack = serverPlayer.m_21205_();
        ItemStack itemStack2 = serverPlayer.m_21206_();
        if (!(!bl || quote != null && quote.i == n && System.nanoTime() - quote.time <= 30000000000L && ItemStack.m_41728_((ItemStack)quote.primary, (ItemStack)itemStack) && ItemStack.m_41728_((ItemStack)quote.other, (ItemStack)itemStack2))) {
            Isekai.say(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i m\u00f3n ho\u1eb7c qu\u00e1 30 gi\u00e2y. Ch\u01b0a thu ph\u00ed.");
            return;
        }
        int n2 = 2 + Dawn.tier(itemStack) * 2;
        String string = Dawn.block(serverPlayer, n, itemStack, itemStack2);
        Isekai.say(serverPlayer, JOB[n] + " \u2022 " + PRICE[n] + " xu \u2022 " + COST[n] + " m\u1ea3nh");
        Isekai.say(serverPlayer, NOTE[n] + (String)(n == 5 ? " \u2022 Nh\u1eadn " + n2 + " m\u1ea3nh" : ""));
        if (string != null) {
            Isekai.say(serverPlayer, "\u00a7e" + string);
            return;
        }
        if (!bl) {
            Isekai.say(serverPlayer, "M\u00f3n ch\u00ednh \u2022 " + itemStack.m_41786_().getString());
            if (n == 6) {
                Isekai.say(serverPlayer, "Ngu\u1ed3n \u2022 " + itemStack2.m_41786_().getString() + " +" + Economy.plus(itemStack2));
            }
            holds.put(serverPlayer, new Quote(n, itemStack.m_41777_(), itemStack2.m_41777_(), System.nanoTime()));
            Isekai.btn(serverPlayer, n == 5 ? "M\u1ea5t \u0111\u1ed3 \u2022 Ph\u00e2n r\u00e3" : "X\u00e1c nh\u1eadn", "work" + n);
            return;
        }
        if (PRICE[n] > 0 && !Isekai.book((Player)serverPlayer).spend(PRICE[n])) {
            return;
        }
        Dawn.give(serverPlayer, -COST[n]);
        switch (n) {
            case 1: {
                Dawn.put(itemStack, "Fire", Dawn.read(itemStack, "Fire") + 1);
                break;
            }
            case 2: {
                Dawn.put(itemStack, "Ice", Dawn.read(itemStack, "Ice") + 1);
                break;
            }
            case 3: {
                Dawn.put(itemStack, "Roll", ThreadLocalRandom.current().nextInt(1, 7));
                break;
            }
            case 4: {
                Dawn.put(itemStack, "Awake", 1);
                break;
            }
            case 5: {
                Dawn.give(serverPlayer, n2);
                itemStack.m_41774_(1);
                break;
            }
            case 6: {
                Temper.write(itemStack, Economy.plus(itemStack2), Temper.fails(itemStack2));
                Temper.write(itemStack2, 0, 0);
                break;
            }
            case 7: {
                Dawn.put(itemStack, "Lock", 1 - Dawn.read(itemStack, "Lock"));
                break;
            }
            case 8: 
            case 9: {
                Dawn.put(itemStack, "Seal", n - 7);
                break;
            }
            case 11: {
                Dawn.put(itemStack, "Roll", Math.max(Dawn.read(itemStack, "Roll"), ThreadLocalRandom.current().nextInt(1, 7)));
                break;
            }
            case 10: {
                Dawn.give(serverPlayer, 3 * Dawn.holes(itemStack));
                Dawn.put(itemStack, "Fire", 0);
                Dawn.put(itemStack, "Ice", 0);
            }
        }
        Dawn.record(serverPlayer, JOB[n] + "  \u2212" + PRICE[n] + " xu");
        serverPlayer.m_150109_().m_6596_();
        Chime.sound(serverPlayer, "block.amethyst_block.chime", 1.3f);
        Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 x\u1eed l\u00fd \u2022 C\u00f2n " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh");
        if (n != 5) {
            Isekai.say(serverPlayer, Dawn.stats(itemStack));
        }
    }

    static void vault(ServerPlayer serverPlayer, String string) {
        ItemStack itemStack;
        String string2;
        int n;
        int n2;
        CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
        int n3 = Constellation.pages(Constellation.steps(serverPlayer));
        int n4 = n2 = string.equals("vault") ? 1 : Integer.parseInt(string.substring(5));
        if (string.startsWith("vault")) {
            n2 = Math.min(n3, n2);
        } else {
            n = n2;
            if ((n2 = (n - 1) / 6 + 1) > n3) {
                Isekai.say(serverPlayer, "\u00d4 t\u1ee7 ch\u01b0a m\u1edf. Ho\u00e0n th\u00e0nh ch\u1eb7ng 3, 6, 12 \u1edf Tinh l\u1ed9.");
                Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "T\u1ee7", "vault");
                return;
            }
            string2 = "vtVault" + n;
            itemStack = serverPlayer.m_21205_();
            ItemStack itemStack2 = ItemStack.m_41712_((CompoundTag)compoundTag.m_128469_(string2));
            if (string.startsWith("stash") && !compoundTag.m_128441_(string2) && Dawn.tier(itemStack) > 0 && itemStack.m_41613_() == 1) {
                compoundTag.m_128365_(string2, (Tag)itemStack.m_41739_(new CompoundTag()));
                itemStack.m_41774_(1);
                serverPlayer.m_150109_().m_6596_();
                Dawn.record(serverPlayer, "C\u1ea5t \u0111\u1ed3 \u2022 \u00d4 " + n);
            } else if (string.startsWith("fetch") && itemStack.m_41619_() && Dawn.tier(itemStack2) > 0) {
                serverPlayer.m_21008_(InteractionHand.MAIN_HAND, itemStack2);
                compoundTag.m_128473_(string2);
                serverPlayer.m_150109_().m_6596_();
                Dawn.record(serverPlayer, "L\u1ea5y \u0111\u1ed3 \u2022 \u00d4 " + n);
            } else {
                Isekai.say(serverPlayer, "C\u1ea5t \u0111\u1ed3 th\u00e1p tr\u00ean tay ch\u00ednh. Khi l\u1ea5y \u0111\u1ed3, h\u00e3y \u0111\u1ec3 tr\u1ed1ng tay ch\u00ednh.");
            }
        }
        Isekai.say(serverPlayer, "T\u1ee7 " + n2 + "/" + n3 + " \u2022 " + n3 * 6 + " \u00f4 \u2022 L\u1ea5y \u0111\u1ed3 khi tay ch\u00ednh tr\u1ed1ng.");
        for (n = 6 * (n2 - 1) + 1; n <= 6 * n2; ++n) {
            string2 = "vtVault" + n;
            itemStack = ItemStack.m_41712_((CompoundTag)compoundTag.m_128469_(string2));
            Isekai.btn(serverPlayer, "\u00d4 " + n + (String)(compoundTag.m_128441_(string2) ? " \u2022 " + itemStack.m_41786_().getString() + " +" + Economy.plus(itemStack) : " \u2022 C\u1ea5t \u0111\u1ed3"), (compoundTag.m_128441_(string2) ? "fetch" : "stash") + n);
        }
        if (n3 > 1) {
            Isekai.btn(serverPlayer, "Trang tr\u01b0\u1edbc", "vault" + (n2 == 1 ? n3 : n2 - 1), "Trang sau", "vault" + (n2 == n3 ? 1 : n2 + 1));
        }
        Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "X\u01b0\u1edfng", "atelier", "C\u1eeda h\u00e0ng", "shop");
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        Quote quote = holds.remove(serverPlayer);
        if (!string.matches("weekly[0-3]?|study[1-5]|vault[1-4]?|(stash|fetch)([1-9]|1[0-9]|2[0-4])|atelier|ledger|hero|grove|seed|pick|path[123]|(gem|work)(1[01]|[1-9])")) {
            return false;
        }
        Bazaar.pending.remove(serverPlayer);
        Economy.pending.remove(serverPlayer);
        if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "H\u00e3y r\u1eddi th\u00e1p v\u00e0 v\u1ec1 ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
            return true;
        }
        if (string.startsWith("weekly") || string.startsWith("study")) {
            Season.menu(serverPlayer, string);
        } else if (string.matches("vault[1-4]?|(stash|fetch)([1-9]|1[0-9]|2[0-4])")) {
            Dawn.vault(serverPlayer, string);
        } else if (string.equals("atelier")) {
            Dawn.show(serverPlayer);
        } else if (string.equals("ledger")) {
            Isekai.say(serverPlayer, "\u00a7b8 ho\u1ea1t \u0111\u1ed9ng g\u1ea7n nh\u1ea5t \u2022 " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh");
            for (int i = 0; i < 8; ++i) {
                String string2 = Isekai.data((Player)serverPlayer).m_128461_("dsLog" + i);
                if (string2.isBlank()) continue;
                Isekai.say(serverPlayer, string2);
            }
            Isekai.btn(serverPlayer, "X\u01b0\u1edfng", "atelier", "C\u1eeda h\u00e0ng", "shop");
        } else if (string.equals("hero") || string.startsWith("path")) {
            if (string.startsWith("path")) {
                Isekai.set((Player)serverPlayer, "dsPath", string.charAt(4) - 48);
            }
            int n = Isekai.val((Player)serverPlayer, "dsPath");
            Isekai.say(serverPlayer, "\u00a76" + (new String[]{"Ch\u01b0a ch\u1ecdn", "Ti\u00ean phong", "H\u1ed9 v\u1ec7", "Th\u01b0\u01a1ng nh\u00e2n"})[Math.min(3, Math.max(0, n))] + " \u2022 \u0110\u1ed5i mi\u1ec5n ph\u00ed ngo\u00e0i th\u00e1p");
            Isekai.say(serverPlayer, "M\u1ed7i 50 t\u1ea7ng, t\u1ed1i \u0111a 10 b\u1eadc \u2022 Ti\u00ean phong +0,6% c\u00f4ng ho\u1eb7c H\u1ed9 v\u1ec7 +0,4% th\u1ee7 m\u1ed7i b\u1eadc.");
            Isekai.say(serverPlayer, "Th\u01b0\u01a1ng nh\u00e2n t\u0103ng " + (10 + 2 * Season.rank(serverPlayer)) + "% ti\u1ec1n b\u00e1n n\u00f4ng s\u1ea3n. \u0110\u1ed5i h\u01b0\u1edbng s\u1ebd m\u1ea5t hi\u1ec7u \u1ee9ng c\u0169.");
            Isekai.say(serverPlayer, "T\u1ed5ng th\u01b0\u1edfng x\u01b0\u1edfng v\u00e0 t\u00e0i n\u0103ng trong th\u00e1p \u2022 C\u00f4ng " + (double)Math.round(Dawn.boost(serverPlayer, true) * 1000.0) / 10.0 + "% \u2022 Th\u1ee7 " + (double)Math.round(Dawn.boost(serverPlayer, false) * 1000.0) / 10.0 + "%");
            Isekai.btn(serverPlayer, "Tu\u1ea7n \u2022 Chuy\u00ean m\u00f4n", "weekly", "Ti\u00ean phong", "path1", "H\u1ed9 v\u1ec7", "path2", "Th\u01b0\u01a1ng nh\u00e2n", "path3", "V\u01b0\u1eddn M\u00e2y", "grove", "C\u1eeda h\u00e0ng", "shop");
        } else if (string.matches("grove|seed|pick")) {
            if (!Retreat.here(serverPlayer)) {
                Isekai.say(serverPlayer, "\u0110\u1ebfn \u0110\u1ea3o M\u00e2y \u0110\u00e0o \u0111\u1ec3 ch\u0103m c\u00e2y.");
                Isekai.btn(serverPlayer, "B\u1ebfn M\u00e2y \u0110\u00e0o", "maydao");
                return true;
            }
            int n = Economy.day();
            int n2 = Isekai.val((Player)serverPlayer, "dsSeed");
            if (string.equals("seed") && n2 == 0) {
                n2 = n;
                Isekai.set((Player)serverPlayer, "dsSeed", n);
            }
            if (string.equals("pick") && n2 > 0 && n > n2) {
                Isekai.set((Player)serverPlayer, "dsSeed", 0);
                Season.advance(serverPlayer, 1);
                n2 = 0;
                Dawn.give(serverPlayer, 4);
                Isekai.book((Player)serverPlayer).add("coin", 55);
                Isekai.fx(serverPlayer, "regeneration", 15, 0);
                Dawn.record(serverPlayer, "V\u01b0\u1eddn M\u00e2y  +55 xu  +4 m\u1ea3nh");
                Isekai.say(serverPlayer, "\u00a7aThu ho\u1ea1ch \u2022 55 xu, 4 m\u1ea3nh, h\u1ed3i ph\u1ee5c 15 gi\u00e2y.");
            }
            Isekai.say(serverPlayer, n2 == 0 ? "Gieo \u0111\u00e0o mi\u1ec5n ph\u00ed \u2022 Thu ho\u1ea1ch t\u1eeb 0h ng\u00e0y h\u00f4m sau." : (n2 == n ? "C\u00e2y \u0111ang l\u1edbn \u2022 Ch\u1edd \u0111\u1ebfn 0h VN." : "\u0110\u00e0o \u0111\u00e3 ch\u00edn, c\u00f3 th\u1ec3 thu ho\u1ea1ch."));
            Isekai.btn(serverPlayer, n2 == 0 ? "Gieo \u0111\u00e0o" : "Thu ho\u1ea1ch", n2 == 0 ? "seed" : "pick", "V\u1ec1 \u0111\u1ea3o", "maydao");
        } else {
            boolean bl = string.startsWith("work");
            Dawn.craft(serverPlayer, Integer.parseInt(string.substring(bl ? 4 : 3)), bl, quote);
            Isekai.btn(serverPlayer, "X\u01b0\u1edfng", "atelier", "C\u1eeda h\u00e0ng", "shop");
        }
        return true;
    }

    record Quote(int i, ItemStack primary, ItemStack other, long time) {
    }
}

