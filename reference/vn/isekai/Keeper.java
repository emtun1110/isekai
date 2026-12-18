/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.storage.LevelResource
 */
package vn.isekai;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import vn.isekai.Fast;
import vn.isekai.Realm;
import vn.isekai.Warm;

final class Keeper {
    static int age;
    static int idx;
    static int count;
    static long[] ticks;
    static double tps;
    static volatile String status;
    static CompletableFuture<Boolean> task;

    Keeper() {
    }

    static void reset() {
        count = 0;
        idx = 0;
        age = 0;
        tps = 0.0;
        status = "Ch\u01b0a sao l\u01b0u";
    }

    static void check(MinecraftServer minecraftServer) {
        Warm.drain(minecraftServer);
        long l = System.nanoTime();
        if (count == 30) {
            tps = Math.min(20.0, 6.0E11 / (double)Math.max(1L, l - ticks[idx]));
        } else {
            ++count;
        }
        Keeper.ticks[Keeper.idx] = l;
        idx = (idx + 1) % 30;
        if (++age >= Fast.due(minecraftServer.m_129903_()) && !minecraftServer.m_6846_().m_11314_().isEmpty() && task.isDone()) {
            age = 0;
            Keeper.start(minecraftServer);
        }
    }

    static void stats(ServerPlayer serverPlayer) {
        Runtime runtime = Runtime.getRuntime();
        long l = 0x100000L;
        Realm.msg(serverPlayer, String.format(Locale.ROOT, "\u00a7bTPS 30s \u2022 %s   %.1f ms/tick", count < 30 || tps == 0.0 ? "\u2026" : String.format(Locale.ROOT, "%.1f", tps), Float.valueOf(serverPlayer.m_20194_().m_129903_())));
        Realm.msg(serverPlayer, "RAM Java \u2022 " + (runtime.totalMemory() - runtime.freeMemory()) / l + " / " + runtime.maxMemory() / l + " MiB");
        Realm.msg(serverPlayer, "Sao l\u01b0u \u2022 " + status + " \u2022 " + Math.max(0, (1800 - age + 59) / 60) + " ph\u00fat n\u1eefa");
        Realm.nav(serverPlayer);
    }

    static void start(MinecraftServer minecraftServer) {
        if (!task.isDone()) {
            return;
        }
        try {
            Path path = minecraftServer.m_129843_(LevelResource.f_78182_).toAbsolutePath().normalize();
            status = "\u0110ang l\u01b0u";
            Fast.begin(4);
            boolean bl = minecraftServer.m_195514_(true, true, true);
            Fast.end(4);
            if (!bl) {
                throw new IOException("save-all failed");
            }
            task = Fast.background(() -> Keeper.save(path));
        }
        catch (Exception exception) {
            Keeper.fail(exception);
        }
    }

    static void fail(Exception exception) {
        status = "B\u1ecf qua l\u1ea7n n\u00e0y \u2022 xem log";
        System.err.println("[ISEKAI] Backup skipped " + String.valueOf(exception));
    }

    static Map<Path, Stamp> files(Path path) throws Exception {
        TreeMap<Path, Stamp> treeMap = new TreeMap<Path, Stamp>();
        try (Stream<Path> stream = Files.walk(path, new FileVisitOption[0]);){
            for (Path path2 : stream::iterator) {
                String string = path2.getFileName().toString();
                if (string.equals("session.lock") || string.endsWith(".tmp") || !Files.isRegularFile(path2, LinkOption.NOFOLLOW_LINKS)) continue;
                treeMap.put(path2, new Stamp(Files.size(path2), Files.getLastModifiedTime(path2, new LinkOption[0])));
            }
        }
        if (!treeMap.containsKey(path.resolve("level.dat"))) {
            throw new IOException("No level.dat");
        }
        return treeMap;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static boolean save(Path path2) {
        boolean bl;
        Path path3 = null;
        try {
            Path path4 = Path.of("Backups", "Live", path2.getFileName().toString()).toAbsolutePath().normalize();
            if (path4.startsWith(path2)) {
                throw new IOException("Recursive path");
            }
            Files.createDirectories(path4, new FileAttribute[0]);
            Map<Path, Stamp> map = Keeper.files(path2);
            long l = map.values().stream().mapToLong(Stamp::size).sum();
            if (Files.getFileStore(path4).getUsableSpace() < l + 0x10000000L) {
                throw new IOException("Disk space");
            }
            String string = "LIVE-" + System.currentTimeMillis() + ".zip";
            path3 = Files.createTempFile(path4, "running-", ".part", new FileAttribute[0]);
            try (ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(path3, new OpenOption[0]), 131072));){
                zipOutputStream.setLevel(1);
                for (Path object : map.keySet()) {
                    zipOutputStream.putNextEntry(new ZipEntry(path2.getParent().relativize(object).toString().replace('\\', '/')));
                    if (Files.copy(object, zipOutputStream) != map.get((Object)object).size) {
                        throw new IOException("File changed");
                    }
                    zipOutputStream.closeEntry();
                }
            }
            if (!map.equals(Keeper.files(path2))) {
                throw new IOException("World changed during compression");
            }
            int n = 0;
            try (Stream<Path> stream = new ZipInputStream(new BufferedInputStream(Files.newInputStream(path3, new OpenOption[0]), 131072));){
                while (((ZipInputStream)((Object)stream)).getNextEntry() != null) {
                    ((InputStream)((Object)stream)).transferTo(OutputStream.nullOutputStream());
                    ++n;
                }
            }
            if (n != map.size()) {
                throw new IOException("Incomplete archive");
            }
            Files.move(path3, path4.resolve(string), StandardCopyOption.ATOMIC_MOVE);
            path3 = null;
            status = "OK " + String.valueOf(LocalTime.now().withNano(0));
            System.out.println("[ISEKAI] Live backup OK " + string);
            stream = Files.list(path4);
            try {
                for (Path path5 : stream.filter(path -> path.getFileName().toString().matches("LIVE-[0-9]{13}\\.zip")).sorted(Comparator.reverseOrder()).skip(3L).toList()) {
                    Files.deleteIfExists(path5);
                }
            }
            finally {
                if (stream != null) {
                    stream.close();
                }
            }
            bl = true;
            if (path3 == null) return bl;
        }
        catch (Exception exception) {
            Keeper.fail(exception);
            boolean bl2 = false;
            return bl2;
        }
        try {
            Files.deleteIfExists(path3);
            return bl;
        }
        catch (Exception exception) {
            // empty catch block
        }
        return bl;
        finally {
            if (path3 != null) {
                try {
                    Files.deleteIfExists(path3);
                }
                catch (Exception exception) {}
            }
        }
    }

    static {
        ticks = new long[30];
        status = "Ch\u01b0a sao l\u01b0u";
        task = CompletableFuture.completedFuture(true);
    }

    record Stamp(long size, FileTime time) {
    }
}

