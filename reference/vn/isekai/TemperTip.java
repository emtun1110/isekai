/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.event.entity.player.ItemTooltipEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Artisan;
import vn.isekai.Dawn;
import vn.isekai.Economy;
import vn.isekai.Season;
import vn.isekai.Temper;

@Mod.EventBusSubscriber(modid="isekai", value={Dist.CLIENT})
public final class TemperTip {
    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent itemTooltipEvent) {
        ItemStack itemStack = itemTooltipEvent.getItemStack();
        int n = Economy.plus(itemStack);
        if (!Economy.gear(itemStack)) {
            return;
        }
        itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a7bNg\u1ecdc " + Dawn.holes(itemStack) + "/" + Dawn.cap(itemStack) + " \u2022 H\u1ecfa " + Dawn.read(itemStack, "Fire") + " \u2022 B\u0103ng " + Dawn.read(itemStack, "Ice") + " \u2022 T\u1ea9y " + Dawn.read(itemStack, "Roll") + "/6")));
        itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a7eX\u01b0\u1edfng \u2022 C\u00f4ng +" + Season.fmt(Dawn.points(itemStack, true) % 1000) + " \u2022 Th\u1ee7 +" + Season.fmt(Dawn.points(itemStack, false) % 1000))));
        int n2 = Dawn.read(itemStack, "Seal");
        String string = (Dawn.read(itemStack, "Awake") == 1 ? "Th\u1ee9c t\u1ec9nh  " : "") + (n2 == 1 ? "\u1ea4n Nh\u1eadt  " : (n2 == 2 ? "\u1ea4n Nguy\u1ec7t  " : "")) + (Dawn.read(itemStack, "Lock") == 1 ? "\u0110\u00e3 kh\u00f3a" : "");
        if (!string.isBlank()) {
            itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a7d" + string)));
        }
        int n3 = Artisan.read(itemStack, "skyClass");
        int n4 = Artisan.read(itemStack, "skyElement");
        int n5 = Artisan.read(itemStack, "skyTrail");
        if (n3 > 0 && n3 < Artisan.J.length) {
            itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a76B\u1ed9 ngh\u1ec1 \u2022 " + Artisan.J[n3])));
        }
        if (n4 > 0 && n4 < Artisan.E.length) {
            itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a73Nguy\u00ean t\u1ed1 \u2022 " + Artisan.E[n4])));
        }
        if (n5 > 0 && n5 < Artisan.SKIN.length) {
            itemTooltipEvent.getToolTip().add(Component.m_237113_((String)("\u00a7dV\u1ec7t s\u00e1ng \u2022 " + Artisan.SKIN[n5])));
        }
        if (n == 0) {
            return;
        }
        List list = itemTooltipEvent.getToolTip();
        for (int i = 1; i < list.size(); ++i) {
            if (!((Component)list.get(i)).getString().startsWith("\u2726 R\u00e8n sao +" + n + " / ") || n >= 10) continue;
            list.set(i, Component.m_237113_((String)("\u00a7b" + Temper.line(itemStack, n, Temper.fails(itemStack)))));
            return;
        }
    }
}

