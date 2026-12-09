#version 330 core

#import <sodium:include/fog.glsl>
#import <sodium:include/globals.glsl>
#import <lossless_greedy_meshing:include/greedy_chunk_vertex.glsl>

out vec2 v_AtlasCoord;

flat out uint v_Material;

#ifdef USE_FOG
out vec2 v_FragDistance;
out float v_fadeFactor;
#endif

uniform isamplerBuffer u_SectionTimeInfo;

uniform vec3 u_RegionOffset;
uniform int u_CurrentTime;
uniform uint u_RegionID;

uvec3 _get_relative_chunk_coord(uint pos) {
    // Packing scheme is defined by LocalSectionIndex
    return uvec3(pos) >> uvec3(5u, 0u, 2u) & uvec3(7u, 3u, 7u);
}

vec3 _get_draw_translation(uint pos) {
    return _get_relative_chunk_coord(pos) * vec3(16.0);
}

void main() {
    _vert_init();

    // Transform the chunk-local vertex position into world model space
    vec3 translation = u_RegionOffset + _get_draw_translation(_draw_id);
    vec3 position = _vert_position + translation;

    #ifdef USE_FOG
    v_FragDistance = getFragDistance(position);

    int chunkId = int(_draw_id);
    int chunkFade = texelFetch(u_SectionTimeInfo, int((u_RegionID * 256u) + uint(chunkId))).r;
    int fadeTime = u_CurrentTime - chunkFade;
    float elapsed = float(fadeTime);
    float fade = clamp(float(u_CurrentTime - chunkFade) * u_FadePeriodInv, 0.0, 1.0);
    v_fadeFactor = (chunkFade < 0) ? 1.0 : fade;
    #endif

    // Transform the vertex position into model-view-projection space
    gl_Position = u_ProjectionMatrix * u_ModelViewMatrix * vec4(position, 1.0);

    v_AtlasCoord = _vert_atlas_coord;

    v_Material = _material_params;
}
