set -eu
cd "$(dirname "$0")/work/v62"
python3 build.py
mkdir -p ../../output/Beta62
cp ../run/b62.jar ../../output/Beta62/Isekai-1.1.2-beta.6.2.jar
if [ "${1:-}" = packs ]; then bash packs.sh; fi
