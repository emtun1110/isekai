#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/../../.."
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$d" v2/hud/PactCosmetic{Authority,Catalog,Queue}.java qa/ultimate/purchase/{AuthorityProbe,QueueProbe}.java
java -ea -cp "$d" vn.isekai.AuthorityProbe
java -ea -cp "$d" vn.isekai.QueueProbe
