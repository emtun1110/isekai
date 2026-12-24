from pathlib import Path
import base64,zipfile,io
def payload(p):
    raw=p.read_bytes()
    header,body=raw.split(b'\r\n::DATA ',1)
    with zipfile.ZipFile(io.BytesIO(base64.b64decode(body.replace(b'\r\n::DATA ',b'').strip(),validate=True))) as z:
        assert sorted(z.namelist())==['Pair.class','Update.class']
        return header,{n:z.read(n) for n in z.namelist()}
built=Path('out/CAP-NHAT-BOTH.bat')
reference=Path('v2/both43.bin')
assert payload(built)==payload(reference)
built.write_bytes(reference.read_bytes())
