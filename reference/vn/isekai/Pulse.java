/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.event.entity.living.LivingDamageEvent
 *  net.minecraftforge.event.entity.player.CriticalHitEvent
 *  net.minecraftforge.eventbus.api.Event$Result
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.network.NetworkDirection
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.PacketDistributor
 */
package vn.isekai;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import vn.isekai.HudLink;
import vn.isekai.Isekai;
import vn.isekai.Meter;
import vn.isekai.Titan;

@Mod.EventBusSubscriber(modid="isekai")
public final class Pulse {
    static Note warning;
    static Note damage;
    static long flashUntil;
    static int breaks;
    static final Meter meter;
    static long until;
    static long when;
    static int combo;
    static final Map<ServerPlayer, Long> crit;

    static void init() {
        HudLink.CHANNEL.registerMessage(61, Note.class, Note::encode, Note::read, (note, supplier) -> {
            NetworkEvent.Context context = (NetworkEvent.Context)supplier.get();
            context.enqueueWork(() -> Pulse.receive(note));
            context.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void receive(Note note) {
        long l = System.nanoTime();
        if (note.kind == -4) {
            warning = null;
            until = 0L;
            flashUntil = 0L;
            breaks = 0;
            return;
        }
        if (note.kind == -3) {
            meter.add(l, note.value);
            combo = l - when < 3000000000L ? Math.min(999, combo + 1) : 1;
            when = l;
            damage = note;
            if (note.aux == 1) {
                flashUntil = 0L;
                breaks = note.x;
                if (warning != null && Pulse.warning.kind == -1) {
                    warning = null;
                }
            }
        } else {
            warning = note;
            until = l + (long)note.value * 1000000000L;
            breaks = note.id & 3;
            if (note.kind == -1) {
                flashUntil = until;
            }
            if (note.kind == -2) {
                breaks = 3;
            }
        }
    }

    static void send(ServerPlayer serverPlayer, Note note) {
        if (serverPlayer.f_8906_ != null && !(serverPlayer instanceof FakePlayer)) {
            HudLink.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), (Object)note);
        }
    }

    static void cast(ServerPlayer serverPlayer, Isekai.Room room, Titan.Life life, int n, int n2) {
        Pulse.send(serverPlayer, new Note(n, n2, room.x, life.centerZ, life.centerX, room.chief.m_19879_() << 2 | life.cracks));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void critical(CriticalHitEvent criticalHitEvent) {
        Player player = criticalHitEvent.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            if (criticalHitEvent.getResult() != Event.Result.DENY && (criticalHitEvent.isVanillaCritical() || criticalHitEvent.getResult() == Event.Result.ALLOW)) {
                crit.put(serverPlayer, serverPlayer.m_9236_().m_46467_());
            }
        }
    }

    static void hit(ServerPlayer serverPlayer, int n, boolean bl, int n2) {
        Long l = crit.remove(serverPlayer);
        Pulse.send(serverPlayer, new Note(-3, n, n2, 0, bl ? 1 : (l != null && l.longValue() == serverPlayer.m_9236_().m_46467_() ? 2 : 0), 0));
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingDamageEvent livingDamageEvent) {
        Entity entity;
        if (livingDamageEvent.getAmount() > 0.0f && (entity = livingDamageEvent.getSource().m_7639_()) instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            if (!Titan.alive.containsKey(livingDamageEvent.getEntity())) {
                Pulse.hit(serverPlayer, Math.max(1, Math.round(livingDamageEvent.getAmount())), false, 0);
            }
        }
    }

    static {
        meter = new Meter();
        crit = new WeakHashMap<ServerPlayer, Long>();
    }

    record Note(int kind, int value, int x, int z, int aux, int id) {
        void encode(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeInt(this.kind);
            friendlyByteBuf.writeInt(this.value);
            friendlyByteBuf.writeInt(this.x);
            friendlyByteBuf.writeInt(this.z);
            friendlyByteBuf.writeInt(this.aux);
            friendlyByteBuf.writeInt(this.id);
        }

        static Note read(FriendlyByteBuf friendlyByteBuf) {
            return new Note(friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt());
        }
    }
}

