"""Build-level proof: exact key values and no rewrite of unrelated options."""
from pathlib import Path
import sys
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from key_profile import profile,fresh_options,apply_legacy_menu_hints
values=profile()
assert len(values)==121
assert values["Khế Ước • Tháp Vọng Tinh"]=="key.keyboard.apostrophe"
assert values['Khế Ước • Tinh bàn']=='key.keyboard.n' and values['gui.xaero_open_map']=='key.keyboard.m'
assert values['Khế Ước • Tuyệt kỹ']=='key.keyboard.i'
assert values['key.trashslot.delete_all']=='key.keyboard.unknown'
raw=b'lang:vi_vn\nrenderDistance:6\nkey_unseen:key.keyboard.f12\n'
out=fresh_options(raw)
assert out.startswith(raw) and fresh_options(out)==out
parsed=dict(line.decode().split(':',1) for line in out.splitlines())
assert all(parsed['key_'+name]==key for name,key in values.items())
assert parsed['key_unseen']=='key.keyboard.f12'
# Verify assembled candidate, if present, against same profile (including legacy classes).
jars=[Path(sys.argv[1])] if len(sys.argv)>1 else []
for jar in jars:
    with ZipFile(jar) as z:
        data={name:z.read(name) for name in z.namelist()}
    assert data['assets/isekai/key-profile.tsv']==(Path('v2/key-profile.tsv')).read_bytes()
    assert not apply_legacy_menu_hints(data),f'Stale menu key in {jar}'
    for name in ('PactKeyDefaultAccessor','PactOptionsKeyProfileMixin'):
        assert name.encode() in data['isekai.structures.mixins.json']
        assert 'vn/isekai/mixin/'+name+'.class' in data
print('PACK DEFAULT OPTIONS AND MENU HINTS PASS')
