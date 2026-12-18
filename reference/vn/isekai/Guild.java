/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.block.CropBlock
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.event.entity.living.BabyEntitySpawnEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingEntityUseItemEvent$Finish
 *  net.minecraftforge.event.entity.player.PlayerEvent$ItemCraftedEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$ItemSmeltedEvent
 *  net.minecraftforge.event.entity.player.TradeWithVillagerEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.registries.ForgeRegistries
 */
package vn.isekai;

import java.time.LocalDate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.CropBlock;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import vn.isekai.Agenda;
import vn.isekai.BoardCache;
import vn.isekai.Bulletin;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Letters;
import vn.isekai.Relics;
import vn.isekai.Retreat;

public final class Guild {
    static final String[] STYLE = new String[]{"\u0110\u1eddi s\u1ed1ng", "Chi\u1ebfn \u0111\u1ea5u", "Kh\u00e1m ph\u00e1"};
    static final String[] ROUTES = new String[]{"ngay", "tuan", "tuan2", "thang", "thang2", "thang3"};

    static boolean valid(ServerPlayer serverPlayer) {
        return serverPlayer.m_6084_() && !(serverPlayer instanceof FakePlayer) && (Retreat.player(serverPlayer) || Isekai.val((Player)serverPlayer, "inside") == 1 && Isekai.dim(serverPlayer.m_284548_()).equals("isekai:tower"));
    }

    static Agenda open(ServerPlayer serverPlayer) {
        BoardCache.invalidate(serverPlayer);
        return new Agenda(Isekai.data((Player)serverPlayer), LocalDate.now(Agenda.VN));
    }

    static void resume(ServerPlayer serverPlayer) {
        Guild.open(serverPlayer).recover((string, n) -> {
            Isekai.say(serverPlayer, "\u00a76\u2726 " + string + "  \u00a7b+" + n + " EXP");
            Isekai.xp(serverPlayer, n);
        });
    }

    static void hit(ServerPlayer serverPlayer, int n) {
        Guild.event(serverPlayer, n, 1, null);
    }

    static void event(ServerPlayer serverPlayer, int n2, int n3, String string2) {
        if (!Guild.valid(serverPlayer)) {
            return;
        }
        Guild.open(serverPlayer).hit(n2, n3, string2, (string, n) -> {
            Isekai.say(serverPlayer, "\u00a76\u2726 " + string + "  \u00a7b+" + n + " EXP");
            Isekai.xp(serverPlayer, n);
        });
    }

    static void letters(ServerPlayer serverPlayer, Agenda agenda) {
        Isekai.say(serverPlayer, "\u00a76\u2726 TH\u01af H\u1ed8I   \u00a77\u2022 Ba tuy\u1ebfn song song, kh\u00f4ng h\u1ebft h\u1ea1n");
        for (int i = 0; i < 3; ++i) {
            Letters.Task task = Letters.task(agenda.root, i);
            Isekai.say(serverPlayer, "\u00a7e" + Letters.AUTHOR[i] + " \u2022 " + Letters.TITLE[task.id()] + " \u00a77\u2022 \u0110\u00e3 xong " + Journey.fmt(agenda.j.read("lettersDone" + i)) + " th\u01b0");
            Isekai.say(serverPlayer, "\u00a7f" + (task.step() + 1) + "/3 \u2022 " + Agenda.NAME[task.type()] + " \u00a7b" + task.value() + "/" + task.goal());
            Isekai.btn(serverPlayer, "Ghim th\u01b0 " + Letters.AUTHOR[i], "ghim" + (48 + i));
        }
        Isekai.say(serverPlayer, "\u00a77B\u01b0\u1edbc 1 v\u00e0 2 +40 EXP m\u1ed7i b\u01b0\u1edbc. Xong th\u01b0 +45 xu, +20 \u00e1nh sao, +2 ng\u1ecdc, +220 EXP. H\u1ebft v\u00f2ng 4 th\u01b0 +2 H\u1ea1t sao.");
        Isekai.btn(serverPlayer, "B\u1ecf ghim", "boghim", "Vi\u1ec7c ng\u00e0y", "ngay");
    }

    static void entry(ServerPlayer serverPlayer, Agenda agenda, int n) {
        int n2 = Bulletin.period(n);
        int n3 = n - Bulletin.base(n2);
        Agenda.Page page = agenda.page[n2];
        int n4 = page.at(n3);
        Isekai.say(serverPlayer, "\u00a76" + Agenda.PERIOD[n2] + " \u2022 " + Agenda.NAME[n4] + " \u00a7b" + page.progress(n4) + "/" + Agenda.need(n2, n4));
        if (page.progress(n4) < Agenda.need(n2, n4)) {
            Isekai.btn(serverPlayer, "Ghim l\u00ean HUD", "ghim" + n, "B\u1ecf ghim", "boghim");
        }
        if (page.progress(n4) == 0 && page.left() > 0) {
            Isekai.say(serverPlayer, "\u00a77Ch\u1ecdn vi\u1ec7c thay th\u1ebf \u2022 C\u00f2n " + page.left() + " l\u01b0\u1ee3t \u0111\u1ed5i k\u1ef3 n\u00e0y");
            for (int i = 0; i < 3; ++i) {
                int n5 = page.offer(n3, i);
                if (n5 < 0) continue;
                Isekai.btn(serverPlayer, STYLE[i] + " \u2022 " + Agenda.NAME[n5] + " \u00d7" + Agenda.need(n2, n5), "thay_" + n + "_" + i + "_" + n5 + "_" + page.date + "_" + n4);
            }
        } else {
            Isekai.say(serverPlayer, page.progress(n4) > 0 ? "\u00a77Vi\u1ec7c \u0111\u00e3 ti\u1ebfn h\u00e0nh \u0111\u01b0\u1ee3c gi\u1eef nguy\u00ean." : "\u00a77\u0110\u00e3 h\u1ebft l\u01b0\u1ee3t \u0111\u1ed5i k\u1ef3 n\u00e0y.");
        }
        Isekai.btn(serverPlayer, "V\u1ec1 danh s\u00e1ch", ROUTES[n / 8], "Th\u01b0 h\u1ed9i", "thuhoi");
    }

    static boolean handle(ServerPlayer serverPlayer, String string) {
        int n;
        if (string.equals("boghim")) {
            Guild.open(serverPlayer).clearPin();
            Isekai.say(serverPlayer, "\u00a7b\u0110\u00e3 b\u1ecf ghim.");
            return true;
        }
        if (string.equals("thuhoi")) {
            Guild.letters(serverPlayer, Guild.open(serverPlayer));
            return true;
        }
        if (string.matches("(ghim|xem)[0-9]{1,2}")) {
            boolean bl = string.startsWith("ghim");
            int n2 = Integer.parseInt(string.substring(bl ? 4 : 3));
            Agenda agenda = Guild.open(serverPlayer);
            if (bl) {
                Isekai.say(serverPlayer, agenda.pin(n2) ? "\u00a7b\u2726 \u0110\u00e3 ghim. D\u00f9ng HUD \u0111\u1ea7y \u0111\u1ee7 \u0111\u1ec3 xem." : "\u00a77Vi\u1ec7c \u0111\u00e3 xong ho\u1eb7c kh\u00f4ng t\u1ed3n t\u1ea1i.");
            } else if (n2 < 48) {
                Guild.entry(serverPlayer, agenda, n2);
            }
            return true;
        }
        if (string.matches("thay_[0-9]{1,2}_[0-2]_[0-9]{1,2}_[0-9]{1,8}_[0-9]{1,2}")) {
            String[] stringArray = string.split("_");
            int n3 = Integer.parseInt(stringArray[1]);
            if (n3 >= 48) {
                return true;
            }
            int n4 = Bulletin.period(n3);
            int n5 = n3 - Bulletin.base(n4);
            Agenda agenda = Guild.open(serverPlayer);
            Agenda.Page page = agenda.page[n4];
            int n6 = Integer.parseInt(stringArray[3]);
            if (!Guild.valid(serverPlayer) || Isekai.val((Player)serverPlayer, "inside") != 0) {
                Isekai.say(serverPlayer, "\u00a7e\u0110\u1ed5i ngo\u00e0i th\u00e1p \u1edf ch\u1ebf \u0111\u1ed9 sinh t\u1ed3n.");
                return true;
            }
            if (page.date != Integer.parseInt(stringArray[4]) || page.at(n5) != Integer.parseInt(stringArray[5]) || !page.swap(n5, Integer.parseInt(stringArray[2]), n6)) {
                Isekai.say(serverPlayer, "\u00a7eL\u1ef1a ch\u1ecdn \u0111\u00e3 thay \u0111\u1ed5i. M\u1edf l\u1ea1i b\u1ea3ng \u0111\u1ec3 xem.");
                return true;
            }
            if (agenda.root.m_128451_("pinned") == n3 + 1) {
                agenda.clearPin();
            }
            Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 \u0111\u1ed5i \u2022 " + Agenda.NAME[n6] + " \u00d7" + Agenda.need(n4, n6) + " \u2022 C\u00f2n " + page.left() + " l\u01b0\u1ee3t.");
            Isekai.btn(serverPlayer, "Ghim vi\u1ec7c m\u1edbi", "ghim" + n3, "V\u1ec1 danh s\u00e1ch", ROUTES[n3 / 8]);
            return true;
        }
        switch (string) {
            case "ngay": {
                int n7 = 0;
                break;
            }
            case "tuan": {
                int n7 = 1;
                break;
            }
            case "tuan2": {
                int n7 = 2;
                break;
            }
            case "thang": {
                int n7 = 3;
                break;
            }
            case "thang2": {
                int n7 = 4;
                break;
            }
            case "thang3": {
                int n7 = 5;
                break;
            }
            case "diemhoi": {
                int n7 = 6;
                break;
            }
            default: {
                int n7 = n = -1;
            }
        }
        if (n < 0) {
            return false;
        }
        Object object = Guild.open(serverPlayer);
        int n8 = ((Agenda)object).page[1].activity();
        if (n == 6) {
            Isekai.say(serverPlayer, "\u00a76N\u0103ng \u0111\u1ed9ng tu\u1ea7n \u2022 " + n8 + " \u0111i\u1ec3m");
            Isekai.say(serverPlayer, "\u00a7bNg\u00e0y +10 \u2022 Tu\u1ea7n +20 m\u1ed7i vi\u1ec7c \u2022 T\u1ef1 nh\u1eadn qu\u00e0");
            for (int i = 0; i < Agenda.MILE.length; ++i) {
                Isekai.say(serverPlayer, (n8 >= Agenda.MILE[i] ? "\u00a7a\u2713 " : "\u00a77\u25c7 ") + Agenda.MILE[i] + " \u2022 " + (i + 1) * 2 + " h\u1ea1t, " + (i + 1) * 2 + " ng\u1ecdc, " + (i + 1) * 45 + " \u00e1nh sao v\u00e0 " + (i + 1) * 400 + " EXP");
            }
            Isekai.say(serverPlayer, "\u00a77M\u1ed1c ng\u00e0y 4 v\u00e0 6 \u2022 tu\u1ea7n 8 v\u00e0 12 \u2022 th\u00e1ng 12 v\u00e0 18");
            Isekai.say(serverPlayer, "\u00a77\u0110\u1ed5i l\u00fac 0 gi\u1edd Vi\u1ec7t Nam \u2022 Th\u1ee9 hai \u2022 Ng\u00e0y 1");
        } else {
            int n9 = Bulletin.period(n * 8);
            int n10 = n * 8 - Bulletin.base(n9);
            Agenda.Page page = ((Agenda)object).page[n9];
            Isekai.say(serverPlayer, "\u00a76" + Agenda.PERIOD[n9] + "  " + page.done() + "/" + page.count + " \u00a77\u2022 Trang " + (n10 / 8 + 1) + "/" + (n9 + 1) + "  \u00a7bB\u1ea5m t\u00ean \u0111\u1ec3 ghim ho\u1eb7c \u0111\u1ed5i");
            for (int i = n10; i < n10 + 8; ++i) {
                int n11 = page.at(i);
                int n12 = Agenda.need(n9, n11);
                Isekai.btn(serverPlayer, (page.progress(n11) >= n12 ? "\u2713 " : "") + Agenda.NAME[n11] + " " + page.progress(n11) + "/" + n12, "xem" + (Bulletin.base(n9) + i));
            }
            if (n9 == 1) {
                Isekai.btn(serverPlayer, "Tu\u1ea7n 1/2", "tuan", "Tu\u1ea7n 2/2", "tuan2");
            }
            if (n9 == 2) {
                Isekai.btn(serverPlayer, "Th\u00e1ng 1/3", "thang", "2/3", "thang2", "3/3", "thang3");
            }
        }
        Isekai.btn(serverPlayer, "Ng\u00e0y", "ngay", "Tu\u1ea7n", "tuan", "Th\u00e1ng", "thang", "M\u1ed1c", "diemhoi", "Th\u01b0 h\u1ed9i", "thuhoi", "B\u1ecf ghim", "boghim");
        return true;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void mine(BlockEvent.BreakEvent breakEvent) {
        CropBlock cropBlock;
        ServerPlayer serverPlayer;
        Player player = breakEvent.getPlayer();
        if (!(player instanceof ServerPlayer) || !Retreat.player(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = breakEvent.getState().m_60734_();
        ResourceLocation resourceLocation = ForgeRegistries.BLOCKS.getKey((Object)player);
        if (resourceLocation == null) {
            return;
        }
        String string = resourceLocation.m_135815_();
        if (player instanceof CropBlock && (cropBlock = (CropBlock)player).m_52307_(breakEvent.getState())) {
            Guild.hit(serverPlayer, 2);
            if (string.equals("wheat")) {
                Guild.hit(serverPlayer, 30);
            }
            if (string.equals("carrots")) {
                Guild.hit(serverPlayer, 31);
            }
            if (string.equals("potatoes")) {
                Guild.hit(serverPlayer, 48);
            }
            if (string.equals("beetroots")) {
                Guild.hit(serverPlayer, 49);
            }
        } else if (string.endsWith("_ore")) {
            Guild.hit(serverPlayer, 8);
            if (string.endsWith("copper_ore")) {
                Guild.hit(serverPlayer, 52);
            }
            if (string.endsWith("lapis_ore")) {
                Guild.hit(serverPlayer, 53);
            }
            if (string.endsWith("gold_ore")) {
                Guild.hit(serverPlayer, 33);
            }
            if (string.endsWith("redstone_ore")) {
                Guild.hit(serverPlayer, 34);
            }
            if (string.endsWith("coal_ore")) {
                Guild.hit(serverPlayer, 5);
            }
            if (string.endsWith("iron_ore")) {
                Guild.hit(serverPlayer, 6);
            }
        } else if (string.equals("sand") || string.equals("red_sand")) {
            Guild.hit(serverPlayer, 54);
        } else if (string.equals("clay")) {
            Guild.hit(serverPlayer, 55);
        } else if (string.equals("stone") || string.equals("deepslate")) {
            Guild.hit(serverPlayer, 35);
        } else if (string.endsWith("_log") || string.endsWith("_stem") && !string.contains("melon") && !string.contains("pumpkin")) {
            Guild.hit(serverPlayer, 7);
        }
    }

    @SubscribeEvent
    public void craft(PlayerEvent.ItemCraftedEvent itemCraftedEvent) {
        Player player = itemCraftedEvent.getEntity();
        if (player instanceof ServerPlayer) {
            int n;
            ServerPlayer serverPlayer = (ServerPlayer)player;
            player = itemCraftedEvent.getCrafting();
            ResourceLocation resourceLocation = ForgeRegistries.ITEMS.getKey((Object)player.m_41720_());
            if (resourceLocation == null || player.m_41619_()) {
                return;
            }
            Guild.hit(serverPlayer, 12);
            String string = resourceLocation.m_135815_();
            int n2 = string.endsWith("_fence") ? 56 : (string.equals("chest") ? 57 : (string.equals("bread") ? 11 : (string.equals("torch") ? 13 : (string.endsWith("_planks") ? 14 : (string.endsWith("_stairs") ? 36 : (n = string.equals("stick") ? 38 : -1))))));
            if (n >= 0) {
                Guild.event(serverPlayer, n, player.m_41613_(), null);
            }
        }
    }

    @SubscribeEvent
    public void furnace(PlayerEvent.ItemSmeltedEvent itemSmeltedEvent) {
        Player player = itemSmeltedEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ResourceLocation resourceLocation;
            ServerPlayer serverPlayer = (ServerPlayer)player;
            int n = Math.max(1, itemSmeltedEvent.getSmelting().m_41613_());
            Guild.event(serverPlayer, 9, n, null);
            if (itemSmeltedEvent.getSmelting().m_41614_()) {
                Guild.event(serverPlayer, 37, n, null);
            }
            if ((resourceLocation = ForgeRegistries.ITEMS.getKey((Object)itemSmeltedEvent.getSmelting().m_41720_())) != null) {
                if (resourceLocation.m_135815_().equals("glass")) {
                    Guild.event(serverPlayer, 58, n, null);
                }
                if (resourceLocation.m_135815_().equals("baked_potato")) {
                    Guild.event(serverPlayer, 59, n, null);
                }
            }
        }
    }

    @SubscribeEvent
    public void trade(TradeWithVillagerEvent tradeWithVillagerEvent) {
        Player player = tradeWithVillagerEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            Guild.hit(serverPlayer, 4);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void breed(BabyEntitySpawnEvent babyEntitySpawnEvent) {
        Player player = babyEntitySpawnEvent.getCausedByPlayer();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            if (babyEntitySpawnEvent.getChild() != null) {
                Guild.hit(serverPlayer, 3);
            }
        }
    }

    @SubscribeEvent
    public void eat(LivingEntityUseItemEvent.Finish finish) {
        LivingEntity livingEntity = finish.getEntity();
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
            if (finish.getItem().m_41614_()) {
                Guild.hit(serverPlayer, 10);
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void kill(LivingDeathEvent livingDeathEvent) {
        int n;
        ServerPlayer serverPlayer;
        Entity entity;
        block35: {
            block34: {
                entity = livingDeathEvent.getSource().m_7639_();
                if (!(entity instanceof ServerPlayer)) break block34;
                serverPlayer = (ServerPlayer)entity;
                if (livingDeathEvent.getEntity() instanceof Enemy && Guild.valid(serverPlayer)) break block35;
            }
            return;
        }
        Guild.hit(serverPlayer, 15);
        entity = ForgeRegistries.ENTITY_TYPES.getKey((Object)livingDeathEvent.getEntity().m_6095_());
        if (entity != null) {
            switch (entity.m_135815_()) {
                case "zombie": 
                case "husk": {
                    int n2 = 16;
                    break;
                }
                case "skeleton": 
                case "stray": {
                    int n2 = 17;
                    break;
                }
                case "spider": 
                case "cave_spider": {
                    int n2 = 18;
                    break;
                }
                case "creeper": {
                    int n2 = 19;
                    break;
                }
                case "drowned": {
                    int n2 = 60;
                    break;
                }
                default: {
                    int n2 = n = -1;
                }
            }
            if (n >= 0) {
                Guild.hit(serverPlayer, n);
            }
        }
        if ((n = livingDeathEvent.getEntity().m_19880_().contains("ik_foe")) != 0) {
            Guild.hit(serverPlayer, 44);
        } else {
            long l = Math.floorMod(serverPlayer.m_284548_().m_46468_(), 24000L);
            if (l >= 13000L && l < 23000L) {
                Guild.hit(serverPlayer, 39);
            }
            if (Isekai.dim(serverPlayer.m_284548_()).equals("minecraft:overworld")) {
                if (l < 12000L) {
                    Guild.hit(serverPlayer, 62);
                }
                if (livingDeathEvent.getEntity().m_146904_() < 0) {
                    Guild.hit(serverPlayer, 63);
                }
            }
        }
        if (livingDeathEvent.getSource().m_7640_() == serverPlayer) {
            Guild.hit(serverPlayer, 41);
        } else if (livingDeathEvent.getSource().m_7640_() instanceof Projectile) {
            Guild.hit(serverPlayer, 40);
            if (serverPlayer.m_20280_((Entity)livingDeathEvent.getEntity()) >= 64.0) {
                Guild.hit(serverPlayer, 61);
            }
        }
        if (n != 0 && Relics.load(serverPlayer).top() >= 6) {
            Isekai.fx(serverPlayer, "regeneration", 4, 0);
        }
        if (Isekai.val((Player)serverPlayer, "asc") != 0) {
            Isekai.xp(serverPlayer, n != 0 ? 120 : 75);
        }
    }

    static void visit(ServerPlayer serverPlayer, String string, int n) {
        if ((n & 1) != 0) {
            Guild.hit(serverPlayer, 68);
        }
        if ((n & 0x10) != 0) {
            Guild.hit(serverPlayer, 69);
        }
        if (string.endsWith(":river") || string.endsWith(":frozen_river")) {
            Guild.hit(serverPlayer, 70);
        }
        if (string.endsWith(":beach") || string.endsWith(":snowy_beach")) {
            Guild.hit(serverPlayer, 71);
        }
        if ((n & 0x200) != 0) {
            Guild.hit(serverPlayer, 45);
        }
        if ((n & 0x40) != 0) {
            Guild.hit(serverPlayer, 46);
        }
        if ((n & 0x20) != 0) {
            Guild.hit(serverPlayer, 47);
        }
        Guild.event(serverPlayer, 26, 1, string);
        if ((n & 8) != 0) {
            Guild.hit(serverPlayer, 27);
        }
        if ((n & 2) != 0) {
            Guild.hit(serverPlayer, 28);
        }
        if ((n & 4) != 0) {
            Guild.hit(serverPlayer, 29);
        }
    }
}

