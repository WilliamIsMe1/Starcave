package william.starcave.render;

import william.starsight.graphics.mesh.Mesh;

public interface MeshGenerator<Information> {
    Mesh generateMesh(Information i);
    void cleanup();
}
