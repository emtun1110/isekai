"""Exact three-way JAR overlay: keep every audited 0.3.26 gameplay byte."""
import copy,hashlib,sys,zipfile
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'pose'))
from combine import verify_equipment,PIN
AUDIT='6bc842cea7352ca26823f2ae6905752e124f6e144ff71ae5904cd0e0363d2067'
META='META-INF/mods.toml'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def overlay(base,audit,visual,out,verify_only=False):
 assert sha(base)==PIN and sha(audit)==AUDIT
 verify_equipment(base,visual,with_crossbow=True)
 with zipfile.ZipFile(base) as b,zipfile.ZipFile(audit) as a,zipfile.ZipFile(visual) as v:
  old=set(b.namelist());latest=set(a.namelist());new=set(v.namelist())
  assert all(len(set(z.namelist()))==len(z.namelist()) and z.testzip() is None for z in (b,a,v))
  assert old<=latest and old<=new
  changes={k for k in new if k not in old or v.read(k)!=b.read(k)}
  assert META in changes;changes.remove(META)
  audit_changed={k for k in latest if k not in old or a.read(k)!=b.read(k)}
  assert not changes&audit_changed, changes&audit_changed
  assert a.read(META).count(b'version="0.3.26"')==2
  version=a.read(META).replace(b'version="0.3.26"',b'version="0.3.27"')
  if not verify_only:
   out.parent.mkdir(parents=True,exist_ok=True)
   with zipfile.ZipFile(out,'x',zipfile.ZIP_DEFLATED,compresslevel=4) as z:
    for info in a.infolist():
     k=info.filename
     z.writestr(copy.copy(info),version if k==META else v.read(k) if k in changes else a.read(k))
    for k in sorted(changes-latest):z.writestr(k,v.read(k))
  with zipfile.ZipFile(out) as z:
   assert set(z.namelist())==latest|changes and z.testzip() is None
   assert len(z.namelist())==len(set(z.namelist()))
   for k in z.namelist():
    expected=version if k==META else v.read(k) if k in changes else a.read(k)
    assert z.read(k)==expected,k
   for k in audit_changed-{META}:assert z.read(k)==a.read(k),k
  print('ZERO OVERLAP MERGE PASS:',len(audit_changed)-1,'audited entries retained;',len(changes),'visual entries exactly copied; SHA256',sha(out),flush=True)
if __name__=='__main__':
 overlay(*map(Path,sys.argv[1:5]),verify_only='--verify' in sys.argv)
