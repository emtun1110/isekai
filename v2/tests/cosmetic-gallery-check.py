from pathlib import Path
s=(Path(__file__).resolve().parents[1]/'hud/PactCosmeticScreen.java').read_text()
assert 'PactCosmeticGallery' in s
assert 'gallery-stage/' in s
assert 'sortName' in s
assert 'allTiers' in s
assert 'Chưa mở bán' in s
assert not any(x in s for x in ['58 mẫu · 8 bậc · Chỉ ngoại hình','Steve / Alex miễn phí','Không cộng chỉ số','sendToServer','m_246623_'])
print('GALLERY UI CONTRACT PASS')
