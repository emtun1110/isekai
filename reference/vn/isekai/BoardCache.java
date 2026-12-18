/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.time.LocalDate;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.Agenda;
import vn.isekai.Bulletin;
import vn.isekai.Guild;

final class BoardCache {
    private static final Map<ServerPlayer, State> data = new WeakHashMap<ServerPlayer, State>();

    BoardCache() {
    }

    static void invalidate(ServerPlayer serverPlayer) {
        data.remove(serverPlayer);
    }

    static void clear() {
        data.clear();
    }

    static Bulletin view(ServerPlayer serverPlayer) {
        int n = serverPlayer.m_20194_().m_129921_();
        LocalDate localDate = LocalDate.now(Agenda.VN);
        State state = data.get(serverPlayer);
        if (state != null && n - state.tick >= 0 && n - state.tick < 100 && state.date.equals(localDate)) {
            return state.data;
        }
        Bulletin bulletin = Guild.open(serverPlayer).view();
        data.put(serverPlayer, new State(localDate, n, bulletin));
        return bulletin;
    }

    private record State(LocalDate date, int tick, Bulletin data) {
    }
}

