/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.GameRules$BooleanValue
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerRespawnEvent
 *  net.minecraftforge.event.level.LevelEvent$Load
 *  net.minecraftforge.event.server.ServerStartedEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package vn.isekai;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai;
import vn.isekai.NoticeWire;

@Mod(value="vongtinh_keep")
@Mod.EventBusSubscriber(modid="vongtinh_keep", bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VongTinhKeep {
    static boolean enable(GameRules gameRules, MinecraftServer minecraftServer) {
        if (!gameRules.m_46207_(GameRules.f_46133_)) {
            ((GameRules.BooleanValue)gameRules.m_46170_(GameRules.f_46133_)).m_46246_(true, minecraftServer);
        }
        return gameRules.m_46207_(GameRules.f_46133_);
    }

    @SubscribeEvent
    public static void load(LevelEvent.Load load) {
        LevelAccessor levelAccessor = load.getLevel();
        if (levelAccessor instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)levelAccessor;
            VongTinhKeep.enable(serverLevel.m_46469_(), serverLevel.m_7654_());
        }
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent serverStartedEvent) {
        MinecraftServer minecraftServer = serverStartedEvent.getServer();
        boolean bl = VongTinhKeep.enable(minecraftServer.m_129900_(), minecraftServer);
        int n = 0;
        for (ServerLevel serverLevel : minecraftServer.m_129785_()) {
            bl &= VongTinhKeep.enable(serverLevel.m_46469_(), minecraftServer);
            ++n;
        }
        System.out.println("[VongTinh Keep] keepInventory=" + bl + " (" + n + " dimensions)");
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void death(LivingDeathEvent livingDeathEvent) {
        LivingEntity livingEntity = livingDeathEvent.getEntity();
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
            VongTinhKeep.enable(serverPlayer.m_284548_().m_46469_(), serverPlayer.m_20194_());
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void fallen(LivingDeathEvent livingDeathEvent) {
        ServerPlayer serverPlayer;
        LivingEntity livingEntity = livingDeathEvent.getEntity();
        if (livingEntity instanceof ServerPlayer && Isekai.val((Player)(serverPlayer = (ServerPlayer)livingEntity), "inside") == 1) {
            NoticeWire.down(serverPlayer);
        }
    }

    private static void notify(ServerPlayer serverPlayer) {
        if (VongTinhKeep.enable(serverPlayer.m_284548_().m_46469_(), serverPlayer.m_20194_())) {
            NoticeWire.kept(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent playerLoggedInEvent) {
        Player player = playerLoggedInEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            VongTinhKeep.notify(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent playerRespawnEvent) {
        Player player = playerRespawnEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            VongTinhKeep.notify(serverPlayer);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void tick(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase == TickEvent.Phase.END) {
            NoticeWire.flush();
        }
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            NoticeWire.leave(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent serverStoppedEvent) {
        NoticeWire.clear();
    }
}

