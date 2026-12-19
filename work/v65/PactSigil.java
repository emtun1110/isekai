package vn.isekai;

/** Seven rows of seven pixels per emblem. No dependency on symbol fonts. */
final class PactSigil {
 static final int[][] masks={
  {8,8,42,127,42,8,8},{3,7,14,92,56,52,66},{8,28,8,54,119,62,42},
  {62,34,46,34,46,34,62},{42,62,20,20,28,54,127},{65,99,62,107,62,20,28},
  {65,99,54,28,42,73,0},{62,65,127,73,119,65,127},{8,28,28,8,62,127,65},
  {62,34,60,32,32,32,112},{119,93,85,85,85,93,119},{20,85,65,28,62,127,54},
  {8,28,62,107,42,42,62},{4,126,4,0,16,63,16},{8,28,127,62,28,54,34},
  {14,24,48,48,49,30,12},{65,99,119,62,28,20,34},{8,42,28,119,28,42,8},
  {28,42,119,99,119,42,28}
 };
 static void draw(PactOverlay p,int id,int x,int y,int color){
  for(int j=0;j<7;j++){
   int bits=masks[id][j];
   for(int i=0;i<7;){
    if((bits&(64>>i))==0){i++;continue;}
    int begin=i++;
    while(i<7&&(bits&(64>>i))!=0)i++;
    p.rect(x+begin,y+j,i-begin,1,color);
   }
  }
 }
}
