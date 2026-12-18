/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package vn.isekai;

import net.minecraft.client.gui.GuiGraphics;
import vn.isekai.Album;
import vn.isekai.ClientHud;
import vn.isekai.Compass;
import vn.isekai.HudLink;
import vn.isekai.Layout;
import vn.isekai.Plan;
import vn.isekai.SmartPanel;

final class Painter {
    static int width;
    static int height;
    static int dx;
    static int dy;
    static int id;
    static boolean flipped;
    static boolean running;
    static Plan.Rect[] slots;
    static GuiGraphics pushed;
    static Plan.Part part;
    static Plan trial;
    static final boolean[] visible;

    Painter() {
    }

    static void invalidate() {
        slots = null;
    }

    static void start(int n, int n2, float f, boolean bl) {
        Painter.end();
        running = Plan.current();
        if (!running) {
            return;
        }
        if ((n -= 16) < 225 || (n2 -= (int)Math.ceil(49.0f / f) + 11) < 115) {
            running = false;
            return;
        }
        if (slots == null || width != n || height != n2 || bl != flipped) {
            width = n;
            height = n2;
            flipped = bl;
            slots = Plan.live.active().solve(n, n2, bl);
        }
    }

    static void finish() {
        if (pushed != null) {
            pushed.m_280168_().m_85849_();
            pushed = null;
        }
        dy = 0;
        dx = 0;
        id = -1;
        part = null;
    }

    static void end() {
        Painter.finish();
        running = false;
    }

    static void group(SmartPanel smartPanel, int n, int n2, int n3) {
        Album.Ink ink;
        if (!running) {
            return;
        }
        Painter.finish();
        id = n;
        part = (Painter.trial == null ? Plan.live.active() : Painter.trial).parts[id];
        Plan.Rect rect = slots[id];
        if (rect == null) {
            dx = -32000;
            return;
        }
        float f = rect.scale();
        if (f != 1.0f && (ink = smartPanel.g) instanceof ClientHud.Surface) {
            ClientHud.Surface surface = (ClientHud.Surface)ink;
            ink = surface.g().m_280168_();
            ink.m_85836_();
            pushed = surface.g();
            ink.m_85841_(f, f, 1.0f);
        }
        dx = Math.round((float)(rect.x() + 8) / f) - smartPanel.x - n2;
        dy = Math.round((float)(rect.y() + 7) / f) - n3;
    }

    static int tint(int n) {
        if (part == null) {
            return n;
        }
        int n2 = (n >>> 24) * Painter.part.alpha / 100;
        int n3 = n & 0xFFFFFF;
        if (Painter.part.hue != 0) {
            int n4 = Math.max(n3 >> 16, Math.max(n3 >> 8 & 0xFF, n3 & 0xFF));
            int n5 = Math.min(n3 >> 16, Math.min(n3 >> 8 & 0xFF, n3 & 0xFF));
            if (n4 > 176 && n4 - n5 > 46) {
                n3 = Plan.COLORS[Painter.part.hue] & 0xFFFFFF;
            }
        }
        return n3 | n2 << 24;
    }

    static void extra(SmartPanel smartPanel, int n) {
        Painter.group(smartPanel, 14 + n, 0, smartPanel.top);
    }

    static boolean[] off() {
        return running ? visible : Layout.off;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void compass(ClientHud.Surface surface, int n, int n2, HudLink.Frame frame, boolean bl, int n3) {
        try {
            Compass.draw(surface, n, n2, frame, bl, n3);
        }
        finally {
            Painter.end();
        }
    }

    static {
        id = -1;
        visible = new boolean[3];
    }
}

