#!/usr/bin/env bash
set -euo pipefail
mkdir -p work/qa work/client baseline
VERSION="${ISEKAI_QA_BASE:?}"
gh release download "v$VERSION" -p "Isekai-$VERSION-Server.zip" -p "ISEKAI-$VERSION-Client.mrpack" -p SHA256.txt -D baseline
echo "$MANIFEST  baseline/SHA256.txt" | sha256sum -c -
(cd baseline; grep -E " (ISEKAI-$VERSION-Client.mrpack|Isekai-$VERSION-Server.zip)$" SHA256.txt | sha256sum -c -)
unzip -q "baseline/Isekai-$VERSION-Server.zip" 'Server/*' -d work/qa
unzip -q "baseline/ISEKAI-$VERSION-Client.mrpack" 'overrides/mods/*' -d work/client
cp "work/qa/Server/mods/Isekai-$VERSION.jar" work/base.jar
echo "$BASE_JAR  work/base.jar" | sha256sum -c -
(cd work/qa/Server; for attempt in 1 2 3; do
 if java -jar forge-1.20.1-47.4.28-installer.jar --installServer; then exit 0; fi
 sleep "$((attempt*5))"
done; exit 1)
for attempt in 1 2 3; do
 if python v2/celestial/setup_client.py work/client work/qa/Server/forge-1.20.1-47.4.28-installer.jar; then ok=1; break; fi
 rm -rf work/client/versions
 sleep "$((attempt*5))"
done
test "${ok:-0}" = 1
python v2/gear0328/fetch_deps.py work/deps
curl -fsSL --retry 3 https://cdn.modrinth.com/data/gzevkJbM/versions/a7chTVuf/photon-forge-1.20.1-1.1.17.jar -o work/deps/photon-forge-1.20.1-1.1.17.jar
echo '3bd09a759744e9e3b3e7315eaafa9dcd27945ef13331148e8b8169950560e5fb  work/deps/photon-forge-1.20.1-1.1.17.jar' | sha256sum -c -
curl -fsSL --retry 3 https://maven-central.storage-download.googleapis.com/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar -o work/ecj.jar
echo '97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e  work/ecj.jar' | sha256sum -c -
