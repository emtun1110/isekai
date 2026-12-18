/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Chimes;
import vn.isekai.CloudDay;
import vn.isekai.Cycle;
import vn.isekai.Isekai;
import vn.isekai.MoonFair;
import vn.isekai.Realm;
import vn.isekai.Saga;

@Mod.EventBusSubscriber(modid="isekai")
public final class Carnival {
    static final String[] dyes = new String[]{"\u00a7dH\u1ed3ng", "\u00a7eV\u00e0ng", "\u00a73Lam", "\u00a7aL\u1ee5c", "\u00a75T\u00edm", "\u00a76Cam", "\u00a79Xanh", "\u00a7c\u0110\u1ecf", "\u00a7fTr\u1eafng"};
    static final String[] row = new String[]{"B\u1eafc", "Gi\u1eefa", "Nam"};
    static final String[] col = new String[]{"T\u00e2y", "Gi\u1eefa", "\u0110\u00f4ng"};
    static final int[][] loc = new int[][]{{38, 7}, {-38, 5}, {0, -29}, {-25, 39}, {25, 39}, {27, 20}, {-27, 20}, {40, -31}};
    static final String[] place = new String[]{"H\u1ed3 L\u01b0u Ly", "B\u1ebfn t\u00e2y", "\u0110\u00e0i ph\u00eda b\u1eafc", "Nh\u00e0 k\u00ednh", "B\u1ebfn bu\u1ed3m", "\u0110\u00e0i Sao", "L\u1ea7u Hoa", "\u0110\u1ea3o Chu\u00f4ng"};
    static final String[] relic = new String[]{"V\u1ecf \u1ed1c h\u00e1t", "H\u1ed5 ph\u00e1ch m\u00e2y", "\u0110\u1ecba b\u00e0n sao", "Th\u01b0 trong chai", "L\u00f4ng ph\u01b0\u1ee3ng", "V\u1ea3y r\u1ed3ng"};
    static final String[] scene = new String[]{"\u0110\u00e0n c\u00e1 voi bay", "R\u1ea1n san h\u00f4 tr\u1eddi", "Th\u01b0 vi\u1ec7n b\u1ecf qu\u00ean", "C\u1ed5ng s\u1ea5m", "\u0110\u1ed3i c\u1ed1i xay", "T\u1ed5 chim l\u1eeda"};
    static final String[] style = new String[]{"T\u1eaft", "M\u01b0a sao", "C\u00e1nh b\u01b0\u1edbm", "V\u00f2ng nh\u1eadt th\u1ef1c", "Ng\u00e2n h\u00e0"};
    static final Map<ServerPlayer, Beat> playing = new WeakHashMap<ServerPlayer, Beat>();

    static int tile(int n, int n2) {
        Random random = new Random(n);
        int n3 = random.nextInt(9);
        for (int i = 0; i < n2; ++i) {
            n3 = (n3 + 1 + random.nextInt(8)) % 9;
        }
        return n3;
    }

    static int dx(int n) {
        return -40 + (n % 3 - 1) * 4;
    }

    static int dz(int n) {
        return -33 + (n / 3 - 1) * 4;
    }

    static boolean on(ServerPlayer serverPlayer, int n) {
        return Math.abs(serverPlayer.m_20185_() - (double)Carnival.dx(n) - 0.5) < 1.51 && Math.abs(serverPlayer.m_20189_() - (double)Carnival.dz(n) - 0.5) < 1.51 && Math.abs(serverPlayer.m_20186_() - 286.0) < 0.6;
    }

    static int count(CompoundTag compoundTag) {
        return Integer.bitCount(Realm.get(compoundTag, "funBadges") & 7);
    }

    static int unlocked(CompoundTag compoundTag) {
        return Carnival.count(compoundTag) == 3 && Integer.bitCount(Realm.get(compoundTag, "funRelic") & 0x3F) == 6 ? 4 : Carnival.count(compoundTag);
    }

    static void reward(ServerPlayer serverPlayer, CompoundTag compoundTag, int n) {
        int n2 = Cycle.day();
        String string = "funPaid" + n;
        Realm.put(compoundTag, "funBadges", Realm.get(compoundTag, "funBadges") | 1 << n);
        if (Realm.get(compoundTag, string) < n2) {
            Realm.put(compoundTag, string, n2);
            Saga.inc(compoundTag, "petal", 2);
            Realm.msg(serverPlayer, "\u00a76+2 c\u00e1nh \u0111\u00e0o \u2022 M\u1edf H\u1ed9i Gi\u00f3 \u0111\u1ec3 ch\u1ecdn hi\u1ec7u \u1ee9ng.");
        }
        MoonFair.sound(serverPlayer, "entity.player.levelup", 1.3f);
        MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, serverPlayer.m_20185_(), 287.0, serverPlayer.m_20189_(), 30, 0.6);
    }

    static void join(ServerPlayer serverPlayer) {
        long l = MoonFair.time(serverPlayer);
        Beat beat = playing.get(serverPlayer);
        if (beat != null && l <= beat.end()) {
            return;
        }
        Beat beat2 = new Beat(l, new Random().nextInt());
        for (Map.Entry<ServerPlayer, Beat> entry : playing.entrySet()) {
            Beat beat3 = entry.getValue();
            ServerPlayer serverPlayer2 = entry.getKey();
            if (serverPlayer2 == null || serverPlayer2.m_284548_() != serverPlayer.m_284548_() || l > beat3.start - 20L || beat3.start > l + 120L || !MoonFair.close(serverPlayer2, -40, -33, 12.0)) continue;
            beat2.start = beat3.start;
            beat2.seed = beat3.seed;
            break;
        }
        playing.put(serverPlayer, beat2);
        MoonFair.sound(serverPlayer, "block.note_block.pling", 1.0f);
        Realm.msg(serverPlayer, "\u00a7bRa gi\u1eefa s\u00e0n. \u0110\u1ee9ng trong \u00f4 s\u00e1ng l\u00fac h\u1ebft gi\u1edd, \u0111\u00fang 5/8 nh\u1ecbp \u0111\u1ec3 th\u1eafng.");
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void click(PlayerInteractEvent.RightClickBlock rightClickBlock) {
        ServerPlayer serverPlayer;
        Player player = rightClickBlock.getEntity();
        if (!(player instanceof ServerPlayer) || !MoonFair.here(serverPlayer = (ServerPlayer)player)) {
            return;
        }
        player = rightClickBlock.getPos();
        int n = player.m_123342_();
        int n2 = player.m_123343_();
        if (player.m_123341_() != -40 || n2 != -25 && n2 != -43 || n != 286 && n != 287) {
            return;
        }
        if (!Chimes.match(serverPlayer, new BlockPos(-40, 287, n2), n2 == -25 ? "emerald_block" : "ochre_froglight")) {
            return;
        }
        rightClickBlock.setCanceled(true);
        rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);
        if (rightClickBlock.getHand() != InteractionHand.MAIN_HAND || !CloudDay.active(serverPlayer) || !MoonFair.close(serverPlayer, -40, n2, 5.0)) {
            return;
        }
        if (n2 == -25) {
            Carnival.join(serverPlayer);
        } else {
            CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
            if (Realm.get(compoundTag, "flyFuel") <= 0) {
                Carnival.depart(compoundTag);
            }
            MoonFair.tell(serverPlayer, "\u00a76\u0110\u00e3 l\u00ean gi\u1ecf \u2022 /hoi md \u2192 H\u1ed9i Gi\u00f3 \u2192 Bay");
            Realm.msg(serverPlayer, "Ch\u1ecdn \u0111\u01b0\u1eddng bay trong H\u1ed9i Gi\u00f3.");
        }
    }

    static void dance(ServerPlayer serverPlayer, Beat beat, long l) {
        if (!CloudDay.active(serverPlayer) || !MoonFair.close(serverPlayer, -40, -33, 13.0) || l > beat.end() + 10L) {
            playing.remove(serverPlayer);
            return;
        }
        int n = beat.target();
        long l2 = beat.end() - l;
        if (l < beat.start) {
            if (l % 10L == 0L) {
                MoonFair.tell(serverPlayer, "\u00a76Ra gi\u1eefa s\u00e0n \u2022 " + (beat.start - l + 19L) / 20L + "s \u2022 B\u1ea1n b\u00e8 c\u00f9ng nh\u1ea5p tr\u1ee5 \u0111\u1ec3 v\u00e0o");
            }
            return;
        }
        if (l2 > 0L) {
            if (l % 4L == 0L) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)Carnival.dx(n) + 0.5, 286.65, (double)Carnival.dz(n) + 0.5, 12, 0.57);
                MoonFair.spark(serverPlayer, ParticleTypes.f_175834_, (double)Carnival.dx(n) + 0.5, 287.6, (double)Carnival.dz(n) + 0.5, 5, 0.28);
                int n2 = (int)Math.ceil((double)Carnival.dx(n) + 0.5 - serverPlayer.m_20185_() - 0.5);
                int n3 = (int)Math.ceil((double)Carnival.dz(n) + 0.5 - serverPlayer.m_20189_() - 0.5);
                String string = Carnival.on(serverPlayer, n) ? "\u00a7aGI\u1eee" : "\u00a7f" + (n2 < 0 ? "T\u00e2y " : (n2 > 0 ? "\u0110\u00f4ng " : "")) + (n3 < 0 ? "B\u1eafc" : (n3 > 0 ? "Nam" : ""));
                MoonFair.tell(serverPlayer, "\u00a7f" + (beat.n + 1) + "/8 " + dyes[n] + " \u00a7f" + Carnival.dx(n) + ", " + Carnival.dz(n) + " \u2022 " + string + " \u00a7e" + (l2 + 19L) / 20L + "s \u00a7b\u2713" + beat.score);
            }
            return;
        }
        boolean bl = Carnival.on(serverPlayer, n);
        if (bl) {
            ++beat.score;
            beat.best = Math.max(beat.best, ++beat.streak);
        } else {
            beat.streak = 0;
        }
        if (!bl && beat.assist == 0) {
            for (Map.Entry<ServerPlayer, Beat> object : playing.entrySet()) {
                ServerPlayer serverPlayer2 = object.getKey();
                Beat beat2 = object.getValue();
                if (serverPlayer2 == null || serverPlayer2 == serverPlayer || beat2.start != beat.start || beat2.seed != beat.seed || serverPlayer.m_284548_() != serverPlayer2.m_284548_() || !CloudDay.active(serverPlayer2) || !Carnival.on(serverPlayer2, n)) continue;
                ++beat.score;
                beat.assist = 1;
                Realm.msg(serverPlayer, "\u00a7b\u0110\u1ed3ng \u0111\u1ed9i c\u1ee9u m\u1ed9t nh\u1ecbp!");
                break;
            }
        }
        MoonFair.sound(serverPlayer, bl ? "block.note_block.bell" : "block.note_block.bass", bl ? 1.0f + 0.07f * (float)beat.n : 0.7f);
        if (++beat.n == 8) {
            playing.remove(serverPlayer);
            CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
            Realm.put(compoundTag, "funBest", Math.max(beat.score, Realm.get(compoundTag, "funBest")));
            if (beat.score >= 5) {
                Carnival.reward(serverPlayer, compoundTag, 0);
            }
            String string = (beat.score >= 5 ? "\u00a7aTh\u1eafng" : "\u00a7eTh\u1eed l\u1ea1i") + " \u2022 " + beat.score + "/8 \u2022 Chu\u1ed7i " + beat.best + " \u2022 K\u1ef7 l\u1ee5c " + Realm.get(compoundTag, "funBest");
            MoonFair.tell(serverPlayer, string);
            Realm.msg(serverPlayer, string);
        }
    }

    static int spot(int n, int n2) {
        return Math.floorMod(n * 3 + n2 * ((n & 1) == 0 ? 3 : 5), 8);
    }

    static void hunt(ServerPlayer serverPlayer, CompoundTag compoundTag, long l) {
        int n = Cycle.day();
        int n2 = Realm.get(compoundTag, "fireIndex");
        if (n2 >= 3 || Realm.get(compoundTag, "fireDate") != n || !CloudDay.active(serverPlayer)) {
            return;
        }
        int n3 = Carnival.spot(n, n2);
        int[] nArray = loc[n3];
        double d = Math.hypot(serverPlayer.m_20185_() - (double)nArray[0] - 0.5, serverPlayer.m_20189_() - (double)nArray[1] - 0.5);
        if (d <= 25.0) {
            double d2 = (double)l * 0.095;
            MoonFair.spark(serverPlayer, ParticleTypes.f_175827_, (double)nArray[0] + 0.5 + 0.8 * Math.sin(d2), 287.25 + 0.4 * Math.cos(d2), (double)nArray[1] + 0.5 + 0.8 * Math.cos(d2), 6, 0.12);
            MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, (double)nArray[0] + 0.5, 286.4, (double)nArray[1] + 0.5, 4, 0.2);
        }
        if (MoonFair.close(serverPlayer, nArray[0], nArray[1], 1.8)) {
            Realm.put(compoundTag, "fireIndex", ++n2);
            MoonFair.sound(serverPlayer, "entity.experience_orb.pickup", 1.4f);
            if (n2 == 3) {
                Carnival.reward(serverPlayer, compoundTag, 2);
                MoonFair.tell(serverPlayer, "\u00a7a\u0110\u00e3 \u0111\u01b0a c\u1ea3 ba \u0111om \u0111\u00f3m v\u1ec1 nh\u00e0!");
                return;
            }
            n3 = Carnival.spot(n, n2);
            nArray = loc[n3];
            Realm.msg(serverPlayer, "\u00a7eTi\u1ebfp theo \u2022 " + place[n3] + " (" + nArray[0] + ", " + nArray[1] + ")");
        }
        if (l % 40L == 0L) {
            MoonFair.tell(serverPlayer, "\u00a7e\u0110om \u0111\u00f3m " + n2 + "/3 \u2022 " + place[n3] + " (" + nArray[0] + ", " + nArray[1] + ")");
        }
    }

    static void depart(CompoundTag compoundTag) {
        Realm.put(compoundTag, "flyFuel", 6);
        Realm.put(compoundTag, "flyHull", 3);
        Realm.put(compoundTag, "flyLoot", 0);
        Realm.put(compoundTag, "flyFind", 0);
        Realm.put(compoundTag, "flyStep", 0);
        Realm.put(compoundTag, "flyMap", new Random().nextInt(999999));
    }

    static int at(CompoundTag compoundTag) {
        return Math.floorMod(Realm.get(compoundTag, "flyMap") + Realm.get(compoundTag, "flyStep") * 5, 6);
    }

    static int odds(int n) {
        return (new int[]{20, 35, 45, 60, 25, 50})[n];
    }

    static void flight(ServerPlayer serverPlayer, CompoundTag compoundTag, String string) {
        if (!MoonFair.close(serverPlayer, -40, -43, 6.0)) {
            Realm.msg(serverPlayer, "T\u1edbi gi\u1ecf khinh kh\u00ed c\u1ea7u \u1edf \u221240, \u221243. Nh\u1ea5p \u0111\u00e8n v\u00e0ng \u0111\u1ec3 kh\u1edfi h\u00e0nh.");
            Isekai.btn(serverPlayer, "H\u1ed9i Gi\u00f3", "mdfun");
            return;
        }
        if (Realm.get(compoundTag, "flyFuel") <= 0) {
            Realm.msg(serverPlayer, "Nh\u1ea5p \u0111\u00e8n v\u00e0ng trong gi\u1ecf \u0111\u1ec3 b\u1eaft \u0111\u1ea7u chuy\u1ebfn m\u1edbi.");
            Isekai.btn(serverPlayer, "H\u1ed9i Gi\u00f3", "mdfun");
            return;
        }
        int n = Carnival.at(compoundTag);
        int n2 = Realm.get(compoundTag, "flyFuel");
        int n3 = Realm.get(compoundTag, "flyHull");
        int n4 = Realm.get(compoundTag, "flyLoot");
        int n5 = Realm.get(compoundTag, "flyFind");
        int n6 = Realm.get(compoundTag, "flyStep");
        String string2 = "mdfly" + Realm.get(compoundTag, "flyMap") + "x" + n6;
        if (string.equals(string2 + "a") || string.equals(string2 + "b") || string.equals(string2 + "c") || string.equals(string2 + "d")) {
            boolean bl = string.endsWith("d");
            if (!bl) {
                --n2;
                ++n6;
                if (string.endsWith("a")) {
                    ++n4;
                    Realm.msg(serverPlayer, "Gi\u00f3 thu\u1eadn \u2022 Nh\u1eb7t \u0111\u01b0\u1ee3c 1 tinh th\u1ec3.");
                }
                if (string.endsWith("b")) {
                    if (new Random().nextInt(100) < Carnival.odds(n)) {
                        --n3;
                        Realm.msg(serverPlayer, "\u00a7cG\u1eb7p b\u00e3o \u2022 M\u1ea5t 1 \u0111\u1ed9 b\u1ec1n.");
                        MoonFair.sound(serverPlayer, "block.anvil.land", 0.85f);
                    } else {
                        n4 += 3;
                        n5 |= 1 << n;
                        Realm.msg(serverPlayer, "\u00a7b+3 tinh th\u1ec3 \u2022 " + relic[n]);
                        MoonFair.sound(serverPlayer, "block.amethyst_block.chime", 1.1f);
                    }
                }
                if (string.endsWith("c")) {
                    n3 = Math.min(3, n3 + 1);
                    Realm.msg(serverPlayer, "\u0110\u00e3 v\u00e1 kh\u00ed c\u1ea7u.");
                }
            }
            Realm.put(compoundTag, "flyStep", n6);
            Realm.put(compoundTag, "flyHull", n3);
            Realm.put(compoundTag, "flyFuel", bl ? 0 : n2);
            Realm.put(compoundTag, "flyLoot", n4);
            Realm.put(compoundTag, "flyFind", n5);
            if (n3 <= 0 || n2 == 0 || bl) {
                Realm.put(compoundTag, "flyFuel", 0);
                if (n3 <= 0) {
                    Realm.msg(serverPlayer, "\u00a7cH\u1ea1 c\u00e1nh kh\u1ea9n c\u1ea5p. M\u1ea5t h\u00e0ng chuy\u1ebfn n\u00e0y. \u0110\u1ed3 c\u00e1 nh\u00e2n v\u1eabn an to\u00e0n.");
                } else {
                    Realm.put(compoundTag, "funRelic", Realm.get(compoundTag, "funRelic") | n5);
                    Realm.put(compoundTag, "funSky", Math.max(Realm.get(compoundTag, "funSky"), n4));
                    Realm.msg(serverPlayer, "\u00a76V\u1ec1 b\u1ebfn \u2022 " + n4 + " tinh th\u1ec3 \u2022 \u0110\u00e3 l\u01b0u c\u1ed5 v\u1eadt.");
                    if (n4 >= 8) {
                        Carnival.reward(serverPlayer, compoundTag, 1);
                    } else {
                        Realm.msg(serverPlayer, "C\u1ea7n 8 tinh th\u1ec3 trong m\u1ed9t chuy\u1ebfn \u0111\u1ec3 nh\u1eadn huy hi\u1ec7u.");
                    }
                }
                Isekai.btn(serverPlayer, "B\u1ed9 s\u01b0u t\u1eadp", "mdalbum", "H\u1ed9i Gi\u00f3", "mdfun");
                return;
            }
            n = Carnival.at(compoundTag);
            string2 = "mdfly" + Realm.get(compoundTag, "flyMap") + "x" + n6;
        }
        Realm.msg(serverPlayer, scene[n] + " \u2022 " + relic[n] + " \u2022 B\u00e3o " + Carnival.odds(n) + "%");
        Realm.msg(serverPlayer, "Nhi\u00ean li\u1ec7u " + n2 + " \u2022 B\u1ec1n " + n3 + "/3 \u2022 Tinh th\u1ec3 " + n4 + "/8");
        Realm.msg(serverPlayer, "M\u1ed7i l\u01b0\u1ee3t t\u1ed1n 1 nhi\u00ean li\u1ec7u. H\u1ebft nhi\u00ean li\u1ec7u t\u1ef1 v\u1ec1. B\u1ec1n 0 m\u1ea5t h\u00e0ng.");
        Isekai.btn(serverPlayer, "\u0110i v\u00f2ng +1", string2 + "a", "Kh\u00e1m ph\u00e1 +3 ho\u1eb7c h\u1ecfng", string2 + "b");
        if (n3 < 3) {
            Isekai.btn(serverPlayer, "V\u00e1 kh\u00ed c\u1ea7u +1", string2 + "c");
        }
        Isekai.btn(serverPlayer, "V\u1ec1 b\u1ebfn gi\u1eef h\u00e0ng", string2 + "d", "H\u1ed9i Gi\u00f3", "mdfun");
    }

    static boolean menu(ServerPlayer serverPlayer, String string, CompoundTag compoundTag) {
        int n = Cycle.day();
        if (string.startsWith("mdfly")) {
            Carnival.flight(serverPlayer, compoundTag, string);
            return true;
        }
        if (string.equals("mdalbum") || string.equals("mdwear")) {
            int n2 = Carnival.unlocked(compoundTag);
            if (string.equals("mdwear")) {
                Realm.put(compoundTag, "funWear", (Realm.get(compoundTag, "funWear") + 1) % (1 + n2));
            }
            Realm.msg(serverPlayer, "Huy hi\u1ec7u " + Carnival.count(compoundTag) + "/3 \u2022 M\u1ed7i tr\u00f2 th\u1eafng m\u1edf 1 ki\u1ec3u. \u0110\u1ee7 b\u1ed9 m\u1edf Ng\u00e2n h\u00e0.");
            Realm.msg(serverPlayer, "S\u00e0n " + Realm.get(compoundTag, "funBest") + "/8 \u2022 Bay " + Realm.get(compoundTag, "funSky") + " tinh th\u1ec3 \u2022 \u0110om \u0111\u00f3m " + (Realm.get(compoundTag, "fireDate") == n ? Realm.get(compoundTag, "fireIndex") : 0) + "/3");
            for (int i = 0; i < 6; i += 2) {
                Realm.msg(serverPlayer, Carnival.entry(compoundTag, i) + " \u2022 " + Carnival.entry(compoundTag, i + 1));
            }
            Isekai.btn(serverPlayer, "\u0110\u1ed5i hi\u1ec7u \u1ee9ng \u2022 " + style[Realm.get(compoundTag, "funWear")], "mdwear", "H\u1ed9i Gi\u00f3", "mdfun");
            return true;
        }
        if (string.equals("mdfire")) {
            int n3;
            if (Realm.get(compoundTag, "fireDate") != n) {
                Realm.put(compoundTag, "fireDate", n);
                Realm.put(compoundTag, "fireIndex", 0);
            }
            if ((n3 = Realm.get(compoundTag, "fireIndex")) >= 3) {
                Realm.msg(serverPlayer, "\u0110\u00e3 \u0111\u1ee7 3 con. Mai s\u1ebd c\u00f3 \u0111\u01b0\u1eddng m\u1edbi.");
            } else {
                int n4 = Carnival.spot(n, n3);
                Realm.msg(serverPlayer, "\u0110i \u0111\u1ebfn v\u00f9ng s\u00e1ng \u2022 " + place[n4] + " (" + loc[n4][0] + ", " + loc[n4][1] + ")");
                Realm.msg(serverPlayer, "Theo d\u1ea5u 3 con. C\u00f3 th\u1ec3 d\u00f9ng ph\u00e0. Kh\u00f4ng gi\u1edbi h\u1ea1n gi\u1edd trong ng\u00e0y.");
            }
            Isekai.btn(serverPlayer, "H\u1ed9i Gi\u00f3", "mdfun", "B\u1ed9 s\u01b0u t\u1eadp", "mdalbum");
            return true;
        }
        if (!string.equals("mdfun")) {
            return false;
        }
        Realm.msg(serverPlayer, "\u00a76H\u1ed9i Gi\u00f3 \u2022 T\u1eeb B\u1ebfn t\u00e2y \u0111i qua c\u1ea7u xanh (\u221244, \u22129).");
        Realm.msg(serverPlayer, "Nh\u1ea5p tr\u1ee5 l\u1ee5c b\u1ea3o (\u221240, \u221225) \u0111\u1ec3 nh\u1ea3y. R\u1ee7 b\u1ea1n nh\u1ea5p c\u00f9ng trong 5 gi\u00e2y.");
        Realm.msg(serverPlayer, "Nh\u1ea5p \u0111\u00e8n v\u00e0ng (\u221240, \u221243) r\u1ed3i ch\u1ecdn Bay. M\u1ed7i tr\u00f2 th\u01b0\u1edfng 2 c\u00e1nh \u0111\u1ea7u ng\u00e0y.");
        Isekai.btn(serverPlayer, "Bay \u2022 Kh\u00ed c\u1ea7u", "mdfly", "S\u0103n \u0111om \u0111\u00f3m", "mdfire", "B\u1ed9 s\u01b0u t\u1eadp", "mdalbum", "Nh\u1eadt tr\u00ecnh", "md");
        return true;
    }

    static String entry(CompoundTag compoundTag, int n) {
        return ((Realm.get(compoundTag, "funRelic") & 1 << n) != 0 ? "\u00a7a\u2713 " : "\u00a77\u25cb ") + relic[n];
    }

    static void pulse(ServerPlayer serverPlayer, long l) {
        int n;
        Beat beat = playing.get(serverPlayer);
        if (beat != null) {
            Carnival.dance(serverPlayer, beat, l);
        }
        if (l % 8L != 0L || !MoonFair.live(serverPlayer)) {
            return;
        }
        CompoundTag compoundTag = CloudDay.dataMD(serverPlayer);
        if (beat == null) {
            Carnival.hunt(serverPlayer, compoundTag, l);
            if (l % 40L == 0L && MoonFair.close(serverPlayer, -40, -25, 4.0)) {
                MoonFair.tell(serverPlayer, "\u00a7aNh\u1ea5p tr\u1ee5 l\u1ee5c b\u1ea3o \u0111\u1ec3 nh\u1ea3y \u2022 1 ng\u01b0\u1eddi ho\u1eb7c nh\u00f3m");
            }
            if (l % 40L == 0L && MoonFair.close(serverPlayer, -40, -43, 4.0)) {
                MoonFair.tell(serverPlayer, Realm.get(compoundTag, "flyFuel") > 0 ? "\u00a76/hoi md \u2192 H\u1ed9i Gi\u00f3 \u2192 Bay" : "\u00a76Nh\u1ea5p \u0111\u00e8n v\u00e0ng \u2022 Khinh kh\u00ed c\u1ea7u");
            }
        }
        if ((n = Realm.get(compoundTag, "funWear")) == 0) {
            return;
        }
        double d = (double)l * 0.09;
        double d2 = serverPlayer.m_20185_();
        double d3 = serverPlayer.m_20189_();
        double d4 = serverPlayer.m_20186_();
        for (int n2 : new int[]{-1, 1}) {
            if (n == 1 || n == 4) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_123810_, d2 + 0.45 * (double)n2, d4 + 0.14, d3, 2, 0.13);
            }
            if (n == 2 || n == 4) {
                MoonFair.spark(serverPlayer, ParticleTypes.f_276452_, d2 + (double)n2 * (0.62 + 0.23 * Math.sin(d)), d4 + 1.15, d3 + 0.22, 2, 0.1);
            }
            if (n < 3) continue;
            MoonFair.spark(serverPlayer, ParticleTypes.f_175834_, d2 + (double)n2 * 0.9 * Math.sin(d), d4 + 1.9, d3 + (double)n2 * 0.9 * Math.cos(d), 2, 0.08);
        }
    }

    static final class Beat {
        long start;
        int seed;
        int n;
        int score;
        int streak;
        int best;
        int assist;

        Beat(long l, int n) {
            this.start = l + 120L;
            this.seed = n;
        }

        int target() {
            return Carnival.tile(this.seed, this.n);
        }

        long end() {
            long l = this.start;
            for (int i = 0; i <= this.n; ++i) {
                l += (long)(80 - i * 4);
            }
            return l;
        }
    }
}

