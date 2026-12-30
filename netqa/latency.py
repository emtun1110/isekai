"""Loopback-only delay, no protocol interpretation or packet logging."""
import asyncio,time,os
RTT=int(os.environ.get("ISEKAI_QA_RTT_MS","250"))
assert 0<=RTT<=1000
DELAY=RTT/2000.0
async def forward(reader,writer):
 q=asyncio.Queue(128)
 async def enqueue():
  while True:
   b=await reader.read(65536)
   await q.put((time.monotonic()+DELAY,b))
   if not b:return
 task=asyncio.create_task(enqueue())
 try:
  while True:
   when,b=await q.get()
   if not b:return
   await asyncio.sleep(max(0,when-time.monotonic()))
   writer.write(b);await writer.drain()
 finally:
  task.cancel();writer.close()
async def session(r,w):
 a,b=await asyncio.open_connection('127.0.0.1',29649)
 await asyncio.gather(forward(r,b),forward(a,w),return_exceptions=True)
async def main():
 srv=await asyncio.start_server(session,'127.0.0.1',29679)
 print('READY configured_rtt_ms='+str(RTT),flush=True)
 async with srv:await srv.serve_forever()
asyncio.run(main())
