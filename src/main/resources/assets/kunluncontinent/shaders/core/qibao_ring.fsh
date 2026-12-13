#version 150

// 七宝琉璃塔「脚下光环」—— 每个七宝增幅一道蓝色光环。
//
// 与 qibao_ring.vsh 配合：
//   ringUV  = 四边形内的归一化坐标（0,0 = 环心）
//   vTint   = 该道环的变体号 0~1（第几道），用来拉开每道环的
//             符文密度（9~16 段）与色相（蓝紫 → 亮青），避免多道环看着一模一样。
//
// 图案（全部按半径 / 角度逐像素算）：
//   · 主环（柔和光带）—— 用角度正弦切成断续的「符文段」，缓慢旋转
//   · 内侧细环
//   · 极淡的中心光面，让法阵有"铺在地上的一层光"的感觉
//
// ⚠️ 这是<b>贴地光环</b>，不是圆柱罩：平铺在脚下、不占视线高度，
// 第一/第三人称都不会挡视野（圆柱罩那版已被用户否掉）。

uniform float Time;
uniform float Intensity;

in vec2 ringUV;
in vec4 vertexColor;
in float vTint;

out vec4 fragColor;

const float TAU = 6.28318531;

void main() {
    float r = length(ringUV);
    if (r > 1.0) {
        discard;
    }

    float ang = atan(ringUV.y, ringUV.x);

    // ---- 主环：位置 r≈0.82，宽度柔和 ----
    float mainRing = smoothstep(0.14, 0.0, abs(r - 0.82));

    // ---- 内侧细环：r≈0.58 ----
    float innerRing = smoothstep(0.045, 0.0, abs(r - 0.58)) * 0.55;

    // ---- 中心极淡光面 ----
    float fill = smoothstep(0.80, 0.25, r) * 0.10;

    // ---- 符文断点：每道环段数不同（9~16 段）、转速略有差异 ----
    float dashFreq = 9.0 + vTint * 7.0;
    float dash = 0.5 + 0.5 * sin(ang * dashFreq - Time * (1.2 + vTint * 0.55));
    dash = smoothstep(0.30, 0.85, dash);

    // ---- 三道慢速大纹（更宽的明暗起伏，打破均匀感）----
    float rune = 0.5 + 0.5 * sin(ang * 3.0 - Time * 0.7 + vTint * 2.0);
    rune = smoothstep(0.55, 1.0, rune) * 0.35;

    float energy = (mainRing * (0.45 + dash * 0.75 + rune) + innerRing + fill) * Intensity;

    // 色相随变体号从"蓝紫"渐变到"亮青"，多道环排开时有层次
    vec3 deep = mix(vec3(0.12, 0.30, 0.92), vec3(0.26, 0.34, 0.95), vTint);
    vec3 lightBlue = mix(vec3(0.52, 0.86, 1.00), vec3(0.72, 1.00, 1.00), vTint);
    vec3 color = mix(deep, lightBlue, clamp(mainRing * 1.1 + dash * 0.35, 0.0, 1.0));

    float alpha = clamp(energy, 0.0, 1.0) * vertexColor.a;
    if (alpha < 0.01) {
        discard;
    }
    fragColor = vec4(color, alpha);
}
