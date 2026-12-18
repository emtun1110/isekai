/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.LeavesBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraftforge.event.level.BlockEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Archipelago;
import vn.isekai.Chimes;
import vn.isekai.Fast;
import vn.isekai.HarborFix;
import vn.isekai.Isekai;
import vn.isekai.Realm;

@Mod.EventBusSubscriber(modid="isekai")
public final class MoonBuild {
    static long last = -1L;
    static boolean finished;

    static BlockState state(String string2) {
        return Plan.palette.computeIfAbsent(string2, string -> {
            Block block = (Block)BuiltInRegistries.f_256975_.m_7745_(new ResourceLocation("minecraft", string));
            if (block == Blocks.f_50016_) {
                throw new IllegalArgumentException("Missing island material " + string);
            }
            BlockState blockState = block.m_49966_();
            return block instanceof LeavesBlock ? (BlockState)blockState.m_61124_((Property)LeavesBlock.f_54419_, (Comparable)Boolean.valueOf(true)) : blockState;
        });
    }

    static void reset() {
        last = -1L;
        finished = false;
        for (Slice slice : Plan.slices) {
            slice.offset = 0;
        }
        Plan.palette.clear();
    }

    static boolean clearLegacy(ServerLevel serverLevel, CompoundTag compoundTag, CompoundTag compoundTag2, int n) {
        String string = "c" + (n >> 4) + "_2";
        if (Realm.get(compoundTag2, string) != 0 || Realm.get(compoundTag, string) == 0) {
            return true;
        }
        if (!serverLevel.m_46749_(new BlockPos(n, 286, 32))) {
            return false;
        }
        for (int i = -1; i <= 1; ++i) {
            BlockPos blockPos = new BlockPos(n + i, 286, 32);
            if (!serverLevel.m_6857_().m_61937_(blockPos)) {
                return false;
            }
            if (!serverLevel.m_8055_(blockPos).m_60713_(MoonBuild.state("dark_oak_fence").m_60734_()) || !serverLevel.m_8055_(new BlockPos(n + i, 285, 32)).m_60713_(MoonBuild.state("stripped_mangrove_log").m_60734_()) || !serverLevel.m_8055_(new BlockPos(n + i, 284, 32)).m_60713_(MoonBuild.state("stripped_dark_oak_log").m_60734_()) || serverLevel.m_7731_(blockPos, Blocks.f_50016_.m_49966_(), 3)) continue;
            return false;
        }
        Realm.put(compoundTag2, string, 1);
        return true;
    }

    static void build(ServerPlayer serverPlayer, long l) {
        String string;
        Fast.begin(2);
        HarborFix.maintain(serverPlayer, l);
        Chimes.tick(serverPlayer, l);
        if (finished || last == l) {
            Fast.end(2);
            return;
        }
        last = l;
        ServerLevel serverLevel = serverPlayer.m_284548_();
        Realm realm = Realm.of(serverPlayer);
        CompoundTag compoundTag = Realm.child(realm.root, "mdGrove110");
        int n = Fast.budget(2);
        boolean bl = false;
        CompoundTag compoundTag2 = realm.root.m_128469_("moonFair12");
        CompoundTag compoundTag3 = Realm.child(realm.root, "mdBridges101");
        for (int n2 : Archipelago.S) {
            int n3 = 25 * n2;
            string = "c" + (n3 >> 4) + "_2";
            if (Realm.get(compoundTag2, string) == 0 || Realm.get(compoundTag3, string) > 0) continue;
            if (!MoonBuild.clearLegacy(serverLevel, compoundTag2, compoundTag3, n3)) {
                bl = true;
                continue;
            }
            realm.m_77762_();
        }
        Object object = Plan.slices.iterator();
        while (object.hasNext()) {
            Slice slice = (Slice)object.next();
            if (Realm.get(compoundTag, slice.key) > 0) continue;
            if (!serverLevel.m_46749_(slice.probe)) {
                bl = true;
                continue;
            }
            while (slice.offset < slice.items.size()) {
                if (n-- == 0) {
                    Fast.end(2);
                    return;
                }
                Map.Entry<Archipelago.P, String> entry = slice.items.get(slice.offset++);
                Archipelago.P p = entry.getKey();
                BlockPos blockPos = new BlockPos(p.x(), 285 + p.h(), p.z());
                if (!serverLevel.m_6857_().m_61937_(blockPos) || !serverLevel.m_8055_(blockPos).m_60795_()) continue;
                string = MoonBuild.state(entry.getValue());
                if (entry.getValue().equals("water") && !serverLevel.m_8055_(blockPos.m_7495_()).m_280296_() || entry.getValue().equals("lily_pad") && !serverLevel.m_8055_(blockPos.m_7495_()).m_60713_(Blocks.f_49990_)) continue;
                serverLevel.m_7731_(blockPos, (BlockState)string, 2);
            }
            Realm.put(compoundTag, slice.key, 1);
            realm.m_77762_();
        }
        finished = !bl;
        Fast.end(2);
    }

    static boolean protect(BlockEvent blockEvent) {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor = blockEvent.getLevel();
        if (!(levelAccessor instanceof ServerLevel) || !"isekai:maydao".equals(Isekai.dim(serverLevel = (ServerLevel)levelAccessor))) {
            return false;
        }
        levelAccessor = blockEvent.getPos();
        int n = levelAccessor.m_123341_();
        int n2 = levelAccessor.m_123343_();
        int n3 = levelAccessor.m_123342_() - 285;
        if (n3 < -16 || n3 > 30 || Math.abs(n) > 55 || Math.abs(n2) > 148) {
            return false;
        }
        String string = Plan.map.blocks.get(new Archipelago.P(n, n3, n2));
        return string != null && serverLevel.m_8055_((BlockPos)levelAccessor).m_60713_(MoonBuild.state(string).m_60734_());
    }

    @SubscribeEvent
    public static void block(BlockEvent.BreakEvent breakEvent) {
        if (!breakEvent.getPlayer().m_7500_() && MoonBuild.protect((BlockEvent)breakEvent)) {
            breakEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void place(BlockEvent.EntityPlaceEvent entityPlaceEvent) {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor = entityPlaceEvent.getLevel();
        if (!(levelAccessor instanceof ServerLevel) || !"isekai:maydao".equals(Isekai.dim(serverLevel = (ServerLevel)levelAccessor))) {
            return;
        }
        levelAccessor = entityPlaceEvent.getPos();
        int n = levelAccessor.m_123342_();
        if (n >= 286 && n <= 290 && Plan.map.blocks.containsKey(new Archipelago.P(levelAccessor.m_123341_(), 0, levelAccessor.m_123343_()))) {
            entityPlaceEvent.setCanceled(true);
        }
    }

    static final class Plan {
        static final Archipelago map = new Archipelago();
        static final Map<String, BlockState> palette = new HashMap<String, BlockState>();
        static final List<Slice> slices = new ArrayList<Slice>();

        Plan() {
        }

        private static /* synthetic */ Slice lambda$static$0(Archipelago.P p, Integer n) {
            return new Slice(p);
        }

        static {
            LinkedHashMap<Integer, Slice> linkedHashMap = new LinkedHashMap<Integer, Slice>();
            for (Map.Entry<Archipelago.P, String> object : Plan.map.blocks.entrySet()) {
                Archipelago.P p = object.getKey();
                int n = (p.x() >> 4) * 64 + (p.z() >> 4);
                linkedHashMap.computeIfAbsent(Integer.valueOf((int)n), (Function<Integer, Slice>)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, lambda$static$0(vn.isekai.Archipelago$P java.lang.Integer ), (Ljava/lang/Integer;)Lvn/isekai/MoonBuild$Slice;)((Archipelago.P)p)).items.add(object);
            }
            for (Slice slice2 : linkedHashMap.values()) {
                slice2.items.sort(Comparator.comparingInt(entry -> ((String)entry.getValue()).equals("water") ? 50 : (((String)entry.getValue()).equals("lily_pad") ? 51 : ((Archipelago.P)entry.getKey()).h())));
                slices.add(slice2);
            }
            slices.sort(Comparator.comparingDouble(slice -> Math.hypot(slice.probe.m_123341_(), slice.probe.m_123343_())));
        }
    }

    static class Slice {
        final BlockPos probe;
        final String key;
        final List<Map.Entry<Archipelago.P, String>> items = new ArrayList<Map.Entry<Archipelago.P, String>>();
        int offset;

        Slice(Archipelago.P p) {
            this.probe = new BlockPos(p.x(), 285, p.z());
            this.key = "c" + (p.x() >> 4) + "_" + (p.z() >> 4);
        }
    }
}

