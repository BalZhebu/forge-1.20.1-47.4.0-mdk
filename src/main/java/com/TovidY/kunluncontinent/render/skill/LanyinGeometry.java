package com.TovidY.kunluncontinent.render.skill;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 蓝银皇系特效的<b>几何小工具</b>：用 {@code POSITION_COLOR} 顶点直接拼枝条 / 长枪。
 *
 * <h3>为什么不用着色器</h3>
 * <p>「绿色枝条缠在身上」「长枪飞过去」都是<b>三维几何</b>，不是屏幕上的一张图案 ——
 * 用 {@code skill_sigil}/{@code skill_beam} 那些平面 fsh 拼不出来。
 * 这里统一走原版 {@code position_color} 着色器（顶点色 + alpha 直接生效，
 * 不需要贴图，也不动 {@code KLRenderApi} 的 position_tex 口径）。</p>
 *
 * <p>⚠️ 顶点坐标口径：<b>世界坐标 - 相机坐标</b>（与本包其它特效一致，见
 * {@link SkillEffectRenderer} 的类注释）。调用方负责设置 ModelViewMat 与混合状态。</p>
 */
@OnlyIn(Dist.CLIENT)
public final class LanyinGeometry {

    private LanyinGeometry() {
    }

    /** 打包颜色 + alpha 后的通道值。 */
    public static float r(int rgb) {
        return ((rgb >> 16) & 0xFF) / 255.0F;
    }

    public static float g(int rgb) {
        return ((rgb >> 8) & 0xFF) / 255.0F;
    }

    public static float b(int rgb) {
        return (rgb & 0xFF) / 255.0F;
    }

    /**
     * 往 buffer 里追加一段<b>三棱柱枝条</b>（从 {@code a} 到 {@code b}，半径锥形过渡）。
     *
     * <p>三棱柱足够表现「枝条」：四个面看过去都会有一条明暗边，成本只有管状网格的 1/3。</p>
     *
     * @param cam 相机坐标（顶点 = 世界 - 相机）
     */
    public static void limb(BufferBuilder buf, Vec3 cam, Vec3 a, Vec3 b,
                            float radiusA, float radiusB, int color, float alpha) {
        Vec3 dir = b.subtract(a);
        if (dir.lengthSqr() < 1.0E-8) {
            return;
        }
        dir = dir.normalize();
        Vec3 side = safePerp(dir);
        Vec3 up = dir.cross(side).normalize();

        final int sides = 3;
        for (int i = 0; i < sides; i++) {
            double a0 = Math.PI * 2.0 * i / sides;
            double a1 = Math.PI * 2.0 * (i + 1) / sides;
            Vec3 n0 = side.scale(Math.cos(a0)).add(up.scale(Math.sin(a0)));
            Vec3 n1 = side.scale(Math.cos(a1)).add(up.scale(Math.sin(a1)));

            // 顶点色做出「受光面亮、背光面暗」的手感
            float shade = 0.72F + 0.28F * (float) Math.cos(a0);

            Vec3 p0 = a.add(n0.scale(radiusA)).subtract(cam);
            Vec3 p1 = b.add(n0.scale(radiusB)).subtract(cam);
            Vec3 p2 = b.add(n1.scale(radiusB)).subtract(cam);
            Vec3 p3 = a.add(n1.scale(radiusA)).subtract(cam);

            vertex(buf, p0, color, alpha * shade);
            vertex(buf, p1, color, alpha * shade);
            vertex(buf, p2, color, alpha * shade);
            vertex(buf, p3, color, alpha * shade);
        }
    }

    /** 单色四边形（顶点按顺序给，自动减相机坐标）。 */
    public static void quad(BufferBuilder buf, Vec3 cam,
                            Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color, float alpha) {
        vertex(buf, a.subtract(cam), color, alpha);
        vertex(buf, b.subtract(cam), color, alpha);
        vertex(buf, c.subtract(cam), color, alpha);
        vertex(buf, d.subtract(cam), color, alpha);
    }

    /** 双色渐变的四边形（a/b 端用一种色，c/d 端用另一种）。 */
    public static void quadGradient(BufferBuilder buf, Vec3 cam,
                                    Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                                    int colorAB, int colorCD, float alpha) {
        vertex(buf, a.subtract(cam), colorAB, alpha);
        vertex(buf, b.subtract(cam), colorAB, alpha);
        vertex(buf, c.subtract(cam), colorCD, alpha);
        vertex(buf, d.subtract(cam), colorCD, alpha);
    }

    /** 一个顶点（世界 - 相机）。 */
    public static void vertex(BufferBuilder buf, Vec3 rel, int color, float alpha) {
        buf.vertex(rel.x, rel.y, rel.z)
                .color(r(color), g(color), b(color), Mth.clamp(alpha, 0.0F, 1.0F))
                .endVertex();
    }

    /** 与 {@code dir} 垂直的任意单位向量。 */
    public static Vec3 safePerp(Vec3 dir) {
        Vec3 candidate = dir.cross(new Vec3(0, 1, 0));
        if (candidate.lengthSqr() < 1.0E-6) {
            candidate = dir.cross(new Vec3(1, 0, 0));
        }
        return candidate.normalize();
    }

    /** 螺旋缠身：返回第 {@code i}/N 个采样点（绕实体一圈半到两圈）。 */
    public static Vec3 helixPoint(double cx, double cy, double cz, double y,
                                  double radius, double angle) {
        return new Vec3(cx + Math.cos(angle) * radius, cy + y, cz + Math.sin(angle) * radius);
    }
}
