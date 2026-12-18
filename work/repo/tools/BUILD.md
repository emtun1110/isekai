# Reproducing the server checks

Use an isolated copy of the server with Java 17, bound to loopback, after reviewing and accepting the Minecraft EULA. Never add Probe to a live server. It creates test transactions and writes probe.nbt. The distributed mod and generated game packs exclude Probe.

On Linux, after installing Forge 47.4.28 in the test server directory, put Probe.java there. Use ECJ 3.38.0 from Maven Central. The following commands are for a disposable test copy only.

```bash
set -e
mod=mods/Isekai-1.1.2-beta.1.jar
cp=$(find libraries -name '*.jar' | paste -sd:)
java -jar ecj.jar -17 -proc:none -cp "$mod:$cp" -d probebin Probe.java
cp "$mod" ./before-probe.jar
jar uf "$mod" -C probebin vn
java -Xmx4G @libraries/net/minecraftforge/forge/1.20.1-47.4.28/unix_args.txt nogui
```

Check logs/latest.log for TEST lines. Run stop from the server console. Discard the test environment afterwards. The test operates on an in-process ServerPlayer with no remote connection. It does not exercise a graphical client, account login or network latency.
