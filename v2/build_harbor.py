"""Upgrade the verified 0.1.1 release, including its generated index and Maya views."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, json, os, re, shutil, subprocess, sys
from tempfile import TemporaryDirectory
ROOT=Path(__file__).resolve().parents[1]
NEW='0.3.20'
base,server=map(lambda x:Path(x).resolve(),sys.argv[1:3])
with ZipFile(base) as z:
    assert hashlib.sha256(b''.join(n.encode()+b'\0'+hashlib.sha256(z.read(n)).digest() for n in sorted(z.namelist()))).hexdigest()=='cfce1a3168972d4bdfa01a489cd4cbeca801e646bca17bae1f3cd8a8ca07b552'
os.chdir(ROOT)
out=Path('output/V2')
classes=out/'classes341'
# Never retain stale generated nested classes across candidate builds.
if classes.exists(): shutil.rmtree(classes)
classes.mkdir(parents=True,exist_ok=True)
lib=server/'libraries'
forge=list(lib.glob('net/minecraftforge/forge/*/*-server.jar'))
assert len(forge)==1
cp=os.pathsep.join(map(str,[base,*forge,*sorted(lib.rglob('*.jar')),*sorted((server/'mods').glob('irons_spellbooks-*.jar')),*sorted((server/'mods').glob('rpgleveling-*.jar')),*sorted((server/'mods').glob('curios-*.jar')),*sorted((server/'mods').glob('FarmersDelight-*.jar')),*sorted((server/'mods').glob('L_Enders_Cataclysm-*.jar'))]))
xaero=Path(os.environ.get('ISEKAI_XAERO_DEPS','work/xaero'))
xaero_jars=[xaero/'xaerominimap-forge-1.20.1-26.6.0.jar',xaero/'xaeroworldmap-forge-1.20.1-1.47.0.jar']
assert all(p.is_file() for p in xaero_jars), "Extract pinned Xaero jars from the official v0.1.18 client pack into work/xaero"
cp+=os.pathsep+os.pathsep.join(map(str,xaero_jars))+os.pathsep+str(Path('work/champions.jar').resolve())
ecj=Path('work/ecj.jar')
assert hashlib.sha256(ecj.read_bytes()).hexdigest()=='97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'
stubs=sorted(Path('work/v65/stubs').glob('*.java'))
keep={"PactVictory","PactCheckpoint",'PactSafe','PactStatus','PactFrontier','PactSaga','PactAscent','PactEncounter','PactSummit','PactHarbor','PactHarborScreen','PactIsles','PactEstate','PactBloom','PactWire','PactAtlas','PactAwake','PactFeature','PactChallenge','PactTowerMenu','PactInspect','PactMayDao','PactMayaViews','PactMenuHub','Pact','PactKeys','PactOverlay','PactSkillPulse','PactMenuFlow','PactNpcActors','PactNpcRoutine','PactTreeBalance','PactTreeMap','PactTreeReset','PactTreeReply','PactTreeServer','PactTreeScreen','PactTreeTxn','PactTreeImpact','PactTreeEffects','PactTreeOffense','PactTreeOffenseMath','PactTreeRange','PactTreeProtection','PactTreeAid','PactRescue','PactTreeCadence','PactTreeCadenceMath','PactTreeTechnique','PactTreeTechniqueMath','PactTreeCooldown','PactTreeCharge','PactTreeRemaining','PactTreeRemainingMath','PactHomeReturn','PactSkillSlots'}
keep.update(("PactKeyProfile","PactKeyProfileClient"))
keep.update(("PactGift",'PactAurora','PactLayout','PactGearDetail','PactSkillInfo','PactPing','PactPingXaero','PactPingTarget','PactPingAccent','PactStore','PactAtlasIcons','PactJobSkills','PactJobCombat'))
keep.add("PactHeritage")
keep.add("PactReturn")
keep.update(("PactWild","PactWildEvents","PactWildBalance","PactWildRanged"))
keep.update(("PactEvolution","PactChapters","PactSignals"))
keep.add("PactNebula")
keep.update(("PactRegions","PactSky","PactPantheon"))
keep.update(('PactSkillActiveHud','PactTravel','PactTravelServer'))
keep.update(p.stem for p in Path('v2/hud').glob('PactShadow*.java'))
keep.update(p.stem for p in Path('v2/hud').glob('PactCareer*.java'))
keep.add("PactClientFxBudget")
keep.update(("PactPartyJobs","PactPartyJobRules"))
keep.update(("PactTerrain","TowerLayout"))
keep.update(('Titan','PactBossScale','PactBossFocus','PactBossMotionPlan','PactBossFxPlan','PactBossFxClient'))
keep.add('PactAlbum')
keep.update(('PactGearCatalog','PactGearAffixes','PactGearCombat','PactGearLoot','PactGearClient','PactAppraisal','PactAppraisalMath','PactAppraisalScreen','PactOrbit'))
keep.update(('PactGearCooldown','PactGearDurability','PactGearDurabilityClient','PactGearIdentity'))
keep.update(('PactAppraisalShop','PactAppraisalLayout'))
keep.update(('PactUiInput','PactFxFair','PactTooltipBounds','PactMarket','PactLegacyIdentity'))
keep.update(('PactDailyMarket','PactDailyShop','PactConversionMath','PactConversionCap'))
keep.update(('PactGearVisualProfile','PactGearArrowState','PactGearVisualFx','PactGearModelClient','PactGearAudio','PactGearFxPlan','PactGearArmorDetails','PactGearArmorDetailClient','PactGearDropVisualProfile','PactGearDropVisualClient','PactGearGuiLod','PactGearGuiLodProfile'))
keep.update(('CelestialForge','CelestialPlumes','CelestialWardrobe','CelestialCombatProfile','CelestialFxMotion','CelestialFxPreferences','CelestialFxSettings','CelestialFxScreen'))
src=[Path('v2/hud')/(x+'.java') for x in sorted(keep)]
# Compile the pure profile API for the boss scene plan; the tower patch installs its class later.
src.append(Path('v2/hud/TowerProfiles.java'))
subprocess.run([sys.executable,'v2/build.py','--features'],check=True)
src.extend(sorted(Path('v2/hud').glob('Shadow*Mixin.java')))
src.extend(sorted(Path('v2/hud').glob('Champions*Mixin.java')))
src.extend(sorted(Path('v2/hud').glob('PactGear*Mixin.java')))
src.extend([Path('v2/hud/PactKeyDefaultAccessor.java'),Path('v2/hud/PactOptionsKeyProfileMixin.java'),Path('v2/hud/PactWildConversionMixin.java'),Path('v2/hud/PactWildSlimeMixin.java')])
src.append(classes/'PactIndex.java')
keep.add('PactIndex')
subprocess.run(['java' ,'-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(classes),'v2/hud/InventoryScreen.java',*map(str,src+stubs)],check=True)
with ZipFile(base) as z:
    assert z.testzip() is None
    data={name:z.read(name) for name in z.namelist()}
data['vn/isekai/celestial.tsv']=Path('v2/celestial/items.tsv').read_bytes()
for p in (classes/'vn/isekai').glob('*.class'):
    if p.stem.split('$')[0] in keep:
        data[p.relative_to(classes).as_posix()]=p.read_bytes()
mixins=json.loads(data['isekai.structures.mixins.json'])
assert mixins['package']=='vn.isekai.mixin'
mixins.setdefault('mixins',[]).extend(['ShadowVeilMotionMixin','ChampionsKubeMixin','ChampionsTowerMixin','ChampionsXpMixin','PactWildConversionMixin','PactWildSlimeMixin','PactGearSmithingMixin','PactGearRepairMixin','PactGearAnvilMixin','PactGearGrindstoneMixin','PactGearCraftingMixin','PactGearCuttingMixin','PactGearFusionMixin','PactGearBowLaunchMixin','PactGearCrossbowLaunchMixin','PactGearSmithingTrimMixin'])
mixins.setdefault('client',[]).extend(['ShadowVeilRenderMixin','ShadowSceneCameraMixin','ShadowVeilXaeroRadarMixin','ShadowVeilXaeroMiniTrackerMixin','ShadowVeilXaeroWorldTrackerMixin'])
mixins['client'].extend(['PactKeyDefaultAccessor','PactOptionsKeyProfileMixin','PactGearItemModelMixin','PactGearArrowModelMixin','PactGearArmorGlowMixin','PactGearWingsMixin','PactGearLootBeamMixin'])
data['isekai.structures.mixins.json']=json.dumps(mixins).encode()
data['assets/isekai/key-profile.tsv']=Path('v2/key-profile.tsv').read_bytes()
for name in ('ChampionsKubeMixin','ChampionsTowerMixin','ChampionsXpMixin','PactWildConversionMixin','PactWildSlimeMixin','ShadowVeilMotionMixin','ShadowVeilRenderMixin','ShadowSceneCameraMixin','ShadowVeilXaeroRadarMixin','ShadowVeilXaeroMiniTrackerMixin','ShadowVeilXaeroWorldTrackerMixin','PactKeyDefaultAccessor','PactOptionsKeyProfileMixin','PactGearItemModelMixin','PactGearArrowModelMixin','PactGearArmorGlowMixin','PactGearWingsMixin','PactGearLootBeamMixin','PactGearSmithingMixin','PactGearRepairMixin','PactGearAnvilMixin','PactGearGrindstoneMixin','PactGearCraftingMixin','PactGearCuttingMixin','PactGearFusionMixin','PactGearBowLaunchMixin','PactGearCrossbowLaunchMixin','PactGearSmithingTrimMixin'):
    relative='vn/isekai/mixin/'+name+'.class'
    data[relative]=(classes/relative).read_bytes()
# Patch the pinned legacy bytecode once, after compiling the new payout helper.
victory_cp=os.pathsep.join(map(str,[classes,*sorted(lib.rglob('asm-*.jar'))]))
with TemporaryDirectory() as tmp:
    root=Path(tmp)
    targets=('Isekai','Guild','Cycle','Economy','Spire','Routes','Dawn','Agenda','Season','Constellation','Village')
    for name in targets:
        path=root/'vn/isekai'/f'{name}.class'
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(data[f'vn/isekai/{name}.class'])
    subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',victory_cp,'-d',tmp,'v2/Patch300.java','v2/PatchMayDao.java','v2/PatchDailyShop.java'],check=True)
    subprocess.run(['java','-cp',tmp+os.pathsep+victory_cp,'Patch300',tmp,'victory'],check=True)
    for name in targets:
        data[f'vn/isekai/{name}.class']=(root/'vn/isekai'/f'{name}.class').read_bytes()
# Redirect only the old proximity chatter/motion pulse; quest/visit entry points stay intact.
patch_cp=os.pathsep.join(map(str,[classes,*sorted(lib.rglob('asm-*.jar'))]))
with TemporaryDirectory() as tmp:
    routes=Path(tmp)/'Routes.class'
    routes.write_bytes(data['vn/isekai/Routes.class'])
    subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',tmp,'v2/PatchRoutes.java'],check=True)
    subprocess.run(['java','-cp',tmp+os.pathsep+patch_cp,'PatchRoutes',str(routes)],check=True)
    data['vn/isekai/Routes.class']=routes.read_bytes()
patched=classes/'vn/isekai/Neighbors.class'
patched.write_bytes(data['vn/isekai/Neighbors.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchNpcRoutine.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchNpcRoutine',str(patched)],check=True)
data['vn/isekai/Neighbors.class']=patched.read_bytes()
# Return from valid ground without applying the stricter save-anchor rules at takeoff.
house=classes/'vn/isekai/Retreat.class'
house.write_bytes(data['vn/isekai/Retreat.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchHomeReturn.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchHomeReturn',str(house)],check=True)
data['vn/isekai/Retreat.class']=house.read_bytes()
# The old Journey click/command must not cast a second, parallel profession spell.
legacy_skill=classes/'vn/isekai/Isekai.class'
legacy_skill.write_bytes(data['vn/isekai/Isekai.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchJobShortcut.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchJobShortcut',str(legacy_skill)],check=True)
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchLegacy.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchLegacy',str(legacy_skill)],check=True)
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchPartyJobs.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchPartyJobs',str(legacy_skill)],check=True)
data['vn/isekai/Isekai.class']=legacy_skill.read_bytes()

# Alt+G was a raw client key event, not a remappable Controls entry.
legacy_key=classes/'vn/isekai/ClientHud.class'
legacy_key.write_bytes(data['vn/isekai/ClientHud.class'])
original_key=classes/'legacy-client-hud.bin'
original_key.write_bytes(legacy_key.read_bytes())
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchLegacySkillKey.java','v2/tests/LegacyKeyCheck.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchLegacySkillKey',str(legacy_key)],check=True)
subprocess.run(['java','-cp',patch_cp,'LegacyKeyCheck',str(legacy_key),str(original_key)],check=True)
data['vn/isekai/ClientHud.class']=legacy_key.read_bytes()


toml=data['META-INF/mods.toml']
assert toml.count(b'version="0.1.1"')==2
data['META-INF/mods.toml']=toml.replace(b'version="0.1.1"',b'version="0.3.20"').replace("M mở Mây Đào".encode(),"N mở Sổ Dị Giới".encode())
subprocess.run([sys.executable,'v2/tests/champions_pack.py','work/champions.jar',str(out)],check=True)
with ZipFile(out/'generated/champions-data.zip') as pack:
    for path in pack.namelist():
        if path.startswith('data/'): data[path]=pack.read(path)
root='data/i2/functions/'
with ZipFile(out/'features.zip') as bundle:
    fresh={p:bundle.read(p) for p in bundle.namelist()}
for path in list(data):
    if path in (root+'try/15.mcfunction',root+'do/15.mcfunction'):
        del data[path]
    elif path.startswith(root) and (b'/trigger' in data[path] or b'i2reb' in data[path] or path==root+'dispatch.mcfunction'):
        data[path]=fresh[path]
data.update({k:v for k,v in fresh.items() if k.startswith(root+'menu/')})
# The old release owns persisted parcel IDs. Overlay new shop routes without
# replacing unrelated mailbox entries or rescheduling the original load hook.
for hook in ('load', 'unpack'):
    path=root+hook+'.mcfunction'
    old_lines=data[path].splitlines()
    prefix=b'scoreboard objectives add i2qshop' if hook=='load' else b' run function i2:take/shop'
    additions=[line for line in fresh[path].splitlines() if prefix in line and line not in old_lines]
    data[path]=b'\n'.join([*old_lines, *additions])+b'\n'
for path, body in fresh.items():
    if path.startswith((root+'post/shop', root+'take/shop')):
        assert path not in data or data[path]==body, f'Existing shop parcel changed: {path}'
        data[path]=body
# Only the exact generated 48 legacy workshop lore captions change. Keep all
# persisted queue IDs, native material/enchants, delivery commands and costs.
for j in range(48):
    path=root+f'take/forge{j}.mcfunction'
    tier=j//12
    old_lore=('Xưởng sao • Bậc '+str(tier+1)).encode()
    new_lore=('Xưởng sao • Bậc '+('I','II','III','IV')[tier]).encode()
    assert data[path].count(old_lore)==1 and fresh[path]==data[path].replace(old_lore,new_lore), f'Legacy workshop data changed beyond lore: {path}'
    data[path]=fresh[path]
count=sum(k.startswith(root+'menu/') for k in data)
assert not any(b'i2reb' in v or b'i2:try/15' in v or b'trigger i2 set 15' in v or 'Chuyển sinh'.encode() in v for v in data.values())
assert count>100 and not any(b'/trigger i2' in v for k,v in data.items() if k.endswith('.mcfunction'))
# Remove one legacy weapon-only term; all other set/jewel benefits stay intact.
weapon=classes/'vn/isekai/TowerKit.class'
weapon.write_bytes(data['vn/isekai/TowerKit.class'])
new_relic=classes/'vn/isekai/Rarity.class'
new_relic.write_bytes(data['vn/isekai/Rarity.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchGearWeapon.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchGearWeapon',str(weapon),str(new_relic)],check=True)
dawn_gear=classes/'vn/isekai/Dawn.class'
dawn_gear.write_bytes(data['vn/isekai/Dawn.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchGearIdentity.java'],check=True)
subprocess.run(['java','-cp',patch_cp,'PatchGearIdentity',str(weapon),str(dawn_gear)],check=True)
data['vn/isekai/Dawn.class']=dawn_gear.read_bytes()
data['vn/isekai/TowerKit.class']=weapon.read_bytes()
data['vn/isekai/Rarity.class']=new_relic.read_bytes()
# Legacy Catalog buyback display, quote and authoritative sale use the same certified cap.
shop_conversion=classes/'vn/isekai/Shop14.class'
shop_conversion.write_bytes(data['vn/isekai/Shop14.class'])
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchConversionShop.java'],check=True)
subprocess.run(['java','-cp',patch_cp+os.pathsep+str(classes),'PatchConversionShop',str(shop_conversion)],check=True)
data['vn/isekai/Shop14.class']=shop_conversion.read_bytes()
# Only legacy display string call sites; no grade, sale or save data changes.
with TemporaryDirectory() as tmp:
    root=Path(tmp)
    owners=('Album','Dawn','Exchange','Luck','Realm','Special','PactPark','SmartDesk')
    for owner in owners:
        path=root/f'vn/isekai/{owner}.class'
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(data[f'vn/isekai/{owner}.class'])
    subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-cp',patch_cp,'-d',str(classes),'v2/PatchTierPresentation.java'],check=True)
    subprocess.run(['java','-cp',patch_cp+os.pathsep+str(classes),'PatchTierPresentation',str(root)],check=True)
    for owner in owners:data[f'vn/isekai/{owner}.class']=(root/f'vn/isekai/{owner}.class').read_bytes()
# Correct only retained legacy screen/chat labels and separate Aurora Tower row.
# Normalize historical M hints as the downstream tower builder does before
# targeting exact active display instructions; later key migration is idempotent.
from key_profile import class_menu_hints
with TemporaryDirectory() as tmp:
    root=Path(tmp)
    owners=('Demo','DeskGuide','HudPrefs','Lantern','Overlay','Plan','SmartDesk','SmartLog','SmartPanel','CloudMap','Isekai','PactPark','PactSearch','Retreat','Saga','Special','Spire','TowerKit')
    for owner in owners:
        path=root/f'vn/isekai/{owner}.class'
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(class_menu_hints(data[f'vn/isekai/{owner}.class']))
    subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',patch_cp,'-d',str(classes),'v2/PatchHudHints.java'],check=True)
    subprocess.run(['java','-cp',patch_cp+os.pathsep+str(classes),'PatchHudHints',str(root)],check=True)
    for owner in owners:data[f'vn/isekai/{owner}.class']=(root/f'vn/isekai/{owner}.class').read_bytes()
# Correct the legacy bundled help text without altering any actual key mapping.
for path,body in list(data.items()):
    if path=='META-INF/ISEKAI-HUD.txt' or path.startswith('data/isekai/functions/myth/') and path.endswith('.mcfunction'):
        if b'Alt + V' in body or b'Alt+V' in body:
            data[path]=body.replace(b'Alt + V',b'N').replace(b'Alt+V',b'N')
# Candidate output is only replaced after the tower transform has passed its
# exact call-site checks. A failed transform cannot publish a shop-only jar.
import boss_models
boss_models.install(data)
import tower_masks
tower_masks.install(data)
import gear_models
gear_models.install(data)
import celestial_art
celestial_art.install(data)
import gear_audio
gear_audio.append(data)
with TemporaryDirectory(dir=out) as scratch:
    stage=Path(scratch)
    prototype=stage/'combined-input.jar'
    with ZipFile(prototype,'w',compression=ZIP_DEFLATED) as z:
        for name,body in sorted(data.items()):z.writestr(name,body)
    outer=stage/'combined-output.jar'
    env={**os.environ,'ISEKAI_TOWER_BUILD_VERSION':NEW}
    subprocess.run([sys.executable,'v2/build_tower_draft.py',str(prototype),str(server),str(outer)],env=env,check=True)
    outer.replace(out/f'Isekai-{NEW}.jar')
print('FEATURE BUILD PASS',count)

