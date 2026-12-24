from zipfile import ZipFile
from pathlib import Path
from hashlib import sha256
import io,json,sys
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import release_assets
from key_profile import profile
d=Path(sys.argv[1])
files=release_assets.verify(d,'0.3.20')
assert len(files)==10
print("10 verified files")
mods=[];jars=[]
for file in files:
 p=Path(file)
 if p.suffix not in ('.mrpack','.zip'):continue
 with ZipFile(p) as z:
  assert z.testzip()==None and len(z.namelist())==len(set(z.namelist()))
  if p.name=='SUA-RPG.zip':continue
  mod={}
  for n in z.namelist():
   if '/mods/' in n and n.endswith('.jar'):
    data=z.read(n)
    with ZipFile(io.BytesIO(data)) as jar:
     assert jar.testzip() is None
     if n.endswith('/Isekai-0.3.20.jar'):
      assert jar.read('META-INF/mods.toml').count(b'version="0.3.20"')==2
      assert 'N mở Sổ Dị Giới'.encode() in jar.read('META-INF/mods.toml')
      for c in ('PactGearIdentity','PactLegacyIdentity','PactVictory','PactConversionMath','PactConversionCap','PactWildRanged','PactWild','PactWildBalance','PactWildEvents','PactTerrain','TowerLayout','PactCheckpoint','TowerProfiles','PactAscent','PactPantheon','PactShadowDashPlan','PactShadowStarFx','PactShadowCatalog','PactShadowUltimateMath','PactCareerCatalog','PactCareerRuntime','PactCareerSignature','PactCareerFxPlan','PactShadowFxPlan','PactShadowFxClient','PactClientFxBudget','PactGearCatalog','PactGearAffixes','PactGearCombat','PactGearClient','PactGearCooldown','PactGearDurability','PactGearDurabilityClient','PactGearVisualProfile','PactGearArrowState','PactGearVisualFx','PactGearModelClient','PactAppraisal','PactAppraisalScreen','PactAppraisalShop','PactAppraisalLayout','PactUiInput','PactFxFair','PactTooltipBounds','PactPartyJobs','PactPartyJobRules','PactBossMotionPlan','PactBossFxPlan','PactBossFxClient'):
       assert 'vn/isekai/'+c+'.class' in jar.namelist()
      assert b'recover' in jar.read('vn/isekai/PactTerrain.class')
      assert b'commonPhase' in jar.read('vn/isekai/PactAscent.class')
      config=json.loads(jar.read('isekai.structures.mixins.json'))
      for mixin in ('PactGearSmithingMixin','PactGearRepairMixin','PactGearAnvilMixin','PactGearGrindstoneMixin','PactGearCraftingMixin','PactGearCuttingMixin','PactGearFusionMixin','PactWildConversionMixin','PactWildSlimeMixin','PactGearBowLaunchMixin','PactGearCrossbowLaunchMixin','PactGearSmithingTrimMixin'):
       assert mixin in config['mixins'] and 'vn/isekai/mixin/'+mixin+'.class' in jar.namelist()
      assert b'PactVictory' in jar.read('vn/isekai/Isekai.class')
      assert b'PactConversionCap' in jar.read('vn/isekai/Shop14.class')
      assert b'PactVictory' in jar.read('vn/isekai/Dawn.class') and b'PactGearIdentity' in jar.read('vn/isekai/Dawn.class')
      assert not any('ForgeCheck' in name or 'ConversionMathCheck' in name or 'Upgrade222' in name or 'CareerCombatForgeCheck' in name or 'MobLevelForgeCheck' in name or 'RoundRetryForgeCheck' in name or 'GearAffixForgeCheck' in name or 'AppraisalForgeCheck' in name or 'PartyJobForgeCheck' in name for name in jar.namelist())
      overrides=json.loads(jar.read('assets/minecraft/models/item/knowledge_book.json'))['overrides']
      models={o['predicate']['custom_model_data']:o['model'] for o in overrides if 731000<=o['predicate']['custom_model_data']<731100}
      assert len(models)==100 and len(set(models.values()))==100
      masks=[json.loads(jar.read('assets/isekai/models/'+m.split(':')[1]+'.json')) for m in models.values()]
      assert len({str([(box['from'],box['to']) for box in m['elements']]) for m in masks})==100
      assert b'ik_mask_' in jar.read('vn/isekai/PactTowerVariety.class')
      assert b'@a[distance=..38] slowness' in jar.read('vn/isekai/Isekai.class')
      jars.append(sha256(data).hexdigest())
    mod[n.split('/')[-1]]=sha256(data).hexdigest()
  if p.suffix=='.mrpack':
   assert json.loads(z.read('modrinth.index.json'))['versionId']=='0.3.20'
   opts=dict(line.split(':',1) for line in z.read('overrides/options.txt').decode().splitlines() if ':' in line)
   assert all(opts.get('key_'+k)==v for k,v in profile().items())
  assert 'champions-forge-1.20.1-2.1.10.2.jar' in mod
  if len(mod)>2:mods.append(mod)
assert len(jars)==4 and len(set(jars))==1
assert len(mods)==2 and mods[1].items()<=mods[0].items()
print('Client/server',*[len(m) for m in mods],jars[0])
