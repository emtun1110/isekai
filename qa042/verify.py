from pathlib import Path
__file__=str(Path('v2/visual0331/forge_qa.py').resolve())
exec(compile(Path(__file__).read_text().split('def files(names):')[0],__file__,'exec'),globals())
fixture=(root/'v2/tests/tower/BossRecovery0331ForgeCheck.java').read_text()
prefix=fixture.split('  var game=')[0].replace('BossRecovery0331ForgeCheck','WalletQA')
assert 'var server=event.getServer()' in prefix
src=Path('work/WalletQA.java')
src.write_text(prefix+"""
 try{
  for(boolean smart:new boolean[]{false,true})for(int t=0;t<4;t++){
   var p=player(server,level,1331+t);
   String file="wallet-"+smart+"-"+t+".dat";
   var read=Arrays.stream(net.minecraft.nbt.NbtIo.class.getMethods()).filter(m->m.getReturnType()==net.minecraft.nbt.CompoundTag.class&&Arrays.equals(m.getParameterTypes(),new Class[]{java.io.InputStream.class})).findFirst().orElseThrow();
   net.minecraft.nbt.CompoundTag root;
   try(var in=new java.io.FileInputStream(file)){root=(net.minecraft.nbt.CompoundTag)read.invoke(null,in);}
   var state=PactCosmeticServer.state(p);
   state.m_128365_("PlayerPersisted",root.m_128469_("PlayerPersisted"));
   state.m_128359_("isekai_equipped58",root.m_128461_("isekai_equipped58"));
   long expected=0,coins=500000000;
   String last="";
   var list=PactCosmeticCatalog.models();ck(list.size()==58,"catalog");
   for(int i=0;i<58;i++)if(t==3||i%2==t-1){
    expected|=1L<<i;last=list.get(i).code();coins-=list.get(i).price();
   }
   long actual=PactCosmeticServer.ownedMask(p);
   ck(actual==expected,"rights "+file);
   ck(state.m_128461_("isekai_equipped58").equals(last),"selected");
   ck(new Journey(PactGift3.wallet(p)).coin().longValueExact()==coins,"balance");
   System.out.println("WALLET042 "+file+" owned="+Long.bitCount(actual)+" coins="+coins+" selection=true");
  }
  System.out.println("WALLET042 VERIFIED");
 }catch(Throwable e){e.printStackTrace();System.out.println("FORGE FAIL wallet");}
 }
}
""")
for entry in external:shutil.copy2(deps/entry['name'],mods/entry['name'])
for p in Path("samples").glob("wallet-*.dat"):shutil.copy2(p,server/p.name)
(server/'eula.txt').write_text('eula=true\n')
jvm.write_text('-Xms768M\n-Xmx3G\n-XX:ActiveProcessorCount=4\n')
classes=Path("work/test")
compile(classes,candidate,[src])
old.unlink()
overlay(candidate,target,classes)
settings("wallet")
for label in ('first','restart'):
 try:boot(label,{},['WALLET042 VERIFIED'])
 finally:
  for line in (logs/(label+'.log')).read_text(errors='replace').splitlines():
   if 'WALLET042' in line or 'Exception:' in line or 'AssertionError' in line:print(line[-150:])
