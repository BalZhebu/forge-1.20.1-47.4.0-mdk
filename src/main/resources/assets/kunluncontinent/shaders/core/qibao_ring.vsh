#version 150

// 七宝琉璃塔「脚下光环」几何 —— 与 skill_ring.vsh 同一套顶点色带 UV 的技巧，
// 额外多传一个「变体号」：顶点色的 B 通道（0~1）作为一个增幅的标识，
// 让每道环的符文密度 / 色调略有差异（否则六七道环看起来像同一个）。
//
//   ringUV      = Color.rg * 2 - 1   ∈ [-1, 1]²（0,0 = 环心）
//   vTint       = Color.b            ∈ [0, 1]（第几道环）
//   vertexColor = (1,1,1, Color.a)   （颜色交给 fsh，这里只传 alpha）

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 ringUV;
out vec4 vertexColor;
out float vTint;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    ringUV = Color.rg * 2.0 - 1.0;
    vTint = Color.b;
    vertexColor = vec4(1.0, 1.0, 1.0, Color.a);
}
