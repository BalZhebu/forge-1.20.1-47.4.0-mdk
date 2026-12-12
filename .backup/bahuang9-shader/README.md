# 八荒寂灭 · 着色器特效 —— 备份与还原说明

创建时间：2026-10-15
目的：给八荒戟第九魂技（八荒寂灭）加一套着色器渲染的「寂灭地阵」，替换原来用粒子堆多边形的方式。
本目录是这次改动的**还原点**。

> ⚠️ 为什么不用 `git checkout` 还原：
> 当时工作区有 **121 个未提交的改动**（当天所有工作都在里面），
> `git checkout` 只会退回到很久以前的提交 `f5b193a`，会连带丢掉当天全部工作。
> 所以这里做了文件级备份。

---

## 一、被修改的文件（还原 = 用 `ORIGINAL/` 里的覆盖回去）

| 项目里的路径 | 备份位置 |
|---|---|
| `src/main/java/com/TovidY/kunluncontinent/item/baseskillist/bahuangji/nine/SkillBahuang9.java` | `ORIGINAL/java/item/baseskillist/bahuangji/nine/SkillBahuang9.java` |
| `src/main/java/com/TovidY/kunluncontinent/network/NetworkHandler.java` | `ORIGINAL/java/network/NetworkHandler.java` |

还原命令（在项目根目录执行）：

```bash
cp .backup/bahuang9-shader/ORIGINAL/java/item/baseskillist/bahuangji/nine/SkillBahuang9.java \
   src/main/java/com/TovidY/kunluncontinent/item/baseskillist/bahuangji/nine/SkillBahuang9.java

cp .backup/bahuang9-shader/ORIGINAL/java/network/NetworkHandler.java \
   src/main/java/com/TovidY/kunluncontinent/network/NetworkHandler.java
```

---

## 二、本次新增的文件（还原 = 直接删除）

```
src/main/java/com/TovidY/kunluncontinent/render/skill/SkillEffect.java
src/main/java/com/TovidY/kunluncontinent/render/skill/SkillEffectRenderer.java
src/main/java/com/TovidY/kunluncontinent/render/skill/SkillEffects.java
src/main/java/com/TovidY/kunluncontinent/render/skill/SkillEffectStyles.java
src/main/java/com/TovidY/kunluncontinent/render/skill/SkillShaders.java
src/main/java/com/TovidY/kunluncontinent/render/skill/effect/Bahuang9FieldEffect.java
src/main/java/com/TovidY/kunluncontinent/network/server/S2CSkillFieldPacket.java
src/main/resources/assets/kunluncontinent/shaders/core/skill_field.json
src/main/resources/assets/kunluncontinent/shaders/core/skill_field.vsh
src/main/resources/assets/kunluncontinent/shaders/core/skill_field.fsh
```

删除命令（在项目根目录执行）：

```bash
rm -rf src/main/java/com/TovidY/kunluncontinent/render/skill
rm -f  src/main/java/com/TovidY/kunluncontinent/network/server/S2CSkillFieldPacket.java
rm -rf src/main/resources/assets/kunluncontinent/shaders/core
```

（`shaders/core` 目录里目前只有本特效的三个文件，整体删掉即可。）

---

## 三、一行还原（最省事）

```bash
cd <项目根>
cp .backup/bahuang9-shader/ORIGINAL/java/item/baseskillist/bahuangji/nine/SkillBahuang9.java \
   src/main/java/com/TovidY/kunluncontinent/item/baseskillist/bahuangji/nine/SkillBahuang9.java
cp .backup/bahuang9-shader/ORIGINAL/java/network/NetworkHandler.java \
   src/main/java/com/TovidY/kunluncontinent/network/NetworkHandler.java
rm -rf src/main/java/com/TovidY/kunluncontinent/render/skill
rm -f  src/main/java/com/TovidY/kunluncontinent/network/server/S2CSkillFieldPacket.java
rm -rf src/main/resources/assets/kunluncontinent/shaders/core
./gradlew compileJava -Dnet.minecraftforge.gradle.check.certs=false
```

---

## 四、如果只是想「临时关掉着色器地阵、保留粒子」

不用还原文件。把 `SkillBahuang9.java` 里那段

```java
if (player instanceof ServerPlayer serverPlayer) {
    NetworkHandler.INSTANCE.send(... new S2CSkillFieldPacket(...));
}
```

整段注释掉即可 —— 粒子起手阵和后续脉冲都不受影响，技能表现回到改动前。

更彻底一点：把 `assets/kunluncontinent/shaders/core/skill_field.fsh` 改名，
着色器加载会失败，渲染器会自动降级成「只放粒子」（日志里会有一条 error 说明）。
