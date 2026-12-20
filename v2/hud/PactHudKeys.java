package vn.isekai;

final class PactHudKeys {
 private PactHudKeys(){}
 // Only the legacy HUD handler sees unbound. Other handlers receive the real key.
 static int legacyKey(int key){
  return switch(key){case 72,75,76,86->-1;default->key;};
 }
}
