package vn.isekai.mixin;

import java.util.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.champions.common.capability.ChampionCapability;
import top.theillusivec4.champions.common.rank.RankManager;
import vn.isekai.PactWild;

/** Let Champions own ordinary wild mobs only. Existing star mobs are migrated on
 * load: their old capability, growth and affixes cannot stack with ISEKAI stars. */
@Pseudo
@Mixin(targets="top.theillusivec4.champions.common.ChampionEventsHandler", remap=false)
public abstract class ChampionsTowerMixin {
    @Inject(method="onLivingJoinWorld", at=@At("HEAD"), cancellable=true, require=1)
    private void isekai$keepTowerStats(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        var data=mob.getPersistentData();
        if (!PactWild.managed(mob)&&!vn.isekai.PactMutants.towerElite(mob)) {ci.cancel();return;}
        if(data.m_128451_("ikWildStars")>0){
            if(!mob.m_9236_().m_5776_()){
                float before=mob.m_21233_(),hp=mob.m_21223_();
                data.m_128473_("ChampionsData");
                ChampionCapability.getCapability(mob).ifPresent(champion->{
                    var server=champion.getServer();
                    server.getRank().filter(rank->rank.getTier()>0).ifPresent(rank->
                      rank.getEffects().forEach(pair->mob.m_21195_(pair.m_14418_().get())));
                    // Molten grants this short-lived self effect. Remove it only
                    // if the retiring capability actually held that affix.
                    if(server.getAffixes().stream().anyMatch(a->a.getIdentifier().toString().equals("champions:molten")))
                      mob.m_21195_(net.minecraft.world.effect.MobEffects.f_19607_);
                    server.setAffixes(List.of());
                    server.setRank(RankManager.getEmptyRank());
                });
                UUID hasty=UUID.fromString("28c606d8-9fdf-40b4-9a02-dca3ec1adb5a");
                for(var attribute:ForgeRegistries.ATTRIBUTES.getValues()){
                    var instance=mob.m_21051_(attribute);
                    if(instance==null)continue;
                    for(AttributeModifier modifier:new ArrayList<>(instance.m_22122_()))
                      if(modifier.m_22214_().startsWith("champions:")||modifier.m_22209_().equals(hasty))
                        instance.m_22120_(modifier.m_22209_());
                }
                if(before>0&&mob.m_21233_()!=before)mob.m_21153_(mob.m_21233_()*Math.min(1,hp/before));
            }
            ci.cancel();
            return;
        }
        // Preserve starter safety without imposing a level cap on veterans.
        if(data.m_128451_("rpgleveling_level")<10)ci.cancel();
    }
    @Inject(method="onLivingJoinWorld", at=@At("RETURN"), require=1)
    private void isekai$recordOrdinaryRoll(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (!(event.getEntity() instanceof Mob mob)||mob.m_9236_().m_5776_()||
            (!PactWild.managed(mob)&&!vn.isekai.PactMutants.towerElite(mob))||mob.getPersistentData().m_128451_("ikWildStars")>0||
            mob.getPersistentData().m_128451_("rpgleveling_level")<10)return;
        // The base mod leaves a failed roll empty. Record a tier-0 result to
        // stop relogging/chunk reloads from repeatedly rolling a Champion.
        ChampionCapability.getCapability(mob).ifPresent(champion->{
            if(champion.getServer().getRank().isEmpty())
                champion.getServer().setRank(RankManager.getEmptyRank());
        });
    }
}
