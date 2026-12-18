/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Isekai;

@Mod.EventBusSubscriber(modid="isekai")
public final class Chime {
    static final Map<ServerPlayer, Integer> cues = new WeakHashMap<ServerPlayer, Integer>();

    static void sound(ServerPlayer serverPlayer, String string, float f) {
        Isekai.cmd(serverPlayer, "playsound minecraft:" + string + " player @s ~ ~ ~ 0.6 " + f);
    }

    static void forge(ServerPlayer serverPlayer, boolean bl) {
        cues.put(serverPlayer, bl ? 1 : -1);
        Chime.sound(serverPlayer, "block.anvil.use", 1.35f);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent serverTickEvent) {
        if (serverTickEvent.phase != TickEvent.Phase.END || cues.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<ServerPlayer, Integer>> iterator = cues.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<ServerPlayer, Integer> entry = iterator.next();
            ServerPlayer serverPlayer = entry.getKey();
            int n = entry.getValue();
            int n2 = Math.abs(n);
            if (serverPlayer == null || !serverPlayer.m_6084_()) {
                iterator.remove();
                continue;
            }
            if (n2 == 12 || n2 == 23 || n2 == 32 || n2 == 39) {
                Chime.sound(serverPlayer, "block.amethyst_block.chime", 0.55f + (float)n2 / 34.0f);
            }
            if (n2 >= 48) {
                Chime.sound(serverPlayer, n > 0 ? "entity.player.levelup" : "block.anvil.land", n > 0 ? 1.35f : 0.66f);
                iterator.remove();
                continue;
            }
            entry.setValue(n + Integer.signum(n));
        }
    }
}

