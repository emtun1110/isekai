"""Aggregate the actual paired CI observations; do not confuse llvmpipe with GPU FPS."""
from pathlib import Path
import math,re,statistics as st,sys,json
root=Path(sys.argv[1])
scenes=('island','menu','tower','boss')
metrics=('fps','low1','p95','p99','heapPeakMiB','gcMs','gcCount','renderThreadAllocatedBytes','rx','tx')
def parse(path,scene,which):
 lines=path.read_text().splitlines()
 result=[x.split('MATCHED RESULT ',1)[1] for x in lines if 'MATCHED RESULT ' in x]
 assert len(result)==1 and result[0].split()[0]==scene,path
 values={k:float(v) for k,v in re.findall(r'(\w+)=(-?[\d.]+(?:[Ee][-+]?\d+)?)',result[0])}
 assert all(k in values and math.isfinite(values[k]) for k in metrics) and values['seconds']>=600 and values['frames']>=600,path
 assert all(values[k]>0 for k in ('fps','low1','p95','p99')),path
 fields={}
 for prefix in ('MATCHED HOST','MATCHED SETTINGS','MATCHED INPUT','MATCHED READY'):
  found=[x.split(prefix+' ',1)[1] for x in lines if prefix+' ' in x]
  assert len(found)==1,(path,prefix,found)
  fields[prefix]=found[0]
 assert fields['MATCHED INPUT'].split()[1]==which,path
 for name in ('serverSeconds','clientSeconds'):
  found=[x.split('MATCHED COLD '+name+' ',1)[1] for x in lines if 'MATCHED COLD '+name+' ' in x]
  assert len(found)==1 and float(found[0])>0,path
  values[name]=float(found[0])
 return fields,values
report={};digests={'A':set(),'B':set()}
print('# Matched graphical performance — software renderer, same settings within each pair')
for scene in scenes:
 pairs=[]
 for trial in range(1,4):
  folder=root/f'ultimate-qa-perf-{scene}-{trial}'
  a,ma=parse(folder/f'{scene}-A.txt',scene,'A');b,mb=parse(folder/f'{scene}-B.txt',scene,'B')
  for k in ('MATCHED HOST','MATCHED SETTINGS','MATCHED READY'):assert a[k]==b[k],(scene,trial,k)
  for which,f in [('A',a),('B',b)]:digests[which].add(f['MATCHED INPUT'].split()[-1])
  pairs.append({'trial':trial,'host':a['MATCHED HOST'],'renderer':a['MATCHED READY'],'baseline':ma,'candidate':mb})
 result={}
 print('\n##',scene)
 for metric in (*metrics,'serverSeconds','clientSeconds'):
  base=[x['baseline'][metric] for x in pairs];new=[x['candidate'][metric] for x in pairs]
  ratios=[b/a for a,b in zip(base,new) if a>0 and b>=0]
  result[metric]={'baselineMedian':st.median(base),'candidateMedian':st.median(new),'pairedRatios':ratios}
  print(f'{metric}: {st.median(base):.3f} -> {st.median(new):.3f}; ratios {[round(x,3) for x in ratios]}')
 fps=result['fps']['pairedRatios'];latency=result['p95']['pairedRatios']
 if max(fps)-min(fps)>.15 or max(latency)-min(latency)>.15:flag='noisy: repeat before claiming optimization'
 elif sum(x<.90 for x in fps)>=2 or sum(x>1.10 for x in latency)>=2:flag='consistent significant regression: investigate'
 elif sum(x>1.05 for x in fps)>=2 and sum(x<.95 for x in latency)>=2:flag='consistent improvement in this controlled scene'
 else:flag='no strong repeated improvement/regression'
 print('Assessment:',flag);report[scene]={'pairs':pairs,'metrics':result,'assessment':flag}
assert len(digests['A'])==len(digests['B'])==1 and digests['A']!=digests['B'],digests
print('\nExact baseline SHA:',next(iter(digests['A'])),'candidate SHA:',next(iter(digests['B'])))
print('Complete 3 paired observations per 4 scenes; actual frames, not physical GPU benchmark.')
(root/'matched-summary.json').write_text(json.dumps(report,indent=2))
