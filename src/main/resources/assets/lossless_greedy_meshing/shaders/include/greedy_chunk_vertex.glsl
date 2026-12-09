// The position of the vertex around the model origin
vec3 _vert_position;

// The atlas coordinate of the vertex
vec2 _vert_atlas_coord;

// The index of the draw command which this vertex belongs to
uint _draw_id;

// The material bits for the primitive
uint _material_params;

in uint a_Data1;
in uint a_Data2;

// leave this util in case it's used
uvec3 _deinterleave_u20x3(uvec2 data) {
    uvec3 hi = (uvec3(data.x) >> uvec3(0u, 10u, 20u)) & 0x3FFu;
    uvec3 lo = (uvec3(data.y) >> uvec3(0u, 10u, 20u)) & 0x3FFu;

    return (hi << 10u) | lo;
}

void _vert_init() {
    _vert_position = vec3(
            float(a_Data1 >> 27u),
            float((a_Data1 >> 22u) & 31u),
            float((a_Data1 >> 17u) & 31u)
    );
    // Atlas coordinates are stored as 4 units per voxel since the vertices are in the center of pixels, so convert to 2 units per voxel
    _vert_atlas_coord = vec2(float(a_Data2 >> 16u), float(a_Data2 & 0xFFFFu)) * 0.5;

    _material_params = (a_Data1 >> 8u) & 7u;
    _draw_id = a_Data1 & 0xFFu;
}
