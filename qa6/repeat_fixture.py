"""Windows prepublish rehearsal: old 5.0 or 6.0 + new BAT 6.1 via local authoritative release.

Use this before publishing. Both BATs run through cmd.exe and real Swing;
only release transport is replaced in disposable source copies.
Inputs: old source checkout (tag v0.3.24 for 5.0; commit 3d39ff3 for 6.0), public/ (downloaded real game release
verified with original SHA256), work/ecj.jar, and qa6/snap.jar. Outputs:
test copies in repeat-fixture/, QA-generated BAT variants are never published.
"""
import os,sys,hashlib,shutil,subprocess
from pathlib import Path
here=Path.cwd()
side=sys.argv[1].upper()
oldsrc=Path(sys.argv[2]).resolve()
oldver=sys.argv[3] if len(sys.argv)>3 else "6.0"
assert oldver in ("5.0","6.0")
assert side in ('CLIENT','SERVER','BOTH')
fixture=here/('repeat-fixture-'+oldver)
fixture.mkdir()
# Build pristine old BATs from pinned source and verify official historical hashes.
# The old checkout is copied to an isolated folder, never edited in place.
def clone(src,dst):
 (dst/'v2').mkdir(parents=True)
 (dst/'work').mkdir()
 for name in ('Update.java','Pair.java','Launcher.java','Sky.java','build5.py'):
  shutil.copy2(src/'v2'/name,dst/'v2'/name)
 shutil.copy2(here/'work/ecj.jar',dst/'work/ecj.jar')
def build(dst):
 subprocess.run([sys.executable,'v2/build5.py'],cwd=dst,check=True)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def transport(dst):
 p=dst/'v2/Update.java';s=p.read_text(encoding='utf8')
 s=s[:s.index(' static void download(')]+''' static void download(String url,Path archive)throws Exception{
  traceFixture(url);throw new IOException("Unexpected game archive in no-download rehearsal");
 }
 static void traceFixture(String name)throws IOException{
  Files.writeString(Path.of("fixture-network.log"),name+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
 }
 static Path fixtureRelease(){return Path.of(System.getenv("ISEKAI_QA_RELEASE"));}
 static String latestTag(){return "v0.3.24";}
 static String manifest(String dir)throws Exception{
  traceFixture("SHA256.txt");return Files.readString(fixtureRelease().resolve("SHA256.txt"));
 }
''' +s[s.index(' static String expectedBat('):s.index(' static void fetchBat(')]+''' static void fetchBat(String url,Path dest)throws Exception{
  String name=url.substring(url.lastIndexOf('/')+1);traceFixture(name);
  Files.copy(fixtureRelease().resolve(name),dest,StandardCopyOption.REPLACE_EXISTING);
 }
''' + s[s.index(' static Runtime.Version launcherVersion('):];p.write_text(s,encoding='utf8')
old,new=fixture/'oldsrc',fixture/'newsrc'
clone(oldsrc,old);clone(here,new)
build(old)
oldsha=(here/('qa6/official-0324-before.txt' if oldver=='5.0' else 'qa6/official-0324-bat60.txt')).read_text().splitlines()
for name in ('CAP-NHAT-CLIENT.bat','CAP-NHAT-SERVER.bat','CAP-NHAT-BOTH.bat'):
 assert sha(old/'out'/name)+'  '+name in oldsha,'Historical BAT reconstruction mismatch'
transport(old);transport(new);build(old);build(new)
# Fresh fixture release root with unchanged real game archives and staged fake transport BATs.
release=fixture/'public'
shutil.copytree(here/'public',release)
for line in (release/'SHA256.txt').read_text().splitlines():
 h,name=line.split('  ',1)
 assert sha(release/name)==h,'Original public release mismatch '+name
for p in (new/'out').glob('CAP-NHAT-*.bat'):shutil.copy2(p,release/p.name)
(release/'SHA256.txt').write_text(''.join(sha(p)+'  '+p.name+'\n' for p in sorted(release.iterdir()) if p.name!='SHA256.txt'),encoding='utf8')
shutil.copytree(old/'out',fixture/'oldbat')
(fixture/'qa6').mkdir()
for name in ('migrate_live.py','snap.jar','official-0324-before.txt','official-0324-bat60.txt'):
 shutil.copy2(here/'qa6'/name,fixture/'qa6'/name)
env=dict(os.environ,QA_BAT_FIXTURE='1',ISEKAI_QA_RELEASE=str(release.resolve()),QA_TEST_HOME=str((fixture/'test-home').resolve()))
subprocess.run([sys.executable,'qa6/migrate_live.py',side,oldver],cwd=fixture,env=env,check=True)
print('Windows local transport repeat GUI PASS; do not publish fixture BATs')
