/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.NbtIo
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 */
package vn.isekai;

import java.io.File;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vn.isekai.Isekai;
import vn.isekai.Journey;

final class CommissionFix2 {
    private static final BigInteger CEILING = BigInteger.valueOf(500L);
    private static final String PAID = "vtCom2Credit";
    private static final String PENDING = "vtCom2Pending";
    private static final String INIT = "vtCom2Applied";

    CommissionFix2() {
    }

    static int mask(BigInteger bigInteger) {
        int n = Math.max(0, bigInteger.min(CEILING).intValue() / 25 - 4);
        return (1 << n) - 1;
    }

    private static int evidence(Path path, UUID uUID, BigInteger bigInteger, BigInteger bigInteger2) {
        try {
            Path path2 = path.resolve("isekai-before-fix1").resolve(String.valueOf(uUID) + ".dat");
            if (!Files.isRegularFile(path2, new LinkOption[0])) {
                return 0;
            }
            CompoundTag compoundTag = NbtIo.m_128937_((File)path2.toFile());
            if (!compoundTag.m_128403_("UUID") || !uUID.equals(compoundTag.m_128342_("UUID"))) {
                return 0;
            }
            Journey journey = new Journey(compoundTag.m_128469_("ForgeData").m_128469_("PlayerPersisted").m_128469_("isekai"));
            BigInteger bigInteger3 = journey.read("lastCommission");
            if (bigInteger3.compareTo(CEILING) > 0 && bigInteger3.compareTo(bigInteger) <= 0 && journey.best().compareTo(bigInteger3) >= 0) {
                return 65535;
            }
            if (bigInteger3.signum() == 0 && journey.read("life").equals(bigInteger2) && journey.depth().compareTo(bigInteger) < 0) {
                return CommissionFix2.mask(journey.depth());
            }
        }
        catch (Exception exception) {
            System.err.println("[ISEKAI Fix2] Snapshot skipped for " + String.valueOf(uUID) + " (" + exception.getClass().getSimpleName() + ")");
        }
        return 0;
    }

    private static boolean fromOriginal(Path path) {
        try {
            Path path2 = path.resolve("isekai-commission-origin.txt");
            return Files.isRegularFile(path2, new LinkOption[0]) && Files.readString(path2).strip().equals("original-610");
        }
        catch (Exception exception) {
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int reconcile(CompoundTag compoundTag, UUID uUID, Path path) {
        CompoundTag compoundTag2 = compoundTag;
        synchronized (compoundTag2) {
            boolean bl = !compoundTag.m_128471_(INIT);
            int n = compoundTag.m_128451_(PENDING) & 0xFFFF;
            if (!bl && n == 0) {
                return 0;
            }
            Journey journey = new Journey(compoundTag);
            BigInteger bigInteger = journey.read("lastCommission");
            BigInteger bigInteger2 = bl ? bigInteger : journey.read("vtCom2OriginalLast");
            BigInteger bigInteger3 = bl ? journey.read("life") : journey.read("vtCom2OriginalLife");
            int n2 = bl ? CommissionFix2.mask(journey.best()) : n;
            int n3 = 0;
            if (bl) {
                n3 = n2 & ~CommissionFix2.mask(bigInteger2);
                n = n2 & CommissionFix2.mask(bigInteger2);
                if (bigInteger2.signum() > 0 && bigInteger2.compareTo(CEILING) <= 0) {
                    n &= ~(CommissionFix2.mask(bigInteger2) ^ CommissionFix2.mask(bigInteger2.subtract(BigInteger.ONE)));
                } else if (bigInteger2.compareTo(CEILING) > 0 && CommissionFix2.fromOriginal(path)) {
                    n3 = n2;
                    n = 0;
                }
            }
            if (n != 0) {
                n3 |= n & CommissionFix2.evidence(path, uUID, bigInteger2, bigInteger3);
            }
            int n4 = compoundTag.m_128451_(PAID) & 0xFFFF;
            n &= ~((n3 &= ~n4) | n4);
            if (!bl && n3 == 0) {
                return 0;
            }
            int n5 = Integer.bitCount(n3);
            if (n5 > 0) {
                BigInteger bigInteger4 = journey.read("coin").add(BigInteger.valueOf((long)n5 * 95L));
                BigInteger bigInteger5 = journey.read("starlight").add(BigInteger.valueOf((long)n5 * 40L));
                BigInteger bigInteger6 = journey.read("seeds").add(BigInteger.valueOf((long)n5 * 2L));
                int n6 = 125 + 25 * (31 - Integer.numberOfLeadingZeros(n3));
                journey.save("coin", bigInteger4);
                journey.save("starlight", bigInteger5);
                journey.save("seeds", bigInteger6);
                journey.save("lastCommission", bigInteger.max(BigInteger.valueOf(n6)));
                compoundTag.m_128405_(PAID, n4 | n3);
            }
            if (bl && n != 0) {
                journey.save("vtCom2OriginalLast", bigInteger2);
                journey.save("vtCom2OriginalLife", bigInteger3);
            }
            compoundTag.m_128405_(PENDING, n);
            compoundTag.m_128379_(INIT, true);
            return n5;
        }
    }

    static void login(ServerPlayer serverPlayer) {
        try {
            CompoundTag compoundTag = Isekai.data((Player)serverPlayer);
            UUID uUID = Isekai.id((Entity)serverPlayer);
            boolean bl = !compoundTag.m_128471_(INIT);
            int n = CommissionFix2.reconcile(compoundTag, uUID, Path.of("config", new String[0]));
            if (n > 0) {
                String string = "\u00a7a\u0110\u00e3 b\u00f9 " + n + " m\u1ed1c \u1ee7y th\u00e1c \u2022 +" + 95 * n + " xu, +" + 40 * n + " \u00e1nh sao, +" + 2 * n + " H\u1ea1t sao.";
                Isekai.say(serverPlayer, string);
                System.out.println("[ISEKAI Fix2] " + String.valueOf(uUID) + " credited=" + n + " mask=" + compoundTag.m_128451_(PAID));
            }
            if (bl && compoundTag.m_128451_(PENDING) != 0) {
                System.out.println("[ISEKAI Fix2] " + String.valueOf(uUID) + " unverified history; no duplicate award. See 00-DOC-TRUOC.txt.");
            }
        }
        catch (RuntimeException runtimeException) {
            System.err.println("[ISEKAI Fix2] Backfill skipped; check player data: " + String.valueOf(runtimeException));
        }
    }
}

