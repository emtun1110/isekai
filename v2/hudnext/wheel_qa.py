"""Drive the actual native H-wheel using physical keys in the existing held QA world."""
from pathlib import Path
import ctypes,os,re,subprocess,time,shutil

def run(server, game, out, env, cmd, waitfor, processes):
 def logs(name):return (out/name).read_text(errors='replace')
 def x(*args):subprocess.run(['xdotool',*args],env=env,check=True,timeout=15)
 window=subprocess.check_output(['xdotool','search','--onlyvisible','--name','Minecraft'],env=env,text=True).splitlines()[-1]
 x('windowfocus','--sync',window)
 def client(mark,limit=25):waitfor(lambda:mark in logs('client.log'),limit,mark,processes)
 def server_count(stage,expected):
  time.sleep(.5);(server/'qa-wheel-count.txt').write_text(stage)
  prefix='WHEEL SERVER COUNT '+stage+' '
  waitfor(lambda:prefix in logs('server.log'),15,prefix,processes)
  match=re.search(re.escape(prefix)+r'(\d+)',logs('server.log'));assert match and int(match[1])==expected,(stage,match[1] if match else None,expected)
 def begin(stage):
  (game/'qa-wheel-step.txt').write_text(stage);client('WHEEL READY '+stage)
  x('keydown','h');client('WHEEL OPEN '+stage)
 def danger():x('mousemove','--window',window,'640','160')
 # Provide a flat, disposable floor and valid block target in the reticle.
 cmd('execute in minecraft:overworld run fill -22 308 -22 22 308 22 minecraft:smooth_stone')
 cmd('gamemode survival ShieldQA');cmd('execute in minecraft:overworld run tp ShieldQA 0 309 0 180 60');time.sleep(3)
 server_count('initial',0)
 try:
  begin('escape');danger();time.sleep(.5);x('key','Escape');x('keyup','h');client('WHEEL CLOSED escape');server_count('escape',0)
  for attempt in range(5):
   label='focus'+str(attempt)
   begin(label);danger();time.sleep(.5)
   # Xvfb has no window manager. Focus the X root to produce an actual GLFW focus-loss event.
   lib=ctypes.CDLL('libX11.so.6');lib.XOpenDisplay.argtypes=[ctypes.c_char_p];lib.XOpenDisplay.restype=ctypes.c_void_p
   lib.XDefaultRootWindow.argtypes=[ctypes.c_void_p];lib.XDefaultRootWindow.restype=ctypes.c_ulong
   lib.XCloseDisplay.argtypes=[ctypes.c_void_p]
   display=lib.XOpenDisplay(env['DISPLAY'].encode());assert display
   print("TRANSFER",label,int(time.time()*1000),flush=True)
   try:root=lib.XDefaultRootWindow(display);x('windowfocus','--sync',str(root));client('WHEEL CLOSED '+label);x('keyup','h')
   finally:lib.XCloseDisplay(display);x('windowfocus','--sync',window)
   server_count(label,0)
  begin('send');danger();x('keydown','w');x('keydown','Control_L');time.sleep(1.1);x('keydown','space');time.sleep(.45);x('keyup','space');x('keyup','Control_L');x('keyup','w');client('WHEEL SELECTED DANGER');x('keyup','h');client('WHEEL CLOSED send');server_count('send',1)
  image=game/'wheel-movement.png';assert image.exists() and image.stat().st_size>1024;shutil.copy2(image,out/image.name)
  print('WHEEL NATIVE MOVEMENT, SPRINT, JUMP, ESCAPE, FOCUS LOSS AND ONE SERVER PING PASS',flush=True)
 finally:
  for key in ('space','Control_L','w','h'):x('keyup',key)
  x('windowfocus','--sync',window)
  (game/'qa-wheel-step.txt').unlink(missing_ok=True);(server/'qa-wheel-count.txt').unlink(missing_ok=True)
 cmd('gamemode creative ShieldQA');cmd('execute in minecraft:overworld run tp ShieldQA 0 310 0 180 0');time.sleep(2)
