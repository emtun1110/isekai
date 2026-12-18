/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import vn.isekai.ArenaCache;

final class Fast {
    private static final String[] labels = new String[]{"Th\u00e1p", "HUD", "M\u00e2y \u0110\u00e0o", "Nh\u00e0", "L\u01b0u world", "ZIP n\u1ec1n", "\u0110\u1ea3o m\u1edbi"};
    private static final long[] start = new long[7];
    private static final long[] total = new long[7];
    private static final long[] peak = new long[7];
    private static final long[] calls = new long[7];
    private static final int[] cap;
    private static final Executor worker;

    static {
        int[] nArray = new int[4];
        nArray[2] = 560;
        nArray[3] = 400;
        cap = nArray;
        worker = runnable -> {
            Thread thread = new Thread(runnable, "Isekai-live-backup");
            thread.setDaemon(true);
            thread.setPriority(4);
            thread.start();
        };
    }

    Fast() {
    }

    static void begin(int n) {
        Fast.start[n] = System.nanoTime();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void end(int n) {
        long l = System.nanoTime() - start[n];
        if (n == 5) {
            Class<Fast> clazz = Fast.class;
            synchronized (Fast.class) {
                Fast.recordTime(n, l);
                // ** MonitorExit[var3_2] (shouldn't be in output)
            }
        } else {
            Fast.recordTime(n, l);
        }
    }

    private static void recordTime(int n, long l) {
        int n2 = n;
        calls[n2] = calls[n2] + 1L;
        int n3 = n;
        total[n3] = total[n3] + l;
        Fast.peak[n] = Math.max(peak[n], l);
        if (n == 2 || n == 3) {
            int n4;
            int n5 = n4 = n == 2 ? 560 : 400;
            if (l > 2000000L) {
                Fast.cap[n] = Math.max(64, cap[n] / 2);
            } else if (l < 1000000L && l > 30000L) {
                Fast.cap[n] = Math.min(n4, cap[n] + 16);
            }
        }
    }

    static int due(float f) {
        return f >= 40.0f ? 1860 : 1800;
    }

    static int budget(int n) {
        return Boolean.getBoolean("isekai.fixedBuild") ? (n == 2 ? 560 : 400) : cap[n];
    }

    static synchronized String report() {
        StringBuilder stringBuilder = new StringBuilder("Beta 5 \u00b7 l\u01b0\u1ee3t / TB / \u0111\u1ec9nh (ms)");
        int n = 0;
        while (n < labels.length) {
            if (calls[n] > 0L) {
                stringBuilder.append(String.format(Locale.ROOT, "\n%s %d / %.3f / %.3f", labels[n], calls[n], (double)total[n] / 1000000.0 / (double)calls[n], (double)peak[n] / 1000000.0));
            }
            ++n;
        }
        return stringBuilder.toString();
    }

    static synchronized void reset() {
        int n = 0;
        while (n < 7) {
            Fast.peak[n] = 0L;
            Fast.total[n] = 0L;
            Fast.calls[n] = 0L;
            ++n;
        }
        Fast.cap[2] = 560;
        Fast.cap[3] = 400;
    }

    static <T> CompletableFuture<T> background(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(() -> {
            Fast.begin(5);
            try {
                Object t = supplier.get();
                return t;
            }
            finally {
                Fast.end(5);
            }
        }, worker);
    }

    static boolean scan(int n, Object[] objectArray, ArenaCache.Probe probe, boolean bl) {
        int n2 = 0;
        int n3 = -13;
        while (n3 <= 13) {
            int n4 = n - 13;
            while (n4 <= n + 13) {
                if (bl) {
                    var7_7 = 79;
                    while (var7_7 <= 91) {
                        objectArray[n2++] = probe.at(n4, var7_7, n3);
                        ++var7_7;
                    }
                } else {
                    var7_7 = 79;
                    while (var7_7 <= 91) {
                        if (objectArray[n2++] != probe.at(n4, var7_7, n3)) {
                            return false;
                        }
                        ++var7_7;
                    }
                }
                ++n4;
            }
            ++n3;
        }
        return true;
    }
}

