/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Arrays;

final class TickMeter {
    static final int WINDOW = 100;
    private final long[] cost = new long[100];
    private final long[] period = new long[100];
    private long start;
    private long previous;
    private int count;
    private int at;

    TickMeter() {
    }

    void reset() {
        this.previous = 0L;
        this.start = 0L;
        this.at = 0;
        this.count = 0;
    }

    void begin(long l) {
        this.start = l;
    }

    void end(long l) {
        if (this.previous != 0L && l > this.previous && this.start >= this.previous && this.start <= l) {
            this.period[this.at] = l - this.previous;
            this.cost[this.at] = l - this.start;
            this.at = (this.at + 1) % 100;
            if (this.count < 100) {
                ++this.count;
            }
        }
        this.previous = l;
    }

    Sample snapshot() {
        if (this.count == 0) {
            return new Sample(0, 0.0, 0.0, 0.0);
        }
        long l = 0L;
        long l2 = 0L;
        for (int i = 0; i < this.count; ++i) {
            l += this.period[i];
            l2 += this.cost[i];
        }
        long[] lArray = Arrays.copyOf(this.cost, this.count);
        Arrays.sort(lArray);
        return new Sample(this.count, Math.min(20.0, (double)this.count * 1.0E9 / (double)l), (double)l2 / (1000000.0 * (double)this.count), (double)lArray[(95 * this.count + 99) / 100 - 1] / 1000000.0);
    }

    record Sample(int count, double tps, double mean, double p95) {
    }
}

