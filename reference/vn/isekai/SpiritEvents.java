/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.ItemTags
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.GameType
 *  net.minecraftforge.event.entity.player.ItemFishedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.registries.ForgeRegistries
 */
package vn.isekai;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import vn.isekai.Constellation;
import vn.isekai.Festival;
import vn.isekai.Guild;
import vn.isekai.Harbour;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Retreat;
import vn.isekai.Spirits;
import vn.isekai.Stage;

public final class SpiritEvents {
    static void gain(ServerPlayer serverPlayer, int n, int n2) {
        Journey journey = Isekai.book((Player)serverPlayer);
        int n3 = Spirits.mark(journey, n2);
        if (n3 != 0) {
            for (int i = 0; i < 12; ++i) {
                if ((n3 & 1 << i) == 0) continue;
                Isekai.say(serverPlayer, "\u00a7d\u2726 Du k\u00fd \u2022 " + Spirits.STAMPS[i] + " \u00a76+1 H\u1ea1t sao");
            }
            if (Spirits.small(journey, "stamps") == 4095) {
                Isekai.say(serverPlayer, "\u00a76\u0110\u00e3 \u0111\u00f3ng \u0111\u1ee7 12 d\u1ea5u! Th\u01b0\u1edfng th\u00eam 8 H\u1ea1t sao.");
            }
            Isekai.cmd(serverPlayer, "playsound minecraft:block.amethyst_block.chime player @s ~ ~ ~ 0.6 1.1");
        }
        if (n > 0 && Spirits.bond(journey, n)) {
            Isekai.say(serverPlayer, "\u00a7b" + Spirits.NAME[Spirits.pet(journey)] + " \u0111\u00e3 l\u00ean b\u1eadc g\u1eafn b\u00f3. \u00a76+1 H\u1ea1t sao");
        }
    }

    static void order(ServerPlayer serverPlayer) {
        Guild.hit(serverPlayer, 1);
        Harbour.gain(serverPlayer, 1, false, false);
        Constellation.social(serverPlayer, 5);
        SpiritEvents.gain(serverPlayer, 3, 256);
        Festival.gain(serverPlayer, 2);
        if (Spirits.small(Isekai.book((Player)serverPlayer), "deliveries") == 3) {
            Isekai.say(serverPlayer, "\u00a7dM\u00e2y mu\u1ed1n \u0111\u1ed3ng h\u00e0nh c\u00f9ng b\u1ea1n! Nh\u1ea5n Alt + N.");
        }
    }

    static void clear(ServerPlayer serverPlayer, Stage stage) {
        Festival.gain(serverPlayer, stage.boss ? 6 : 3);
        SpiritEvents.gain(serverPlayer, stage.boss ? 8 : 4, (stage.boss ? 1024 : 0) | (stage.red ? 2048 : 0));
        if (stage.depth.intValue() == 5 && stage.depth.bitLength() < 31) {
            Isekai.say(serverPlayer, "\u00a76\u0110\u1ed1m c\u00f3 m\u1eb7t trong s\u1ed5 linh th\u00fa. Nh\u1ea5n Alt + N.");
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void fish(ItemFishedEvent itemFishedEvent) {
        ServerPlayer serverPlayer;
        Object object = itemFishedEvent.getEntity();
        if (!(object instanceof ServerPlayer && Retreat.player(serverPlayer = (ServerPlayer)object) && Isekai.val((Player)serverPlayer, "inside") == 0 && serverPlayer.m_6084_())) {
            return;
        }
        if (itemFishedEvent.getDrops().stream().noneMatch(itemStack -> !itemStack.m_41619_() && itemStack.m_204117_(ItemTags.f_13156_))) {
            return;
        }
        if (itemFishedEvent.getDrops().stream().anyMatch(itemStack -> Set.of("minecraft:cod", "minecraft:salmon").contains(String.valueOf(ForgeRegistries.ITEMS.getKey((Object)itemStack.m_41720_()))))) {
            Guild.hit(serverPlayer, 32);
        }
        if (itemFishedEvent.getDrops().stream().anyMatch(itemStack -> "minecraft:salmon".equals(String.valueOf(ForgeRegistries.ITEMS.getKey((Object)itemStack.m_41720_()))))) {
            Guild.hit(serverPlayer, 50);
        }
        if (Isekai.dim(serverPlayer.m_284548_()).equals("minecraft:overworld") && Math.floorMod(serverPlayer.m_284548_().m_46468_(), 24000L) < 12000L) {
            Guild.hit(serverPlayer, 51);
        }
        object = Isekai.book((Player)serverPlayer);
        ((Journey)object).add("angler", 1);
        Guild.hit(serverPlayer, 0);
        Harbour.gain(serverPlayer, 0, false, false);
        Constellation.social(serverPlayer, 4);
        SpiritEvents.gain(serverPlayer, 2, 128);
        Festival.gain(serverPlayer, 1);
        if (Spirits.small((Journey)object, "angler") == 5) {
            Isekai.say(serverPlayer, "\u00a7bLam \u0111\u00e3 nghe th\u1ea5y ti\u1ebfng g\u1ecdi c\u1ee7a b\u1ea1n. Nh\u1ea5n Alt + N.");
        }
    }

    static void second(ServerPlayer serverPlayer) {
        Journey journey = Isekai.book((Player)serverPlayer);
        if (Spirits.small(journey, "spiritCd") > 0) {
            journey.add("spiritCd", -1);
        }
        if (!Retreat.player(serverPlayer) || Isekai.val((Player)serverPlayer, "inside") != 0 || serverPlayer.f_19797_ / 20 % 5 != 0 && Spirits.small(journey, "stamps") == 4095) {
            return;
        }
        ServerLevel serverLevel = serverPlayer.m_284548_();
        BlockPos blockPos = serverPlayer.m_20183_();
        String string = serverLevel.m_204166_(blockPos).m_203543_().map(resourceKey -> resourceKey.m_135782_().toString()).orElse("");
        int n = Spirits.place(Isekai.dim(serverLevel), string, serverLevel.m_46468_(), serverPlayer.m_146903_(), serverPlayer.m_146904_(), serverPlayer.m_146907_(), serverLevel.m_45527_(blockPos), serverPlayer.m_20096_(), serverPlayer.m_5842_());
        Guild.visit(serverPlayer, string, n);
        if (n != 0) {
            SpiritEvents.gain(serverPlayer, 0, n);
        }
    }

    static boolean handle(ServerPlayer serverPlayer, String string) {
        boolean bl;
        boolean bl2 = string.matches("ban([1-9]|1[0-2])");
        boolean bl3 = Isekai.choose(string, "hat", 8);
        if (!(bl2 || bl3 || string.equals("phuc") || string.equals("linh"))) {
            return false;
        }
        boolean bl4 = bl = Isekai.val((Player)serverPlayer, "inside") == 1 && Isekai.dim(serverPlayer.m_284548_()).equals("isekai:tower") && serverPlayer.f_8941_.m_9290_() == GameType.ADVENTURE;
        if (!Retreat.player(serverPlayer) && !bl) {
            return true;
        }
        Journey journey = Isekai.book((Player)serverPlayer);
        int n = Spirits.pet(journey);
        if (string.equals("linh")) {
            Isekai.say(serverPlayer, "\u00a7eAlt + N \u2022 Linh th\u00fa, Du k\u00fd, \u0110\u1ed5i qu\u00e0   \u00a7bAlt + B \u2022 Ch\u00fac ph\u00fac");
            Isekai.say(serverPlayer, "\u00a7d" + Spirits.NAME[n] + "   \u00a7f" + Spirits.EFFECT[n] + "   \u00a76" + Journey.fmt(journey.read("seeds")) + " H\u1ea1t sao");
            Isekai.btn(serverPlayer, "M\u1ea7m", "ban1", "M\u00e2y", "ban2", "Lam", "ban3", "\u0110\u1ed1m", "ban4", "Ch\u00fac ph\u00fac", "phuc");
        } else if (bl2) {
            int n2 = Integer.parseInt(string.substring(3)) - 1;
            if (Spirits.select(journey, n2)) {
                Isekai.bar(serverPlayer, "\u00a7d" + Spirits.NAME[n2] + " \u2022 " + Spirits.SOUL[n2]);
            } else {
                Isekai.bar(serverPlayer, "\u00a7eCh\u01b0a m\u1edf \u2022 " + Spirits.state(journey).how(n2));
            }
        } else if (bl3) {
            int n3 = Integer.parseInt(string.substring(3)) - 1;
            if (Isekai.val((Player)serverPlayer, "inside") != 0) {
                Isekai.bar(serverPlayer, "\u00a7eR\u1eddi th\u00e1p tr\u01b0\u1edbc khi nh\u1eadn qu\u00e0.");
                return true;
            }
            if (Isekai.freeSlots(serverPlayer) < 1) {
                Isekai.bar(serverPlayer, "\u00a7eCh\u1eeba \u00f4 tr\u1ed1ng tr\u01b0\u1edbc khi \u0111\u1ed5i qu\u00e0.");
                return true;
            }
            if (!Spirits.spend(journey, n3)) {
                Isekai.bar(serverPlayer, "\u00a7eCh\u01b0a \u0111\u1ee7 H\u1ea1t sao.");
                return true;
            }
            if (Isekai.cmd(serverPlayer, "give @s " + Spirits.ITEM[n3]) < 1) {
                journey.add("seeds", Spirits.COST[n3]);
                Isekai.say(serverPlayer, "\u00a7cCh\u01b0a th\u1ec3 giao qu\u00e0. \u0110\u00e3 ho\u00e0n H\u1ea1t sao.");
            } else {
                Isekai.say(serverPlayer, "\u00a76\u0110\u00e3 nh\u1eadn " + Spirits.GIFTS[n3] + " \u2022 C\u00f2n " + Journey.fmt(journey.read("seeds")) + " H\u1ea1t sao.");
            }
        } else {
            if (!Spirits.activate(journey)) {
                Isekai.bar(serverPlayer, "\u00a7eCh\u00fac ph\u00fac c\u00f2n " + Spirits.small(journey, "spiritCd") + " gi\u00e2y.");
                return true;
            }
            Guild.hit(serverPlayer, 25);
            switch (n) {
                case 0: {
                    Isekai.fx(serverPlayer, "haste", 35, 0);
                    Isekai.fx(serverPlayer, "regeneration", 6, 0);
                    break;
                }
                case 1: {
                    Isekai.fx(serverPlayer, "speed", 25, 1);
                    Isekai.fx(serverPlayer, "slow_falling", 25, 0);
                    break;
                }
                case 2: {
                    Isekai.fx(serverPlayer, "water_breathing", 50, 0);
                    Isekai.fx(serverPlayer, "night_vision", 50, 0);
                    break;
                }
                case 4: {
                    Isekai.fx(serverPlayer, "night_vision", 35, 0);
                    Isekai.fx(serverPlayer, "haste", 35, 1);
                    break;
                }
                case 5: {
                    Isekai.fx(serverPlayer, "saturation", 1, 0);
                    Isekai.fx(serverPlayer, "regeneration", 8, 0);
                    break;
                }
                case 6: {
                    Isekai.fx(serverPlayer, "resistance", 14, 0);
                    Isekai.fx(serverPlayer, "absorption", 16, 0);
                    break;
                }
                case 7: {
                    Isekai.fx(serverPlayer, "slow_falling", 30, 0);
                    Isekai.fx(serverPlayer, "jump_boost", 25, 1);
                    break;
                }
                case 8: {
                    Isekai.fx(serverPlayer, "fire_resistance", 45, 0);
                    Isekai.fx(serverPlayer, "speed", 20, 0);
                    break;
                }
                case 9: {
                    Isekai.fx(serverPlayer, "dolphins_grace", 40, 0);
                    Isekai.fx(serverPlayer, "water_breathing", 40, 0);
                    break;
                }
                case 10: {
                    Isekai.cmd(serverPlayer, "effect give @a[distance=..12] regeneration 8 1 true");
                    break;
                }
                case 11: {
                    Isekai.fx(serverPlayer, "strength", 10, 1);
                    Isekai.fx(serverPlayer, "resistance", 12, 0);
                    break;
                }
                case 3: {
                    Isekai.fx(serverPlayer, "strength", 16, 0);
                    Isekai.fx(serverPlayer, "absorption", 20, 1);
                }
            }
            Isekai.cmd(serverPlayer, "particle minecraft:glow ~ ~1 ~ 0.48 0.55 0.48 0.02 18 normal @s");
            Isekai.bar(serverPlayer, "\u00a7d" + Spirits.NAME[n] + " \u2022 \u00a7f" + Spirits.EFFECT[n]);
        }
        return true;
    }
}

