package vn.isekai;
/** Refine the additional mesh/atlas sprite only; existing emission, life and culling remain unchanged. */
final class AstralNovaPolish {
 static void stamp(SigilFx.Batch batch,int kind,double x,double y,double z,int color,int seed,double age,double motion){
  int before=batch.decals.size();VfxNova.stamp(batch,kind,x,y,z,color,seed,age,motion);
  if(kind==1||kind<2||kind>7||batch.decals.size()!=before+1)return; // warning sprite stays exact
  SigilFx.Tile tile=batch.decals.get(before);int id=switch(kind){
    case 2 -> (seed&3)==0?47:43; // directional weapon grit
    case 3 -> (seed&1)==0?3:2; // small equipment spark
    case 4 -> (seed&1)==0?53:46; // staff charge/magic lattice
    case 5 -> (seed&1)==0?50:25; // soft aura
    case 6 -> (seed&3)==0?62:12; // shadow crescent/silk
    case 7 -> (seed&1)==0?5:2; // compact event sparkle
    default -> tile.id();};
  double factor=kind==6?.83:kind==2?.90:kind==4?.86:.88;
  float opacity=(float)Math.min(1,tile.opacity()*factor);batch.decals.set(before,new SigilFx.Tile(id,tile.a(),tile.b(),tile.c(),tile.d(),tile.rgb(),opacity));
 }
}
