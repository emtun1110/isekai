#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
lib=work/run/Server/libraries
jar=$(find output/V2 -maxdepth 1 -name 'Isekai-*.jar' | sort -V | tail -1)
cp="$jar:output/V2/classes341:$(find -L "$lib" -name '*.jar' | paste -sd:)"
mkdir -p output/appraisal-screen
java -jar "${ISEKAI_ECJ:-work/ecj.jar}" -17 -proc:none -encoding UTF-8 -cp "$cp" -d output/appraisal-screen $(find v2/tests/appraisal/net -name '*.java') v2/tests/appraisal/PactWire.java v2/tests/appraisal/AppraisalScreenCheck.java v2/tests/appraisal/AppraisalRecoveryScreenCheck.java v2/tests/appraisal/AppraisalHubCheck.java
java -Djava.awt.headless=true -cp "output/appraisal-screen:$cp" vn.isekai.AppraisalScreenCheck
java -Djava.awt.headless=true -cp "output/appraisal-screen:$cp" vn.isekai.AppraisalRecoveryScreenCheck
java -Djava.awt.headless=true -cp "output/appraisal-screen:$cp" vn.isekai.AppraisalHubCheck
