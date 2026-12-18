/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.event.entity.player.PlayerEvent$ItemCraftedEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$ItemSmeltedEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Artisan;
import vn.isekai.Constellation;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Eternal;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Routes;

@Mod.EventBusSubscriber(modid="isekai")
public final class Village {
    static final String[] WORK = new String[]{"Th\u1ee3 r\u00e8n", "\u0110\u1ea7u b\u1ebfp", "N\u00f4ng d\u00e2n", "Ng\u01b0 d\u00e2n"};
    static final String[] WAY = new String[]{"R\u00e8n sao th\u00e0nh c\u00f4ng", "L\u1ea5y th\u1ee9c \u0103n ch\u1ebf t\u1ea1o ho\u1eb7c t\u1eeb l\u00f2", "B\u00e1n l\u00f4 ho\u1eb7c thu \u0111\u00e0o", "C\u00e2u \u0111\u01b0\u1ee3c c\u00e1"};
    static final String[] NPC = new String[]{"Hana", "Ren", "Yui"};
    static final String[][] TALK = new String[][]{{"V\u01b0\u1eddn \u0111\u00e0o c\u1ea7n ng\u01b0\u1eddi ch\u0103m", "H\u01b0\u01a1ng hoa tr\u00ean l\u00e1 th\u01b0", "C\u0103n nh\u00e0 c\u00f3 kh\u00e1ch"}, {"Con su\u1ed1i b\u1ea1c", "T\u00ecm chi\u1ebfc chu\u00f4ng tr\u00f4i", "B\u1ebfn thuy\u1ec1n \u0111\u00eam"}, {"B\u1eefa c\u01a1m \u0111\u1ea7u", "Mang c\u01a1m cho kh\u00e1ch", "\u00c1nh \u0111\u00e8n v\u1ec1 l\u00e0ng"}};
    static final String[] END = new String[]{"Hana t\u1eb7ng b\u1ea1n nh\u00e1nh hoa \u0111\u1ea7u m\u00f9a \u0111\u1ec3 treo l\u00ean c\u1eeda.", "Ren treo chi\u1ebfc chu\u00f4ng l\u00ean con thuy\u1ec1n v\u1eeba t\u00ecm th\u1ea5y.", "Yui th\u1eafp ng\u1ecdn \u0111\u00e8n th\u1ee9 hai, \u0111\u00e1nh d\u1ea5u \u0111\u01b0\u1eddng v\u1ec1 nh\u00e0."};
    static final String[] ASK = new String[]{"B\u00e1n l\u00f4", "Thu \u0111\u00e0o", "Giao \u0111\u01a1n", "C\u00e2u c\u00e1", "N\u1ea5u \u0103n", "H\u1ea1 boss m\u1edbi"};
    static final int[][] STEP = new int[][]{{0, 1, 2}, {3, 2, 3}, {4, 2, 5}};
    static final int[][] NEED = new int[][]{{4, 1, 3}, {6, 2, 12}, {3, 3, 1}};
    static final String[] FEST = new String[]{"H\u1ed9i hoa", "H\u1ed9i c\u00e1", "L\u1ec5 g\u1eb7t", "\u0110\u00eam b\u1ebfp l\u1eeda"};
    static final int[] FTYPE = new int[]{2, 3, 0, 4};
    static final int[] FNEED = new int[]{3, 10, 6, 5};

    static int phase(ServerPlayer serverPlayer) {
        return Math.floorMod(serverPlayer.m_20194_().m_129783_().m_46468_(), 24000) / 8000;
    }

    static int wk() {
        return Constellation.week();
    }

    static int lv(ServerPlayer serverPlayer, int n) {
        return Math.min(10, Isekai.val((Player)serverPlayer, "v7job" + n) / 12);
    }

    static void work(ServerPlayer serverPlayer, int n, int n2) {
        int n3;
        int n4 = Economy.day();
        String string = "v7work" + n;
        if (Isekai.val((Player)serverPlayer, string + "d") != n4) {
            Isekai.set((Player)serverPlayer, string + "d", n4);
            Isekai.set((Player)serverPlayer, string, 0);
        }
        if ((n3 = Math.min(12 - Isekai.val((Player)serverPlayer, string), n2)) <= 0) {
            return;
        }
        int n5 = Village.lv(serverPlayer, n);
        Realm.add(serverPlayer, string, n3);
        Realm.add(serverPlayer, "v7job" + n, n3);
        if (Village.lv(serverPlayer, n) > n5) {
            Dawn.give(serverPlayer, 4);
            Isekai.bar(serverPlayer, "\u00a76" + WORK[n] + " \u2022 b\u1eadc " + (n5 + 1) + " \u2022 +4 m\u1ea3nh");
        }
        if (Isekai.val((Player)serverPlayer, string) == 12) {
            int n6 = 10 + 2 * Village.lv(serverPlayer, n);
            Realm.credit(serverPlayer, n6);
            Dawn.record(serverPlayer, WORK[n] + " +" + n6 + " xu");
        }
        if (Village.lv(serverPlayer, n) == 10) {
            Routes.unlock(serverPlayer, 5);
        }
    }

    static void task(ServerPlayer serverPlayer, int n) {
        int n2;
        int n3;
        for (n3 = 0; n3 < 3; ++n3) {
            n2 = Isekai.val((Player)serverPlayer, "v7tale" + n3);
            if (n2 >= 3 || STEP[n3][n2] != n || Isekai.val((Player)serverPlayer, "v7need" + n3) >= NEED[n3][n2]) continue;
            Realm.add(serverPlayer, "v7need" + n3, 1);
        }
        n3 = Village.wk();
        n2 = Math.floorMod(n3, 4);
        if (n == FTYPE[n2]) {
            if (Isekai.val((Player)serverPlayer, "v7fest") != n3) {
                Isekai.set((Player)serverPlayer, "v7fest", n3);
                Isekai.set((Player)serverPlayer, "v7fscore", 0);
            }
            if (Isekai.val((Player)serverPlayer, "v7fscore") < FNEED[n2]) {
                Realm.add(serverPlayer, "v7fscore", 1);
            }
        }
    }

    static void activity(ServerPlayer serverPlayer, int n) {
        Eternal.activity(serverPlayer, n);
        switch (n) {
            case 0: {
                Artisan.xp(serverPlayer, 12);
                Village.task(serverPlayer, 5);
                Realm.of(serverPlayer).guildPoint(serverPlayer, 3);
                break;
            }
            case 1: {
                Village.task(serverPlayer, 1);
                Village.work(serverPlayer, 2, 4);
                int n2 = Isekai.val((Player)serverPlayer, "v7farm");
                if (n2 <= 0) break;
                Dawn.give(serverPlayer, n2);
                Realm.credit(serverPlayer, 5 * n2);
                break;
            }
            case 2: {
                Village.task(serverPlayer, 0);
                Village.work(serverPlayer, 2, 1);
                Realm.of(serverPlayer).guildPoint(serverPlayer, 1);
                break;
            }
            case 4: {
                Village.task(serverPlayer, 3);
                Village.work(serverPlayer, 3, 1);
                Artisan.xp(serverPlayer, 2);
                break;
            }
            case 5: {
                Village.task(serverPlayer, 2);
                Artisan.xp(serverPlayer, 4);
                Realm.of(serverPlayer).guildPoint(serverPlayer, 1);
            }
        }
    }

    static void food(Object object, ItemStack itemStack) {
        ServerPlayer serverPlayer;
        if (object instanceof ServerPlayer && Realm.ready7(serverPlayer = (ServerPlayer)object) && itemStack.m_41720_().m_41472_()) {
            Village.work(serverPlayer, 1, 1);
            Village.task(serverPlayer, 4);
        }
    }

    @SubscribeEvent
    public static void make(PlayerEvent.ItemCraftedEvent itemCraftedEvent) {
        Village.food(itemCraftedEvent.getEntity(), itemCraftedEvent.getCrafting());
    }

    @SubscribeEvent
    public static void cook(PlayerEvent.ItemSmeltedEvent itemSmeltedEvent) {
        Village.food(itemSmeltedEvent.getEntity(), itemSmeltedEvent.getSmelting());
    }

    static int price(int n) {
        return 300 << n;
    }

    static void menu(ServerPlayer serverPlayer, String string, boolean bl) {
        int n;
        int n2;
        if (string.equals("zwork")) {
            Realm.msg(serverPlayer, "\u00a76M\u1ed7i ngh\u1ec1 12 \u0111i\u1ec3m/ng\u00e0y \u2022 12 \u0111i\u1ec3m m\u1ed7i b\u1eadc, t\u1ed1i \u0111a 10.");
            for (int i = 0; i < 4; ++i) {
                String string2 = "v7work" + i;
                Realm.msg(serverPlayer, WORK[i] + " " + Village.lv(serverPlayer, i) + "/10 \u2022 H\u00f4m nay " + (Isekai.val((Player)serverPlayer, string2 + "d") == Economy.day() ? Isekai.val((Player)serverPlayer, string2) : 0) + "/12");
                Realm.msg(serverPlayer, "\u00a77" + WAY[i] + " \u2022 +" + (i == 0 ? 3 : 1) + (i == 2 ? " (thu \u0111\u00e0o +4)" : ""));
            }
            Realm.msg(serverPlayer, "T\u0103ng b\u1eadc +4 m\u1ea3nh \u2022 \u0110\u1ee7 ng\u00e0y nh\u1eadn 10\u201330 xu m\u1ed7i ngh\u1ec1.");
            Realm.nav(serverPlayer);
            return;
        }
        if (string.startsWith("zfarm")) {
            for (String string3 : new String[]{"farm", "home"}) {
                int n3 = Isekai.val((Player)serverPlayer, "v7" + string3);
                if (!string.equals("zfarm" + string3) || n3 >= 3) continue;
                if (!bl) {
                    Realm.confirm(serverPlayer, string, "N\u00e2ng " + (string3.equals("home") ? "nh\u00e0" : "v\u01b0\u1eddn") + " \u2022 " + Village.price(n3) + " xu", false);
                    return;
                }
                if (Realm.spend(serverPlayer, Village.price(n3))) {
                    Isekai.set((Player)serverPlayer, "v7" + string3, n3 + 1);
                    Realm.log(serverPlayer, "N\u00e2ng l\u00ean b\u1eadc " + (n3 + 1));
                    continue;
                }
                Realm.msg(serverPlayer, "Ch\u01b0a \u0111\u1ee7 xu.");
            }
            int n4 = Isekai.val((Player)serverPlayer, "v7home");
            int n5 = Isekai.val((Player)serverPlayer, "v7farm");
            if (string.equals("zfarmrest") && n4 > 0) {
                if (!Realm.str(Realm.of(serverPlayer).plots(), Realm.tile(serverPlayer.m_20183_())).equals("p" + Realm.uid(serverPlayer)) || serverPlayer.m_284548_() != serverPlayer.m_20194_().m_129783_()) {
                    Realm.msg(serverPlayer, "\u0110\u1ee9ng trong khu ri\u00eang \u0111\u00e3 nh\u1eadn \u1edf th\u1ebf gi\u1edbi ch\u00ednh.");
                } else if (Isekai.val((Player)serverPlayer, "v7rest") == Economy.day()) {
                    Realm.msg(serverPlayer, "\u0110\u00e3 ngh\u1ec9 h\u00f4m nay.");
                } else {
                    Isekai.set((Player)serverPlayer, "v7rest", Economy.day());
                    Isekai.fx(serverPlayer, "regeneration", 10 * n4, 0);
                    Isekai.fx(serverPlayer, "haste", 180 * n4, 0);
                    Dawn.give(serverPlayer, n4);
                    Realm.log(serverPlayer, "Ngh\u1ec9 t\u1ea1i nh\u00e0 +" + n4 + " m\u1ea3nh");
                }
            }
            Realm.msg(serverPlayer, "Nh\u00e0 " + n4 + "/3 \u2022 M\u1ed7i c\u1ea5p th\u00eam 1 m\u1ea3nh v\u00e0 3 ph\u00fat \u0111\u00e0o nhanh khi ngh\u1ec9.");
            Realm.msg(serverPlayer, "V\u01b0\u1eddn " + n5 + "/3 \u2022 M\u1ed7i c\u1ea5p +1 m\u1ea3nh v\u00e0 5 xu khi thu \u0111\u00e0o.");
            if (n4 < 3) {
                Isekai.btn(serverPlayer, "Nh\u00e0 \u2022 " + Village.price(n4) + " xu", "zfarmhome");
            }
            if (n5 < 3) {
                Isekai.btn(serverPlayer, "V\u01b0\u1eddn \u2022 " + Village.price(n5) + " xu", "zfarmfarm");
            }
            Isekai.btn(serverPlayer, "Ngh\u1ec9 t\u1ea1i nh\u00e0", "zfarmrest", "L\u00e3nh \u0111\u1ecba", "zgland", "V\u01b0\u1eddn M\u00e2y", "grove");
            Realm.nav(serverPlayer);
            return;
        }
        int n6 = Village.wk();
        int n7 = Math.floorMod(n6, 4);
        int n8 = Village.phase(serverPlayer);
        if (string.equals("zvfest") && Retreat.here(serverPlayer) && Isekai.val((Player)serverPlayer, "v7fest") == n6 && Isekai.val((Player)serverPlayer, "v7fscore") >= FNEED[n7] && Isekai.val((Player)serverPlayer, "v7paid") != n6) {
            Isekai.set((Player)serverPlayer, "v7paid", n6);
            Dawn.give(serverPlayer, 5);
            Realm.credit(serverPlayer, 80);
            Realm.log(serverPlayer, "L\u1ec5 h\u1ed9i +80 xu, +5 m\u1ea3nh");
            Routes.unlock(serverPlayer, 6);
        }
        for (n2 = 0; n2 < 3; ++n2) {
            if (!string.equals("zv" + n2)) continue;
            n = Isekai.val((Player)serverPlayer, "v7tale" + n2);
            if (!Retreat.here(serverPlayer) || n2 != n8) {
                Realm.msg(serverPlayer, "H\u00e3y \u0111\u1ebfn M\u00e2y \u0110\u00e0o \u0111\u00fang ca.");
                continue;
            }
            String string4 = "v7chat" + n2;
            if (Isekai.val((Player)serverPlayer, string4) != Economy.day()) {
                Isekai.set((Player)serverPlayer, string4, Economy.day());
                Realm.add(serverPlayer, "v7friend" + n2, 1);
                Isekai.book((Player)serverPlayer).add("starlight", 5);
                Realm.msg(serverPlayer, "L\u1eddi ch\u00e0o \u0111\u1ea7u ng\u00e0y +1 th\u00e2n thi\u1ebft, +5 \u00e1nh sao.");
            }
            if (n < 3 && Isekai.val((Player)serverPlayer, "v7need" + n2) >= NEED[n2][n]) {
                Isekai.set((Player)serverPlayer, "v7tale" + n2, n + 1);
                Isekai.set((Player)serverPlayer, "v7need" + n2, 0);
                Realm.add(serverPlayer, "v7friend" + n2, 3);
                Realm.credit(serverPlayer, 40 + 20 * n);
                Dawn.give(serverPlayer, 2 + n);
                Realm.log(serverPlayer, NPC[n2] + " \u2022 +" + (40 + 20 * n) + " xu \u2022 +" + (2 + n) + " m\u1ea3nh");
                if (n == 2) {
                    Constellation.grant(serverPlayer, 1);
                    Realm.msg(serverPlayer, END[n2]);
                }
            }
            if (Isekai.val((Player)serverPlayer, "v7friend" + n2) < 15 || Isekai.val((Player)serverPlayer, "v7gift" + n2) != 0) continue;
            Isekai.set((Player)serverPlayer, "v7gift" + n2, 1);
            Constellation.grant(serverPlayer, 1);
            Realm.msg(serverPlayer, "Tri k\u1ef7 \u2022 +1 v\u00e9 sao");
        }
        Realm.msg(serverPlayer, "\u00a7dM\u00e2y \u0110\u00e0o \u2022 S\u00e1ng Hana, chi\u1ec1u Ren, \u0111\u00eam Yui \u2022 \u0110ang tr\u1ef1c " + NPC[n8]);
        Realm.msg(serverPlayer, "G\u1eb7p qua b\u1ea3ng tr\u00ean \u0111\u1ea3o \u2022 15 th\u00e2n thi\u1ebft t\u1eb7ng 1 v\u00e9 m\u1ed7i ng\u01b0\u1eddi.");
        for (n2 = 0; n2 < 3; ++n2) {
            n = Isekai.val((Player)serverPlayer, "v7tale" + n2);
            Realm.msg(serverPlayer, NPC[n2] + " \u2665" + Isekai.val((Player)serverPlayer, "v7friend" + n2) + " \u2022 " + (String)(n == 3 ? "\u0110\u00e3 xong" : TALK[n2][n] + " \u2022 " + ASK[STEP[n2][n]] + " " + Isekai.val((Player)serverPlayer, "v7need" + n2) + "/" + NEED[n2][n]));
            Isekai.btn(serverPlayer, "G\u1eb7p " + NPC[n2], "zv" + n2);
        }
        Realm.msg(serverPlayer, FEST[n7] + " \u2022 " + ASK[FTYPE[n7]] + " " + (Isekai.val((Player)serverPlayer, "v7fest") == n6 ? Isekai.val((Player)serverPlayer, "v7fscore") : 0) + "/" + FNEED[n7] + (Isekai.val((Player)serverPlayer, "v7paid") == n6 ? " \u2022 \u0110\u00e3 nh\u1eadn" : ""));
        Isekai.btn(serverPlayer, "Nh\u1eadn t\u1ea1i \u0111\u1ea3o", "zvfest", "L\u00ean \u0111\u1ea3o", "maydao");
        Realm.nav(serverPlayer);
    }
}

