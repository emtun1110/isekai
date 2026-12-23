#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/../.."
root="$PWD"
lib="$root/work/run/Server/libraries"
jar=$(find "$root/output/V2" -maxdepth 1 -name 'Isekai-0.3.16.jar' -print -quit)
test -n "$jar"
cp="$jar:$root/output/V2/classes341:$(find -L "$lib" -name '*.jar' | paste -sd:)"
mkdir -p output/hudgate
java -jar work/ecj.jar -17 -proc:none -encoding UTF-8 -cp "$cp" -d output/hudgate v2/tests/desk/Hud{EditorCheck,EditorScreenCheck,ShortcutCheck}.java
testdir=$(mktemp -d)
trap 'rm -rf "$testdir"' EXIT
cd "$testdir"
for test in HudEditorCheck HudEditorScreenCheck HudShortcutCheck; do
 java -cp "$root/output/hudgate:$cp" "vn.isekai.$test"
done
