"""Compile a local client preview on the verified official 0.3.55 mod."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
from tempfile import TemporaryDirectory
import hashlib, os, subprocess, sys, struct, zlib

here=Path(__file__).resolve().parent
base,libs,ecj,asm,dest=map(lambda p:Path(p).resolve(),sys.argv[1:6])
def require(ok,msg):
    if not ok: raise ValueError(msg)
for f,h in [(base,'653a1321b1a8b60f4ced3efe3c6af49fc9b79e293c8880dde8f827ae17f7b8a1'),
            (ecj,'97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e'),
            (asm,'adf46d5e34940bdf148ecdd26a9ee8eea94496a72034ff7141066b3eea5c4e9d')]:
    require(hashlib.sha256(f.read_bytes()).hexdigest()==h,str(f))
forge=libs/'net/minecraftforge/forge/1.20.1-47.4.28/forge-1.20.1-47.4.28-client.jar'
require(forge.is_file(),'Forge client libraries missing')
cp=os.pathsep.join(map(str,[base,asm,forge]+[p for p in sorted(libs.rglob('*.jar'))
    if p!=forge and not any(x in p.name for x in ('-slim','-extra','installertools','-server.jar','server-'))]))
def run(*args):
    subprocess.run(['java',*map(str,args)],check=True)
def compile_to(dst,*files):
    run('-jar',ecj,'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',dst,*files)
def atlas():
    # Four grayscale materials tinted by the client. Etched steel, gilt, enamel, crystal.
    def chunk(k,b):
        return struct.pack('>I',len(b))+k+b+struct.pack('>I',zlib.crc32(k+b))
    data=bytearray()
    for row in range(64*51):
        pattern,y=divmod(row,64)
        data.append(0)
        for i in range(256):
            tile,x=divmod(i,64)
            edge=min(x,63-x,y,63-y)
            u=abs(2*x-63)
            v=abs(2*y-63)
            gloss=max(0,32-abs(x+y-42))
            value=[160+(x*5+y*13)%18+gloss,244-u+gloss,172+gloss+(44 if (u+v)%32<5 else 0),
                   255-(u+v)//3+gloss][tile]
            if pattern and tile==2:
                # A band of mirrored chevrons engraved with the six landmark bits.
                band=min(5,u//11)
                if pattern>>band&1 and abs(v-(u%22)*2-6)<6:value=245
                if abs(v+u-52)<4:value=112
            if pattern and tile==0 and (x+pattern*y//9)%29<2:value+=17
            if edge<4:value=248 if edge<2 else 116
            data.append(min(255,value))
    return (b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',256,3264,8,0,0,0,0))
            +chunk(b'IDAT',zlib.compress(data,9))+chunk(b'IEND',b''))

with TemporaryDirectory() as tmp:
    t=Path(tmp)
    from deps import gecko
    cp=os.pathsep.join([cp,*map(str,gecko(sys.argv[6],t))])
    fx='PactBossFxClient.java'
    mix='PactBossPoseMixin.java'
    source=(here.parent/'hud'/fx).read_text(encoding='utf8')
    start=source.index('  var mc=',source.index('Pose actorPose('))
    stop=source.index('  var vel=',start)
    body=source[start:stop].replace('return PactBossPosePlan.REST;', 'return false;')
    require(body.count('return false;')==4,'review updated boss guards')
    body=body.replace('var s=track.scene();','var s=track.scene();if(body!=(s.floor()%50==0))return false;')
    method="""
 static boolean divine(net.minecraft.world.entity.LivingEntity actor,float partial,
     com.mojang.blaze3d.vertex.PoseStack stack,net.minecraft.client.renderer.MultiBufferSource buffers,
     int light,net.minecraft.client.model.EntityModel<?> model,boolean body){
"""+body+"""
  double dx=actor.m_20185_()-viewer.m_20185_(),dy=actor.m_20186_()-viewer.m_20186_(),dz=actor.m_20189_()-viewer.m_20189_();
  int recent=1;
  if(actors.size()>1)for(var other:actors.values()){
   if(other!=track && other.scene().roomX()==s.roomX() && t>=other.born() && t-other.born()<=80)recent++;
  }
  return DivineBoss.emit(s,t-track.born()+(double)partial,t+(double)partial,motion,dx*dx+dy*dy+dz*dz,recent,actor,stack,buffers,light,model,body);
 }
"""
    (t/fx).write_text(source[:source.rindex('}')]+method+'}',encoding='utf8')
    src=(here.parent/'hud'/mix).read_text(encoding='utf8')
    src=src[:src.rindex("}")]+(here/"body.mixin").read_text()+"}"
    pos=src.index('  if(!isekai$poses',src.index('void isekai$restore('))
    (t/mix).write_text(src[:pos]+'  vn.isekai.DivineBoss.draw(actor,partial,stack,buffers,light,f_115290_,false);\n'+src[pos:],encoding='utf8')
    compile_to(t,t/fx,t/mix,here/'DivinePlan.java',here/'DivineBody.java',here/'DivineSovereign.java',here/'DivineGeo.java',here/'DivineBoss.java',here/'Bridge.java',here/'PlanTest.java')
    run('-ea','-cp',t,'vn.isekai.PlanTest')
    key='vn/isekai/PactBossFxClient.class'
    with ZipFile(base) as original:
        (t/'old.class').write_bytes(original.read(key))
        run('-cp',str(t)+os.pathsep+str(asm),'Bridge',t/'old.class',t/key)
        overlay={p.relative_to(t).as_posix():p.read_bytes() for p in (t/'vn/isekai').glob('Divine*.class')}
        mixin='vn/isekai/mixin/PactBossPoseMixin.class'
        overlay[mixin]=(t/mixin).read_bytes()
        overlay[key]=(t/'old.class').read_bytes()
        overlay['assets/isekai/textures/entity/divine53.png']=atlas()
        for asset in (here/'assets').rglob('*'):
            if asset.is_file():overlay['assets/isekai/'+asset.relative_to(here/'assets').as_posix()]=asset.read_bytes()
        require(set(overlay).intersection(original.namelist())=={key,mixin},'unexpected collision')
        with ZipFile(dest,'x') as out:
            for n in sorted(set(original.namelist())|set(overlay)):
                out.writestr(ZipInfo(n),overlay[n] if n in overlay else original.read(n),compress_type=ZIP_DEFLATED)
        with ZipFile(dest) as result:
            require(result.testzip() is None,'CRC failure')
            for n in original.namelist():
                if n not in overlay:require(original.read(n)==result.read(n),n)
            print('PASS client delta',sorted(overlay))
