# One definition drives the client catalogue, mailbox and server recipes.
def catalog():
    rows=[]
    kinds=[
        ('Kiếm','sword','sharpness','Sắc bén','sweeping','Quét'),
        ('Rìu','axe','smite','Diệt thây ma','efficiency','Đào nhanh'),
        ('Cung','bow','power','Sức mạnh','punch','Đẩy'),
        ('Nỏ','crossbow','piercing','Xuyên','quick_charge','Nạp'),
        ('Đinh ba','trident','impaling','Xiên','loyalty','Trung thành'),
        ('Khiên','shield','unbreaking','Bền','mending','Tự sửa'),
        ('Mũ','helmet','protection','Bảo vệ','respiration','Thở'),
        ('Giáp','chestplate','protection','Bảo vệ','thorns','Gai'),
        ('Quần','leggings','protection','Bảo vệ','swift_sneak','Đi rón rén'),
        ('Ủng','boots','feather_falling','Rơi nhẹ','depth_strider','Bơi'),
        ('Cuốc','pickaxe','efficiency','Đào nhanh','fortune','Gia tài'),
        ('Cần câu','fishing_rod','luck_of_the_sea','May mắn','lure','Mồi')]
    for tier,(name,base,gate,price,color) in enumerate([
        ('Ban Mai','iron',0,14,'aqua'),('Lam Triều','diamond',4,36,'blue'),
        ('Nhật Thực','diamond',8,68,'light_purple'),('Thiên Đỉnh','netherite',16,120,'gold')]):
        for j,(title,kind,primary,a,secondary,b) in enumerate(kinds):
            i=tier*12+j
            key='forge'+str(i)
            cost=price+(j%3)*3
            label=title+' '+name
            material=kind if j in (2,3,4,5,11) else base+'_'+kind
            level=min(3 if j in (5,11) else 4 if j in (3,6,7,8,9) else 5,tier+1+(j in (0,1,2,4,10)))
            second=min([3,3,2,3,3,1,3,3,3,3,3,3][j],tier)
            ench=[(primary,level)]
            desc=a+' '+str(level)
            if second:
                ench.append((secondary,second))
                desc+=' • '+b+' '+str(second)
            if tier==3:
                ench.append(('unbreaking',3) if j!=5 else ('thorns',3))
                desc+=' • '+('Bền 3' if j!=5 else 'Gai 3')
            unlock='Đỉnh Vân Mây ≥ '+str(gate) if gate else 'Mở sẵn'
            display=js(dict(text=label,color=color,italic=False))
            lore=js(dict(text='Xưởng sao • Bậc '+('I','II','III','IV')[tier],color='yellow',italic=False))
            tags=','.join('{id:"minecraft:'+k+'",lvl:'+str(v)+'s}' for k,v in ench)
            item=f"""minecraft:{material}{{ik300:{i+1},display:{{Name:'{display}',Lore:['{lore}']}},Enchantments:[{tags}]}}"""
            conditions=check('coin',str(cost)+'..')
            if gate:
                conditions+=' '+check('best',str(gate)+'..')
            action(201+i,label+' • '+str(cost),conditions,mail(key,item),
                   when(check('ok',1),add('coin',-cost)),tab=25+tier)
            rows.append(f'  forge("{label}","{desc}","{unlock} • {cost} Tinh sa","{material}");')
    return '\n'.join(rows)
forge_rows=catalog()
