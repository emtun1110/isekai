package vn.isekai;

import java.math.BigInteger;
import java.util.*;

/** Exact merchant-cost potential; do not round intermediate conversion steps.
 * Every supported conversion has nonincreasing total acquisition value.
 * Costs describe ordinary item IDs, never the separately authenticated rarity. */
final class PactConversionMath {
 static final Cost ZERO=Cost.of(0,1);
 record Cost(BigInteger numerator,BigInteger denominator) implements Comparable<Cost>{
  Cost {
   if(numerator.signum()<0||denominator.signum()<=0)throw new IllegalArgumentException("cost");
   BigInteger g=numerator.gcd(denominator);
   numerator=numerator.divide(g);denominator=denominator.divide(g);
  }
  static Cost of(long n,long d){return new Cost(BigInteger.valueOf(n),BigInteger.valueOf(d));}
  Cost plus(Cost b){return new Cost(numerator.multiply(b.denominator).add(b.numerator.multiply(denominator)),denominator.multiply(b.denominator));}
  Cost minusFloor(Cost b){
   BigInteger n=numerator.multiply(b.denominator).subtract(b.numerator.multiply(denominator));
   return new Cost(n.max(BigInteger.ZERO),denominator.multiply(b.denominator));
  }
  Cost divided(int n){return new Cost(numerator,denominator.multiply(BigInteger.valueOf(n)));}
  Cost times(int n){return new Cost(numerator.multiply(BigInteger.valueOf(n)),denominator);}
  Cost scaled(Cost part,Cost whole){return new Cost(numerator.multiply(part.numerator).multiply(whole.denominator),denominator.multiply(part.denominator).multiply(whole.numerator));}
  public int compareTo(Cost b){return numerator.multiply(b.denominator).compareTo(b.numerator.multiply(denominator));}
 }
 record Option(String item,String remainder,int count){
  Option(String item,String remainder){this(item,remainder,remainder==null?0:1);}
  Option {
   Objects.requireNonNull(item);if(count<0||count>64||((remainder==null)!=(count==0)))throw new IllegalArgumentException("remainder");
  }
 }
 record Recipe(String output,int quantity,List<List<Option>> ingredients){
  Recipe {
   Objects.requireNonNull(output);
   if(quantity<1||quantity>64||ingredients.isEmpty()||ingredients.stream().anyMatch(List::isEmpty))throw new IllegalArgumentException("recipe");
   ingredients=ingredients.stream().map(List::copyOf).toList();
  }
 }
 record Bundle(Map<String,Integer> outputs,List<List<Option>> ingredients){
  Bundle {
   outputs=Collections.unmodifiableMap(new TreeMap<>(outputs));
   ingredients=ingredients.stream().map(List::copyOf).toList();
  }
 }
 /** Cutting can return several distinct items. Keep one shared acquisition
  * constraint, never divide existing unequal components into equal prices:
  * doing so in a reversible assembly is an artificial cost-decreasing cycle.
  * Self-return tool/resource activities are not paid-input consumption. */
 static Optional<Bundle> bundle(Map<String,Integer> outputs,List<List<Option>> ingredients){
  if(outputs.isEmpty()||ingredients.isEmpty()||ingredients.stream().anyMatch(List::isEmpty))return Optional.empty();
  long total=0;
  for(var row:outputs.entrySet()){
   if(row.getValue()<1||row.getValue()>64)return Optional.empty();
   total+=row.getValue();
  }
  if(total>64||ingredients.stream().flatMap(List::stream).anyMatch(o->outputs.containsKey(o.item())))return Optional.empty();
  return Optional.of(new Bundle(outputs,ingredients));
 }
 static boolean lower(Map<String,Cost> prices,String id,Cost candidate,Set<String> changed){
  // Protect against malicious data-pack recipes whose denominator grows
  // exponentially. Zero is conservative for this affected item only.
  if(candidate.numerator.bitLength()>1024||candidate.denominator.bitLength()>1024)candidate=ZERO;
  Cost old=prices.get(id);if(old!=null&&old.compareTo(candidate)<=0)return false;
  prices.put(id,candidate);changed.add(id);return true;
 }
 static Cost minimum(Cost a,Cost b){return a==null?b:b==null?a:a.compareTo(b)<=0?a:b;}
 private static Cost consumed(Map<String,Cost> prices,Option o){
  Cost input=prices.get(o.item);
  if(input==null)return null;
  Cost returned=o.remainder==null?ZERO:prices.get(o.remainder);
  // Return edges are established before the main-output constraint. A
  // returned container/catalyst is not paid for again on every recipe.
  return returned==null?null:input.minusFloor(returned.times(o.count));
 }
 static Map<String,Cost> solve(Map<String,Cost> seeds,List<Recipe> recipes){return solveFrom(seeds,recipes,List.of());}
 static Map<String,Cost> solve(Map<String,Cost> seeds,List<Recipe> recipes,List<Bundle> bundles){
  if(bundles.isEmpty())return solve(seeds,recipes);
  // Certify all old recipes first so a reverse cut can preserve genuinely
  // known component costs instead of making allocation depend on sort order.
  return solveFrom(solve(seeds,recipes),recipes,bundles);
 }
 private static void relaxBundle(Map<String,Cost> prices,Bundle bundle,Set<String> changed){
  Cost input=ZERO;
  for(var alternatives:bundle.ingredients){
   Cost best=null;
   for(var o:alternatives)best=minimum(best,consumed(prices,o));
   if(best==null)return;
   input=input.plus(best);
  }
  Cost known=ZERO;int missing=0;
  for(var output:bundle.outputs.entrySet()){
   Cost prior=prices.get(output.getKey());
   if(prior==null)missing+=output.getValue();
   else known=known.plus(prior.times(output.getValue()));
  }
  // Where all existing outputs already fit, leave their exact prices.
  // Newly reachable output shares only the unallocated residual.
  Cost residual=input.minusFloor(known);
  boolean scale=known.compareTo(input)>0;
  for(var output:bundle.outputs.entrySet()){
   Cost prior=prices.get(output.getKey());
   if(prior==null)lower(prices,output.getKey(),residual.divided(missing),changed);
   else if(scale)lower(prices,output.getKey(),prior.scaled(input,known),changed);
  }
 }
 private static Map<String,Cost> solveFrom(Map<String,Cost> seeds,List<Recipe> recipes,List<Bundle> bundles){
  var prices=new HashMap<>(seeds);Set<String> changed=new HashSet<>();
  // Real fixed-size Minecraft recipe graphs settle rapidly. Exact fractions
  // prevent repeated loss in reversible block/nugget compression cycles.
  for(int depth=0;depth<96;depth++){
   changed.clear();
   for(Recipe r:recipes){
    for(var alternatives:r.ingredients)for(Option o:alternatives){
     Cost in=prices.get(o.item);if(in!=null&&o.remainder!=null)lower(prices,o.remainder,in.divided(o.count),changed);
    }
    Cost total=ZERO;boolean known=true;
    for(var alternatives:r.ingredients){
     Cost best=null;for(Option o:alternatives)best=minimum(best,consumed(prices,o));
     if(best==null){known=false;break;}total=total.plus(best);
    }
    if(known)lower(prices,r.output,total.divided(r.quantity),changed);
   }
   for(Bundle r:bundles)relaxBundle(prices,r,changed);
   if(changed.isEmpty())return Map.copyOf(prices);
  }
  // A cost-decreasing cycle cannot be certified with finite relaxation.
  // Conservatively set its still-changing outputs (and reachable dependants)
  // to zero, not the whole market. This also bounds adversarial data packs.
  var unresolved=new HashSet<>(changed);boolean grew;
  do{
   grew=false;
   for(Recipe r:recipes){
    boolean affected=false;
    for(var alternatives:r.ingredients)for(Option o:alternatives){
     if(unresolved.contains(o.item)){
      affected=true;if(o.remainder!=null)grew|=unresolved.add(o.remainder);
     }else if(o.remainder!=null&&unresolved.contains(o.remainder))affected=true;
    }
    if(affected)grew|=unresolved.add(r.output);
   }
   for(Bundle r:bundles){
    boolean affected=r.ingredients.stream().flatMap(List::stream).anyMatch(o->unresolved.contains(o.item)||(o.remainder!=null&&unresolved.contains(o.remainder)));
    if(affected)grew|=unresolved.addAll(r.outputs.keySet());
   }
  }while(grew);
  for(String item:unresolved)prices.put(item,ZERO);
  return Map.copyOf(prices);
 }
 /** 95% of certified cost, in hundredths of one coin, rounded down only here. */
 static int capCents(Cost cost){
  if(cost==null)return Integer.MAX_VALUE;
  return cost.numerator.multiply(BigInteger.valueOf(95)).divide(cost.denominator).min(BigInteger.valueOf(Integer.MAX_VALUE)).intValueExact();
 }
}
