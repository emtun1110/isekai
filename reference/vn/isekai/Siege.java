/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import vn.isekai.CloudDay;
import vn.isekai.Coast;
import vn.isekai.Cycle;
import vn.isekai.MoonFair;
import vn.isekai.Quay110;
import vn.isekai.Realm;
import vn.isekai.Saga;

final class Siege {
    static final String[] colors = new String[]{"\u00a7dH\u1ed3ng", "\u00a73Lam", "\u00a7aL\u1ee5c", "\u00a76Cam"};
    static final Map<ServerLevel, Siege> games = new WeakHashMap<ServerLevel, Siege>();
    final Map<String, Integer> team = new HashMap<String, Integer>();
    final Set<String> hit = new HashSet<String>();
    int turn;
    int target;
    int enemy;
    int life;
    long deadline;
    long last = -1L;
    boolean defend;

    Siege(long l) {
        this.deadline = l + 180L;
    }

    static boolean in(ServerPlayer serverPlayer) {
        return CloudDay.active(serverPlayer) && MoonFair.close(serverPlayer, 0, 124, 15.0);
    }

    static void join(ServerPlayer serverPlayer) {
        ServerLevel serverLevel2 = serverPlayer.m_284548_();
        Siege siege = games.computeIfAbsent(serverLevel2, serverLevel -> new Siege(MoonFair.time(serverPlayer)));
        if (siege.turn > 0) {
            MoonFair.tell(serverPlayer, "\u00a7e\u0110ang \u0111\u1ea5u \u2022 Ch\u1edd l\u01b0\u1ee3t sau.");
            return;
        }
        siege.team.put(Realm.uid(serverPlayer), 0);
        Realm.msg(serverPlayer, "\u00a76H\u1ed9 th\u1ea7n \u2022 Ph\u00e1 5 gi\u00e1p. Khi th\u1ee7, ch\u1ea1y t\u1edbi tr\u1ee5 \u0111\u01b0\u1ee3c g\u1ecdi. Khi c\u00f4ng, nh\u1ea5p ph\u1ea3i tr\u1ee5.");
        MoonFair.tell(serverPlayer, "\u00a7b\u0110\u00e3 v\u00e0o \u0111\u1ed9i \u2022 " + siege.team.size() + " ng\u01b0\u1eddi");
    }

    static void strike(ServerPlayer serverPlayer, int n) {
        Siege siege = games.get(serverPlayer.m_284548_());
        String string = Realm.uid(serverPlayer);
        if (siege == null || siege.turn == 0 || !siege.team.containsKey(string)) {
            MoonFair.tell(serverPlayer, "Nh\u1ea5p tr\u1ee5 \u0111\u1ecf \u1edf (0, 115) \u0111\u1ec3 v\u00e0o tr\u1eadn.");
            return;
        }
        if (siege.defend) {
            MoonFair.tell(serverPlayer, "\u00a7bGi\u1eef v\u1ecb tr\u00ed b\u00ean tr\u1ee5 \u0111\u00fang m\u00e0u!");
            return;
        }
        if (siege.target != n) {
            MoonFair.tell(serverPlayer, "\u00a7cSai tr\u1ee5 \u2022 " + colors[siege.target]);
            return;
        }
        if (siege.hit.add(string)) {
            MoonFair.sound(serverPlayer, "block.amethyst_block.break", 0.8f);
            MoonFair.tell(serverPlayer, "\u00a7a\u0110\u00e3 kh\u00f3a m\u1ee5c ti\u00eau!");
        }
    }

    static void pulse(ServerPlayer serverPlayer, long l) {
        Object object3;
        Object object2;
        ServerLevel serverLevel = serverPlayer.m_284548_();
        Siege siege = games.get(serverLevel);
        if (siege == null || siege.last == l) {
            return;
        }
        siege.last = l;
        ArrayList<ServerPlayer> arrayList = new ArrayList<ServerPlayer>();
        HashSet<String> hashSet = new HashSet<String>();
        for (ServerPlayer serverPlayer2 : serverLevel.m_6907_()) {
            if (!siege.team.containsKey(Realm.uid(serverPlayer2)) || !Siege.in(serverPlayer2)) continue;
            arrayList.add(serverPlayer2);
            hashSet.add(Realm.uid(serverPlayer2));
        }
        siege.team.keySet().retainAll(hashSet);
        siege.hit.retainAll(hashSet);
        if (arrayList.isEmpty() || l > siege.deadline + 80L) {
            games.remove(serverLevel);
            return;
        }
        if (l >= siege.deadline) {
            if (siege.turn == 0) {
                siege.life = 4 + Quay110.open(Quay110.world(serverPlayer), 3);
                siege.enemy = 5;
            } else {
                boolean bl;
                if (siege.defend) {
                    for (ServerPlayer serverPlayer2 : arrayList) {
                        if (!MoonFair.close(serverPlayer2, Coast.pillars[siege.target][0], Coast.pillars[siege.target][1], 3.0)) continue;
                        siege.hit.add(Realm.uid(serverPlayer2));
                    }
                }
                int n = (arrayList.size() + 1) / 2;
                boolean bl2 = bl = siege.hit.size() >= n;
                if (bl && !siege.defend) {
                    --siege.enemy;
                }
                if (!bl) {
                    --siege.life;
                }
                if (bl && arrayList.size() >= 2 && siege.hit.size() == arrayList.size() && siege.defend) {
                    siege.life = Math.min(5, siege.life + 1);
                }
                object2 = arrayList.iterator();
                while (object2.hasNext()) {
                    object3 = (ServerPlayer)object2.next();
                    if (siege.hit.contains(Realm.uid(object3))) {
                        siege.team.merge(Realm.uid(object3), 1, Integer::sum);
                    }
                    MoonFair.sound(object3, bl ? "block.beacon.activate" : "entity.iron_golem.hurt", 1.0f);
                    MoonFair.spark(object3, ParticleTypes.f_123810_, 0.5, 293.0, 132.5, 30, 1.0);
                }
                if (siege.enemy == 0 || siege.life == 0 || siege.turn >= 16) {
                    games.remove(serverLevel);
                    for (Object object3 : arrayList) {
                        CompoundTag compoundTag = CloudDay.dataMD(object3);
                        int n2 = siege.team.get(Realm.uid(object3));
                        if (siege.enemy == 0 && n2 >= 3) {
                            Saga.inc(compoundTag, "portWins", 1);
                            Saga.inc(compoundTag, "coin", Realm.get(compoundTag, "path") == 2 ? 7 : 5);
                            if (Realm.get(compoundTag, "defDate") < Cycle.day()) {
                                Realm.put(compoundTag, "defDate", Cycle.day());
                                Saga.inc(compoundTag, "petal", 4);
                                Realm.msg(object3, "\u00a7dTh\u1eafng \u0111\u1ea7u ng\u00e0y \u2022 +4 c\u00e1nh \u0111\u00e0o");
                            }
                            MoonFair.tell(object3, "\u00a76\u0110\u00e3 b\u1ea3o v\u1ec7 T\u00e2n C\u1ea3ng \u2022 +" + (Realm.get(compoundTag, "path") == 2 ? 7 : 5) + " xu");
                            MoonFair.sound(object3, "entity.player.levelup", 1.3f);
                            continue;
                        }
                        MoonFair.tell(object3, siege.enemy == 0 ? "\u00a7eC\u1ea7n g\u00f3p \u00edt nh\u1ea5t 3 l\u01b0\u1ee3t \u0111\u1ec3 nh\u1eadn th\u01b0\u1edfng." : "\u00a7cTh\u1ea5t th\u1ee7 \u2022 H\u00e3y th\u1eed l\u1ea1i!");
                    }
                    return;
                }
            }
            siege.hit.clear();
            ++siege.turn;
            siege.defend = siege.turn % 3 == 2;
            siege.target = (siege.target + 1 + ThreadLocalRandom.current().nextInt(3)) % 4;
            siege.deadline = l + (long)(siege.turn <= 4 ? 150 : (siege.turn <= 9 ? 125 : 105));
        }
        if (l % 5L != 0L) {
            return;
        }
        for (ServerPlayer serverPlayer3 : arrayList) {
            if (siege.turn == 0) {
                MoonFair.tell(serverPlayer3, "\u00a76Th\u1ee7 th\u00e0nh \u2022 " + arrayList.size() + " ng\u01b0\u1eddi \u2022 " + (siege.deadline - l + 19L) / 20L + "s \u2022 Ch\u1edd \u0111\u1ed3ng \u0111\u1ed9i");
                continue;
            }
            object2 = Coast.pillars[siege.target];
            MoonFair.spark(serverPlayer3, ParticleTypes.f_123810_, (double)object2[0] + 0.5, 288.5, (double)object2[1] + 0.5, 10, 0.45);
            object3 = siege.defend ? (MoonFair.close(serverPlayer3, (int)object2[0], (int)object2[1], 3.0) ? "\u00a7aGI\u1eee" : "\u00a7b\u0110\u1ee8NG G\u1ea6N") : (siege.hit.contains(Realm.uid(serverPlayer3)) ? "\u00a7a\u0110\u00c3 \u0110\u00c1NH" : "\u00a76NH\u1ea4P PH\u1ea2I");
            MoonFair.tell(serverPlayer3, (String)object3 + " " + colors[siege.target] + " \u00a7f" + (int)object2[0] + ", " + (int)object2[1] + " \u2022 " + (siege.deadline - l + 19L) / 20L + "s \u00a7c\u2665" + siege.life + " \u00a7eGi\u00e1p " + siege.enemy);
        }
    }
}

