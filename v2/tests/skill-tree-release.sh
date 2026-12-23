#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
lib=work/run/Server/libraries
jar=output/V2/Isekai-0.3.18.jar
cp="$(echo work/run/Server/mods/rpgleveling-*.jar):$(echo work/run/Server/mods/irons_spellbooks-*.jar):$jar:output/V2/classes341:$(echo "$lib"/net/minecraftforge/forge/*/*-server.jar):$(find -L "$lib" -name '*.jar'|paste -sd:)"
classes=output/skill-tree-release
rm -rf "$classes"
mkdir -p "$classes"
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d "$classes" v2/tests/tree/SkillTree*.java v2/tests/SkillTree*ForgeCheck.java
for case in Balance Cadence Effect Icons Map OffenseMath Protection Remaining Reply Reset ServerTxn Slots Technique Wide; do
  java -Djava.awt.headless=true -cp "$classes:$cp" "vn.isekai.SkillTree${case}Check"
done
java -Djava.awt.headless=true -cp "$classes:$cp" vn.isekai.SkillTreeReleaseGate
python3 - "$classes" <<'PY'
import pathlib, re, sys, zipfile
compiled=pathlib.Path(sys.argv[1])/'vn/isekai'
required={'SkillTreeForgeCheck','SkillTreeOffenseForgeCheck','SkillTreeCadenceForgeCheck',
          'SkillTreeTechniqueForgeCheck','SkillTreeTimingForgeCheck','SkillTreeProtectionForgeCheck','SkillTreeRemainingForgeCheck'}
sources={p.name.removesuffix('.class') for p in compiled.glob('SkillTree*ForgeCheck.class')}
assert required <= sources, f'Missing live Forge fixture: {sorted(required-sources)}'
with zipfile.ZipFile('output/probe.jar','a') as probe:
    prior=set(probe.namelist())
    for cls in sorted(compiled.glob('SkillTree*ForgeCheck*.class')):
        assert re.fullmatch(r'SkillTree\w*ForgeCheck(?:\$[^.]+)?\.class',cls.name), cls.name
        target='vn/isekai/'+cls.name
        assert target not in prior, target
        probe.write(cls,target)
    assert probe.testzip() is None
with zipfile.ZipFile('output/V2/Isekai-0.3.18.jar') as release:
    assert not any(re.search(r'/SkillTree\w*(?:Check|Gate)(?:\$[^.]+)?\.class$', p) for p in release.namelist())
    assert {'vn/isekai/PactTreeScreen.class', 'vn/isekai/PactTreeServer.class',
            'vn/isekai/PactTreeTxn.class', 'vn/isekai/PactWire.class'} <= set(release.namelist())
    wire=release.read('vn/isekai/PactWire.class')
    assert b'015-tree-test' not in wire and bytes((1,0,3))+b'203' in wire, 'Release protocol was not promoted to 203'
PY
