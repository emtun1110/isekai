package vn.isekai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-side fallback when the kill advancement is not delivered. */
@Mod.EventBusSubscriber(modid = "isekai")
public final class TowerDeath {
    private static boolean maze(Object level) {
        return level instanceof net.minecraft.world.level.Level l
            && "i2:maze".equals(l.m_46472_().m_135782_().toString());
    }
    @SubscribeEvent
    public static void preventBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent e) {
        if (maze(e.getLevel())) e.setCanceled(true);
    }
    @SubscribeEvent
    public static void preventPlace(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e) {
        if (maze(e.getLevel())) e.setCanceled(true);
    }
    @SubscribeEvent
    public static void preventBlast(net.minecraftforge.event.level.ExplosionEvent.Detonate e) {
        if (maze(e.getLevel())) e.getAffectedBlocks().clear();
    }
    @SubscribeEvent
    public static void preventGrief(net.minecraftforge.event.entity.EntityMobGriefingEvent e) {
        if (maze(e.getEntity().m_9236_())) e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }
    @SubscribeEvent
    public static void preventBucket(net.minecraftforge.event.entity.player.FillBucketEvent e) {
        if (maze(e.getLevel())) e.setCanceled(true);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHit(net.minecraftforge.event.entity.living.LivingDamageEvent event) {
        if (!(event.getAmount() > 0) || event.getSource().m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268440_)) return;
        if (!(event.getSource().m_7639_() instanceof ServerPlayer p)) return;
        if (p.m_284548_() != event.getEntity().m_9236_()) return;
        if (event.getEntity().m_19880_().contains("i2boss") && p.m_19880_().contains("i2party")) {
            var srv = p.m_20194_();
            if (srv != null) srv.m_129892_().m_230957_(srv.m_129893_().m_81329_(p).m_81324_(),
                "execute at @s if dimension i2:van_may positioned 0 1 0 if entity @s[distance=..48,gamemode=!spectator] if score #world i2limit matches 1.. run scoreboard players operation @s i2strike = #world i2fight");
            return;
        }
        if (!p.m_19880_().contains("i2den") || !event.getEntity().m_19880_().contains("i2foe")) return;
        var server = p.m_20194_();
        if (server != null) server.m_129892_().m_230957_(server.m_129893_().m_81329_(p).m_81324_(),
            "execute at @s if dimension i2:maze if score @s i2run = #den i2run if score @s i2step = #den i2room if score #den i2room matches 1..3 run scoreboard players operation @s i2hit = #den i2room");
    }

    private static net.minecraft.world.scores.Score score(net.minecraft.server.ServerScoreboard b, String name, String key) {
        return b.m_83471_(name,b.m_83477_("i2"+key));
    }

    // The command selector @a cannot settle balances for disconnected players.
    private static void settle(net.minecraft.server.ServerScoreboard b) {
        if (b.m_83477_("i2close") == null || b.m_83477_("i2pay") == null) return;
        var close = score(b,"#world","close");
        var pay = score(b,"#den","pay");
        int state = close.m_83400_(), room = pay.m_83400_();
        if (state == 0 && room == 0) return;
        int price = score(b,"#world","bid").m_83400_();
        int run = score(b,"#den","run").m_83400_();
        int lot = score(b,"#world","lot").m_83400_();
        for (String name : java.util.List.copyOf(b.m_83482_())) {
            if (name.startsWith("#")) continue;
            // A 2.1 auction may still be open during the first upgrade.
            if (state == 1 && price > 0 && b.m_83461_(name,b.m_83477_("i2bid"))
                    && score(b,name,"bid").m_83400_() == price && score(b,name,"lot").m_83400_() == lot
                    && score(b,name,"coin").m_83400_() >= price) {
                score(b,name,"coin").m_83393_(-price);
                score(b,name,"mail").m_83393_(1);
                score(b,name,"bid").m_83402_(0);
            }
            if (state != 0 && b.m_83461_(name,b.m_83477_("i2held"))) {
                var held = score(b,name,"held");
                int amount = held.m_83400_();
                if (amount > 0 && (state == 1 || amount != price)) {
                    if (amount == price) score(b,name,"mail").m_83393_(1);
                    else score(b,name,"coin").m_83393_(amount);
                    held.m_83402_(0);
                }
            }
            if (room > 0 && b.m_83461_(name,b.m_83477_("i2hit"))
                    && score(b,name,"hit").m_83400_() == room && score(b,name,"run").m_83400_() == run) {
                score(b,name,"hit").m_83402_(0);
                score(b,name,"clears").m_83393_(1);
                score(b,name,"coin").m_83393_(3);
                if (room == 3) score(b,name,"shard").m_83393_(1);
            }
        }
        score(b,"#world","dirty").m_83402_(1);
        close.m_83402_(0);
        pay.m_83402_(0);
    }
    private static int ticks;
    @SubscribeEvent
    public static void sync(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        var server = event.getServer();
        settle(server.m_129896_());
        if (++ticks % 20 != 0) return;
        // Batch economic changes into a normal save at most once per minute.
        var board = server.m_129896_();
        if (ticks % 1200 == 0 && board.m_83477_("i2dirty") != null) {
            var dirty = score(board,"#world","dirty");
            if (dirty.m_83400_() > 0 && server.m_195514_(true,false,false)) dirty.m_83402_(0);
        }
        for (ServerPlayer p : server.m_6846_().m_11314_()) {
            var src = server.m_129893_().m_81329_(p).m_81324_();
            server.m_129892_().m_230957_(src, "scoreboard players set @s i2class " + Pact.n(p,"base"));
        }
    }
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
