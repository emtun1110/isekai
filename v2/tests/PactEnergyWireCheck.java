package vn.isekai;
public final class PactEnergyWireCheck {
 static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
  String[] frame={"20/20","35/100","status"};
  String[] profile={"Hạng E • Tự do Lv1 • HP 20/20 • MP 17/100 • XP 0 • SP 1 •  • Mana 80/120"};
  need(PactEnergyWire.mp(frame,true,profile,true).display().equals("35/100"),"fresh frame MP wins");
  need(PactEnergyWire.mp(frame,false,profile,true).display().equals("17/100"),"stale frame falls back to split profile");
  need(PactEnergyWire.mana(profile,true).display().equals("80/120"),"separate character mana");
  need(PactEnergyWire.mp(frame,false,new String[]{"MP 17/100 • Mana —"},true).display().equals("17/100"),"explicit separate marker with unavailable Mana");
  need(PactEnergyWire.mana(profile,false).display().equals("—"),"stale mana never shown as current");
  String[] legacy={"Hạng E • Pháp sư Lv1 • HP 20/20 • MP 99/100 • XP 0 • SP 1"};
  need(PactEnergyWire.mp(frame,false,legacy,true).display().equals("—"),"legacy ambiguous MP not mislabelled");
  need(PactEnergyWire.mp(frame,true,legacy,true).display().equals("35/100"),"legacy frame still profession MP");
  need(PactEnergyWire.mp(new String[]{"20/20","100"},true,legacy,true).display().equals("100"),"legacy numeric frame shows known amount without inventing cap");
  need(PactEnergyWire.parse("0/100").current()==0,"zero energy is known");
  need(!PactEnergyWire.parse("1/0").known()&&!PactEnergyWire.parse("99999999999/100").known(),"bad values rejected");
  need(PactEnergyWire.parse("200/100").current()==200,"cap shrink may temporarily leave old current, display accurate");
  System.out.println("ENERGY WIRE MODEL PASS");
 }
}
