package vn.isekai;
/** Visual-only wearable fit. The full deployed glide silhouette remains at
 * its approved scale; grounded and crouched poses tuck the fans closer to
 * the back, retaining the original per-entity animated fold/glide blend. */
final class CelestialWingFit {
 record Fit(float x,float y,float z,float sx,float sy,float sz){}
 static float clamp(float x){return Float.isFinite(x)?Math.max(0,Math.min(1,x)):0;}
 static float mix(float a,float b,float t){return a+(b-a)*t;}
 static Fit resolve(float fold,float glide){
  float f=clamp(fold),g=clamp(glide);
  // Roots remain close to the upper back and separate on each side; a
  // slightly deeper crouched root keeps the folded feathers off the body.
  return new Fit(mix(.066f,.058f,g),mix(mix(.155f,.33f,f),.165f,g),
   mix(mix(.240f,.29f,f),.215f,g),mix(mix(.86f,.68f,f),1,g),
   mix(mix(.92f,.74f,f),1,g),mix(mix(.98f,.94f,f),1,g));
 }
}
