import sys,unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from release_assets import assets
class ReleaseAssetsTest(unittest.TestCase):
    def test_smart_assets(self):
        for version in ('0.3.42','0.3.43'):
            names=assets(version)
            self.assertEqual(len(names),8)
            self.assertIn('Smart-Client.zip',names)
            self.assertIn('Smart-Server.zip',names)
if __name__=='__main__':unittest.main()
