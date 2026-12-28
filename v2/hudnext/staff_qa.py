"""Actual native staff input and screenshots in a disposable held QA world."""
from pathlib import Path
import subprocess,time,shutil,os,re

def run(server,game,out,env,cmd,waitfor,processes):
 def logs(name):return (out/name).read_text(errors='replace')
 def x(*args):subprocess.run(['xdotool',*args],env=env,check=True,timeout=15)
 window=subprocess.check_output(['xdotool','search','--onlyvisible','--name','Minecraft'],env=env,text=True).splitlines()[-1]
 x('windowfocus','--sync',window)
 # Disposable held-test player, same installed game binary as release.
 cmd('gamemode survival ShieldQA')
 cmd('execute in minecraft:overworld run fill -12 308 -12 12 308 12 minecraft:smooth_stone')
 cmd('execute in minecraft:overworld run fill -2 309 -9 2 313 -9 minecraft:smooth_stone')
 cmd('execute in minecraft:overworld run tp ShieldQA 0 309 0 180 0')
 cmd('item replace entity ShieldQA weapon.offhand with minecraft:air')
 cmd('item replace entity ShieldQA weapon.mainhand with irons_spellbooks:ice_staff{vtGear:8,vtGrade:12} 1')
 time.sleep(4)
 def client(mark,limit=35):waitfor(lambda:mark in logs('client.log'),limit,mark,processes)
 def server_log(mark,limit=35):waitfor(lambda:mark in logs('server.log'),limit,mark,processes)
 def stage(name):
  (server/'qa-staff-step.txt').write_text(name);(game/'qa-staff-step.txt').write_text(name)
  server_log('STAFF SERVER READY '+name);client('STAFF CLIENT READY '+name)
 try:
  stage('lmb');x('click','1');client('STAFF CLIENT RENDER lmb-release');server_log('STAFF SERVER CAST lmb')
  time.sleep(2)
  stage('rmb');x('click','3');client('STAFF CLIENT RENDER rmb-charge');server_log('STAFF SERVER CHARGE rmb')
  client('STAFF CLIENT RENDER rmb-release');server_log('STAFF SERVER CAST rmb')
  time.sleep(2)
  cmd('execute in minecraft:overworld run tp ShieldQA 0 309 0 180 35');time.sleep(2)
  stage('g');x('keydown','g');client('STAFF CLIENT RENDER g-preview')
  # Holding the preview must not send a cast.
  assert 'STAFF SERVER CHARGE g' not in logs('server.log')
  x('keyup','g');client('STAFF CLIENT RENDER g-charge');server_log('STAFF SERVER CHARGE g')
  client('STAFF CLIENT RENDER g-release');server_log('STAFF SERVER CAST g')
  for name in ('lmb-release','rmb-charge','rmb-release','g-preview','g-charge','g-release'):
   p=game/('staff-'+name+'.png');assert p.is_file() and p.stat().st_size>1024;shutil.copy2(p,out/p.name)
  print('STAFF NATIVE CLIENT INPUT, MANA, PREVIEW, CHARGE AND SIX RENDER SHOTS PASS',flush=True)
 finally:
  x('keyup','g');(server/'qa-staff-step.txt').unlink(missing_ok=True);(game/'qa-staff-step.txt').unlink(missing_ok=True)
  cmd('gamemode creative ShieldQA');cmd('execute in minecraft:overworld run tp ShieldQA 0 310 0 180 0')
