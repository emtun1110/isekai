/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import vn.isekai.Agenda;

record Bulletin(List<Integer> rows, int pin, int held, int current, int target, int activity, int day, int week, int month) {
    static final Bulletin EMPTY = new Bulletin(Collections.nCopies(48, 0), -1, 0, 0, 1, 0, 2, 4, 6);

    Bulletin {
        list = List.copyOf(list);
        if (list.size() != 48 || n < -1 || n > 50 || n2 < 0 || n2 >= 72 || n3 < 0 || n3 > n4 || n4 < 1 || n4 > 511 || n5 < 0 || n6 < 0 || n6 > 2 || n7 < 0 || n7 > 4 || n8 < 0 || n8 > 6) {
            throw new IllegalArgumentException("board");
        }
        for (int n9 : list) {
            if (n9 >= 0 && n9 <= 65535 && (n9 & 0x7F) < 72) continue;
            throw new IllegalArgumentException("row");
        }
    }

    static int base(int n) {
        return n == 0 ? 0 : (n == 1 ? 8 : 24);
    }

    static int period(int n) {
        return n < 8 ? 0 : (n < 24 ? 1 : 2);
    }

    int remaining(int n) {
        return n == 0 ? this.day : (n == 1 ? this.week : this.month);
    }

    int kind(int n) {
        return this.rows.get(n) & 0x7F;
    }

    int progress(int n) {
        return this.rows.get(n) >>> 7;
    }

    int goal(int n) {
        return Agenda.need(Bulletin.period(n), this.kind(n));
    }

    int done(int n) {
        int n2 = 0;
        for (int i = Bulletin.base(n); i < Bulletin.base(n) + 8 * (n + 1); ++i) {
            if (this.progress(i) < this.goal(i)) continue;
            ++n2;
        }
        return n2;
    }

    void write(FriendlyByteBuf friendlyByteBuf) {
        for (int n : this.rows) {
            friendlyByteBuf.writeShort(n);
        }
        friendlyByteBuf.writeByte(this.pin);
        friendlyByteBuf.writeByte(this.held);
        friendlyByteBuf.writeShort(this.current);
        friendlyByteBuf.writeShort(this.target);
        friendlyByteBuf.m_130130_(this.activity);
        friendlyByteBuf.writeByte(this.day);
        friendlyByteBuf.writeByte(this.week);
        friendlyByteBuf.writeByte(this.month);
    }

    static Bulletin read(FriendlyByteBuf friendlyByteBuf) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(48);
        for (int i = 0; i < 48; ++i) {
            arrayList.add(friendlyByteBuf.readUnsignedShort());
        }
        return new Bulletin(arrayList, friendlyByteBuf.readByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedShort(), friendlyByteBuf.readUnsignedShort(), friendlyByteBuf.m_130242_(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte(), friendlyByteBuf.readUnsignedByte());
    }
}

