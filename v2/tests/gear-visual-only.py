"""Freeze gameplay/registry data of the published 0.3.18 across the visual release."""
from io import BytesIO
from zipfile import ZipFile
from pathlib import Path
import sys,hashlib
# Actual public server asset, not a hand-generated baseline.
with ZipFile(sys.argv[1]) as outer:
 matches=[n for n in outer.namelist() if n.endswith('/mods/Isekai-0.3.18.jar')]
 assert len(matches)==1
 old=outer.read(matches[0])
assert hashlib.sha256(old).hexdigest()=='3602605b8a0bb6cb643e760710cfe67fe902a6864dac16a9c7c2be2a25183078'
changed_expected={'PactAtlas','PactAwake','PactGearArrowState','PactGearClient','PactGearCombat','PactGearModelClient','PactGearVisualProfile','PactGearVisualFx','PactClientFxBudget','PactWire','PactWire$GearImpact','PactGearArrowState$Impact','mixin/PactGearArmorGlowMixin','mixin/PactGearItemModelMixin'}
with ZipFile(BytesIO(old)) as left, ZipFile(sys.argv[2]) as right:
 a={n for n in left.namelist() if n.endswith('.class')};b={n for n in right.namelist() if n.endswith('.class')}
 assert a<=b,('removed classes',a-b)
 changed={n for n in a if left.read(n)!=right.read(n)}
 allowed={'vn/isekai/'+n+'.class' for n in changed_expected}
 assert changed<=allowed,('nonvisual bytecode changed',changed-allowed)
 new=b-a
 assert all(n.startswith(('vn/isekai/PactGearAudio','vn/isekai/PactGearArmorDetails','vn/isekai/PactGearArmorDetailClient','vn/isekai/PactGearDropVisualProfile','vn/isekai/PactGearDropVisualClient','vn/isekai/PactGearGuiLod','vn/isekai/PactGearGuiLodProfile','vn/isekai/mixin/PactGearLootBeamMixin','vn/isekai/PactGearFxPlan','vn/isekai/PactGearClient$','vn/isekai/PactGearArrowState$','vn/isekai/mixin/PactGearWingsMixin')) for n in new),new
 # Data pack contents, recipes, loot tables and unrelated resource files are byte identical.
 data={n for n in left.namelist() if n.startswith('data/')}
 assert data=={n for n in right.namelist() if n.startswith('data/')}
 assert all(left.read(n)==right.read(n) for n in data),'data packs altered'
 print('GEAR VISUAL ONLY BYTECODE PASS',len(a-changed),'UNCHANGED CLASSES',len(changed),'APPROVED CHANGED',len(new),'NEW COSMETIC CLASSES',len(data),'EXACT DATAPACK FILES')
