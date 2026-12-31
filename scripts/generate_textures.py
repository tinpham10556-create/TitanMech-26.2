#!/usr/bin/env python3
import base64, random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/titanmech/textures"
(TEX / "item").mkdir(parents=True, exist_ok=True)
(TEX / "entity").mkdir(parents=True, exist_ok=True)

# Exact original titan_core.png (16x16)
CORE_B64 = "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAsUlEQVR4nKVTsQ2FIBQ8jKGwdQNj4RAMYmn1h2AAhrCyZBCHsDBuYGth4++Ij/ckGq7jwh138AAyoWKia5srJVjWjWjIomuby1udPLF3JzEpvogBwFtNUqonce9OJpSSlE8xZxyEM46bkAqxuB4H1OMQ+BkHSyUafIVYAQD23/TKIDsBM/BWw6BiGw0q8RLFCt5qGMc5CWGi3g4SQKcxVFjWTUnPlBKTBPckKYP4M2XjD2uXRLkFv8ReAAAAAElFTkSuQmCC"
(TEX / "item/titan_core.png").write_bytes(base64.b64decode(CORE_B64))

mech = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
glow = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
rng = random.Random(42)

def fill_panel(img, x0, y0, base, var, seam, speck=None):
    px = img.load()
    for y in range(y0, y0 + 32):
        for x in range(x0, x0 + 64):
            lx, ly = x - x0, y - y0
            is_seam = (lx % 11 == 0) or (ly % 8 == 0)
            if is_seam:
                px[x, y] = (*seam, 255)
            else:
                d = rng.randint(-var, var)
                r = max(0, min(255, base[0] + d))
                g = max(0, min(255, base[1] + d))
                b = max(0, min(255, base[2] + d))
                if speck and rng.random() < speck[1]:
                    px[x, y] = (*speck[0], 255)
                else:
                    px[x, y] = (r, g, b, 255)

fill_panel(mech, 0, 0, (198, 150, 40), 14, (130, 92, 22), ((95, 62, 18), 0.045))
fill_panel(mech, 64, 0, (48, 46, 47), 8, (28, 27, 28), ((88, 84, 82), 0.025))
fill_panel(mech, 64, 32, (134, 70, 33), 12, (82, 42, 18), ((66, 38, 14), 0.04))
fill_panel(mech, 0, 64, (224, 34, 22), 18, (158, 14, 6))
fill_panel(mech, 64, 64, (236, 144, 28), 18, (168, 88, 4))

# Hazard stripes (0..63, 32..63)
px = mech.load()
for y in range(32, 64):
    for x in range(0, 64):
        if (x % 11 == 0) or ((y - 32) % 8 == 0):
            px[x, y] = (90, 68, 18, 255)
        elif ((x + y) // 5) % 2 == 0:
            d = rng.randint(-10, 10)
            px[x, y] = (max(0, min(255, 206 + d)), max(0, min(255, 160 + d)), max(0, min(255, 38 + d)), 255)
        else:
            d = rng.randint(-6, 6)
            px[x, y] = (max(0, min(255, 38 + d)), max(0, min(255, 35 + d)), max(0, min(255, 28 + d)), 255)

# Emissive glow layer copies red & orange swatches exactly
glow.paste(mech.crop((0, 64, 128, 96)), (0, 64))
mech.save(TEX / "entity/mech.png", "PNG")
glow.save(TEX / "entity/mech_glow.png", "PNG")
print("Generated TitanMech textures.")
