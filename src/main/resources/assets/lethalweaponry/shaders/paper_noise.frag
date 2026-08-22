#version 120

uniform float time;
uniform vec2 resolution;
uniform vec2 offset;
uniform float scale;

varying vec2 v_TexCoord;

float random(vec2 st) {
    return fract(sin(dot(st.xy, vec2(12.9898,78.233))) * 43758.5453123);
}

float noise(in vec2 st) {
    vec2 i = floor(st);
    vec2 f = fract(st);

    float a = random(i);
    float b = random(i + vec2(1.0, 0.0));
    float c = random(i + vec2(0.0, 1.0));
    float d = random(i + vec2(1.0, 1.0));

    vec2 u = f * f * (3.0 - 2.0 * f);

    return mix(a, b, u.x) +
            (c - a) * u.y * (1.0 - u.x) +
            (d - b) * u.x * u.y;
}

float fbm(vec2 st) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += amplitude * noise(st);
        st *= 2.0;
        amplitude *= 0.5;
    }
    return value;
}

void main() {
    vec2 st = (gl_FragCoord.xy + offset) / resolution.xy;
    st.x *= resolution.x / resolution.y;
    st *= scale;

    // Base high frequency noise for paper grain
    float grain = fbm(st * 10.0);
    
    // Low frequency noise for "stains/clouds"
    float clouds = fbm(st * 1.5 + vec2(time * 0.005));
    
    float finalNoise = mix(grain, clouds, 0.6);
    
    // Emphasize the dark spots for stains
    float alpha = smoothstep(0.3, 0.8, finalNoise) * 0.35;
    
    gl_FragColor = vec4(0.12, 0.1, 0.15, alpha);
}
