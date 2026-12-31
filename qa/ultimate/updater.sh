#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$d" v2/{Update,Launcher,LauncherHealth,Pair,Sky,PrivateAssetSync}.java v2/private037/{OfflineAccess,PrivateTunnel,PrivateAccessConfig,OfflineSetup}.java qa6/{PlannerTest,RestartHandoffCheck}.java qa7/ManualStartupTest.java qa/ultimate/{PairIdle,WorldCopy,MissingDefaults,PairRecovery}.java
cp v2/client-defaults/isekai-*.properties "$d/"
run(){ java -Duser.home="$d" -Djava.awt.headless=true -cp "$d" "$@"; }
run -ea WorldCopy
run -ea MissingDefaults
run -ea PairRecovery forgeserver
run -ea PairRecovery forgeclient
run -ea PairRecovery locked
run -ea PairRecovery
run PairIdle forgeclient
run PairIdle forgeserver
run PairIdle
for t in PlannerTest RestartHandoffCheck ManualStartupTest; do run "$t"; done
