set -euo pipefail
test "$GITHUB_REF" = refs/heads/qa/ultimate-stability-053-f621e36c
sed -i "s@refs/heads/qa/ultimate-major-0.3.49@$GITHUB_REF@g" qa/ultimate/matched_perf.py
mv work matched-pristine
order="A B"
if [[ "$1" == pair2 ]]; then order="B A"; fi
for which in $order; do
  cp -a matched-pristine work
  if [[ "$which" == A ]]; then
    for d in work/qa/Server/mods work/client/overrides/mods; do
      cp work/base.jar "$d/Isekai-0.3.53.jar"
    done
    cp work/base.jar work/exact.jar
  fi
  xvfb-run -a -s "-screen 0 1280x720x24" python -u qa/ultimate/matched_perf.py menu "$which"
  mv work "finished-$which"
done
