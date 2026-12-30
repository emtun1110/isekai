"""Build R13 from a verified R12 candidate (official .47 + separately pinned R12 overlay).
No third-party client mod, live world or model assets are required to compile these Java sources."""
import argparse,copy,hashlib,json,pathlib,subprocess,tempfile,zipfile,os,sys
ROOT=pathlib.Path(__file__).resolve().parent
H=lambda b:hashlib.sha256(b).hexdigest()
def require(ok,msg):
 if not ok:raise ValueError(msg)
def build(official,overlay,ecj,out):
 m=json.loads((ROOT/'manifest.json').read_text())
 require(not out.exists(),'output already exists')
 require(H(ecj.read_bytes())==m['ecj_sha256'],'ECJ SHA-256 mismatch')
 out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as temp:
  t=pathlib.Path(temp);base=t/'r12.jar'
  subprocess.run([sys.executable,str(ROOT.parent/'apply_overlay.py'),str(official),str(base),'--overlay',str(overlay)],check=True)
  classes=t/'classes'
  subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',str(base),'-d',str(classes),*map(str,sorted((ROOT/'src').glob('*.java')))],check=True)
  delta={p.relative_to(classes).as_posix():p.read_bytes() for p in classes.rglob('*.class')}
  require({n:H(b) for n,b in delta.items()}==m['changed_entries'],'Compiled entry SHA-256 mismatch')
  result=t/'result.jar'
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(result,'w',zipfile.ZIP_DEFLATED,compresslevel=3) as b:
   for i in a.infolist():b.writestr(copy.copy(i),delta[i.filename] if i.filename in delta else a.read(i.filename))
   for n in sorted(set(delta)-set(a.namelist())):b.writestr(n,delta[n])
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(result) as b:
   require(b.testzip() is None and set(b.namelist())==set(a.namelist())|set(delta),'bad archive inventory')
   require(all(H(b.read(n))==(m['changed_entries'][n] if n in delta else H(a.read(n))) for n in b.namelist()),'entry mismatch')
  os.link(result,out)
 print('PASS reproducible R13 entry content; test-only output:',out)
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__)
 for name in ('official','overlay','ecj','output'):p.add_argument(name,type=pathlib.Path)
 a=p.parse_args()
 try:build(a.official.resolve(),a.overlay.resolve(),a.ecj.resolve(),a.output.resolve())
 except (ValueError,OSError,subprocess.CalledProcessError) as e:sys.exit(str(e))
