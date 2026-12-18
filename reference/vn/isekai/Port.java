/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Chimes;
import vn.isekai.CloudDay;
import vn.isekai.Coast;
import vn.isekai.Cycle;
import vn.isekai.HarborFix;
import vn.isekai.Isekai;
import vn.isekai.MoonBuild;
import vn.isekai.MoonFair;
import vn.isekai.Quay110;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Saga;
import vn.isekai.Siege;

@Mod.EventBusSubscriber(modid="isekai")
public final class Port {
    static final String[] dest = new String[]{"C\u1ea7u Nam", "Qu\u1ea3ng tr\u01b0\u1eddng", "N\u00f4ng tr\u1ea1i", "M\u00ea cung", "Th\u1ee7 th\u00e0nh", "B\u1ebfn c\u0169"};
    static final String[] npc = new String[]{"M\u1ed9c", "An", "L\u00faa"};
    static final String[] job = new String[]{"fletcher", "mason", "farmer"};
    static final int[][] pos = new int[][]{{-5, 85}, {5, 85}, {39, 84}};
    static final String[][] lines = new String[][]{{"C\u00f3 g\u1ed7, t\u00f4i s\u1ebd d\u1ef1ng l\u1ea1i m\u00e1i nh\u00e0 \u0111\u1ea7u ti\u00ean.", "Gi\u00f3 qua x\u00e0 nh\u00e0 nghe nh\u01b0 ti\u1ebfng s\u00e1o.", "T\u00f4i \u0111\u00e3 gi\u1eef cho b\u1ea1n ch\u1ed7 ng\u1ed3i c\u1ea1nh c\u1eeda s\u1ed5."}, {"Qu\u1eb7ng t\u1ed1t s\u1ebd gi\u1eef n\u1ed5i c\u1ea3 b\u1ebfn c\u1ea3ng.", "Nh\u1eefng vi\u00ean \u0111\u00e1 n\u00e0y t\u1eebng \u1edf trong ng\u1ef1c h\u1ed9 th\u1ea7n.", "Nh\u00ecn k\u00eca, ng\u1ecdn \u0111\u00e8n l\u1ea1i r\u1ecdi t\u1edbi t\u1eadn bi\u1ec3n m\u00e2y."}, {"Gieo h\u1ea1t \u1edf ki\u1ec7n r\u01a1m nh\u00e9. C\u00f3 b\u1ea1n t\u01b0\u1edbi th\u00ec c\u00e2y l\u1edbn nhanh h\u01a1n.", "V\u1ee5 t\u1edbi m\u00ecnh chia h\u1ea1t gi\u1ed1ng cho c\u1ea3 l\u00e0ng.", "T\u00f4i s\u1ebd \u0111\u1ec3 d\u00e0nh b\u00e1nh n\u00f3ng cho b\u1ea1n m\u1ed7i ng\u00e0y."}};

    @SubscribeEvent
    public static void preserve(BlockEvent.BreakEvent breakEvent) {
        ServerPlayer serverPlayer;
        Player player;
        if (breakEvent.getPlayer().m_7500_() || !((player = breakEvent.getPlayer()) instanceof ServerPlayer) || !Retreat.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = breakEvent.getPos();
        int n = player.m_123341_();
        int n2 = player.m_123342_();
        int n3 = player.m_123343_();
        if (n2 < 286 || n2 > 305 || n3 < 73 || n3 > 99) {
            return;
        }
        int[][] nArray = Coast.farms;
        int n4 = nArray.length;
        for (int i = 0; i < n4; ++i) {
            int[] nArray2 = nArray[i];
            if (nArray2[0] != n || nArray2[1] != n3 || n2 != 286 || Realm.get(Quay110.world(serverPlayer), "plot" + Arrays.asList(Coast.farms).indexOf(nArray2)) <= 0) continue;
            breakEvent.setCanceled(true);
        }
        for (int i = 0; i < 4; ++i) {
            if (Math.abs(n - Coast.lots[i][0]) > 4 || Math.abs(n3 - Coast.lots[i][1]) > 4) continue;
            for (n4 = 0; n4 < Quay110.level(Quay110.world(serverPlayer), i); ++n4) {
                String string = new Quay110.Plan((int)i, (int)n4).m.get(player);
                if (string == null || !Chimes.match(serverPlayer, (BlockPos)player, string)) continue;
                breakEvent.setCanceled(true);
                return;
            }
        }
    }

    static double range(double d) {
        return d >= 60.0 && d < 146.0 ? 0.0 : d;
    }

    static void info(ServerPlayer serverPlayer, String string) {
        MoonFair.tell(serverPlayer, string);
        Realm.msg(serverPlayer, string);
    }

    static void hop(ServerPlayer serverPlayer, int n) {
        BlockPos blockPos;
        if (Siege.games.containsKey(serverPlayer.m_284548_()) && Siege.games.get((Object)serverPlayer.m_284548_()).team.containsKey(Realm.uid(serverPlayer))) {
            Realm.msg(serverPlayer, "\u0110ang th\u1ee7 th\u00e0nh. \u0110i b\u1ed9 r\u1eddi \u0111\u1ea5u tr\u01b0\u1eddng n\u1ebfu mu\u1ed1n b\u1ecf l\u01b0\u1ee3t.");
            return;
        }
        int n2 = Coast.gates[n][0];
        int n3 = Coast.gates[n][1];
        ServerLevel serverLevel = serverPlayer.m_284548_();
        if (!(serverLevel.m_46749_(blockPos = new BlockPos(n2, 285, n3)) && serverLevel.m_8055_(blockPos).m_280296_() && serverLevel.m_8055_(new BlockPos(n2, 286, n3)).m_60795_() && serverLevel.m_8055_(new BlockPos(n2, 287, n3)).m_60795_())) {
            Realm.msg(serverPlayer, "B\u1ebfn ch\u01b0a t\u1ea3i xong. \u0110i t\u1eebng ch\u1eb7ng qua C\u1ea7u Nam (\u22125, 60) v\u00e0 Qu\u1ea3ng tr\u01b0\u1eddng (0, 83).");
            Isekai.btn(serverPlayer, "Ch\u1ecdn b\u1ebfn", "mdpboat");
            return;
        }
        serverPlayer.m_8999_(serverLevel, (double)n2 + 0.5, 286.0, (double)n3 + 0.5, n == 3 ? 90.0f : (n == 2 ? -90.0f : (n == 5 ? 180.0f : 0.0f)), 8.0f);
        MoonFair.tell(serverPlayer, "\u00a7b" + dest[n] + " \u2022 \u0110\u00f3ng b\u1ea3ng \u0111\u1ec3 di chuy\u1ec3n");
        Realm.msg(serverPlayer, "\u0110\u00e3 t\u1edbi " + dest[n] + ".");
        Isekai.btn(serverPlayer, "B\u1ea3n \u0111\u1ed3", "mdport", "\u0110i ti\u1ebfp", "mdpboat");
    }

    static void mine(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        String string = "lastMine" + n;
        long l = MoonFair.time(serverPlayer);
        long l2 = compoundTag.m_128454_(string) - l;
        if (l2 > 0L && l2 <= 240L) {
            MoonFair.tell(serverPlayer, "\u00a77Tr\u1ee5 h\u1ed3i sau " + (l2 + 19L) / 20L + "s");
            return;
        }
        int n2 = Coast.mineral[n].contains("iron") ? 1 : 0;
        int n3 = 1 + Quay110.open(Quay110.world(serverPlayer), 1) + (Realm.get(compoundTag, "skill" + n2) >= 12 ? 1 : 0);
        Saga.inc(compoundTag, "res" + n2, n3);
        Saga.inc(compoundTag, "skill" + n2, 1);
        compoundTag.m_128356_(string, l + 200L);
        MoonFair.sound(serverPlayer, n2 == 0 ? "block.wood.break" : "block.stone.break", 1.0f);
        MoonFair.tell(serverPlayer, "\u00a76+" + n3 + " " + Quay110.costs[n2] + " \u2022 " + Quay110.wallet(compoundTag));
    }

    static String crop(int n) {
        return n == 0 ? "hay_block" : (n == 1 ? "moss_block" : (n == 2 ? "flowering_azalea_leaves" : "pumpkin"));
    }

    static void plant(ServerPlayer serverPlayer, int n, boolean bl) {
        int n2;
        int n3;
        BlockPos blockPos;
        CompoundTag compoundTag = Quay110.world(serverPlayer);
        ServerLevel serverLevel = serverPlayer.m_284548_();
        if (!serverLevel.m_46749_(blockPos = new BlockPos(n3 = Coast.farms[n][0], 286, n2 = Coast.farms[n][1]))) {
            return;
        }
        String string = "plot" + n;
        int n4 = Realm.get(compoundTag, string);
        long l = MoonFair.time(serverPlayer);
        long l2 = compoundTag.m_128454_(string + "end");
        if (!Chimes.match(serverPlayer, blockPos, Port.crop(n4))) {
            return;
        }
        if (n4 == 1 || n4 == 2) {
            if (l2 <= l || l2 - l > 1200L) {
                n4 = 3;
                serverLevel.m_7731_(blockPos, MoonBuild.state(Port.crop(3)), 2);
                Realm.put(compoundTag, string, 3);
                Realm.of(serverPlayer).m_77762_();
            } else if (n4 == 1 && l2 - l <= 500L) {
                n4 = 2;
                serverLevel.m_7731_(blockPos, MoonBuild.state(Port.crop(2)), 2);
                Realm.put(compoundTag, string, 2);
                Realm.of(serverPlayer).m_77762_();
            }
        }
        if (!bl) {
            if (n4 == 3 && MoonFair.close(serverPlayer, n3, n2, 12.0)) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)n3 + 0.5, 287.3, (double)n2 + 0.5, 4, 0.3);
            }
            return;
        }
        CompoundTag compoundTag2 = CloudDay.dataMD(serverPlayer);
        if (n4 == 0) {
            Realm.put(compoundTag, string + "owner", Realm.uid(serverPlayer));
            Realm.put(compoundTag, string + "water", "");
            compoundTag.m_128356_(string + "end", l + 1000L);
            n4 = 1;
            MoonFair.tell(serverPlayer, "\u00a7a\u0110\u00e3 gieo \u2022 Ch\u00edn sau 50 gi\u00e2y. R\u1ee7 b\u1ea1n t\u01b0\u1edbi \u0111\u1ec3 b\u1edbt 20 gi\u00e2y.");
        } else if (n4 == 3) {
            if (!Realm.uid(serverPlayer).equals(Realm.str(compoundTag, string + "owner")) && l < l2 + 1200L) {
                MoonFair.tell(serverPlayer, "\u00a7eCh\u1edd ch\u1ee7 v\u01b0\u1eddn h\u00e1i trong ph\u00fat \u0111\u1ea7u.");
                return;
            }
            int n5 = 3 + (Realm.get(compoundTag2, "path") == 1 ? 1 : 0) + Quay110.open(compoundTag, 0) + (Realm.get(compoundTag2, "skill2") >= 12 ? 1 : 0);
            Saga.inc(compoundTag2, "res2", n5);
            Saga.inc(compoundTag2, "skill2", 1);
            n4 = 0;
            MoonFair.tell(serverPlayer, "\u00a76+" + n5 + " n\u00f4ng s\u1ea3n \u2022 " + Quay110.wallet(compoundTag2));
        } else {
            if (!Realm.uid(serverPlayer).equals(Realm.str(compoundTag, string + "owner")) && Realm.str(compoundTag, string + "water").isEmpty()) {
                Realm.put(compoundTag, string + "water", Realm.uid(serverPlayer));
                compoundTag.m_128356_(string + "end", Math.max(l, l2 - 400L));
                Saga.inc(compoundTag2, "res2", 1);
                MoonFair.tell(serverPlayer, "\u00a7bT\u01b0\u1edbi gi\u00fap b\u1ea1n \u2022 +1 n\u00f4ng s\u1ea3n");
            } else {
                MoonFair.tell(serverPlayer, "\u00a7aCh\u00edn sau " + (l2 - l + 19L) / 20L + "s");
            }
            Realm.of(serverPlayer).m_77762_();
            return;
        }
        serverLevel.m_7731_(blockPos, MoonBuild.state(Port.crop(n4)), 2);
        Realm.put(compoundTag, string, n4);
        Realm.of(serverPlayer).m_77762_();
        MoonFair.sound(serverPlayer, "block.crop.break", 1.0f);
    }

    static void rune(ServerPlayer serverPlayer, int n) {
        int n2;
        int n3;
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        int n4 = Cycle.day();
        if (Realm.get(compoundTag, "labDay") != n4) {
            Realm.put(compoundTag, "labDay", n4);
            Realm.put(compoundTag, "labBits", 0);
        }
        if ((n3 = (n2 = Realm.get(compoundTag, "labBits")) | 1 << n) == n2) {
            MoonFair.tell(serverPlayer, "\u00a77\u0110\u00e3 nh\u1eb7t \u1ea5n n\u00e0y h\u00f4m nay.");
            return;
        }
        Realm.put(compoundTag, "labBits", n3);
        MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 1.2f);
        if (n3 == 7) {
            Saga.inc(compoundTag, "labWin", 1);
            Saga.inc(compoundTag, "coin", 6);
            Saga.inc(compoundTag, "petal", 3);
            Port.info(serverPlayer, "\u00a76\u0110\u1ee7 3 \u1ea5n \u2022 +6 xu, +3 c\u00e1nh \u0111\u00e0o. M\u1edf B\u1ebfn ph\u00e0 \u0111\u1ec3 v\u1ec1 l\u00e0ng.");
        } else {
            MoonFair.tell(serverPlayer, "\u00a7d\u1ea4n c\u1ed5 \u2022 " + Integer.bitCount(n3) + "/3");
        }
    }

    static void people(ServerPlayer serverPlayer, int n) {
        int n2 = pos[n][0];
        int n3 = pos[n][1];
        if (!MoonFair.close(serverPlayer, n2, n3, 22.0) || !serverPlayer.m_284548_().m_46749_(new BlockPos(n2, 285, n3)) || serverPlayer.m_284548_().m_8055_(new BlockPos(n2, 285, n3)).m_60795_()) {
            return;
        }
        String string = "port110_" + n;
        Isekai.cmd(serverPlayer, "execute positioned " + ((double)n2 + 0.5) + " 286 " + ((double)n3 + 0.5) + " unless entity @e[tag=" + string + ",distance=..8] run summon minecraft:villager ~ ~ ~ {Tags:[\"" + string + "\"],NoAI:1b,Silent:1b,PersistenceRequired:1b,Invulnerable:1b,CustomNameVisible:1b,CustomName:'{\"text\":\"" + npc[n] + " \u2022 " + Quay110.costs[n] + "\",\"color\":\"yellow\"}',VillagerData:{profession:\"minecraft:" + job[n] + "\",level:2,type:\"minecraft:plains\"}}");
    }

    static void visit(ServerPlayer serverPlayer, int n) {
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        int n2 = Realm.get(compoundTag, "friend" + n);
        int n3 = Cycle.day();
        Realm.msg(serverPlayer, npc[n] + " \u2022 " + lines[n][Math.min(2, n2 / 2)]);
        if (Realm.get(compoundTag, "jobDay" + n) >= n3) {
            MoonFair.tell(serverPlayer, "\u00a7d" + npc[n] + " \u2022 Th\u00e2n t\u00ecnh " + n2 + " \u2022 Mai g\u1eb7p l\u1ea1i!");
            return;
        }
        int n4 = 2 + Math.floorMod(n3 + n, 2);
        if (Realm.get(compoundTag, "res" + n) < n4) {
            Port.info(serverPlayer, "\u00a7e" + npc[n] + " c\u1ea7n " + n4 + " " + Quay110.costs[n] + ". Nh\u1ea5p l\u1ea1i khi c\u00f3 \u0111\u1ee7 \u0111\u1ec3 giao.");
            return;
        }
        if (compoundTag.m_128454_("consent" + n) <= MoonFair.time(serverPlayer) || compoundTag.m_128454_("consent" + n) > MoonFair.time(serverPlayer) + 160L) {
            compoundTag.m_128356_("consent" + n, MoonFair.time(serverPlayer) + 160L);
            MoonFair.tell(serverPlayer, "\u00a7eNh\u1ea5p l\u1ea1i trong 8s \u0111\u1ec3 giao " + n4 + " " + Quay110.costs[n] + " cho " + npc[n]);
            return;
        }
        int n5 = 3 + Quay110.open(Quay110.world(serverPlayer), 2);
        Realm.put(compoundTag, "jobDay" + n, n3);
        Saga.inc(compoundTag, "res" + n, -n4);
        Saga.inc(compoundTag, "friend" + n, 1);
        Saga.inc(compoundTag, "coin", n5);
        MoonFair.sound(serverPlayer, "entity.villager.yes", 1.0f);
        Port.info(serverPlayer, "\u00a7a" + npc[n] + " \u2022 Th\u00e2n t\u00ecnh " + (n2 + 1) + " \u2022 +" + n5 + " xu");
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void talk(PlayerInteractEvent.EntityInteract entityInteract) {
        ServerPlayer serverPlayer;
        Player player = entityInteract.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        for (int i = 0; i < 3; ++i) {
            if (!entityInteract.getTarget().m_19880_().contains("port110_" + i)) continue;
            entityInteract.setCanceled(true);
            entityInteract.setCancellationResult(InteractionResult.SUCCESS);
            if (entityInteract.getHand() == InteractionHand.MAIN_HAND && CloudDay.active(serverPlayer) && MoonFair.close(serverPlayer, pos[i][0], pos[i][1], 6.0)) {
                Port.visit(serverPlayer, i);
            }
            return;
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void click(PlayerInteractEvent.RightClickBlock rightClickBlock) {
        int n;
        ServerPlayer serverPlayer;
        Player player = rightClickBlock.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = rightClickBlock.getPos();
        int n2 = player.m_123341_();
        int n3 = player.m_123343_();
        int n4 = player.m_123342_();
        if (n3 < 70 || n4 < 285 || n4 > 288) {
            return;
        }
        int n5 = -1;
        if (n4 > 285 && n4 <= 287) {
            if (n2 == 0 && n3 == 86) {
                n5 = 40;
            }
            if (n2 == 0 && n3 == 115) {
                n5 = 41;
            }
            for (n = 0; n < Coast.ore.length; ++n) {
                if (n2 != Coast.ore[n][0] || n3 != Coast.ore[n][1]) continue;
                n5 = n;
            }
            for (n = 0; n < 4; ++n) {
                if (n2 == Coast.farms[n][0] && n3 == Coast.farms[n][1] && n4 == 286) {
                    n5 = 10 + n;
                }
                if (n2 == Coast.pillars[n][0] && n3 == Coast.pillars[n][1]) {
                    n5 = 30 + n;
                }
                if (n2 != Coast.lots[n][0] - 3 || n3 != Coast.lots[n][1] + (n < 2 ? 5 : -5)) continue;
                n5 = 50 + n;
            }
        }
        for (n = 0; n < 3; ++n) {
            if (n2 != Coast.seals[n][0] || n3 != Coast.seals[n][1] || n4 != 285 || !Chimes.match(serverPlayer, (BlockPos)player, Coast.dye[n] + "_glazed_terracotta")) continue;
            n5 = 20 + n;
        }
        if (n5 < 0) {
            return;
        }
        rightClickBlock.setCanceled(true);
        rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
        if (rightClickBlock.getHand() != InteractionHand.MAIN_HAND || !CloudDay.active(serverPlayer) || !MoonFair.close(serverPlayer, n2, n3, 5.0)) {
            return;
        }
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        if (n5 < 10) {
            Port.mine(serverPlayer, compoundTag, n5);
        } else if (n5 < 20) {
            HarborFix.plant(serverPlayer, n5 - 10, true);
        } else if (n5 < 30) {
            Port.rune(serverPlayer, n5 - 20);
        } else if (n5 < 40) {
            Siege.strike(serverPlayer, n5 - 30);
        } else if (n5 == 41) {
            Siege.join(serverPlayer);
        } else if (n5 >= 50) {
            Port.info(serverPlayer, "\u00a76" + Quay110.titles[n5 - 50] + " \u2022 /hoi md \u2192 T\u00e2n C\u1ea3ng \u2192 X\u00e2y l\u00e0ng");
        } else {
            Port.info(serverPlayer, "\u00a7b/hoi md \u2192 T\u00e2n C\u1ea3ng \u2022 Ch\u1ecdn x\u00e2y l\u00e0ng, b\u1ebfn ph\u00e0 ho\u1eb7c nh\u1eadt k\u00fd");
        }
    }

    static void pulse(ServerPlayer serverPlayer, long l) {
        int n;
        Siege.pulse(serverPlayer, l);
        if (l % 8L == 0L && MoonFair.close(serverPlayer, 0, 86, 22.0) && Quay110.world(serverPlayer).m_128454_("lights") > l) {
            for (n = 0; n < 8; ++n) {
                double d = 0.04 * (double)l + (double)n * Math.PI / 4.0;
                MoonFair.spark(serverPlayer, n % 2 == 0 ? ParticleTypes.f_123810_ : ParticleTypes.f_276452_, 0.5 + 7.0 * Math.sin(d), 291.0 + 2.0 * Math.cos(2.0 * d), 86.5 + 7.0 * Math.cos(d), 5, 0.35);
            }
        }
        if (serverPlayer.m_20189_() < 54.0 || l % 20L != 0L || !MoonFair.live(serverPlayer)) {
            return;
        }
        if (l % 120L == 0L) {
            for (n = 0; n < 3; ++n) {
                Port.people(serverPlayer, n);
            }
        }
        if (serverPlayer.m_20185_() > 22.0) {
            for (n = 0; n < 4; ++n) {
                Port.plant(serverPlayer, n, false);
            }
        }
        if (l % 40L != 0L) {
            return;
        }
        if (MoonFair.close(serverPlayer, 0, 86, 5.0)) {
            MoonFair.tell(serverPlayer, "\u00a76T\u00e2n C\u1ea3ng \u2022 /hoi md \u2192 T\u00e2n C\u1ea3ng");
        }
        if (MoonFair.close(serverPlayer, -28, 86, 3.0)) {
            MoonFair.tell(serverPlayer, "\u00a7aM\u00ea cung \u2022 Nh\u1ea5p 3 \u00f4 g\u1ed1m m\u00e0u tr\u00ean s\u00e0n");
        }
        if (MoonFair.close(serverPlayer, 39, 86, 4.0)) {
            MoonFair.tell(serverPlayer, "\u00a7aNh\u1ea5p ki\u1ec7n r\u01a1m \u0111\u1ec3 gieo \u2022 B\u1ea1n b\u00e8 c\u00f3 th\u1ec3 t\u01b0\u1edbi");
        }
        if (MoonFair.close(serverPlayer, 0, 115, 5.0) && !Siege.games.containsKey(serverPlayer.m_284548_())) {
            MoonFair.tell(serverPlayer, "\u00a7cNh\u1ea5p tr\u1ee5 \u0111\u1ecf \u2022 \u0110\u1ee3i \u0111\u1ed3ng \u0111\u1ed9i 9 gi\u00e2y");
        }
        for (n = 0; n < 6; ++n) {
            if (!MoonFair.close(serverPlayer, Coast.ore[n][0], Coast.ore[n][1], 3.0)) continue;
            MoonFair.tell(serverPlayer, "\u00a7eNh\u1ea5p tr\u1ee5 l\u1ea5y " + Quay110.costs[Coast.mineral[n].contains("iron") ? 1 : 0]);
        }
        for (int[] nArray : Coast.seals) {
            if (!MoonFair.close(serverPlayer, nArray[0], nArray[1], 4.0)) continue;
            MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)nArray[0] + 0.5, 286.45, (double)nArray[1] + 0.5, 8, 0.18);
        }
    }

    static void story(ServerPlayer serverPlayer, CompoundTag compoundTag) {
        int n = 0;
        for (int i = 0; i < 3; ++i) {
            n += Realm.get(compoundTag, "friend" + i);
        }
        int[] nArray = new int[]{Realm.get(compoundTag, "skill0") + Realm.get(compoundTag, "skill1"), Realm.get(compoundTag, "skill2"), n + Realm.get(compoundTag, "helpPort"), Realm.get(compoundTag, "labWin"), Realm.get(compoundTag, "portWins"), Quay110.total(Quay110.world(serverPlayer))};
        int[] nArray2 = new int[]{4, 1, 1, 1, 1, 8};
        String[] stringArray = new String[]{"L\u1eadp b\u1ebfn \u2022 Nh\u1ea5p tr\u1ee5 g\u1ed7 ho\u1eb7c qu\u1eb7ng", "\u0110\u01a1m hoa \u2022 Thu ho\u1ea1ch v\u01b0\u1eddn", "Ng\u01b0\u1eddi nh\u00e0 \u2022 G\u00f3p v\u1eadt li\u1ec7u ho\u1eb7c giao \u0111\u01a1n", "M\u1eadt l\u1ed1i \u2022 Thu \u0111\u1ee7 ba \u1ea5n", "Gi\u1eef b\u1edd \u2022 Th\u1eafng m\u1ed9t tr\u1eadn th\u1ee7 th\u00e0nh", "\u0110\u00eam h\u1ed9i \u2022 X\u00e2y xong l\u00e0ng"};
        int n2 = Realm.get(compoundTag, "chapterPort");
        while (n2 < 6 && nArray[n2] >= nArray2[n2]) {
            Saga.inc(compoundTag, "petal", 2);
            Realm.put(compoundTag, "chapterPort", ++n2);
            Realm.msg(serverPlayer, "\u00a76Ho\u00e0n th\u00e0nh ch\u01b0\u01a1ng " + n2 + " \u2022 +2 c\u00e1nh \u0111\u00e0o");
        }
        if (n2 < 6) {
            Realm.msg(serverPlayer, "Ch\u01b0\u01a1ng " + (n2 + 1) + " \u2022 " + stringArray[n2] + " \u2022 " + nArray[n2] + "/" + nArray2[n2]);
        } else if (Realm.get(compoundTag, "path") == 0) {
            Realm.msg(serverPlayer, "L\u00e0ng \u0111\u00e3 s\u00e1ng \u0111\u00e8n. Ch\u1ecdn m\u1ed9t l\u1eddi h\u1ee9a l\u00e2u d\u00e0i.");
            Isekai.btn(serverPlayer, "Ng\u01b0\u1eddi gi\u1eef v\u01b0\u1eddn \u2022 th\u00eam 1 n\u00f4ng s\u1ea3n", "mdpseed", "L\u00ednh g\u00e1c \u2022 th\u00eam 2 xu khi th\u1eafng", "mdpguard");
        } else {
            Realm.msg(serverPlayer, Realm.get(compoundTag, "path") == 1 ? "Ng\u01b0\u1eddi gi\u1eef v\u01b0\u1eddn \u2022 M\u1ed7i v\u1ee5 th\u00eam 1 n\u00f4ng s\u1ea3n" : "L\u00ednh g\u00e1c \u2022 Th\u1eafng th\u1ee7 th\u00e0nh th\u00eam 2 xu");
        }
        Realm.msg(serverPlayer, "G\u00f3p " + Realm.get(compoundTag, "helpPort") + " \u2022 Th\u00e2n t\u00ecnh " + n + " \u2022 Th\u1ee7 th\u00e0nh " + Realm.get(compoundTag, "portWins") + " tr\u1eadn th\u1eafng");
        Isekai.btn(serverPlayer, "T\u00e2n C\u1ea3ng", "mdport");
    }

    static boolean menu(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        int n;
        if (string.equals("mdport")) {
            Realm.msg(serverPlayer, "T\u00e2n C\u1ea3ng \u2022 Qua c\u1ea7u ph\u00eda nam (\u22125, 55) ho\u1eb7c \u0111i ph\u00e0.");
            Realm.msg(serverPlayer, Quay110.wallet(compoundTag));
            Isekai.btn(serverPlayer, "B\u1ebfn ph\u00e0", "mdpboat", "X\u00e2y l\u00e0ng", "mdpbuild", "Ngh\u1ec1 v\u00e0 c\u01b0 d\u00e2n", "mdpwork", "Nh\u1eadt k\u00fd 6 ch\u01b0\u01a1ng", "mdptale", "Th\u1eed th\u00e1ch", "mdpquest", "Ch\u1ee3 xu", "mdpshop", "Nh\u1eadt tr\u00ecnh", "md");
            return true;
        }
        if (string.equals("mdpboat")) {
            Realm.msg(serverPlayer, "Ch\u1ecdn b\u1ebfn \u0111\u00e3 t\u1ea3i. N\u1ebfu \u1edf xa, \u0111i qua C\u1ea7u Nam tr\u01b0\u1edbc.");
            for (int i = 0; i < 6; ++i) {
                Isekai.btn(serverPlayer, dest[i] + " \u2022 " + Coast.gates[i][0] + ", " + Coast.gates[i][1], "mdpgo" + i);
            }
            Isekai.btn(serverPlayer, "T\u00e2n C\u1ea3ng", "mdport");
            return true;
        }
        for (n = 0; n < 6; ++n) {
            if (!string.equals("mdpgo" + n)) continue;
            Port.hop(serverPlayer, n);
            return true;
        }
        if (string.equals("mdpbuild")) {
            Quay110.board(serverPlayer, compoundTag);
            return true;
        }
        for (n = 0; n < 4; ++n) {
            if (string.equals("mdplot" + n)) {
                Quay110.page(serverPlayer, compoundTag, n);
                return true;
            }
            for (int i = 0; i < 2; ++i) {
                if (!string.equals("mdpg" + n + i)) continue;
                Quay110.give(serverPlayer, compoundTag, n, i);
                Quay110.page(serverPlayer, compoundTag, n);
                return true;
            }
        }
        if (string.equals("mdpwork")) {
            Realm.msg(serverPlayer, "Nh\u1ea5p tr\u1ee5 g\u1ed7 (\u00b114, 86) ho\u1eb7c qu\u1eb7ng (\u00b13, 73). H\u1ed3i sau 10 gi\u00e2y.");
            Realm.msg(serverPlayer, "N\u00f4ng tr\u1ea1i \u2022 Gieo \u1edf ki\u1ec7n r\u01a1m (36 ho\u1eb7c 43, 80 ho\u1eb7c 92). H\u00e1i b\u00ed sau 50 gi\u00e2y.");
            Realm.msg(serverPlayer, "\u0110\u1ea1t 12 l\u1ea7n trong m\u1ed9t ngh\u1ec1 \u0111\u1ec3 t\u0103ng s\u1ea3n l\u01b0\u1ee3ng.");
            for (n = 0; n < 3; ++n) {
                Realm.msg(serverPlayer, npc[n] + " (" + pos[n][0] + ", " + pos[n][1] + ") \u2022 " + Quay110.costs[n] + " \u2022 Tay ngh\u1ec1 " + Realm.get(compoundTag, "skill" + n) + " \u2022 Th\u00e2n " + Realm.get(compoundTag, "friend" + n));
            }
            Isekai.btn(serverPlayer, "T\u00e2n C\u1ea3ng", "mdport");
            return true;
        }
        if (string.equals("mdpquest")) {
            Realm.msg(serverPlayer, "M\u00ea cung \u2022 T\u00ecm \u1ea5n s\u00e0n \u1edf (\u221248, 78), (\u221232, 78), (\u221248, 94). Ph\u00e0 gi\u00fap tho\u00e1t.");
            Realm.msg(serverPlayer, "Th\u1ee7 th\u00e0nh \u2022 Nh\u1ea5p tr\u1ee5 \u0111\u1ecf (0, 115). C\u00f9ng v\u00e0o trong 9 gi\u00e2y. \u0110\u00e1nh \u0111\u00fang tr\u1ee5 ho\u1eb7c \u0111\u1ee9ng c\u1ea1nh khi th\u1ee7.");
            Realm.msg(serverPlayer, "\u0110\u1ee7 n\u1eeda \u0111\u1ed9i th\u00e0nh c\u00f4ng \u0111\u1ec3 qua l\u01b0\u1ee3t. C\u1ea3 \u0111\u1ed9i th\u1ee7 \u0111\u00fang s\u1ebd h\u1ed3i tim khi c\u00f3 t\u1eeb 2 ng\u01b0\u1eddi.");
            Realm.msg(serverPlayer, "Ph\u00e1 5 gi\u00e1p tr\u01b0\u1edbc khi h\u1ebft tim. G\u00f3p \u00edt nh\u1ea5t 3 l\u01b0\u1ee3t \u0111\u1ec3 nh\u1eadn th\u01b0\u1edfng.");
            Isekai.btn(serverPlayer, "B\u1ebfn ph\u00e0", "mdpboat", "T\u00e2n C\u1ea3ng", "mdport");
            return true;
        }
        if (string.equals("mdptale")) {
            Port.story(serverPlayer, compoundTag);
            return true;
        }
        if (string.equals("mdpseed") || string.equals("mdpguard")) {
            if (Realm.get(compoundTag, "chapterPort") == 6 && Realm.get(compoundTag, "path") == 0) {
                Realm.put(compoundTag, "path", string.equals("mdpseed") ? 1 : 2);
            }
            Port.story(serverPlayer, compoundTag);
            return true;
        }
        if (string.equals("mdpshop") || string.equals("mdptrade") || string.equals("mdplight")) {
            CompoundTag compoundTag2;
            if (string.equals("mdptrade") && Realm.get(compoundTag, "coin") >= 5) {
                Saga.inc(compoundTag, "coin", -5);
                Saga.inc(compoundTag, "petal", 1);
                Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ed5i 5 xu l\u1ea5y 1 c\u00e1nh \u0111\u00e0o.");
            }
            if (string.equals("mdplight") && Quay110.total(Quay110.world(serverPlayer)) == 8 && MoonFair.close(serverPlayer, 0, 86, 12.0) && (compoundTag2 = Quay110.world(serverPlayer)).m_128454_("lights") <= MoonFair.time(serverPlayer)) {
                compoundTag2.m_128356_("lights", MoonFair.time(serverPlayer) + 1200L);
                Realm.of(serverPlayer).m_77762_();
                Realm.msg(serverPlayer, "M\u1edf h\u1ed9i 60 gi\u00e2y t\u1ea1i qu\u1ea3ng tr\u01b0\u1eddng!");
            }
            Realm.msg(serverPlayer, Quay110.wallet(compoundTag));
            Realm.msg(serverPlayer, "X\u00e2y \u0111\u1ee7 8 m\u1ed1c \u0111\u1ec3 m\u1edf h\u1ed9i t\u1ea1i qu\u1ea3ng tr\u01b0\u1eddng.");
            Isekai.btn(serverPlayer, "5 xu \u2192 1 c\u00e1nh \u0111\u00e0o", "mdptrade", "Th\u1eafp \u0111\u00e8n l\u00e0ng", "mdplight", "T\u00e2n C\u1ea3ng", "mdport");
            return true;
        }
        return false;
    }
}

