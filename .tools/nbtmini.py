"""极简 NBT 读写器：解析 -> 树 -> 原样写回（保留顺序）。"""
import gzip, struct, io

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARR, STRING, LIST, COMPOUND, INT_ARR, LONG_ARR = range(13)


class Tag:
    __slots__ = ("tid", "value")

    def __init__(self, tid, value):
        self.tid = tid
        self.value = value

    def __repr__(self):
        return f"Tag({self.tid},{self.value!r})"


def _read(r, n):
    b = r.read(n)
    if len(b) != n:
        raise EOFError(f"want {n} got {len(b)}")
    return b


def parse_payload(r, tid):
    if tid == BYTE:
        return Tag(BYTE, struct.unpack(">b", _read(r, 1))[0])
    if tid == SHORT:
        return Tag(SHORT, struct.unpack(">h", _read(r, 2))[0])
    if tid == INT:
        return Tag(INT, struct.unpack(">i", _read(r, 4))[0])
    if tid == LONG:
        return Tag(LONG, struct.unpack(">q", _read(r, 8))[0])
    if tid == FLOAT:
        return Tag(FLOAT, struct.unpack(">f", _read(r, 4))[0])
    if tid == DOUBLE:
        return Tag(DOUBLE, struct.unpack(">d", _read(r, 8))[0])
    if tid == BYTE_ARR:
        n = struct.unpack(">i", _read(r, 4))[0]
        return Tag(BYTE_ARR, list(_read(r, n)))
    if tid == STRING:
        n = struct.unpack(">H", _read(r, 2))[0]
        return Tag(STRING, _read(r, n).decode("utf-8"))
    if tid == LIST:
        et = struct.unpack(">b", _read(r, 1))[0]
        n = struct.unpack(">i", _read(r, 4))[0]
        items = [parse_payload(r, et) for _ in range(n)]
        return Tag(LIST, (et, items))
    if tid == COMPOUND:
        items = []
        while True:
            t = struct.unpack(">b", _read(r, 1))[0]
            if t == END:
                break
            nl = struct.unpack(">H", _read(r, 2))[0]
            name = _read(r, nl).decode("utf-8")
            items.append((name, parse_payload(r, t)))
        return Tag(COMPOUND, items)
    if tid == INT_ARR:
        n = struct.unpack(">i", _read(r, 4))[0]
        return Tag(INT_ARR, list(struct.unpack(f">{n}i", _read(r, 4 * n))))
    if tid == LONG_ARR:
        n = struct.unpack(">i", _read(r, 4))[0]
        return Tag(LONG_ARR, list(struct.unpack(f">{n}q", _read(r, 8 * n))))
    raise ValueError(f"bad tag {tid}")


def parse_file(path):
    raw = gzip.open(path, "rb").read()
    r = io.BytesIO(raw)
    tid = struct.unpack(">b", _read(r, 1))[0]
    nl = struct.unpack(">H", _read(r, 2))[0]
    root_name = _read(r, nl).decode("utf-8")
    root = parse_payload(r, tid)
    return raw, root, root_name


def _write_payload(w, tag):
    v = tag.value
    if tag.tid == BYTE:
        w.write(struct.pack(">b", v))
    elif tag.tid == SHORT:
        w.write(struct.pack(">h", v))
    elif tag.tid == INT:
        w.write(struct.pack(">i", v))
    elif tag.tid == LONG:
        w.write(struct.pack(">q", v))
    elif tag.tid == FLOAT:
        w.write(struct.pack(">f", v))
    elif tag.tid == DOUBLE:
        w.write(struct.pack(">d", v))
    elif tag.tid == BYTE_ARR:
        w.write(struct.pack(">i", len(v)))
        w.write(bytes(v))
    elif tag.tid == STRING:
        b = v.encode("utf-8")
        w.write(struct.pack(">H", len(b)))
        w.write(b)
    elif tag.tid == LIST:
        et, items = v
        w.write(struct.pack(">b", et))
        w.write(struct.pack(">i", len(items)))
        for it in items:
            _write_payload(w, it)
    elif tag.tid == COMPOUND:
        for name, sub in v:
            w.write(struct.pack(">b", sub.tid))
            nb = name.encode("utf-8")
            w.write(struct.pack(">H", len(nb)))
            w.write(nb)
            _write_payload(w, sub)
        w.write(struct.pack(">b", END))
    elif tag.tid == INT_ARR:
        w.write(struct.pack(">i", len(v)))
        for x in v:
            w.write(struct.pack(">i", x))
    elif tag.tid == LONG_ARR:
        w.write(struct.pack(">i", len(v)))
        for x in v:
            w.write(struct.pack(">q", x))
    else:
        raise ValueError(tag.tid)


def write_file(path, root, root_name=""):
    w = io.BytesIO()
    w.write(struct.pack(">b", root.tid))
    nb = root_name.encode("utf-8")
    w.write(struct.pack(">H", len(nb)))
    w.write(nb)
    _write_payload(w, root)
    raw = w.getvalue()
    with gzip.open(path, "wb") as f:
        f.write(raw)
    return len(raw)


# ---- 便捷访问 ----
def cget(compound_tag, key):
    for name, sub in compound_tag.value:
        if name == key:
            return sub
    return None


def cset(compound_tag, key, tag):
    for i, (name, sub) in enumerate(compound_tag.value):
        if name == key:
            compound_tag.value[i] = (key, tag)
            return
    compound_tag.value.append((key, tag))


def s(x):
    return Tag(STRING, x)
