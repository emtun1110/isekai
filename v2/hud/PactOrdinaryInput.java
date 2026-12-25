package vn.isekai;
/** The native Forge input is not the authoritative Better Combat swing event.
 * Mining is a block input, whereas an actual Better Combat attack is delivered
 * after its own upswing/target processing even when no entity was hit. */
final class PactOrdinaryInput {
 static boolean vanilla(boolean betterCombatOwnsWeapon,boolean blockHit){return !betterCombatOwnsWeapon&&!blockHit;}
 static boolean actual(boolean local,boolean valid,boolean bow,boolean offhand,boolean launch){return local&&valid&&!bow&&!(offhand&&launch);}
}
