# Dedicated, disposable dimension. The current room is built after teleport.
resource('i2/dimension/maze',json.loads(files['data/i2/dimension/van_may.json']))
den='if dimension i2:maze'
players='@a[tag=i2den,distance=..90,gamemode=!spectator]'
def room(n):
    return 'if score #den i2room matches '+str(n)
def layout(n):
    return 'if score #den i2layout matches '+str(n)
action(61,'Sẵn sàng','if dimension minecraft:overworld','tag @s add i2queue',msg('Đã sẵn sàng. Đứng gần người mở hầm.'))
action(64,'Hủy sẵn sàng','','tag @s remove i2queue')
party='@a[tag=i2queue,distance=..8,gamemode=!spectator,sort=nearest,limit=5]'
action(62,'Mở hầm',room(0)+' if dimension minecraft:overworld if entity @s[tag=i2queue]',run('enter'))
action(63,'Rời Hầm Sao',den,
       when('if entity @s[tag=i2den] if score @s i2run = #den i2run',add('members',-1,'#den')),
       setv('hit',0),setv('run',-1),run('leave'),
       when(room('1..')+' if score #den i2members matches ..0 in i2:maze positioned 0 5 0',run('abort')))
action(60,'Hầm Sao','',msg('Tập hợp ở Overworld trong 8 khối. Mỗi người bấm Sẵn sàng. Trưởng nhóm mở hầm. Dọn sạch 3 phòng, mỗi phòng 180 giây. Đánh trúng quái trong từng phòng để nhận thưởng phòng đó.'),buttons([61,62,63,64]),stats({'shard':'Mảnh giáp','clears':'Phòng đã qua'}))
fn('leave','tag @s remove i2den',run('do/21'))
fn('enter',add('run',1,'#den'),setv('first',-1,'#den'),'tag @a remove i2den','tag '+party+' add i2den','tag @a[tag=i2den] remove i2queue',
   op('run','run',t='@a[tag=i2den]',u='#den'),setv('hit',0,'@a[tag=i2den]'),setv('step',0,'@a[tag=i2den]'),
   'execute store result score #den i2members if entity @a[tag=i2den]',
   setv('grace',60,'#den'),setv('room',1,'#den'),
   'execute in i2:maze run forceload add -16 -16 63 15',setv('remain',200,'#den'),
   'execute in i2:maze run tp @a[tag=i2den] 0 5 0',msg('Đang tạo phòng…','@a[tag=i2den]'))
themes=[
    ('Điện tro','polished_blackstone_bricks','magma_block','husk',[(-4,0),(4,0),(0,2)],'magma_block'),
    ('Hồ băng','packed_ice','blue_ice','stray',[(-3,-2),(3,2),(-5,4),(5,-3)],'snow_block'),
    ('Vườn rêu','mossy_stone_bricks','oak_log','spider',[(-5,1),(5,1),(-2,3),(2,3)],'moss_block'),
    ('Mỏ thạch anh','deepslate_tiles','amethyst_block','skeleton',[(-5,-3),(-2,0),(2,0),(5,3)],'calcite'),
    ('Đầm lầy • Cát níu chân','mud_bricks','mangrove_roots','husk',[(-6,2),(6,-2),(-3,1),(3,1)],'soul_sand'),
    ('Tháp canh • Tìm chỗ nấp','stone_bricks','polished_andesite','pillager',[(-4,-3),(4,-3),(-1,1),(1,1)],'gravel'),
    ('Tổ ong • Sàn dính','cut_sandstone','honeycomb_block','zombie',[(-4,-1),(4,-1),(-4,3),(4,3)],'honey_block'),
    ('Phế tích biển','prismarine','dark_prismarine','drowned',[(-5,-4),(5,-4),(-3,2),(3,2)],'packed_ice'),
    ('Rừng đỏ','crimson_planks','crimson_stem','wither_skeleton',[(-4,-4),(4,0),(-4,4),(0,0)],'warped_nylium'),
    ('Thư viện cổ','polished_diorite','bookshelf','vindicator',[(-3,z) for z in range(-3,3)]+[(3,z) for z in range(-1,5)],'red_nether_bricks'),
    ('Hẻm bazan','basalt','polished_blackstone','cave_spider',[(x,0) for x in (-6,-5,-4,-3,3,4,5,6)],'magma_block'),
    ('Đền hoàng hôn','purpur_block','obsidian','witch',[(-6,0),(6,0),(-2,-2),(2,-2),(0,2)],'end_stone')]
extend('load',setv('seed',len(themes),'#themes'),add('run',0,'#den'))
# Skip both previously selected layouts, even if consecutive modulo N.
skip=['execute if score #den i2layout = #den i2'+k+' run scoreboard players add #den i2layout 1' for k in ['prior','first']]
fn('build',*roll('themes'),op('layout','seed',t='#den',u='#die'),
   *([*skip,'scoreboard players operation #den i2layout %= #themes i2seed']*2),
   when(room(1),op('first','layout',t='#den',u='#den')),op('prior','layout',t='#den',u='#den'),
   'execute store result score #den i2team if entity '+players,
   *[when(room(i)+f' positioned {(i-1)*24} 5 0',run('make')) for i in [1,2,3]])
fn('make','kill @e[tag=i2foe,distance=..16]',
   op('step','room',t=players,u='#den'),'tp '+players+' ~ ~ ~-6 0 0',setv('remain',181,'#den'),
   *[when(layout(i),run('theme/'+str(i))) for i in range(len(themes))],
   'execute if score #den i2team matches 2.. run summon husk ~4 ~ ~4 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 3.. run summon spider ~-4 ~ ~4 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 4.. run summon vindicator ~2 ~ ~6 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 5 run summon husk ~-2 ~ ~6 {Tags:["i2foe"],PersistenceRequired:1b}',
   *[when(room(3)+' '+layout(i),f'summon {boss} ~ ~ ~6 {{Tags:["i2foe"],PersistenceRequired:1b,CustomName:\'{js({"text":"Vệ thần"})}\',Health:80f,Attributes:[{{Name:"minecraft:generic.max_health",Base:80d}}]}}') for i,boss in enumerate(['ravager','vindicator','wither_skeleton']*4)],
   'execute unless entity @e[tag=i2foe,distance=..15] run function i2:abort')
for i,(title,wall,pillar,mob,coords,floor) in enumerate(themes):
    fn('theme/'+str(i),f'fill ~-9 ~-1 ~-9 ~9 ~7 ~9 {wall} hollow',
       'fill ~-7 ~6 ~-1 ~7 ~6 ~1 sea_lantern','fill ~-1 ~6 ~-7 ~1 ~6 ~7 sea_lantern',
       *[f'fill ~{x} ~-1 ~-3 ~{x+1} ~-1 ~3 {floor}' for x in (-6,-1,4)],
       *[f'fill ~{x} ~ ~{z} ~{x} ~4 ~{z} {pillar}' for x,z in coords],
       f'summon {mob} ~ ~ ~4 {{Tags:["i2foe"],PersistenceRequired:1b}}',
       msg(title+' • Hạ hết quái trong 180 giây. Không để đồ ở đây.',players))
fn('empty',add('grace',-1,'#den'),when('if score #den i2grace matches ..0',run('abort')))
fn('check_party',when('unless entity '+players,run('empty')),
   when('if entity '+players,setv('grace',60,'#den')),
   when(room('1..')+' if entity '+players,run('clock')))
def progress(text,color):
    return 'title @s actionbar '+js([{'text':'Phòng ','color':'gold'},{'score':{'name':'#den','objective':'i2room'}},'/3 • ',{'score':{'name':'#den','objective':'i2remain'}},'s • ',{'text':text,'color':color}])
fn('progress',when('if score @s i2hit = #den i2room',progress('Đã góp sức','green')),
   when('unless score @s i2hit = #den i2room',progress('Đánh trúng quái để nhận thưởng','yellow')))
fn('clock',add('remain',-1,'#den'),
   'execute if score #den i2remain matches 1..180 as '+players+' run function i2:progress',
   'execute if score #den i2remain matches 183..198 if loaded -9 5 -9 if loaded 57 5 9 if loaded 24 5 0 run function i2:build',
   'execute if score #den i2remain matches 182 run function i2:abort',
   'execute if score #den i2remain matches ..0 run function i2:abort',
   'execute if score #den i2remain matches 1..180 if score #den i2room matches 1.. if loaded -9 5 -9 if loaded 57 5 9 if loaded 24 5 0 unless entity @e[tag=i2foe,distance=..90] run function i2:clear')
fn('clear',op('pay','room',t='#den',u='#den'),
   'execute as '+players+' unless score @s i2hit = #den i2room run '+msg('Không có thưởng phòng này vì bạn chưa đánh trúng quái.'),
   'execute as '+players+' if score @s i2hit = #den i2room run '+msg('Đã góp sức! +3 tinh sa. Phòng cuối thêm 1 mảnh giáp.'),
   add('room',1,'#den'),
   when(room(4),run('finish')),when(room('2..3'),run('build')))
fn('finish',msg('Đã vượt Hầm Sao! Mở Giáp bộ để đổi mảnh.',players),setv('room',0,'#den'),'execute as '+players+' at @s run function i2:leave')
fn('abort',setv('room',0,'#den'),'kill @e[tag=i2foe,distance=..90]',msg('Hầm đã đóng.',players),'execute as '+players+' at @s run function i2:leave')
fn('rejoin',when('unless entity @s[tag=i2den]',run('leave')),
   when('if entity @s[tag=i2den] unless score @s i2run = #den i2run',run('leave')),
   when('if entity @s[tag=i2den] '+room(0),run('leave')),
   *[when('if entity @s[tag=i2den] '+room(i)+f' if score #den i2remain matches 1..181 positioned {(i-1)*24} 5 0 unless entity @s[distance=..15]',setv('step',-1)) for i in (1,2,3)],
   *[when('if entity @s[tag=i2den] '+room(i)+' if score #den i2remain matches 1..181 unless score @s i2step = #den i2room',f'tp @s {(i-1)*24} 5 -6 0 0') for i in (1,2,3)],
   when('if entity @s[tag=i2den] if score #den i2remain matches 1..181',op('step','room',u='#den')))
# Validate before dispatch and before counting the party.
key='data/i2/functions/online.mcfunction'
fn('online','execute as @a[tag=i2den] at @s unless dimension i2:maze run tag @s remove i2den',
   'execute as @a at @s if dimension i2:maze run function i2:rejoin',*files[key].decode().splitlines())
for end in ['finish','abort']:
    extend(end,setv('grace',0,'#den'),setv('members',0,'#den'),setv('remain',0,'#den'),setv('team',0,'#den'),'forceload remove -16 -16 63 15')
