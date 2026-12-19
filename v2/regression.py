"""Offline invariants for the release JAR. No world or player data needed."""
from pathlib import Path
from zipfile import ZipFile
import json,hashlib
root=Path(__file__).resolve().parent
jar=root.parent/'output/V2/Isekai-2.0.0-rc.2.jar'
with ZipFile(jar) as z:
    def fn(name):
        return z.read('data/i2/functions/'+name+'.mcfunction').decode()
    assert z.testzip() is None
    assert fn("do/21").index("positioned over motion_blocking run tp") < fn("do/21").index("spreadplayers")
    assert b"i2:slay" in z.read("vn/isekai/TowerDeath.class")
    assert hashlib.sha256(jar.read_bytes()).hexdigest() in (root/'Tao-goi.ps1').read_text()
    loads=json.loads(z.read('data/minecraft/tags/functions/load.json'))['values']
    assert loads.count('i2:load')==1 and 'isekai:myth/load' in loads
    assert 'unless score @s i2coin matches' in fn('init').splitlines()[0]
    assert 'Count:1b' in fn('try/53') and 'unless data entity @s SelectedItem.tag' in fn('try/53')
    for n,value in [(53,5),(55,10)]:
        data=fn('do/'+str(n))
        assert 'store success score @s i2temp run item replace entity @s weapon.mainhand' in data
        assert f'if score @s i2temp matches 1 run scoreboard players add @s i2coin {value}' in data
    assert fn('retire').splitlines()==['tag @s remove i2boss','kill @s']
    assert 'tag=i2party,distance=..48,gamemode=!spectator' in fn('slay')
    assert fn('win').startswith('scoreboard players set #world i2limit 0')
    assert 'unless entity @s[gamemode=spectator]' in fn('player')
    for i in range(8):
        for j in range(4):
            assert 'i2loot:1b' in fn(f'loot/{i}_{j}')
    assert 'i2coin >=' in fn('auction') and 'i2lot =' in fn('auction')
    assert 'i2coin -=' in fn('settle') and 'i2coin -=' not in fn('bid')
    print('RC 2 package invariants OK')
