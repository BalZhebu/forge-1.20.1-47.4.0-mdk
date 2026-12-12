import os, struct, zlib

BASE = r"D:\xiangmu\forge-1.20.1-47.4.0-mdk\src\main\resources\assets\kunluncontinent\textures"

def read_size(path):
    d = open(path, "rb").read(33)
    return struct.unpack(">II", d[16:24])

print("skill_tianshi_1:", read_size(os.path.join(BASE, "item", "skill_tianshi_1.png")))

def write_png(path, w, h, fn):
    rows = []
    for y in range(h):
        row = bytearray(b"\x00")
        for x in range(w):
            row += bytes(fn(x, y))
        rows.append(bytes(row))
    raw = b"".join(rows)
    def chunk(t, d):
        return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    open(path, "wb").write(png)

S = 64
c = (S - 1) / 2.0

def norm(x, y):
    return (x - c) / c, (y - c) / c

def tianshi_icon(x, y):
    u, v = norm(x, y)
    r = (u * u + v * v) ** 0.5
    if r < 0.14:
        return (255, 252, 235, 255)
    if 0.54 <= r <= 0.72:
        return (255, 214, 102, 255)
    if 0.72 < r <= 0.80:
        return (198, 148, 38, 210)
    if (abs(u) < 0.075 and 0.16 <= abs(v) <= 0.92) or (abs(v) < 0.075 and 0.16 <= abs(u) <= 0.92):
        return (255, 236, 170, 220)
    return (0, 0, 0, 0)

def jingu_icon(x, y):
    u, v = norm(x, y)
    r = (u * u + v * v) ** 0.5
    if r < 0.12:
        return (88, 60, 18, 255)
    if 0.52 <= r <= 0.72:
        return (214, 168, 62, 255)
    if 0.72 < r <= 0.80:
        return (118, 86, 24, 220)
    if abs(v - 0.26) < 0.09 and abs(u) < 0.78:
        return (255, 232, 160, 235)
    if abs(v + 0.26) < 0.09 and abs(u) < 0.78:
        return (255, 232, 160, 235)
    return (0, 0, 0, 0)

write_png(os.path.join(BASE, "mob_effect", "tianshi.png"), S, S, tianshi_icon)
write_png(os.path.join(BASE, "mob_effect", "jingu.png"), S, S, jingu_icon)
print("regenerated 64x64:", read_size(os.path.join(BASE, "mob_effect", "tianshi.png")),
      read_size(os.path.join(BASE, "mob_effect", "jingu.png")))
