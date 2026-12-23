"""Build-time helpers shared by the key profile pack and legacy menu copy."""
from pathlib import Path
import re
import struct

PROFILE=Path(__file__).with_name('key-profile.tsv')

def profile():
    values={}
    for line in PROFILE.read_text(encoding='utf-8').splitlines():
        if not line or line.startswith('#'):
            continue
        name, key=line.split('\t')
        assert name and name not in values and re.fullmatch(r'key\.(keyboard|mouse)\.[a-z0-9.]+',key)
        values[name]=key
    return values

def fresh_options(data):
    """Install-media only. Preserve graphics/non-profile settings byte for byte."""
    values={('key_'+name).encode('utf-8'):key.encode('ascii') for name,key in profile().items()}
    # Base pack contains settings but no keybinds. Refuse to lose any unprofiled lines.
    lines=[]
    for line in data.splitlines(keepends=True):
        name=line.partition(b':')[0]
        if name not in values:
            lines.append(line)
    result=b''.join(lines)
    if result and not result.endswith(b'\n'):
        result+=b'\n'
    result+=b''.join(name+b':'+key+b'\n' for name,key in values.items())
    return result

# Same-width ASCII substitution inside Java UTF-8 constants only; never modify bytecode.
MENU_HINTS=(('M →','N →'),('M • Tinh bàn Khế Ước','N • Tinh bàn Khế Ước'),
            ('M ->','N ->'),('phím M','phím N'),('Phím M','Phím N'),
            ('Nhấn M','Nhấn N'),('Bấm M','Bấm N'))

def menu_hints(data):
    revised=data
    for old,new in MENU_HINTS:
        revised=revised.replace(old.encode('utf-8'),new.encode('utf-8'))
    return revised

def class_menu_hints(raw):
    assert raw[:4]==b'\xca\xfe\xba\xbe'
    data=bytearray(raw)
    total=struct.unpack_from('>H',data,8)[0]
    index,offset=1,10
    sizes={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}
    while index<total:
        tag=data[offset]
        offset+=1
        if tag==1:
            length=struct.unpack_from('>H',data,offset)[0]
            offset+=2
            old=bytes(data[offset:offset+length])
            revised=menu_hints(old)
            assert len(revised)==length
            data[offset:offset+length]=revised
            offset+=length
        else:
            offset+=sizes[tag]
            if tag in (5,6):
                index+=1
        index+=1
    return bytes(data)

def apply_legacy_menu_hints(data):
    changed=0
    for name in list(data):
        old=data[name]
        if name.startswith('vn/isekai/') and name.endswith('.class'):
            data[name]=class_menu_hints(old)
        elif name.startswith(('assets/isekai/','data/i2/')) and name.endswith(('.mcfunction','.json','.txt','.lang')):
            data[name]=menu_hints(old)
        if data[name]!=old:
            changed+=1
    return changed
