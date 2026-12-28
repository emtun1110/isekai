"""Optional real Minecraft input and production render screenshot sequence.
Called by existing client harness after ordinary tests with actual server and
X11 window ready. No client cue injection, no synthetic image."""
import subprocess,time,shutil,math

def write_step(path,value):
    """Publish a whole QA command atomically across Python and Forge ticks."""
    tmp=path.with_suffix(path.suffix+'.tmp')
    tmp.write_text(value)
    tmp.replace(path)

def run_cinematic(server,game,out,env,cmd,waitfor,processes,logs):
    folder=game/'cinematic-smoke'
    step=game/'qa-cinematic-step.txt'
    staff_step=server/'qa-cinematic-staff.txt'
    player='ShieldQA'
    def wait_marker(msg,timeout=25):
        def check():
            if (folder/'FAILED.txt').exists(): raise AssertionError((folder/'FAILED.txt').read_text())
            return msg in logs(out/'client.log')
        waitfor(check,timeout,msg,processes)
    def checked_file(name):
        def check():
            if (folder/'FAILED.txt').exists(): raise AssertionError((folder/'FAILED.txt').read_text())
            return (folder/(name+'.ok')).exists()
        waitfor(check,25,name,processes)
        png=folder/(name+'.png')
        assert png.exists() and png.stat().st_size>1024
        shutil.copy2(png,out/('cinematic-'+name+'.png'))
        shutil.copy2(folder/(name+'.ok'),out/('cinematic-'+name+'.ok'))
    cmd('difficulty normal')
    cmd('gamerule doMobSpawning false')
    cmd('gamerule doDaylightCycle false')
    cmd('time set midnight')
    cmd('gamemode survival '+player)
    # Survive a chance champion reflection without making targets invulnerable
    # or bypassing server inputs: this is the visual fixture only.
    cmd('attribute '+player+' minecraft:generic.max_health base set 1024')
    cmd('effect give '+player+' minecraft:instant_health 1 10 true')
    cmd('execute in minecraft:overworld run fill -8 129 -8 8 129 20 minecraft:smooth_stone')
    cmd('execute in minecraft:overworld run setblock 0 131 3 minecraft:air')
    cases=[
      # Each corresponds to a distinct actual tower family/role and one real
      # physical button. Targeted G needs a live visible enemy; no forced cast.
      ('normal-slash',2,1,12,'simplyswords:netherite_longsword',1,2.8),
      ('moon-chain',0,2,12,'simplyswords:netherite_katana',2,3.0),
      ('frost-seal',0,8,12,'irons_spellbooks:ice_staff',8,3.0),
      ('blood-drain',0,9,12,'irons_spellbooks:blood_staff',9,3.0),
      ('thunder-lane',0,41,12,'irons_spellbooks:graybeard_staff',31,5.0),
      ('native-arrow',9,7,12,'minecraft:bow',7,18.0),
    ]
    # Server canonical item IDs verified by parent against tower.tsv. Lightning
    # variant uses the actual ID in the active pack's table, never guessed.
    for name,kind,f,g,item,piece,z in cases:
        cmd('kill @e[type=minecraft:zombie,tag=cinematicqa]')
        staff=kind==0 and f in (8,9,19,40,41)
        pitch=math.degrees(math.atan2(1.62,z)) if staff else 0
        cmd('execute in minecraft:overworld run tp '+player+' 0 130 0 0 '+f'{pitch:.3f}')
        cmd('item replace entity '+player+' weapon.offhand with minecraft:air')
        cmd('item replace entity '+player+' weapon.mainhand with '+item+'{vtGear:'+str(piece)+',vtGrade:'+str(g)+'} 1')
        cmd('execute in minecraft:overworld run summon minecraft:zombie 0 130 '+str(z)+' {Tags:["cinematicqa"],NoAI:1b,Silent:1b,PersistenceRequired:1b,Attributes:[{Name:"minecraft:generic.max_health",Base:1024.0d}],Health:1024.0f}')
        # Set explicitly after the RPG join listener has initialized the mob;
        # keep it living through the complete animation, not an invulnerable dummy.
        time.sleep(.25)
        cmd('attribute @e[type=minecraft:zombie,tag=cinematicqa,limit=1] minecraft:generic.max_health base set 1024')
        cmd('data merge entity @e[type=minecraft:zombie,tag=cinematicqa,limit=1] {Health:1024.0f}')
        cmd('effect give @e[type=minecraft:zombie,tag=cinematicqa,limit=1] minecraft:resistance 60 2 true')
        if kind==9:cmd('item replace entity '+player+' hotbar.1 with minecraft:arrow 64')
        val=f'{name} {kind} {f} {g}'
        write_step(step,val)
        wait_marker('CINEMATIC INPUT READY '+val)
        if staff:
            # Server fixture grants real mana once to the fresh held item.
            # No fake cast or packet; the subsequent physical key goes through
            # PactKeys, the ground preview, PactWire, and actual charge.
            staff_tmp=staff_step.with_suffix('.tmp')
            staff_tmp.write_text(f'{name} {f} {g}')
            staff_tmp.replace(staff_step)
            waitfor(lambda:'CINEMATIC STAFF READY '+name in logs(out/'server.log'),15,'staff ready '+name,processes)
        if kind==2:
            subprocess.run(['xdotool','mousedown','1'],env=env,check=True);time.sleep(.35);subprocess.run(['xdotool','mouseup','1'],env=env,check=True)
        elif kind==9:
            subprocess.run(['xdotool','mousedown','3'],env=env,check=True);time.sleep(1.35);subprocess.run(['xdotool','mouseup','3'],env=env,check=True)
        else:
            subprocess.run(['xdotool','keydown','--clearmodifiers','g'],env=env,check=True)
            try:
                time.sleep(.8 if staff else .2)
                if staff:assert 'CINEMATIC STAFF CHARGING '+name not in logs(out/'server.log'), 'preview cast before key release'
            finally:subprocess.run(['xdotool','keyup','g'],env=env,check=True)
            if staff:
                waitfor(lambda:'CINEMATIC STAFF CHARGING '+name in logs(out/'server.log'),15,'real staff charge '+name,processes)
                waitfor(lambda:'CINEMATIC STAFF CAST '+name in logs(out/'server.log'),15,'real staff debit '+name,processes)
        for phase in ((1,) if kind==9 else (1,2)): checked_file(name+'-phase'+str(phase))
        time.sleep(.75)
    cmd('kill @e[type=minecraft:zombie,tag=cinematicqa]')
    staff_tmp=staff_step.with_suffix('.tmp')
    staff_tmp.write_text('done');staff_tmp.replace(staff_step)
    cmd('attribute '+player+' minecraft:generic.max_health base set 20')
    write_step(step,'done');time.sleep(.5);step.unlink()

def run_release_audio(game,out,env,cmd,waitfor,processes,logs):
    folder=game/'cinematic-smoke'
    step=game/'qa-release-audio.txt'
    cmd('gamemode survival ShieldQA')
    cmd('execute in minecraft:overworld run tp ShieldQA 0 130 0 0 0')
    cmd('item replace entity ShieldQA weapon.offhand with minecraft:air')
    for name,family,grade,toggle,piece,expected in (
        ('audio-marked-i',35,1,True,25,'isekai:gear_release_frost'),
        ('audio-marked-xii',7,12,True,7,'isekai:gear_release_bow'),
        ('audio-fallback',7,12,False,7,'minecraft:entity.arrow.shoot'),
        ('audio-vanilla',18,1,True,0,'minecraft:entity.arrow.shoot'),
    ):
        suffix='{vtGear:'+str(piece)+',vtGrade:'+str(grade)+'}' if piece else ''
        cmd('item replace entity ShieldQA weapon.mainhand with minecraft:bow'+suffix+' 1')
        cmd('item replace entity ShieldQA hotbar.1 with minecraft:arrow 64')
        value=f'{name} {family} {grade} {str(toggle).lower()} {expected}'
        write_step(step,value)
        def ready():
            if (folder/'FAILED.txt').exists():raise AssertionError((folder/'FAILED.txt').read_text())
            return 'RELEASE AUDIO READY '+value in logs(out/'client.log')
        waitfor(ready,30,'audio ready '+name,processes)
        subprocess.run(['xdotool','mousedown','3'],env=env,check=True);time.sleep(1.35);subprocess.run(['xdotool','mouseup','3'],env=env,check=True)
        def done():
            if (folder/'FAILED.txt').exists():raise AssertionError((folder/'FAILED.txt').read_text())
            return (folder/(name+'.ok')).exists()
        waitfor(done,30,'physical release '+name,processes)
        shutil.copy2(folder/(name+'.ok'),out/(name+'.ok'))
    write_step(step,'done');time.sleep(.5);step.unlink()
