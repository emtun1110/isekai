/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.TicketType
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.storage.LevelResource
 *  net.minecraftforge.event.server.ServerStartingEvent
 *  net.minecraftforge.event.server.ServerStoppingEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.ArenaCache;
import vn.isekai.Isekai;
import vn.isekai.Island;
import vn.isekai.Keeper;
import vn.isekai.Stage;

@Mod.EventBusSubscriber(modid="isekai")
public final class Warm {
    private static final TicketType<Long> HOLD = TicketType.m_9462_((String)"isekai_ready", Long::compare);
    private static final Map<ServerLevel, List<ChunkPos>> held = new IdentityHashMap<ServerLevel, List<ChunkPos>>();
    private static Object[] template;
    private static boolean making;

    static void seed(Object[] objectArray, int n) {
        if (making) {
            template = objectArray;
        } else if (template != null && objectArray[n] == null) {
            objectArray[n] = template[n];
        }
    }

    private static void hold(ServerLevel serverLevel2, int n, int n2) {
        ChunkPos chunkPos = new ChunkPos(n, n2);
        serverLevel2.m_7726_().m_8387_(HOLD, chunkPos, 0, (Object)0L);
        held.computeIfAbsent(serverLevel2, serverLevel -> new ArrayList()).add(chunkPos);
        serverLevel2.m_6325_(n, n2);
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent serverStoppingEvent) {
        for (Map.Entry<ServerLevel, List<ChunkPos>> entry : held.entrySet()) {
            for (ChunkPos chunkPos : entry.getValue()) {
                entry.getKey().m_7726_().m_8438_(HOLD, chunkPos, 0, (Object)0L);
            }
        }
        held.clear();
        template = null;
        making = false;
    }

    @SubscribeEvent
    public static void ready(ServerStartingEvent serverStartingEvent) {
        if (Boolean.getBoolean("isekai.noWarm")) {
            return;
        }
        MinecraftServer minecraftServer = serverStartingEvent.getServer();
        long l = System.nanoTime();
        Path path = minecraftServer.m_129843_(LevelResource.f_78182_).resolve("dimensions/isekai");
        for (ServerLevel serverLevel : minecraftServer.m_129785_()) {
            long l2;
            String string;
            block29: {
                string = Isekai.dim(serverLevel);
                if (!string.equals("isekai:tower") && !string.equals("isekai:maydao")) continue;
                l2 = System.nanoTime();
                try {
                    int n;
                    if (string.equals("isekai:maydao")) {
                        int n2;
                        boolean bl = Files.notExists(path.resolve("maydao/data/isekai_maydao.dat"), new LinkOption[0]);
                        n = -2;
                        while (n <= 1) {
                            n2 = -2;
                            while (n2 <= 1) {
                                Warm.hold(serverLevel, n, n2);
                                ++n2;
                            }
                            ++n;
                        }
                        n = -1;
                        while (n <= 0) {
                            n2 = 2;
                            while (n2 <= 3) {
                                Warm.hold(serverLevel, n, n2);
                                ++n2;
                            }
                            ++n;
                        }
                        n = Island.prepare(serverLevel) ? 1 : 0;
                        if (bl && n != 0) {
                            serverLevel.m_8643_(null, true, false);
                        }
                        System.out.println("WARM island ready=" + (n != 0) + " first=" + bl);
                        break block29;
                    }
                    Path path2 = path.resolve("tower/region");
                    n = Files.notExists(path2, new LinkOption[0]) ? 1 : 0;
                    if (Files.isDirectory(path2, new LinkOption[0])) {
                        Throwable throwable = null;
                        Object var13_17 = null;
                        try (Stream<Path> stream = Files.list(path2);){
                            n = stream.findAny().isEmpty();
                        }
                        catch (Throwable throwable2) {
                            if (throwable == null) {
                                throwable = throwable2;
                            } else if (throwable != throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                            throw throwable;
                        }
                    }
                    int n3 = 1;
                    while (n3 <= 8) {
                        int n4 = -1;
                        while (n4 <= 0) {
                            int n5 = -1;
                            while (n5 <= 0) {
                                Warm.hold(serverLevel, 8 * n3 + n4, n5);
                                ++n5;
                            }
                            ++n4;
                        }
                        ++n3;
                    }
                    if (n != 0) {
                        ArenaCache arenaCache = new ArenaCache();
                        making = true;
                        try {
                            int n6 = 1;
                            while (n6 <= 8) {
                                Isekai.Room room = new Isekai.Room(n6, new Stage(BigInteger.ONE, false, false), false);
                                if (!arenaCache.prepare(serverLevel, room)) {
                                    throw new IllegalStateException("tower " + n6);
                                }
                                ++n6;
                            }
                        }
                        finally {
                            making = false;
                        }
                        serverLevel.m_8643_(null, true, false);
                    }
                    System.out.println("WARM tower first=" + (n != 0));
                }
                catch (Exception exception) {
                    System.err.println("WARM fallback " + string + " " + String.valueOf(exception));
                    exception.printStackTrace();
                }
            }
            System.out.println("WARM " + string + " ms=" + (System.nanoTime() - l2) / 1000000L);
        }
        System.out.println("WARM total ms=" + (System.nanoTime() - l) / 1000000L);
    }

    static void drain(MinecraftServer minecraftServer) {
        int n = Keeper.age - 1785;
        if (n < 0 || n >= 14 || !Keeper.task.isDone() || minecraftServer.m_129903_() >= 35.0f || minecraftServer.m_6846_().m_11314_().isEmpty()) {
            return;
        }
        for (ServerLevel serverLevel : minecraftServer.m_129785_()) {
            if (n-- != 0) continue;
            serverLevel.m_7726_().m_8419_(false);
            break;
        }
    }
}

