package vn.isekai;

/** Ten-tier Ảnh Bộ pilot only. Legacy careers retain their original catalog. */
final class PactShadowCatalog {
 static final int KIT=26, MAX=10, RESET_COINS=5000;
 private static final int[][] LEVEL={{5,10,20,40,75,125,250,500,800,1000},{25,50,80,125,200,350,500,800,1100,1500},{50,75,125,200,350,500,750,1000,1500,2000},{100,150,250,400,600,800,1100,1500,2000,2500},{150,225,350,500,750,1000,1400,1900,2500,3000}};
 private static final int[] PRICE={1,5,10,15,30,50,100,200,350,500};
 private static final int[][] MANA={{20,20,25,25,30,30,35,35,40,40},{20,25,30,35,40,45,50,55,60,60},{30,35,40,45,50,55,60,65,70,75},{50,55,60,65,70,75,80,85,90,100},{90,95,100,105,110,115,125,135,145,150}};
 private static final int[][] CD={{20,19,18,17,16,15,14,13,13,12},{14,13,12,11,10,9,8,8,7,7},{20,19,18,17,16,15,14,13,12,10},{50,48,46,44,42,40,38,36,34,30},{150,147,144,141,138,135,132,129,125,120}};
 private static final float[][] DAMAGE={{0,0,0,0,0,0,0,0,0,0},{10,15,30,50,75,100,150,200,300,400},{15,20,30,50,75,90,115,130,150,250},{30,45,70,110,160,230,320,450,600,800},{60,100,150,225,330,500,750,1050,1500,2000}};
 private static final int[] STEALTH={4,5,6,7,8,9,10,11,12,15}, PIERCE={10,15,20,25,30,35,40,45,50,60};
 private static final double[] DASH={3,3.5,4,4.5,5,5.5,6,7,8,10};
 private static int index(int tier){return Math.max(0,Math.min(MAX-1,tier-1));}
 static int level(int slot,int before){return LEVEL[slot][Math.max(0,Math.min(MAX-1,before))];}
 static int cost(int before){return PRICE[Math.max(0,Math.min(MAX-1,before))];}
 static PactJobSkills.Stats stats(int slot,int tier){
  int r=index(tier);return new PactJobSkills.Stats(MANA[slot][r],CD[slot][r],DAMAGE[slot][r],slot==0?STEALTH[r]:0);
 }
 static int penetration(int tier){return PIERCE[index(tier)];}
 static double dash(int tier){return DASH[index(tier)];}
 static int points(int progress){return Math.max(1,progress);}
 static int maxMana(int progress){return 100+5*Math.max(0,Math.min(20,progress/50));}
 static int regen(int progress){return maxMana(progress)>=200?10:5;}
 static int spent(int rank){int total=0;for(int i=0;i<Math.max(0,Math.min(MAX,rank));i++)total+=PRICE[i];return total;}
}
