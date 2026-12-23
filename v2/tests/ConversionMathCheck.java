package vn.isekai;
import java.util.*;
import static vn.isekai.PactConversionMath.*;
/** A closed price potential across explicit merchant and conversion recipes. */
final class ConversionMathCheck {
 static void req(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 static Option opt(String k){return new Option(k,null);}
 static List<Option> slot(String... k){return Arrays.stream(k).map(ConversionMathCheck::opt).toList();}
 @SafeVarargs static Recipe recipe(String out,int count,List<Option>... slots){return new Recipe(out,count,List.of(slots));}
 static void mainCase(){
  var seeds=Map.of("log",Cost.of(24,16),"cherry",Cost.of(35,16),"cobble",Cost.of(27,96),"diorite",Cost.of(15,32),
    "bucket",Cost.of(12,1),"milk",Cost.of(16,1),"wheat",Cost.of(5,4),"iron",Cost.of(80,8));
  var rs=List.of(
    recipe("plank",4,slot("log","cherry")),
    recipe("stick",4,slot("plank"),slot("plank")),
    recipe("bowl",4,slot("plank"),slot("plank"),slot("plank")),
    recipe("slab",6,slot("cobble"),slot("cobble"),slot("cobble")),
    recipe("andesite",2,slot("cobble"),slot("diorite")),
    recipe("andesite_slab",6,slot("andesite"),slot("andesite"),slot("andesite")),
    recipe("nugget",9,slot("iron")), recipe("iron",1,slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget"),slot("nugget")),
    recipe("cake",1,List.of(new Option("milk","bucket")),slot("wheat")),
    recipe("cycle_unknown",1,slot("unknown")));
  var result=solve(seeds,rs);
  req(Cost.of(3,16).equals(result.get("stick")),"sticks use minimum alternate log acquisition and true output count; got "+result.get("stick"));
  req(Cost.of(9,32).equals(result.get("bowl")),"bowl fraction");
  req(Cost.of(9,64).equals(result.get("slab")),"slab fraction");
  req(Cost.of(10,1).equals(result.get("iron")),"exact reversible compression no rounding drift");
  req(Cost.of(21,4).equals(result.get("cake")),"subtract actual returned bucket value, not entire bucket purchase cost");
  req(result.get("cycle_unknown")==null,"unknown input must not arbitrarily devalue crafted resource");
  req(capCents(result.get("stick"))==17,"resale margin and final rounding");
  req(capCents(result.get("iron"))==950,"exact ordinary material margin");
  req(capCents(null)==Integer.MAX_VALUE,"unreachable output leaves existing valuation");
  // A recipe consumes a cheaper ingredient returning a previously expensive container.
  var withRemainder=solve(Map.of("milk",Cost.of(4,1),"bucket",Cost.of(12,1),"grain",Cost.of(1,1)),
    List.of(recipe("food",2,List.of(new Option("milk","bucket")),slot("grain"))));
  req(Cost.of(4,1).equals(withRemainder.get("bucket")),"returned item alone cannot exceed acquisition");
  req(Cost.of(1,2).equals(withRemainder.get("food")),"all outputs together bounded after remainder");
  // A multi-output cut shares one input's potential. Preserve existing
  // component acquisition values in a reversible expensive/cheap assembly.
  var cutting=List.of(bundle(Map.of("piece",2,"byproduct",1),List.of(slot("whole"))).orElseThrow(),
    bundle(Map.of("slice",4),List.of(slot("pie"))).orElseThrow(),
    bundle(Map.of("cart",1,"chest",1),List.of(slot("cart_chest"))).orElseThrow(),
    bundle(Map.of("valuable",1,"minor",1),List.of(slot("bought_bundle"))).orElseThrow());
  var linked=List.of(recipe("crumb",2,slot("piece")),
    recipe("pie",1,slot("slice"),slot("slice"),slot("slice"),slot("slice")),
    recipe("cart_chest",1,slot("cart"),slot("chest")),
    recipe("bought_bundle",1,slot("valuable"),slot("minor")));
  var cut=solve(Map.of("whole",Cost.of(12,1),"byproduct",Cost.of(1,1),"pie",Cost.of(1,1),
       "cart",Cost.of(30,1),"chest",Cost.of(2,1),"valuable",Cost.of(8,1),"minor",Cost.of(4,1),"bought_bundle",Cost.of(6,1)),linked,cutting);
  req(cut.get("piece").times(2).plus(cut.get("byproduct")).equals(Cost.of(12,1)),"all cut outputs jointly bounded");
  req(cut.get("byproduct").equals(Cost.of(1,1))&&cut.get("crumb").equals(Cost.of(11,4)),"known byproduct retained; later recipes use cut potential");
  req(cut.get("slice").equals(Cost.of(1,4))&&cut.get("pie").equals(Cost.of(1,1)),"reversible pie conversion no drift");
  req(cut.get("cart").equals(Cost.of(30,1))&&cut.get("chest").equals(Cost.of(2,1))&&cut.get("cart_chest").equals(Cost.of(32,1)),"reversible unequal components must not be split or flattened");
  req(cut.get("valuable").equals(Cost.of(4,1))&&cut.get("minor").equals(Cost.of(2,1)),"only genuinely cheaper purchased bundle lowers known outputs");
  req(bundle(Map.of("gravel",1,"flint",1),List.of(slot("gravel"))).isEmpty(),"self-return tool/resource grinding excluded");
  // A true multiplicative cycle converges conservatively to 0, only travel to related output.
  var cyclic=solve(Map.of("a",Cost.of(1,1),"unrelated",Cost.of(8,1)),
      List.of(recipe("b",2,slot("a")),recipe("a",1,slot("b"))));
  req(capCents(cyclic.get("a"))==0&&capCents(cyclic.get("b"))==0,"bounded cost-decreasing cycle");
  req(Cost.of(8,1).equals(cyclic.get("unrelated")),"no unrelated blanket price reduction");
 }
 public static void main(String[] args){mainCase();System.out.println("CONVERSION MATH PASS");}
}
