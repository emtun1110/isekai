/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 */
package vn.isekai;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import vn.isekai.Journey;

final class Squad {
    static final int CAP = 5;
    static final int WAIT = 120;
    static final int PREP = 8;
    static final int[] X = new int[]{0, -2, 2, -4, 4};
    final int target;
    private final LinkedHashSet<UUID> ids = new LinkedHashSet();
    private long deadline;
    static final View EMPTY = new View(List.of(), 0);

    Squad() {
        this(5);
    }

    Squad(int n) {
        if (n < 2 || n > 5) {
            throw new IllegalArgumentException();
        }
        this.target = n;
    }

    boolean contains(UUID uUID) {
        return this.ids.contains(uUID);
    }

    boolean empty() {
        return this.ids.isEmpty();
    }

    boolean full() {
        return this.ids.size() == this.target;
    }

    List<UUID> members() {
        return List.copyOf(this.ids);
    }

    boolean add(UUID uUID, long l) {
        if (this.full() || this.ids.contains(uUID) || this.expired(l)) {
            return false;
        }
        if (this.ids.isEmpty()) {
            this.deadline = l + 2400L;
        }
        return this.ids.add(uUID);
    }

    boolean remove(UUID uUID) {
        return this.ids.remove(uUID);
    }

    void reset() {
        this.ids.clear();
        this.deadline = 0L;
    }

    boolean expired(long l) {
        return !this.ids.isEmpty() && l >= this.deadline;
    }

    int seconds(long l) {
        return this.ids.isEmpty() ? 0 : (int)Math.max(0L, (this.deadline - l + 19L) / 20L);
    }

    static int leader(List<BigInteger> list) {
        if (list.size() < 2 || list.size() > 5) {
            throw new IllegalArgumentException("incomplete squad");
        }
        int n = 0;
        for (int i = 1; i < list.size(); ++i) {
            if (list.get(i).compareTo(list.get(n)) >= 0) continue;
            n = i;
        }
        return n;
    }

    static boolean open(int n, int n2, boolean bl, boolean bl2) {
        return n2 == 0 && !bl2 && n < 5 && (!bl || n == 0);
    }

    static int seat(Collection<Integer> collection) {
        for (int n : X) {
            if (collection.contains(n)) continue;
            return n;
        }
        throw new IllegalArgumentException("squad full");
    }

    static boolean clear(Journey journey) {
        journey.add("squadClears", 1);
        if (journey.read("squadClears").mod(BigInteger.valueOf(3L)).signum() != 0) {
            return false;
        }
        journey.add("seeds", 1);
        return true;
    }

    record View(List<Row> rows, int waiting, int target, boolean replay) {
        View(List<Row> list, int n) {
            this(list, n, 5, false);
        }

        View {
            list = List.copyOf(list);
            if (n2 < 2 || n2 > 5 || list.size() > n2 || n < 0 || n > 120) {
                throw new IllegalArgumentException();
            }
        }

        void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(this.rows.size());
            friendlyByteBuf.writeByte(this.waiting);
            friendlyByteBuf.writeByte(this.target | (this.replay ? 128 : 0));
            for (Row row : this.rows) {
                friendlyByteBuf.m_130072_(row.name(), 32);
                friendlyByteBuf.writeByte(row.percent() | (row.ready() ? 128 : 0));
            }
        }

        static View read(FriendlyByteBuf friendlyByteBuf) {
            int n = friendlyByteBuf.readUnsignedByte();
            short s = friendlyByteBuf.readUnsignedByte();
            if (n > 5 || s > 120) {
                throw new IllegalArgumentException("invalid squad");
            }
            short s2 = friendlyByteBuf.readUnsignedByte();
            if (n == 0 && s == 0 && s2 == 5) {
                return EMPTY;
            }
            ArrayList<Row> arrayList = new ArrayList<Row>(n);
            for (int i = 0; i < n; ++i) {
                short s3;
                String string = friendlyByteBuf.m_130136_(32);
                arrayList.add(new Row(string, s3 & 0x7F, ((s3 = friendlyByteBuf.readUnsignedByte()) & 0x80) != 0));
            }
            return new View(arrayList, s, s2 & 0x7F, (s2 & 0x80) != 0);
        }
    }

    record Row(String name, int percent, boolean ready) {
        Row {
            if (string.length() > 32 || n < 0 || n > 100) {
                throw new IllegalArgumentException();
            }
        }
    }
}

