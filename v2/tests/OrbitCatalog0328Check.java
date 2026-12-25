package vn.isekai;
import java.util.*;
public final class OrbitCatalog0328Check {
 public static void main(String[] args){
  for(int t:new int[]{0,1,4,5,6,7,8,9}){
   int[] weights=PactOrbit.odds(t);int expected=t<2?100:10000;
   if(Arrays.stream(weights).sum()!=expected)throw new AssertionError("weight sum "+t);
   if(t<2){
    var rows=PactOrbitCatalog.rows(t,0);
    if(rows.size()!=8||rows.stream().mapToInt(PactOrbitCatalog.Row::pity).sum()!=100)throw new AssertionError("regular/pity");
    for(int i=0;i<rows.size();i++){var r=rows.get(i);if(r.weight()!=weights[i]||r.denominator()!=100||!r.name().startsWith(Luck.wheel[i]))throw new AssertionError("ordinary reward");}
   }else for(int g=0;g<weights.length;g++){
    var rows=PactOrbitCatalog.rows(t,g);int[] pool=PactOrbit.pools[t-4];
    if(rows.size()!=pool.length||rows.stream().mapToInt(PactOrbitCatalog.Row::weight).sum()!=pool.length*weights[g])throw new AssertionError("catalog size");
    for(int i=0;i<rows.size();i++){
     var row=rows.get(i);
     if(row.id()!=pool[i]||row.grade()!=PactOrbit.floor(t)+g||row.denominator()!=10000*pool.length)throw new AssertionError("gear mapping");
    }
    for(int height:new int[]{160,230,340}) if(PactOrbitCatalog.pageSize(height)*(PactOrbitCatalog.maxPage(t,height)+1)<rows.size())throw new AssertionError("missing page");
   }
  }
  Set<PactOrbitVisual.Theme> themes=new HashSet<>();
  for(int t:new int[]{0,1,4,5,6,7,8,9})themes.add(PactOrbitVisual.theme(t));
  if(themes.size()!=8)throw new AssertionError("theme duplication");
  System.out.println("ORBIT CATALOG 8 WHEELS PASS — complete grade pools, real odds + pity, distinct themes");
 }
}
