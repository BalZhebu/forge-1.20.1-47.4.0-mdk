package com.TovidY.kunluncontinent.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 让怪物的<b>词条</b>（{@code Skill_*} 一组 persistentData 键）真正存进存档。
 *
 * <h3>为什么需要这个</h3>
 * <p>塔的词条系统是把效果等级写在 {@code entity.getPersistentData()} 里的
 * （{@code Skill_BuSi_Level}、{@code Skill_XunBao_Available} …）。
 * Forge 的 {@code ForgeData} <b>不会</b>被原版存档写入 —— 塔怪待在专用维度、几乎不卸载，
 * 所以这个缺陷一直没暴露。</p>
 *
 * <p>但世界生物是常态卸载的：区块一走，词条等级全丢，回来就变成白板怪；
 * 更糟的是 {@code WorldMobSkills#hasSkills} 会判定为「没有词条」，
 * 于是重新掷骰、可能再挂一套 —— 来回几次就叠上去了。</p>
 *
 * <h3>做法</h3>
 * <p>在 {@code Mob} 的存/读档末尾各补一段：把所有 {@code Skill_} 前缀的键复制进
 * 一个独立子标签 {@code KunlunSkills}。只挑这个前缀，不去动其它 persistentData
 * （那里还塞着塔的归属标记、技能冷却之类的临时状态，全存会污染存档）。</p>
 */
@Mixin(Mob.class)
public abstract class MixinMobSkillPersist {

    private static final String SKILL_PREFIX = "Skill_";
    private static final String NBT_KEY = "KunlunSkills";

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void kl$saveSkills(CompoundTag tag, CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        CompoundTag data = self.getPersistentData();

        CompoundTag skills = new CompoundTag();
        for (String key : data.getAllKeys()) {
            if (!key.startsWith(SKILL_PREFIX)) {
                continue;
            }
            // 词条字段只有两种：int 的 _Level 和 boolean 的 _Available
            if (key.endsWith("_Level")) {
                skills.putInt(key, data.getInt(key));
            } else if (key.endsWith("_Available")) {
                skills.putBoolean(key, data.getBoolean(key));
            }
        }

        if (!skills.isEmpty()) {
            tag.put(NBT_KEY, skills);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void kl$loadSkills(CompoundTag tag, CallbackInfo ci) {
        if (!tag.contains(NBT_KEY)) {
            return;
        }
        Mob self = (Mob) (Object) this;
        CompoundTag data = self.getPersistentData();
        CompoundTag skills = tag.getCompound(NBT_KEY);

        for (String key : skills.getAllKeys()) {
            // ⚠️ 不能靠 NBT 类型码区分：contains(key, 99) 是 TAG_ANY_NUMERIC，
            //    会同时匹配 int 和 byte(boolean)，导致 boolean 被读成 int 0/1。
            //    这里按「保存时的 key 后缀」判断，和 kl$saveSkills 一一对应。
            if (key.endsWith("_Level")) {
                data.putInt(key, skills.getInt(key));
            } else if (key.endsWith("_Available")) {
                data.putBoolean(key, skills.getBoolean(key));
            }
        }
    }
}
