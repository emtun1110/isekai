/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.FloatGoal
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
 *  net.minecraft.world.entity.ai.goal.MeleeAttackGoal
 *  net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.event.entity.EntityAttributeCreationEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.event.server.ServerStoppedEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.registries.ForgeRegistries$Keys
 *  net.minecraftforge.registries.RegisterEvent
 *  net.minecraftforge.registries.RegisterEvent$RegisterHelper
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import vn.isekai.Eternal;
import vn.isekai.Frontier10;
import vn.isekai.Isekai;
import vn.isekai.Realm;
import vn.isekai.Saga;
import vn.isekai.Sanctum;

@Mod.EventBusSubscriber(modid="isekai", bus=Mod.EventBusSubscriber.Bus.MOD)
public final class Menagerie {
    static final String[] PET = new String[]{"M\u1ea7m", "M\u00e2y", "Lam", "\u0110\u1ed1m", "S\u01b0\u01a1ng", "M\u1eadt", "Th\u1ea1ch", "\u0110\u00e8n", "B\u1ea5c", "Ng\u00e2n", "L\u1ed9c", "Nh\u1eadt", "K\u1ef3 L\u00e2n Tinh V\u00e2n", "H\u1ed3 Ly Nguy\u1ec7t"};
    static final String[] MOUNT = new String[]{"Long th\u00fa H\u1ecfa S\u01a1n", "B\u1ea1ch h\u00f9ng B\u0103ng Nguy\u00ean", "B\u00e1o L\u00f4i V\u00e2n", "H\u01b0\u01a1u Tinh T\u00fa", "Linh quy M\u1ed9c", "D\u1ea1 lang Linh H\u1ed3n"};
    static final List<EntityType<Wisp>> pets = new ArrayList<EntityType<Wisp>>();
    static final List<EntityType<Rider>> mounts = new ArrayList<EntityType<Rider>>();
    static final List<EntityType<Warden>> chiefs = new ArrayList<EntityType<Warden>>();
    static final Map<UUID, Wisp> followers = new HashMap<UUID, Wisp>();

    static int kind(Entity entity) {
        EntityType entityType = entity.m_6095_();
        return entity instanceof Wisp ? pets.indexOf(entityType) : (entity instanceof Rider ? mounts.indexOf(entityType) : chiefs.indexOf(entityType));
    }

    static <T extends Entity> EntityType<T> register(RegisterEvent.RegisterHelper<EntityType<?>> registerHelper, String string, EntityType.Builder<T> builder) {
        ResourceLocation resourceLocation = new ResourceLocation("isekai", string);
        EntityType entityType = builder.m_20702_(8).m_20717_(1).m_20712_(resourceLocation.toString());
        registerHelper.register(resourceLocation, (Object)entityType);
        return entityType;
    }

    @SubscribeEvent
    public static void registerAll(RegisterEvent registerEvent) {
        registerEvent.register(ForgeRegistries.Keys.ENTITY_TYPES, registerHelper -> {
            int n;
            for (n = 0; n < 14; ++n) {
                pets.add(Menagerie.register(registerHelper, "spirit_" + n, EntityType.Builder.m_20704_(Wisp::new, (MobCategory)MobCategory.MISC).m_20699_(0.44f, 0.52f).m_20716_().m_20698_()));
            }
            for (n = 0; n < 6; ++n) {
                mounts.add(Menagerie.register(registerHelper, "steed_" + n, EntityType.Builder.m_20704_(Rider::new, (MobCategory)MobCategory.CREATURE).m_20699_(1.12f, 1.45f).m_20716_().m_20698_()));
                chiefs.add(Menagerie.register(registerHelper, "sovereign_" + n, EntityType.Builder.m_20704_(Warden::new, (MobCategory)MobCategory.MONSTER).m_20699_(1.16f, 2.7f)));
            }
        });
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent entityAttributeCreationEvent) {
        for (EntityType<Wisp> entityType : pets) {
            entityAttributeCreationEvent.put(entityType, Mob.m_21552_().m_22265_());
        }
        for (EntityType entityType : mounts) {
            entityAttributeCreationEvent.put(entityType, Mob.m_21552_().m_22268_(Attributes.f_22276_, 36.0).m_22268_(Attributes.f_22279_, 0.32).m_22265_());
        }
        for (EntityType entityType : chiefs) {
            entityAttributeCreationEvent.put(entityType, Monster.m_33035_().m_22268_(Attributes.f_22279_, 0.245).m_22268_(Attributes.f_22277_, 40.0).m_22268_(Attributes.f_22281_, 4.0).m_22268_(Attributes.f_22276_, 60.0).m_22265_());
        }
    }

    static void forget(UUID uUID) {
        Wisp wisp = followers.remove(uUID);
        if (wisp != null && !wisp.m_213877_()) {
            wisp.m_146870_();
        }
    }

    static void follow(ServerPlayer serverPlayer) {
        UUID uUID = serverPlayer.m_20148_();
        ServerLevel serverLevel = serverPlayer.m_284548_();
        Wisp wisp = followers.get(uUID);
        if (!serverPlayer.m_6084_() || serverPlayer.m_5833_() || serverPlayer.m_20145_() || Saga.num(serverPlayer, "hideSpirit") != 0 || Isekai.val((Player)serverPlayer, "job") == 0) {
            Menagerie.forget(uUID);
            return;
        }
        int n = Eternal.pet(serverPlayer);
        if (wisp != null && wisp.m_9236_() == serverLevel && wisp.m_6084_() && Menagerie.kind((Entity)wisp) == n && wisp.m_20280_((Entity)serverPlayer) < 144.0) {
            return;
        }
        Menagerie.forget(uUID);
        wisp = (Wisp)pets.get(n).m_20615_((Level)serverLevel);
        if (wisp == null) {
            return;
        }
        wisp.owner = uUID;
        wisp.m_6593_((Component)Component.m_237113_((String)PET[n]));
        wisp.m_7678_(serverPlayer.m_20185_(), serverPlayer.m_20186_() + 0.8, serverPlayer.m_20189_(), serverPlayer.m_146908_(), 0.0f);
        if (serverLevel.m_7967_((Entity)wisp)) {
            followers.put(uUID, wisp);
        }
    }

    static void mount(ServerPlayer serverPlayer, int n) {
        if (serverPlayer.m_20159_()) {
            Realm.msg(serverPlayer, "Xu\u1ed1ng th\u00fa c\u01b0\u1ee1i tr\u01b0\u1edbc.");
            return;
        }
        int n2 = Eternal.pet(serverPlayer) % 6;
        ServerLevel serverLevel = serverPlayer.m_284548_();
        Rider rider = (Rider)mounts.get(n2).m_20615_((Level)serverLevel);
        if (rider == null) {
            return;
        }
        rider.owner = serverPlayer.m_20148_();
        rider.m_6593_((Component)Component.m_237113_((String)MOUNT[n2]));
        if (n == 3) {
            rider.m_20340_(true);
        }
        rider.m_7678_(serverPlayer.m_20185_(), serverPlayer.m_20186_() + 0.02, serverPlayer.m_20189_(), serverPlayer.m_146908_(), 0.0f);
        if (!serverLevel.m_45756_((Entity)rider, rider.m_20191_().m_82363_(0.0, 1.25, 0.0))) {
            Realm.msg(serverPlayer, "H\u00e3y \u0111\u1ee9ng \u1edf m\u1ed9t kho\u1ea3ng tr\u1ed1ng ngo\u00e0i tr\u1eddi.");
            return;
        }
        if (serverLevel.m_7967_((Entity)rider)) {
            if (serverPlayer.m_7998_((Entity)rider, true)) {
                Realm.msg(serverPlayer, "\u00a7a" + MOUNT[n2] + " \u2022 WASD di chuy\u1ec3n, Shift xu\u1ed1ng.");
            } else {
                rider.m_146870_();
            }
        }
    }

    public static final class Wisp
    extends PathfinderMob {
        UUID owner;

        Wisp(EntityType<? extends Wisp> entityType, Level level) {
            super(entityType, level);
            this.m_21557_(true);
            this.m_20331_(true);
            this.m_20242_(true);
            this.m_20225_(true);
            this.m_21530_();
            this.f_19794_ = true;
        }

        public boolean m_6087_() {
            return false;
        }

        public boolean m_6094_() {
            return false;
        }

        public boolean m_6097_() {
            return false;
        }

        public boolean m_6573_(Player player) {
            return false;
        }

        public void m_8119_() {
            Level level;
            block5: {
                block4: {
                    Entity entity;
                    super.m_8119_();
                    level = this.m_9236_();
                    if (!(level instanceof ServerLevel)) {
                        return;
                    }
                    ServerLevel serverLevel = (ServerLevel)level;
                    if (this.owner == null || !((entity = serverLevel.m_8791_(this.owner)) instanceof ServerPlayer)) break block4;
                    level = (ServerPlayer)entity;
                    if (followers.get(this.owner) == this && level.m_6084_() && !level.m_5833_()) break block5;
                }
                this.m_146870_();
                return;
            }
            double d = Math.toRadians(level.m_146908_());
            double d2 = Math.cos(d) * 1.07 + Math.sin(d) * 0.91;
            double d3 = Math.sin(d) * 1.07 - Math.cos(d) * 0.91;
            double d4 = level.m_20185_() + d2;
            double d5 = level.m_20189_() + d3;
            double d6 = level.m_20186_() + 0.79 + 0.11 * Math.sin((double)this.f_19797_ * 0.16);
            double d7 = this.m_20275_(d4, d6, d5) > 100.0 ? 1.0 : 0.21;
            this.m_20334_(0.0, 0.0, 0.0);
            this.m_6034_(this.m_20185_() + (d4 - this.m_20185_()) * d7, this.m_20186_() + (d6 - this.m_20186_()) * d7, this.m_20189_() + (d5 - this.m_20189_()) * d7);
            this.m_146922_(level.m_146908_());
            this.m_5616_(level.m_146908_());
        }
    }

    public static final class Rider
    extends PathfinderMob {
        UUID owner;

        Rider(EntityType<? extends Rider> entityType, Level level) {
            super(entityType, level);
            this.m_21530_();
            this.m_274367_(1.2f);
            this.m_20331_(true);
        }

        public boolean m_6573_(Player player) {
            return false;
        }

        public boolean m_7310_(Entity entity) {
            return !this.m_20160_() && entity instanceof Player && (this.m_9236_().m_5776_() || entity.m_20148_().equals(this.owner));
        }

        public LivingEntity m_6688_() {
            Player player;
            Entity entity = this.m_146895_();
            return entity instanceof Player ? (player = (Player)entity) : null;
        }

        public double m_6048_() {
            return 1.13;
        }

        protected Vec3 m_274312_(Player player, Vec3 vec3) {
            return new Vec3((double)player.f_20900_ * 0.65, 0.0, (double)player.f_20902_ * (player.f_20902_ > 0.0f ? 1.0 : 0.45));
        }

        protected float m_245547_(Player player) {
            return 0.33f;
        }

        protected void m_274498_(Player player, Vec3 vec3) {
            super.m_274498_(player, vec3);
            this.m_19915_(player.m_146908_(), player.m_146909_() * 0.35f);
            this.f_20883_ = this.m_146908_();
            this.m_5616_(this.f_20883_);
        }

        public void m_8119_() {
            ServerPlayer serverPlayer;
            Entity entity;
            super.m_8119_();
            if (!(this.m_9236_().m_5776_() || (entity = this.m_146895_()) instanceof ServerPlayer && (serverPlayer = (ServerPlayer)entity).m_20148_().equals(this.owner) && Frontier10.here(serverPlayer))) {
                this.m_146870_();
            }
        }
    }

    @Mod.EventBusSubscriber(modid="isekai")
    public static final class Events {
        @SubscribeEvent
        public static void tick(TickEvent.PlayerTickEvent playerTickEvent) {
            Player player;
            if (playerTickEvent.phase == TickEvent.Phase.END && (player = playerTickEvent.player) instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)player;
                if (serverPlayer.f_19797_ % 10 == 0) {
                    Menagerie.follow(serverPlayer);
                    Sanctum.refresh(serverPlayer);
                }
            }
        }

        @SubscribeEvent
        public static void exit(PlayerEvent.PlayerLoggedOutEvent playerLoggedOutEvent) {
            Player player = playerLoggedOutEvent.getEntity();
            if (player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)player;
                Menagerie.forget(serverPlayer.m_20148_());
            }
        }

        @SubscribeEvent
        public static void end(ServerStoppedEvent serverStoppedEvent) {
            followers.clear();
            Sanctum.reset();
        }
    }

    public static final class Warden
    extends Monster {
        Warden(EntityType<? extends Warden> entityType, Level level) {
            super(entityType, level);
            this.m_21530_();
        }

        protected void m_8099_() {
            this.f_21345_.m_25352_(0, (Goal)new FloatGoal((Mob)this));
            this.f_21345_.m_25352_(2, (Goal)new MeleeAttackGoal((PathfinderMob)this, 1.04, true));
            this.f_21345_.m_25352_(5, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 20.0f));
            this.f_21346_.m_25352_(1, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
        }

        public void m_8119_() {
            double d;
            double d2;
            double d3;
            super.m_8119_();
            if (this.m_9236_().m_5776_() || this.m_5448_() == null || !this.m_6084_()) {
                return;
            }
            LivingEntity livingEntity = this.m_5448_();
            int n = Menagerie.kind((Entity)this);
            if (this.f_19797_ % (94 + n * 6) == 0 && this.m_20096_() && (d3 = Math.hypot(d2 = livingEntity.m_20185_() - this.m_20185_(), d = livingEntity.m_20189_() - this.m_20189_())) > 1.0 && d3 < 14.0) {
                double d4 = switch (n) {
                    case 1 -> 1.35;
                    case 2 -> -1.35;
                    case 3 -> Math.PI;
                    case 4 -> 0.6;
                    default -> 0.0;
                };
                this.m_20334_((d2 * Math.cos(d4) - d * Math.sin(d4)) * 0.55 / d3, n == 0 || n == 5 ? 0.32 : 0.14, (d2 * Math.sin(d4) + d * Math.cos(d4)) * 0.55 / d3);
            }
        }
    }
}

