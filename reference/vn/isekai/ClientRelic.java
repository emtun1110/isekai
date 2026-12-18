/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.client.event.RenderTooltipEvent$Color
 *  net.minecraftforge.event.entity.player.ItemTooltipEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package vn.isekai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.ClientHud;
import vn.isekai.Rarity;
import vn.isekai.Relics;
import vn.isekai.SkyCard;

@Mod.EventBusSubscriber(modid="isekai", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientRelic {
    static int slot = -1;
    static int prev;
    static long start;

    @SubscribeEvent
    public static void tint(RenderTooltipEvent.Color color) {
        int n = Relics.tier(color.getItemStack());
        if (n == 0) {
            return;
        }
        int n2 = n - 1;
        long l = System.nanoTime() / 1000000L;
        int n3 = n < 6 ? Rarity.LIGHT[n2] : SkyCard.mix(Rarity.LIGHT[n2], -1, (int)(32.0 + 30.0 * Math.sin((double)l * 0.003)));
        color.setBackgroundStart(Rarity.SKY[n2]);
        color.setBackgroundEnd(-66580959);
        color.setBorderStart(n3);
        color.setBorderEnd(Rarity.EDGE[n2]);
    }

    @SubscribeEvent
    public static void lore(ItemTooltipEvent itemTooltipEvent) {
        int n = Relics.tier(itemTooltipEvent.getItemStack());
        if (n == 0) {
            return;
        }
        List list = itemTooltipEvent.getToolTip();
        int n2 = n - 1;
        String string = "\u00a7" + Rarity.CODE[n2];
        ArrayList<MutableComponent> arrayList = new ArrayList<MutableComponent>();
        arrayList.add(Component.m_237113_((String)(string + Rarity.GLYPH[n2] + "  B\u1eacC " + n + "   " + "\u25b0".repeat(n) + "\u00a78" + "\u25b1".repeat(10 - n))));
        arrayList.add(Component.m_237113_((String)("\u00a77V\u1ecdng Tinh \u2022 T\u1ea7ng " + itemTooltipEvent.getItemStack().m_41783_().m_128461_("ikOrigin"))));
        arrayList.add(Component.m_237113_((String)(string + Rarity.EFFECT[n2] + "  \u00a7f" + Rarity.desc(n))));
        arrayList.add(Component.m_237113_((String)String.format(Locale.ROOT, "\u00a7b+%.1f%% c\u00f4ng   \u00a7a+%.1f%% th\u1ee7 \u00a77\u2022 trong th\u00e1p", (double)Rarity.POWER[n2] * 0.4, (double)Rarity.POWER[n2] * 0.2)));
        if (n >= 2) {
            arrayList.add(Component.m_237113_((String)"\u00a77K\u1ebf th\u1eeba b\u1eadc d\u01b0\u1edbi \u2022 N\u1ed9i t\u1ea1i l\u1ea5y b\u1eadc cao nh\u1ea5t"));
        }
        if (n >= 7) {
            arrayList.add(Component.m_237113_((String)(string + "\u2727   \u2501\u2501\u2501   " + Rarity.MOTIF[n2] + "   \u2501\u2501\u2501   \u2727")));
        }
        list.addAll(Math.min(list.size(), 1), arrayList);
    }

    @SubscribeEvent
    public static void clear(ClientPlayerNetworkEvent.LoggingOut loggingOut) {
        slot = -1;
        prev = 0;
    }

    @SubscribeEvent
    public static void change(RenderGuiEvent.Post post) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer localPlayer = minecraft.f_91074_;
        if (localPlayer == null || minecraft.f_91080_ != null) {
            return;
        }
        int n = localPlayer.m_150109_().f_35977_;
        int n2 = Relics.tier(localPlayer.m_21205_());
        long l = System.nanoTime() / 1000000L;
        if (n != slot || prev != n2) {
            slot = n;
            prev = n2;
            start = l;
        }
        if (n2 == 0 || l - start > 2500L || !ClientHud.visible(minecraft)) {
            return;
        }
        GuiGraphics guiGraphics = post.getGuiGraphics();
        int n3 = guiGraphics.m_280182_();
        int n4 = guiGraphics.m_280206_();
        if (n3 < 275 || n4 < 216) {
            return;
        }
        int n5 = n4 > 330 ? n4 - 113 : n4 - 99;
        SkyCard.draw(new ClientHud.Surface(guiGraphics, minecraft.f_91062_), n3 / 2 - 108, n5, n2, l);
    }
}

