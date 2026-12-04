#ifdef GL_ES
#define PRECISION mediump
precision PRECISION float;
precision PRECISION int;
#else
#define PRECISION
#endif

uniform PRECISION sampler2D u_texture0;
uniform PRECISION sampler2D u_texture1;
uniform float u_src0Intensity;
uniform float u_src1Intensity;
uniform float u_src0Saturation;
uniform float u_src1Saturation;

varying vec2 v_texCoords;

const vec3 GRAYSCALE = vec3(0.3, 0.59, 0.11);

vec3 adjustSaturation(vec3 color, float saturation) {
    vec3 grey = vec3(dot(color, GRAYSCALE));
    return mix(grey, color, saturation);
}

void main() {
    vec4 src0 = texture2D(u_texture0, v_texCoords);
    vec4 src1 = texture2D(u_texture1, v_texCoords);

    vec3 c0 = adjustSaturation(src0.rgb * u_src0Intensity, u_src0Saturation);
    vec3 c1 = adjustSaturation(src1.rgb * u_src1Intensity, u_src1Saturation);

    // Darken base image in areas with intense bloom to prevent blowout
    c0 *= (1.0 - c1);

    // Foreground emission + reflection in RGB, original scene opacity in A
    gl_FragColor = vec4(c0 + c1, src0.a);
}