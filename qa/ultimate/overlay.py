"""Recompile only the reviewed deltas into disposable Forge copies. No packaging."""
from pathlib import Path as P
import os,hashlib,subprocess as sp,sys,zipfile
server=P('work/qa/Server')
client=P('work/client')
assert not (server/'world').exists() and not (client/'overrides/saves').exists()
name='Isekai-'+os.environ['ISEKAI_QA_BASE']+'.jar'
a=server/'mods'/name
b=client/'overrides/mods'/name
assert a.read_bytes()==b.read_bytes()
libs=[a,*list((client/'libraries/net/minecraftforge/forge').rglob('*-client.jar'))]
for d in [server/'libraries',client/'libraries',client/'overrides/mods',P('work/deps')]:
 libs.extend(p for p in sorted(d.rglob('*.jar')) if 'isekai-' not in p.name.lower() and not any(s in p.name for s in ('-slim','-extra','server-','installertools')))
out=P('work/ultimate');out.mkdir()
files=['v2/hud/'+n+'.java' for n in ['GalleryPacer','GallerySync','GalleryMotion','PactBossFocus','PactBossMotionPlan','PactBossFxPlan','PactBossFxClient','PactCosmeticQueue','PactCosmeticNet','PactCosmeticScreen','PactCosmeticServer','PactKeys','PactCosmeticReceipt','PactCosmeticReceiptStore','PactMayaWorkPlan','PactMayaWork','PactEstate','PactNpcActors','PactBloom','PactHarbor','PactHarborScreen','PactJobCombat','PactCareerVisualServer','PactSkillInfo','PactWire','PactSkillQuote','PactSidePlan','PactSideTrial','PactFrontier','PactTowerView','PactMayaPermissions','PactMayaAccess','Pact','PactIsles','PactCollectionPage','PactCollection','PactCollectionScreen','PactCollectionTrophy','PactMayaStyle','PactEncounter','PactStore','PactStoreReceipt','PactMenuFlow','PactAppraisalScreen','PactGearCompare','PactActionReceipt','PactAppraisalShop','PactAppraisal','PactOrbit']]+['v2/astral14/src/SigilDraw.java','v2/hud038/src/PactAtlas.java','v2/hud038/src/AtlasSessionMemory.java']
sp.run(['java','-jar','work/ecj.jar','-17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,libs)),'-d',str(out),*files],check=True)
delta={p.relative_to(out).as_posix():p.read_bytes() for p in out.rglob('*.class')}
for f in files:assert 'vn/isekai/'+P(f).stem+'.class' in delta
target=P('work/exact.jar')
with zipfile.ZipFile(a) as z,zipfile.ZipFile(target,'x',zipfile.ZIP_DEFLATED,compresslevel=3) as dst:
 new=set(delta)-set(z.namelist())
 required={'vn/isekai/GalleryPacer.class','vn/isekai/PactCosmeticQueue.class','vn/isekai/PactCosmeticQueue$Key.class','vn/isekai/PactCosmeticQueue$Receipt.class','vn/isekai/PactCosmeticQueue$Ticket.class','vn/isekai/PactCosmeticNet$Pending.class','vn/isekai/AtlasSessionMemory.class','vn/isekai/PactAtlas$SavedView.class','vn/isekai/PactCosmeticReceipt.class','vn/isekai/PactCosmeticReceipt$Stage.class','vn/isekai/PactCosmeticReceiptStore.class','vn/isekai/PactMayaWorkPlan.class','vn/isekai/PactMayaWork.class','vn/isekai/PactSkillQuote.class','vn/isekai/PactSkillQuote$Snapshot.class','vn/isekai/PactSkillQuote$Offer.class','vn/isekai/PactSkillQuote$Ledger.class','vn/isekai/PactSkillQuote$Client.class','vn/isekai/PactSidePlan.class','vn/isekai/PactSideTrial.class','vn/isekai/PactMayaPermissions.class','vn/isekai/PactMayaAccess.class','vn/isekai/PactMayaAccess$Pending.class','vn/isekai/PactMayaAccess$Session.class','vn/isekai/PactCollectionPage.class','vn/isekai/PactCollection.class','vn/isekai/PactCollectionScreen.class','vn/isekai/PactCollectionTrophy.class','vn/isekai/PactMayaStyle.class','vn/isekai/PactStoreReceipt.class','vn/isekai/PactGearCompare.class','vn/isekai/PactActionReceipt.class','vn/isekai/PactNpcActors$Anchor.class'}
 assert required<=new and all(n in required or n.startswith('vn/isekai/PactCosmeticReceipt$') or n.startswith('vn/isekai/PactSidePlan') or n.startswith('vn/isekai/PactSideTrial') or n.startswith('vn/isekai/PactCollectionPage$') or n.startswith('vn/isekai/PactCollectionScreen$') or n.startswith('vn/isekai/PactStoreReceipt$') or n.startswith('vn/isekai/PactStore$Offer') or n.startswith('vn/isekai/PactGearCompare$') or n.startswith('vn/isekai/PactActionReceipt$') for n in new),new
 for n in sorted(set(z.namelist())|set(delta)):
  info=zipfile.ZipInfo(n)
  info.compress_type=zipfile.ZIP_DEFLATED
  dst.writestr(info,delta[n] if n in delta else z.read(n))
with zipfile.ZipFile(target) as check,zipfile.ZipFile(a) as z:
 assert check.testzip() is None
 for n in check.namelist():assert check.read(n)==(delta[n] if n in delta else z.read(n))
print('QA SHA256',hashlib.sha256(target.read_bytes()).hexdigest())
if sys.argv[1]!='energy-client':
 for f in [a,b]:f.write_bytes(target.read_bytes())
