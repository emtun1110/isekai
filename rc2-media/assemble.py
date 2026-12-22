from pathlib import Path
import json,hashlib,sys
for name,base,digest,blocks in json.loads(Path('blocks.json').read_text()):
    old=(Path(sys.argv[1])/base).read_bytes()
    if hashlib.sha256(old).hexdigest()!=digest:raise ValueError(base)
    with open(name+'.delta','rb') as delta,open(name,'wb') as out:
        for count,offset,size in blocks:
            out.write(delta.read(count))
            out.write(old[offset:offset+size])
        out.write(delta.read())
