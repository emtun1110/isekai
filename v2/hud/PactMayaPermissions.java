package vn.isekai;

/** Default guests may visit only; task HELP remains a separate per-job permission. */
final class PactMayaPermissions {
 static final int BUILD=1,STORE=2,DENY_VISIT=4,ALL=7;
 static boolean valid(int bits){return bits>=0&&(bits&~ALL)==0;}
 static boolean visit(boolean owner,int bits){return owner||valid(bits)&&(bits&DENY_VISIT)==0;}
 static boolean build(boolean owner,int bits){return owner||visit(false,bits)&&(bits&BUILD)!=0;}
 static boolean store(boolean owner,int bits){return owner||visit(false,bits)&&(bits&STORE)!=0;}
 static int toggle(int expected,int current,int permission){
  if(expected!=current||!valid(current)||(permission!=BUILD&&permission!=STORE&&permission!=DENY_VISIT))return -1;
  // Legacy denied rows may contain dormant grants. Never restore them.
  if(permission==DENY_VISIT)return (current&DENY_VISIT)==0?DENY_VISIT:0;
  if((current&DENY_VISIT)!=0)return -1;
  return current^permission;
 }
 // Small reserved guest/owner build yard, away from the generated house, farm,
 // fixtures and previous decorations. Ground and existing house cannot be broken.
 static boolean buildYard(int dx,int dy,int dz){return dx>=-5&&dx<=-3&&dy>=1&&dy<=10&&dz>=10&&dz<=12;}
}
