import hashlib, json, pathlib, subprocess, tempfile, unittest, zipfile, os
ROOT=pathlib.Path(__file__).resolve().parent
BASE=pathlib.Path(os.environ['ASTRAL_BASE']).resolve()
CANDIDATE=pathlib.Path(os.environ['ASTRAL_R12']).resolve()
H=lambda b:hashlib.sha256(b).hexdigest()
class OverlayTest(unittest.TestCase):
 def invoke(self,source,out,patch=None):
  cmd=['python',str(ROOT/'apply_overlay.py'),str(source),str(out)]
  if patch:cmd+=['--overlay',str(patch)]
  return subprocess.run(cmd,capture_output=True,text=True)
 def test_exact_entries_and_no_touch(self):
  original=H(BASE.read_bytes())
  with tempfile.TemporaryDirectory() as t:
   out=pathlib.Path(t)/'candidate.jar'; r=self.invoke(BASE,out);self.assertEqual(r.returncode,0,r.stderr)
   with zipfile.ZipFile(out) as a,zipfile.ZipFile(CANDIDATE) as b:
    self.assertIsNone(a.testzip());self.assertEqual(set(a.namelist()),set(b.namelist()));self.assertEqual(len(a.namelist()),len(set(a.namelist())))
    for n in a.namelist():self.assertEqual(H(a.read(n)),H(b.read(n)),n)
   self.assertEqual(H(BASE.read_bytes()),original)
   r=self.invoke(BASE,out);self.assertNotEqual(r.returncode,0);self.assertIn('already exists',r.stderr)
 def test_reject_wrong_version_and_tamper(self):
  with tempfile.TemporaryDirectory() as t:
   t=pathlib.Path(t);wrong=t/'wrong.jar';wrong.write_bytes(b'not the pinned baseline');out=t/'out.jar'
   r=self.invoke(wrong,out);self.assertNotEqual(r.returncode,0);self.assertIn('baseline SHA-256',r.stderr);self.assertFalse(out.exists())
   patch=t/'bad.zip';patch.write_bytes(b'tampered');r=self.invoke(BASE,out,patch);self.assertNotEqual(r.returncode,0);self.assertIn('overlay SHA-256',r.stderr);self.assertFalse(out.exists())
if __name__=='__main__':unittest.main()
