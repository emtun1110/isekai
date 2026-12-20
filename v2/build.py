"""Build Isekai 2.0 on the signed-off 6.5 release inputs. Python 3.10+, Java 17+."""
from pathlib import Path
import hashlib, json, subprocess, sys, urllib.request, zipfile, re, os
os.chdir(Path(__file__).resolve().parent)
cache=Path('../work')
out=Path('../output/V2')
out.mkdir(exist_ok=True,parents=True)
old='1.1.2-beta.6.5'
ver='0.0.5'
base='https://github.com/emtun1110/isekai/releases/download/v'+old+'/'
def fetch(name,digest,url=None):
    path=cache/name
    if not path.exists():
        urllib.request.urlretrieve(url or base+name,path)
    if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:
        raise ValueError(name)
    return path
jar=fetch(f'Isekai-{old}.jar','d504330f3c5bba47e0e8b1b0438d3dd6e5127b2d0644dd2bb0986c85db95bbfe')
ecj=fetch('ecj.jar','97c566b120009c203a2fc8b291f4a9adbc171cf1ccb70f06f6b4e1828c00ce8e','https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar')
with zipfile.ZipFile(jar) as z:
    files={p:z.read(p) for p in z.namelist()}
def js(data):
    return json.dumps(data,ensure_ascii=False,separators=(',',':'))
def resource(path,data):
    files['data/'+path+'.json']=js(data).encode()
def fn(name,*lines):
    files['data/i2/functions/'+name+'.mcfunction']=('\n'.join(lines)+'\n').encode()
def run(name):
    return 'function i2:'+name
def msg(s,target='@s'):
    return 'tellraw '+target+' '+js([{'text':'✦ ','color':'gold'},{'text':s,'color':'aqua'}])
def setv(key,n,target='@s'):
    return f'scoreboard players set {target} i2{key} {n}'
def add(key,n,target='@s'):
    if n<0:
        return f'scoreboard players remove {target} i2{key} {-n}'
    return f'scoreboard players add {target} i2{key} {n}'
def check(key,val):
    return f'if score @s i2{key} matches {val}'
def when(cond,cmd):
    return 'execute '+cond+' run '+cmd
def fx(kind,level=0,time=4):
    return f'effect give @s minecraft:{kind} {time} {level} true'
def stats(keys):
    arr=[]
    for key,label in keys.items():
        arr.extend([{'text':'  '+label+' ','color':'gray'},{'score':{'name':'@s','objective':'i2'+key},'color':'yellow'}])
    return 'tellraw @s '+js(arr)
# Persistent counters keyed by reward type. At most one stack per free-slot check.
parcels={}
def mail(key,item):
    assert parcels.get(key,item)==item and len(key)<=12
    parcels[key]=item
    return run('post/'+key)
actions={}
def action(n,label,conditions,*cmds,cost=0,tab=17):
    assert n not in actions
    actions[n]=(label,tab)
    if cost:
        conditions+=' '+check('coin',f'{cost}..')
        cmds=(add('coin',-cost),*cmds)
    fn('do/'+str(n),setv('ok',1),*cmds)
    fn('try/'+str(n),setv('ok',0),when(conditions.strip() or 'if entity @s',run('do/'+str(n))),
       when(check('ok',0),msg('Chưa đủ điều kiện hoặc đang hồi. Xem hướng dẫn bằng /trigger i2.')))
def buttons(ids):
    return 'tellraw @s '+js([{'text':' ['+actions[i][0]+']','color':'aqua' if j%2 else 'gold','clickEvent':{'action':'run_command','value':'/trigger i2 set '+str(i)}} for j,i in enumerate(ids)])
keys='coin tier plus rune roll floor reb spec pet land jobs side castle glory best season story cd ok rng temp power turn stage limit bid auction lot'.split()
global_keys='season turn stage limit bid auction lot'
load=['scoreboard objectives add i2 trigger']+['scoreboard objectives add i2'+k+' dummy' for k in keys]
load += ['scoreboard objectives add i2kills minecraft.custom:minecraft.mob_kills',
         'scoreboard objectives add i2fish minecraft.custom:minecraft.fish_caught',
         'scoreboard objectives add i2mine minecraft.mined:minecraft.iron_ore',
         'scoreboard objectives add i2crop minecraft.crafted:minecraft.bread',
         'scoreboard objectives add i2tower dummy '+js({'text':'Tháp • Mùa','color':'gold'}),
         setv('rng',100,'#100'),setv('rng',4,'#4'),setv('rng',8,'#8'),
         'schedule function i2:input 2t replace','schedule function i2:pulse 1s replace']
fn('load',*load,*[add(k,0,'#world') for k in global_keys.split()],add('glory',0,'#1'),add('glory',0,'#2'))
tag='minecraft/tags/functions/load'
resource(tag,{'values':json.loads(files['data/'+tag+'.json'])['values']+['i2:load']})
fn('init',when('unless score @s i2coin matches -2147483648..2147483647',add('coin',12)),*[add(k,0) for k in keys+['kills','fish','mine','crop','tower']],'tag @s add i2ready',msg('M → Thế giới → Kỷ nguyên 2.0 hoặc /trigger i2.'))
fn('random','execute summon minecraft:marker run function i2:seed',
   'scoreboard players operation @s i2rng = #die i2seed','scoreboard players operation @s i2rng %= #100 i2rng')
# A bound relic occupies a separate slot. Only one tier and rune can be active.
tiers=['Thường','Tốt','Hiếm','Sử thi','Huyền thoại','Thần thoại','Cổ đại','Khởi nguyên']
action(2,'Rèn +1 • 6',check('plus','..19'),add('plus',1),stats({'plus':'Cường hóa'}),cost=6,tab=16)
action(3,'Tẩy luyện • 4','',run('random'),'scoreboard players operation @s i2rng %= #4 i2rng','scoreboard players operation @s i2roll = @s i2rng',msg('Nội tại mới'),run('traits'),cost=4,tab=16)
for i,t in enumerate(['Tốc hành','Hồi phục','Kháng lửa'],1):
    action(3+i,'Rune '+t+' • 8','',setv('rune',i),msg('Đã khảm '+t),cost=8,tab=16)
action(7,'Nâng phẩm • 30',check('tier','..6'),add('tier',1),run('traits'),cost=30,tab=16)
fn('traits',*[when(check('tier',i),msg('Di vật • '+t)) for i,t in enumerate(tiers)],
   *[when(check('roll',i),msg('Nội tại • '+t)) for i,t in enumerate(['Nhảy cao','Thở nước','Nhìn đêm','Đào nhanh'])])
fn('passive','scoreboard players operation @s i2power = @s i2plus','scoreboard players operation @s i2power += @s i2tier','scoreboard players operation @s i2power += @s i2reb',
   *[when(check('power',f'{n}..'),fx(effect,l)) for n,effect,l in [(4,'strength',0),(10,'resistance',0),(18,'strength',1),(25,'haste',1),(32,'strength',2)]],
   *[when(check('rune',i),fx(e)) for i,e in enumerate(['speed','regeneration','fire_resistance'],1)],
   *[when(check('plus','1..')+' '+check('roll',i),fx(e,0,14 if i==2 else 4)) for i,e in enumerate(['jump_boost','water_breathing','night_vision','haste'])],
   when(check('pet','1..'),fx('luck')),when(check('pet','2..'),fx('speed',1)),when(check('pet','3..'),fx('regeneration')),
   when(check('castle','3..'),fx('resistance',1)))
for i,t in enumerate(['Kiếm Thánh','Hộ Vệ','Du Hiệp'],1):
    action(10+i,'Thức tỉnh '+t+' • 15',check('floor','3..'),setv('spec',i),msg('Đã chọn '+t+'. Dùng Tuyệt kỹ khi giao chiến.'),cost=15,tab=1)
action(14,'Tuyệt kỹ',check('spec','1..')+' '+check('cd',0),setv('cd',45),
       *[when(check('spec',i),fx(e,3,10)) for i,e in enumerate(['strength','resistance','speed'],1)],msg('Thức tỉnh • 10 giây'),tab=1)
action(15,'Chuyển sinh • về tầng 0',check('floor','20..')+' '+check('reb','..9'),setv('floor',0),add('reb',1),add('coin',25),msg('Kế thừa di vật và nghề. +1 sức mạnh, +25 tinh sa.'),tab=8)
# One cooperative encounter at a time. The final blow rewards nearby participants.
dim='i2:van_may'
resource('i2/dimension/van_may',{'type':'minecraft:overworld','generator':{'type':'minecraft:flat','settings':{'biome':'minecraft:plains','features':False,'lakes':False,'structure_overrides':[],'layers':[{'block':'minecraft:bedrock','height':1},{'block':'minecraft:quartz_block','height':63}]}}})
here='if dimension '+dim
arena='@a[tag=i2party,distance=..48,gamemode=!spectator]'
action(20,'Đến Vân Mây','if dimension minecraft:overworld','execute in '+dim+' run tp @s 0 2 0',msg('Hãy ở trong bán kính 40 khối. Rời đảo sẽ về gần 0,0 Overworld.'))
action(21,'Về gần 0,0',here,'tag @s remove i2party',fx('slow_falling',0,45),
       'execute in minecraft:overworld positioned 0 0 0 positioned over motion_blocking run tp @s ~ ~1 ~',
       'execute at @s if dimension i2:van_may in minecraft:overworld run tp @s 0 318 0',
       'execute at @s if dimension minecraft:overworld run spreadplayers 0 0 1 48 false @s')
action(22,'Gia nhập tổ tháp',here+' positioned 0 1 0 if entity @s[distance=..40]','tag @s add i2party',msg('Đã vào đội tháp. Đánh trúng thủ vệ và ở gần tâm đảo để nhận thưởng.'))
idle='if score #world i2limit matches 0'
fn('start', 'tag @s add i2party',setv('limit',120,'#world'),run('random'),
   'scoreboard players operation @s i2rng %= #4 i2rng','scoreboard players operation #world i2stage = @s i2rng',
   'scoreboard players operation @s i2temp = @s i2floor',add('temp',1),
   'scoreboard players operation @s i2temp %= #8 i2rng',when(check('temp',0),setv('stage',4,'#world')),
   'execute positioned 0 1 0 run function i2:spawn')
action(23,'Mở tầng',here+' '+idle+' positioned 0 1 0 if entity @s[distance=..40]',run('start'))
def stage(i):
    return 'if score #world i2stage matches '+str(i)
def mob(kind,title,hp,speed):
    return f"""summon minecraft:{kind} 6 1 0 {{Tags:["i2boss"],CustomName:'{js({"text":title,"color":"gold"})}',CustomNameVisible:1b,PersistenceRequired:1b,Health:{hp}f,Attributes:[{{Name:"minecraft:generic.max_health",Base:{hp}d}},{{Name:"minecraft:generic.movement_speed",Base:{speed}d}}]}}"""
encounters=[('husk','Cát lún',60,.32),('stray','Mưa tên',50,.28),('vindicator','Đao phủ',70,.35),('spider','Tơ đêm',80,.43),('ravager','Thủ vệ tầng tám',150,.32),('ravager','Vua bão',240,.35)]
fn('retire','tag @s remove i2boss','kill @s')
fn('cleanup','execute as @e[tag=i2boss,distance=0..] run function i2:retire')
fn('spawn',run('cleanup'),add('fight',1,'#world'),*[when(stage(i),mob(*m)) for i,m in enumerate(encounters)],
   *[when(stage(i),msg(m[1]+' • 120 giây',arena)) for i,m in enumerate(encounters)],
   'execute as '+arena+' if score @s i2floor matches 10.. run effect give @e[tag=i2boss,distance=0..] minecraft:strength 120 0 true')
fn('storm',setv('stage',5,'#world'),setv('limit',120,'#world'),run('spawn'),msg('Vua bão đã tới Vân Mây. Gia nhập tổ tháp để cùng săn!', '@a'))
resource('i2/advancements/slay',{'criteria':{'boss':{'trigger':'minecraft:player_killed_entity','conditions':{'entity':{'nbt':'{Tags:["i2boss"]}'}}}},'rewards':{'function':'i2:slay'}})
fn('slay','advancement revoke @s only i2:slay',
   when(here+' if score #world i2limit matches 1.. positioned 0 1 0 if entity @s[tag=i2party,distance=..48,gamemode=!spectator]',run('win')))
fn('win',setv('limit',0,'#world'),
   'execute as '+arena+' unless score @s i2strike = #world i2fight run '+msg('Bạn chưa đánh trúng thủ vệ nên không nhận thưởng tầng này.'),
   'execute as '+arena+' if score @s i2strike = #world i2fight run function i2:reward')
fn('reward',add('floor',1),add('coin',5),add('glory',1),
   when('if score #world i2stage matches 4..',add('coin',15)),
   when('if score @s i2floor > @s i2tower','scoreboard players operation @s i2tower = @s i2floor'),
   when('if score @s i2tower > @s i2best','scoreboard players operation @s i2best = @s i2tower'),
   when('if score #world i2stage matches 4..',run('loot')),when(check('floor',5),mail('crystal','minecraft:amethyst_shard 4')),
   when(check('floor',10),mail('gem','minecraft:diamond 1')),
   stats({'floor':'Vượt tầng','coin':'Tinh sa','tower':'Kỷ lục mùa'}))
fn('battle',add('limit',-1,'#world'),
   when('unless entity @e[tag=i2boss,distance=0..]',setv('limit',0,'#world')),when(idle,run('cleanup')),
   'tp @e[tag=i2boss,distance=42..] 6 1 0',
   when(stage(0),'effect give '+arena+' minecraft:slowness 2 0 true'),
   when(stage(3),'effect give '+arena+' minecraft:darkness 2 0 true'),
   when('if score #world i2stage matches 4.. if score #world i2limit matches 60','effect give @e[tag=i2boss,distance=0..] minecraft:speed 60 1 true'),
   when('if score #world i2stage matches 5 if score #world i2limit matches 30','effect give @e[tag=i2boss,distance=0..] minecraft:regeneration 20 1 true'))
# Professions, spirit lineage, estate and faction competition.
for i,(k,n,t) in enumerate([('fish',3,'Câu 3 cá'),('mine',6,'Đào 6 quặng sắt'),('crop',8,'Làm 8 bánh')]):
    action(30+i,t,check(k,f'{n}..'),add(k,-n),add('jobs',1),add('coin',4),stats({'jobs':'Đơn nghề','coin':'Tinh sa'}),tab=3)
action(33,'Ấp linh thú • 10',check('pet',0),setv('pet',1),msg('Mầm sao • May mắn'),cost=10,tab=11)
action(34,'Lai hai sói • 20',check('pet',1)+' if entity @e[type=minecraft:wolf,distance=..6]',
       'execute store result score @s i2temp if entity @e[type=minecraft:wolf,distance=..6]',
       when(check('temp','2..'),run('breed')),when(check('temp',1),msg('Cần ít nhất hai sói trong 6 khối.')),tab=11)
fn('breed',when(check('coin','20..'),run('pup')),when(check('pet',1),msg('Thiếu 20 tinh sa.')))
fn('pup',add('coin',-20),setv('pet',2),'summon wolf ~ ~ ~ {Age:-24000,CustomName:\'{"text":"Sói Sao"}\'}',msg('Sói Sao • Tốc độ II'))
action(35,'Tiến hóa • 35',check('pet',2)+' '+check('floor','8..'),setv('pet',3),msg('Thiên Lang • Hồi phục'),cost=35,tab=11)
action(36,'Xây xưởng • 25',check('land','..2'),add('land',1),mail('brick','minecraft:bricks 32'),msg('Mỗi cấp xưởng tạo một tinh sa mỗi 5 phút online.'),cost=25,tab=12)
action(37,'Mời thợ • 20',check('land','1..')+' unless entity @s[tag=i2artisan]','tag @s add i2artisan','summon villager ~ ~ ~ {PersistenceRequired:1b,VillagerData:{profession:"minecraft:toolsmith",level:1,type:"minecraft:plains"},CustomName:\'{"text":"Thợ Vân Mây"}\'}',cost=20,tab=12)
for i,t in enumerate(['Nhật','Nguyệt'],1):
    action(40+i,'Gia nhập '+t,check('side',0),setv('side',i),msg('Hãy vượt tháp và hiến chiến công cho phe '+t),tab=4)
    fn('donate'+str(i),add('glory',-3),add('castle',1),add('glory',1,'#'+str(i)),msg(t+' nhận một điểm công thành.'),mail('stone','minecraft:stone_bricks 32'))
action(43,'Công thành • 3 chiến công',check('side','1..')+' '+check('glory','3..'),*[when(check('side',i),run('donate'+str(i))) for i in (1,2)],tab=4)
action(44,'Chiến báo','', 'tellraw @s '+js(['Nhật ',{'score':{'name':'#1','objective':'i2glory'}},' • Nguyệt ',{'score':{'name':'#2','objective':'i2glory'}}]),tab=4)
action(45,'Chương I • Bức thư',check('story',0),setv('story',1),msg('Ngọn đèn trên đảo tắt rồi. Hoàn thành hai đơn nghề để tiếp tế cho người giữ đèn.'),tab=3)
action(46,'Chương II • Thắp đèn',check('story',1)+' '+check('jobs','2..'),setv('story',2),add('coin',12),mail('light','lantern'),msg('Ánh đèn hé lộ lối lên Vân Mây. Vượt tầng 8 và chọn Nhật hoặc Nguyệt.'),tab=3)
action(47,'Kết • Lời thề',check('story',2)+' '+check('side','1..')+' '+check('best','8..'),setv('story',3),add('coin',25),
       when(check('side',1),mail('apple','golden_apple 3')),when(check('side',2),mail('pearl','ender_pearl 8')),msg('Đảo đã có người bảo hộ. +25 tinh sa.'),tab=3)
# Escrow is settled by TowerDeath at tick end, including offline accounts.
action(50,'Đấu giá • 1 ngọc lục bảo khối','if score #world i2auction matches 0 unless score #world i2close matches 1',setv('auction',60,'#world'),setv('bid',0,'#world'),add('lot',1,'#world'),msg('Đấu giá 1 khối ngọc lục bảo trong 60 giây. Tạm giữ giá đặt, hoàn khi bị vượt. M → Giao dịch.', '@a'),tab=13)
action(51,'Trả thêm 5','',msg('M → Đấu giá → Trả thêm 5 để xác nhận đúng phiên và giá.'))
fn('quoted_bid',when('if score #world i2auction matches 1..',run('submit_bid')))
fn('submit_bid','scoreboard players operation @s i2temp = #world i2bid',add('temp',5),
       'scoreboard players operation @s i2temp -= @s i2held',
       when('if score @s i2coin < @s i2temp',msg('Thiếu tinh sa.')),
       when('if score @s i2coin >= @s i2temp',run('bid')))
fn('bid','scoreboard players operation @s i2coin -= @s i2temp',add('bid',5,'#world'),
   'scoreboard players operation @s i2held = #world i2bid',setv('close',2,'#world'),
   'tellraw @a '+js([{'selector':'@s'},' trả ',{'score':{'name':'@s','objective':'i2held'}},' tinh sa.']))
fn('mailbox',setv('space',0),*[when(f'unless data entity @s Inventory[{{Slot:{i}b}}]',setv('space',1)) for i in range(36)],
   when(check('space',1)+' '+check('mail','1..'),run('deliver')),
   when(check('space',1)+' '+check('pending','1..'),run('unpack')))
fn('deliver',setv('space',0),'execute store success score @s i2temp run give @s emerald_block',
   when(check('temp',1),add('mail',-1)),when(check('temp',1),setv('dirty',1,'#world')),when(check('temp',1),msg('Bạn đã nhận khối ngọc lục bảo thắng đấu giá!')))
fn('auction',add('auction',-1,'#world'),when('if score #world i2auction matches 0',setv('close',1,'#world')))

action(52,'Đổi 1 kim cương • 15','',mail('trade','diamond'),cost=15,tab=13)
action(53,'Bán 1 kim cương cầm riêng','if entity @s[nbt={SelectedItem:{id:"minecraft:diamond",Count:1b}}] unless data entity @s SelectedItem.tag',
       'execute store success score @s i2temp run item replace entity @s weapon.mainhand with minecraft:air',
       when(check('temp',1),add('coin',5)),stats({'coin':'Tinh sa'}),tab=13)
# Bound relic determines the loot tier. Salvage only items minted by this pack.
for i,t in enumerate(tiers):
    sword='iron_sword' if i<3 else 'diamond_sword' if i<6 else 'netherite_sword'
    title=js({'text':'Vân Kiếm • '+t,'italic':False,'color':['white','green','blue','dark_purple','gold','red','yellow','aqua'][i]})
    for j,enchant in enumerate(['unbreaking','fire_aspect','looting','sweeping']):
        item=f"""minecraft:{sword}{{i2loot:1b,display:{{Name:'{title}'}},Enchantments:[{{id:"minecraft:sharpness",lvl:{1+i//2}s}},{{id:"minecraft:{enchant}",lvl:{1+i//4}s}}]}}"""
        fn(f'loot/{i}_{j}',mail(f'blade{i}_{j}',item))
fn('loot',run('random'),'scoreboard players operation @s i2rng %= #4 i2rng',*[when(check('tier',i)+' '+check('rng',j),run(f'loot/{i}_{j}')) for i in range(8) for j in range(4)])
action(55,'Phân rã Vân Kiếm đang cầm','if entity @s[nbt={SelectedItem:{tag:{i2loot:1b}}}] unless entity @s[nbt={SelectedItem:{tag:{dsLock:1}}}]','execute store success score @s i2temp run item replace entity @s weapon.mainhand with minecraft:air',when(check('temp',1),add('coin',10)),when(check('temp',1),msg('Đã phân rã Vân Kiếm. +10 tinh sa.')),tab=16)
action(54,'Kỷ lục online','','tag @s add i2viewer','execute as @a run tellraw @a[tag=i2viewer] '+js([{'selector':'@s'},' • ',{'score':{'name':'@s','objective':'i2tower'}}]),'tag @s remove i2viewer',tab=3)
fn('season',add('season',1,'#world'),setv('turn',0,'#world'),setv('glory',0,'#1'),setv('glory',0,'#2'),msg('Mùa mới! Kỷ lục cá nhân được giữ lại.','@a'))
fn('daily',when(check('tower','10..'),add('coin',10)),setv('tower',0),'scoreboard players operation @s i2season = #world i2season')
fn('player',when('unless score @s i2season = #world i2season',run('daily')),
   when(check('cd','1..'),add('cd',-1)),
   when(check('kills','5..'),run('hunt')),
   when('if score #world i2temp matches 0 if score @s i2land matches 1..','scoreboard players operation @s i2coin += @s i2land'),
   when('if score #world i2rng matches 0',run('passive')),
   'execute if entity @s[tag=i2party] unless dimension '+dim+' run tag @s remove i2party',
   'scoreboard players enable @s i2')
# Run only pending requests on the fast path. Timers and rewards stay at 1 Hz.
fn('input','schedule function i2:input 2t replace',
   'execute as @a[tag=i21,scores={i2=1..}] at @s run function i2:request',
   'execute as @a[scores={i2=..-1}] run scoreboard players set @s i2 0')
fn('request','execute if dimension i2:maze run function i2:rejoin',
   'execute unless entity @s[gamemode=spectator] run function i2:dispatch',
   'scoreboard players set @s i2 0','scoreboard players enable @s i2')
fn('hunt',add('kills',-5),add('coin',2))
fn('pulse','schedule function i2:pulse 1s replace','execute if score #world i2auction matches 1.. run function i2:auction','execute if entity @a run function i2:online')
fn('online',add('turn',1,'#world'),
   'execute if score #world i2turn matches 4838400.. run function i2:season',
   'scoreboard players operation #world i2temp = #world i2turn',setv('temp',300,'#300'),'scoreboard players operation #world i2temp %= #300 i2temp',
   'scoreboard players operation #world i2rng = #world i2turn',setv('temp',3,'#3'),'scoreboard players operation #world i2rng %= #3 i2temp',
   'execute as @a[gamemode=!spectator,scores={i2mail=1..}] run function i2:mailbox',
   'execute as @a[gamemode=!spectator,scores={i2pending=1..}] unless score @s i2mail matches 1.. run function i2:mailbox',
   'execute in '+dim+' positioned 0 1 0 if score #world i2limit matches 1.. run function i2:battle',
   'execute in '+dim+' positioned 0 1 0 if entity '+arena+' if score #world i2limit matches 0 if score #world i2temp matches 0 run function i2:storm',
   'execute as @a[tag=!i2ready] run function i2:init','execute as @a at @s run function i2:player')
exec(compile(Path("five.py").read_text(), "five.py", "exec"))
exec(compile(Path("rooms.py").read_text(), "rooms.py", "exec"))
exec(compile(Path("arsenal.py").read_text(), "arsenal.py", "exec"))
# IDs match the canonical Java catalog; preserve the two ticket slots.
goods = re.findall(r'^  new Good\("([a-z0-9_]*)",(\d+),',Path('hud/PactStore.java').read_text(encoding='utf-8'),re.M)
assert 22<=len(goods)<=100 and [i for i,(key,qty) in enumerate(goods) if not key]==[20,21]
for i,(key,qty) in enumerate(goods):
    if key:
        mail('shop'+str(i),'minecraft:'+key+(' '+qty if qty!='1' else ''))
for key,item in parcels.items():
    obj='q'+key
    extend('load','scoreboard objectives add i2'+obj+' dummy')
    if key.startswith('forge'):
        # Never debit a forge order if its dedicated queue is missing.
        fn('post/'+key,setv('ok',0),'execute store success score @s i2ok run '+add(obj,1),
           when(check('ok',1),add('pending',1)),when(check('ok',1),setv('dirty',1,'#world')),
           when(check('ok',1),msg('Đã lưu vào hộp thư. Chừa ô trống để tự nhận.')))
    else:
        fn('post/'+key,add(obj,1),add('pending',1),setv('dirty',1,'#world'),
       msg('Đã lưu vào hộp thư. Chừa ô trống để tự nhận.'))
    fn('take/'+key,setv('space',0),'execute store success score @s i2temp run give @s '+item,
       when(check('temp',1),add(obj,-1)),when(check('temp',1),add('pending',-1)),setv('dirty',1,'#world'))
fn('unpack',*[when(check('space',1)+' '+check('q'+key,'1..'),run('take/'+key)) for key in parcels])
action(1,'Kỷ nguyên 0.0.5','',msg('VÂN MÂY  •  ISEKAI 0.0.5'),buttons([60,70,80,90]),
       stats({'pending':'Thư','mail':'Đấu giá','coin':'Tinh sa','floor':'Tầng','reb':'Luân hồi','best':'Đỉnh','tower':'Mùa'}),
       stats({'plus':'Rèn','rune':'Rune','pet':'Thú','land':'Xưởng','glory':'Chiến công','story':'Chương'}),
       stats({'fish':'Cá','mine':'Sắt','crop':'Bánh','cd':'Hồi chiêu'}),
       run('traits'),*[buttons(row) for row in [[45,46,47],[20,22,23,21],[2,3,7],[4,5,6],[11,12,13],[14,15],[30,31,32],[33,34,35],[36,37],[41,42,43,44],[50,51],[52,53,54],[55]]])
fn('dispatch',*[when(f'if score @s i2 matches {n}',run('try/'+str(n))) for n in actions])
src=(Path('hud/PactIndex.java')).read_text()
entries='\n'.join(f'  all.add(entry({tab},"trigger i2 set {i}","{label}"));' for i,(label,tab) in sorted(actions.items()))
src=src.replace("// RECIPES",forge_rows)
src=src.replace('  add(1,"nghe',entries+'\n  add(1,"nghe')
assert 'trigger i2 set 1"' in src
tmp=out/'classes341'
tmp.mkdir(exist_ok=True)
(tmp/'PactIndex.java').write_text(src)
libraries=Path(os.environ.get('ISEKAI_LIBRARIES',cache/'run/Server/libraries'))
forge=list(libraries.glob('net/minecraftforge/forge/*/*-server.jar'))
if len(forge)!=1:
    raise RuntimeError('Set ISEKAI_LIBRARIES to the Forge 47.4.28 server libraries folder')
previous=fetch('Isekai-2.0.0.jar','09cfd7b83785a78da6988524005c839ab972e023df8b3d1b5f2a5d8e13e7bd1e','https://github.com/emtun1110/isekai/releases/download/v2.0.0/Isekai-2.0.0.jar')
cp=os.pathsep.join(map(str,[previous,jar,*libraries.parent.glob('mods/rpgleveling-*.jar'),*libraries.parent.glob('mods/irons_spellbooks-*.jar'),*forge,*sorted(libraries.rglob('*.jar'))]))
subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-encoding','UTF-8','-cp',cp,'-d',str(tmp),str(tmp/'PactIndex.java'),'TowerDeath.java','Patch300.java','PatchMayDao.java','PatchDailyShop.java',
    *map(str,sorted(p for p in Path('hud').glob('*.java') if p.stem!='PactIndex')),
    *map(str,sorted((cache/'v65/stubs').glob('*.java')))],check=True)
legacy=['vn/isekai/'+name+'.class' for name in ('SmartPanel','ClientHud','Overlay','Compass','Artisan','TowerKit','Stage','Titan$Life','Sculpt$Shape','Isekai','Star','Rift','Zones','Boutique','Luck','SmartDesk','Titan','Expedition','Aurora','Keeper','Menagerie','Style','Lantern','Cards','Shop14','CloudMap','SmartLog','Saga','DeskGuide','Retreat','Special','Plan','Spire','Demo','JournalScreen','JournalScreen$Tab')]
for name in legacy:
    (tmp/name).write_bytes(files[name])
subprocess.run(['java','-cp',str(tmp)+os.pathsep+cp,'Patch300',str(tmp)],check=True)
for name in legacy:
    files[name]=(tmp/name).read_bytes()
for p in [*(tmp/'vn/isekai').glob('Pact*.class'),tmp/'vn/isekai/TowerDeath.class']:
    files[p.relative_to(tmp).as_posix()]=p.read_bytes()
toml='META-INF/mods.toml'
files[toml]=files[toml].replace(old.encode(),ver.encode())
for name,data in files.items():
    if name.endswith('.mcfunction') and name.startswith('data/i2/'):
        for ref in re.findall(r'function i2:([a-z0-9_/]+)',data.decode()):
            assert f'data/i2/functions/{ref}.mcfunction' in files,ref
# Keep the legacy ticket card captions in sync with PactStore.
cards='vn/isekai/Cards.class'
for src,dst in [(b'100 xu',b'300 xu'),(b'350 xu',b'500 xu')]:
    assert src in files[cards]
    files[cards]=files[cards].replace(src,dst)
new=out/f'Isekai-{ver}.jar' 
with zipfile.ZipFile(new,'w') as z:
    for k,v in files.items():
        z.writestr(zipfile.ZipInfo(k),v,zipfile.ZIP_DEFLATED)
print(new,hashlib.sha256(new.read_bytes()).hexdigest())
if 'packs' in sys.argv:
    oldhash=hashlib.sha256(jar.read_bytes()).hexdigest().encode()
    newhash=hashlib.sha256(new.read_bytes()).hexdigest().encode()
    for name,digest in [(f'ISEKAI-{old}-Client.mrpack','bd56bb3abd0a8b33ce0a74c86ca147a8bc4bec75bbf764a600d3e95258765e03'),(f'Isekai-{old}-Server-local.zip','556fe3e95546b967f4f4b6354284ca90728832a9a53ccba19cc59f3c2b69b2b2')]:
        dest=out/name.replace(old,ver)
        count=0
        with zipfile.ZipFile(fetch(name,digest)) as orig, zipfile.ZipFile(dest,'w') as z:
            for k in orig.namelist():
                data=orig.read(k)
                if k.endswith('/'+jar.name):
                    assert data==jar.read_bytes()
                    data=new.read_bytes()
                    k=k.replace(old,ver)
                    count+=1
                elif k.endswith(('.bat','.sh','.txt')) or k=='modrinth.index.json':
                    data=data.replace(old.encode(),ver.encode()).replace(oldhash,newhash)
                z.writestr(k,data,zipfile.ZIP_DEFLATED)
        with zipfile.ZipFile(dest) as z:
            assert count==1 and z.testzip() is None
            if name.endswith('.zip'):
                for line in z.read('Server/SHA256.txt').decode().splitlines():
                    h,path=line.split('  ',1)
                    assert hashlib.sha256(z.read('Server/'+path)).hexdigest()==h,path
            else:
                assert json.loads(z.read('modrinth.index.json'))['versionId']==ver
        print(dest,hashlib.sha256(dest.read_bytes()).hexdigest())
