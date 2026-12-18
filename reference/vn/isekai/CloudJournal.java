/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package vn.isekai;

import net.minecraft.client.Minecraft;
import vn.isekai.HudLink;
import vn.isekai.SmartDesk;

final class CloudJournal {
    CloudJournal() {
    }

    static void onReply(String string) {
        if (!"md".equals(string) || HudLink.current == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91080_ != null) {
            return;
        }
        SmartDesk.reply.clear();
        SmartDesk.awaiting = string;
        SmartDesk.topic = "Nh\u1eadt tr\u00ecnh";
        ++SmartDesk.replyRevision;
        SmartDesk.show(2);
    }
}

