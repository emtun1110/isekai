"""Generate the animated crown/wing models worn by tower bosses."""
import json

def install(data):
    key='assets/minecraft/models/item/knowledge_book.json'
    root=json.loads(data[key])
    overrides=root['overrides']
    assert max(x['predicate']['custom_model_data'] for x in overrides)<720000
    palette=['amethyst_block','diamond_block','redstone_block','purpur_block','gold_block','crying_obsidian']
    for number in range(401):
        family=((number+19)//20)%6
        for stage in range({0:2,100:4,200:5,300:6,400:8}.get(number,3)):
            form=stage%3
            code=720000+number*8+stage
            name='sky_crown_'+str(code)
            parts=[]
            def box(x,y,z,w,h,d,color):
                lo=[x,y,z]
                hi=[x+w,y+h,z+d]
                assert min(lo)>=-16 and max(hi)<=32
                parts.append({'from':lo,'to':hi,'shade':False,'faces':{
                    face:{'texture':'#'+color,'uv':[0,0,16,16]}
                    for face in ('up','down','north','south','west','east')}})
            box(4,6,6,8,2,4,'rim')
            box(7,5,5,2,5,2,'gem')
            for side in (-1,1):
                def blade(x,y,w,h,material):
                    box(8+x if side>0 else 8-x-w,y,7,w,h,2,material)
                blade(3,7,2,3+form,'rim')
                for i in range(3+form):
                    x=5+i*3
                    y=8+i*(family%3+1)
                    if family==0: # crescent
                        blade(x,6+i*i//2,3,3,'gem')
                    elif family==1: # pinions
                        blade(x,5+i,3,4+i,'gem')
                    elif family==2: # forked horns
                        blade(x,y-2,3,4,'rim')
                        blade(x+1,y+2,1,3,'gem')
                    elif family==3: # broken mirror
                        blade(x,5+(i%2)*5,2,6,'gem')
                    elif family==4: # cathedral spires
                        blade(x,7,2,3+2*i,'rim')
                        blade(x,11+2*i,2,2,'gem')
                    else: # eclipse
                        blade(x,5+i,3,2,'rim')
                        blade(x,15-i,3,2,'gem')
                if number%20==0 or form==2:
                    blade(1,10,1,5+form,'gem')
                    blade(2,15+form,2,2,'rim')
            for i in range(5):
                if (number%20+1)&(1<<i):box(3+2*i,3,6,1,2,1,'rim')
            for bit in range(5):
                if (number//20)&(1<<bit):box(3+2*bit,1,6,1,1,1,'gem')
            if stage>=3:box(7,12,7,2,stage,2,'rim')
            textures={'gem':'minecraft:block/'+palette[family],
                      'rim':'minecraft:block/'+['iron_block','gold_block','sea_lantern'][form]}
            if number==100:textures['gem']='minecraft:block/'+['obsidian','amethyst_block','diamond_block'][form]
            data['assets/isekai/models/item/'+name+'.json']=json.dumps(
                {'textures':textures,'elements':parts},separators=(',',':')).encode()
            overrides.append({'predicate':{'custom_model_data':code},'model':'isekai:item/'+name})
    overrides.append({'predicate':{'custom_model_data':723208},'model':'isekai:item/book_default'})
    data[key]=json.dumps(root,separators=(',',':')).encode()
