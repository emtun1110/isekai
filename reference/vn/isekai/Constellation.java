/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.StringTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import vn.isekai.Bazaar;
import vn.isekai.Chime;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.Rarity;
import vn.isekai.Retreat;
import vn.isekai.Season;
import vn.isekai.Stage;
import vn.isekai.TowerKit;
import vn.isekai.Village;

final class Constellation {
    static final String[] SKY = new String[]{"Thi\u00ean Lang", "B\u1ea1ch \u0110i\u1ec3u", "Nam Th\u1eadp T\u1ef1", "Thi\u00ean C\u1ea7m", "\u0110\u1ea1i H\u00f9ng", "L\u1ea1p H\u1ed9", "Ti\u1ec3u H\u00f9ng", "Thi\u00ean \u01afng", "Thi\u00ean Long", "Ph\u01b0\u1ee3ng Ho\u00e0ng", "B\u1eafc Mi\u1ec7n", "Thi\u00ean M\u00e3"};
    static final String[] TASK = new String[]{"H\u1ea1 boss m\u1edbi", "Thu ho\u1ea1ch \u0111\u00e0o", "B\u00e1n l\u00f4 n\u00f4ng s\u1ea3n", "Ph\u1ea3n k\u00edch boss", "C\u00e2u \u0111\u01b0\u1ee3c c\u00e1", "Giao \u0111\u01a1n \u0111\u1ea3o"};
    static final String[] OATH = new String[]{"Ch\u1edbp b\u1ea1c \u2022 Ph\u1ea3n k\u00edch trong 2 gi\u00e2y \u0111\u1ea7u", "Song k\u00edch \u2022 2 ph\u1ea3n k\u00edch trong m\u1ed9t pha", "V\u0169 \u0111i\u1ec7u \u2022 N\u00e9 3 chi\u00eau li\u00ean ti\u1ebfp", "Tr\u0103ng t\u00e0n \u2022 Ph\u1ea3n k\u00edch khi boss c\u00f2n t\u1ed1i \u0111a 50% HP"};
    static final int[] FLOOR = new int[]{30, 100, 250};
    static final int[] VOUCHERS = new int[]{2, 5, 10};
    static final int[] COINS = new int[]{650, 1450, 3000};
    static final int[] DUST = new int[]{15, 35, 65};
    static final Map<ServerPlayer, Confirm> quotes = new WeakHashMap<ServerPlayer, Confirm>();

    Constellation() {
    }

    static int steps(ServerPlayer serverPlayer) {
        return Math.max(0, Isekai.val((Player)serverPlayer, "azSteps"));
    }

    static int pages(int n) {
        return n >= 12 ? 4 : (n >= 6 ? 3 : (n >= 3 ? 2 : 1));
    }

    static int tickets(ServerPlayer serverPlayer) {
        return Math.max(0, Isekai.val((Player)serverPlayer, "azTickets"));
    }

    static int addCap(int n, int n2) {
        return (int)Math.min(Integer.MAX_VALUE, (long)n + (long)n2);
    }

    static void grant(ServerPlayer serverPlayer, int n) {
        Isekai.set((Player)serverPlayer, "azTickets", Constellation.addCap(Constellation.tickets(serverPlayer), n));
    }

    static int target(int n, int n2) {
        int n3 = n % 12;
        int n4 = Math.min(3, n / 12);
        int n5 = n3 / 4 + n4;
        return switch (n2) {
            case 0 -> 1 + n5 / 2 + n3 % 2;
            case 3 -> 4 + 2 * n5 + n3 % 4;
            case 1 -> {
                if (n3 % 3 == 2) {
                    yield 1 + n5 / 3;
                }
                yield 0;
            }
            case 2 -> {
                if (n3 % 3 == 0) {
                    yield 4 + n5;
                }
                yield 0;
            }
            case 4 -> {
                if (n3 % 3 != 2) {
                    yield 8 + 2 * n5 + n3 % 4;
                }
                yield 0;
            }
            case 5 -> {
                if (n3 % 3 != 0) {
                    yield 3 + n5 + n3 % 2;
                }
                yield 0;
            }
            default -> 0;
        };
    }

    static int progress(ServerPlayer serverPlayer, int n) {
        return Math.max(0, Isekai.val((Player)serverPlayer, "azP" + n));
    }

    static int done(ServerPlayer serverPlayer, int n) {
        int n2 = 0;
        for (int i = 0; i < 6; ++i) {
            int n3 = Constellation.target(n, i);
            if (n3 <= 0 || Constellation.progress(serverPlayer, i) < n3) continue;
            ++n2;
        }
        return n2;
    }

    static void social(ServerPlayer serverPlayer, int n) {
        Isekai.activity(serverPlayer, n);
        if (n == 4 || n == 5) {
            Constellation.advance(serverPlayer, n);
            Village.activity(serverPlayer, n);
        }
    }

    static void advance(ServerPlayer serverPlayer, int n) {
        int n2;
        int n3 = Constellation.steps(serverPlayer);
        int n4 = Constellation.target(n3, n);
        if (n4 == 0 || n3 == Integer.MAX_VALUE) {
            return;
        }
        int n5 = Constellation.progress(serverPlayer, n);
        if (n5 >= n4) {
            return;
        }
        Isekai.set((Player)serverPlayer, "azP" + n, n5 + 1);
        if (n5 + 1 != n4) {
            return;
        }
        if (Constellation.done(serverPlayer, n3) < 2) {
            Isekai.bar(serverPlayer, "\u00a7b\u2726 " + SKY[n3 % 12] + " \u2022 1/2 \u2022 " + TASK[n]);
            return;
        }
        int n6 = n3 + 1;
        Isekai.set((Player)serverPlayer, "azSteps", n6);
        for (n2 = 0; n2 < 6; ++n2) {
            Isekai.set((Player)serverPlayer, "azP" + n2, 0);
        }
        n2 = 2 + n3 % 12 / 4;
        int n7 = n6 % 12 == 0 ? 3 : (n6 % 3 == 0 ? 1 : 0);
        Dawn.give(serverPlayer, n2);
        if (n7 > 0) {
            Constellation.grant(serverPlayer, n7);
        }
        String string = SKY[n3 % 12] + " \u2022 +" + n2 + " m\u1ea3nh" + (String)(n7 > 0 ? " \u2022 +" + n7 + " v\u00e9 sao" : "");
        if (Constellation.pages(n6) > Constellation.pages(n3)) {
            string = string + " \u2022 T\u1ee7 " + Constellation.pages(n6) * 6 + " \u00f4";
        }
        Dawn.record(serverPlayer, string);
        Isekai.bar(serverPlayer, "\u00a76\u2726 " + string);
        Chime.sound(serverPlayer, "block.amethyst_block.chime", 1.4f);
    }

    static int week() {
        return Bazaar.week(Economy.day());
    }

    static void weekly(ServerPlayer serverPlayer, int n, boolean bl) {
        String string;
        CompoundTag compoundTag = Season.progress(Isekai.data((Player)serverPlayer), n);
        String string2 = string = bl ? "azRisk" : "azOath";
        if (compoundTag.m_128451_(string) != 0) {
            return;
        }
        compoundTag.m_128405_(string, 1);
        Constellation.grant(serverPlayer, 1);
        Dawn.give(serverPlayer, 6);
        String string3 = (bl ? "Li\u1ec1u l\u0129nh" : "Th\u1eed t\u00e0i") + " \u2022 +1 v\u00e9 sao \u2022 +6 m\u1ea3nh";
        Dawn.record(serverPlayer, string3);
        Isekai.bar(serverPlayer, "\u00a76\u2726 " + string3);
    }

    static void show(ServerPlayer serverPlayer) {
        int n = Constellation.steps(serverPlayer);
        int n2 = n % 12;
        Isekai.say(serverPlayer, "\u00a7b\u2726 TINH L\u1ed8 \u2022 V\u00f2ng " + (n / 12 + 1) + " \u2022 " + (n2 + 1) + "/12 \u2022 " + SKY[n2]);
        Isekai.say(serverPlayer, "\u00a76" + Constellation.tickets(serverPlayer) + " v\u00e9 sao \u2022 " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh \u2022 " + Isekai.val((Player)serverPlayer, "skyToken") + " \u1ea5n luy\u1ec7n");
        Isekai.say(serverPlayer, "Xong 2 m\u1ee5c b\u1ea5t k\u1ef3 s\u1ebd t\u1ef1 sang ch\u1eb7ng. Kh\u00f4ng h\u1ebft h\u1ea1n.");
        for (int n3 : new int[]{0, 3, 1, 2, 4, 5}) {
            int n4 = Constellation.target(n, n3);
            if (n4 == 0) continue;
            Isekai.say(serverPlayer, (Constellation.progress(serverPlayer, n3) >= n4 ? "\u00a7a\u2713 " : "\u00a7f\u2022 ") + TASK[n3] + "   " + Constellation.progress(serverPlayer, n3) + "/" + n4);
        }
        Isekai.say(serverPlayer, "Th\u01b0\u1edfng " + (2 + n2 / 4) + " m\u1ea3nh" + (n2 == 11 ? " v\u00e0 3 v\u00e9 sao" : (n2 % 3 == 2 ? " v\u00e0 1 v\u00e9 sao" : "")) + " \u2022 T\u1ee7 hi\u1ec7n c\u00f3 " + Constellation.pages(n) * 6 + " \u00f4");
        Isekai.btn(serverPlayer, "Th\u1eed t\u00e0i tu\u1ea7n", "azweek", "\u0110\u00fac \u0111\u1ed3 theo m\u1eabu", "azcraft", "\u0110\u1ed5i \u1ea5n d\u01b0", "aztoken", "T\u1ee7 c\u00e1 nh\u00e2n", "vault", "H\u00e0nh tr\u00ecnh", "azmap", "C\u1eeda h\u00e0ng", "shop");
    }

    static void info(ServerPlayer serverPlayer) {
        int n = Constellation.steps(serverPlayer);
        Isekai.say(serverPlayer, "\u00a76V\u00f2ng \u0111\u00e3 xong \u2022 " + n / 12 + " \u2022 T\u1ed5ng " + n + " ch\u1eb7ng");
        for (int i = 0; i < 12; i += 2) {
            Isekai.say(serverPlayer, Constellation.mark(n, i) + "    " + Constellation.mark(n, i + 1));
        }
        Isekai.say(serverPlayer, "M\u1ed1c 3, 6, 9 m\u1ed7i m\u1ed1c 1 v\u00e9. M\u1ed1c 12 cho 3 v\u00e9. L\u1eb7p m\u1ed7i v\u00f2ng.");
        Isekai.say(serverPlayer, "M\u1edf 6 \u00f4 t\u1ee7 \u1edf ch\u1eb7ng 3, 6 v\u00e0 12 c\u1ee7a v\u00f2ng \u0111\u1ea7u. Gi\u1eef v\u0129nh vi\u1ec5n.");
        Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "\u0110\u00fac \u0111\u1ed3", "azcraft");
    }

    static String mark(int n, int n2) {
        return (n2 < n % 12 ? "\u00a7a\u2713 " : (n2 == n % 12 ? "\u00a76\u2192 " : "\u00a77\u2022 ")) + SKY[n2];
    }

    static void weekView(ServerPlayer serverPlayer) {
        int n = Constellation.week();
        CompoundTag compoundTag = Season.progress(Isekai.data((Player)serverPlayer), n);
        Isekai.say(serverPlayer, "\u00a76Th\u1eed t\u00e0i \u2022 T\u1eeb boss 20, t\u00ednh c\u1ea3 luy\u1ec7n");
        Isekai.say(serverPlayer, OATH[Math.floorMod(n, 4)]);
        Isekai.say(serverPlayer, compoundTag.m_128451_("azOath") == 0 ? "\u00a7e\u0110ang ch\u1edd ho\u00e0n th\u00e0nh" : "\u00a7a\u0110\u00e3 nh\u1eadn tu\u1ea7n n\u00e0y");
        Isekai.say(serverPlayer, "\u00a7bV\u00f4 h\u1ea1n \u2022 H\u1ea1 m\u1ed9t boss m\u1edbi \u1edf Li\u1ec1u l\u0129nh");
        Isekai.say(serverPlayer, compoundTag.m_128451_("azRisk") == 0 ? "\u00a7e\u0110ang ch\u1edd ho\u00e0n th\u00e0nh" : "\u00a7a\u0110\u00e3 nh\u1eadn tu\u1ea7n n\u00e0y");
        Isekai.say(serverPlayer, "T\u1ef1 nh\u1eadn 1 v\u00e9 sao v\u00e0 6 m\u1ea3nh m\u1ed7i m\u1ee5c. \u0110\u1ed5i 0h th\u1ee9 Hai gi\u1edd VN.");
        Isekai.say(serverPlayer, "Ti\u1ebfp theo \u2022 " + OATH[Math.floorMod(n + 1, 4)]);
        Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "Tu\u1ea7n \u2022 Chuy\u00ean m\u00f4n", "weekly", "C\u1eeda h\u00e0ng", "shop");
    }

    static boolean unlocked(ServerPlayer serverPlayer, int n) {
        return Isekai.book((Player)serverPlayer).best().compareTo(BigInteger.valueOf(FLOOR[n])) >= 0;
    }

    static void craft(ServerPlayer serverPlayer) {
        Isekai.say(serverPlayer, "\u00a76\u0110\u00fac \u0111\u1ed3 \u2022 Ch\u1ecdn b\u1eadc, sau \u0111\u00f3 ch\u1ecdn m\u1eabu");
        Isekai.say(serverPlayer, Constellation.tickets(serverPlayer) + " v\u00e9 \u2022 " + Isekai.val((Player)serverPlayer, "dsDust") + " m\u1ea3nh \u2022 " + String.valueOf(Isekai.book((Player)serverPlayer).coin()) + " xu");
        for (int i = 0; i < 3; ++i) {
            Isekai.say(serverPlayer, "T" + FLOOR[i] + " \u2022 " + VOUCHERS[i] + " v\u00e9, " + DUST[i] + " m\u1ea3nh, " + COINS[i] + " xu");
            Isekai.btn(serverPlayer, Rarity.NAME[i + 3] + (Constellation.unlocked(serverPlayer, i) ? "" : " \u2022 Ch\u01b0a m\u1edf"), "azlist" + i + "0");
        }
        Isekai.btn(serverPlayer, "V\u1ec1 Tinh l\u1ed9", "az");
    }

    static ItemStack make(int n, int n2) {
        ItemStack itemStack = TowerKit.make(new Stage(BigInteger.ONE, false, false), n, n2 + 4);
        if (itemStack.m_41619_()) {
            return itemStack;
        }
        itemStack.m_41784_().m_128359_("vtFloor", "Tinh l\u1ed9");
        CompoundTag compoundTag = itemStack.m_41698_("display");
        ListTag listTag = compoundTag.m_128437_("Lore", 8);
        if (listTag.size() > 1) {
            listTag.set(1, (Tag)StringTag.m_129297_((String)TowerKit.json("Tinh l\u1ed9 \u2022 \u0110\u00fac theo m\u1eabu", "#61e2cd")));
        }
        compoundTag.m_128365_("Lore", (Tag)listTag);
        return itemStack;
    }

    static boolean route(ServerPlayer serverPlayer, String string) {
        String string2;
        Confirm confirm = quotes.remove(serverPlayer);
        if (!string.startsWith("az")) {
            return false;
        }
        Dawn.holds.remove(serverPlayer);
        Bazaar.pending.remove(serverPlayer);
        Economy.pending.remove(serverPlayer);
        if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "V\u1ec1 ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n ngo\u00e0i th\u00e1p \u0111\u1ec3 m\u1edf Tinh l\u1ed9.");
            return true;
        }
        boolean bl = string.startsWith("azok");
        String string3 = string2 = bl ? "az" + string.substring(4) : string;
        if (bl && (confirm == null || !confirm.action.equals(string2) || System.nanoTime() > confirm.end)) {
            Isekai.say(serverPlayer, "\u00a7eX\u00e1c nh\u1eadn \u0111\u00e3 h\u1ebft h\u1ea1n ho\u1eb7c \u0111\u00e3 d\u00f9ng.");
            Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az");
            return true;
        }
        if (string2.equals("az")) {
            Constellation.show(serverPlayer);
        } else if (string2.equals("azweek")) {
            Constellation.weekView(serverPlayer);
        } else if (string2.equals("azmap")) {
            Constellation.info(serverPlayer);
        } else if (string2.equals("azcraft")) {
            Constellation.craft(serverPlayer);
        } else if (string2.equals("aztoken")) {
            if (Season.rank(serverPlayer) < 5 || Isekai.val((Player)serverPlayer, "skyToken") < 2) {
                Isekai.say(serverPlayer, "C\u1ea7n chuy\u00ean m\u00f4n 5 v\u00e0 2 \u1ea5n luy\u1ec7n d\u01b0 \u0111\u1ec3 \u0111\u1ed5i 1 v\u00e9 sao.");
            } else if (Constellation.tickets(serverPlayer) == Integer.MAX_VALUE) {
                Isekai.say(serverPlayer, "\u0110\u00e3 \u0111\u1ea7y v\u00e9 sao.");
            } else {
                if (!bl) {
                    Isekai.say(serverPlayer, "\u0110\u1ed5i 2 trong " + Isekai.val((Player)serverPlayer, "skyToken") + " \u1ea5n luy\u1ec7n l\u1ea5y 1 v\u00e9 sao?");
                    Constellation.ask(serverPlayer, string2, "\u0110\u1ed5i 2 \u1ea5n");
                    return true;
                }
                Isekai.set((Player)serverPlayer, "skyToken", Isekai.val((Player)serverPlayer, "skyToken") - 2);
                Constellation.grant(serverPlayer, 1);
                Dawn.record(serverPlayer, "\u0110\u1ed5i 2 \u1ea5n \u2022 +1 v\u00e9 sao");
                Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 \u0111\u1ed5i 2 \u1ea5n l\u1ea5y 1 v\u00e9 sao.");
            }
            Isekai.btn(serverPlayer, "Tinh l\u1ed9", "az", "Tu\u1ea7n \u2022 Chuy\u00ean m\u00f4n", "weekly");
        } else if (string2.matches("azlist[0-2][0-2]")) {
            int n = string2.charAt(6) - 48;
            int n2 = string2.charAt(7) - 48;
            Isekai.say(serverPlayer, "\u00a76" + Rarity.NAME[n + 3] + " \u2022 M\u1eabu " + (n2 + 1) + "/3 \u2022 T" + FLOOR[n]);
            for (int i = 5 * n2 + 1; i <= 5 * n2 + 5; ++i) {
                Isekai.btn(serverPlayer, TowerKit.ITEMS[i].name(), "azmake" + n + i);
            }
            Isekai.btn(serverPlayer, "Trang tr\u01b0\u1edbc", "azlist" + n + (n2 + 2) % 3, "Trang sau", "azlist" + n + (n2 + 1) % 3, "Ch\u1ecdn b\u1eadc", "azcraft");
        } else if (string2.matches("azmake[0-2]([1-9]|1[0-5])")) {
            int n = string2.charAt(6) - 48;
            int n3 = Integer.parseInt(string2.substring(7));
            String string4 = TowerKit.ITEMS[n3].name() + " \u2022 " + Rarity.NAME[n + 3];
            Isekai.say(serverPlayer, "\u00a7b" + string4 + " \u2022 +0");
            Isekai.say(serverPlayer, VOUCHERS[n] + " v\u00e9 \u2022 " + DUST[n] + " m\u1ea3nh \u2022 " + COINS[n] + " xu");
            if (!Constellation.unlocked(serverPlayer, n)) {
                Isekai.say(serverPlayer, "\u00a7eC\u1ea7n k\u1ef7 l\u1ee5c t\u1ea7ng " + FLOOR[n]);
            } else if (Constellation.tickets(serverPlayer) < VOUCHERS[n] || Isekai.val((Player)serverPlayer, "dsDust") < DUST[n] || Isekai.book((Player)serverPlayer).coin().compareTo(BigInteger.valueOf(COINS[n])) < 0) {
                Isekai.say(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ee7 v\u00e9, m\u1ea3nh ho\u1eb7c xu.");
            } else if (Isekai.freeSlots(serverPlayer) < 1) {
                Isekai.say(serverPlayer, "\u00a7eC\u1ea7n m\u1ed9t \u00f4 t\u00fai tr\u1ed1ng.");
            } else {
                if (!bl) {
                    Constellation.ask(serverPlayer, string2, "X\u00e1c nh\u1eadn \u0111\u00fac");
                    return true;
                }
                Inventory inventory = serverPlayer.m_150109_();
                int n4 = -1;
                for (int i = 0; i < inventory.f_35974_.size(); ++i) {
                    if (!((ItemStack)inventory.f_35974_.get(i)).m_41619_()) continue;
                    n4 = i;
                    break;
                }
                ItemStack itemStack = Constellation.make(n3, n);
                if (n4 < 0 || Dawn.tier(itemStack) != 4 + n || !Isekai.book((Player)serverPlayer).spend(COINS[n])) {
                    Isekai.say(serverPlayer, "\u00a7eKh\u00f4ng th\u1ec3 \u0111\u00fac, ch\u01b0a tr\u1eeb ph\u00ed.");
                } else {
                    Isekai.set((Player)serverPlayer, "azTickets", Constellation.tickets(serverPlayer) - VOUCHERS[n]);
                    Dawn.give(serverPlayer, -DUST[n]);
                    inventory.m_6836_(n4, itemStack);
                    inventory.m_6596_();
                    Dawn.record(serverPlayer, "\u0110\u00fac " + string4 + " \u2212" + COINS[n] + " xu");
                    Chime.sound(serverPlayer, "block.smithing_table.use", 1.1f);
                    Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 nh\u1eadn " + string4);
                }
            }
            Isekai.btn(serverPlayer, "Ch\u1ecdn l\u1ea1i", "azlist" + n + (n3 - 1) / 5, "Tinh l\u1ed9", "az");
        } else {
            Constellation.show(serverPlayer);
        }
        return true;
    }

    static void ask(ServerPlayer serverPlayer, String string, String string2) {
        quotes.put(serverPlayer, new Confirm(string, System.nanoTime() + 30000000000L));
        Isekai.btn(serverPlayer, string2, "azok" + string.substring(2), "H\u1ee7y", "az");
    }

    record Confirm(String action, long end) {
    }

    static final class Run {
        final int floor;
        int week = Integer.MIN_VALUE;
        final Map<UUID, int[]> streak = new HashMap<UUID, int[]>();

        Run(int n) {
            this.floor = n;
        }

        boolean test(UUID uUID2, int n, int n2, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            int[] nArray;
            if (this.floor < 20) {
                return false;
            }
            if (n != this.week) {
                this.streak.clear();
                this.week = n;
            }
            if ((nArray = this.streak.computeIfAbsent(uUID2, uUID -> new int[3]))[0] != n2) {
                nArray[0] = n2;
                nArray[1] = 0;
            }
            if (bl2) {
                nArray[1] = Math.min(2, nArray[1] + 1);
            } else {
                nArray[2] = bl ? Math.min(3, nArray[2] + 1) : 0;
            }
            return switch (Math.floorMod(n, 4)) {
                case 0 -> {
                    if (bl2 && bl3) {
                        yield true;
                    }
                    yield false;
                }
                case 1 -> {
                    if (bl2 && nArray[1] >= 2) {
                        yield true;
                    }
                    yield false;
                }
                case 2 -> {
                    if (bl && nArray[2] >= 3) {
                        yield true;
                    }
                    yield false;
                }
                default -> bl2 && bl4;
            };
        }

        void event(ServerPlayer serverPlayer, int n, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            if (this.floor < 20) {
                return;
            }
            int n2 = Constellation.week();
            if (this.test(Isekai.id((Entity)serverPlayer), n2, n, bl, bl2, bl3, bl4)) {
                Constellation.weekly(serverPlayer, n2, false);
            }
        }
    }
}

