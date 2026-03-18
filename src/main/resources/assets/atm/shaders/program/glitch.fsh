#version 330 compatibility

uniform sampler2D DiffuseSampler;
uniform float iTime;
uniform float Intensity;

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float filmGrain(vec2 uv, float time) {
    return hash(uv + time) * 0.15;
}

vec2 barrelDistortion(vec2 coord, float amt) {
    vec2 cc = coord - 0.5;
    float dist = dot(cc, cc);
    return coord + cc * dist * amt;
}

void main() {
    float time = iTime;
    float glitchAmt = Intensity;
    
    vec2 uv = barrelDistortion(texCoord, 0.1 * glitchAmt);
    
    float lineShift = 0.0;
    if (hash(vec2(floor(time * 10.0), 0.0)) > 0.8) {
        float lineId = floor(uv.y * 50.0);
        if (hash(vec2(lineId, floor(time * 20.0))) > 0.7) {
            lineShift = (hash(vec2(time, lineId)) - 0.5) * 0.05 * glitchAmt;
        }
    }
    uv.x += lineShift;

    vec2 distFromCenter = texCoord - 0.5;
    float radialDist = length(distFromCenter);
    float aberration = 0.02 * radialDist * glitchAmt;
    
    float r = texture(DiffuseSampler, uv + vec2(aberration, 0.0)).r;
    float g = texture(DiffuseSampler, uv).g;
    float b = texture(DiffuseSampler, uv - vec2(aberration, 0.0)).b;
    
    vec3 color = vec3(r, g, b);

    float vignette = smoothstep(0.7, 0.3, radialDist);
    color *= mix(1.0, vignette, 0.5);

    color += filmGrain(uv, time) * 0.5;

    float flicker = hash(vec2(time, 0.0)) * 0.05 * glitchAmt;
    color += flicker;

    if (hash(vec2(time * 0.5, 1.0)) > 0.985) {
        color = mix(color, vec3(dot(color, vec3(0.5))), 0.8);
        color *= 1.2;
    }

    fragColor = vec4(color, 1.0);
}