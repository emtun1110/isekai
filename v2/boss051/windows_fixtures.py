"""Adapt proven Launcher 1.0.0 tests to actual 0.3.53 candidate, without altering Launcher source."""
from pathlib import Path
root=Path('v2/launcher100'); dst=Path('work')
p=root/'UpgradeLauncher052Check.java'; s=p.read_text().replace('UpgradeLauncher052Check','UpgradeTower053Check').replace('0.3.52','0.3.53');s=s.replace('"0.3.50","0.3.51")','"0.3.50","0.3.51","0.3.52")');(dst/'UpgradeTower053Check.java').write_text(s)
p=root/'SmartMigration052Check.java';s=p.read_text().replace('SmartMigration052Check','SmartMigration053Check').replace('0.3.52','0.3.53').replace('0.3.51','0.3.52').replace('.51 -> .52','.52 -> .53');(dst/'SmartMigration053Check.java').write_text(s)
p=root/'LauncherPreserveCheck.java';s=p.read_text().replace('LauncherPreserveCheck','LauncherTowerPreserveCheck').replace('0.3.51','0.3.53');(dst/'LauncherTowerPreserveCheck.java').write_text(s)
