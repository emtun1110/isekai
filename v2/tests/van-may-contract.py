from pathlib import Path
def read(name): return Path('v2/hud', name+'.java').read_text()
index=read('PactIndex')
assert '"@43;Vân Mây|@44;Nhà của tôi"' in index, 'Travel pages missing from Atlas index'
assert 'case "home"' in read('PactTravelServer'), 'No home server endpoint'
assert 'PactTravel.command' in read('PactMenuFlow'), 'Missing correlation validation'
assert 'travelSerial==PactWire.menuSerial' in read('PactAtlas'), 'Missing inline travel receipt'
print('VAN MAY CONTRACT PASS')
