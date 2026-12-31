from pathlib import Path
import hashlib,zipfile
def gecko(path,tmp):
    path=Path(path).resolve()
    if hashlib.sha256(path.read_bytes()).hexdigest()!='6a7b96faf47ff6f925a0934795a3a61fca098fb82881f5be5b48bb6e18ab4019':
        raise ValueError("Use the GeckoLib 4.8.6 from the pinned pack")
    mc=Path(tmp)/'mclib.jar'
    with zipfile.ZipFile(path) as z:mc.write_bytes(z.read('META-INF/jarjar/mclib-20.jar'))
    return [path,mc]
