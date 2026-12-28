package vn.isekai;
final class SkillGlyph {
 private static void paint(Royal u,int[] shape,int x,int y,int tint){
  for(int r=0;r<12;r++)for(int c=0;c<12;c++)if((shape[r]&(2048>>c))!=0)u.box(x+c,y+r,1,1,r==0||r==11?tint:((r<4&&c>1&&c<10&&tint!=Royal.D)?Royal.W:tint));
 }
 static void draw(Royal u,int kit,int slot,int x,int y,int tint){if(kit>=0&&kit<32&&slot>=0&&slot<5)paint(u,SkillGlyphRaster.all[kit*5+slot],x,y,tint);else Badge.glyph(u,Math.max(0,Math.min(4,slot)),x,y,tint);}
 static void draw(Royal u,String name,int slot,int x,int y,int tint){
  if(name.startsWith("Lướt lại •"))name="Lướt màn đêm";
  int id=SkillGlyphRaster.qualified.getOrDefault(Royal.job()+"\u0000"+name,SkillGlyphRaster.names.getOrDefault(name,-1));
  if(id>=0)paint(u,SkillGlyphRaster.all[id],x,y,tint);else Badge.glyph(u,Math.max(0,Math.min(4,slot)),x,y,tint);
 }
 static int heldFamily(){var player=Royal.mc().f_91074_;return player==null?0:PactGearAffixes.family(player.m_21205_());}
 static void weapon(Royal u,int family,int x,int y,int tint){
  int[] a=SkillGlyphRaster.weaponPattern(family);if(a==null)Badge.glyph(u,0,x,y,tint);else paint(u,a,x,y,tint);
 }
}
