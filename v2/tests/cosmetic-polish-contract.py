from pathlib import Path
p=Path(__file__).resolve().parents[1]/'hud/PactCosmeticScreen.java'
s=p.read_text()
for line in ['58 mẫu · 8 bậc · Chỉ ngoại hình','Steve / Alex miễn phí','Không cộng chỉ số']:
 assert line not in s,line
assert 'TIER_ACCENTS' in s
assert 'canBuy()' in s and 'PactCosmeticNet' in s and 'sendToServer' not in s and 'm_246623_' not in s
print('COSMETIC POLISH CONTRACT PASS')
