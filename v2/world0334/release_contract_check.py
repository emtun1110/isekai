from pathlib import Path
import sys
root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root))
import release_assets as r
assert len(r.assets('0.3.34'))==8,'0.3.34 includes 2 Smart archives'
assert len(r.verify(Path(sys.argv[1]),'0.3.33'))==10,'prior official preserved'
assert len(r.external_pins('0.3.34'))==3,'YSM mandatory alongside existing dependencies'
assert len(r.external_pins('0.3.33'))==2,'prior dependency manifest preserved'
print('WORLD 0334 RELEASE CONTRACT PASS')
