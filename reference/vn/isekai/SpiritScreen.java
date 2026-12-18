/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientPacketListener
 *  net.minecraft.network.chat.Component
 */
package vn.isekai;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import vn.isekai.Album;
import vn.isekai.ClientHud;
import vn.isekai.HudLink;
import vn.isekai.Spirits;

final class SpiritScreen
extends Screen {
    private int page;
    private int pending = -1;

    SpiritScreen() {
        super((Component)Component.m_237113_((String)"Linh Th\u00fa Du K\u00fd"));
    }

    public boolean m_7043_() {
        return false;
    }

    int left() {
        return (this.f_96543_ - 306) / 2;
    }

    int top() {
        return (this.f_96544_ - 214) / 2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void m_88315_(GuiGraphics guiGraphics, int n, int n2, float f) {
        HudLink.Frame frame = HudLink.current;
        if (frame == null) {
            this.m_7379_();
            return;
        }
        this.m_280273_(guiGraphics);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        try {
            Album.draw(new ClientHud.Surface(guiGraphics, this.f_96547_), frame.spirits(), this.page, this.left(), this.top(), Album.hit(this.page, n - this.left(), n2 - this.top()), this.pending, System.nanoTime() / 1000000L);
        }
        finally {
            RenderSystem.disableBlend();
        }
    }

    public boolean m_6375_(double d, double d2, int n) {
        if (n != 0 || HudLink.current == null) {
            return false;
        }
        int n2 = Album.hit(this.page, (int)d - this.left(), (int)d2 - this.top());
        if (n2 == 99) {
            this.m_7379_();
            return true;
        }
        if (n2 == 21 || n2 == 22) {
            this.page = n2 == 22 ? (this.page == 0 ? 3 : (this.page == 3 ? 4 : 0)) : (this.page == 0 ? 4 : (this.page == 4 ? 3 : 0));
            this.pending = -1;
            return true;
        }
        if (n2 >= 70 && n2 <= 72) {
            this.page = n2 - 70;
            this.pending = -1;
            return true;
        }
        if (this.page == 1 && n2 >= 30) {
            this.pending = n2 - 30;
            return true;
        }
        Object object = null;
        Spirits.State state = HudLink.current.spirits();
        if ((this.page == 0 || this.page >= 3) && n2 >= 0 && n2 < 12 && state.open(n2)) {
            object = "ban" + (n2 + 1);
        } else if (n2 == 20 && state.cd() == 0) {
            object = "phuc";
        } else if (this.page == 2 && n2 >= 30 && n2 < 38) {
            int n3 = n2 - 30;
            if (this.pending != n3) {
                this.pending = n3;
                return true;
            }
            if (state.seeds() >= Spirits.COST[n3]) {
                object = "hat" + (n3 + 1);
            }
            this.pending = -1;
        } else {
            this.pending = -1;
        }
        ClientPacketListener clientPacketListener = Minecraft.m_91087_().m_91403_();
        if (clientPacketListener != null && object != null) {
            this.m_7379_();
            clientPacketListener.m_246623_("hoi " + (String)object);
        }
        return true;
    }
}

