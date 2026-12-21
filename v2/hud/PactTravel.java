package vn.isekai;

/** Shared allowlist for the dedicated Atlas travel screens. */
final class PactTravel {
 static final int CLOUD_TAB=43, HOME_TAB=44;
 static final String CLOUD="i2:van_may", GARDEN="isekai:maydao", OVERWORLD="minecraft:overworld";
 static boolean command(String s){
  return switch(s){case "travel enter","travel exit","travel home","travel info","travel set"->true;default->false;};
 }
}
