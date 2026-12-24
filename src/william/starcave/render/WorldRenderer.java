package william.starcave.render;

import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.utility.Vector3iMap;
import william.starcave.world.entity.player.Player;
import william.starsight.graphics.mesh.Mesh;
import william.starsight.graphics.mesh.VAOMesh;
import william.starsight.graphics.shader.Shader;
import william.starsight.graphics.texture.Texture;
import william.starcave.world.World;

public class WorldRenderer implements Renderer {
    private static final Logger LOGGER = LoggerFactory.getLogger("starcave.world.renderer");

    private final Vector3iMap<Mesh> chunkMeshes;
    private final ChunkMeshGenerator meshGenerator;
    private final World world;
    private final Starcave starcave;
    private Shader TERRAIN_SHADER;
    private final Player player;
    private final Matrix4f CAMERA_MATRIX = new Matrix4f();
    private final Matrix4f PERSPECTIVE_MATRIX;


    public WorldRenderer(Starcave starcave, World world) {
        this.starcave = starcave;
        this.chunkMeshes = new Vector3iMap<>();
        this.world = world;
        this.player = world.getPlayer(); // Direct access to the vector :D
        this.meshGenerator = new ChunkMeshGenerator(starcave);
        PERSPECTIVE_MATRIX = new Matrix4f();
    }

    @Override
    public void init() {
        final int radius = 1;
        final var cameraPosition = player.getCameraPosition();
        int cameraCenterX = (int) cameraPosition.x;
        int cameraCenterY = (int) cameraPosition.y;
        int cameraCenterZ = (int) cameraPosition.z;

        int cameraChunkX = cameraCenterX >> 5;
        int cameraChunkY = cameraCenterY >> 5;
        int cameraChunkZ = cameraCenterZ >> 5;

        for (int x = cameraChunkX - radius; x <= cameraChunkX + radius; x++) {
            for (int y = cameraChunkY - radius; y <= cameraChunkY + radius; y++) {
                for (int z = cameraChunkZ - radius; z <= cameraChunkZ + radius; z++) {
                    world.loadChunkSuperflatIfNotGenerated(x,y,z);
                    meshGenerator.setPosition(x, y, z);
                    Mesh chunkMesh = meshGenerator.generateMesh(world);
                    chunkMeshes.put(x, y, z, chunkMesh);
                    chunkMesh.upload();
                }
            }
        }
        TERRAIN_SHADER = starcave.SHADER_MANAGER.get(Identifier.of(Starcave.NAMESPACE, "shaders/terrain"));
    }

    @Override
    public void render() {
        Texture TERRAIN = starcave.TEXTURE_MANAGER.get(Identifier.of(Starcave.NAMESPACE, "textures/atlas/terrain"));
        TERRAIN_SHADER.bind();
        TERRAIN.bind();
        PERSPECTIVE_MATRIX.identity().perspective((float) Math.toRadians(70.0), (float) (starcave.WINDOW).getWidth() / starcave.WINDOW.getHeight(), 0.01f, 1000f);
        TERRAIN_SHADER.setUniform("Projection", PERSPECTIVE_MATRIX);
        TERRAIN_SHADER.setUniform("View", CameraUtil.getView(player.getCameraPosition(), player.getCameraDirection(), CAMERA_MATRIX));

        final int radius = 1;
        final var cameraPosition = player.getCameraPosition();
        int cameraCenterX = (int) cameraPosition.x;
        int cameraCenterY = (int) cameraPosition.y;
        int cameraCenterZ = (int) cameraPosition.z;

        int cameraChunkX = cameraCenterX >> 5;
        int cameraChunkY = cameraCenterY >> 5;
        int cameraChunkZ = cameraCenterZ >> 5;

        for (int x = cameraChunkX - radius; x <= cameraChunkX + radius; x++) {
            for (int y = cameraChunkY - radius; y <= cameraChunkY + radius; y++) {
                for (int z = cameraChunkZ - radius; z <= cameraChunkZ + radius; z++) {
                    if (!chunkMeshes.containsKey(x, y, z)) {
                        continue;
                    }

                    // TODO if dirty, remesh in separate thread but upload in this thread

                    TERRAIN_SHADER.setUniform("Model", new Matrix4f().identity());
                    chunkMeshes.get(x, y, z).render();
                }
            }
        }
        TERRAIN.unbind();
        TERRAIN_SHADER.unbind();
    }

    @Override
    public void cleanup() {
        TERRAIN_SHADER.cleanup();
        for (Mesh mesh : chunkMeshes.values()) {
            mesh.cleanup();
        }
    }
}
