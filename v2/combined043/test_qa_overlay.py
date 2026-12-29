"""Fast tests for the exact-candidate QA artifact boundary."""
import tempfile, unittest, subprocess, sys
from pathlib import Path
from zipfile import ZipFile
S=Path(__file__).with_name('qa_overlay.py')
class OverlayTest(unittest.TestCase):
    def run_case(self, exact_delta=None, qa_delta=None, success=True):
        with tempfile.TemporaryDirectory() as d:
            d=Path(d)
            base={'META-INF/mods.toml':b'old', 'vn/isekai/Pact.class':b'protected'}
            exact=dict(base, **{'META-INF/mods.toml':b'new'})
            qa=dict(base, **{'vn/isekai/Test.class':b'test'})
            exact.update(exact_delta or {})
            qa.update(qa_delta or {})
            for name,data in [('raw',base),('exact',exact),('qa',qa)]:
                with ZipFile(d/name,'w') as z:
                    for n,b in data.items():z.writestr(n,b)
            p=subprocess.run([sys.executable,str(S),str(d/'exact'),str(d/'raw'),str(d/'qa'),str(d/'out')],capture_output=True)
            self.assertEqual(p.returncode==0,success,p.stderr)
            if success:
                with ZipFile(d/'out') as z:
                    self.assertEqual(z.read('vn/isekai/Pact.class'),b'protected')
                    self.assertEqual(z.read('META-INF/mods.toml'),b'new')
                    self.assertEqual(z.read('vn/isekai/Test.class'),b'test')
    def test_exact(self):self.run_case()
    def test_reject_candidate_drift(self):self.run_case(exact_delta={'vn/isekai/Pact.class':b'changed'},success=False)
    def test_reject_replacement(self):self.run_case(qa_delta={'vn/isekai/Pact.class':b'changed'},success=False)
    def test_reject_resource(self):self.run_case(qa_delta={'config/test.txt':b'changed'},success=False)
if __name__=='__main__':unittest.main()
