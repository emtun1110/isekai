"""Adapt existing Launcher 1.0.0 test fixtures to v0.3.54; no launcher logic changed."""
from pathlib import Path
root=Path('v2/launcher100'); dst=Path('work')
p=root/'UpgradeLauncher052Check.java'; s=p.read_text().replace('UpgradeLauncher052Check','UpgradeStability054Check').replace('0.3.52','0.3.54'); s=s.replace('"0.3.50","0.3.51")','"0.3.50","0.3.51","0.3.52","0.3.53")'); (dst/'UpgradeStability054Check.java').write_text(s)
p=root/'SmartMigration052Check.java'; s=p.read_text().replace('SmartMigration052Check','SmartMigration054Check').replace('0.3.52','0.3.54').replace('0.3.51','0.3.53').replace('.51 -> .52','.53 -> .54'); (dst/'SmartMigration054Check.java').write_text(s)
p=root/'LauncherPreserveCheck.java'; s=p.read_text().replace('LauncherPreserveCheck','LauncherStabilityPreserveCheck').replace('0.3.51','0.3.54'); (dst/'LauncherStabilityPreserveCheck.java').write_text(s)
