from pathlib import Path
r=Path(__file__).resolve().parents[1]/'hud'
atlas=(r/'PactAtlas.java').read_text()
index=(r/'PactIndex.java').read_text()
assert 'PactCosmeticCatalog.ENTRY' in index and 'add(30,PactCosmeticCatalog.ENTRY' in index
assert 'PactCosmeticScreen.open(this)' in atlas
screen=(r/'PactCosmeticScreen.java').read_text()
assert 'm_91152_(previous)' in screen and 'canBuy()' in screen and 'PactCosmeticNet' in screen
assert 'sendToServer' not in screen and 'm_246623_' not in screen
print('COSMETIC MENU LOCAL PREVIEW CONTRACT PASS')
