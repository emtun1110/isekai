#!/bin/bash
set -eu
# Run in the source directory. Pass paths to the Forge Server folder and ECJ 3.38.0.
lib="$1/libraries"
mkdir -p classes
java -jar "$2" -17 -proc:none -encoding UTF-8 -cp "$(find -L "$lib" -name '*.jar'|paste -sd:)" -d classes Gift.java
jar cf Giftcode-1.0.0.jar -C classes gift META-INF giftcode.txt
