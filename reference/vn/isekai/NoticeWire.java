/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.network.PacketDistributor
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.PacketDistributor;
import vn.isekai.BoardCache;
import vn.isekai.Guardian;
import vn.isekai.HudBundle;
import vn.isekai.HudLink;
import vn.isekai.Isekai;
import vn.isekai.TowerKit;

final class NoticeWire {
    private static final Map<ServerPlayer, Queue> pending = new IdentityHashMap<ServerPlayer, Queue>();

    NoticeWire() {
    }

    static void say(ServerPlayer serverPlayer, String string) {
        if (string != null && !string.isBlank()) {
            NoticeWire.push(serverPlayer, List.of(NoticeWire.clip(string)));
        }
    }

    static void victory(ServerPlayer serverPlayer, Isekai.Room room, boolean bl) {
        NoticeWire.push(serverPlayer, List.of(room.training ? "practice" : (bl ? "new" : "repeat"), NoticeWire.clip(room.name()), Integer.toString(Math.max(0, room.seconds - 30))));
    }

    static void down(ServerPlayer serverPlayer) {
        NoticeWire.push(serverPlayer, List.of("down", "", "0"));
    }

    static void kept(ServerPlayer serverPlayer) {
        NoticeWire.push(serverPlayer, List.of());
    }

    private static String clip(String string) {
        return string.length() <= 4096 ? string : string.substring(0, 4094) + "\u2026";
    }

    static void buttons(ServerPlayer serverPlayer, String[] stringArray) {
        ArrayList<String> arrayList = new ArrayList<String>();
        int n = 0;
        int n2 = 0;
        while (n2 + 1 < stringArray.length) {
            String string = NoticeWire.clip(stringArray[n2]);
            String string2 = NoticeWire.clip(stringArray[n2 + 1]);
            int n3 = string.length() + string2.length();
            if (arrayList.size() == 64 || n + n3 > 16384) {
                NoticeWire.push(serverPlayer, List.copyOf(arrayList));
                arrayList.clear();
                n = 0;
            }
            arrayList.add(string);
            arrayList.add(string2);
            n += n3;
            n2 += 2;
        }
        if (!arrayList.isEmpty()) {
            NoticeWire.push(serverPlayer, List.copyOf(arrayList));
        }
    }

    private static void push(ServerPlayer serverPlayer2, List<String> list) {
        if (serverPlayer2 instanceof FakePlayer || serverPlayer2.f_8906_ == null) {
            return;
        }
        Queue queue = pending.computeIfAbsent(serverPlayer2, serverPlayer -> new Queue());
        int n = 0;
        for (String string : list) {
            n += string.length();
        }
        if (queue.lines.size() >= 48 || queue.chars + n > 16384) {
            NoticeWire.send(serverPlayer2, queue);
        }
        queue.lines.add(list);
        queue.chars += n;
    }

    private static void send(ServerPlayer serverPlayer, Queue queue) {
        if (queue.lines.isEmpty()) {
            return;
        }
        HudBundle hudBundle = new HudBundle(queue.request, List.copyOf(queue.lines));
        queue.lines.clear();
        queue.chars = 0;
        if (serverPlayer.f_8906_ != null && !(serverPlayer instanceof FakePlayer)) {
            HudLink.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), (Object)hudBundle);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static void action(Isekai isekai, ServerPlayer serverPlayer2, String string) {
        Queue queue = pending.computeIfAbsent(serverPlayer2, serverPlayer -> new Queue());
        NoticeWire.send(serverPlayer2, queue);
        queue.request = string.length() <= 150 ? string : "";
        try {
            switch (string) {
                case "trangbi": {
                    TowerKit.page(serverPlayer2);
                    return;
                }
                case "vongthuong": {
                    TowerKit.guide(serverPlayer2);
                    return;
                }
                default: {
                    Guardian.dispatch(isekai, serverPlayer2, string);
                    return;
                }
            }
        }
        finally {
            try {
                NoticeWire.send(serverPlayer2, queue);
            }
            finally {
                queue.request = "";
                pending.remove(serverPlayer2);
            }
        }
    }

    static void flush() {
        if (pending.isEmpty()) {
            return;
        }
        IdentityHashMap<ServerPlayer, Queue> identityHashMap = new IdentityHashMap<ServerPlayer, Queue>(pending);
        pending.clear();
        identityHashMap.forEach(NoticeWire::send);
    }

    static void leave(ServerPlayer serverPlayer) {
        pending.remove(serverPlayer);
        BoardCache.invalidate(serverPlayer);
    }

    static void clear() {
        pending.clear();
        BoardCache.clear();
    }

    private static final class Queue {
        final List<List<String>> lines = new ArrayList<List<String>>();
        int chars = 0;
        String request = "";

        private Queue() {
        }
    }
}

