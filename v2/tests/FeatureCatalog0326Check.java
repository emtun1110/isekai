package vn.isekai;
public final class FeatureCatalog0326Check{
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var a=new PactAtlas(null);a.select(0);a.directory=true;a.filter();a.group(0);
  check(a.shownRows.size()==12,"12 feature groups");
  for(int i=1;i<=12;i++){
   a.group(i);check(!a.shownRows.isEmpty(),"group "+i+" empty");
   var choices=java.util.List.copyOf(a.shownRows);
   for(var e:choices){
    check(e.cmd().matches("@[0-9]+"),"catalogue navigation only");
    int target=Integer.parseInt(e.cmd().substring(1));
    check(target>=1&&target<PactIndex.tabs.length,"valid live tab");
    a.pick(e);check(a.tab==target&&a.featureGroup<0,"route to live tab");
    a.back();check(a.featureGroup==i,"Back retains group");
   }
  }
  a.query="xxx-no-match";a.filter();check(a.shownRows.isEmpty(),"filter group search only");
  a.query="";a.filter();check(!a.shownRows.isEmpty(),"clear search");
  System.out.println("FEATURE CATALOG 0326 PASS");
 }
}
