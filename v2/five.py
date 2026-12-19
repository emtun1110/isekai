# Included by build.py before the menu and dispatch table are generated.
def extend(name,*commands):
    key='data/i2/functions/'+name+'.mcfunction'
    fn(name,*files[key].decode().splitlines(),*commands)
def op(a,b,t='@s',u='@s'):
    return f'scoreboard players operation {t} i2{a} = {u} i2{b}'
extra='class path rank ash dew ga gb gc gd child1 child2 gen shard clears room remain layout team prior seed held close mail run step hit pay first grace members fight strike space pending dirty level wave seen2 seen3 seen4 pause used riddle'.split()
extend('load',*['scoreboard objectives add i2'+x+' dummy' for x in extra],
       *[add(x,0,'#den') for x in ['room','remain','prior']],setv('seed',3,'#three'),setv('seed',2,'#two'))
extend('online','execute as @a[tag=!i21] run function i2:setup')
# Room cleanup must keep running even when all players disconnect.
extend('pulse','execute if score #den i2room matches 1.. in i2:maze positioned 0 5 0 run function i2:check_party')
fn('setup',*[add(x,0) for x in extra if x!='class'],'tag @s add i21')
fn('dice','execute summon minecraft:marker run function i2:seed')
fn('seed','execute store result score #die i2seed run data get entity @s UUID[1]','kill @s')
def roll(n):
    return [run('dice'),f'scoreboard players operation #die i2seed %= #{n} i2seed']
# Equipment slots are evaluated from worn items only.
wear=[]
for idx,(name,key,mat,e1,e2) in enumerate([('Hỏa Vũ','ash','netherite','fire_resistance','strength'),('Sương Lam','dew','diamond','water_breathing','regeneration')]):
    wear.append(setv(key,0))
    for j,(slot,item,label) in enumerate([(103,'helmet','Mũ'),(102,'chestplate','Áo'),(101,'leggings','Quần'),(100,'boots','Giày')]):
        title=js({'text':label+' '+name,'color':['gold','aqua'][idx],'italic':False})
        ident=mat+'_'+item
        wear.append(when(f'if entity @s[nbt={{Inventory:[{{Slot:{slot}b,id:"minecraft:{ident}",tag:{{i2set:{idx+1}b}}}}]}}]',add(key,1)))
        action(71+4*idx+j,label+' '+name,check('shard','1..'),add('shard',-1),
               mail(f'armor{idx}{j}',f"""minecraft:{ident}{{i2set:{idx+1}b,display:{{Name:'{title}'}}}}"""),tab=16)
    wear.extend([when(check(key,'2..'),fx(e1)),when(check(key,4),fx(e2,1))])
fn('wear',*wear)
action(70,'Giáp bộ','',run('wear'),stats({'shard':'Mảnh','ash':'Hỏa Vũ','dew':'Sương Lam'}),
       msg('1 mảnh mỗi món. Hỏa Vũ 2/4 • Kháng lửa / Sức mạnh II. Sương Lam 2/4 • Thở nước / Hồi phục II.'),
       buttons(range(71,75)),buttons(range(75,79)),tab=16)
# Two branches with a second tier per base profession.
classes=[
 ('Chiến binh','Phá trận','strength','Thành đồng','resistance'),
 ('Pháp sư','Hỏa tâm','fire_resistance','Dòng phép','haste'),
 ('Sát thủ','Ẩn thân','invisibility','Ảnh bộ','speed'),
 ('Cung thủ','Ưng nhãn','night_vision','Phong tiễn','jump_boost'),
 ('Hỗ trợ','Suối nguồn','regeneration','Hộ mệnh','resistance'),
 ('Triệu hồi sư','Gọi sói','strength','Dưỡng thú','regeneration')]
tree=[]
info=[msg('Chọn nghề qua M. Nhánh đầu cần 1 phòng thắng và 8 tinh sa. Bậc II cần 3 phòng và 18 tinh sa.')]
for i,(name,left,a,right,b) in enumerate(classes,1):
    info.append(when(check('class',i),msg(f'{name} • A {left} / B {right}')))
    for j,e in enumerate([a,b],1):
        for r in [1,2]:
            cond=' '.join([check('class',i),check('path',j),check('rank',r)])
            target='@s'
            if i==5 and r==2:target='@a[distance=..10,gamemode=!spectator]'
            effect=fx(e,r-1,14 if e=='night_vision' else 4).replace('@s',target)
            if i==6:effect='execute as @e[type=minecraft:wolf,distance=..12] if data entity @s Owner run '+effect
            tree.append(when(cond,effect))
            if r==2 and i in [2,3,4,6]:
                tree.append(when(cond,fx({2:'resistance',3:'jump_boost',4:'speed',6:'regeneration'}[i])))
fn('talent',*tree)
for j in (1,2):
    action(80+j,'Chọn '+('A' if j==1 else 'B'),check('class','1..6')+' '+check('clears','1..')+' '+check('rank',0),setv('path',j),setv('rank',1),msg('Đã mở nhánh nghề.'),cost=8,tab=1)
action(83,'Tiến hóa II',check('rank',1)+' '+check('clears','3..'),setv('rank',2),msg('Đạt bậc II.'),cost=18,tab=1)
action(84,'Đặt lại nhánh • không hoàn phí',check('rank','1..'),setv('rank',0),setv('path',0),tab=1)
action(80,'Cây tiến hóa','',*info,stats({'path':'Nhánh 1=A 2=B','rank':'Bậc','clears':'Phòng'}),buttons([81,82,83,84]),tab=1)
# Independent traits, two tame spirit lineages and one offspring slot.
traits=['Tốc hành','Đào nhanh','Nhảy cao','Kháng lửa','Thở nước','Hồi phục']
def newgene(key,offset):
    return [*roll('three'),op(key,'seed',u='#die'),add(key,offset)]
action(91,'Lập phả • 6',check('pet','1..')+' '+check('ga',0),
       *newgene('ga',1),*newgene('gb',4),*newgene('gc',1),*newgene('gd',4),run('family'),cost=6,tab=11)
mix=[]
for child,f,m in [('child1','ga','gc'),('child2','gb','gd')]:
    mix.extend([*roll('two'),op(child,f),when('if score #die i2seed matches 1',op(child,m))])
action(92,'Lai đời mới • 5',check('ga','1..'),*mix,add('gen',1),run('family'),cost=5,tab=11)
action(93,'Con thay dòng A',check('child1','1..'),op('ga','child1'),op('gb','child2'),run('family'),tab=11)
action(94,'Đổi dòng B • 4',check('ga','1..'),*newgene('gc',1),*newgene('gd',4),run('family'),cost=4,tab=11)
fn('family',msg('1 Tốc hành • 2 Đào nhanh • 3 Nhảy cao • 4 Kháng lửa • 5 Thở nước • 6 Hồi phục'),
   stats({'ga':'A','gb':'+','gc':'B','gd':'+','gen':'Lượt lai','child1':'Con','child2':'+'}))
action(90,'Phả hệ linh thú','',msg('Ấp linh thú trước. Con thừa hưởng một gen mỗi nhóm, tự kích hoạt cả hai. Lai lại thay con hiện tại.'),run('family'),buttons([91,92,93,94]),tab=11)
fn('genes',*[when(check('child1' if i<=3 else 'child2',i),fx(e)) for i,e in enumerate(['speed','haste','jump_boost','fire_resistance','water_breathing','regeneration'],1)])
extend('passive',run('wear'),when(check('rank','1..'),run('talent')),when(check('child1','1..'),run('genes')))
