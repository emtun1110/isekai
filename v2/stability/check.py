from pathlib import Path
ui=Path('v2/hud038/src')
atlas=(ui/'PactAtlas.java').read_text()
wire=Path('v2/hud/PactWire.java').read_text()
keys=Path('v2/hud/PactKeys.java').read_text()
royal=(ui/'Royal.java').read_text()
release=Path('.github/workflows/skills039-release.yml').read_text().split('  promote-main:')[-1]
checks={
 'same tab retains object':'current.tab==tab' in atlas,
 'held escape':'m_97352_' in atlas,
 'deck not selected by capacity':'capacity' not in atlas.split(' boolean deck(){')[1].split('int[] deckBox')[0],
 'reject malformed before timestamp':wire.index('if(next.length<5)return;')<wire.index('updated=System.nanoTime();'),
 'session guard':wire.count('ctx.getNetworkManager().m_129536_()')>=3,
 'clear on disconnect':'PactWire.received=0' in keys,
 'no toast motion':'toast()?' not in royal,
 'no expired cooldown rendered ready':'Dữ liệu cũ' in royal,
 'explicit repository':'gh release view -R "$GITHUB_REPOSITORY"' in release and 'force=false' in release}
print('failed', [k for k,v in checks.items() if not v])
assert all(checks.values())
