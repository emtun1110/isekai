/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.common.util.BlockSnapshot
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$RightClickBlock
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityMultiPlaceEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.event.level.ExplosionEvent$Detonate
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Realm;

@Mod.EventBusSubscriber(modid="isekai")
public final class Protection {
    static boolean block(Object object, Entity entity, BlockPos blockPos) {
        ServerPlayer serverPlayer;
        ServerLevel serverLevel;
        if (!(object instanceof ServerLevel) || (serverLevel = (ServerLevel)object) != serverLevel.m_7654_().m_129783_()) {
            return false;
        }
        Realm realm = Realm.of(serverLevel.m_7654_());
        return entity instanceof ServerPlayer ? !realm.allowed(serverPlayer = (ServerPlayer)entity, blockPos) : realm.plots().m_128441_(Realm.tile(blockPos));
    }

    @SubscribeEvent
    public static void breakBlock(BlockEvent.BreakEvent breakEvent) {
        if (Protection.block(breakEvent.getLevel(), (Entity)breakEvent.getPlayer(), breakEvent.getPos())) {
            breakEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void place(BlockEvent.EntityPlaceEvent entityPlaceEvent) {
        if (Protection.block(entityPlaceEvent.getLevel(), entityPlaceEvent.getEntity(), entityPlaceEvent.getPos())) {
            entityPlaceEvent.setCanceled(true);
        } else if (entityPlaceEvent instanceof BlockEvent.EntityMultiPlaceEvent) {
            BlockEvent.EntityMultiPlaceEvent entityMultiPlaceEvent = (BlockEvent.EntityMultiPlaceEvent)entityPlaceEvent;
            for (BlockSnapshot blockSnapshot : entityMultiPlaceEvent.getReplacedBlockSnapshots()) {
                if (!Protection.block(entityPlaceEvent.getLevel(), entityPlaceEvent.getEntity(), blockSnapshot.getPos())) continue;
                entityPlaceEvent.setCanceled(true);
                break;
            }
        }
    }

    @SubscribeEvent
    public static void open(PlayerInteractEvent.RightClickBlock rightClickBlock) {
        if (Protection.block(rightClickBlock.getLevel(), (Entity)rightClickBlock.getEntity(), rightClickBlock.getPos()) || rightClickBlock.getFace() != null && Protection.block(rightClickBlock.getLevel(), (Entity)rightClickBlock.getEntity(), rightClickBlock.getPos().m_121945_(rightClickBlock.getFace()))) {
            rightClickBlock.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void blast(ExplosionEvent.Detonate detonate) {
        ServerLevel serverLevel;
        Level level = detonate.getLevel();
        if (level instanceof ServerLevel && (serverLevel = (ServerLevel)level) == serverLevel.m_7654_().m_129783_() && !(level = Realm.of(serverLevel.m_7654_()).plots()).m_128431_().isEmpty()) {
            detonate.getAffectedBlocks().removeIf(arg_0 -> Protection.lambda$blast$0((CompoundTag)level, arg_0));
        }
    }

    private static /* synthetic */ boolean lambda$blast$0(CompoundTag compoundTag, BlockPos blockPos) {
        return compoundTag.m_128441_(Realm.tile(blockPos));
    }
}

