"""Voxel masks for the 100 tower casters. No equipment slots or loot changes."""
import json

def install(data):
    key='assets/minecraft/models/item/knowledge_book.json'
    book=json.loads(data[key])
    assert max(o['predicate']['custom_model_data'] for o in book['overrides'])<731000
    metals='iron_block gold_block copper_block dark_prismarine purpur_block blackstone quartz_block oxidized_copper nether_bricks polished_basalt'.split()
    gems='diamond_block emerald_block redstone_block amethyst_block lapis_block glowstone sea_lantern gold_block crying_obsidian shroomlight'.split()
    silhouettes=set()
    for i in range(100):
        kind,rank=divmod(i,10)
        parts=[]
        def box(x,y,z,w,h,d,material='shell'):
            assert min(x,y,z)>=0 and max(x+w,y+h,z+d)<=16
            faces={side:{'texture':'#'+material,'uv':[0,0,16,16]} for side in ('up','down','north','east','south','west')}
            parts.append({'from':[x,y,z],'to':[x+w,y+h,z+d],'faces':faces})
        # Colored brow, black eye recesses and a raised central nose.
        box(3,4,5,10,7,6)
        box(3,6,4,10,3,1,'shadow')
        box(7,4,3,2,6,2,'shell')
        box(7,9,2,2,2,1,'gem')
        for side in (0,1):
            def pair(x,y,w,h,z=5,m='shell'):
                box(16-x-w if side else x,y,z,w,h,2,m)
            pair(4,7,2+rank%2,1,3,'gem')
            pair(4,3-rank%3,2,2+rank%3,5)
            # Antlers, fins, tusks, fan, ears, wings, crown, mandibles, halo, spires.
            if kind==0:
                pair(3,10,2,4);pair(1,13,3,2);pair(5,12,1,3)
            elif kind==1:
                for j in range(3):pair(j,5+2*j,4-j,1,6,'gem')
            elif kind==2:
                pair(2,2,2,6);pair(1,7,2,3,4,'gem')
            elif kind==3:
                for j in range(4):pair(2+j,10,1,j+2,7)
            elif kind==4:
                pair(1,10,4,2);pair(1,12,2,3,5,'gem')
            elif kind==5:
                for j in range(3):pair(j,10-2*j,4-j,2,7+j)
            elif kind==6:
                pair(2,10,6,2);pair(3,12,2,3);pair(6,12,1,2,4,'gem')
            elif kind==7:
                pair(1,4,2,6);pair(2,2,3,2);pair(4,1,2,2,4,'gem')
            elif kind==8:
                pair(0,6,1,7,8,'gem');pair(1,13,7,1,8,'gem')
            else:
                pair(2,7,1,9);pair(4,11,1,3,4,'gem');pair(6,10,1,5)
        box(6,10,6,4,1+rank//3,3,'gem')
        silhouettes.add(str([(v['from'],v['to']) for v in parts]))
        name=f'isekai:item/star_mask_{i:02}'
        book['overrides'].append({'predicate':{'custom_model_data':731000+i},'model':name})
        textures={'shell':'minecraft:block/'+metals[kind],'gem':'minecraft:block/'+gems[rank],'shadow':'minecraft:block/black_concrete'}
        data[f'assets/isekai/models/item/star_mask_{i:02}.json']=json.dumps({'textures':textures,'elements':parts},separators=(',',':')).encode()
    assert len(silhouettes)==100
    data[key]=json.dumps(book,separators=(',',':')).encode()
