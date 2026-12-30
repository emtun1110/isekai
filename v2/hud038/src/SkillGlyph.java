package vn.isekai;
final class SkillGlyph {
 // Preserve the original weapon-power rendering exactly.
 private static void paint(Royal u,int[] shape,int x,int y,int tint){
  for(int r=0;r<12;r++)for(int c=0;c<12;c++)if((shape[r]&(2048>>c))!=0)u.box(x+c,y+r,1,1,r==0||r==11?tint:((r<4&&c>1&&c<10&&tint!=Royal.D)?Royal.W:tint));
 }
 private static int blend(int a,int b,int percent){
  int inv=100-percent;
  return 0xff000000|(((((a>>16)&255)*inv+((b>>16)&255)*percent)/100)<<16)
       |(((((a>>8)&255)*inv+((b>>8)&255)*percent)/100)<<8)|(((a&255)*inv+(b&255)*percent)/100);
 }
 private static boolean normal(int tint){for(int c:Badge.colors)if(c==tint)return true;return false;}
 private static int careerTint(int id,int tint){
  // Ảnh Bộ's pentagram is violet, also in the learned HUD and skill cards.
  return id==26*5+4&&normal(tint)?0xffbb9bff:tint;
 }
 private static int careerHighlight(int id,int tint,int base){
  if(tint==Royal.D)return tint; // cooldown remains muted
  if(!normal(tint))return blend(base,Royal.W,36); // active and low-mana state color retained
  int kit=id/5;
  int accent=kit==26?0xffe2ceff:0xff000000|PactCareerFxPlan.style(kit).accent();
  return blend(blend(base,accent,60),Royal.W,32);
 }
 private static void career(Royal u,int id,int x,int y,int tint){
  int[] shape=SkillGlyphRaster.all[id],highlight=SkillGlyphRaster.highlights[id];
  int base=careerTint(id,tint),hi=careerHighlight(id,tint,base);
  paintArt(u,shape,highlight,x,y,base,hi);
 }
 private static void paintArt(Royal u,int[] shape,int[] highlight,int x,int y,int base,int hi){
  // Batch adjacent same-color pixels into a single fill. Stable at both full
  // and compact HUD scales; artwork never allocates while a frame is drawn.
  for(int r=0;r<12;r++){
   int c=0;
   while(c<12){
    int bit=2048>>c;
    if((shape[r]&bit)==0){c++;continue;}
    boolean light=(highlight[r]&bit)!=0;int start=c++;
    while(c<12&&(shape[r]&(2048>>c))!=0&&((highlight[r]&(2048>>c))!=0)==light)c++;
    u.box(x+start,y+r,c-start,1,light?hi:base);
   }
  }
 }
 static void draw(Royal u,int kit,int slot,int x,int y,int tint){if(kit>=0&&kit<32&&slot>=0&&slot<5)career(u,kit*5+slot,x,y,tint);else Badge.glyph(u,Math.max(0,Math.min(4,slot)),x,y,tint);}
 static void draw(Royal u,String name,int slot,int x,int y,int tint){
  int id=SkillGlyphRaster.resolve(Royal.job(),name);
  if(id>=0)career(u,id,x,y,tint);else Badge.glyph(u,Math.max(0,Math.min(4,slot)),x,y,tint);
 }
 static int heldFamily(){var player=Royal.mc().f_91074_;return player==null?0:PactGearAffixes.family(player.m_21205_());}
 static void weapon(Royal u,int family,int x,int y,int tint){
  var weapon=PactGearCatalog.family(family);
  if(weapon==null||weapon.active()==null){Badge.glyph(u,0,x,y,tint);return;}
  if(family>=0&&family<SkillGlyphRaster.weaponArt.length&&SkillGlyphRaster.weaponArt[family]!=null){
   int accent=switch(family){case 8,35->0xffd7faff;case 9->0xffff9dac;case 19,39->0xffd8bcff;case 40->0xffffd17a;case 41->0xffb6e8ff;default->Royal.W;};
   paintArt(u,SkillGlyphRaster.weaponArt[family],SkillGlyphRaster.weaponLight[family],x,y,tint,blend(tint,accent,45));
  }else paint(u,SkillGlyphRaster.weaponPattern(family),x,y,tint);
 }
}
