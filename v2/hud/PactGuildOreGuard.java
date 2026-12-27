package vn.isekai;
import net.minecraftforge.event.level.BlockEvent;
/** Shares the existing placement ledger with guild mining rewards.
 *  Does not cancel the break or modify ore drops, XP from vanilla mining, or non-ore quests.
 */
final class PactGuildOreGuard {
 static boolean allow(BlockEvent.BreakEvent e){
  return !PactOreProvenance.ore(e.getState())||PactOreProvenance.naturalBreak(e);
 }
}
