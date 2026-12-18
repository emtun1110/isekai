/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 */
package vn.isekai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vn.isekai.Economy;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Retreat;

final class Island {
    Island() {
    }

    static BlockState block(String string) {
        return ((Block)BuiltInRegistries.f_256975_.m_7745_(ResourceLocation.m_135820_((String)string))).m_49966_();
    }

    static boolean built(ServerLevel serverLevel) {
        return serverLevel.m_8055_(new BlockPos(0, 285, 32)).equals(Island.block("pearlescent_froglight"));
    }

    static void plaza(ServerLevel serverLevel) {
        if (Island.built(serverLevel)) {
            return;
        }
        for (int i = -10; i <= 10; ++i) {
            for (int j = 24; j <= 49; ++j) {
                if (j < 30 && Math.abs(i) > 2) continue;
                if (!serverLevel.m_6857_().m_61937_(new BlockPos(i, 285, j))) {
                    return;
                }
                for (int k = 285; k <= 291; ++k) {
                    if (serverLevel.m_8055_(new BlockPos(i, k, j)).m_60795_()) continue;
                    return;
                }
            }
        }
        BlockState blockState = Island.block("cherry_planks");
        BlockState blockState2 = Island.block("smooth_quartz");
        BlockState blockState3 = Island.block("pearlescent_froglight");
        BlockState blockState4 = Island.block("stripped_cherry_log");
        BlockState blockState5 = Island.block("dark_prismarine");
        BlockState blockState6 = Island.block("cherry_fence");
        for (int i = -10; i <= 10; ++i) {
            for (int j = 20; j <= 49; ++j) {
                boolean bl;
                int n = Math.abs(i);
                if (j < 30 && n > 2) continue;
                BlockPos blockPos = new BlockPos(i, 285, j);
                if (j <= 23 && !serverLevel.m_8055_(blockPos).m_60795_()) continue;
                if (i != 0 || j != 32) {
                    serverLevel.m_7731_(blockPos, j % 4 == 0 && n <= 1 ? blockState3 : (n <= 1 || j == 39 ? blockState2 : blockState), 3);
                }
                if (j <= 23) continue;
                boolean bl2 = bl = j == 49 || n == 10 || j == 30 && n > 2 || j < 30 && n == 2;
                if (bl) {
                    serverLevel.m_7731_(new BlockPos(i, 286, j), blockState6, 3);
                    if ((n + j) % 4 == 0) {
                        serverLevel.m_7731_(new BlockPos(i, 287, j), blockState3, 3);
                    }
                }
                if (n < 3 || n > 9 || j < 33 || j > 45) continue;
                serverLevel.m_7731_(new BlockPos(i, 290, j), n == 3 || n == 9 || j == 33 || j == 45 ? blockState5 : blockState, 3);
                if (!(n != 4 && n != 8 || j != 34 && j != 44)) {
                    for (int k = 286; k < 290; ++k) {
                        serverLevel.m_7731_(new BlockPos(i, k, j), blockState4, 3);
                    }
                }
                if (n == 6 && j % 4 == 3) {
                    serverLevel.m_7731_(new BlockPos(i, 289, j), blockState3, 3);
                }
                if (n != 5 || j < 36 || j > 42 || j == 39) continue;
                serverLevel.m_7731_(new BlockPos(i, 286, j), j == 37 || j == 41 ? Island.block(i > 0 ? "crafting_table" : "cartography_table") : blockState4, 3);
            }
        }
        serverLevel.m_7731_(new BlockPos(0, 285, 32), blockState3, 3);
    }

    static boolean prepare(ServerLevel serverLevel) {
        boolean bl = Retreat.buildOnce(serverLevel);
        Island.plaza(serverLevel);
        return bl || Island.built(serverLevel);
    }

    static BlockPos landing(ServerLevel serverLevel, int n, int n2, int n3, boolean bl) {
        BlockPos blockPos = Retreat.find(serverLevel, n, n2, n3, bl);
        if (blockPos != null || !Isekai.dim(serverLevel).equals("isekai:maydao")) {
            return blockPos;
        }
        if (bl) {
            for (int[] nArray : new int[][]{{-40, 6}, {0, -40}, {48, 40}, {-48, -40}, {0, 64}, {80, 0}, {0, -80}}) {
                blockPos = Retreat.find(serverLevel, nArray[0], 0, nArray[1], true);
                if (blockPos == null) continue;
                return blockPos;
            }
            return null;
        }
        return Island.built(serverLevel) ? Retreat.find(serverLevel, 0, 286, 32, false) : null;
    }

    static boolean commons(LevelAccessor levelAccessor, BlockPos blockPos) {
        ServerLevel serverLevel;
        if (!(levelAccessor instanceof ServerLevel) || !Isekai.dim(serverLevel = (ServerLevel)levelAccessor).equals("isekai:maydao") || blockPos.m_123342_() < 272) {
            return false;
        }
        int n = Math.abs(blockPos.m_123341_());
        int n2 = blockPos.m_123343_();
        return n <= 23 && Math.abs(n2) <= 23 || n <= 10 && n2 >= 24 && n2 <= 49 && Island.built(serverLevel);
    }

    static void hub(ServerPlayer serverPlayer) {
        Isekai.say(serverPlayer, "\u00a7d\u273f M\u00e2y \u0110\u00e0o \u2022 \u0110\u1ea3o, r\u1eebng v\u00e0 ch\u1ee3 \u0111\u00e8n hoa");
        MoonFair.link(serverPlayer);
        Isekai.say(serverPlayer, "Su\u1ed1i \u1ea5m \u1edf X 6, Z 14 \u2022 Ch\u1ee3 ph\u00eda nam X 0, Z 39 \u2022 X\u00e2y nh\u00e0 d\u01b0\u1edbi r\u1eebng.");
        Isekai.btn(serverPlayer, "Ch\u1ee3 ng\u01b0\u1eddi ch\u01a1i", "fair", "V\u01b0\u1eddn M\u00e2y", "grove", "L\u00ean \u0111\u1ea3o", "dao", "Ch\u1ee3 \u0111\u00e8n hoa", "chomay", "\u0110\u1ebfn r\u1eebng", "rung", "Qu\u1ea7y ch\u1ee3", "tab3", "Tr\u00e0 hoa m\u1ed7i ng\u00e0y", "tramay", "\u0110\u01a1n h\u00e0ng", "song", "H\u1ed9p th\u01b0", "thuque", "V\u1ec1 nh\u00e0", "trove");
    }

    static void travel(ServerPlayer serverPlayer) {
        if (!Retreat.here(serverPlayer)) {
            Retreat.go(serverPlayer, "dao");
            if (!Retreat.here(serverPlayer)) {
                return;
            }
        } else if (!Retreat.player(serverPlayer) || !serverPlayer.m_6084_() || serverPlayer.m_20159_() || serverPlayer.m_20160_() || serverPlayer.m_5803_() || Isekai.val((Player)serverPlayer, "inside") != 0 || Isekai.val((Player)serverPlayer, "transit") > 0 || Isekai.val((Player)serverPlayer, "battle") > 0 || serverPlayer.f_20916_ > 0) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y xu\u1ed1ng th\u00fa c\u01b0\u1ee1i, ngh\u1ec9 sau giao tranh v\u00e0 ch\u1edd h\u1ebft h\u1ed3i d\u1ecbch chuy\u1ec3n.");
            return;
        }
        ServerLevel serverLevel = serverPlayer.m_284548_();
        Island.plaza(serverLevel);
        BlockPos blockPos = Retreat.find(serverLevel, 0, 286, 32, false);
        if (!Island.built(serverLevel) || blockPos == null) {
            Isekai.say(serverPlayer, "\u00a7eKhu ch\u1ee3 c\u00f3 v\u1eadt c\u1ea3n. Gi\u1eef nguy\u00ean c\u00f4ng tr\u00ecnh v\u00e0 v\u1ecb tr\u00ed hi\u1ec7n t\u1ea1i.");
            return;
        }
        serverPlayer.m_8999_(serverLevel, (double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_(), (double)blockPos.m_123343_() + 0.5, 0.0f, 0.0f);
        serverPlayer.f_19789_ = 0.0f;
        Isekai.set((Player)serverPlayer, "transit", 3);
        Isekai.say(serverPlayer, "\u00a7dCh\u1ee3 \u0111\u00e8n hoa \u2022 Hai qu\u1ea7y n\u1eb1m d\u1ecdc \u0111\u01b0\u1eddng l\u00e1t tr\u1eafng.");
        Isekai.btn(serverPlayer, "Ch\u1ee3 ng\u01b0\u1eddi ch\u01a1i", "fair", "\u0110\u1eb7c s\u1ea3n", "tab3", "Nh\u1eadn tr\u00e0 hoa", "tramay", "B\u00e1n n\u00f4ng s\u1ea3n", "farm", "V\u1ec1 nh\u00e0", "trove");
    }

    static void tea(ServerPlayer serverPlayer) {
        if (!(Economy.market(serverPlayer) && Retreat.player(serverPlayer) && serverPlayer.m_6084_())) {
            Isekai.say(serverPlayer, "\u00a7eGh\u00e9 ch\u1ee3 tr\u00ean \u0111\u1ea3o \u0111\u1ec3 nh\u1eadn tr\u00e0.");
            return;
        }
        if (Isekai.val((Player)serverPlayer, "teaDay") >= Economy.day()) {
            Isekai.say(serverPlayer, "\u00a7eB\u1ea1n \u0111\u00e3 nh\u1eadn tr\u00e0 h\u00f4m nay.");
            return;
        }
        Isekai.set((Player)serverPlayer, "teaDay", Economy.day());
        Isekai.fx(serverPlayer, "regeneration", 12, 0);
        Isekai.fx(serverPlayer, "saturation", 1, 0);
        Isekai.book((Player)serverPlayer).add("coin", 18);
        Isekai.say(serverPlayer, "\u00a7dTr\u00e0 hoa \u2022 H\u1ed3i s\u1ee9c v\u00e0 +18 xu.");
    }
}

