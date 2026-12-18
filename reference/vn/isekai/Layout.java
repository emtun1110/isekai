/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.ScreenEvent$Closing
 *  net.minecraftforge.client.event.ScreenEvent$MouseDragged$Pre
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package vn.isekai;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vn.isekai.Arena;
import vn.isekai.ClientHud;
import vn.isekai.HudPrefs;
import vn.isekai.Pulse;
import vn.isekai.SmartPanel;
import vn.isekai.Studio;

@Mod.EventBusSubscriber(modid="isekai", value={Dist.CLIENT})
public final class Layout
extends Screen {
    static final Path path = Path.of("config", "isekai-raid.properties");
    static final double[] dx = new double[]{-1.0, -1.0, -1.0};
    static final double[] dy = new double[]{-1.0, -1.0, -1.0};
    static final boolean[] off = new boolean[3];
    static final int[] heights = new int[]{35, 34, 33};
    static final String[] names = new String[]{"M\u1ee4C TI\u00caU  /  BOSS", "C\u1ea2NH B\u00c1O  /  PH\u1ea2N K\u00cdCH", "S\u00c1T TH\u01af\u01a0NG  /  COMBO"};
    static final int[] colors = new int[]{-11653, -36731, -8925697};
    static Pulse.Note drawn;
    int w;
    int h;
    int pick = -1;
    double ox;
    double oy;

    static int x(int n, int n2, boolean bl) {
        return dx[n] >= 0.0 ? (int)(Math.min(1.0, dx[n]) * (double)(n2 - 182)) : (bl ? 8 : n2 - 190);
    }

    static int y(int n, int n2) {
        return dy[n] >= 0.0 ? (int)(Math.min(1.0, dy[n]) * (double)(n2 - heights[n])) : 60 + n * 39;
    }

    static void save() {
        Properties properties = new Properties();
        for (int i = 0; i < 3; ++i) {
            properties.setProperty("x" + i, "" + dx[i]);
            properties.setProperty("y" + i, "" + dy[i]);
            properties.setProperty("hide" + i, "" + off[i]);
        }
        try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
            properties.store(outputStream, "ISEKAI 6");
        }
        catch (Exception exception) {
            System.err.println("ISEKAI HUD " + String.valueOf(exception));
        }
    }

    @SubscribeEvent
    public static void particles(TickEvent.ClientTickEvent clientTickEvent) {
        if (clientTickEvent.phase != TickEvent.Phase.END) {
            return;
        }
        Pulse.Note note = Pulse.warning;
        if (note == null || note.kind() < 0 || note == drawn || System.nanoTime() >= Pulse.until) {
            return;
        }
        drawn = note;
        LocalPlayer localPlayer = Minecraft.m_91087_().f_91074_;
        if (localPlayer == null) {
            return;
        }
        Level level = localPlayer.m_9236_();
        if (!level.m_46472_().m_135782_().toString().equals("isekai:tower")) {
            return;
        }
        int n = note.kind();
        int n2 = note.aux() - note.x();
        int n3 = note.z();
        for (int i = -8; i <= 8; i += 2) {
            for (int j = -8; j <= 8; j += 2) {
                if (!Arena.danger(n, i, j, n2, n3)) continue;
                level.m_7106_((ParticleOptions)ParticleTypes.f_123744_, (double)note.x() + 0.5 + (double)i, 80.14, 0.5 + (double)j, 0.0, 0.008, 0.0);
            }
        }
    }

    public Layout() {
        super((Component)Component.m_237113_((String)"B\u1ed1 tr\u00ed HUD"));
    }

    @SubscribeEvent
    public static void key(InputEvent.Key key) {
        if (key.getKey() != 72 || key.getAction() != 1 || (key.getModifiers() & 2) == 0) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            minecraft.m_91152_((Screen)new Layout());
        }
    }

    public boolean m_7043_() {
        return false;
    }

    public void m_88315_(GuiGraphics guiGraphics, int n, int n2, float f) {
        this.w = guiGraphics.m_280182_();
        this.h = guiGraphics.m_280206_();
        Minecraft minecraft = Minecraft.m_91087_();
        ClientHud.Surface surface = new ClientHud.Surface(guiGraphics, minecraft.f_91062_);
        surface.box(0, 0, this.w, this.h, -1341780706, -972022986);
        SmartPanel smartPanel = new SmartPanel(surface, surface.font(), 6, 5);
        smartPanel.txt("HUD   \u2022   K\u00e9o tr\u00e1i \u0111\u1ec3 di chuy\u1ec3n, chu\u1ed9t ph\u1ea3i \u0111\u1ec3 \u1ea9n/hi\u1ec7n", 1, 5, this.w - 14, -461057);
        smartPanel.txt("\u0110\u1eb7t l\u1ea1i", 1, this.h - 15, 70, -11653);
        smartPanel.txt("\u0110\u1ed5i c\u1ee1", 81, this.h - 15, 70, -8925697);
        smartPanel.end("Esc  \u2022  L\u01b0u", this.w - 13, this.h - 15, 90, -7932724);
        float f2 = SmartPanel.scale(this.w, this.h);
        for (int i = 0; i < 3; ++i) {
            int n3 = (int)((float)Layout.x(i, (int)((float)this.w / f2), ClientHud.right) * f2);
            int n4 = (int)((float)Layout.y(i, (int)((float)this.h / f2)) * f2);
            int n5 = off[i] ? -7301460 : colors[i];
            int n6 = (int)(182.0f * f2);
            int n7 = (int)((float)heights[i] * f2);
            surface.box(n3, n4, n6, n7, -14931387, -15655886);
            surface.box(n3, n4, n6, 2, n5, n5);
            new SmartPanel(surface, surface.font(), n3, n4).txt((off[i] ? "\u1ea8N  " : "") + names[i], 4, n4 + Math.max(2, (n7 - 8) / 2), n6 - 8, n5);
        }
    }

    public boolean m_6375_(double d, double d2, int n) {
        this.pick = -1;
        float f = SmartPanel.scale(this.w, this.h);
        if (d2 > (double)(this.h - 20) && d < 155.0) {
            if (d < 78.0) {
                for (int i = 0; i < 3; ++i) {
                    Layout.dy[i] = -1.0;
                    Layout.dx[i] = -1.0;
                    Layout.off[i] = false;
                }
                Layout.save();
            } else {
                HudPrefs.cycle();
            }
            return true;
        }
        for (int i = 2; i >= 0; --i) {
            int n2 = Layout.x(i, (int)((float)this.w / f), ClientHud.right);
            int n3 = Layout.y(i, (int)((float)this.h / f));
            if (!(d / (double)f >= (double)n2) || !(d / (double)f < (double)(n2 + 182)) || !(d2 / (double)f >= (double)n3) || !(d2 / (double)f < (double)(n3 + heights[i]))) continue;
            if (n == 1) {
                Layout.off[i] = !off[i];
                Layout.save();
            } else {
                this.pick = i;
                this.ox = d / (double)f - (double)n2;
                this.oy = d2 / (double)f - (double)n3;
            }
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void drag(ScreenEvent.MouseDragged.Pre pre) {
        Studio.move(pre.getScreen(), pre.getMouseX(), pre.getMouseY(), pre.getMouseButton());
        Screen screen = pre.getScreen();
        if (screen instanceof Layout) {
            Layout layout = (Layout)screen;
            if (layout.pick >= 0 && pre.getMouseButton() == 0) {
                int n = layout.pick;
                float f = SmartPanel.scale(layout.w, layout.h);
                Layout.dx[n] = Math.max(0.0, Math.min(1.0, (pre.getMouseX() / (double)f - layout.ox) / (double)((float)layout.w / f - 182.0f)));
                Layout.dy[n] = Math.max(0.0, Math.min(1.0, (pre.getMouseY() / (double)f - layout.oy) / (double)((float)layout.h / f - (float)heights[n])));
            }
        }
    }

    @SubscribeEvent
    public static void close(ScreenEvent.Closing closing) {
        if (closing.getScreen() instanceof Layout) {
            Layout.save();
        }
    }

    static {
        try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
            Properties properties = new Properties();
            properties.load(inputStream);
            for (int i = 0; i < 3; ++i) {
                Layout.dx[i] = Double.parseDouble(properties.getProperty("x" + i, "-1"));
                Layout.dy[i] = Double.parseDouble(properties.getProperty("y" + i, "-1"));
                Layout.off[i] = Boolean.parseBoolean(properties.getProperty("hide" + i));
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

