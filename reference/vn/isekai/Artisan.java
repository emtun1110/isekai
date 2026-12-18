/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.WeakHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Isekai;
import vn.isekai.Rarity;
import vn.isekai.Realm;
import vn.isekai.Relics;
import vn.isekai.Retreat;
import vn.isekai.Routes;
import vn.isekai.Spirits;
import vn.isekai.TowerKit;

@Mod.EventBusSubscriber(modid="isekai")
public final class Artisan {
    static final String[] E = new String[]{"Ch\u01b0a kh\u1eafc", "H\u1ecfa", "B\u0103ng", "L\u00f4i", "M\u1ed9c"};
    static final String[] J = new String[]{"Ch\u01b0a ch\u1ecdn", "Ki\u1ebfm s\u0129", "Ph\u00e1p s\u01b0", "S\u00e1t th\u1ee7", "Cung th\u1ee7", "Tri\u1ec7u h\u1ed3i s\u01b0", "Tu s\u0129", "K\u1ef5 s\u0129", "K\u1ebb mang \u1ea5n"};
    static final String[] SKIN = new String[]{"T\u1eaft", "T\u00e0n l\u1eeda", "Tuy\u1ebft", "Tinh t\u00fa", "Hoa"};
    static final String[] FX = new String[]{"", "flame", "snowflake", "end_rod", "cherry_leaves"};
    static final String[] RARE = new String[]{"K\u1ef3 L\u00e2n Tinh V\u00e2n", "H\u1ed3 Ly Nguy\u1ec7t"};
    static final int[] ATK = new int[]{0, 4, 4, 5, 5, 3, 2, 1, 4};
    static final int[] DEF = new int[]{0, 2, 2, 1, 1, 3, 4, 5, 2};
    static final WeakHashMap<ServerPlayer, Long> next = new WeakHashMap();
    static final WeakHashMap<ServerPlayer, Long> burst = new WeakHashMap();

    static int pet(ServerPlayer serverPlayer) {
        int n = Isekai.val((Player)serverPlayer, "v7pet");
        return n >= 12 && n < 14 && (Isekai.val((Player)serverPlayer, "v7rare") & 1 << n - 12) != 0 ? n : Spirits.pet(Isekai.book((Player)serverPlayer));
    }

    static String label(int n) {
        return n < 12 ? Spirits.NAME[n] : RARE[n - 12];
    }

    static int level(ServerPlayer serverPlayer, int n) {
        return Math.min(30, 1 + Math.max(0, Isekai.val((Player)serverPlayer, "v7xp" + n)) / 20);
    }

    static int rank(int n) {
        return n >= 25 ? 3 : (n >= 10 ? 2 : 1);
    }

    static void xp(ServerPlayer serverPlayer, int n) {
        int n2 = Artisan.pet(serverPlayer);
        int n3 = Artisan.level(serverPlayer, n2);
        if (n3 >= 30) {
            return;
        }
        Realm.add(serverPlayer, "v7xp" + n2, n);
        int n4 = Artisan.level(serverPlayer, n2);
        if (n3 != n4) {
            Isekai.bar(serverPlayer, "\u00a7d\u2726 " + Artisan.label(n2) + " \u2022 Lv." + n4 + " \u2022 D\u1ea1ng " + Artisan.rank(n4));
        }
    }

    static void hunt(ServerPlayer serverPlayer, int n) {
        int n2 = Isekai.val((Player)serverPlayer, "v7rare");
        if (n2 == 3) {
            return;
        }
        Realm.add(serverPlayer, "v7pity", 1);
        if (n >= 10 && Isekai.val((Player)serverPlayer, "v7pity") < 10) {
            return;
        }
        int n3 = n2 == 0 ? (n % 2 == 0 ? 1 : 2) : 3 - n2;
        Isekai.set((Player)serverPlayer, "v7rare", n2 | n3);
        Isekai.set((Player)serverPlayer, "v7pity", 0);
        Routes.unlock(serverPlayer, 1);
        Isekai.title(serverPlayer, "\u00a7d\u0110\u1ed3ng h\u00e0nh \u2022 " + RARE[n3 - 1]);
    }

    static int role(ServerPlayer serverPlayer) {
        return Math.min(8, Math.max(0, Isekai.val((Player)serverPlayer, "job")));
    }

    static int read(ItemStack itemStack, String string) {
        return itemStack.m_41783_() == null ? 0 : itemStack.m_41783_().m_128451_(string);
    }

    static int suit(ServerPlayer serverPlayer) {
        int n = Artisan.role(serverPlayer);
        if (n == 0) {
            return 0;
        }
        int n2 = 0;
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35975_) {
            if (Dawn.tier(itemStack) <= 0 || Artisan.read(itemStack, "skyClass") != n) continue;
            ++n2;
        }
        return n2;
    }

    static double bonus(ServerPlayer serverPlayer, boolean bl) {
        int n = Artisan.role(serverPlayer);
        int n2 = Artisan.suit(serverPlayer);
        return n2 < 2 ? 0.0 : (double)(bl ? ATK[n] : DEF[n]) * (n2 == 4 ? 0.01 : 0.005);
    }

    static void collect(ServerPlayer serverPlayer, ItemStack itemStack) {
        int n;
        int n2 = Dawn.tier(itemStack);
        if (n2 <= 0) {
            return;
        }
        int n3 = Isekai.val((Player)serverPlayer, "v7catalog");
        if (n3 == (n = n3 | 1 << n2 - 1)) {
            return;
        }
        Isekai.set((Player)serverPlayer, "v7catalog", n);
        Dawn.give(serverPlayer, 2);
        if (Integer.bitCount(n) >= 7) {
            Routes.unlock(serverPlayer, 2);
        }
        if (n == 1023) {
            Routes.unlock(serverPlayer, 3);
            Constellation.grant(serverPlayer, 2);
        }
        Realm.log(serverPlayer, "S\u01b0u t\u1ea7m " + Rarity.NAME[n2 - 1] + " \u2022 +2 m\u1ea3nh");
    }

    static void sort(ServerPlayer serverPlayer) {
        int n;
        Inventory inventory = serverPlayer.m_150109_();
        NonNullList nonNullList = inventory.f_35974_;
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (n = 9; n < 36; ++n) {
            arrayList.add((ItemStack)nonNullList.get(n));
        }
        arrayList.sort(Comparator.comparingInt(itemStack -> itemStack.m_41619_() ? 100 : -Dawn.tier(itemStack)).thenComparing(itemStack -> BuiltInRegistries.f_257033_.m_7981_((Object)itemStack.m_41720_()).toString()).thenComparingInt(itemStack -> -itemStack.m_41613_()));
        for (n = 9; n < 36; ++n) {
            inventory.m_6836_(n, (ItemStack)arrayList.get(n - 9));
        }
        inventory.m_6596_();
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        ItemStack itemStack = serverPlayer.m_21205_();
        if (string.startsWith("zbag")) {
            if (string.equals("zbagsort")) {
                Artisan.sort(serverPlayer);
                Realm.msg(serverPlayer, "\u0110\u00e3 x\u1ebfp 27 \u00f4 ch\u00ednh \u2022 gi\u1eef nguy\u00ean thanh nhanh.");
            }
            if (string.equals("zbagbin")) {
                if (itemStack.m_41619_() || itemStack.m_41783_() != null || itemStack.m_41741_() <= 1 || Dawn.tier(itemStack) > 0) {
                    Realm.msg(serverPlayer, "Ch\u1ec9 b\u1ecf v\u1eadt ph\u1ea9m x\u1ebfp ch\u1ed3ng, kh\u00f4ng c\u00f3 d\u1eef li\u1ec7u ri\u00eang.");
                } else {
                    if (!bl) {
                        Realm.confirm(serverPlayer, string, "X\u00f3a h\u1eb3n " + itemStack.m_41613_() + " \u00d7 " + itemStack.m_41786_().getString() + "?", true);
                        return;
                    }
                    serverPlayer.m_21008_(InteractionHand.MAIN_HAND, ItemStack.f_41583_);
                    Realm.log(serverPlayer, "\u0110\u00e3 b\u1ecf v\u1eadt ph\u1ea9m.");
                }
            }
            Realm.msg(serverPlayer, "Tr\u1ed1ng " + Isekai.freeSlots(serverPlayer) + " \u00f4 \u2022 Ch\u1ec9 x\u1ebfp t\u00fai ch\u00ednh.");
            Isekai.btn(serverPlayer, "X\u1ebfp t\u00fai", "zbagsort", "Th\u00f9ng r\u00e1c", "zbagbin", "T\u1ee7 c\u00e1 nh\u00e2n", "vault");
        } else if (string.startsWith("zpet")) {
            int n;
            if (string.equals("zpet0")) {
                Isekai.set((Player)serverPlayer, "v7pet", 0);
            }
            if (string.matches("zpet[12]")) {
                n = string.charAt(4) - 49;
                if ((Isekai.val((Player)serverPlayer, "v7rare") & 1 << n) != 0) {
                    Isekai.set((Player)serverPlayer, "v7pet", n + 12);
                }
            }
            n = Artisan.pet(serverPlayer);
            int n2 = Artisan.level(serverPlayer, n);
            Realm.msg(serverPlayer, "\u00a7d" + Artisan.label(n) + " \u2022 C\u1ea5p " + n2 + "/30 \u2022 D\u1ea1ng " + Artisan.rank(n2) + "/3");
            Realm.msg(serverPlayer, "T\u1ef1 ti\u1ebfn h\u00f3a \u1edf 10 v\u00e0 25. M\u1ed7i c\u1ea5p c\u1ea7n 20 \u0111i\u1ec3m.");
            Realm.msg(serverPlayer, "C\u00e1 +2 \u2022 giao \u0111\u01a1n +4 \u2022 boss m\u1edbi +12 \u2022 s\u1ef1 ki\u1ec7n +10");
            Realm.msg(serverPlayer, "H\u1ed9 c\u00f4ng th\u1ee5 \u0111\u1ed9ng \u2022 \u0110\u00e1nh d\u1ea5u m\u1ee5c ti\u00eau b\u1eb1ng \u0111\u00f2n th\u01b0\u1eddng.");
            Realm.msg(serverPlayer, "Alt+B gi\u1eef ch\u00fac ph\u00fac g\u1ed1c. D\u00f9ng Linh k\u00edch tr\u01b0\u1edbc khi v\u00e0o tr\u1eadn.");
            if (string.equals("zpetskill")) {
                long l = serverPlayer.m_284548_().m_46467_();
                if (l < Isekai.data((Player)serverPlayer).m_128454_("v7petready")) {
                    Realm.msg(serverPlayer, "K\u1ef9 n\u0103ng \u0111ang h\u1ed3i.");
                } else {
                    Isekai.data((Player)serverPlayer).m_128356_("v7petready", l + 1800L);
                    Isekai.data((Player)serverPlayer).m_128356_("v7petboost", l + 400L);
                    Isekai.fx(serverPlayer, n == 13 ? "speed" : (n == 12 ? "regeneration" : "absorption"), 8 + Artisan.rank(n2) * 2, 0);
                    Realm.msg(serverPlayer, "\u00a7aT\u0103ng nh\u1ecbp h\u1ed9 c\u00f4ng trong 20 gi\u00e2y \u2022 h\u1ed3i 90 gi\u00e2y.");
                }
            }
            Isekai.btn(serverPlayer, "Linh k\u00edch", "zpetskill", "Theo Alt + N", "zpet0");
            for (int i = 0; i < 2; ++i) {
                if ((Isekai.val((Player)serverPlayer, "v7rare") & 1 << i) == 0) continue;
                Isekai.btn(serverPlayer, RARE[i], "zpet" + (i + 1));
            }
            if (Isekai.val((Player)serverPlayer, "v7rare") != 3) {
                Realm.msg(serverPlayer, "S\u0103n th\u1ee7 l\u0129nh d\u00e3 ngo\u1ea1i \u2022 " + Isekai.val((Player)serverPlayer, "v7pity") + "/10");
            }
        } else if (string.startsWith("zalbum")) {
            if (string.equals("zalbumadd")) {
                Artisan.collect(serverPlayer, itemStack);
            }
            int n = Isekai.val((Player)serverPlayer, "v7catalog");
            Realm.msg(serverPlayer, "\u00a7bB\u1ed9 s\u01b0u t\u1eadp \u2022 " + Integer.bitCount(n) + "/10 \u2022 Kh\u00f4ng m\u1ea5t m\u00f3n.");
            for (int i = 0; i < 10; i += 2) {
                Realm.msg(serverPlayer, ((n & 1 << i) != 0 ? "\u00a7a\u2713 " : "\u00a77\u2022 ") + Rarity.NAME[i] + "   " + ((n & 2 << i) != 0 ? "\u00a7a\u2713 " : "\u00a77\u2022 ") + Rarity.NAME[i + 1]);
            }
            Isekai.btn(serverPlayer, "Ghi nh\u1eadn tay ch\u00ednh", "zalbumadd", "Danh hi\u1ec7u", "zrbadge");
        } else {
            int n;
            int n3 = Artisan.role(serverPlayer);
            if (Artisan.suit(serverPlayer) == 4) {
                Routes.unlock(serverPlayer, 4);
            }
            Realm.msg(serverPlayer, "\u00a76B\u1ed9 " + J[n3] + " \u2022 " + Artisan.suit(serverPlayer) + "/4 \u2022 4 m\u00f3n +" + ATK[n3] + "% c\u00f4ng, +" + DEF[n3] + "% th\u1ee7");
            Realm.msg(serverPlayer, "2 m\u00f3n nh\u1eadn n\u1eeda hi\u1ec7u l\u1ef1c. M\u1eb7c gi\u00e1p ho\u1eb7c c\u00e1nh \u0111\u00fang ngh\u1ec1 trong th\u00e1p.");
            if (string.equals("zarmorjob") || string.matches("zarmore[1-4]")) {
                int n4;
                n = string.endsWith("job");
                int n5 = n != 0 ? n3 : string.charAt(7) - 48;
                String string2 = n != 0 ? "skyClass" : "skyElement";
                String string3 = n != 0 ? J[n3] : E[n5];
                int n6 = n != 0 ? 350 : 220;
                int n7 = n4 = n != 0 ? 8 : 5;
                if (!Realm.stock(itemStack) || n5 == 0 || (n != 0 ? Relics.tier(itemStack) == 0 && TowerKit.tier(itemStack, 7, 7) == 0 : TowerKit.tier(itemStack, 0, 3) == 0)) {
                    Realm.msg(serverPlayer, "C\u1ea7m \u0111\u00fang lo\u1ea1i \u0111\u1ed3 th\u00e1p ch\u01b0a kh\u00f3a v\u00e0 \u0111\u00e3 ch\u1ecdn ngh\u1ec1.");
                } else if (Artisan.read(itemStack, string2) == n5) {
                    Realm.msg(serverPlayer, "M\u00f3n \u0111\u00e3 c\u00f3 hi\u1ec7u \u1ee9ng n\u00e0y.");
                } else {
                    if (!bl) {
                        Realm.confirm(serverPlayer, string, "Kh\u1eafc thay b\u1eb1ng " + string3 + " \u2022 " + n6 + " xu, " + n4 + " m\u1ea3nh", true);
                        return;
                    }
                    if (Isekai.val((Player)serverPlayer, "dsDust") < n4 || !Realm.spend(serverPlayer, n6)) {
                        Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u1ee7 xu ho\u1eb7c m\u1ea3nh.");
                    } else {
                        Dawn.give(serverPlayer, -n4);
                        itemStack.m_41784_().m_128405_(string2, n5);
                        serverPlayer.m_150109_().m_6596_();
                        Realm.log(serverPlayer, "\u0110\u00e3 kh\u1eafc " + string3);
                        if (Artisan.suit(serverPlayer) == 4) {
                            Routes.unlock(serverPlayer, 4);
                        }
                    }
                }
            }
            if (string.matches("zarmors[0-4]")) {
                n = string.charAt(7) - 48;
                if (!Realm.stock(itemStack)) {
                    Realm.msg(serverPlayer, "C\u1ea7m m\u00f3n th\u00e1p ch\u01b0a kh\u00f3a.");
                } else if (n > 0 && Integer.bitCount(Isekai.val((Player)serverPlayer, "v7catalog")) < 2 * n) {
                    Realm.msg(serverPlayer, "S\u01b0u t\u1ea7m \u0111\u1ee7 " + 2 * n + " b\u1eadc tr\u01b0\u1edbc.");
                } else {
                    itemStack.m_41784_().m_128405_("skyTrail", n);
                    serverPlayer.m_150109_().m_6596_();
                    Realm.msg(serverPlayer, "Hi\u1ec7u \u1ee9ng h\u1ea1t \u2022 " + SKIN[n]);
                }
            }
            if (string.equals("zarmors") || string.startsWith("zarmors")) {
                Realm.msg(serverPlayer, "H\u00e0o quang \u0111\u00f2n \u0111\u00e1nh \u2022 M\u1edf theo 2 / 4 / 6 / 8 b\u1eadc s\u01b0u t\u1ea7m.");
                for (n = 0; n < 5; ++n) {
                    Isekai.btn(serverPlayer, SKIN[n], "zarmors" + n);
                }
                Isekai.btn(serverPlayer, "B\u1ed9 ngh\u1ec1", "zarmor");
            } else {
                Realm.msg(serverPlayer, "Kh\u1eafc ngh\u1ec1 cho gi\u00e1p v\u00e0 c\u00e1nh \u2022 nguy\u00ean t\u1ed1 cho v\u0169 kh\u00ed. H\u1ed3i 8 gi\u00e2y.");
                Realm.msg(serverPlayer, "H\u1ecfa +12% \u2022 B\u0103ng l\u00e0m ch\u1eadm \u2022 L\u00f4i +8% \u2022 M\u1ed9c h\u1ed3i 2 HP");
                Isekai.btn(serverPlayer, "Kh\u1eafc ngh\u1ec1", "zarmorjob", "H\u00e0o quang", "zarmors");
                for (n = 1; n <= 4; ++n) {
                    Isekai.btn(serverPlayer, E[n], "zarmore" + n);
                }
                Isekai.btn(serverPlayer, "S\u01b0u t\u1ea7m", "zalbum");
            }
        }
        Realm.nav(serverPlayer);
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public static void hit(LivingHurtEvent livingHurtEvent) {
        ItemStack itemStack;
        int n;
        int n2;
        ServerPlayer serverPlayer;
        Entity entity;
        block16: {
            block15: {
                entity = livingHurtEvent.getSource().m_7639_();
                if (!(entity instanceof ServerPlayer)) break block15;
                serverPlayer = (ServerPlayer)entity;
                entity = livingHurtEvent.getEntity();
                if (!(entity instanceof Enemy)) break block15;
                Enemy enemy = (Enemy)entity;
                if (Retreat.player(serverPlayer) && !(livingHurtEvent.getAmount() <= 0.0f)) break block16;
            }
            return;
        }
        entity = livingHurtEvent.getEntity();
        long l = serverPlayer.m_284548_().m_46467_();
        float f = livingHurtEvent.getAmount();
        if (next.getOrDefault(serverPlayer, 0L) <= l) {
            int n3 = Artisan.level(serverPlayer, Artisan.pet(serverPlayer));
            n2 = Artisan.rank(n3);
            n = Isekai.data((Player)serverPlayer).m_128454_("v7petboost") > l ? 1 : 0;
            next.put(serverPlayer, l + (long)(n != 0 ? 40 : 120));
            f += Math.min(8.0f, 1.0f + (float)n3 * 0.12f + f * (0.015f * (float)n2));
            if (n2 >= 2 && (double)serverPlayer.m_21223_() < (double)serverPlayer.m_21233_() * 0.4) {
                serverPlayer.m_5634_(n2 == 3 ? 2.0f : 1.0f);
            }
            Isekai.cmd(serverPlayer, "particle minecraft:happy_villager ~ ~1 ~ 0.45 0.3 0.45 0.1 5");
        }
        if ((n2 = Artisan.read(itemStack = serverPlayer.m_21205_(), "skyTrail")) == 0) {
            for (ItemStack itemStack2 : serverPlayer.m_150109_().f_35975_) {
                if (Artisan.read(itemStack2, "skyTrail") <= 0) continue;
                n2 = Artisan.read(itemStack2, "skyTrail");
                break;
            }
        }
        if ((Artisan.read(itemStack, "skyElement") > 0 || n2 > 0) && burst.getOrDefault(serverPlayer, 0L) <= l) {
            burst.put(serverPlayer, l + 160L);
            n = n2;
            if (n >= 1 && n <= 4) {
                Isekai.cmd(serverPlayer, "particle minecraft:" + FX[n] + " ~ ~1 ~ 0.65 0.6 0.65 0.03 18");
            }
            switch (Artisan.read(itemStack, "skyElement")) {
                case 1: {
                    f *= 1.12f;
                    break;
                }
                case 2: {
                    entity.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 60, 0));
                    break;
                }
                case 3: {
                    f *= 1.08f;
                    entity.m_7292_(new MobEffectInstance(MobEffects.f_19604_, 40, 0));
                    break;
                }
                case 4: {
                    serverPlayer.m_5634_(2.0f);
                }
            }
        }
        livingHurtEvent.setAmount(f);
    }
}

