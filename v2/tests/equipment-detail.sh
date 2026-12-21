#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
mkdir -p output/gear
java -jar "${ISEKAI_ECJ:-work/ecj.jar}" -17 -proc:none -encoding UTF-8 -d output/gear \
  v2/hud/PactGearDetail.java v2/tests/gear/EquipmentDetailCheck.java
java -Djava.awt.headless=true -cp output/gear vn.isekai.EquipmentDetailCheck
