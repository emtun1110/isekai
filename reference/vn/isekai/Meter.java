/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Arrays;

final class Meter {
    private final long[] hits = new long[50];
    private long total;
    private long last = Long.MIN_VALUE;

    Meter() {
    }

    void clear() {
        Arrays.fill(this.hits, 0L);
        this.last = Long.MIN_VALUE;
        this.total = 0L;
    }

    private void advance(long l) {
        long l2 = Math.floorDiv(l, 100000000L);
        if (this.last == l2) {
            return;
        }
        if (this.last == Long.MIN_VALUE || l2 < this.last || l2 - this.last >= 50L) {
            this.clear();
            this.last = l2;
            return;
        }
        while (this.last < l2) {
            int n = Math.floorMod(++this.last, 50);
            this.total -= this.hits[n];
            this.hits[n] = 0L;
        }
    }

    void add(long l, int n) {
        this.advance(l);
        long l2 = Math.max(0, n);
        int n2 = Math.floorMod(this.last, 50);
        this.hits[n2] = this.hits[n2] + l2;
        this.total += l2;
    }

    int rate(long l) {
        this.advance(l);
        return (int)Math.min(Integer.MAX_VALUE, Math.round((double)this.total / 5.0));
    }
}

