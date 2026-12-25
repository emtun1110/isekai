"""Wearable-only original assets for ISEKAI 0.3.30+. Use with class overlay."""
import gear_models as art
from celestial.check_armor_visual import resources as skins

CLASSES=('PactGearArmorDetails','CelestialPlumes')

def resources():
    yield from skins()
    for f in sorted(art.ARMOR|{25}):
        for grade in range(1,11 if f in art.ARMOR else 13):
            yield f'assets/isekai/textures/item/gear/f{f}_b{grade}.png',art.material_atlas(f,grade)

def append(overlay,base_zip):
    data=dict(resources())
    assert len(data)==232
    assert data.keys()<=set(base_zip.namelist())
    assert not (data.keys()&overlay.keys())
    overlay.update(data)
    return set(data)
