/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.rpgleveling.client.ClientLevelData
 *  io.redspace.ironsspellbooks.api.registry.AttributeRegistry
 *  io.redspace.ironsspellbooks.player.ClientMagicData
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.client.event.RenderGuiOverlayEvent$Pre
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$RenderTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package vn.isekai;

import com.mojang.blaze3d.systems.RenderSystem;
import com.rpgleveling.client.ClientLevelData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Album;
import vn.isekai.Aurora;
import vn.isekai.BenchLog;
import vn.isekai.Compass;
import vn.isekai.HudLink;
import vn.isekai.HudPrefs;
import vn.isekai.SmartDesk;
import vn.isekai.SmartLog;
import vn.isekai.SmartPanel;
import vn.isekai.SpiritScreen;

@Mod.EventBusSubscriber(modid="isekai", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientHud {
    static final ResourceLocation ART = ResourceLocation.m_135820_((String)"isekai:textures/gui/hud.png");
    static final ResourceLocation PETS = ResourceLocation.m_135820_((String)"isekai:textures/gui/spirits.png");
    static int mode = 0;
    static boolean story;
    static boolean right;

    @SubscribeEvent
    public static void sample(TickEvent.RenderTickEvent renderTickEvent) {
        if (renderTickEvent.phase != TickEvent.Phase.END || !BenchLog.enabled()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean bl = minecraft.f_91074_ != null && minecraft.f_91073_ != null && minecraft.f_91080_ == null && minecraft.m_91302_() && !minecraft.m_91104_();
        BenchLog.GAME.tick(System.nanoTime(), bl ? 1 : 0, -1L);
    }

    static boolean visible(Minecraft minecraft) {
        return mode != 2 && minecraft.f_91074_ != null && minecraft.f_91073_ != null && !minecraft.f_91074_.m_5833_() && !minecraft.f_91066_.f_92062_ && !minecraft.f_91066_.f_92063_ && minecraft.f_91080_ == null && HudLink.current != null;
    }

    @SubscribeEvent
    public static void reset(ClientPlayerNetworkEvent.LoggingOut loggingOut) {
        SmartLog.clear();
        BenchLog.GAME.reset();
        HudLink.current = null;
        HudLink.award = "";
        HudLink.awardAt = 0L;
        Compass.reset();
    }

    @SubscribeEvent
    public static void keys(InputEvent.Key key) {
        String string;
        Minecraft minecraft = Minecraft.m_91087_();
        if (key.getAction() != 1 || (key.getModifiers() & 4) == 0 || minecraft.f_91080_ != null || minecraft.f_91074_ == null) {
            return;
        }
        if (key.getKey() == 71 && HudLink.current != null && minecraft.m_91403_() != null) {
            minecraft.m_91403_().m_246623_("hoi skill");
            return;
        }
        if (key.getKey() == 78 && HudLink.current != null) {
            minecraft.m_91152_((Screen)new SpiritScreen());
            return;
        }
        if (key.getKey() == 66 && HudLink.current != null && minecraft.m_91403_() != null) {
            minecraft.m_91403_().m_246623_("hoi phuc");
            return;
        }
        if (key.getKey() == 86 && HudLink.current != null) {
            minecraft.m_91152_((Screen)new SmartDesk(HudLink.current));
            return;
        }
        if (key.getKey() == 72) {
            mode = (mode + 1) % 3;
            string = (new String[]{"\u0110\u1ea7y \u0111\u1ee7", "G\u1ecdn", "\u1ea8n"})[mode];
        } else if (key.getKey() == 74) {
            story = !story;
            mode = 0;
            string = story ? "\u1ee6y th\u00e1c" : (HudLink.current != null && HudLink.current.island() ? "M\u00e2y \u0110\u00e0o" : "Nhi\u1ec7m v\u1ee5");
        } else if (key.getKey() == 75) {
            right = !right;
            string = right ? "Ch\u1ec9 s\u1ed1 b\u00ean ph\u1ea3i" : "Ch\u1ec9 s\u1ed1 b\u00ean tr\u00e1i";
        } else if (key.getKey() == 76) {
            string = HudPrefs.cycle();
        } else {
            return;
        }
        minecraft.f_91074_.m_5661_((Component)Component.m_237113_((String)("\u00a76ISEKAI \u2022 " + HudPrefs.save(string))), true);
    }

    @SubscribeEvent
    public static void overlay(RenderGuiOverlayEvent.Pre pre) {
        Aurora.overlay(pre);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SubscribeEvent
    public static void render(RenderGuiEvent.Post post) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (!ClientHud.visible(minecraft)) {
            return;
        }
        LocalPlayer localPlayer = minecraft.f_91074_;
        GuiGraphics guiGraphics = post.getGuiGraphics();
        int n = guiGraphics.m_280182_();
        int n2 = guiGraphics.m_280206_();
        if (n < 1 || n2 < 1) {
            return;
        }
        float f = SmartPanel.scale(n, n2);
        long l = System.nanoTime() / 1000000L;
        guiGraphics.m_280168_().m_85836_();
        try {
            guiGraphics.m_280168_().m_85841_(f, f, 1.0f);
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            SmartPanel.draw(new Surface(guiGraphics, minecraft.f_91062_), (int)((float)n / f), (int)((float)n2 / f), f, HudLink.current, mode, story, right, ClientLevelData.level, ClientLevelData.xp, ClientLevelData.xpNeeded, (int)Math.ceil(localPlayer.m_21223_()), (int)Math.ceil(localPlayer.m_21233_()), (int)Math.ceil(localPlayer.m_6103_()), Math.max(0, ClientMagicData.getPlayerMana()), (int)localPlayer.m_21133_((Attribute)AttributeRegistry.MAX_MANA.get()), HudLink.award, l - HudLink.awardAt / 1000000L, l);
        }
        finally {
            guiGraphics.m_280168_().m_85849_();
            RenderSystem.disableBlend();
        }
    }

    static {
        HudPrefs.load();
    }

    @SubscribeEvent
    public static void smart$keys(InputEvent.Key key) {
        SmartLog.keys(key);
    }

    record Surface(GuiGraphics g, Font font) implements Album.Ink
    {
        @Override
        public void box(int n, int n2, int n3, int n4, int n5, int n6) {
            if (n5 == n6) {
                this.g.m_280509_(n, n2, n + n3, n2 + n4, n5);
            } else {
                this.g.m_280024_(n, n2, n + n3, n2 + n4, n5, n6);
            }
        }

        @Override
        public void portrait(int n, int n2, int n3, int n4, boolean bl) {
            RenderSystem.enableBlend();
            this.g.m_280411_(PETS, n2, n3, n4, n4, (float)(48 * n), bl ? 48.0f : 0.0f, 48, 48, 192, 96);
        }

        @Override
        public void sprite(int n, int n2, int n3, int n4, int n5, int n6) {
            RenderSystem.enableBlend();
            this.g.m_280411_(ART, n5, n6, n3, n4, (float)n * 4.0f, (float)n2 * 4.0f, n3 * 4, n4 * 4, 2048, 1024);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void label(String string, int n, int n2, int n3, int n4) {
            int n5 = this.font.m_92895_(string);
            if (n5 <= 0) {
                return;
            }
            float f = Math.min(1.0f, (float)n3 / (float)n5);
            this.g.m_280168_().m_85836_();
            try {
                this.g.m_280168_().m_85841_(f, f, 1.0f);
                this.g.m_280056_(this.font, string, Math.round((float)n / f - (float)n5 * 0.5f), Math.round((float)(n2 + 4) / f - 4.0f), n4, true);
            }
            finally {
                this.g.m_280168_().m_85849_();
            }
        }
    }
}

