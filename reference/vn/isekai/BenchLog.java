/*
 * Decompiled with CFR 0.152.
 */
package vn.isekai;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

final class BenchLog {
    static final long UNTIL = BenchLog.deadline();
    static final BenchLog GAME = new BenchLog(false);
    static final BenchLog HOST = new BenchLog(true);
    static final long SECOND = 1000000000L;
    static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss-SSS");
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    static final ExecutorService QUEUE = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Isekai measurement");
        thread.setDaemon(true);
        return thread;
    });
    static final AtomicBoolean warning = new AtomicBoolean();
    final boolean server;
    final Clock clock = new Clock();
    final ArrayDeque<Row> rows = new ArrayDeque();
    final AtomicBoolean busy = new AtomicBoolean();
    long tickStart;
    volatile String session;

    static long deadline() {
        try {
            Path path = Path.of(System.getProperty("user.home"), "ISEKAI-Test", "enable-until.txt");
            if (!Files.isRegularFile(path, new LinkOption[0]) || Files.size(path) > 24L) {
                return 0L;
            }
            long l = System.currentTimeMillis();
            long l2 = Long.parseLong(Files.readString(path).trim());
            return l2 > l && l2 <= l + 3600000L ? l2 : 0L;
        }
        catch (Exception exception) {
            return 0L;
        }
    }

    static boolean enabled() {
        return UNTIL != 0L && System.currentTimeMillis() < UNTIL;
    }

    static void warn(Throwable throwable) {
        if (warning.compareAndSet(false, true)) {
            System.err.println("[ISEKAI-Test] Khong ghi duoc ket qua: " + throwable.getClass().getSimpleName());
        }
    }

    BenchLog(boolean bl) {
        this.server = bl;
    }

    static long free() {
        try {
            return ((OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean()).getFreeMemorySize() / 0x100000L;
        }
        catch (Exception | LinkageError throwable) {
            return -1L;
        }
    }

    void reset() {
        this.clock.clear();
        this.session = null;
    }

    void tick(long l, int n, long l2) {
        try {
            boolean bl;
            Window window = this.clock.add(l, n, l2);
            if (window == null) {
                return;
            }
            if (!this.busy.compareAndSet(false, true)) {
                this.clock.clear();
                return;
            }
            Runtime runtime = Runtime.getRuntime();
            int n2 = (int)(runtime.totalMemory() - runtime.freeMemory() >> 20);
            String string = LocalTime.now().format(TIME);
            boolean bl2 = bl = this.session == null;
            if (bl) {
                this.session = (this.server ? "SERVER-" : "GAME-") + LocalDateTime.now().format(NAME) + ".html";
            }
            String string2 = this.session;
            QUEUE.execute(() -> {
                try {
                    if (bl) {
                        this.rows.clear();
                    }
                    this.rows.addLast(new Row(string, window.seq, window.group, window.duration, window.speed(), window.p95(), n2, BenchLog.free()));
                    if (this.rows.size() > 180) {
                        this.rows.removeFirst();
                    }
                    this.save(Path.of(System.getProperty("user.home"), "ISEKAI-Test"), string2);
                }
                catch (Exception | LinkageError throwable) {
                    BenchLog.warn(throwable);
                }
                finally {
                    this.busy.set(false);
                }
            });
        }
        catch (Exception | LinkageError throwable) {
            this.busy.set(false);
            BenchLog.warn(throwable);
        }
    }

    long span() {
        if (this.rows.isEmpty()) {
            return 0L;
        }
        long l = this.rows.getLast().seq;
        long l2 = 0L;
        Iterator<Row> iterator = this.rows.descendingIterator();
        while (iterator.hasNext()) {
            Row row = iterator.next();
            if (row.seq != l) break;
            l2 += row.duration;
        }
        return l2 / 1000000000L;
    }

    static String num(double d) {
        return String.format(Locale.ROOT, "%.1f", d);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void save(Path path, String string) throws Exception {
        Files.createDirectories(path, new FileAttribute[0]);
        String string2 = this.server ? "M\u00e1y ch\u1ee7" : "M\u00e1y ch\u01a1i";
        String string3 = this.server ? "TPS" : "FPS";
        Row row = this.rows.getLast();
        StringBuilder stringBuilder = new StringBuilder("<!doctype html><html lang=\"vi\"><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">\n<title>ISEKAI \u2022 \u0110o hi\u1ec7u n\u0103ng</title>\n<style>*{box-sizing:border-box}body{font:16px/1.5 system-ui;background:#10182a;color:#dceaff;margin:5% auto;max-width:950px;padding:0 14px}h1,b{color:#ffd991}small{color:#94eee1}div{overflow:auto}table{width:100%;text-align:right;border-collapse:collapse}th,td{padding:9px;border-bottom:1px solid #344561}th{color:#a2e8ed}tr:nth-child(even){background:#182740}.a{color:#ffbd94}.g{color:#93ebba}</style>\n<small>ISEKAI 3.2.0 \u00b7 HAI M\u1eb6T TR\u0102NG</small>\n");
        stringBuilder.append("<h1>").append(string2).append(" \u00b7 ").append(row.stamp).append("</h1>");
        stringBuilder.append("<p>Gi\u1edbi h\u1ea1n heap Java <b>").append(Runtime.getRuntime().maxMemory() >> 20).append(" MiB</b> \u00b7 ");
        if (this.server) {
            stringBuilder.append("\u0110ang online <b>").append(row.group).append("</b> \u00b7 ");
        }
        stringBuilder.append("\u0110\u00e3 \u0111o li\u00ean t\u1ee5c <b>").append(this.span()).append(" gi\u00e2y</b> trong \u0111\u1ee3t m\u1edbi nh\u1ea5t.</p>");
        stringBuilder.append(this.server ? "<p>\u0110\u1ecdc c\u00e1c d\u00f2ng c\u00f3 5 ng\u01b0\u1eddi. M\u1ed1c tham kh\u1ea3o l\u00e0 TPS t\u1eeb 19 v\u00e0 P95 d\u01b0\u1edbi 50 ms. \u0110\u1ed5i s\u1ed1 ng\u01b0\u1eddi s\u1ebd b\u1eaft \u0111\u1ea7u \u0111\u1ee3t m\u1edbi. Th\u1eddi gian tick \u0111o gi\u1eefa hai s\u1ef1 ki\u1ec7n Forge START v\u00e0 END.</p>" : "<p>\u0110o khi \u0111ang trong th\u1ebf gi\u1edbi, c\u1eeda s\u1ed5 \u0111\u01b0\u1ee3c ch\u1ecdn v\u00e0 kh\u00f4ng m\u1edf menu. M\u1ed1c tham kh\u1ea3o l\u00e0 45 FPS v\u00e0 P95 th\u1eddi gian gi\u1eefa khung h\u00ecnh d\u01b0\u1edbi 33,3 ms. So gi\u1edd v\u1edbi b\u00e1o c\u00e1o SERVER \u0111\u1ec3 bi\u1ebft l\u00fac n\u00e0o \u0111\u1ee7 5 ng\u01b0\u1eddi.</p>");
        stringBuilder.append("<p>M\u1ed7i d\u00f2ng kho\u1ea3ng 10 gi\u00e2y, m\u1edbi nh\u1ea5t \u1edf \u0111\u1ea7u. P95 cho bi\u1ebft 95% m\u1eabu c\u00f3 th\u1eddi gian kh\u00f4ng v\u01b0\u1ee3t qu\u00e1 gi\u00e1 tr\u1ecb \u0111\u00f3. RAM v\u00e0 heap l\u00e0 s\u1ed1 t\u1ea1i th\u1eddi \u0111i\u1ec3m l\u1ea5y m\u1eabu. M\u00e0u cam b\u00e1o c\u1ea7n xem l\u1ea1i. Nh\u1ea5n F5 \u0111\u1ec3 c\u1eadp nh\u1eadt.</p><div><table><tr><th>Gi\u1edd cu\u1ed1i</th><th>Gi\u00e2y</th>");
        if (this.server) {
            stringBuilder.append("<th>Ng\u01b0\u1eddi</th>");
        }
        stringBuilder.append("<th>").append(string3).append("</th><th>P95 (ms)</th><th>Heap d\u00f9ng (MiB)</th><th>RAM tr\u1ed1ng m\u00e1y (MiB)</th></tr>");
        Object object = this.rows.descendingIterator();
        while (object.hasNext()) {
            Row row2 = object.next();
            stringBuilder.append("<tr><td>").append(row2.stamp).append("</td><td>").append(BenchLog.num((double)row2.duration / 1.0E9)).append("</td>");
            if (this.server) {
                stringBuilder.append("<td>").append(row2.group).append("</td>");
            }
            stringBuilder.append("<td class=").append(row2.speed < (double)(this.server ? 19 : 45) ? "a" : "g").append(">").append(BenchLog.num(this.server ? Math.min(20.0, row2.speed) : row2.speed)).append("</td><td class=").append(row2.p95 >= (this.server ? 50.0 : 33.333) ? "a" : "g").append(">").append(BenchLog.num(row2.p95)).append("</td><td>").append(row2.heap).append("</td><td class=").append(row2.ram >= 0L && row2.ram < 1024L ? "a" : "g").append(">").append(row2.ram < 0L ? "\u2014" : Long.toString(row2.ram)).append("</td></tr>");
        }
        stringBuilder.append("</table></div><p>Ch\u1ec9 hi\u1ec3n th\u1ecb 180 d\u00f2ng g\u1ea7n nh\u1ea5t c\u1ee7a phi\u00ean. S\u1ed1 \u0111o RAM t\u1eeb JVM c\u00f3 th\u1ec3 kh\u00e1c Task Manager.</p></html>");
        object = Files.createTempFile(path, "sample-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString((Path)object, (CharSequence)stringBuilder, new OpenOption[0]);
            try {
                Files.move((Path)object, path.resolve(string), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move((Path)object, path.resolve(string), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists((Path)object);
        }
    }

    static final class Clock {
        long from;
        long previous;
        long sequence;
        int group = -1;
        int n;
        long[] costs = new long[512];

        Clock() {
        }

        void clear() {
            this.group = -1;
            this.from = 0L;
            this.previous = 0L;
            this.n = 0;
        }

        Window add(long l, int n, long l2) {
            if (n < 1) {
                this.clear();
                return null;
            }
            if (this.group != n || l <= this.previous) {
                this.clear();
                this.from = this.previous = l;
                this.group = n;
                ++this.sequence;
                return null;
            }
            if (this.n == this.costs.length) {
                if (this.n >= 65536) {
                    this.clear();
                    return null;
                }
                this.costs = Arrays.copyOf(this.costs, this.n * 2);
            }
            this.costs[this.n++] = l2 < 0L ? l - this.previous : l2;
            this.previous = l;
            if (l - this.from < 10000000000L) {
                return null;
            }
            Window window = new Window(this.sequence, n, l - this.from, Arrays.copyOf(this.costs, this.n));
            this.from = l;
            this.n = 0;
            return window;
        }
    }

    record Window(long seq, int group, long duration, long[] cost) {
        double speed() {
            return (double)this.cost.length * 1.0E9 / (double)this.duration;
        }

        double p95() {
            Arrays.sort(this.cost);
            return (double)this.cost[(this.cost.length * 95 - 1) / 100] / 1000000.0;
        }
    }

    record Row(String stamp, long seq, int group, long duration, double speed, double p95, int heap, long ram) {
    }
}

