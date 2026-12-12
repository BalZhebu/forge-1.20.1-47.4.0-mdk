#!/usr/bin/env python3
"""
技能特效着色器自检。

为什么需要它：GLSL 在 Gradle 构建期**不会被编译**，写错了照样 BUILD SUCCESSFUL。
而运行期 `SkillShaders` 会把编译异常吃掉并返回 null（刻意的降级设计），
症状就是「进游戏一看，这个技能的特效啥也没有，日志里只有一行 error」。
所以把能静态查出来的那几类错误提前到这里。

用法：
    python .tools/check_shaders.py
    python .tools/check_shaders.py <shaders/core 目录>      # 可选自定义路径

检查项：
  A. json 引用的 .vsh / .fsh 是否存在
  B. fsh 声明了 `in X`，但 vsh 没有 `out X`      —— 链接期报错
  C. vsh `out X`，fsh 里**用到了 X** 却没声明 `in X` —— 编译期「未定义标识符」
     （2026-10-16 踩过：新写的三个 fsh 都漏了 `in vec4 vertexColor;`）
  D. glsl 用了 `uniform X`，但 json 的 uniforms 数组里没声明 —— 不会报错，
     但 `shader.getUniform("X")` 返回 null，uniform 永远是默认值（表现诡异）
  E. json 声明了某个 uniform，但 glsl 里没用 —— 只是提示，不算错
"""
import glob
import json
import os
import re
import sys

DEFAULT_DIR = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "src", "main", "resources", "assets", "kunluncontinent", "shaders", "core",
)

# 顶点属性不参与 out/in 配对（它们由 json 的 attributes 声明）
ATTRIBUTE_NAMES = {"Position", "Color", "UV0", "UV1", "UV2", "Normal"}

DECL = r"^\s*(?:flat\s+|smooth\s+|noperspective\s+)?{q}\s+\w+\s+(\w+)\s*(?:\[[^\]]*\])?\s*;"


def declared(source: str, qualifier: str) -> set:
    pat = DECL.format(q=qualifier)
    return set(re.findall(pat, source, re.M))


def referenced(source: str, name: str) -> bool:
    """按整词匹配，避免 vColor 命中 vertexColor 之类的误判。"""
    return re.search(r"\b" + re.escape(name) + r"\b", source) is not None


def check_dir(base: str) -> int:
    errors = 0
    json_files = sorted(glob.glob(os.path.join(base, "*.json")))
    if not json_files:
        print("没找到任何 json，检查路径：", base)
        return 1

    for jp in json_files:
        name = os.path.basename(jp)[:-5]
        with open(jp, encoding="utf-8") as fp:
            program = json.load(fp)

        vs = program["vertex"].split(":")[-1]
        fs = program["fragment"].split(":")[-1]
        vsh_path = os.path.join(base, vs + ".vsh")
        fsh_path = os.path.join(base, fs + ".fsh")

        problems = []

        # ---- A. 文件存在性 ----
        if not os.path.exists(vsh_path):
            problems.append("缺失顶点着色器 %s.vsh" % vs)
        if not os.path.exists(fsh_path):
            problems.append("缺失片元着色器 %s.fsh" % fs)
        if problems:
            print("[X] %-14s %s" % (name, "; ".join(problems)))
            errors += 1
            continue

        with open(vsh_path, encoding="utf-8") as fp:
            vsh = fp.read()
        with open(fsh_path, encoding="utf-8") as fp:
            fsh = fp.read()

        vsh_outs = declared(vsh, "out") - ATTRIBUTE_NAMES
        fsh_ins = declared(fsh, "in")

        # ---- B. fsh 声明了 vsh 没产出的 varying ----
        for missing in sorted(fsh_ins - vsh_outs):
            problems.append("fsh 声明了 `in %s`，但 vsh 没有对应的 out" % missing)

        # ---- C. vsh 产出、fsh 引用却未声明（就是这次的 bug） ----
        for out_name in sorted(vsh_outs):
            if referenced(fsh, out_name) and out_name not in fsh_ins:
                problems.append(
                    "fsh 用了 `%s` 但没声明 `in vec4 %s;`（未定义标识符 → 编译失败）"
                    % (out_name, out_name))

        # ---- D / E. uniform 与 json 声明的一致性 ----
        json_uniforms = {u["name"] for u in program.get("uniforms", [])}
        glsl_uniforms = declared(vsh, "uniform") | declared(fsh, "uniform")
        for u in sorted(glsl_uniforms - json_uniforms):
            problems.append("glsl 用了 `uniform %s`，但 json 的 uniforms 里没声明" % u)

        unused = sorted(json_uniforms - glsl_uniforms - {"ModelViewMat", "ProjMat"})
        if problems:
            print("[X] %-14s vsh=%-11s fsh=%-11s" % (name, vs, fs))
            for p in problems:
                print("      - %s" % p)
            errors += 1
        else:
            note = "  (json 里 %s 未被 glsl 使用)" % ", ".join(unused) if unused else ""
            print("[OK] %-13s vsh=%-11s fsh=%-11s%s" % (name, vs, fs, note))

    print()
    print("检查完成：%d 个程序，%d 个有问题" % (len(json_files), errors))
    return errors


if __name__ == "__main__":
    target = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DIR
    sys.exit(1 if check_dir(target) else 0)
