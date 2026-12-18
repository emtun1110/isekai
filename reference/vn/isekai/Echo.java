/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingTickEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Chime;
import vn.isekai.Exchange;
import vn.isekai.Isekai;
import vn.isekai.Titan;

@Mod.EventBusSubscriber(modid="isekai")
public class Echo {
    static int cycle;
    static final Map<Mob, Copy> shadows;

    @SubscribeEvent
    public static void market(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase == TickEvent.Phase.END && ++cycle >= 20) {
            cycle = 0;
            Exchange.expire(System.nanoTime());
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
        Player player = playerLoggedOutEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            Exchange.clear(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent serverStoppedEvent) {
        Exchange.listing.clear();
        Exchange.stalls.clear();
        Exchange.orders.clear();
        Exchange.bids.clear();
        shadows.clear();
        Titan.alive.clear();
    }

    static void spawn(ServerLevel serverLevel, Isekai.Room room, ServerPlayer serverPlayer) {
        Entity object = room.chief.m_6095_().m_20615_((Level)serverLevel);
        if (!(object instanceof Mob)) {
            return;
        }
        Mob mob = (Mob)object;
        for (int n : new int[]{-5, 5, 0}) {
            for (int n2 : new int[]{-5, 5, 0}) {
                mob.m_6034_((double)room.x + 0.5 + (double)n, 80.0, 0.5 + (double)n2);
                if (!serverLevel.m_45786_((Entity)mob) || mob.m_20280_((Entity)serverPlayer) < 10.0 || mob.m_20280_((Entity)room.chief) < 10.0) continue;
                mob.m_6593_((Component)Component.m_237113_((String)"\u00a7d\u1ea2nh tr\u0103ng \u2022 12s"));
                mob.m_21153_(Math.min(32.0f, mob.m_21233_()));
                mob.m_19880_().add("vt_echo");
                mob.m_6710_((LivingEntity)serverPlayer);
                if (serverLevel.m_7967_((Entity)mob)) {
                    shadows.put(mob, new Copy(room.chief, serverLevel.m_46467_() + 240L));
                }
                return;
            }
        }
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent livingTickEvent) {
        ServerLevel serverLevel;
        Mob mob;
        Object object;
        block5: {
            block4: {
                object = livingTickEvent.getEntity();
                if (!(object instanceof Mob) || !((object = (mob = (Mob)object).m_9236_()) instanceof ServerLevel)) break block4;
                serverLevel = (ServerLevel)object;
                if (mob.m_19880_().contains("vt_echo")) break block5;
            }
            return;
        }
        object = shadows.get(mob);
        if (object == null || serverLevel.m_46467_() >= object.end || !object.origin.m_6084_()) {
            shadows.remove(mob);
            mob.m_146870_();
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void down(LivingDeathEvent livingDeathEvent) {
        Mob mob;
        LivingEntity livingEntity = livingDeathEvent.getEntity();
        if (livingEntity instanceof Mob && (mob = (Mob)livingEntity).m_19880_().contains("vt_echo")) {
            livingDeathEvent.setCanceled(true);
            shadows.remove(mob);
            mob.m_146870_();
        }
    }

    static void phase(ServerLevel serverLevel, Isekai.Room room, int n, List<ServerPlayer> list) {
        if (n >= 3 && !list.isEmpty()) {
            Echo.spawn(serverLevel, room, list.get(0));
        }
        for (ServerPlayer serverPlayer : list) {
            Chime.sound(serverPlayer, "block.bell.resonate", 0.6f + (float)n * 0.14f);
            Chime.sound(serverPlayer, "block.note_block.harp", 0.7f + (float)n * 0.13f);
            Chime.sound(serverPlayer, "block.note_block.bass", 0.5f + (float)n * 0.1f);
        }
    }

    static {
        shadows = new WeakHashMap<Mob, Copy>();
    }

    record Copy(LivingEntity origin, long end) {
    }
}

