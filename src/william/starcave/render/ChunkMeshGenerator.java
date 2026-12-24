package william.starcave.render;

import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.tile.TileRenderBehavior;
import william.starsight.graphics.mesh.Mesh;
import william.starsight.graphics.texture.TextureAtlas;
import william.starsight.graphics.mesh.VAOMesh;
import william.starsight.graphics.mesh.VertexFormat;
import william.starcave.world.World;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

public class ChunkMeshGenerator implements MeshGenerator<World> {
    private static final Logger LOGGER = LoggerFactory.getLogger("starcave.world.chunk.renderer");

    private static final VertexFormat meshFormat = new VertexFormat(
            new VertexFormat.Attribute(VertexFormat.Attribute.Type.FLOAT, 3),
            new VertexFormat.Attribute(VertexFormat.Attribute.Type.FLOAT, 2));
    private final ByteBuffer meshBuffer = MemoryUtil.memCalloc(32 * 32 * 32 * 6 * 6 * 5 * Float.BYTES);
    private final FloatBuffer meshView;
    private boolean cleanedUp = false;

    private int cX = 0;
    private int cY = 0;
    private int cZ = 0;

    private final Starcave starcave;

    public ChunkMeshGenerator(Starcave starcave) {
        this.starcave = starcave;
        this.meshView = meshBuffer.asFloatBuffer();
        LOGGER.trace("ChunkMeshGenerator constructed");
    }

    public void setPosition(int cX, int cY, int cZ) {
        this.cX = cX;
        this.cY = cY;
        this.cZ = cZ;
        LOGGER.trace("setPosition cX={} cY={} cZ={}", cX, cY, cZ);
    }

    @Override
    public Mesh generateMesh(World i) {
        LOGGER.trace("generateMesh start chunk=({}, {}, {})", cX, cY, cZ);
        meshBuffer.clear();
        meshView.clear();
        vertexCount = 0;

        int cMinX = cX << 5;
        int cMinY = cY << 5;
        int cMinZ = cZ << 5;
        LOGGER.trace("world origin of chunk: ({}, {}, {})", cMinX, cMinY, cMinZ);

        for (int x = cMinX; x < cMinX + 32; x++) {
            for (int y = cMinY; y < cMinY + 32; y++) {
                for (int z = cMinZ; z < cMinZ + 32; z++) {
                    addTile(i, x, y, z);
                }
            }
        }

        meshBuffer.position(0);
        LOGGER.trace("generateMesh finished vertexCount={}", vertexCount);
        return new VAOMesh(meshFormat, meshBuffer, vertexCount);
    }

    private int vertexCount = 0;

    private void addTile(World src, int x, int y, int z) {
        int id = src.getTileId(x, y, z);

        if (!starcave.TILE_REGISTRY.getFromId(id).doesRender()) {
            return;
        }

        int n_id = src.getTileId(x, y, z + 1);
        int s_id = src.getTileId(x, y, z - 1);
        int e_id = src.getTileId(x - 1, y, z);
        int w_id = src.getTileId(x + 1, y, z);
        int u_id = src.getTileId(x, y + 1, z);
        int d_id = src.getTileId(x, y - 1, z);

        TextureAtlas atlas = starcave.ATLAS_MANAGER.get(Identifier.of(Starcave.NAMESPACE, "atlas/terrain"));
        TileRenderBehavior renderBehavior = starcave.TILE_REGISTRY.getFromId(id).getRenderBehavior();

        if (!starcave.TILE_REGISTRY.getFromId(n_id).doesRender()) {
            TextureAtlas.QuadTreeNode northTexture = atlas.textures.get(renderBehavior.getNorthTexture(src, x, y, z));
            float n_u0 = (float) northTexture.getLeftX() / atlas.getSideLength();
            float n_u1 = (float) (northTexture.getLeftX() + northTexture.getSideLength()) / atlas.getSideLength();
            float n_v0 = 1 - (float) northTexture.getTopY() / atlas.getSideLength();
            float n_v1 = 1 - (float) (northTexture.getTopY() + northTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x,     y,     z + 1, n_u0, n_v1);
            addVertex(x + 1, y,     z + 1, n_u1, n_v1);
            addVertex(x + 1, y + 1, z + 1, n_u1, n_v0);
            addVertex(x + 1, y + 1, z + 1, n_u1, n_v0);
            addVertex(x,     y + 1, z + 1, n_u0, n_v0);
            addVertex(x,     y,     z + 1, n_u0, n_v1);
        }
        if (!starcave.TILE_REGISTRY.getFromId(s_id).doesRender()) {
            TextureAtlas.QuadTreeNode southTexture = atlas.textures.get(renderBehavior.getSouthTexture(src, x, y, z));
            float s_u0 = (float) southTexture.getLeftX() / atlas.getSideLength();
            float s_u1 = (float) (southTexture.getLeftX() + southTexture.getSideLength()) / atlas.getSideLength();
            float s_v0 = 1 - (float) southTexture.getTopY() / atlas.getSideLength();
            float s_v1 = 1 - (float) (southTexture.getTopY() + southTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x + 1, y,     z, s_u0, s_v1);
            addVertex(x,     y,     z, s_u1, s_v1);
            addVertex(x,     y + 1, z, s_u1, s_v0);
            addVertex(x,     y + 1, z, s_u1, s_v0);
            addVertex(x + 1, y + 1, z, s_u0, s_v0);
            addVertex(x + 1, y,     z, s_u0, s_v1);
        }
        if (!starcave.TILE_REGISTRY.getFromId(e_id).doesRender()) {
            TextureAtlas.QuadTreeNode eastTexture = atlas.textures.get(renderBehavior.getEastTexture(src, x, y, z));
            float e_u0 = (float) eastTexture.getLeftX() / atlas.getSideLength();
            float e_u1 = (float) (eastTexture.getLeftX() + eastTexture.getSideLength()) / atlas.getSideLength();
            float e_v0 = 1 - (float) eastTexture.getTopY() / atlas.getSideLength();
            float e_v1 = 1 - (float) (eastTexture.getTopY() + eastTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x, y,     z,     e_u0, e_v1);
            addVertex(x, y,     z + 1, e_u1, e_v1);
            addVertex(x, y + 1, z + 1, e_u1, e_v0);
            addVertex(x, y + 1, z + 1, e_u1, e_v0);
            addVertex(x, y + 1, z,     e_u0, e_v0);
            addVertex(x, y,     z,     e_u0, e_v1);
        }
        if (!starcave.TILE_REGISTRY.getFromId(w_id).doesRender()) {
            TextureAtlas.QuadTreeNode westTexture = atlas.textures.get(renderBehavior.getWestTexture(src, x, y, z));
            float w_u0 = (float) westTexture.getLeftX() / atlas.getSideLength();
            float w_u1 = (float) (westTexture.getLeftX() + westTexture.getSideLength()) / atlas.getSideLength();
            float w_v0 = 1 - (float) westTexture.getTopY() / atlas.getSideLength();
            float w_v1 = 1 - (float) (westTexture.getTopY() + westTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x + 1, y,     z + 1, w_u0, w_v1);
            addVertex(x + 1, y,     z,     w_u1, w_v1);
            addVertex(x + 1, y + 1, z,     w_u1, w_v0);
            addVertex(x + 1, y + 1, z,     w_u1, w_v0);
            addVertex(x + 1, y + 1, z + 1, w_u0, w_v0);
            addVertex(x + 1, y,     z + 1, w_u0, w_v1);
        }
        if (!starcave.TILE_REGISTRY.getFromId(u_id).doesRender()) {
            TextureAtlas.QuadTreeNode upTexture = atlas.textures.get(renderBehavior.getUpTexture(src, x, y, z));
            float d_u0 = (float) upTexture.getLeftX() / atlas.getSideLength();
            float d_u1 = (float) (upTexture.getLeftX() + upTexture.getSideLength()) / atlas.getSideLength();
            float d_v0 = 1 - (float) upTexture.getTopY() / atlas.getSideLength();
            float d_v1 = 1 - (float) (upTexture.getTopY() + upTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x    , y + 1, z,     d_u0, d_v1);
            addVertex(x    , y + 1, z + 1, d_u1, d_v1);
            addVertex(x + 1, y + 1, z + 1, d_u1, d_v0);
            addVertex(x + 1, y + 1, z + 1, d_u1, d_v0);
            addVertex(x + 1, y + 1, z,     d_u0, d_v0);
            addVertex(x    , y + 1, z,     d_u0, d_v1);
        }
        if (!starcave.TILE_REGISTRY.getFromId(d_id).doesRender()) {
            TextureAtlas.QuadTreeNode downTexture = atlas.textures.get(renderBehavior.getDownTexture(src, x, y, z));
            float d_u0 = (float) downTexture.getLeftX() / atlas.getSideLength();
            float d_u1 = (float) (downTexture.getLeftX() + downTexture.getSideLength()) / atlas.getSideLength();
            float d_v0 = 1 - (float) downTexture.getTopY() / atlas.getSideLength();
            float d_v1 = 1 - (float) (downTexture.getTopY() + downTexture.getSideLength()) / atlas.getSideLength();
            addVertex(x + 1, y, z,     d_u0, d_v1);
            addVertex(x + 1, y, z + 1, d_u1, d_v1);
            addVertex(x    , y, z + 1, d_u1, d_v0);
            addVertex(x    , y, z + 1, d_u1, d_v0);
            addVertex(x    , y, z,     d_u0, d_v0);
            addVertex(x + 1, y, z,     d_u0, d_v1);
        }
    }

    private final float[] stagingBuffer = new float[5];
    private void addVertex(float x, float y, float z, float u, float v) {
        stagingBuffer[0] = x;
        stagingBuffer[1] = y;
        stagingBuffer[2] = z;
        stagingBuffer[3] = u;
        stagingBuffer[4] = v;
        meshView.put(stagingBuffer, 0, 5);
        vertexCount++;
    }

    @Override
    public void cleanup() {
        if (!cleanedUp) {
            MemoryUtil.memFree(meshBuffer);
            cleanedUp = true;
        }
    }
}