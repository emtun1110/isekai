/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraftforge.event.level.BlockEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.District;
import vn.isekai.Eternal;
import vn.isekai.Fast;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Shop14;

@Mod.EventBusSubscriber(modid="isekai")
public final class Sanctum {
    static final Map<ServerPlayer, Long> cooldown = new WeakHashMap<ServerPlayer, Long>();
    static final Map<ServerPlayer, Integer> active = new WeakHashMap<ServerPlayer, Integer>();
    static final Map<String, BlockState> states = new HashMap<String, BlockState>();
    static final Map<CompoundTag, Map<Integer, Work>> queue = new IdentityHashMap<CompoundTag, Map<Integer, Work>>();

    static void reset() {
        queue.clear();
        active.clear();
        cooldown.clear();
        states.clear();
    }

    static int x(int n) {
        return 8 + 96 * ((n - 1) % 1000);
    }

    static int z(int n) {
        return 2048 + 96 * ((n - 1) / 1000);
    }

    static int slot(ServerPlayer serverPlayer, boolean bl, boolean bl2) {
        String string;
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag = Realm.child(realm.root, "district11");
        if (bl && realm.group(serverPlayer).isEmpty()) {
            return 0;
        }
        CompoundTag compoundTag2 = bl ? realm.clan(serverPlayer) : compoundTag;
        int n = Realm.get(compoundTag2, string = bl ? "keepPlot11" : "p" + String.valueOf(Isekai.id((Entity)serverPlayer)));
        if (n == 0 && bl2) {
            n = Realm.get(compoundTag, "count") + 1;
            if (n < 1 || n > 999999) {
                return 0;
            }
            Realm.put(compoundTag, "count", n);
            Realm.put(compoundTag2, string, n);
            realm.m_77762_();
        }
        return n;
    }

    static boolean protectedAt(BlockEvent blockEvent) {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor = blockEvent.getLevel();
        if (!(levelAccessor instanceof ServerLevel) || !"isekai:tamthanh".equals(Isekai.dim(serverLevel = (ServerLevel)levelAccessor))) {
            return false;
        }
        levelAccessor = blockEvent.getPos();
        int n = levelAccessor.m_123341_();
        int n2 = levelAccessor.m_123343_();
        if (n2 < 2008 || n < -32 || n > 96000) {
            return false;
        }
        int n3 = Math.floorDiv(n - 8 + 48, 96) + 1000 * Math.floorDiv(n2 - 2048 + 48, 96) + 1;
        if (n3 < 1 || n3 > 999999 || Math.abs(n - Sanctum.x(n3)) > 30 || Math.abs(n2 - Sanctum.z(n3)) > 30) {
            return false;
        }
        return n3 <= Realm.get(Realm.child(Realm.of((MinecraftServer)serverLevel.m_7654_()).root, "district11"), "count");
    }

    @SubscribeEvent
    public static void block(BlockEvent.BreakEvent breakEvent) {
        if (Sanctum.protectedAt((BlockEvent)breakEvent) && !breakEvent.getPlayer().m_7500_()) {
            breakEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void place(BlockEvent.EntityPlaceEvent entityPlaceEvent) {
        if (Sanctum.protectedAt((BlockEvent)entityPlaceEvent)) {
            entityPlaceEvent.setCanceled(true);
        }
    }

    static void menu(ServerPlayer serverPlayer, String string) {
        int n = Math.min(3, Isekai.val((Player)serverPlayer, "v7home"));
        int n2 = Math.min(3, Isekai.val((Player)serverPlayer, "v7farm"));
        int n3 = Math.max(1, Saga.num(serverPlayer, "house"));
        int n4 = Math.min(6, Eternal.n(serverPlayer, "village"));
        int n5 = Realm.get(Realm.of(serverPlayer).clan(serverPlayer), "fort10");
        if (!string.equals("tencourt")) {
            BlockPos blockPos;
            int n6;
            if (!Frontier10.here(serverPlayer)) {
                Realm.msg(serverPlayer, "H\u00e3y \u0111\u1ebfn Tam Th\u00e0nh tr\u01b0\u1edbc khi \u0111i.");
                Isekai.btn(serverPlayer, "\u0110\u1ebfn Ng\u1ecdc C\u1ea3ng", "tenenter");
                return;
            }
            if (serverPlayer.m_20159_()) {
                Realm.msg(serverPlayer, "Xu\u1ed1ng th\u00fa c\u01b0\u1ee1i tr\u01b0\u1edbc khi d\u1ecbch chuy\u1ec3n.");
                return;
            }
            if (cooldown.getOrDefault(serverPlayer, 0L) > System.nanoTime()) {
                Realm.msg(serverPlayer, "Ch\u1edd 3 gi\u00e2y r\u1ed3i th\u1eed l\u1ea1i.");
                return;
            }
            boolean bl = string.equals("tenkeep");
            if (bl && n5 < 1) {
                Realm.msg(serverPlayer, "Bang c\u1ea7n n\u00e2ng th\u00e0nh tr\u00ec l\u00ean b\u1eadc 1 tr\u01b0\u1edbc.");
                return;
            }
            int n7 = n6 = string.equals("tenport") ? 0 : Sanctum.slot(serverPlayer, bl, true);
            if (n6 == 0 && !string.equals("tenport")) {
                Realm.msg(serverPlayer, "Ch\u01b0a c\u00f3 \u0111\u1ea5t ph\u00f9 h\u1ee3p.");
                return;
            }
            int n8 = n6 == 0 ? 0 : Sanctum.x(n6);
            int n9 = n6 == 0 ? 0 : Sanctum.z(n6);
            ServerLevel serverLevel = serverPlayer.m_284548_();
            if (!(n6 == 0 || serverLevel.m_8055_(blockPos = new BlockPos(n8, 64, n9)).m_60795_() && serverLevel.m_8055_(blockPos.m_7494_()).m_60795_() && serverLevel.m_8055_(blockPos.m_7495_()).m_280296_())) {
                Realm.msg(serverPlayer, "\u0110i\u1ec3m \u0111\u1ebfn b\u1ecb ch\u1eafn.");
                return;
            }
            if (Isekai.cmd(serverPlayer, "tp @s " + ((double)n8 + 0.5) + " " + (n6 == 0 ? 65 : 64) + " " + ((double)n9 + 0.5) + " 180 0") <= 0) {
                Realm.msg(serverPlayer, "Ch\u01b0a th\u1ec3 d\u1ecbch chuy\u1ec3n.");
                return;
            }
            cooldown.put(serverPlayer, System.nanoTime() + 3000000000L);
            if (n6 == 0) {
                active.remove(serverPlayer);
                Realm.msg(serverPlayer, "\u0110\u00e3 v\u1ec1 Ng\u1ecdc C\u1ea3ng.");
                return;
            }
            active.put(serverPlayer, bl ? -n6 : n6);
            Sanctum.refresh(serverPlayer);
        }
        Realm.msg(serverPlayer, "\u00a7b\u0110i\u1ec1n trang \u2022 Nh\u00e0 " + n + "/3 \u2022 V\u01b0\u1eddn " + n2 + "/3 \u2022 X\u01b0\u1edfng " + n3 + "/3 \u2022 L\u00e0ng " + n4 + "/6 \u2022 Th\u00e0nh " + n5 + "/3");
        Realm.msg(serverPlayer, "Nh\u00e0 b\u00ean t\u00e2y, x\u01b0\u1edfng b\u00ean \u0111\u00f4ng. N\u00e2ng b\u1eadc trong c\u00e1c b\u1ea3ng c\u0169 r\u1ed3i gh\u00e9 l\u1ea1i \u0111\u1ec3 xem c\u00f4ng tr\u00ecnh m\u1edbi.");
        Isekai.btn(serverPlayer, "Gian ri\u00eang", "vbxstall", "K\u00fd g\u1eedi", "zm");
        Isekai.btn(serverPlayer, "Gh\u00e9 \u0111i\u1ec1n trang", "tenvisit", "Th\u00e0nh tr\u00ec bang", "tenkeep", "V\u1ec1 Ng\u1ecdc C\u1ea3ng", "tenport", "X\u01b0\u1edfng", "tenhome", "Bang", "tenguild", "Tam Th\u00e0nh", "tenworld");
    }

    static void refresh(ServerPlayer serverPlayer) {
        int n;
        Fast.begin(3);
        Integer n2 = active.get(serverPlayer);
        if (n2 == null) {
            Fast.end(3);
            return;
        }
        int n3 = Math.abs(n2);
        if (!Frontier10.here(serverPlayer) || Math.abs(serverPlayer.m_20185_() - (double)Sanctum.x(n3)) > 35.0 || Math.abs(serverPlayer.m_20189_() - (double)Sanctum.z(n3)) > 35.0 || Sanctum.slot(serverPlayer, n2 < 0, false) != n3) {
            active.remove(serverPlayer);
            Fast.end(3);
            return;
        }
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag2 = Realm.child(realm.root, "district11");
        String string = "built" + n3;
        int n4 = Math.min(3, Isekai.val((Player)serverPlayer, "v7home"));
        int n5 = Math.min(3, Isekai.val((Player)serverPlayer, "v7farm"));
        int n6 = Math.min(3, Math.max(1, Saga.num(serverPlayer, "house")));
        int n7 = Math.min(6, Eternal.n(serverPlayer, "village"));
        int n8 = Math.min(3, Realm.get(realm.clan(serverPlayer), "fort10"));
        int n9 = n2 < 0 ? 10000 + n8 : 1 + n4 + 4 * n5 + 16 * n6 + 64 * n7 + 1000 * Math.min(3, Realm.get(Shop14.bag(serverPlayer), "stall"));
        String string2 = "plan13_" + n3;
        if (Realm.get(compoundTag2, string2) == n9) {
            Fast.end(3);
            return;
        }
        ServerLevel serverLevel = serverPlayer.m_284548_();
        for (int i = -26; i <= 26; i += 13) {
            for (n = -26; n <= 26; n += 13) {
                if (serverLevel.m_46749_(new BlockPos(Sanctum.x(n3) + i, 64, Sanctum.z(n3) + n))) continue;
                Fast.end(3);
                return;
            }
        }
        Work work = (Work)queue.computeIfAbsent(compoundTag2, compoundTag -> new HashMap()).get(n3);
        if (work == null || work.sig != n9) {
            work = new Work(Realm.get(compoundTag2, string), n9);
            queue.get(compoundTag2).put(n3, work);
        }
        n = Fast.budget(3);
        while (work.iter.hasNext() && n-- > 0) {
            boolean bl;
            BlockState blockState;
            Map.Entry<District.V, String> entry = work.iter.next();
            District.V v = entry.getKey();
            BlockPos blockPos = new BlockPos(Sanctum.x(n3) + v.x(), 64 + v.y(), Sanctum.z(n3) + v.z());
            BlockState blockState2 = serverLevel.m_8055_(blockPos);
            if (blockState2.m_60713_((blockState = Sanctum.state(entry.getValue())).m_60734_())) continue;
            String string3 = work.old.blocks.get(v);
            boolean bl2 = bl = string3 != null && blockState2.m_60713_(Sanctum.state(string3).m_60734_());
            if (!bl && string3 != null) {
                for (String string4 : work.older.getOrDefault(v, Set.of())) {
                    if (!blockState2.m_60713_(Sanctum.state(string4).m_60734_())) continue;
                    bl = true;
                    break;
                }
            }
            if (!blockState2.m_60795_() && (v.y() != -1 || !blockState2.m_60713_(Blocks.f_50440_)) && !bl || serverLevel.m_7731_(blockPos, blockState, 2)) continue;
            queue.get(compoundTag2).remove(n3);
            Fast.end(3);
            return;
        }
        if (work.iter.hasNext()) {
            Fast.end(3);
            return;
        }
        queue.get(compoundTag2).remove(n3);
        Realm.put(compoundTag2, string, n9);
        Realm.put(compoundTag2, string2, n9);
        realm.m_77762_();
        Realm.msg(serverPlayer, n2 < 0 ? "\u00a76Th\u00e0nh tr\u00ec \u0111\u00e3 d\u1ef1ng xong." : "\u00a7a\u0110i\u1ec1n trang \u0111\u00e3 c\u1eadp nh\u1eadt.");
        Fast.end(3);
    }

    static BlockState state(String string2) {
        return states.computeIfAbsent(string2, string -> ((Block)BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft", string))).m_49966_());
    }

    static District plan(int n) {
        District district = new District();
        if (n >= 10001 && n <= 10003) {
            district.keep(n - 10000);
        } else if (n < 4000 && n % 1000 >= 17 && n % 1000 < 500) {
            int n2 = n % 1000 - 1;
            district.estate(n2 % 4, n2 / 4 % 4, n2 / 16 % 4, n2 / 64);
            if (n >= 1000) {
                district.stall(n / 1000);
            }
        }
        return district;
    }

    static class Work {
        final int sig;
        final District old;
        final Iterator<Map.Entry<District.V, String>> iter;
        final Map<District.V, Set<String>> older = new HashMap<District.V, Set<String>>();

        Work(int n, int n2) {
            this.sig = n2;
            this.old = Sanctum.plan(n);
            District district = Sanctum.plan(n2);
            this.iter = district.blocks.entrySet().iterator();
            if (n >= 10001) {
                for (int i = 10001; i < n && i <= 10003; ++i) {
                    this.collect(Sanctum.plan(i), district);
                }
            } else if (n > 0) {
                int n3 = n % 1000 - 1;
                this.collect(Sanctum.plan(17), district);
                if (n3 % 4 == 3) {
                    this.collect(Sanctum.plan(n - 1), district);
                }
                if (n3 / 16 % 4 > 1) {
                    this.collect(Sanctum.plan(n - 16 * (n3 / 16 % 4 - 1)), district);
                }
            }
        }

        void collect(District district, District district2) {
            district.blocks.forEach((v2, string) -> {
                if (!string.equals(district.blocks.get(v2))) {
                    this.older.computeIfAbsent((District.V)v2, v -> new HashSet()).add(string);
                }
            });
        }
    }
}

