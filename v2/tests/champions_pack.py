"""Build a high-priority datapack for the isolated Forge QA world only."""
import hashlib, json, sys, zipfile
from pathlib import Path

jar, server = map(Path, sys.argv[1:])
digest = '1712ea49acb28a2ce624fcd0a3f82c28c38db8691b7e7498f5d14e77dd0abdb6b186ddade2f9e2f97dcaf1863c4bbc2cfbfa84eae095d5ba6d6f9a79329f7998'
if hashlib.sha512(jar.read_bytes()).hexdigest() != digest:
    raise ValueError("Expected Champions Forge 2.1.10.2")
packs = server/'qa-341-only/datapacks'
packs.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(jar) as source, zipfile.ZipFile(packs/'isekai-qa.zip','w') as out:
    out.writestr('pack.mcmeta',json.dumps({'pack':{'pack_format':15,'description':'ISEKAI Champions QA'}}))
    tag = 'data/champions/tags/entity_types/allow_champions.json'
    values = [v for v in json.loads(source.read(tag))['values'] if v.startswith('minecraft:')]
    out.writestr(tag,json.dumps({'replace':True,'values':values}))
    for stat, scale in [('max_health',0.0625),('attack_damage',0.03125)]:
        name = f'data/minecraft/modifier_setting/generic.{stat}.json'
        settings = json.loads(source.read(name))
        settings['modifier']['value'] = scale
        out.writestr(name,json.dumps(settings))
