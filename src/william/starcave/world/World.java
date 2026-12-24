package william.starcave.world;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import william.starcave.Starcave;
import william.starcave.game.StarcaveTiles;
import william.starcave.utility.Vector3iMap;
import william.starcave.utility.Vector3iList;
import william.starcave.world.chunk.Chunk;
import william.starcave.world.entity.player.Player;

import java.io.File;

import static william.starcave.utility.Range.range;

public class World {
    private final Player player;
    private final Vector3iMap<Chunk> chunks;
    private final Vector3iList loadedChunkCoords = new Vector3iList();
    private final Vector3iList dirtyMeshChunkCoords = new Vector3iList();
    private final Starcave starcave;

    public World(Starcave starcave) {
        this.starcave = starcave;
        chunks = new Vector3iMap<>();
        player = new Player(starcave);
    }

    public Player getPlayer() {
        return player;
    }

    public int getTileId(int x, int y, int z) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return StarcaveTiles.AIR.getId();
        return chunk.getTile(Chunk.index(x, y, z));
    }

    public int getTileMetadata(int x, int y, int z) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return StarcaveTiles.AIR.getId();
        return chunk.getMetadata(Chunk.index(x, y, z));
    }

    public int getTileFlags(int x, int y, int z) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return StarcaveTiles.AIR.getId();
        return chunk.getFlags(Chunk.index(x, y, z));
    }

    public void setTileId(int x, int y, int z, int tileId) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return;
        chunk.setTile(Chunk.index(x, y, z), (short) tileId);
    }

    public void setTileMetadata(int x, int y, int z, int metadata) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return;
        chunk.setMetadata(Chunk.index(x, y, z), (byte) metadata);
    }

    public void setTileFlags(int x, int y, int z, int flags) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return;
        chunk.setFlags(Chunk.index(x, y, z), (byte) flags);
    }

    public void setTileIdAndMetadata(int x, int y, int z, int tileId, int metadata) {
        Chunk chunk = chunks.get(x >> 5, y >> 5, z >> 5);
        if (chunk == null) return;
        int index = Chunk.index(x, y, z);
        chunk.setTile(index, (short) tileId);
        chunk.setMetadata(index, (byte) metadata);
    }

    public void generateSuperflat() {
        for (int c_x : range(-2, 3)) {
            for (int c_y : range(-2, 3)) {
                for (int c_z : range(-2, 3)) {
                    loadChunkSuperflatIfNotGenerated(c_x, c_y, c_z);
                }
            }
        }
    }

    public boolean isChunkLoaded(int c_x, int c_y, int c_z) {
        return chunks.containsKey(c_x, c_y, c_z);
    }

    public void loadChunkSuperflatIfNotGenerated(int c_x, int c_y, int c_z) {
        if(!chunks.containsKey(c_x, c_y, c_z))
            chunks.put(c_x, c_y, c_z, Chunk.generateSuperflat(c_x, c_y, c_z));
    }

    public void loadFromFile(File location) {

    }

    public void update() {

        Vector3f position = player.getPosition();
        starcave.DEBUG.setProperty("Player position", position.toString());
        final int radius = 3;
        int cameraCenterX = (int) position.x;
        int cameraCenterY = (int) position.y;
        int cameraCenterZ = (int) position.z;

        int cameraChunkX = cameraCenterX >> 5;
        int cameraChunkY = cameraCenterY >> 5;
        int cameraChunkZ = cameraCenterZ >> 5;

        for (int x = cameraChunkX - radius; x <= cameraChunkX + radius; x++) {
            for (int y = cameraChunkY - radius; y <= cameraChunkY + radius; y++) {
                for (int z = cameraChunkZ - radius; z <= cameraChunkZ + radius; z++) {
                    loadChunkSuperflatIfNotGenerated(x, y, z);
                }
            }
        }

        player.update();
    }
}
