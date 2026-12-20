package vn.isekai;

/** Global HUD presentation keys must not swallow keys used by other mods. */
public final class HudShortcutCheck {
    public static void main(String[] args) {
        for (int code : new int[]{72,75,76,86}) {
            if (PactHudKeys.legacyKey(code) != -1) throw new AssertionError("HUD hotkey not unbound: " + code);
        }
        for (int code : new int[]{71,66,77,74,78,-1}) {
            if (PactHudKeys.legacyKey(code) != code) throw new AssertionError("Unrelated key changed: " + code);
        }
        System.out.println("HUD SHORTCUTS PASS");
    }
}
