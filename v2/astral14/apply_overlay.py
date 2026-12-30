#!/usr/bin/env python3
"""Reconstruct R12 for isolated QA ONLY. Never edits a live installation."""
import argparse, copy, hashlib, json, os, pathlib, sys, tempfile, zipfile
ROOT=pathlib.Path(__file__).resolve().parent
H=lambda b:hashlib.sha256(b).hexdigest()
def require(ok,msg):
 if not ok:raise ValueError(msg)
def apply(base,out,patch):
 m=json.loads((ROOT/'manifest.json').read_text());expected=m['entries']
 require(not out.exists(),'output already exists')
 require(H(base.read_bytes())==m['base_jar_sha256'],'baseline SHA-256 mismatch: require exact official 0.3.47')
 require(H(patch.read_bytes())==m['overlay_sha256'],'overlay SHA-256 mismatch')
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(patch) as b:
  an=a.namelist();bn=b.namelist();aset=set(an)
  require(len(an)==len(aset) and len(bn)==len(set(bn)) and set(bn)==set(expected),'entry list mismatch')
  require(a.testzip() is None and b.testzip() is None,'archive CRC failure')
  for n,e in expected.items():
   require(n.startswith('vn/isekai/') and n.endswith('.class') or n in ('assets/isekai/textures/fx/combat_digits.png','assets/isekai/textures/fx/phoenix.png','assets/isekai/textures/fx/sigil.png'),'unexpected entry '+n)
   require((H(a.read(n)) if n in aset else None)==e['base_sha256'],'old entry hash mismatch '+n)
   require(H(b.read(n))==e['candidate_sha256'],'new entry hash mismatch '+n)
  out.parent.mkdir(parents=True,exist_ok=True)
  fd,tmp=tempfile.mkstemp(dir=out.parent,prefix='.astral-test-',suffix='.jar');os.close(fd)
  try:
   with zipfile.ZipFile(tmp,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as c:
    for i in a.infolist():c.writestr(copy.copy(i),b.read(i.filename) if i.filename in expected else a.read(i.filename))
    for n in sorted(set(bn)-aset):c.writestr(n,b.read(n))
   with zipfile.ZipFile(tmp) as c:
    require(c.testzip() is None and len(c.namelist())==len(set(c.namelist())) and set(c.namelist())==aset|set(bn),'output inventory/CRC mismatch')
    for n in c.namelist():require(H(c.read(n))==(expected[n]['candidate_sha256'] if n in expected else H(a.read(n))),'output hash mismatch '+n)
   # Exclusive creation: never replace an existing output. Hard-link temp on same filesystem.
   os.link(tmp,out)
  finally:pathlib.Path(tmp).unlink(missing_ok=True)
 print('PASS: 0.3.47 pinned; 51 overlay entries; all other entry hashes unchanged. Test-only output:',out)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('base',type=pathlib.Path);p.add_argument('output',type=pathlib.Path);p.add_argument('--overlay',type=pathlib.Path,default=ROOT/'r12-overlay.zip');a=p.parse_args()
 try:apply(a.base,a.output,a.overlay)
 except (ValueError,OSError,zipfile.BadZipFile) as e:sys.exit(str(e))
if __name__=='__main__':main()
