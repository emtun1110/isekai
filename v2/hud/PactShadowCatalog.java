package vn.isekai;

/** Approved five-tier pilot. No other kit consumes these prices or combat rows. */
final class PactShadowCatalog {
 static final int KIT=26, MAX=5, RESET_COINS=5000;
 private static final int[] FIRST={5,15,25,35,55}, OFFSETS={0,5,10,15,25}, PRICE={1,5,10,15,30};
 private static final int[][] MANA={{20,20,20,20,20},{15,15,20,20,25},{30,30,30,30,30},{50,50,50,50,50},{80,80,80,80,80}};
 private static final int[][] CD={{16,15,14,13,12},{12,11,10,9,7},{13,13,13,13,13},{30,28,25,22,20},{120,115,110,105,100}};
 private static final float[][] DAMAGE={{0,0,0,0,0},{10,12.5f,15,20,25},{10,15,20,25,30},{20,25,30,35,45},{25,30,40,50,70}};
 private static final int[] STEALTH={4,5,6,7,10}, PIERCE={10,13,15,20,30};
 private static final double[] DASH={3,3.5,4,4.5,6};
 private static int index(int tier){return Math.max(0,Math.min(MAX-1,tier-1));}
 static int level(int slot,int before){return FIRST[slot]+OFFSETS[Math.max(0,Math.min(MAX-1,before))];}
 static int cost(int before){return PRICE[Math.max(0,Math.min(MAX-1,before))];}
 static PactJobSkills.Stats stats(int slot,int tier){
  int r=index(tier);return new PactJobSkills.Stats(MANA[slot][r],CD[slot][r],DAMAGE[slot][r],slot==0?STEALTH[r]:0);
 }
 static int penetration(int tier){return PIERCE[index(tier)];}
 static double dash(int tier){return DASH[index(tier)];}
 static int points(int progress){return 1+Math.max(1,progress)/3;}
 static int maxMana(int progress){return 100+5*Math.max(0,Math.min(10,progress/50));}
 static int spent(int rank){int total=0;for(int i=0;i<Math.max(0,Math.min(MAX,rank));i++)total+=PRICE[i];return total;}
}
