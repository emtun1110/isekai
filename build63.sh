set -eu
cd "$(dirname "$0")/work/v63"
python3 build.py
mkdir -p ../../output/Beta63
cp ../run/b63.jar ../../output/Beta63/Isekai-1.1.2-beta.6.3.jar
if [ "${1:-}" = packs ]; then bash packs.sh; fi
