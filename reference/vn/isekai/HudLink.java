/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.network.NetworkDirection
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package vn.isekai;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import vn.isekai.Bulletin;
import vn.isekai.HudBundle;
import vn.isekai.Pulse;
import vn.isekai.Readout;
import vn.isekai.Spirits;
import vn.isekai.Squad;
import vn.isekai.Voyage;

final class HudLink {
    static final String VERSION = "md100";
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)ResourceLocation.m_135820_((String)"isekai:hud"), () -> "md100", "md100"::equals, "md100"::equals);
    static final Map<UUID, Frame> sent = new HashMap<UUID, Frame>();
    static volatile Frame current;
    static volatile long awardAt;
    static volatile String award;

    HudLink() {
    }

    static void init() {
        CHANNEL.registerMessage(0, Frame.class, Frame::write, Frame::read, Frame::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        HudBundle.init();
        Pulse.init();
    }

    static void send(ServerPlayer serverPlayer, Frame frame, boolean bl) {
        if (!(serverPlayer instanceof FakePlayer || !bl && frame.equals(sent.get(serverPlayer.m_20148_())))) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), (Object)frame);
            sent.put(serverPlayer.m_20148_(), frame);
        }
    }

    static {
        award = "";
    }

    record Frame(int rank, int job, int cd, int total, int goal, int done, int quest, int cleared, String floor, int phase, int waves, int left, int time, String boss, int hp, int max, String loot, boolean island, int trust, int progress, Spirits.State spirits, Squad.View group, Voyage.View voyage, Bulletin board) {
        Frame(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, String string, int n9, int n10, int n11, int n12, String string2, int n13, int n14, String string3, boolean bl, int n15, int n16, Spirits.State state, Squad.View view, Voyage.View view2) {
            this(n, n2, n3, n4, n5, n6, n7, n8, string, n9, n10, n11, n12, string2, n13, n14, string3, bl, n15, n16, state, view, view2, Bulletin.EMPTY);
        }

        Frame(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, String string, int n9, int n10, int n11, int n12, String string2, int n13, int n14, String string3, boolean bl, int n15, int n16, Spirits.State state, Squad.View view) {
            this(n, n2, n3, n4, n5, n6, n7, n8, string, n9, n10, n11, n12, string2, n13, n14, string3, bl, n15, n16, state, view, Voyage.View.EMPTY);
        }

        void write(FriendlyByteBuf friendlyByteBuf) {
            for (int n : new int[]{this.rank, this.job, this.cd, this.total, this.goal, this.done, this.phase, this.waves, this.left, this.time, this.hp, this.max, this.quest, this.cleared}) {
                friendlyByteBuf.m_130130_(n);
            }
            for (String string : new String[]{this.floor, this.boss, this.loot}) {
                friendlyByteBuf.m_130072_(string, 640);
            }
            friendlyByteBuf.writeBoolean(this.island);
            friendlyByteBuf.writeByte(this.trust);
            friendlyByteBuf.writeByte(this.progress);
            this.spirits.write(friendlyByteBuf);
            this.group.write(friendlyByteBuf);
            this.voyage.write(friendlyByteBuf);
            this.board.write(friendlyByteBuf);
        }

        static Frame read(FriendlyByteBuf friendlyByteBuf) {
            int[] nArray = new int[14];
            for (int i = 0; i < nArray.length; ++i) {
                nArray[i] = friendlyByteBuf.m_130242_();
            }
            return new Frame(nArray[0], nArray[1], nArray[2], nArray[3], nArray[4], nArray[5], nArray[12], nArray[13], friendlyByteBuf.m_130136_(640), nArray[6], nArray[7], nArray[8], nArray[9], friendlyByteBuf.m_130136_(640), nArray[10], nArray[11], friendlyByteBuf.m_130136_(640), friendlyByteBuf.readBoolean(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), Spirits.State.read(friendlyByteBuf), Squad.View.read(friendlyByteBuf), Voyage.View.read(friendlyByteBuf), Bulletin.read(friendlyByteBuf));
        }

        static void handle(Frame frame, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                current = frame;
                Readout.accept(frame.loot);
                if (!Readout.plain(frame.loot).isEmpty()) {
                    award = Readout.plain(frame.loot);
                    awardAt = System.nanoTime();
                }
            });
            context.setPacketHandled(true);
        }
    }
}

