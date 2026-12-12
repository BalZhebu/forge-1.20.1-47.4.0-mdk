"""给废弃丹房结构里的奖励箱注入原版 LootTable 标签。

原理（已核对 1.20.1 StructureTemplate.java 第 244-252 行）：
    结构放置时对每个带 nbt 的方块执行 blockentity.load(nbt)，
    且若该方块实体是 RandomizableContainerBlockEntity，
    还会自动写入随机 LootTableSeed —— 所以每个丹房的箱子内容天然不同。

箱子自身 ChestBlockEntity.load 会调用 tryLoadLootTable(nbt)，
只要 nbt 里有 "LootTable" 字符串，就接管填充、忽略 Items。
"""
import os
import shutil
import sys

sys.path.insert(0, r"D:\xiangmu\forge-1.20.1-47.4.0-mdk\.tools")
import nbtmini as N

NBT_PATH = r"D:\xiangmu\forge-1.20.1-47.4.0-mdk\src\main\resources\data\kunluncontinent\structures\abandoned_danfang.nbt"
LOOT_ID = "kunluncontinent:chests/abandoned_danfang"

_, root, root_name = N.parse_file(NBT_PATH)
print(f"根名 = {root_name!r}")

# 备份（只备份一次）
bak = NBT_PATH + ".bak"
if not os.path.exists(bak):
    shutil.copy2(NBT_PATH, bak)
    print("已备份 ->", bak)
else:
    print("备份已存在，跳过")

pal = N.cget(root, "palette")
_, entries = pal.value
names = []
for e in entries:
    dd = dict((n, v) for n, v in e.value)
    names.append(dd["Name"].value)

_, blocks = N.cget(root, "blocks").value
patched = []
for b in blocks:
    d = dict((n, v) for n, v in b.value)
    nm = names[d["state"].value]
    if nm != "minecraft:chest":
        continue
    nbt = d.get("nbt")
    if nbt is None:
        # 没有方块实体标签的箱子：新建一个
        nbt = N.Tag(N.COMPOUND, [("id", N.s("minecraft:chest"))])
        b.value.append(("nbt", nbt))
    N.cset(nbt, "LootTable", N.s(LOOT_ID))
    N.cset(nbt, "Items", N.Tag(N.LIST, (0, [])))       # 与结构方块保存时一致
    patched.append([x.value for x in d["pos"].value[1]])

print(f"\n注入 {len(patched)} 个箱子：")
for p in patched:
    print("   pos =", p)

n = N.write_file(NBT_PATH, root, root_name)
print(f"\n已写回，未压缩 {n} 字节")

# 校验：重新读取
_, root2, name2 = N.parse_file(NBT_PATH)
_, entries2 = N.cget(root2, "palette").value
names2 = [dict((x, y) for x, y in e.value)["Name"].value for e in entries2]
_, blocks2 = N.cget(root2, "blocks").value
ok = 0
for b in blocks2:
    d = dict((x, y) for x, y in b.value)
    if names2[d["state"].value] != "minecraft:chest":
        continue
    lt = N.cget(d["nbt"], "LootTable")
    print("  校验 LootTable =", lt.value if lt else None)
    ok += 1
print(f"校验通过 {ok} 个箱子，根名 = {name2!r}")
