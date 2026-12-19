set -eu
cd "$(dirname "$0")/work/v65"
python3 build.py
mkdir -p ../../output/Beta65
cp ../run/b65.jar ../../output/Beta65/Isekai-1.1.2-beta.6.5.jar
if [ "${1:-}" = packs ]; then bash packs.sh; fi
