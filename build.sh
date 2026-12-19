set -eu
cd work
test -d run/Server/libraries
bash rebuild.sh
cp ../output/Isekai-1.1.2-beta.3.jar run/b3.jar
(cd v4 && sha256sum -c hashes && bash build)
(cd v5 && python3 build.py)
cp run/b5.jar ../output/Isekai-1.1.2-beta.5.jar
cd ../output
grep 'beta.5.jar$' ../SHA256.txt | sha256sum -c -
cd ../work/v6
python3 build.py
cp ../run/b6.jar ../../output/Isekai-1.1.2-beta.6.jar
cd ../../output
grep 'beta.6.jar$' ../SHA256-BETA6.txt | sha256sum -c -
cd ../work/v61
python3 build.py
cp ../run/b61.jar ../../output/Isekai-1.1.2-beta.6.1.jar
cd ../../output
sha256sum -c ../SHA256-BETA61.txt
