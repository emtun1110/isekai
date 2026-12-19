package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-side fallback when the kill advancement is not delivered. */
@Mod.EventBusSubscriber(modid = "isekai")
public final class TowerDeath {
    private TowerDeath() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().m_19880_().contains("i2boss")) return;
        if (!(event.getSource().m_7639_() instanceof ServerPlayer player)) return;
        if (player.m_284548_() != event.getEntity().m_9236_()) return;
        var server = player.m_20194_();
        if (server == null) return;
        // i2:win clears the round timer before distributing loot. Both handlers
        // share that gate and the same player, dimension and arena checks.
        var source = server.m_129893_().m_81329_(player);
        server.m_129892_().m_230957_(source, "execute at @s run function i2:slay");
    }
}
