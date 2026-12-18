set -eu
mkdir -p repo/tools
url=https://raw.githubusercontent.com/emtun1110/isekai/59689835fde0d2059ac599227163c6a13aa0c575
for f in Isekai-1.1.2-beta.1.jar Pack.jar tools/Pack.java tools/verify.py; do
  test -e "repo/$f" || curl -fsSL "$url/$f" -o "repo/$f"
done
for a in asm asm-tree asm-analysis; do
  test -e "$a-9.7.1.jar" || curl -fsSLO "https://repo.maven.apache.org/maven2/org/ow2/asm/$a/9.7.1/$a-9.7.1.jar"
done
test -e ecj.jar || curl -fsSLo ecj.jar https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar
sha256sum -c inputs.sha256
python3 make.py
java -jar ecj.jar -17 -proc:none -cp classes -d classes BackupTest.java
java -Xverify:all -ea -cp classes:../output/Isekai-1.1.2-beta.3.jar vn.isekai.BackupTest
if test "${1:-}" = packs; then
  for f in ISEKAI-1.1.1-Client.mrpack ISEKAI-1.1.1-Server-Clean.zip; do
    test -e "$f" || curl -fsSL "https://github.com/emtun1110/isekai/releases/download/isekai/$f" -o "$f"
  done
  bash packs.sh
fi
