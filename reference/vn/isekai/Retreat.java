/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.CropBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.event.level.BlockEvent$FarmlandTrampleEvent
 *  net.minecraftforge.event.level.ExplosionEvent$Detonate
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.registries.ForgeRegistries
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import vn.isekai.Fast;
import vn.isekai.Isekai;
import vn.isekai.Journey;
import vn.isekai.Life;
import vn.isekai.SpiritEvents;

public final class Retreat {
    static final String LAND = "isekai:maydao";
    static final int[] VERTICAL = new int[]{0, 1, -1, 2, -2};

    static boolean here(ServerPlayer serverPlayer) {
        return LAND.equals(Isekai.dim(serverPlayer.m_284548_()));
    }

    static boolean player(ServerPlayer serverPlayer) {
        return serverPlayer.f_8941_.m_9290_() == GameType.SURVIVAL && !(serverPlayer instanceof FakePlayer);
    }

    static boolean buildOnce(ServerLevel serverLevel) {
        int n;
        int n2;
        Fast.begin(6);
        Island island = (Island)serverLevel.m_8895_().m_164861_(Island::read, Island::new, "isekai_maydao");
        if (island.built) {
            Fast.end(6);
            return true;
        }
        if (!serverLevel.m_6857_().m_61937_(new BlockPos(-23, 285, -23)) || !serverLevel.m_6857_().m_61937_(new BlockPos(23, 285, 23))) {
            Fast.end(6);
            return false;
        }
        for (n2 = -2; n2 <= 1; ++n2) {
            for (n = -2; n <= 1; ++n) {
                serverLevel.m_6325_(n2, n);
            }
        }
        for (n2 = -23; n2 <= 23; ++n2) {
            for (n = -23; n <= 23; ++n) {
                if (serverLevel.m_6924_(Heightmap.Types.WORLD_SURFACE, n2, n) <= 272) continue;
                Fast.end(6);
                return false;
            }
        }
        MinecraftServer minecraftServer = serverLevel.m_7654_();
        if (minecraftServer.m_129892_().m_230957_(minecraftServer.m_129893_().m_81327_(serverLevel).m_81348_(new Vec3(0.5, 286.0, 0.5)).m_81324_(), "place template isekai:dao -23 272 -23") < 1) {
            Fast.end(6);
            return false;
        }
        island.built = true;
        island.m_77762_();
        Fast.end(6);
        return true;
    }

    static boolean safe(ServerLevel serverLevel, int n, int n2, int n3) {
        BlockPos blockPos = new BlockPos(n, n2, n3);
        BlockPos blockPos2 = blockPos.m_7495_();
        if (!(serverLevel.m_6857_().m_61937_(blockPos) && serverLevel.m_8055_(blockPos).m_60795_() && serverLevel.m_8055_(blockPos.m_7494_()).m_60795_())) {
            return false;
        }
        BlockState blockState = serverLevel.m_8055_(blockPos2);
        return blockState.m_60804_((BlockGetter)serverLevel, blockPos2) && !blockState.m_60713_(Blocks.f_50450_);
    }

    static BlockPos find(ServerLevel serverLevel, int n, int n2, int n3, boolean bl) {
        if (bl) {
            serverLevel.m_6325_(n >> 4, n3 >> 4);
        }
        for (int i = 0; i <= 6; ++i) {
            for (int j = -i; j <= i; ++j) {
                for (int k = -i; k <= i; ++k) {
                    if (Math.max(Math.abs(j), Math.abs(k)) != i) continue;
                    int n4 = bl ? serverLevel.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, n + j, n3 + k) : n2;
                    for (int n5 : VERTICAL) {
                        if (!Retreat.safe(serverLevel, n + j, n4 + n5, n3 + k)) continue;
                        return new BlockPos(n + j, n4 + n5, n3 + k);
                    }
                }
            }
        }
        return null;
    }

    static BlockPos returnPoint(ServerLevel serverLevel, int n, int n2, int n3) {
        BlockPos blockPos = Retreat.find(serverLevel, n, n2, n3, false);
        if (blockPos != null) {
            return blockPos;
        }
        BlockPos blockPos2 = serverLevel.m_220360_();
        return Retreat.find(serverLevel, blockPos2.m_123341_(), 0, blockPos2.m_123343_(), true);
    }

    static void house(ServerPlayer serverPlayer, String string) {
        boolean bl;
        ServerLevel serverLevel = serverPlayer.m_284548_();
        boolean bl2 = Isekai.val((Player)serverPlayer, "hasHouse") == 1;
        boolean bl3 = bl = Isekai.val((Player)serverPlayer, "forestHouse") == 1;
        if (string.equals("nhacua")) {
            Isekai.say(serverPlayer, (String)(bl2 ? "\u00a7dNh\u00e0 \u2022 " + (bl ? "M\u00e2y \u0110\u00e0o" : "Th\u1ebf gi\u1edbi ch\u00ednh") + " \u00a7f" + Isekai.val((Player)serverPlayer, "hx") + " " + Isekai.val((Player)serverPlayer, "hy") + " " + Isekai.val((Player)serverPlayer, "hz") : "\u00a7dCh\u01b0a \u0111\u1eb7t nh\u00e0. Ch\u1ecdn m\u1ed9t n\u01a1i ri\u00eang trong r\u1eebng ho\u1eb7c th\u1ebf gi\u1edbi ch\u00ednh."));
            if (bl2) {
                Isekai.btn(serverPlayer, "V\u1ec1 nh\u00e0", "nha");
            }
            Isekai.btn(serverPlayer, bl2 ? "\u0110\u1ed5i \u0111i\u1ec3m nh\u00e0" : "\u0110\u1eb7t nh\u00e0 \u1edf \u0111\u00e2y", "datnha", "Nh\u1eadt k\u00fd m\u00f9a", "hanhtrinh");
            return;
        }
        if (!Retreat.here(serverPlayer) && serverLevel != serverPlayer.m_20194_().m_129783_() || !serverPlayer.m_20096_() || serverPlayer.m_20159_() || serverPlayer.m_20160_() || serverPlayer.m_5803_() || Isekai.val((Player)serverPlayer, "transit") > 0 || Isekai.val((Player)serverPlayer, "battle") > 0 || serverPlayer.m_6060_() || serverPlayer.m_20077_() || !Retreat.safe(serverLevel, serverPlayer.m_146903_(), serverPlayer.m_146904_(), serverPlayer.m_146907_())) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ee9ng tr\u00ean kh\u1ed1i \u0111\u1eb7c t\u1ea1i M\u00e2y \u0110\u00e0o ho\u1eb7c th\u1ebf gi\u1edbi ch\u00ednh. Xu\u1ed1ng th\u00fa c\u01b0\u1ee1i v\u00e0 ngh\u1ec9 giao tranh 10 gi\u00e2y.");
            return;
        }
        if (!string.equals("nha")) {
            if (Retreat.commons((LevelAccessor)serverLevel, serverPlayer.m_20183_())) {
                Isekai.say(serverPlayer, "\u00a7eCh\u1ecdn Xu\u1ed1ng r\u1eebng \u0111\u1ec3 \u0111\u1eb7t nh\u00e0 ngo\u00e0i khu chung.");
                return;
            }
            if (bl2 && !string.equals("xnnha")) {
                Isekai.btn(serverPlayer, "X\u00e1c nh\u1eadn \u0111\u1ed5i nh\u00e0 sang ch\u1ed7 \u0111ang \u0111\u1ee9ng", "xnnha", "Gi\u1eef nh\u00e0 c\u0169", "nhacua");
                return;
            }
            Isekai.set((Player)serverPlayer, "hasHouse", 1);
            Isekai.set((Player)serverPlayer, "forestHouse", Retreat.here(serverPlayer) ? 1 : 0);
            Isekai.set((Player)serverPlayer, "hx", serverPlayer.m_146903_());
            Isekai.set((Player)serverPlayer, "hy", serverPlayer.m_146904_());
            Isekai.set((Player)serverPlayer, "hz", serverPlayer.m_146907_());
            Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 l\u01b0u nh\u00e0 ri\u00eang. Alt + V \u2192 Nh\u00e0 c\u1ee7a t\u00f4i \u0111\u1ec3 quay v\u1ec1.");
            return;
        }
        if (!bl2 || bl != Retreat.here(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y \u0111\u1eb7t nh\u00e0 tr\u01b0\u1edbc v\u00e0 v\u1ec1 \u0111\u00fang th\u1ebf gi\u1edbi \u0111\u00e3 l\u01b0u.");
            return;
        }
        if (Isekai.val((Player)serverPlayer, "houseCd") > 0) {
            Isekai.say(serverPlayer, "\u00a7eC\u00f2n " + Isekai.val((Player)serverPlayer, "houseCd") + " gi\u00e2y \u0111\u1ec3 v\u1ec1 nh\u00e0.");
            return;
        }
        BlockPos blockPos = Retreat.find(serverLevel, Isekai.val((Player)serverPlayer, "hx"), Isekai.val((Player)serverPlayer, "hy"), Isekai.val((Player)serverPlayer, "hz"), false);
        if (blockPos == null) {
            Isekai.say(serverPlayer, "\u00a7eNh\u00e0 b\u1ecb ch\u1eafn. B\u1ea1n v\u1eabn \u1edf v\u1ecb tr\u00ed c\u0169.");
            return;
        }
        serverPlayer.m_8999_(serverLevel, (double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_(), (double)blockPos.m_123343_() + 0.5, serverPlayer.m_146908_(), 0.0f);
        serverPlayer.f_19789_ = 0.0f;
        Isekai.set((Player)serverPlayer, "houseCd", 120);
        Isekai.set((Player)serverPlayer, "transit", 3);
        Isekai.bar(serverPlayer, "\u00a7d\u273f M\u1eebng b\u1ea1n v\u1ec1 nh\u00e0");
    }

    static void go(ServerPlayer serverPlayer, String string) {
        MinecraftServer minecraftServer = serverPlayer.m_20194_();
        ServerLevel serverLevel = minecraftServer.m_129783_();
        boolean bl = Retreat.here(serverPlayer);
        boolean bl2 = string.equals("trove");
        boolean bl3 = string.equals("rung");
        if (!bl && (bl3 || bl2 || serverPlayer.m_284548_() != serverLevel) || Isekai.val((Player)serverPlayer, "inside") != 0 || !Retreat.player(serverPlayer)) {
            Isekai.say(serverPlayer, "\u00a7eH\u00e3y r\u1eddi th\u1eed th\u00e1ch v\u00e0 \u0111\u1ee9ng \u1edf th\u1ebf gi\u1edbi ch\u00ednh ho\u1eb7c M\u00e2y \u0110\u00e0o.");
            return;
        }
        if (serverPlayer.m_20159_() || serverPlayer.m_20160_() || serverPlayer.m_5803_() || !bl && (!serverPlayer.m_20096_() || serverPlayer.m_6060_() || serverPlayer.m_20077_() || Isekai.val((Player)serverPlayer, "battle") > 0 || serverPlayer.f_20916_ > 0)) {
            Isekai.say(serverPlayer, "\u00a7eXu\u1ed1ng th\u00fa c\u01b0\u1ee1i, \u0111\u1ee9ng tr\u00ean n\u1ec1n an to\u00e0n v\u00e0 ngh\u1ec9 10 gi\u00e2y sau giao tranh.");
            return;
        }
        if (!bl && !Retreat.safe(serverLevel, serverPlayer.m_146903_(), serverPlayer.m_146904_(), serverPlayer.m_146907_())) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u1ee9ng tr\u00ean kh\u1ed1i \u0111\u1eb7c, d\u01b0\u1edbi kho\u1ea3ng tr\u1ed1ng cao hai kh\u1ed1i \u0111\u1ec3 l\u01b0u \u0111\u01b0\u1eddng v\u1ec1.");
            return;
        }
        if (Isekai.val((Player)serverPlayer, "transit") > 0) {
            Isekai.bar(serverPlayer, "\u00a7eCh\u1edd " + Isekai.val((Player)serverPlayer, "transit") + " gi\u00e2y.");
            return;
        }
        ServerLevel serverLevel2 = null;
        BlockPos blockPos = null;
        if (bl2) {
            serverLevel2 = serverLevel;
            if (Isekai.val((Player)serverPlayer, "anchor") == 1) {
                blockPos = vn.isekai.Island.landing(serverLevel, Isekai.val((Player)serverPlayer, "ax"), Isekai.val((Player)serverPlayer, "ay"), Isekai.val((Player)serverPlayer, "az"), false);
            }
            if (blockPos == null) {
                BlockPos blockPos2 = serverLevel.m_220360_();
                blockPos = vn.isekai.Island.landing(serverLevel, blockPos2.m_123341_(), 0, blockPos2.m_123343_(), true);
                Isekai.say(serverPlayer, "\u00a7e\u0110i\u1ec3m c\u0169 kh\u00f4ng c\u00f2n an to\u00e0n. \u0110ang t\u00ecm ch\u1ed7 g\u1ea7n \u0111i\u1ec3m sinh chung.");
            }
        } else {
            for (ServerLevel serverLevel3 : minecraftServer.m_129785_()) {
                if (!LAND.equals(Isekai.dim(serverLevel3))) continue;
                serverLevel2 = serverLevel3;
            }
            if (serverLevel2 == null) {
                Isekai.say(serverPlayer, "\u00a7eKh\u00f4ng th\u1ea5y M\u00e2y \u0110\u00e0o. Ki\u1ec3m tra b\u1ea3n 4.0.0 v\u00e0 d\u1eef li\u1ec7u chi\u1ec1u m\u1edbi tr\u00ean b\u1ea3n sao th\u1ebf gi\u1edbi.");
                return;
            }
            if (!vn.isekai.Island.prepare(serverLevel2)) {
                Isekai.say(serverPlayer, "\u00a7eCh\u01b0a d\u1ef1ng \u0111\u01b0\u1ee3c \u0111\u1ea3o. H\u00e3y ki\u1ec3m tra gi\u1edbi h\u1ea1n th\u1ebf gi\u1edbi v\u00e0 v\u00f9ng tr\u1eddi \u1edf t\u00e2m b\u1ea3n \u0111\u1ed3 M\u00e2y \u0110\u00e0o.");
                return;
            }
            blockPos = bl3 ? vn.isekai.Island.landing(serverLevel2, 40, 0, 6, true) : vn.isekai.Island.landing(serverLevel2, 0, 286, 8, false);
            if (!bl) {
                Isekai.set((Player)serverPlayer, "anchor", 1);
                Isekai.set((Player)serverPlayer, "ax", serverPlayer.m_146903_());
                Isekai.set((Player)serverPlayer, "ay", serverPlayer.m_146904_());
                Isekai.set((Player)serverPlayer, "az", serverPlayer.m_146907_());
            }
        }
        if (blockPos == null) {
            Isekai.say(serverPlayer, "\u00a7eCh\u01b0a c\u00f3 ch\u1ed7 \u0111\u00e1p tr\u1ed1ng an to\u00e0n. B\u1ea1n v\u1eabn \u1edf v\u1ecb tr\u00ed hi\u1ec7n t\u1ea1i.");
            return;
        }
        serverPlayer.m_8999_(serverLevel2, (double)blockPos.m_123341_() + 0.5, (double)blockPos.m_123342_(), (double)blockPos.m_123343_() + 0.5, 180.0f, 0.0f);
        if (serverPlayer.m_284548_() != serverLevel2) {
            Isekai.say(serverPlayer, "\u00a7eD\u1ecbch chuy\u1ec3n b\u1ecb t\u1eeb ch\u1ed1i.");
            return;
        }
        serverPlayer.f_19789_ = 0.0f;
        Isekai.set((Player)serverPlayer, "transit", 3);
        if (bl2) {
            Isekai.set((Player)serverPlayer, "anchor", 0);
            Isekai.bar(serverPlayer, "\u00a7bB\u1ea1n \u0111\u00e3 v\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh.");
            return;
        }
        Isekai.title(serverPlayer, bl3 ? "R\u1eebng hoa anh \u0111\u00e0o" : "\u0110\u1ea3o M\u00e2y \u0110\u00e0o");
        Isekai.cmd(serverPlayer, "playsound minecraft:block.amethyst_block.chime player @s ~ ~ ~ 0.8 0.9");
        Isekai.say(serverPlayer, bl3 ? "\u00a7dB\u1ea1n c\u00f3 th\u1ec3 d\u1ef1ng nh\u00e0 \u1edf \u0111\u00e2y. Alt + V \u0111\u1ec3 l\u00ean \u0111\u1ea3o." : "\u00a7dSora \u2022 M\u1eebng b\u1ea1n v\u1ec1! Qu\u00e1n \u1edf th\u1eb3ng tr\u01b0\u1edbc m\u1eb7t. B\u00ean tr\u00e1i l\u00e0 h\u1ed3 c\u00e2u, b\u00ean ph\u1ea3i l\u00e0 v\u01b0\u1eddn.");
        Isekai.btn(serverPlayer, "H\u1ed9p th\u01b0", "thuque", "\u0110\u01a1n h\u00e0ng", "song", "V\u1ec1 th\u1ebf gi\u1edbi ch\u00ednh", "trove");
    }

    static boolean matches(ItemStack itemStack, Life.Order order) {
        if (itemStack.m_41619_() || itemStack.m_41782_()) {
            return false;
        }
        String string = String.valueOf(ForgeRegistries.ITEMS.getKey((Object)itemStack.m_41720_()));
        return order.id().equals(string) || order.id().equals("minecraft:cod") && string.equals("aquaculture:atlantic_cod") || order.id().equals("minecraft:salmon") && string.equals("aquaculture:pink_salmon");
    }

    static int have(ServerPlayer serverPlayer, Life.Order order) {
        int n = 0;
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35974_) {
            if (!Retreat.matches(itemStack, order)) continue;
            n += itemStack.m_41613_();
        }
        return n;
    }

    static void deliver(ServerPlayer serverPlayer, int n, int n2) {
        int n3;
        Journey journey = Isekai.book((Player)serverPlayer);
        Life.Order order = Life.order(journey, n);
        if (Life.index(journey, n) != n2 || Retreat.have(serverPlayer, order) < order.qty()) {
            Isekai.say(serverPlayer, "\u00a7e\u0110\u01a1n \u0111\u00e3 thay \u0111\u1ed5i ho\u1eb7c thi\u1ebfu nguy\u00ean li\u1ec7u th\u01b0\u1eddng. \u0110\u1ed3 c\u00f3 d\u1eef li\u1ec7u ri\u00eang \u0111\u01b0\u1ee3c gi\u1eef l\u1ea1i.");
            return;
        }
        int n4 = order.qty();
        for (ItemStack itemStack : serverPlayer.m_150109_().f_35974_) {
            if (!Retreat.matches(itemStack, order)) continue;
            n3 = Math.min(itemStack.m_41613_(), n4);
            itemStack.m_41774_(n3);
            if ((n4 -= n3) != 0) continue;
            break;
        }
        int n5 = Life.stage(journey);
        int n6 = Life.reward(journey, n);
        n3 = order.pay() * 2;
        Isekai.xp(serverPlayer, n3);
        SpiritEvents.order(serverPlayer);
        Isekai.say(serverPlayer, "\u00a7d" + Life.HOST[n] + " \u00a7f\u2022 C\u1ea3m \u01a1n b\u1ea1n! \u00a76+" + order.pay() + " xu  \u00a7b+" + n3 + " EXP" + (n6 > 0 ? "  \u2726 +25 \u00e1nh sao" : ""));
        Isekai.cmd(serverPlayer, "playsound minecraft:entity.experience_orb.pickup player @s ~ ~ ~ 0.6 1.3");
        if (Life.stage(journey) != n5) {
            Isekai.btn(serverPlayer, "Sora c\u00f3 th\u01b0 m\u1edbi \u2022 " + Life.TITLE[Life.stage(journey)], "thuque");
        }
    }

    static void show(ServerPlayer serverPlayer, int n) {
        Journey journey = Isekai.book((Player)serverPlayer);
        Isekai.say(serverPlayer, "\u00a7d\u273f M\u00c2Y \u0110\u00c0O  \u00a7f" + Life.TITLE[Life.stage(journey)] + "  \u00a77\u2022  " + Journey.fmt(Life.count(journey)) + " \u0111\u01a1n  \u00a7b\u2022  " + Life.progress(journey) + "/10 \u0111\u1ec3 nh\u1eadn 25 \u00e1nh sao");
        Isekai.say(serverPlayer, "\u00a77B\u1ea5m Giao \u0111\u1ec3 trao \u0111\u1ed3 th\u01b0\u1eddng t\u1eeb t\u00fai ch\u00ednh. Sora nh\u1eadn t\u1eeb xa, kh\u00f4ng h\u1ebft h\u1ea1n.");
        for (int i = 0; i < 3; ++i) {
            if (n >= 0 && n != i) continue;
            Life.Order order = Life.order(journey, i);
            int n2 = Retreat.have(serverPlayer, order);
            Isekai.say(serverPlayer, "\u00a7e" + Life.HOST[i] + "  \u00a7f" + order.name() + "  " + (n2 >= order.qty() ? "\u00a7a" : "\u00a77") + n2 + "/" + order.qty() + "   \u00a76+" + order.pay() + " xu  \u00a7b+" + 2 * order.pay() + " EXP");
            if (n2 < order.qty()) continue;
            Isekai.btn(serverPlayer, "Giao " + order.qty() + " \u00d7 " + order.name(), "giao" + i + Life.index(journey, i));
        }
        Isekai.btn(serverPlayer, "H\u1ed9p th\u01b0", "thuque", "B\u1ed9 d\u00e3 ngo\u1ea1i", "tui", "S\u1ed5 h\u1ed9i", "menu");
    }

    static void letters(ServerPlayer serverPlayer, boolean bl) {
        int n;
        Journey journey = Isekai.book((Player)serverPlayer);
        int n2 = Life.stage(journey);
        if (bl) {
            if (Isekai.freeSlots(serverPlayer) < 1) {
                Isekai.say(serverPlayer, "\u00a7eH\u00e3y ch\u1eeba m\u1ed9t \u00f4 tr\u1ed1ng \u0111\u1ec3 nh\u1eadn qu\u00e0 th\u01b0.");
                return;
            }
            n = Life.claim(journey);
            if (n >= 0) {
                Isekai.give(serverPlayer, Life.GIFT[n]);
                Isekai.say(serverPlayer, "\u00a7a\u0110\u00e3 nh\u1eadn qu\u00e0 th\u01b0 " + (n + 1) + ".");
            }
        }
        n = journey.read("letters").min(BigInteger.valueOf(5L)).intValue();
        Isekai.say(serverPlayer, "\u00a7d\u273f Th\u01b0 t\u1eeb M\u00e2y \u0110\u00e0o  \u00a7f\u2022  " + Life.TITLE[n2]);
        for (int i = 0; i <= n2; ++i) {
            Isekai.say(serverPlayer, "\u00a7f" + Life.LETTER[i]);
        }
        if (n <= n2) {
            Isekai.btn(serverPlayer, "Nh\u1eadn qu\u00e0 th\u01b0 " + (n + 1), "quathu");
        }
        if (n2 < 4) {
            Isekai.say(serverPlayer, "\u00a77Th\u01b0 ti\u1ebfp theo khi ho\u00e0n th\u00e0nh " + Life.MILE[n2 + 1] + " \u0111\u01a1n.");
        }
    }

    static boolean handle(ServerPlayer serverPlayer, String string) {
        if (!Set.of("dao", "trove", "rung", "song", "thuque", "quathu", "tui", "nha", "datnha", "xnnha", "nhacua").contains(string) && !string.matches("giao[0-2][0-5]")) {
            return false;
        }
        if (!Retreat.player(serverPlayer) || Isekai.val((Player)serverPlayer, "inside") != 0) {
            Isekai.say(serverPlayer, "\u00a7eCh\u1ec9 d\u00f9ng khi sinh t\u1ed3n ngo\u00e0i th\u00e1p.");
            return true;
        }
        switch (string) {
            case "nha": 
            case "datnha": 
            case "xnnha": 
            case "nhacua": {
                Retreat.house(serverPlayer, string);
                break;
            }
            case "dao": 
            case "trove": 
            case "rung": {
                Retreat.go(serverPlayer, string);
                break;
            }
            case "song": {
                Retreat.show(serverPlayer, -1);
                break;
            }
            case "thuque": 
            case "quathu": {
                Retreat.letters(serverPlayer, string.equals("quathu"));
                break;
            }
            case "tui": {
                if (Isekai.val((Player)serverPlayer, "picnic") == 0 && Isekai.freeSlots(serverPlayer) < 13) {
                    Isekai.say(serverPlayer, "\u00a7eCh\u1eeba 13 \u00f4 tr\u1ed1ng \u0111\u1ec3 nh\u1eadn b\u1ed9 d\u00e3 ngo\u1ea1i.");
                    return true;
                }
                if (Isekai.val((Player)serverPlayer, "picnic") != 0) {
                    Isekai.say(serverPlayer, "\u00a77B\u1ea1n \u0111\u00e3 nh\u1eadn b\u1ed9 d\u00e3 ngo\u1ea1i.");
                    break;
                }
                Isekai.set((Player)serverPlayer, "picnic", 1);
                for (String string2 : new String[]{"fishing_rod", "stone_hoe", "wheat_seeds 8", "pumpkin_seeds 3", "sugar_cane 4", "carrot 4", "potato 4", "farmersdelight:tomato_seeds 4", "farmersdelight:cabbage_seeds 4", "farmersdelight:onion 4", "farmersdelight:stove", "farmersdelight:cooking_pot", "bowl 4"}) {
                    Isekai.give(serverPlayer, string2);
                }
                Isekai.say(serverPlayer, "\u00a7dSora \u2022 \u0110\u1eb7t n\u1ed3i l\u00ean b\u1ebfp. Tra m\u00f3n \u0103n b\u1eb1ng JEI v\u00e0 d\u00e0nh m\u1ed9t g\u00f3c v\u01b0\u1eddn cho ch\u00ednh m\u00ecnh nh\u00e9!");
                break;
            }
            default: {
                Retreat.deliver(serverPlayer, string.charAt(4) - 48, string.charAt(5) - 48);
                Retreat.show(serverPlayer, -1);
            }
        }
        return true;
    }

    static boolean commons(LevelAccessor levelAccessor, BlockPos blockPos) {
        return vn.isekai.Island.commons(levelAccessor, blockPos);
    }

    static boolean plot(BlockPos blockPos) {
        int n = blockPos.m_123341_();
        int n2 = blockPos.m_123343_();
        return blockPos.m_123342_() == 286 && n >= 7 && n <= 15 && n != 11 && n != 12 && n2 >= -3 && n2 <= 6;
    }

    @SubscribeEvent
    public void preserve(BlockEvent.BreakEvent breakEvent) {
        ServerPlayer serverPlayer;
        Player player;
        if (Retreat.commons(breakEvent.getLevel(), breakEvent.getPos()) && (player = breakEvent.getPlayer()) instanceof ServerPlayer && Retreat.player(serverPlayer = (ServerPlayer)player) && (!Retreat.plot(breakEvent.getPos()) || !(breakEvent.getState().m_60734_() instanceof CropBlock))) {
            breakEvent.setCanceled(true);
            Isekai.bar(serverPlayer, "\u00a7dKhu chung \u2022 Ch\u1ecdn Xu\u1ed1ng r\u1eebng \u0111\u1ec3 x\u00e2y nh\u00e0 ri\u00eang.");
        }
    }

    @SubscribeEvent
    public void planting(BlockEvent.EntityPlaceEvent entityPlaceEvent) {
        ServerPlayer serverPlayer;
        Entity entity;
        if (Retreat.commons(entityPlaceEvent.getLevel(), entityPlaceEvent.getPos()) && (entity = entityPlaceEvent.getEntity()) instanceof ServerPlayer && Retreat.player(serverPlayer = (ServerPlayer)entity) && (!Retreat.plot(entityPlaceEvent.getPos()) || !(entityPlaceEvent.getPlacedBlock().m_60734_() instanceof CropBlock))) {
            entityPlaceEvent.setCanceled(true);
            Isekai.bar(serverPlayer, "\u00a7dKhu chung \u2022 Ch\u1ecdn Xu\u1ed1ng r\u1eebng \u0111\u1ec3 x\u00e2y nh\u00e0 ri\u00eang.");
        }
    }

    @SubscribeEvent
    public void soil(BlockEvent.FarmlandTrampleEvent farmlandTrampleEvent) {
        if (Retreat.commons(farmlandTrampleEvent.getLevel(), farmlandTrampleEvent.getPos())) {
            farmlandTrampleEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void boom(ExplosionEvent.Detonate detonate) {
        ServerLevel serverLevel;
        Level level = detonate.getLevel();
        if (level instanceof ServerLevel && LAND.equals(Isekai.dim(serverLevel = (ServerLevel)level))) {
            detonate.getAffectedBlocks().removeIf(blockPos -> Retreat.commons((LevelAccessor)serverLevel, blockPos));
        }
    }

    @SubscribeEvent
    public void creatures(EntityJoinLevelEvent entityJoinLevelEvent) {
        ServerLevel serverLevel;
        Level level = entityJoinLevelEvent.getLevel();
        if (level instanceof ServerLevel && LAND.equals(Isekai.dim(serverLevel = (ServerLevel)level)) && (entityJoinLevelEvent.getEntity() instanceof Enemy || entityJoinLevelEvent.getEntity().m_6095_().m_20674_() == MobCategory.MONSTER)) {
            entityJoinLevelEvent.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void calm(LivingAttackEvent livingAttackEvent) {
        ServerPlayer serverPlayer;
        LivingEntity livingEntity = livingAttackEvent.getEntity();
        if (livingEntity instanceof ServerPlayer && Retreat.here(serverPlayer = (ServerPlayer)livingEntity) && !livingAttackEvent.getSource().m_276093_(DamageTypes.f_286979_) && !livingAttackEvent.getSource().m_276093_(DamageTypes.f_268724_)) {
            livingAttackEvent.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void cooldown(LivingDamageEvent livingDamageEvent) {
        ServerPlayer serverPlayer;
        if (livingDamageEvent.getAmount() <= 0.0f) {
            return;
        }
        LivingEntity livingEntity = livingDamageEvent.getEntity();
        if (livingEntity instanceof ServerPlayer && !Retreat.here(serverPlayer = (ServerPlayer)livingEntity) && Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.set((Player)serverPlayer, "battle", 10);
        }
        if ((livingEntity = livingDamageEvent.getSource().m_7639_()) instanceof ServerPlayer && !Retreat.here(serverPlayer = (ServerPlayer)livingEntity) && Isekai.val((Player)serverPlayer, "inside") == 0) {
            Isekai.set((Player)serverPlayer, "battle", 10);
        }
    }

    @SubscribeEvent
    public void greet(PlayerInteractEvent.EntityInteract entityInteract) {
        ServerPlayer serverPlayer;
        Object object;
        if (!entityInteract.getTarget().m_19880_().contains("ik_host")) {
            return;
        }
        entityInteract.setCancellationResult(InteractionResult.SUCCESS);
        entityInteract.setCanceled(true);
        if (entityInteract.getHand() != InteractionHand.MAIN_HAND || !((object = entityInteract.getEntity()) instanceof ServerPlayer) || !Retreat.here(serverPlayer = (ServerPlayer)object)) {
            return;
        }
        object = entityInteract.getTarget().m_19880_();
        if (object.contains("ik_thu")) {
            Retreat.letters(serverPlayer, false);
        } else {
            Retreat.show(serverPlayer, object.contains("ik_vuon") ? 0 : (object.contains("ik_ca") ? 1 : 2));
        }
    }

    static void second(ServerPlayer serverPlayer, long l) {
        if (Isekai.val((Player)serverPlayer, "battle") > 0) {
            Isekai.add((Player)serverPlayer, "battle", -1);
        }
        if (Isekai.val((Player)serverPlayer, "transit") > 0) {
            Isekai.add((Player)serverPlayer, "transit", -1);
        }
        if (Isekai.val((Player)serverPlayer, "houseCd") > 0) {
            Isekai.add((Player)serverPlayer, "houseCd", -1);
        }
        if (!Retreat.here(serverPlayer) || !Retreat.player(serverPlayer)) {
            return;
        }
        int n = serverPlayer.m_146903_();
        int n2 = serverPlayer.m_146904_();
        int n3 = serverPlayer.m_146907_();
        if (l % 80L == 0L && n >= 4 && n <= 9 && n3 >= 13 && n3 <= 16 && n2 >= 285 && n2 <= 286) {
            Isekai.fx(serverPlayer, "regeneration", 6, 0);
            Isekai.bar(serverPlayer, "\u00a7d\u273f Su\u1ed1i \u1ea5m  \u00a7f\u2022  B\u1ea1n \u0111ang h\u1ed3i m\u00e1u");
            Isekai.cmd(serverPlayer, "particle minecraft:cloud ~ ~0.45 ~ 0.55 0.12 0.55 0.005 6 normal @s");
        }
        if (l % 60L == 0L && n2 > 276 && Math.abs(n) < 24 && Math.abs(n3) < 24) {
            Isekai.cmd(serverPlayer, "particle minecraft:cherry_leaves ~ ~3 ~ 4 1.2 4 0.02 15 normal @s");
            long l2 = serverPlayer.m_284548_().m_46468_() % 24000L;
            if (l2 >= 12500L && l2 < 23000L) {
                Isekai.cmd(serverPlayer, "particle minecraft:glow ~ ~1 ~ 4 1 4 0.01 8 normal @s");
            }
        }
    }

    public static class Island
    extends SavedData {
        boolean built;

        static Island read(CompoundTag compoundTag) {
            Island island = new Island();
            island.built = compoundTag.m_128451_("ready") == 1;
            return island;
        }

        public CompoundTag m_7176_(CompoundTag compoundTag) {
            compoundTag.m_128405_("ready", this.built ? 1 : 0);
            return compoundTag;
        }
    }
}

