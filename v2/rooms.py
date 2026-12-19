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
action(63,'Rời Hầm Sao',den,run('leave'))
action(60,'Hầm Sao','',msg('Tập hợp ở Overworld trong 8 khối. Mỗi người bấm Sẵn sàng. Trưởng nhóm mở hầm. Dọn sạch 3 phòng, mỗi phòng 180 giây.'),buttons([61,62,63,64]),stats({'shard':'Mảnh giáp','clears':'Phòng đã qua'}))
fn('leave','tag @s remove i2den',run('do/21'))
fn('enter','tag @a remove i2den','tag '+party+' add i2den','tag @a[tag=i2den] remove i2queue',
   setv('room',1,'#den'),setv('prior',-1,'#den'),setv('remain',181,'#den'),
   'execute in i2:maze run forceload add -16 -16 63 15',setv('remain',200,'#den'),
   'execute in i2:maze run tp @a[tag=i2den] 0 5 0',msg('Đang tạo phòng…','@a[tag=i2den]'))
fn('build',*roll('three'),op('layout','seed',t='#den',u='#die'),
   'execute if score #den i2layout = #den i2prior run scoreboard players add #den i2layout 1',
   'scoreboard players operation #den i2layout %= #three i2seed',op('prior','layout',t='#den',u='#den'),
   'execute store result score #den i2team if entity '+players,
   *[when(room(i)+f' positioned {(i-1)*24} 5 0',run('make')) for i in [1,2,3]])
fn('make','kill @e[tag=i2foe,distance=..16]',
   'tp '+players+' ~ ~ ~-6 0 0',setv('remain',181,'#den'),
   *[when(layout(i),run('theme/'+str(i))) for i in range(3)],
   'execute if score #den i2team matches 2.. run summon husk ~4 ~ ~4 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 3.. run summon spider ~-4 ~ ~4 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 4.. run summon vindicator ~2 ~ ~6 {Tags:["i2foe"],PersistenceRequired:1b}',
   'execute if score #den i2team matches 5 run summon husk ~-2 ~ ~6 {Tags:["i2foe"],PersistenceRequired:1b}',
   when(room(3),'summon ravager ~ ~ ~6 {Tags:["i2foe"],PersistenceRequired:1b}'),
   'execute unless entity @e[tag=i2foe,distance=..15] run function i2:abort')
for i,(title,wall,pillar,mob,coords) in enumerate([
    ('Điện tro','polished_blackstone_bricks','magma_block','husk',[(-4,0),(4,0),(0,2)]),
    ('Hồ băng','packed_ice','blue_ice','stray',[(-3,-2),(3,2),(-5,4),(5,-3)]),
    ('Vườn rêu','mossy_stone_bricks','oak_log','spider',[(-5,1),(5,1),(-2,3),(2,3)])]):
    fn('theme/'+str(i),f'fill ~-9 ~-1 ~-9 ~9 ~7 ~9 {wall} hollow',
       'fill ~-7 ~6 ~-1 ~7 ~6 ~1 sea_lantern','fill ~-1 ~6 ~-7 ~1 ~6 ~7 sea_lantern',
       *[f'fill ~{x} ~ ~{z} ~{x} ~4 ~{z} {pillar}' for x,z in coords],
       f'summon {mob} ~ ~ ~4 {{Tags:["i2foe"],PersistenceRequired:1b}}',
       msg(title+' • Hạ hết quái trong 180 giây. Không để đồ ở đây.',players))
fn('check_party',when('unless entity '+players,run('abort')),
   when(room('1..')+' if entity '+players,run('clock')))
fn('clock',add('remain',-1,'#den'),
   'execute if score #den i2remain matches 183..198 if loaded -9 5 -9 if loaded 57 5 9 if loaded 24 5 0 run function i2:build',
   'execute if score #den i2remain matches 182 run function i2:abort',
   'execute if score #den i2remain matches ..0 run function i2:abort',
   'execute if score #den i2remain matches 1..180 if score #den i2room matches 1.. unless entity @e[tag=i2foe,distance=..90] run function i2:clear')
fn('clear','execute as '+players+' run function i2:prize',add('room',1,'#den'),
   when(room(4),run('finish')),when(room('2..3'),run('build')))
fn('prize',add('clears',1),add('coin',3),when(room(3),add('shard',1)),stats({'clears':'Phòng','shard':'Mảnh bộ','coin':'Tinh sa'}))
fn('finish',msg('Đã vượt Hầm Sao! Mở Giáp bộ để đổi mảnh.',players),setv('room',0,'#den'),'execute as '+players+' at @s run function i2:leave')
fn('abort',setv('room',0,'#den'),'kill @e[tag=i2foe,distance=..90]',msg('Hầm đã đóng.',players),'execute as '+players+' at @s run function i2:leave')
extend('player','execute at @s unless dimension i2:maze if entity @s[tag=i2den] run tag @s remove i2den',
       'execute at @s if dimension i2:maze unless entity @s[tag=i2den] run function i2:leave',
       'execute at @s if dimension i2:maze if entity @s[tag=i2den] if score #den i2room matches 0 run function i2:leave')
for end in ['finish','abort']:
    extend(end,setv('remain',0,'#den'),setv('team',0,'#den'),'forceload remove -16 -16 63 15')
