#!/usr/bin/env python3
"""Generate blank NFPA 704 diamond launcher icons.
Quadrants: top=red(flammability), left=blue(health), right=yellow(instability), bottom=white(special).
Blank = no numbers or symbols."""
from PIL import Image, ImageDraw
import os

RED    = (211, 47, 47, 255)
BLUE   = (21, 101, 192, 255)
YELLOW = (249, 168, 37, 255)
WHITE  = (255, 255, 255, 255)
BLACK  = (20, 20, 20, 255)

SIZES = {
    "mipmap-mdpi": 48, "mipmap-hdpi": 72, "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144, "mipmap-xxxhdpi": 192,
}

def draw_diamond(size):
    ss = 4  # supersample
    S = size * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    c = S / 2.0
    r = S * 0.46            # half-diagonal
    T = (c, c - r); R = (c + r, c); B = (c, c + r); L = (c - r, c); C = (c, c)
    def mid(p, q): return ((p[0] + q[0]) / 2, (p[1] + q[1]) / 2)
    mTL = mid(T, L); mTR = mid(T, R); mBL = mid(B, L); mBR = mid(B, R)
    # quadrants (each a small diamond)
    quads = [
        (mTR, T, mTL, C, RED),      # top    - red
        (mTL, L, mBL, C, BLUE),     # left   - blue
        (mBR, R, mTR, C, YELLOW),   # right  - yellow
        (mBL, B, mBR, C, WHITE),    # bottom - white
    ]
    for poly in quads:
        d.polygon(poly[:4], fill=poly[4])
    # outer border
    d.line([T, R, B, L, T], fill=BLACK, width=int(S * 0.02), joint="curve")
    # black border around each quadrant
    bw = int(S * 0.012)
    for poly in quads:
        d.line(list(poly[:4]) + [poly[0]], fill=BLACK, width=bw, joint="curve")
    return img.resize((size, size), Image.LANCZOS)

res = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "res"))
for folder, size in SIZES.items():
    out = os.path.normpath(os.path.join(res, folder, "ic_launcher.png"))
    draw_diamond(size).save(out)
    print("wrote", out)
