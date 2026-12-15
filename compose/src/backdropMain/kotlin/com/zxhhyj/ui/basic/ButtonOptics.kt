package com.zxhhyj.ui.basic

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlin.math.ceil

internal actual fun platformButtonOptics(layer: GlassLayer?, drop: GlassDrop): Modifier? {
    if (!isRuntimeShaderSupported()) return null
    val source = (layer as? KyantGlassLayer)?.backdrop
    // Backdrop clips its output to its layout. Reserve real room for the pull and the shadow,
    // then report the original size to the row. The extra area is not a clickable spacer.
    val margin = 36.dp
    return Modifier.layout { child, constraints ->
        val m = margin.roundToPx()
        val box = child.measure(constraints.offset(2 * m, 2 * m))
        layout(box.width - 2 * m, box.height - 2 * m) { box.place(-m, -m) }
    }.drawPlainBackdrop(
        backdrop = source ?: emptyBackdrop(),
        shape = { RectangleShape },
        effects = {
            // Read placement as well as animation state during the very first observeReads, before measure.
            val reach = (drop.bounds.height * .55f).coerceIn(24f * density, 96f * density)
            val range = maxOf(42f * density, reach * 1.3f)
            val radius = if (source != null && drop.style.fill.alpha < .95f) reach * 1.25f else 0f
            val edge = margin.roundToPx().toFloat()
            padding = ceil((radius - edge + 15f * density).coerceAtLeast(0f))
            val origin = drop.bounds.topLeft - Offset(padding + edge, padding + edge)
            runtimeShaderEffect("Star.Drop", DropShader, "scene") {
                setFloatUniform("px", density)
                setFloatUniform("reach", reach)
                setDrop("boxA", "inkA", "spotA", drop, origin)
                drop.withNeighbours(range) { first, second ->
                    setDrop("boxB", "inkB", "spotB", first, origin)
                    setDrop("boxC", "inkC", "spotC", second, origin)
                }
            }
        },
    ).layout { child, constraints ->
        val m = margin.roundToPx()
        val box = child.measure(constraints.offset(-2 * m, -2 * m))
        layout(box.width + 2 * m, box.height + 2 * m) { box.place(m, m) }
    }
}

private fun RuntimeShader.setDrop(box: String, ink: String, spot: String, drop: GlassDrop?, origin: Offset) {
    if (drop == null) {
        // Negative half-width marks an unused slot, independent of the viewport and tint.
        setFloatUniform(box, 0f, 0f, -1f, 0f)
        setFloatUniform(ink, 0f, 0f, 0f, 0f)
        setFloatUniform(spot, 0f, 0f, 0f)
        return
    }
    val center = drop.center - origin
    val color = drop.style.fill.convert(ColorSpaces.Srgb)
    val light = drop.style.light?.let { it + drop.bounds.topLeft - origin } ?: center
    setFloatUniform(box, center.x, center.y, drop.halfWidth, drop.halfHeight)
    setFloatUniform(ink, color.red, color.green, color.blue, color.alpha)
    setFloatUniform(spot, light.x, light.y, drop.style.pressure.coerceIn(0f, 1f))
}

// 每颗按钮只绘制离自己最近的片元。两边用同一对距离求曲面，接缝处没有描边、阴影或二次折射。
// Each sibling owns its Voronoi cell. The optical surface, unlike the interaction targets, is continuous.
private const val DropShader = """
uniform shader scene;
uniform float px, reach;
uniform float4 boxA, boxB, boxC;
uniform float4 inkA, inkB, inkC;
uniform float3 spotA, spotB, spotC;

// Outward normal and signed distance to a capsule.
float3 pill(float2 p, float4 b) {
    float r = min(b.z,b.w);
    float2 axis = b.zw - r;
    float2 v = p - b.xy;
    float2 q = v - clamp(v, -axis, axis);
    float l = length(q);
    return float3(q / max(l,.001), l-r);
}

// The captured backdrop deliberately excludes controls. Composite the facing sibling into mirror rays only.
float4 reflection(float2 p, float4 b, float4 ink) {
    float4 pixel = float4(scene.eval(p));
    if (ink.a == 0.0) return pixel;
    float cover = ink.a * (1.0-smoothstep(-reach*.16,reach*.16,pill(p,b).z));
    return mix(pixel,float4(ink.rgb,1.0),cover);
}

float4 fan(float2 p, float2 tangent, float4 b, float4 ink) {
    return reflection(p,b,ink)*.4 + (reflection(p+tangent,b,ink)+reflection(p-tangent,b,ink))*.3;
}

half4 main(float2 p) {
    float3 a = pill(p,boxA);
    if (a.z > px*21.0) return half4(0.0);
    // Uniform branches: an isolated drop has no Voronoi boundary or blend to solve.
    float4 other = boxB, ink = inkB;
    float3 second = spotB;
    float h = 0.0, join = 0.0, t = 0.0, deltaD = 0.0;
    float d = a.z;
    float2 g = a.xy;
    if (boxB.z >= 0.0) {
        float3 b = pill(p,boxB);
        if (boxC.z >= 0.0) {
            float3 c = pill(p,boxC);
            if (c.z <= b.z) {
                b = c; other = boxC; ink = inkC; second = spotC;
            }
        }
        if (a.z > b.z || (a.z == b.z && (boxA.x > other.x || (boxA.x == other.x && boxA.y > other.y)))) return half4(0.0);
        float2 space = abs(other.xy-boxA.xy)-boxA.zw-other.zw;
        float gap = max(space.x,space.y)/px;
        float k = max(.001,6.0*px*(1.0-smoothstep(3.0,6.0,gap)));
        deltaD = a.z-b.z;
        h = clamp(.5+.5*deltaD/k,0.0,.5);
        d -= k*h*h;
        g = mix(a.xy,b.xy,h);
        join = 1.0-smoothstep(1.5,3.0,gap);
        t = smoothstep(0.0,1.0,.5+deltaD/max(k*(1.0+3.0*join),.001));
    }
    // The smooth union has a shallow gradient at its saddle. Compensate there, otherwise
    // bevel highlights continue straight through the inside of the neck.
    float slope = length(g);
    float2 n = g / max(.16,slope);
    float z = max(0.0,-d)/max(.22,slope);
    float shadowD = max(0.0,(d-n.y*2.0*px)/px);
    float shadow = .095*exp(-shadowD*shadowD*.028) + .054*exp(-shadowD*.85);
    float4 under = float4(.025,.035,.062,1.0)*shadow;
    if (d >= .75) return half4(under);

    // Blend premultiplied pigments, not white glass RGB, through the neck.
    float4 paint = mix(float4(inkA.rgb*inkA.a,inkA.a),float4(ink.rgb*ink.a,ink.a),t);
    float r = max(1.0,mix(min(boxA.z,boxA.w),min(other.z,other.w),h));
    float q = max(0.0,1.0-z/max(1.0,r*.62));
    float bend = 1.0-sqrt(max(0.0,1.0-q*q));
    float2 ray = mix(n,(p-boxA.xy)/max(boxA.zw,float2(1.0)),.13*(1.0-2.0*h));
    float2 refracted = p - ray * (bend * r*.71);
    float4 sampleColor = float4(scene.eval(refracted));
    if (bend > .08 && paint.a < .95) {
        float2 fringe = ray*px*bend*1.2;
        sampleColor.r = float(scene.eval(refracted+fringe).r);
        sampleColor.b = float(scene.eval(refracted-fringe).b);
    }
    float4 col = sampleColor*(1.0-paint.a)+paint;
    float mirror = clamp((1.0-paint.a)*2.5,0.0,1.0);
    float band = max(0.0,1.0-z/max(1.0,min(r,reach)*.58));
    float line = 1.0-smoothstep(0.0,1.5*px,z);
    if (band > .0 && mirror > .11) {
        float2 rim = p+n*z;
        float2 stepOut = n*reach*band;
        float2 tangent = (float2(-n.y,n.x)*.70+n*.095)*reach;
        float4 outside = fan(rim+stepOut*.4,tangent,other,ink)*.25
                       + fan(rim+stepOut*.7,tangent,other,ink)*.35
                       + fan(rim+stepOut,tangent,other,ink)*.40;
        float2 inside = rim-n*min(r,reach*.7);
        float4 base = float4(scene.eval(inside))*.4 + (float4(scene.eval(inside+tangent))+float4(scene.eval(inside-tangent)))*.3;
        float3 delta = (outside.rgb-base.rgb)*1.8;
        float3 m = abs(delta);
        delta /= max(1.0,max(m.x,max(m.y,m.z)));
        float fade = (1.0-2.0*t)*(1.0-2.0*t);
        float amount = max(line,.7*band*smoothstep(0.0,1.8*px,z))*mirror*fade;
        if (base.a > .05) {
            float3 reflected = max(delta,float3(0.0)) + min(delta,float3(0.0))*.78;
            col.rgb = clamp(col.rgb+reflected*amount*outside.a,0.0,col.a);
        } else {
            col = mix(col,float4(ink.rgb,1.0),amount*outside.a);
        }
    }
    float gloss = pow(abs(dot(n,float2(.60,.80))),5.0);
    float glint = (.16+.76*gloss)*line + (.08+.27*gloss)*exp(-z/(2.9*px));
    float shade = (.16-.11*gloss)*exp(-z/(3.6*px));
    col = mix(col,float4(.035,.05,.10,1.0),shade);
    float radiance = 0.0;
    if (spotA.z > 0.0 || second.z > 0.0) {
        radiance = spotA.z * (1.0-smoothstep(0.0,r*2.3,length(p-spotA.xy)));
        radiance = mix(radiance,second.z*(1.0-smoothstep(0.0,r*2.3,length(p-second.xy))),t);
        radiance += .07*mix(second.z,spotA.z,t)*join*exp(deltaD/r);
    }
    col = mix(col,float4(1.0),min(1.0,glint+.40*radiance));
    return half4(mix(col,under,smoothstep(-.75,.75,d)));
}
"""
