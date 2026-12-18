/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.network.NetworkDirection
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import vn.isekai.HudLink;
import vn.isekai.SmartLog;

record HudBundle(String request, List<List<String>> lines) {
    static final int MAX = 48;
    static final int FIELDS = 64;
    static final int LIMIT = 16384;

    static void init() {
        HudLink.CHANNEL.registerMessage(1, HudBundle.class, HudBundle::encode, HudBundle::decode, HudBundle::consume, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    void encode(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.m_130072_(this.request, 150);
        friendlyByteBuf.m_130130_(this.lines.size());
        for (List<String> list : this.lines) {
            friendlyByteBuf.m_130130_(list.size());
            for (String string : list) {
                friendlyByteBuf.m_130072_(string, 4096);
            }
        }
    }

    static HudBundle decode(FriendlyByteBuf friendlyByteBuf) {
        String string = friendlyByteBuf.m_130136_(150);
        int n = friendlyByteBuf.m_130242_();
        int n2 = 0;
        if (n <= 0 || n > 48) {
            throw new IllegalArgumentException("HUD row count");
        }
        ArrayList arrayList = new ArrayList(n);
        for (int i = 0; i < n; ++i) {
            int n3 = friendlyByteBuf.m_130242_();
            if (n3 < 0 || n3 > 64 || n3 > 3 && (n3 & 1) != 0) {
                throw new IllegalArgumentException("HUD field count");
            }
            ArrayList<String> arrayList2 = new ArrayList<String>(n3);
            for (int j = 0; j < n3; ++j) {
                String string2 = friendlyByteBuf.m_130136_(4096);
                if ((n2 += string2.length()) > 16384) {
                    throw new IllegalArgumentException("HUD message size");
                }
                arrayList2.add(string2);
            }
            if (!(n3 != 3 || Set.of("practice", "new", "repeat", "down").contains(arrayList2.get(0)) && ((String)arrayList2.get(2)).matches("[0-9]{1,9}"))) {
                throw new IllegalArgumentException("HUD result");
            }
            arrayList.add(List.copyOf(arrayList2));
        }
        return new HudBundle(string, List.copyOf(arrayList));
    }

    static void consume(HudBundle hudBundle, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
            context.enqueueWork(() -> SmartLog.onData(hudBundle));
        }
        context.setPacketHandled(true);
    }
}

