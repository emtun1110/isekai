/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 */
package vn.isekai;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import vn.isekai.ClientHud;

final class SmartText {
    SmartText() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void draw(ClientHud.Surface surface, String string, int n, int n2, int n3, int n4, boolean bl) {
        Font font = surface.font();
        GuiGraphics guiGraphics = surface.g();
        int n5 = font.m_92895_(string);
        if (n5 <= 0 || n3 <= 0) {
            return;
        }
        if (n5 <= n3) {
            guiGraphics.m_280056_(font, string, bl ? n - n5 : n, n2, n4, true);
            return;
        }
        float f = (float)n3 / (float)n5;
        int n6 = bl ? n - n3 : n;
        PoseStack poseStack = guiGraphics.m_280168_();
        poseStack.m_85836_();
        try {
            poseStack.m_85841_(f, f, 1.0f);
            guiGraphics.m_280056_(font, string, Math.round((float)n6 / f), Math.round((float)(n2 + 4) / f - 4.0f), n4, true);
        }
        finally {
            poseStack.m_85849_();
        }
    }
}

