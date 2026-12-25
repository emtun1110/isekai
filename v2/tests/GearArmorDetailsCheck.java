package vn.isekai;
public final class GearArmorDetailsCheck {
 public static void main(String[] args){
  int n=0,max=0;
  for(int f=1;f<=46;f++)for(int g=1;g<=12;g++){
   var boxes=PactGearArmorDetails.boxes(f,g);
   boolean expected=PactGearVisualProfile.armor(f)&&g>=5&&g<=10;
   if(boxes.isEmpty()==expected)throw new AssertionError(f+"/"+g);
   if(!expected)continue;n++;max=Math.max(max,boxes.size());
   if(new java.util.HashSet<>(boxes).size()!=boxes.size())throw new AssertionError("duplicate armor panels "+f+"/"+g);
   for(var b:boxes){
    if(!(b.x0()<b.x1()&&b.y0()<b.y1()&&b.z0()<b.z1()&&b.material()>=0&&b.material()<16&&Math.abs(b.x0())<=6&&Math.abs(b.x1())<=6&&Math.abs(b.y0())<=12&&Math.abs(b.y1())<=12&&Math.abs(b.z0())<=6&&Math.abs(b.z1())<=6))throw new AssertionError(b);
    if(b.part()==PactGearArmorDetails.Part.HEAD&&b.y1()>-7)throw new AssertionError("face obstruction");
   }
   if(g==9&&boxes.size()<=PactGearArmorDetails.boxes(f,5).size())throw new AssertionError("rank silhouette");
  }
  // The official 0.3.25 source already contained up to 25 panels (royal
  // chest). Keep that exact existing budget; no new armor boxes were added.
  if(n!=48||max!=25)throw new AssertionError(n+"/"+max);
  System.out.println("GEAR EQUIPPED DETAIL PLAN PASS "+n+" ARMOR PROFILES "+max+" MAX PANELS");
 }
}
