/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.chunk.LevelChunk
 */
package vn.isekai;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import vn.isekai.Fast;
import vn.isekai.Isekai;
import vn.isekai.Rift;
import vn.isekai.Stage;
import vn.isekai.Warm;

final class ArenaCache {
    static final int VOLUME = 9477;
    private final Entry[] saved = new Entry[9];
    long hits;
    long builds;

    ArenaCache() {
    }

    void reset() {
        Arrays.fill(this.saved, null);
        this.builds = 0L;
        this.hits = 0L;
    }

    static boolean scan(int n, Object[] objectArray, Probe probe, boolean bl) {
        int n2 = 0;
        for (int i = -13; i <= 13; ++i) {
            for (int j = n - 13; j <= n + 13; ++j) {
                for (int k = 79; k <= 91; ++k) {
                    Object object = probe.at(j, k, i);
                    if (bl) {
                        objectArray[n2] = object;
                    } else if (objectArray[n2] != object) {
                        return false;
                    }
                    ++n2;
                }
            }
        }
        return true;
    }

    boolean prepare(ServerLevel serverLevel, Isekai.Room room) {
        Warm.seed(this.saved, room.id);
        Fast.begin(0);
        int n = room.x / 16;
        LevelChunk[] levelChunkArray = new LevelChunk[4];
        for (int i = 0; i < 2; ++i) {
            for (int j = 0; j < 2; ++j) {
                levelChunkArray[i * 2 + j] = serverLevel.m_6325_(n - 1 + i, j - 1);
            }
        }
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Probe probe = (n2, n3, n4) -> levelChunkArray[((n2 >> 4) - n + 1) * 2 + (n4 >> 4) + 1].m_8055_((BlockPos)mutableBlockPos.m_122178_(n2, n3, n4));
        Entry entry = this.saved[room.id];
        if (entry != null && Rift.matches(entry, room.plan) && Fast.scan(room.x, entry.states, probe, false)) {
            Isekai.clean(serverLevel, room);
            ++this.hits;
            Fast.end(0);
            return true;
        }
        this.saved[room.id] = null;
        if (!Isekai.build(serverLevel, room)) {
            Fast.end(0);
            return false;
        }
        Object[] objectArray = new BlockState[9477];
        Fast.scan(room.x, objectArray, probe, true);
        int n5 = room.id;
        Entry entry2 = new Entry(room.plan.zone, room.plan.layout, room.plan.red, (BlockState[])objectArray);
        Rift.remember(entry2, room.plan);
        this.saved[n5] = entry2;
        ++this.builds;
        Fast.end(0);
        return true;
    }

    record Entry(int zone, int layout, boolean red, BlockState[] states) {
        boolean fits(Stage stage) {
            return stage.zone == this.zone && stage.layout == this.layout && stage.red == this.red;
        }
    }

    static interface Probe {
        public Object at(int var1, int var2, int var3);
    }
}

