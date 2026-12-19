set -eu
cd "$(dirname "$0")/work/v64"
python3 build.py
mkdir -p ../../output/Beta64
cp ../run/b64.jar ../../output/Beta64/Isekai-1.1.2-beta.6.4.jar
if [ "${1:-}" = packs ]; then bash packs.sh; fi
