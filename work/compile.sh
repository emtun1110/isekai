set -eu
cp=asm-9.7.1.jar:asm-tree-9.7.1.jar:asm-analysis-9.7.1.jar
base=repo/Isekai-1.1.2-beta.1.jar
java -jar ecj.jar -17 -encoding UTF-8 -proc:none -cp "$cp:$base" -d classes Fast.java Patch3.java
java -cp "classes:$cp" Patch3 "$base"
java -jar ecj.jar -17 -proc:none -cp "classes:$base" -d classes Test3.java
java -Xverify:all -ea -cp "classes:$base" vn.isekai.Test3
