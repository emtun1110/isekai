/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteract
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Archipelago;
import vn.isekai.CloudCast;
import vn.isekai.CloudDay;
import vn.isekai.Cycle;
import vn.isekai.Dawn;
import vn.isekai.Eternal;
import vn.isekai.FairGame;
import vn.isekai.HarborFix;
import vn.isekai.Isekai;
import vn.isekai.MoonBuild;
import vn.isekai.Nova;
import vn.isekai.Port;
import vn.isekai.Realm;
import vn.isekai.Retreat;
import vn.isekai.Saga;

@Mod.EventBusSubscriber(modid="isekai")
public final class MoonFair {
    static final Map<ServerPlayer, FairGame.Round> sessions = new WeakHashMap<ServerPlayer, FairGame.Round>();
    static final Map<ServerPlayer, Integer> location = new WeakHashMap<ServerPlayer, Integer>();
    static final String[] GO = new String[]{"moonwest", "mooneast", "moonnorth", "moonhome", "moonglass", "moonsail"};
    static final String[] KEYS = new String[]{"moonred", "moonyellow", "moonlime", "moonblue"};

    static void link(ServerPlayer serverPlayer) {
        Isekai.btn(serverPlayer, "H\u1ed3 s\u01a1 \u0111\u1ea3o", "md", "H\u1ed9i Tr\u0103ng \u2022 3 tr\u00f2 ch\u01a1i", "moon");
    }

    static boolean here(ServerPlayer serverPlayer) {
        return Retreat.here(serverPlayer) && serverPlayer.m_20186_() >= 280.0 && serverPlayer.m_20186_() <= 317.0 && Math.abs(serverPlayer.m_20185_()) < 57.0 && Math.abs(Port.range(serverPlayer.m_20189_())) < 60.0;
    }

    static boolean live(ServerPlayer serverPlayer) {
        return MoonFair.here(serverPlayer) && Retreat.player(serverPlayer) && serverPlayer.m_6084_() && !serverPlayer.m_20159_();
    }

    static FairGame.Round round(ServerPlayer serverPlayer2) {
        int n = Cycle.day();
        FairGame.Round round = sessions.computeIfAbsent(serverPlayer2, serverPlayer -> new FairGame.Round());
        if (round.day != n) {
            round.reset();
            round.day = n;
            CompoundTag compoundTag = Saga.bag(serverPlayer2);
            if (Realm.get(compoundTag, "festivalDay") < n) {
                Realm.put(compoundTag, "festivalDay", n);
                Realm.put(compoundTag, "stamps", 0);
            }
        }
        return round;
    }

    static long time(ServerPlayer serverPlayer) {
        return serverPlayer.m_284548_().m_46467_();
    }

    static int area(ServerPlayer serverPlayer) {
        return FairGame.zone(serverPlayer.m_20185_(), serverPlayer.m_20189_());
    }

    static boolean close(ServerPlayer serverPlayer, int n, int n2, double d) {
        return Math.abs(serverPlayer.m_20186_() - 286.0) < 2.0 && Math.hypot(serverPlayer.m_20185_() - (double)n - 0.5, serverPlayer.m_20189_() - (double)n2 - 0.5) <= d;
    }

    static void tell(ServerPlayer serverPlayer, String string) {
        serverPlayer.m_5661_((Component)Component.m_237113_((String)string), true);
    }

    static void sound(ServerPlayer serverPlayer, String string, float f) {
        Isekai.cmd(serverPlayer, "playsound minecraft:" + string + " player @s ~ ~ ~ 0.75 " + f);
    }

    static void spark(ServerPlayer serverPlayer, SimpleParticleType simpleParticleType, double d, double d2, double d3, int n, double d4) {
        serverPlayer.m_284548_().m_8624_(serverPlayer, (ParticleOptions)simpleParticleType, false, d, d2, d3, n, d4, 0.23, d4, 0.015);
    }

    static void win(ServerPlayer serverPlayer, int n) {
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        int n2 = Realm.get(compoundTag, "stamps");
        int n3 = FairGame.gift(n2, n);
        MoonFair.sound(serverPlayer, "entity.player.levelup", 1.4f);
        MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, serverPlayer.m_20185_(), 287.0, serverPlayer.m_20189_(), 35, 0.6);
        if (n3 == 0 || Realm.get(compoundTag, "festivalDay") != Cycle.day()) {
            MoonFair.tell(serverPlayer, "\u00a7a\u0110\u00e3 ho\u00e0n th\u00e0nh \u2022 H\u00f4m nay b\u1ea1n \u0111\u00e3 c\u00f3 d\u1ea5u n\u00e0y.");
            return;
        }
        Realm.put(compoundTag, "stamps", n2 |= 1 << n);
        Dawn.give(serverPlayer, n3);
        Nova.relay(serverPlayer, n);
        if (n2 == 7 && Realm.get(compoundTag, "moonPetals") == 0) {
            Realm.put(compoundTag, "moonPetals", 1);
            Realm.put(compoundTag, "moonTrail", 1);
        }
        String string = "\u00a76" + FairGame.AREAS[n] + " \u2022 " + Integer.bitCount(n2) + "/3 d\u1ea5u \u2022 +" + n3 + " m\u1ea3nh";
        MoonFair.tell(serverPlayer, string);
        Realm.msg(serverPlayer, string);
        if (n2 == 7) {
            Realm.msg(serverPlayer, "\u00a7dH\u1ed9i Tr\u0103ng tr\u1ecdn v\u1eb9n! M\u1edf H\u1ed9i Tr\u0103ng \u0111\u1ec3 ch\u1ecdn v\u1ec7t hoa.");
        }
    }

    static void guide(ServerPlayer serverPlayer, int n, FairGame.Round round) {
        if (n == 0) {
            Realm.msg(serverPlayer, "An \u2022 Chu\u1ed9t ph\u1ea3i v\u00e0o 5 n\u1ed1t theo th\u1ee9 t\u1ef1 tr\u00ean 4 kh\u1ed1i m\u00e0u \u1edf Z 1. Sai n\u1ed1t th\u00ec ch\u01a1i l\u1ea1i. " + FairGame.song(round.day, round.notes));
        }
        if (n == 1) {
            Realm.msg(serverPlayer, "Mi\u00ean \u2022 \u0110\u1ee9ng tr\u00ean c\u1ea7u g\u1ed7. Nh\u1ea5p ph\u1ea3i \u0111\u00e8n xanh \u1edf X 38 Z 5. Khi hi\u1ec7n K\u00c9O, nh\u1ea5p l\u1ea7n n\u1eefa. B\u1eaft 3 l\u1ea7n li\u00ean ti\u1ebfp.");
        }
        if (n == 2) {
            Realm.msg(serverPlayer, "T\u00fa \u2022 Gi\u1eabm l\u00ean sao s\u00e1ng \u1edf X 0 Z -25, ch\u1ea1y theo ch\u00f9m s\u00e1ng qua \u0111\u1ee7 5 sao trong 30 gi\u00e2y. H\u01b0\u1edbng d\u1eabn hi\u1ec7n \u1edf thanh nhanh.");
        }
        if (n == 4 || n == 5) {
            Realm.msg(serverPlayer, n == 4 ? "V\u01b0\u1eddn \u00f4 s\u00e1ng \u2022 G\u1eb7p M\u1ed9c t\u1ea1i X -29 Z 40." : "L\u00e1i bu\u1ed3m \u2022 G\u1eb7p Lam Phong t\u1ea1i X 29 Z 40.");
            Isekai.btn(serverPlayer, "Nh\u1eadt tr\u00ecnh", "md", "B\u1eaft \u0111\u1ea7u", n == 4 ? "mdgame2" : "mdgame3");
        }
        if (n == 3) {
            Realm.msg(serverPlayer, "Ba ng\u01b0\u1eddi gi\u1eef h\u1ed9i ch\u1edd \u1edf T\u00e2y, \u0110\u00f4ng v\u00e0 B\u1eafc. Ho\u00e0n th\u00e0nh m\u1ed7i tr\u00f2 nh\u1eadn 1 m\u1ea3nh, \u0111\u1ee7 b\u1ed9 th\u00eam 4 m\u1ea3nh v\u00e0 m\u1edf v\u1ec7t hoa.");
        }
    }

    static void open(ServerPlayer serverPlayer, String string) {
        int n;
        if (!MoonFair.live(serverPlayer)) {
            Realm.msg(serverPlayer, "\u0110\u1ebfn M\u00e2y \u0110\u00e0o \u1edf ch\u1ebf \u0111\u1ed9 Sinh t\u1ed3n, xu\u1ed1ng th\u00fa v\u00e0 \u0111\u1ee9ng tr\u00ean \u0111\u1ea3o.");
            Isekai.btn(serverPlayer, "L\u00ean \u0111\u1ea3o", "dao");
            return;
        }
        FairGame.Round round = MoonFair.round(serverPlayer);
        int n2 = MoonFair.area(serverPlayer);
        CompoundTag compoundTag = Saga.bag(serverPlayer);
        for (n = 0; n < GO.length; ++n) {
            int[] nArray;
            BlockPos blockPos;
            if (!string.equals(GO[n])) continue;
            if (MoonFair.time(serverPlayer) < round.lock || !serverPlayer.m_20096_() || Isekai.val((Player)serverPlayer, "battle") > 0) {
                Realm.msg(serverPlayer, "\u0110\u1ee9ng y\u00ean tr\u00ean n\u1ec1n, \u0111\u1ee3i h\u1ebft giao tranh v\u00e0 ch\u1edd 3 gi\u00e2y gi\u1eefa hai l\u01b0\u1ee3t.");
                return;
            }
            ServerLevel serverLevel = serverPlayer.m_284548_();
            if (!serverLevel.m_46749_(blockPos = new BlockPos((nArray = Archipelago.FERRY[n])[0], 286, nArray[1])) || !Retreat.safe(serverLevel, nArray[0], 286, nArray[1])) {
                Realm.msg(serverPlayer, "B\u1ebfn ch\u01b0a t\u1ea3i xong ho\u1eb7c c\u00f3 v\u1eadt c\u1ea3n. \u0110i theo c\u1ea7u v\u1ec1 ph\u00eda \u0111\u00f3 v\u00e0 th\u1eed l\u1ea1i.");
                return;
            }
            if (Isekai.cmd(serverPlayer, "tp @s " + ((double)nArray[0] + 0.5) + " 286 " + ((double)nArray[1] + 0.5) + (n == 4 ? " 75 0" : (n == 5 ? " -75 0" : " 180 0"))) > 0) {
                CloudDay.games.remove(serverPlayer);
                round.reset();
                round.lock = MoonFair.time(serverPlayer) + 60L;
                MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 1.2f);
                MoonFair.guide(serverPlayer, n, round);
            }
            return;
        }
        for (n = 0; n < 4; ++n) {
            if (!string.equals(KEYS[n])) continue;
            MoonFair.play(serverPlayer, n);
            return;
        }
        if (string.equals("moonfish")) {
            MoonFair.play(serverPlayer, 4);
            return;
        }
        if (string.equals("moontrail") && Realm.get(compoundTag, "moonPetals") > 0) {
            Realm.put(compoundTag, "moonTrail", Realm.get(compoundTag, "moonTrail") == 1 ? 0 : 1);
        }
        if (string.equals("moonlight") && Realm.get(compoundTag, "foxes") == 7) {
            Realm.put(compoundTag, "moonTrail", Realm.get(compoundTag, "moonTrail") == 2 ? 0 : 2);
        }
        n = Realm.get(compoundTag, "stamps");
        Realm.msg(serverPlayer, "\u00a7dH\u1ed9i Tr\u0103ng \u2022 " + Integer.bitCount(n) + "/3 d\u1ea5u \u2022 L\u00e0m m\u1edbi m\u1ed7i ng\u00e0y");
        MoonFair.guide(serverPlayer, n2, round);
        Realm.msg(serverPlayer, "\u00a76T\u01b0\u1ee3ng c\u00e1o " + Integer.bitCount(Realm.get(compoundTag, "foxes") & 7) + "/3 \u2022 T\u00ecm \u1edf hai g\u00f3c c\u1ea7u ph\u00eda nam v\u00e0 ph\u00eda sau ch\u1ee3. Nh\u1ea5p m\u0169i \u0111en.");
        Realm.msg(serverPlayer, "\u00a77K\u1ef7 l\u1ee5c ch\u1ea1y sao " + (String)(Realm.get(compoundTag, "starBest") == 0 ? "\u2014" : (double)Realm.get(compoundTag, "starBest") / 20.0 + " gi\u00e2y"));
        for (int i = 0; i < 3; ++i) {
            Isekai.btn(serverPlayer, ((n & 1 << i) != 0 ? "\u2713 " : "") + (new String[]{"T\u00e2y \u2022 Chu\u00f4ng Gi\u00f3", "\u0110\u00f4ng \u2022 H\u1ed3 L\u01b0u Ly", "B\u1eafc \u2022 \u0110i\u1ec7n Nguy\u1ec7t"})[i], GO[i]);
        }
        Isekai.btn(serverPlayer, "Nh\u00e0 k\u00ednh \u2022 M\u1ed9c", GO[4], "B\u1ebfn bu\u1ed3m \u2022 Lam Phong", GO[5], "Nh\u1eadt tr\u00ecnh", "md");
        Isekai.btn(serverPlayer, "V\u1ec1 qu\u00e1n Yui", GO[3], "\u0110\u1ea3o M\u00e2y \u0110\u00e0o", "maydao");
        if (Realm.get(compoundTag, "foxes") == 7) {
            Isekai.btn(serverPlayer, Realm.get(compoundTag, "moonTrail") == 2 ? "T\u1eaft \u0111om \u0111\u00f3m" : "B\u1eadt \u0111om \u0111\u00f3m", "moonlight");
        }
        if (Realm.get(compoundTag, "moonPetals") > 0) {
            Isekai.btn(serverPlayer, Realm.get(compoundTag, "moonTrail") == 1 ? "T\u1eaft v\u1ec7t hoa" : "B\u1eadt v\u1ec7t hoa", "moontrail");
        }
    }

    static void play(ServerPlayer serverPlayer, int n) {
        if (!MoonFair.live(serverPlayer)) {
            return;
        }
        FairGame.Round round = MoonFair.round(serverPlayer);
        long l = MoonFair.time(serverPlayer);
        if (n < 4) {
            if (!MoonFair.close(serverPlayer, -38, 2, 5.0)) {
                return;
            }
            MoonFair.sound(serverPlayer, "block.note_block.bell", (new float[]{0.7f, 0.9f, 1.05f, 1.4f})[n]);
            MoonFair.spark(serverPlayer, ParticleTypes.f_123758_, (double)Archipelago.BX[n] + 0.5, 289.4, 1.5, 3, 0.08);
            if (round.bell(round.day, n)) {
                MoonFair.win(serverPlayer, 0);
            } else {
                MoonFair.tell(serverPlayer, (round.notes == 0 ? "\u00a7cSai n\u1ed1t! " : "") + FairGame.song(round.day, round.notes));
            }
        } else {
            if (!MoonFair.close(serverPlayer, 38, 5, 4.8)) {
                return;
            }
            if (round.bite != 0L) {
                if (!round.hit(l)) {
                    round.reel(l);
                    MoonFair.tell(serverPlayer, "\u00a7cC\u00e1 tu\u1ed9t r\u1ed3i! Nh\u1ea5p \u0111\u1ec3 th\u1ea3 l\u1ea1i.");
                    MoonFair.sound(serverPlayer, "block.note_block.bass", 0.7f);
                    return;
                }
                if (round.reel(l)) {
                    MoonFair.win(serverPlayer, 1);
                    return;
                }
                MoonFair.sound(serverPlayer, "entity.fishing_bobber.retrieve", 1.45f);
            }
            round.bite = l + 36L + (long)ThreadLocalRandom.current().nextInt(45);
            MoonFair.tell(serverPlayer, "\u00a7b" + round.fish + "/3 \u2022 \u0110\u1ee3i c\u00e1 c\u1eafn\u2026");
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void click(PlayerInteractEvent.RightClickBlock rightClickBlock) {
        int n;
        int n2;
        int n3;
        ServerPlayer serverPlayer;
        Player player = rightClickBlock.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = rightClickBlock.getPos();
        int n4 = player.m_123341_();
        if (HarborFix.block(serverPlayer, n4, n3 = player.m_123342_(), n2 = player.m_123343_())) {
            rightClickBlock.setCanceled(true);
            rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
            if (rightClickBlock.getHand() == InteractionHand.MAIN_HAND) {
                HarborFix.touch(serverPlayer, n4, n3, n2);
            }
            return;
        }
        for (n = 0; n < 3; ++n) {
            if (n4 != Archipelago.FOX[n][0] || n2 != Archipelago.FOX[n][1] - 2 || n3 != 288) continue;
            rightClickBlock.setCanceled(true);
            rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
            if (rightClickBlock.getHand() != InteractionHand.MAIN_HAND || !MoonFair.live(serverPlayer) || !MoonFair.close(serverPlayer, n4, n2, 5.0)) {
                return;
            }
            CompoundTag compoundTag = Saga.bag(serverPlayer);
            int n5 = Realm.get(compoundTag, "foxes");
            int n6 = n5 | 1 << n;
            if (n6 == n5) {
                MoonFair.tell(serverPlayer, "\u00a77B\u1ea1n \u0111\u00e3 g\u1eb7p c\u00e1o n\u00e0y.");
                return;
            }
            Realm.put(compoundTag, "foxes", n6);
            MoonFair.sound(serverPlayer, "entity.fox.ambient", 1.15f);
            if (n6 == 7) {
                Realm.put(compoundTag, "moonTrail", 2);
                MoonFair.tell(serverPlayer, "\u00a76\u0110\u1ee7 3 c\u00e1o! \u0110\u00e3 b\u1eadt v\u1ec7t \u0111om \u0111\u00f3m.");
            } else {
                MoonFair.tell(serverPlayer, "\u00a7eT\u01b0\u1ee3ng c\u00e1o " + Integer.bitCount(n6) + "/3 \u2022 T\u00ecm ti\u1ebfp \u1edf ph\u00eda nam.");
            }
            return;
        }
        n = -1;
        if (n3 == 287 && n2 == 1) {
            for (int i = 0; i < 4; ++i) {
                if (n4 != Archipelago.BX[i]) continue;
                n = i;
            }
        }
        if (n4 == 38 && n2 == 5 && n3 == 286) {
            n = 4;
        }
        if (n < 0) {
            return;
        }
        rightClickBlock.setCanceled(true);
        rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
        if (rightClickBlock.getHand() == InteractionHand.MAIN_HAND) {
            MoonFair.play(serverPlayer, n);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void talk(PlayerInteractEvent.EntityInteract entityInteract) {
        ServerPlayer serverPlayer;
        Player player = entityInteract.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        int n = CloudCast.index(entityInteract.getTarget().m_19880_());
        if (n < 0) {
            return;
        }
        entityInteract.setCanceled(true);
        entityInteract.setCancellationResult(InteractionResult.SUCCESS);
        if (entityInteract.getHand() != InteractionHand.MAIN_HAND || !MoonFair.live(serverPlayer) || !CloudCast.near(serverPlayer, n) || Eternal.held(serverPlayer)) {
            return;
        }
        CloudDay.visit(serverPlayer, n);
        if (n == 3) {
            Retreat.letters(serverPlayer, false);
        } else if (n < 3) {
            Retreat.show(serverPlayer, (new int[]{2, 1, 0})[n]);
        } else if (n < 7) {
            MoonFair.guide(serverPlayer, n - 4, MoonFair.round(serverPlayer));
        } else if (n == 7) {
            Isekai.btn(serverPlayer, "Tr\u00e0 hoa m\u1ed7i ng\u00e0y", "tramay", "Ch\u1ee3 ng\u01b0\u1eddi ch\u01a1i", "fair", "\u0110\u01a1n h\u00e0ng", "song");
        }
        MoonFair.link(serverPlayer);
    }

    static void pulse(ServerPlayer serverPlayer, long l) {
        int n;
        if (!MoonFair.here(serverPlayer)) {
            CloudDay.lights.remove(serverPlayer);
            CloudDay.games.remove(serverPlayer);
            sessions.remove(serverPlayer);
            location.remove(serverPlayer);
            return;
        }
        MoonBuild.build(serverPlayer, l);
        if (l % 20L == 0L) {
            CloudCast.ensure(serverPlayer, l);
        }
        if (!MoonFair.live(serverPlayer) || l % 4L != 0L) {
            return;
        }
        CloudDay.tick(serverPlayer, l);
        FairGame.Round round = MoonFair.round(serverPlayer);
        int n2 = MoonFair.area(serverPlayer);
        Integer n3 = location.put(serverPlayer, n2);
        if (n3 == null || n3 != n2) {
            round.reset();
            MoonFair.tell(serverPlayer, "\u00a7e" + FairGame.AREAS[n2] + " \u2022 \u00a7f/hoi moon");
            if (n2 != 3) {
                MoonFair.guide(serverPlayer, n2, round);
            } else if (n3 == null) {
                Realm.msg(serverPlayer, "\u00a7dH\u1ed9i Tr\u0103ng \u0111\u00e3 m\u1edf tr\u00ean M\u00e2y \u0110\u00e0o. Ch\u1ecdn b\u1ebfn trong b\u1ea3ng h\u1ed9i ho\u1eb7c \u0111i theo c\u1ea7u \u0111\u00e8n.");
                MoonFair.link(serverPlayer);
            }
        }
        if (l % 8L == 0L && Saga.num(serverPlayer, "moonTrail") > 0) {
            MoonFair.spark(serverPlayer, Saga.num(serverPlayer, "moonTrail") == 2 ? ParticleTypes.f_175827_ : ParticleTypes.f_276452_, serverPlayer.m_20185_(), serverPlayer.m_20186_() + 0.9, serverPlayer.m_20189_(), 2, 0.25);
        }
        if (n2 == 0 && l % 24L == 0L && MoonFair.close(serverPlayer, -38, 2, 6.0)) {
            int n4 = FairGame.note(round.day, round.notes);
            MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)Archipelago.BX[n4] + 0.5, 288.5, 1.5, 4, 0.18);
            MoonFair.tell(serverPlayer, "\u00a76Chu\u00f4ng \u2022 " + FairGame.song(round.day, round.notes));
        }
        if (n2 == 1 && round.bite > 0L) {
            if (!MoonFair.close(serverPlayer, 38, 5, 5.0)) {
                round.fish = 0;
                round.bite = 0L;
                return;
            }
            if (round.waiting(l)) {
                if (l % 16L == 0L) {
                    MoonFair.tell(serverPlayer, "\u00a7b" + round.fish + "/3 \u2022 Ch\u1edd c\u00e1\u2026");
                }
            } else if (round.hit(l)) {
                if (l - round.bite < 4L) {
                    MoonFair.sound(serverPlayer, "entity.fishing_bobber.splash", 1.3f);
                }
                MoonFair.tell(serverPlayer, "\u00a7e\u00a7lK\u00c9O! \u00a7fNh\u1ea5p ph\u1ea3i \u0111\u00e8n xanh");
                MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, 38.5, 287.0, 5.5, 6, 0.25);
            } else {
                round.bite = 0L;
                round.fish = 0;
                MoonFair.tell(serverPlayer, "\u00a7cC\u00e1 \u0111\u00e3 b\u01a1i m\u1ea5t. Th\u1eed l\u1ea1i nh\u00e9!");
            }
        }
        if (n2 == 2) {
            if (round.step > 0 && l - round.start > 600L) {
                round.step = 0;
                MoonFair.tell(serverPlayer, "\u00a7cH\u1ebft gi\u1edd \u2022 Tr\u1edf l\u1ea1i sao \u0111\u1ea7u.");
            }
            int[] nArray = Archipelago.STARS[round.step];
            MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)nArray[0] + 0.5, 286.7, (double)nArray[1] + 0.5, 8, 0.28);
            if (serverPlayer.m_20096_() && MoonFair.close(serverPlayer, nArray[0], nArray[1], 1.25)) {
                if (round.run(round.step, l)) {
                    CompoundTag compoundTag = Saga.bag(serverPlayer);
                    n = (int)(l - round.start);
                    if (Realm.get(compoundTag, "starBest") == 0 || n < Realm.get(compoundTag, "starBest")) {
                        Realm.put(compoundTag, "starBest", n);
                    }
                    Realm.msg(serverPlayer, "\u00a7e\u0110\u01b0\u1eddng sao \u2022 " + (double)n / 20.0 + " gi\u00e2y");
                    MoonFair.win(serverPlayer, 2);
                } else {
                    MoonFair.sound(serverPlayer, "block.note_block.chime", 0.7f + 0.2f * (float)round.step);
                }
            } else if (l % 12L == 0L && round.step > 0) {
                MoonFair.tell(serverPlayer, "\u00a7e" + round.step + "/5 \u2022 X " + nArray[0] + " Z " + nArray[1] + " \u2022 " + (30L - (l - round.start) / 20L) + "s");
            }
        }
        if (l % 16L == 0L && serverPlayer.m_284548_().m_46462_()) {
            double d = (double)l * 0.035;
            for (n = 0; n < 4; ++n) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_175834_, serverPlayer.m_20185_() + 6.0 * Math.sin(d + (double)n * 1.6), 288.0 + Math.cos(d * 2.0 + (double)n), serverPlayer.m_20189_() + 6.0 * Math.cos(d + (double)n * 1.6), 2, 0.55);
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent playerTickEvent) {
        Player player;
        if (playerTickEvent.phase == TickEvent.Phase.END && (player = playerTickEvent.player) instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            MoonFair.pulse(serverPlayer, MoonFair.time(serverPlayer));
        }
    }

    @SubscribeEvent
    public static void end(ServerStoppedEvent serverStoppedEvent) {
        Arrays.fill(CloudCast.next, 0L);
        CloudDay.lights.clear();
        CloudDay.games.clear();
        sessions.clear();
        location.clear();
        MoonBuild.reset();
    }
}

