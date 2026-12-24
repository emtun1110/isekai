from pathlib import Path
p=Path(__file__).resolve().parents[2]/'hud'/'PactGearClient.java'
s=p.read_text()
assert 'heldFair.choose(others,3)' in s, 'remote held nearest3 can starve fourth'
assert 'dropFair.choose(items,4)' in s, 'drop nearest4 can starve fifth'
assert 'held(level,player);' in s
assert 'heldFair.clear()' in s and 'dropFair.clear()' in s
print('VISUAL FAIRNESS ROUTES PASS')
